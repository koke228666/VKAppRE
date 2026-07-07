package com.vkontakte.android.fragments;

import android.app.ActionBar;
import android.app.Activity;
import android.app.Fragment;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.Handler;
import android.support.v13.app.FragmentPagerAdapter;
import android.support.v4.view.ViewPager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import com.astuetz.viewpager.extensions.PagerSlidingTabStrip;
import com.vkontakte.android.ActivityUtils;
import com.vkontakte.android.Global;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.ViewUtils;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.friends.FriendsGet;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.fragments.FriendListFragment;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import com.vkontakte.android.ui.ErrorView;
import com.vkontakte.android.ui.SearchViewWrapper;
import com.vkontakte.android.ui.StubListAdapter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class FriendsFragment extends ContainerFragment {
    private LinearLayout contentView;
    private FrameLayout contentWrap;
    private int currentList;
    protected APIRequest currentReq;
    private ErrorView errorView;
    private FriendListFragment friendsView;
    private FriendListFragment mutualView;
    private ArrayAdapter<Friends.Folder> navAdapter;
    private int onlineCount;
    private FriendListFragment onlineView;
    private ViewPager pager;
    private int prev;
    private ProgressBar progress;
    private FriendRequestsFragment requestsView;
    private SearchViewWrapper searchView;
    private boolean showRequests;
    private PagerSlidingTabStrip tabbar;
    private int uid = Global.uid;
    private int selTab = 0;
    private boolean reqsLoaded = false;
    private ArrayList<UserProfile> friends = new ArrayList<>();
    private ArrayList<UserProfile> mutual = new ArrayList<>();
    private ArrayList<CharSequence> titles = new ArrayList<>();
    private boolean firstUpdate = true;
    private boolean showOnline = true;
    private ArrayList<Friends.Folder> lists = new ArrayList<>();
    private ArrayList<UserProfile> displayList = this.friends;
    private BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.FriendsFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (FriendsFragment.this.isAdded()) {
                if (Friends.ACTION_FRIEND_LIST_CHANGED.equals(intent.getAction())) {
                    FriendsFragment.this.update();
                }
                if (Friends.ACTION_FRIEND_REQUESTS_CHANGED.equals(intent.getAction())) {
                    FriendsFragment.this.updateTabs();
                }
                if (LongPollService.ACTION_USER_PRESENCE.equals(intent.getAction())) {
                    int u = intent.getIntExtra(GiftCategoryFragment.Extra.User, 0);
                    Iterator it2 = FriendsFragment.this.friends.iterator();
                    while (true) {
                        if (!it2.hasNext()) {
                            break;
                        }
                        UserProfile user = (UserProfile) it2.next();
                        if (user.uid == u) {
                            user.online = intent.getIntExtra("online", 0);
                            FriendsFragment.this.friendsView.setUserOnline(u, user.online);
                            break;
                        }
                    }
                    FriendsFragment.this.onlineView.updateOnline();
                    FriendsFragment.this.recountAndUpdateTabs();
                }
            }
        }
    };
    private FriendListFragment.RefreshListener refreshListener = new FriendListFragment.RefreshListener() { // from class: com.vkontakte.android.fragments.FriendsFragment.2
        @Override // com.vkontakte.android.fragments.FriendListFragment.RefreshListener
        public void onRefresh() {
            FriendsFragment.this.update();
        }
    };
    private boolean searching = false;

    @Override // android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        this.uid = getArguments().getInt(GiftCategoryFragment.Extra.User, Global.uid);
        ActivityUtils.setBeamLink(act, "friends?id=" + this.uid);
        Activity sa = getActivity();
        sa.getActionBar().setNavigationMode(0);
        sa.getActionBar().setDisplayShowTitleEnabled(true);
        if (getArguments().containsKey("title")) {
            sa.setTitle(getArguments().getCharSequence("title"));
        } else {
            sa.setTitle(R.string.friends);
        }
        this.tabbar = new PagerSlidingTabStrip(act);
        this.tabbar.setBackgroundResource(R.color.tab_bg);
        this.tabbar.setIndicatorColorResource(R.color.tab_indicator);
        this.showOnline = !getArguments().getBoolean("no_online");
        this.friendsView = new FriendListFragment();
        this.contentView = new LinearLayout(act);
        this.contentView.setOrientation(1);
        this.contentView.addView(this.tabbar, new LinearLayout.LayoutParams(-1, Global.scale(48.0f)));
        this.pager = new ViewPager(act) { // from class: com.vkontakte.android.fragments.FriendsFragment.3
            @Override // android.support.v4.view.ViewPager, android.view.ViewGroup
            public boolean onInterceptTouchEvent(MotionEvent ev) {
                if (FriendsFragment.this.searching) {
                    return false;
                }
                return super.onInterceptTouchEvent(ev);
            }

            @Override // android.support.v4.view.ViewPager, android.view.View
            public boolean onTouchEvent(MotionEvent ev) {
                if (FriendsFragment.this.searching) {
                    return false;
                }
                return super.onTouchEvent(ev);
            }
        };
        this.pager.setOffscreenPageLimit(3);
        this.pager.setId(R.id.inner_fragment_wrapper);
        this.contentView.addView(this.pager, new LinearLayout.LayoutParams(-1, -1));
        this.pager.setAdapter(new FriendsPagerAdapter());
        this.tabbar.setViewPager(this.pager);
        updateTabs();
        this.onlineView = new FriendListFragment();
        if (!getArguments().getBoolean("select")) {
            if (this.uid != Global.uid) {
                this.mutualView = new FriendListFragment();
                this.mutualView.setUserSections(false);
            } else {
                this.requestsView = new FriendRequestsFragment();
                Bundle args = new Bundle();
                args.putBoolean("tab", true);
                this.requestsView.setArguments(args);
            }
        }
        this.tabbar.setOnPageChangeListener(new ViewPager.OnPageChangeListener() { // from class: com.vkontakte.android.fragments.FriendsFragment.4
            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageSelected(int pos) {
                FriendsFragment.this.selTab = pos;
                if (pos == ((FriendsFragment.this.friends.size() <= 0 || !FriendsFragment.this.showOnline) ? 1 : 2) && FriendsFragment.this.uid == Global.uid && !FriendsFragment.this.reqsLoaded) {
                    FriendsFragment.this.requestsView.loadData();
                    FriendsFragment.this.reqsLoaded = true;
                }
            }

            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageScrolled(int arg0, float arg1, int arg2) {
            }

            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageScrollStateChanged(int arg0) {
            }
        });
        this.searchView = new SearchViewWrapper(getActivity(), new SearchViewWrapper.SearchListener() { // from class: com.vkontakte.android.fragments.FriendsFragment.5
            @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
            public void onQueryConfirmed(String query) {
            }

            @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
            public void onQuerySubmitted(String query) {
            }

            @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
            public void onQueryChanged(String query) {
                boolean ns = query != null && query.length() > 0;
                if (ns != FriendsFragment.this.searching) {
                    FriendsFragment.this.searching = ns;
                    if (FriendsFragment.this.searching) {
                        FriendsFragment.this.tabbar.setVisibility(8);
                        FriendsFragment.this.pager.setCurrentItem(0, false);
                        FriendsFragment.this.tabbar.pageListener.onPageScrolled(0, 0.0f, 0);
                        FriendsFragment.this.tabbar.pageListener.onPageSelected(0);
                    } else {
                        FriendsFragment.this.updateTabs();
                    }
                }
                FriendsFragment.this.friendsView.updateFilter(query);
            }
        });
        this.progress = new ProgressBar(act);
        this.contentWrap = new FrameLayout(act);
        this.contentWrap.addView(this.contentView);
        this.contentWrap.setBackgroundColor(-1);
        this.contentWrap.addView(this.progress, new FrameLayout.LayoutParams(Global.scale(40.0f), Global.scale(40.0f), 17));
        this.errorView = (ErrorView) View.inflate(act, R.layout.error, null);
        this.errorView.setVisibility(8);
        this.contentWrap.addView(this.errorView);
        this.errorView.setOnRetryListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.FriendsFragment.6
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                FriendsFragment.this.update();
            }
        });
        setHasOptionsMenu(true);
        update();
        if (getArguments().getBoolean("select")) {
            FriendListFragment.SelectionListener sl = new FriendListFragment.SelectionListener() { // from class: com.vkontakte.android.fragments.FriendsFragment.7
                @Override // com.vkontakte.android.fragments.FriendListFragment.SelectionListener
                public void onItemSelected(UserProfile p) {
                    Intent res = new Intent();
                    res.putExtra("user", p);
                    FriendsFragment.this.getActivity().setResult(-1, res);
                    FriendsFragment.this.getActivity().finish();
                }
            };
            this.friendsView.setSelectionListener(sl);
            this.onlineView.setSelectionListener(sl);
        }
        if (this.uid != Global.uid) {
            this.friendsView.setRefreshListener(this.refreshListener);
            this.onlineView.setRefreshListener(this.refreshListener);
            this.mutualView.setRefreshListener(this.refreshListener);
        }
        this.friendsView.setArguments(getArguments());
        if (!getArguments().getBoolean("global_search", true)) {
            this.friendsView.setGlobalSearchEnabled(false);
        }
        this.showRequests = LongPollService.numFriendRequests > 0 && !getArguments().getBoolean("select");
        updateTabs();
    }

    @Override // com.vkontakte.android.fragments.VKFragment, android.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if ((this.uid == 0 || this.uid == Global.uid) && !getArguments().getBoolean("admin_only") && !getArguments().getBoolean("disable_spinner", false)) {
            getActivity().getActionBar().setNavigationMode(1);
            this.navAdapter = new ArrayAdapter<Friends.Folder>(getActivity().getActionBar().getThemedContext(), R.layout.nav_spinner_item, new ArrayList()) { // from class: com.vkontakte.android.fragments.FriendsFragment.8
                @Override // android.widget.ArrayAdapter, android.widget.Adapter
                public View getView(int pos, View view2, ViewGroup group) {
                    return super.getView(FriendsFragment.this.getActivity().getActionBar().getSelectedNavigationIndex(), view2, group);
                }
            };
            updateNavAdapter();
            this.navAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            ActionBar.OnNavigationListener navListener = new ActionBar.OnNavigationListener() { // from class: com.vkontakte.android.fragments.FriendsFragment.9
                @Override // android.app.ActionBar.OnNavigationListener
                public boolean onNavigationItemSelected(int pos, long itemId) {
                    int l;
                    if (pos != 0) {
                        l = ((Friends.Folder) FriendsFragment.this.lists.get(pos - 1)).id;
                    } else {
                        l = 0;
                    }
                    if (FriendsFragment.this.currentList != l) {
                        FriendsFragment.this.currentList = l;
                        FriendsFragment.this.updateCurrentList();
                        return true;
                    }
                    return true;
                }
            };
            getActivity().getActionBar().setListNavigationCallbacks(this.navAdapter, navListener);
            getActivity().getActionBar().setDisplayShowTitleEnabled(false);
        }
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onDestroyView() {
        getActivity().getActionBar().setListNavigationCallbacks(StubListAdapter.getInstance(), null);
        getActivity().getActionBar().setNavigationMode(0);
        super.onDestroyView();
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        this.searchView.onCreateOptionsMenu(menu);
        if (this.uid == Global.uid && !getArguments().getBoolean("select")) {
            MenuItem add = menu.add(0, R.id.add, 0, R.string.add);
            add.setShowAsAction(2);
            add.setIcon(R.drawable.ic_ab_add);
        }
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override // android.app.Fragment, com.vkontakte.android.ui.FABHelper.OnOptionItemSelectedListener
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.add) {
            Bundle args = new Bundle();
            Navigate.to("SuggestionsFriendsFragment", args, getActivity());
            return true;
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCurrentList() {
        boolean z = true;
        if (this.currentList != 0) {
            ArrayList<UserProfile> users = new ArrayList<>();
            int listBit = 1 << this.currentList;
            for (UserProfile p : this.friends) {
                if ((p.country & listBit) > 0) {
                    users.add(p);
                }
            }
            this.friendsView.setData(users, false, false);
            this.onlineView.setData(users, false, false);
            this.displayList = users;
            recountAndUpdateTabs();
            return;
        }
        FriendListFragment friendListFragment = this.friendsView;
        ArrayList<UserProfile> arrayList = this.friends;
        boolean z2 = this.uid == 0 || this.uid == Global.uid;
        if (this.uid != 0 && this.uid != Global.uid) {
            z = false;
        }
        friendListFragment.setData(arrayList, z2, z);
        this.onlineView.setData(this.friends, false, false);
        this.displayList = this.friends;
        recountAndUpdateTabs();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateTabs() {
        if (getActivity() != null) {
            this.titles.clear();
            if (this.friends.size() > 0 && this.showOnline) {
                this.titles.add(getResources().getQuantityString(R.plurals.friends_tab_all, this.displayList.size(), Integer.valueOf(this.displayList.size())));
                this.titles.add(getResources().getQuantityString(R.plurals.friends_tab_online, this.onlineCount, Integer.valueOf(this.onlineCount)));
            } else {
                this.titles.add(getString(R.string.friends));
            }
            if (this.mutual.size() > 0) {
                this.titles.add(getResources().getQuantityString(R.plurals.friends_mutual, this.mutual.size(), Integer.valueOf(this.mutual.size())));
            }
            if (this.showRequests && this.uid == Global.uid) {
                this.titles.add(getString(R.string.friend_requests));
            }
            this.tabbar.notifyDataSetChanged();
            this.pager.getAdapter().notifyDataSetChanged();
            this.tabbar.postInvalidate();
            this.tabbar.setVisibility((this.titles.size() <= 1 || this.searching) ? 8 : 0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateNavAdapter() {
        if (getActivity() != null && this.navAdapter != null) {
            this.navAdapter.clear();
            Friends.Folder all = new Friends.Folder();
            all.id = 0;
            all.name = getString(R.string.friends);
            this.navAdapter.add(all);
            this.navAdapter.addAll(this.lists);
        }
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return this.contentWrap;
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle b) {
        super.onCreate(b);
        IntentFilter filter = new IntentFilter();
        if (this.uid == 0 || this.uid == Global.uid) {
            filter.addAction(Friends.ACTION_FRIEND_LIST_CHANGED);
            filter.addAction(Friends.ACTION_FRIEND_REQUESTS_CHANGED);
        }
        filter.addAction(LongPollService.ACTION_USER_PRESENCE);
        VKApplication.context.registerReceiver(this.receiver, filter);
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        try {
            VKApplication.context.unregisterReceiver(this.receiver);
        } catch (Exception e) {
        }
        if (this.currentReq != null) {
            this.currentReq.cancel();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void recountAndUpdateTabs() {
        this.onlineCount = 0;
        for (UserProfile u : this.displayList) {
            if (u.online > 0) {
                this.onlineCount++;
            }
        }
        updateTabs();
    }

    /* JADX INFO: renamed from: com.vkontakte.android.fragments.FriendsFragment$10, reason: invalid class name */
    class AnonymousClass10 implements Runnable {
        AnonymousClass10() {
        }

        @Override // java.lang.Runnable
        public void run() {
            if (FriendsFragment.this.getArguments().getBoolean("_from_menu") && FriendsFragment.this.friends.size() == 0) {
                try {
                    Thread.sleep(180L);
                } catch (Exception e) {
                }
            }
            if (FriendsFragment.this.getActivity() == null) {
                Log.e("vk", "NO ACTIVITY!!!");
                FriendsFragment.this.friends.clear();
                Friends.getFriends(FriendsFragment.this.friends);
                return;
            }
            FriendsFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.FriendsFragment.10.1
                @Override // java.lang.Runnable
                public void run() {
                    FriendsFragment.this.friends.clear();
                    Friends.getFriends(FriendsFragment.this.friends);
                    final Handler h = new Handler();
                    Runnable r = new Runnable() { // from class: com.vkontakte.android.fragments.FriendsFragment.10.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (FriendsFragment.this.progress.getVisibility() == 0) {
                                ViewUtils.setVisibilityAnimated(FriendsFragment.this.contentView, 0);
                                ViewUtils.setVisibilityAnimated(FriendsFragment.this.progress, 8);
                            }
                            h.removeCallbacks(this);
                        }
                    };
                    FriendsFragment.this.friendsView.runAfterInit(r);
                    FriendsFragment.this.onlineView.setShowOnline(true);
                    FriendsFragment.this.lists.clear();
                    Friends.getLists(FriendsFragment.this.lists);
                    FriendsFragment.this.updateNavAdapter();
                    FriendsFragment.this.updateCurrentList();
                    h.postDelayed(r, 500L);
                }
            });
        }
    }

    protected void loadData() {
        if (this.uid == Global.uid) {
            new Thread(new AnonymousClass10()).start();
        } else {
            this.currentReq = new FriendsGet(this.uid, false).setCallback(new Callback<FriendsGet.Result>() { // from class: com.vkontakte.android.fragments.FriendsFragment.11
                @Override // com.vkontakte.android.api.Callback
                public void success(FriendsGet.Result result) {
                    FriendsFragment.this.onDataLoaded(result.friends);
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                    FriendsFragment.this.onError(error.code, error.message);
                }
            }).exec(this.contentWrap);
        }
    }

    protected void onDataLoaded(List<UserProfile> users) {
        this.currentReq = null;
        this.friends.clear();
        this.friends.addAll(users);
        this.friendsView.setData(this.friends, false, false);
        this.onlineView.setShowOnline(true);
        this.onlineView.setData(this.friends, false, false);
        this.onlineCount = 0;
        for (UserProfile u : this.friends) {
            if (u.online > 0) {
                this.onlineCount++;
            }
        }
        if (!getArguments().getBoolean("select") && this.uid != Global.uid) {
            this.mutual.clear();
            Friends.intersect(this.friends, this.mutual);
            this.mutualView.setData(this.mutual, false, false);
        }
        updateTabs();
        if (this.progress.getVisibility() == 0) {
            ViewUtils.setVisibilityAnimated(this.contentView, 0);
            ViewUtils.setVisibilityAnimated(this.progress, 8);
        }
        if (getArguments().getBoolean("mutual", false) && this.firstUpdate) {
            this.pager.setCurrentItem(2, false);
        }
        this.firstUpdate = false;
    }

    protected void onError(int ecode, String emsg) {
        this.currentReq = null;
        this.errorView.setErrorInfo(ecode, emsg);
        ViewUtils.setVisibilityAnimated(this.errorView, 0);
        ViewUtils.setVisibilityAnimated(this.progress, 8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void update() {
        if (this.friends.size() == 0) {
            this.contentView.setVisibility(4);
            this.errorView.setVisibility(8);
            this.progress.setVisibility(0);
        }
        loadData();
    }

    private class NavAdapter<T> extends ArrayAdapter<T> {
        public NavAdapter(Context context, int textViewResourceId, T[] objects) {
            super(context, textViewResourceId, objects);
        }

        @Override // android.widget.ArrayAdapter, android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            return getItem(position) == null ? convertView : super.getView(position, convertView, parent);
        }

        @Override // android.widget.ArrayAdapter, android.widget.BaseAdapter, android.widget.SpinnerAdapter
        public View getDropDownView(int position, View convertView, ViewGroup parent) {
            return getItem(position) == null ? convertView : super.getDropDownView(position, convertView, parent);
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getItemViewType(int pos) {
            return getItem(pos) == null ? 1 : 0;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getViewTypeCount() {
            return 2;
        }
    }

    private class FriendsPagerAdapter extends FragmentPagerAdapter implements PagerSlidingTabStrip.BadgeTabProvider {
        public FriendsPagerAdapter() {
            super(FriendsFragment.this.getInnerFragmentManager());
        }

        @Override // android.support.v4.view.PagerAdapter
        public int getCount() {
            int cnt = 1;
            if (FriendsFragment.this.friends.size() > 0 && FriendsFragment.this.showOnline) {
                cnt = 1 + 1;
            }
            if ((FriendsFragment.this.uid == Global.uid && FriendsFragment.this.showRequests) || FriendsFragment.this.mutual.size() > 0) {
                return cnt + 1;
            }
            return cnt;
        }

        @Override // android.support.v4.view.PagerAdapter
        public CharSequence getPageTitle(int pos) {
            if (pos < FriendsFragment.this.titles.size()) {
                CharSequence res = (CharSequence) FriendsFragment.this.titles.get(pos);
                return res;
            }
            return "";
        }

        @Override // com.astuetz.viewpager.extensions.PagerSlidingTabStrip.BadgeTabProvider
        public String getPageBadgeValue(int position) {
            if (position == ((FriendsFragment.this.friends.size() <= 0 || !FriendsFragment.this.showOnline) ? 1 : 2) && Global.uid == FriendsFragment.this.uid && LongPollService.numFriendRequests > 0) {
                int cnt = LongPollService.numFriendRequests;
                if (cnt < 1000) {
                    return cnt + "";
                }
                if (cnt >= 1000 && cnt < 1000000) {
                    return (cnt / 1000) + "K";
                }
                if (cnt >= 1000000) {
                    return String.format("%.1fM", Float.valueOf(cnt / 1000000.0f));
                }
            }
            return null;
        }

        @Override // android.support.v13.app.FragmentPagerAdapter
        public Fragment getItem(int position) {
            switch (position) {
                case 0:
                    return FriendsFragment.this.friendsView;
                case 1:
                    if (FriendsFragment.this.friends.size() == 0) {
                        return FriendsFragment.this.uid == Global.uid ? FriendsFragment.this.requestsView : FriendsFragment.this.mutualView;
                    }
                    return FriendsFragment.this.onlineView;
                case 2:
                    return FriendsFragment.this.uid == Global.uid ? FriendsFragment.this.requestsView : FriendsFragment.this.mutualView;
                default:
                    return null;
            }
        }

        @Override // android.support.v4.view.PagerAdapter
        public int getItemPosition(Object object) {
            if (object != FriendsFragment.this.friendsView) {
                if (object == FriendsFragment.this.onlineView) {
                    return 1;
                }
                if (object == FriendsFragment.this.mutualView) {
                    return 2;
                }
                if (object == FriendsFragment.this.requestsView) {
                    return FriendsFragment.this.friends.size() <= 0 ? 1 : 2;
                }
                return -2;
            }
            return 0;
        }

        @Override // android.support.v13.app.FragmentPagerAdapter
        public long getItemId(int position) {
            int hash = getItem(position).hashCode();
            return hash;
        }
    }
}
