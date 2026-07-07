package com.vkontakte.android.fragments;

import android.app.ActionBar;
import android.app.Activity;
import android.app.Fragment;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.support.v13.app.FragmentPagerAdapter;
import android.support.v4.view.ViewPager;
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
import com.vkontakte.android.CreateGroupDialog;
import com.vkontakte.android.Global;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.R;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.ViewUtils;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.Group;
import com.vkontakte.android.api.groups.GroupsGet;
import com.vkontakte.android.data.Groups;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import com.vkontakte.android.fragments.GroupListFragment;
import com.vkontakte.android.ui.ErrorView;
import com.vkontakte.android.ui.SearchViewWrapper;
import com.vkontakte.android.ui.StubListAdapter;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class GroupsFragment extends ContainerFragment {
    private MenuItem addItem;
    private LinearLayout contentView;
    private FrameLayout contentWrap;
    private APIRequest currentReq;
    private ErrorView errorView;
    private GroupListFragment eventsView;
    private GroupListFragment groupsView;
    private ViewPager pager;
    private ProgressBar progress;
    private GroupInvitationsFragment requestsView;
    private SearchViewWrapper searchView;
    private boolean select;
    private boolean showAdmined;
    private PagerSlidingTabStrip tabbar;
    private int uid = Global.uid;
    private boolean reqsLoaded = false;
    private ArrayList<Group> allGroups = new ArrayList<>();
    private ArrayList<Group> groups = new ArrayList<>();
    private ArrayList<Group> events = new ArrayList<>();
    private ArrayList<CharSequence> titles = new ArrayList<>();
    private int numInvites = LongPollService.numGroupInvitations;
    private ArrayList<Object> lists = new ArrayList<>();
    private BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.GroupsFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (GroupsFragment.this.isAdded()) {
                if (Groups.ACTION_GROUP_LIST_CHANGED.equals(intent.getAction())) {
                    GroupsFragment.this.update();
                }
                if (Groups.ACTION_GROUP_INVITES_CHANGED.equals(intent.getAction())) {
                    GroupsFragment.this.numInvites = LongPollService.numGroupInvitations;
                    GroupsFragment.this.pager.getAdapter().notifyDataSetChanged();
                    if (GroupsFragment.this.pager.getCurrentItem() == 2 && GroupsFragment.this.numInvites == 0) {
                        GroupsFragment.this.pager.setCurrentItem(0, true);
                    }
                    GroupsFragment.this.updateTabs();
                }
            }
        }
    };
    private boolean searching = false;

    @Override // android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        this.select = getArguments().getBoolean("select");
        this.uid = getArguments().getInt(GiftCategoryFragment.Extra.User, Global.uid);
        ActivityUtils.setBeamLink(act, "groups?id=" + this.uid);
        getActivity();
        if ((this.uid != 0 && this.uid != Global.uid) || getArguments().getBoolean("admin_only")) {
            if (getArguments().containsKey("title")) {
                setTitle(getArguments().getCharSequence("title"));
            } else {
                setTitle(R.string.groups);
            }
        }
        if (getArguments().getBoolean("admin_only")) {
            this.showAdmined = true;
        }
        this.tabbar = new PagerSlidingTabStrip(act);
        this.tabbar.setBackgroundResource(R.color.tab_bg);
        this.tabbar.setIndicatorColorResource(R.color.tab_indicator);
        this.groupsView = new GroupListFragment();
        this.contentView = new LinearLayout(act);
        this.contentView.setOrientation(1);
        this.contentView.addView(this.tabbar, new LinearLayout.LayoutParams(-1, Global.scale(48.0f)));
        this.pager = new ViewPager(act) { // from class: com.vkontakte.android.fragments.GroupsFragment.2
            @Override // android.support.v4.view.ViewPager, android.view.ViewGroup
            public boolean onInterceptTouchEvent(MotionEvent ev) {
                if (GroupsFragment.this.searching) {
                    return false;
                }
                return super.onInterceptTouchEvent(ev);
            }

            @Override // android.support.v4.view.ViewPager, android.view.View
            public boolean onTouchEvent(MotionEvent ev) {
                if (GroupsFragment.this.searching) {
                    return false;
                }
                return super.onTouchEvent(ev);
            }
        };
        this.pager.setId(R.id.inner_fragment_wrapper);
        this.contentView.addView(this.pager, new LinearLayout.LayoutParams(-1, -1));
        this.pager.setAdapter(new FriendsPagerAdapter());
        this.tabbar.setViewPager(this.pager);
        updateTabs();
        this.eventsView = new GroupListFragment();
        if (this.uid == Global.uid) {
            this.requestsView = new GroupInvitationsFragment();
        }
        this.tabbar.setOnPageChangeListener(new ViewPager.OnPageChangeListener() { // from class: com.vkontakte.android.fragments.GroupsFragment.3
            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageSelected(int pos) {
                if (pos == 2 && GroupsFragment.this.uid == Global.uid && !GroupsFragment.this.reqsLoaded) {
                    GroupsFragment.this.requestsView.loadData();
                    GroupsFragment.this.reqsLoaded = true;
                }
            }

            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageScrolled(int arg0, float arg1, int arg2) {
            }

            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageScrollStateChanged(int arg0) {
            }
        });
        this.searchView = new SearchViewWrapper(getActivity(), new SearchViewWrapper.SearchListener() { // from class: com.vkontakte.android.fragments.GroupsFragment.4
            @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
            public void onQueryConfirmed(String query) {
            }

            @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
            public void onQuerySubmitted(String query) {
            }

            @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
            public void onQueryChanged(String query) {
                boolean ns = query != null && query.length() > 0;
                if (ns != GroupsFragment.this.searching) {
                    GroupsFragment.this.searching = ns;
                    if (GroupsFragment.this.searching) {
                        GroupsFragment.this.pager.setCurrentItem(0, false);
                        GroupsFragment.this.tabbar.pageListener.onPageScrolled(0, 0.0f, 0);
                        GroupsFragment.this.tabbar.pageListener.onPageSelected(0);
                        GroupsFragment.this.tabbar.setVisibility(8);
                    } else {
                        GroupsFragment.this.tabbar.setVisibility(0);
                    }
                }
                GroupsFragment.this.groupsView.updateFilter(query);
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
        this.errorView.setOnRetryListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.GroupsFragment.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                GroupsFragment.this.update();
            }
        });
        setHasOptionsMenu(true);
        update();
        if (this.select) {
            GroupListFragment.SelectionListener sl = new GroupListFragment.SelectionListener() { // from class: com.vkontakte.android.fragments.GroupsFragment.6
                @Override // com.vkontakte.android.fragments.GroupListFragment.SelectionListener
                public void onItemSelected(Group p) {
                    Intent result = new Intent();
                    result.putExtra("gid", p.id);
                    result.putExtra("name", p.name);
                    result.putExtra("photo", p.photo);
                    GroupsFragment.this.getActivity().setResult(-1, result);
                    GroupsFragment.this.getActivity().finish();
                }
            };
            this.groupsView.setSelectionListener(sl);
            this.eventsView.setSelectionListener(sl);
        }
    }

    @Override // com.vkontakte.android.fragments.VKFragment, android.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if ((this.uid == 0 || this.uid == Global.uid) && !getArguments().getBoolean("admin_only")) {
            getActivity().getActionBar().setNavigationMode(1);
            ArrayAdapter<String> navAdapter = new ArrayAdapter<String>(getActivity().getActionBar().getThemedContext(), R.layout.nav_spinner_item, new ArrayList()) { // from class: com.vkontakte.android.fragments.GroupsFragment.7
                @Override // android.widget.ArrayAdapter, android.widget.Adapter
                public View getView(int pos, View view2, ViewGroup group) {
                    return super.getView(GroupsFragment.this.getActivity().getActionBar().getSelectedNavigationIndex(), view2, group);
                }
            };
            navAdapter.add(getString(R.string.groups));
            navAdapter.add(getString(R.string.groups_mgmt));
            navAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            ActionBar.OnNavigationListener navListener = new ActionBar.OnNavigationListener() { // from class: com.vkontakte.android.fragments.GroupsFragment.8
                @Override // android.app.ActionBar.OnNavigationListener
                public boolean onNavigationItemSelected(int pos, long itemId) {
                    GroupsFragment.this.showAdmined = pos == 1;
                    GroupsFragment.this.update();
                    return true;
                }
            };
            getActivity().getActionBar().setListNavigationCallbacks(navAdapter, navListener);
            getActivity().getActionBar().setDisplayShowTitleEnabled(false);
        }
    }

    @Override // com.vkontakte.android.fragments.ContainerFragment, android.app.DialogFragment, android.app.Fragment
    public void onDetach() {
        getActivity().getActionBar().setListNavigationCallbacks(new StubListAdapter(), null);
        getActivity().getActionBar().setNavigationMode(0);
        super.onDetach();
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        this.searchView.onCreateOptionsMenu(menu);
        if (!this.select && this.uid == Global.uid) {
            MenuItem add = menu.add(0, R.id.add, 0, R.string.action_create_group);
            add.setShowAsAction(2);
            this.addItem = add;
            add.setIcon(R.drawable.ic_ab_add);
        }
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override // android.app.Fragment, com.vkontakte.android.ui.FABHelper.OnOptionItemSelectedListener
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.add) {
            showCreateGroupDialog();
        }
        return super.onOptionsItemSelected(item);
    }

    private void showCreateGroupDialog() {
        CreateGroupDialog dialog = new CreateGroupDialog();
        dialog.show(getFragmentManager(), (String) null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateTabs() {
        if (getActivity() != null) {
            this.titles.clear();
            this.titles.add(getResources().getQuantityString(R.plurals.groups, this.groups.size(), Integer.valueOf(this.groups.size())));
            this.titles.add(getResources().getQuantityString(R.plurals.events, this.events.size(), Integer.valueOf(this.events.size())));
            if (this.numInvites > 0 && this.uid == Global.uid) {
                this.titles.add(getString(R.string.groups_invitations));
            }
            this.pager.getAdapter().notifyDataSetChanged();
            this.tabbar.notifyDataSetChanged();
            this.tabbar.postInvalidate();
        }
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return this.contentWrap;
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle b) {
        super.onCreate(b);
        if (this.uid == 0 || this.uid == Global.uid) {
            IntentFilter filter = new IntentFilter();
            filter.addAction(Groups.ACTION_GROUP_LIST_CHANGED);
            filter.addAction(Groups.ACTION_GROUP_INVITES_CHANGED);
            VKApplication.context.registerReceiver(this.receiver, filter, "com.vkontakte.android.permission.ACCESS_DATA", null);
        }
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
    public void update() {
        if (this.uid == Global.uid) {
            if (this.groups.size() == 0) {
                this.contentView.setVisibility(4);
                this.progress.setVisibility(0);
            }
            new Thread(new AnonymousClass9()).start();
            return;
        }
        this.contentView.setVisibility(4);
        this.progress.setVisibility(0);
        this.currentReq = new GroupsGet(this.uid).setCallback(new Callback<ArrayList<Group>>() { // from class: com.vkontakte.android.fragments.GroupsFragment.10
            @Override // com.vkontakte.android.api.Callback
            public void success(ArrayList<Group> list) {
                GroupsFragment.this.allGroups.clear();
                GroupsFragment.this.allGroups.addAll(list);
                GroupsFragment.this.groups.clear();
                GroupsFragment.this.events.clear();
                for (Group g : list) {
                    if (g.type == 1) {
                        GroupsFragment.this.events.add(g);
                    } else {
                        GroupsFragment.this.groups.add(g);
                    }
                }
                GroupsFragment.this.groupsView.setData(GroupsFragment.this.groups, false, false);
                GroupsFragment.this.eventsView.setData(GroupsFragment.this.events, true, false);
                GroupsFragment.this.updateTabs();
                ViewUtils.setVisibilityAnimated(GroupsFragment.this.contentView, 0);
                ViewUtils.setVisibilityAnimated(GroupsFragment.this.progress, 8);
                GroupsFragment.this.currentReq = null;
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                GroupsFragment.this.errorView.setErrorInfo(error);
                ViewUtils.setVisibilityAnimated(GroupsFragment.this.errorView, 0);
                ViewUtils.setVisibilityAnimated(GroupsFragment.this.progress, 8);
                GroupsFragment.this.currentReq = null;
            }
        }).exec(this.contentView);
    }

    /* JADX INFO: renamed from: com.vkontakte.android.fragments.GroupsFragment$9, reason: invalid class name */
    class AnonymousClass9 implements Runnable {
        AnonymousClass9() {
        }

        @Override // java.lang.Runnable
        public void run() {
            if (GroupsFragment.this.getArguments().getBoolean("_from_menu") && GroupsFragment.this.allGroups.size() == 0) {
                try {
                    Thread.sleep(180L);
                } catch (Exception e) {
                }
            }
            if (GroupsFragment.this.getActivity() != null) {
                GroupsFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.GroupsFragment.9.1
                    @Override // java.lang.Runnable
                    public void run() {
                        GroupsFragment.this.allGroups.clear();
                        if (GroupsFragment.this.showAdmined) {
                            Groups.getAdminedGroups(GroupsFragment.this.allGroups);
                        } else {
                            Groups.getGroups(GroupsFragment.this.allGroups);
                        }
                        GroupsFragment.this.groups.clear();
                        GroupsFragment.this.events.clear();
                        for (Group g : GroupsFragment.this.allGroups) {
                            if (g.type == 1) {
                                GroupsFragment.this.events.add(g);
                            } else {
                                GroupsFragment.this.groups.add(g);
                            }
                        }
                        GroupsFragment.this.eventsView.setData(GroupsFragment.this.events, true, true);
                        if (GroupsFragment.this.contentView.getVisibility() != 0) {
                            GroupsFragment.this.groupsView.runAfterInit(new Runnable() { // from class: com.vkontakte.android.fragments.GroupsFragment.9.1.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    ViewUtils.setVisibilityAnimated(GroupsFragment.this.contentView, 0);
                                    ViewUtils.setVisibilityAnimated(GroupsFragment.this.progress, 8);
                                }
                            });
                        }
                        GroupsFragment.this.groupsView.setData(GroupsFragment.this.groups, false, true);
                        GroupsFragment.this.updateTabs();
                    }
                });
            }
        }
    }

    private class FriendsPagerAdapter extends FragmentPagerAdapter implements PagerSlidingTabStrip.BadgeTabProvider {
        public FriendsPagerAdapter() {
            super(GroupsFragment.this.getInnerFragmentManager());
        }

        @Override // android.support.v4.view.PagerAdapter
        public int getCount() {
            return (GroupsFragment.this.uid != Global.uid || GroupsFragment.this.select || GroupsFragment.this.numInvites <= 0) ? 2 : 3;
        }

        @Override // android.support.v4.view.PagerAdapter
        public CharSequence getPageTitle(int pos) {
            if (pos < GroupsFragment.this.titles.size()) {
                CharSequence res = (CharSequence) GroupsFragment.this.titles.get(pos);
                return res;
            }
            return "";
        }

        @Override // android.support.v13.app.FragmentPagerAdapter
        public Fragment getItem(int pos) {
            switch (pos) {
                case 0:
                    return GroupsFragment.this.groupsView;
                case 1:
                    return GroupsFragment.this.eventsView;
                case 2:
                    return GroupsFragment.this.requestsView;
                default:
                    return null;
            }
        }

        @Override // com.astuetz.viewpager.extensions.PagerSlidingTabStrip.BadgeTabProvider
        public String getPageBadgeValue(int position) {
            if (position == 2 && Global.uid == GroupsFragment.this.uid && LongPollService.numGroupInvitations > 0) {
                int cnt = LongPollService.numGroupInvitations;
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
        public long getItemId(int position) {
            int hash = getItem(position).hashCode();
            return hash;
        }
    }

    @Override // android.app.Fragment
    public void onPause() {
        super.onPause();
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
    }
}
