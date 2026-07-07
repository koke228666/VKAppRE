package com.vkontakte.android.fragments;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.SectionIndexer;
import android.widget.TextView;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.MultiSectionImageLoaderAdapter;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.SearchIndexer;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.users.UsersSearch;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.data.VKList;
import com.vkontakte.android.ui.EmptyView;
import com.vkontakte.android.ui.LoadMoreFooterView;
import com.vkontakte.android.ui.MultiSectionAdapter;
import com.vkontakte.android.ui.PinnedHeaderListView;
import com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.concurrent.Semaphore;
import uk.co.senab.actionbarpulltorefresh.library.ActionBarPullToRefresh;
import uk.co.senab.actionbarpulltorefresh.library.PullToRefreshLayout;
import uk.co.senab.actionbarpulltorefresh.library.listeners.OnRefreshListener;

/* JADX INFO: loaded from: classes.dex */
public class FriendListFragment extends VKFragment implements OnRefreshListener {
    private static final int SORT_FIRST = 1;
    private static final int SORT_HINTS = 0;
    private static final int SORT_LAST = 2;
    private FriendsAdapter adapter;
    private PullToRefreshLayout contentView;
    private APIRequest currentSearchReq;
    private EmptyView emptyView;
    private LoadMoreFooterView footerView;
    private ListImageLoaderWrapper imgLoader;
    private boolean isMe;
    private PinnedHeaderListView list;
    private RefreshListener refreshListener;
    private SelectionListener selListener;
    private int sortPref;
    private ArrayList<Section> sections = new ArrayList<>();
    private ArrayList<UserProfile> users = new ArrayList<>();
    private boolean showOnline = false;
    private boolean showHints = true;
    private SearchIndexer<UserProfile> indexer = new SearchIndexer<>();
    private String searchQuery = null;
    private ArrayList<UserProfile> preloadedSearch = new ArrayList<>();
    private boolean preloadOnReady = false;
    private boolean moreAvailable = true;
    private boolean useSections = true;
    private boolean multiSelect = false;
    private boolean enableGlobalSearch = true;
    private ArrayList<Integer> selected = new ArrayList<>();
    private Runnable runAfterInit = null;
    private Semaphore sectionsLock = new Semaphore(1, true);
    private boolean creatingSections = false;

    public interface RefreshListener {
        void onRefresh();
    }

    public interface SelectionListener {
        void onItemSelected(UserProfile userProfile);
    }

    public FriendListFragment() {
        String pref = PreferenceManager.getDefaultSharedPreferences(VKApplication.context).getString("friendsOrderNew", "firstname");
        if ("hints".equals(pref)) {
            this.sortPref = 0;
        } else if ("firstname".equals(pref)) {
            this.sortPref = 1;
        } else if ("lastname".equals(pref)) {
            this.sortPref = 2;
        }
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle b) {
        super.onCreate(b);
    }

    @Override // android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        Log.i("vk", "ON ATTACH " + this.showOnline + " " + act);
    }

    public void setGlobalSearchEnabled(boolean enabled) {
        this.enableGlobalSearch = enabled;
    }

    public boolean isGlobalSearchEnabled() {
        return this.enableGlobalSearch;
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        int i;
        this.contentView = new PullToRefreshLayout(getActivity());
        this.footerView = new LoadMoreFooterView(getActivity());
        this.contentView.setBackgroundColor(-1);
        this.list = new PinnedHeaderListView(getActivity());
        this.list.addFooterView(this.footerView, null, false);
        this.footerView.setVisible(false);
        beforeSetListAdapter(this.list);
        PinnedHeaderListView pinnedHeaderListView = this.list;
        FriendsAdapter friendsAdapter = new FriendsAdapter();
        this.adapter = friendsAdapter;
        pinnedHeaderListView.setAdapter((ListAdapter) friendsAdapter);
        this.list.setSelector(R.drawable.highlight);
        this.list.setPadding(getResources().getDimensionPixelOffset(R.dimen.list_side_padding), 0, getResources().getDimensionPixelOffset(R.dimen.list_side_padding), 0);
        this.list.setScrollBarStyle(33554432);
        this.list.setDivider(new ColorDrawable(-1710619));
        this.list.setDividerHeight(Global.scale(1.0f));
        this.list.setHeaderDividersEnabled(false);
        this.list.setFooterDividersEnabled(false);
        this.contentView.addView(this.list);
        this.list.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.vkontakte.android.fragments.FriendListFragment.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> arg0, View arg1, int pos, long arg3) {
                int[] s = FriendListFragment.this.adapter.resolveIndex(pos - FriendListFragment.this.list.getHeaderViewsCount());
                int uid = ((Section) FriendListFragment.this.sections.get(s[0])).list.get(s[1]).uid;
                if (FriendListFragment.this.multiSelect) {
                    if (FriendListFragment.this.selected.contains(Integer.valueOf(uid))) {
                        FriendListFragment.this.selected.remove(Integer.valueOf(uid));
                    } else {
                        FriendListFragment.this.selected.add(Integer.valueOf(uid));
                    }
                    if (FriendListFragment.this.selListener != null) {
                        FriendListFragment.this.selListener.onItemSelected(null);
                    }
                    FriendListFragment.this.adapter.notifyDataSetChanged();
                    return;
                }
                if (FriendListFragment.this.selListener != null) {
                    for (Section sec : FriendListFragment.this.sections) {
                        for (UserProfile p : sec.list) {
                            if (p.uid == uid) {
                                FriendListFragment.this.selListener.onItemSelected(p);
                                return;
                            }
                        }
                    }
                }
                Bundle args = new Bundle();
                args.putInt("id", uid);
                Navigate.to("ProfileFragment", args, FriendListFragment.this.getActivity());
            }
        });
        this.emptyView = EmptyView.create(getActivity());
        this.emptyView.setButtonText(R.string.find_friends);
        EmptyView emptyView = this.emptyView;
        if (this.showOnline) {
            i = R.string.no_online_friends;
        } else {
            i = this.isMe ? R.string.no_friends_me : R.string.no_friends;
        }
        emptyView.setText(i);
        this.emptyView.setButtonVisible(this.isMe);
        this.emptyView.setOnBtnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.FriendListFragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Navigate.to("SuggestionsFriendsFragment", new Bundle(), FriendListFragment.this.getActivity());
            }
        });
        this.contentView.addView(this.emptyView);
        this.list.setEmptyView(this.emptyView);
        this.list.setFastScrollEnabled(Build.VERSION.SDK_INT >= 14 && this.useSections && this.sortPref != 0 && !this.showOnline && (getArguments() == null || !getArguments().getBoolean("relation")));
        if (this.creatingSections) {
            this.contentView.setEnabled(false);
        }
        this.imgLoader = new ListImageLoaderWrapper(new FriendsPhotosAdapter(), this.list, new ListImageLoaderWrapper.Listener() { // from class: com.vkontakte.android.fragments.FriendListFragment.3
            @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
            public void onScrolledToLastItem() {
                FriendListFragment.this.loadMore();
            }

            @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
            public void onScrollStopped() {
            }

            @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
            public void onScrollStarted() {
                Activity act = FriendListFragment.this.getActivity();
                if (act.getCurrentFocus() != null) {
                    InputMethodManager imm = (InputMethodManager) act.getSystemService("input_method");
                    imm.hideSoftInputFromWindow(act.getCurrentFocus().getWindowToken(), 2);
                    act.getCurrentFocus().clearFocus();
                }
            }
        });
        ActionBarPullToRefresh.from(getActivity()).allChildrenArePullable().listener(this).setup(this.contentView);
        return this.contentView;
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onDestroyView() {
        this.list = null;
        this.contentView = null;
        this.adapter = null;
        if (this.imgLoader != null) {
            this.imgLoader.deactivate();
        }
        this.imgLoader = null;
        this.footerView = null;
        this.emptyView = null;
        super.onDestroyView();
    }

    public void setMultiSelection() {
        this.multiSelect = true;
    }

    @Override // uk.co.senab.actionbarpulltorefresh.library.listeners.OnRefreshListener
    public void onRefreshStarted(View view) {
        if (this.refreshListener != null) {
            this.refreshListener.onRefresh();
        } else {
            Friends.reload(true);
        }
    }

    public ArrayList<UserProfile> getSelectedUsers() {
        ArrayList<UserProfile> result = new ArrayList<>();
        Iterator<Integer> it2 = this.selected.iterator();
        while (it2.hasNext()) {
            int uid = it2.next().intValue();
            Iterator<UserProfile> it3 = this.users.iterator();
            while (true) {
                if (it3.hasNext()) {
                    UserProfile p = it3.next();
                    if (p.uid == uid) {
                        result.add(p);
                        break;
                    }
                }
            }
        }
        return result;
    }

    public void setSelectedUsers(ArrayList<UserProfile> users) {
        this.selected.clear();
        for (UserProfile p : users) {
            this.selected.add(Integer.valueOf(p.uid));
        }
        updateList();
        if (this.selListener != null) {
            this.selListener.onItemSelected(null);
        }
    }

    public void setData(ArrayList<UserProfile> l, boolean showHints, boolean showFind) {
        int i;
        Log.i("vk", "Set data from thread " + Thread.currentThread().getName() + ", count=" + l.size());
        this.isMe = showFind;
        try {
            this.sectionsLock.acquire();
        } catch (Exception e) {
        }
        this.users.clear();
        this.users.addAll(l);
        if (this.list != null && this.contentView.isRefreshing()) {
            this.contentView.setRefreshComplete();
        }
        this.sectionsLock.release();
        this.indexer.bind(this.users);
        this.indexer.build();
        this.showHints = showHints;
        if (this.showOnline) {
            updateOnline();
        } else {
            createSections();
        }
        updateList();
        if (this.emptyView != null && this.showOnline) {
            EmptyView emptyView = this.emptyView;
            if (this.showOnline) {
                i = R.string.no_online_friends;
            } else {
                i = showFind ? R.string.no_friends_me : R.string.no_friends;
            }
            emptyView.setText(i);
            this.emptyView.setButtonVisible(showFind);
        }
    }

    public void updateFilter(final String filter) {
        if (this.currentSearchReq != null) {
            this.currentSearchReq.cancel();
            this.currentSearchReq = null;
        }
        if (this.footerView == null) {
            new Handler().postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.FriendListFragment.4
                @Override // java.lang.Runnable
                public void run() {
                    FriendListFragment.this.updateFilter(filter);
                }
            }, 100L);
            return;
        }
        this.preloadedSearch.clear();
        this.moreAvailable = true;
        this.preloadOnReady = false;
        if (filter == null || filter.length() == 0) {
            this.searchQuery = null;
            this.footerView.setVisible(false);
            createSections();
            updateList();
            this.list.setSelection(0);
            this.emptyView.setText(this.isMe ? R.string.no_friends_me : R.string.no_friends);
            this.emptyView.setButtonVisible(this.isMe);
            this.contentView.setEnabled(true);
            return;
        }
        this.contentView.setEnabled(false);
        this.emptyView.setText(R.string.nothing_found);
        this.emptyView.setButtonVisible(false);
        if (!this.multiSelect && this.enableGlobalSearch) {
            this.footerView.setVisible(true);
        }
        this.searchQuery = filter;
        this.list.setFastScrollEnabled(false);
        this.sections.clear();
        Section search = new Section();
        this.sections.add(search);
        search.title = getResources().getString(R.string.search_results);
        Collection<? extends UserProfile> collectionSearch = this.indexer.search(filter);
        search.list = new ArrayList<>();
        search.list.addAll(collectionSearch);
        Section gsearch = new Section();
        gsearch.title = getResources().getString(R.string.search_global);
        gsearch.list = new ArrayList<>();
        this.sections.add(gsearch);
        updateList();
        this.list.setSelection(0);
    }

    public void setShowOnline(boolean s) {
        this.showOnline = s;
        if (s) {
            updateOnline();
            if (this.list != null) {
                this.list.setFastScrollEnabled(false);
                return;
            }
            return;
        }
        createSections();
    }

    public void setUserSections(boolean use) {
        this.useSections = use;
        createSections();
    }

    public void setUserOnline(int uid, int online) {
        for (UserProfile u : this.users) {
            if (u.uid == uid) {
                u.online = online;
                if (!this.showOnline) {
                    updateList();
                    return;
                } else {
                    updateOnline();
                    return;
                }
            }
        }
    }

    public void createSections() {
        int i;
        boolean relation = getArguments() != null && getArguments().getBoolean("relation");
        if (this.useSections && this.sortPref != 0 && !relation) {
            if (this.list != null) {
                this.list.setFastScrollEnabled(true);
            }
            final ArrayList<UserProfile> users = new ArrayList<>();
            users.addAll(this.users);
            if (this.list != null) {
                this.contentView.setEnabled(false);
            }
            Runnable r = new Runnable() { // from class: com.vkontakte.android.fragments.FriendListFragment.5
                @Override // java.lang.Runnable
                public void run() {
                    String str = "";
                    try {
                        FriendListFragment.this.sectionsLock.acquire();
                    } catch (Exception e) {
                    }
                    FriendListFragment.this.creatingSections = true;
                    Log.d("vk", Thread.currentThread().getName() + " Create sections thread start, users size=" + users.size());
                    boolean firstName = FriendListFragment.this.sortPref == 1;
                    Section curSection = null;
                    ArrayList<Section> _sections = new ArrayList<>();
                    if (FriendListFragment.this.showHints) {
                        curSection = new Section();
                        curSection.title = VKApplication.context.getResources().getString(R.string.important_friends);
                        curSection.list = new ArrayList<>();
                        curSection.list.addAll(users.subList(0, Math.min(users.size(), 5)));
                        curSection.shortTitle = "★";
                        _sections.add(curSection);
                    }
                    for (UserProfile p : users) {
                        if (firstName) {
                            p.university = p.firstName + " " + p.lastName;
                        } else {
                            p.university = p.lastName + " " + p.firstName;
                        }
                    }
                    Collections.sort(users, new Comparator<UserProfile>() { // from class: com.vkontakte.android.fragments.FriendListFragment.5.1
                        @Override // java.util.Comparator
                        public int compare(UserProfile lhs, UserProfile rhs) {
                            if (rhs == null || lhs == null || lhs.university == null || rhs.university == null) {
                                return 0;
                            }
                            return lhs.university.compareToIgnoreCase(rhs.university);
                        }
                    });
                    Iterator it2 = users.iterator();
                    while (it2.hasNext()) {
                        ((UserProfile) it2.next()).university = null;
                    }
                    char fc = 0;
                    int offset = 0;
                    for (UserProfile user : users) {
                        if (!firstName) {
                            str = user.lastName;
                        } else {
                            try {
                                str = user.firstName;
                            } catch (Exception e2) {
                                Log.w("vk", e2);
                            }
                        }
                        if (str.charAt(0) != fc) {
                            fc = (firstName ? user.firstName : user.lastName).charAt(0);
                            offset += curSection != null ? curSection.list.size() + 1 : 0;
                            Section curSection2 = new Section();
                            try {
                                curSection2.title = (fc + "").toUpperCase();
                                curSection2.list = new ArrayList<>();
                                curSection2.startPos = offset;
                                _sections.add(curSection2);
                                curSection = curSection2;
                            } catch (Exception e3) {
                                curSection = curSection2;
                                Log.w("vk", e3);
                            }
                        }
                        curSection.list.add(user);
                    }
                    FriendListFragment.this.sections.clear();
                    FriendListFragment.this.sections.addAll(_sections);
                    FriendListFragment.this.updateList();
                    Log.d("vk", Thread.currentThread().getName() + " Create sections done, " + FriendListFragment.this.sections.size());
                    FriendListFragment.this.sectionsLock.release();
                    if (FriendListFragment.this.getActivity() != null) {
                        FriendListFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.FriendListFragment.5.2
                            @Override // java.lang.Runnable
                            public void run() {
                                int i2;
                                if (FriendListFragment.this.emptyView != null) {
                                    EmptyView emptyView = FriendListFragment.this.emptyView;
                                    if (FriendListFragment.this.showOnline) {
                                        i2 = R.string.no_online_friends;
                                    } else {
                                        i2 = FriendListFragment.this.isMe ? R.string.no_friends_me : R.string.no_friends;
                                    }
                                    emptyView.setText(i2);
                                    FriendListFragment.this.emptyView.setButtonVisible(FriendListFragment.this.isMe);
                                }
                                FriendListFragment.this.creatingSections = false;
                                FriendListFragment.this.scrollToTop();
                                if (FriendListFragment.this.list != null) {
                                    FriendListFragment.this.contentView.setEnabled(true);
                                }
                                if (FriendListFragment.this.runAfterInit != null) {
                                    FriendListFragment.this.runAfterInit.run();
                                    FriendListFragment.this.runAfterInit = null;
                                }
                            }
                        });
                    }
                }
            };
            Log.i("vk", "Sections size=" + this.sections.size());
            if (this.sections.size() == 0) {
                new Thread(r).start();
                return;
            } else {
                r.run();
                return;
            }
        }
        if (relation) {
            if (this.list != null) {
                this.list.setFastScrollEnabled(false);
            }
            boolean allowSame = getArguments().getBoolean("show_same_gender");
            boolean myGender = getArguments().getInt("my_gender") == 1;
            Log.d("vk", "same=" + allowSame + ", my=" + myGender);
            Section s = new Section();
            s.list = new ArrayList<>();
            for (UserProfile p : this.users) {
                if (p.f != myGender) {
                    s.list.add(p);
                }
            }
            if (allowSame) {
                for (UserProfile p2 : this.users) {
                    if (p2.f == myGender) {
                        s.list.add(p2);
                    }
                }
            }
            this.sections.clear();
            this.sections.add(s);
            updateList();
            if (this.runAfterInit != null) {
                this.runAfterInit.run();
                this.runAfterInit = null;
                return;
            }
            return;
        }
        if (this.list != null) {
            this.list.setFastScrollEnabled(false);
        }
        Section s2 = new Section();
        s2.list = this.users;
        this.sections.clear();
        this.sections.add(s2);
        updateList();
        if (this.runAfterInit != null) {
            this.runAfterInit.run();
            this.runAfterInit = null;
        }
        if (this.emptyView != null) {
            EmptyView emptyView = this.emptyView;
            if (this.showOnline) {
                i = R.string.no_online_friends;
            } else {
                i = this.isMe ? R.string.no_friends_me : R.string.no_friends;
            }
            emptyView.setText(i);
            this.emptyView.setButtonVisible(this.isMe);
        }
        scrollToTop();
    }

    public void updateOnline() {
        if (this.showOnline) {
            new Thread(new Runnable() { // from class: com.vkontakte.android.fragments.FriendListFragment.6
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        FriendListFragment.this.sectionsLock.acquire();
                    } catch (Exception e) {
                    }
                    Section s = new Section();
                    s.list = new ArrayList<>();
                    for (UserProfile user : FriendListFragment.this.users) {
                        if (user != null && user.online > 0) {
                            s.list.add(user);
                        }
                    }
                    FriendListFragment.this.sections.clear();
                    FriendListFragment.this.sections.add(s);
                    FriendListFragment.this.sectionsLock.release();
                    FriendListFragment.this.updateList();
                }
            }).start();
        }
    }

    protected void beforeSetListAdapter(ListView lv) {
    }

    public void scrollToTop() {
        if (this.list != null) {
            this.list.post(new Runnable() { // from class: com.vkontakte.android.fragments.FriendListFragment.7
                @Override // java.lang.Runnable
                public void run() {
                    FriendListFragment.this.list.setSelection(0);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadMore() {
        if (!this.multiSelect && this.enableGlobalSearch && this.searchQuery != null && this.currentSearchReq == null) {
            if (this.preloadedSearch.size() > 0) {
                this.sections.get(1).list.addAll(this.preloadedSearch);
                this.preloadedSearch.clear();
                updateList();
            } else if (this.sections.get(1).list.size() > 0) {
                this.preloadOnReady = true;
            }
            if (this.moreAvailable && !this.multiSelect) {
                this.currentSearchReq = new UsersSearch(this.searchQuery, this.sections.get(1).list.size(), this.sections.get(1).list.size() == 0 ? 100 : 50).setCallback(new Callback<VKList<UserProfile>>() { // from class: com.vkontakte.android.fragments.FriendListFragment.8
                    @Override // com.vkontakte.android.api.Callback
                    public void success(VKList<UserProfile> results) {
                        try {
                            if (results.size() <= 50) {
                                if (FriendListFragment.this.preloadOnReady) {
                                    ((Section) FriendListFragment.this.sections.get(1)).list.addAll(results);
                                } else {
                                    FriendListFragment.this.preloadedSearch.addAll(results);
                                }
                            } else {
                                ((Section) FriendListFragment.this.sections.get(1)).list.addAll(results.subList(0, 50));
                                FriendListFragment.this.preloadedSearch.addAll(results.subList(50, results.size()));
                            }
                            FriendListFragment.this.updateList();
                            FriendListFragment.this.currentSearchReq = null;
                            if (FriendListFragment.this.preloadOnReady) {
                                FriendListFragment.this.preloadOnReady = false;
                                FriendListFragment.this.loadMore();
                            }
                            FriendListFragment.this.moreAvailable = results.size() > 0;
                            if (FriendListFragment.this.getActivity() != null) {
                                FriendListFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.FriendListFragment.8.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        if (FriendListFragment.this.footerView != null) {
                                            FriendListFragment.this.footerView.setVisible(FriendListFragment.this.moreAvailable);
                                        }
                                    }
                                });
                            }
                        } catch (Exception e) {
                        }
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse error) {
                        FriendListFragment.this.currentSearchReq = null;
                    }
                }).exec();
            }
        }
    }

    public void updateList() {
        if (this.list != null && this.adapter != null) {
            getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.FriendListFragment.9
                @Override // java.lang.Runnable
                public void run() {
                    if (!FriendListFragment.this.showOnline) {
                        Log.i("vk", "updateList: sections=" + FriendListFragment.this.sections.size());
                    }
                    if (FriendListFragment.this.adapter != null) {
                        FriendListFragment.this.adapter.notifyDataSetChanged();
                        FriendListFragment.this.list.requestLayout();
                        FriendListFragment.this.list.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.FriendListFragment.9.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (FriendListFragment.this.imgLoader != null) {
                                    FriendListFragment.this.imgLoader.updateImages();
                                }
                            }
                        }, 100L);
                    }
                }
            });
        }
    }

    public void setSelectionListener(SelectionListener l) {
        this.selListener = l;
    }

    public void setRefreshListener(RefreshListener l) {
        this.refreshListener = l;
    }

    public void runAfterInit(Runnable r) {
        this.runAfterInit = r;
        if (this.sections.size() > 0 && this.sections.get(0).list.size() > 0) {
            r.run();
        }
    }

    private class Section {
        public ArrayList<UserProfile> list;
        public String shortTitle;
        public int startPos;
        public String title;

        private Section() {
            this.shortTitle = null;
        }

        public String toString() {
            return this.shortTitle == null ? this.title : this.shortTitle;
        }
    }

    private class FriendsAdapter extends MultiSectionAdapter implements SectionIndexer {
        private FriendsAdapter() {
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public View getView(int section, int item, View convertView) {
            View view = convertView;
            if (view == null) {
                view = View.inflate(FriendListFragment.this.getActivity(), FriendListFragment.this.multiSelect ? R.layout.friend_list_item_multiselect : R.layout.friend_list_item, null);
            }
            UserProfile user = ((Section) FriendListFragment.this.sections.get(section)).list.get(item);
            ((TextView) view.findViewById(R.id.flist_item_text)).setText(user.fullName);
            view.findViewById(R.id.flist_item_online).setVisibility(user.online > 0 ? 0 : 8);
            ((ImageView) view.findViewById(R.id.flist_item_online)).setImageResource(user.online == 1 ? R.drawable.ic_online : R.drawable.ic_online_mobile);
            if (FriendListFragment.this.imgLoader.isAlreadyLoaded(user.photo)) {
                ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageBitmap(FriendListFragment.this.imgLoader.get(user.photo));
            } else {
                ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageResource(R.drawable.user_placeholder);
            }
            if (FriendListFragment.this.multiSelect) {
                ((ImageView) view.findViewById(R.id.flist_item_check)).setImageResource(FriendListFragment.this.selected.contains(Integer.valueOf(user.uid)) ? R.drawable.checkbox_on : R.drawable.checkbox_off);
            }
            return view;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public String getSectionTitle(int section) {
            return (section < 0 || section >= FriendListFragment.this.sections.size()) ? "" : ((Section) FriendListFragment.this.sections.get(section)).title;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getSectionCount() {
            return FriendListFragment.this.sections.size();
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemCount(int section) {
            if (section >= 0) {
                try {
                    if (section < FriendListFragment.this.sections.size()) {
                        return ((Section) FriendListFragment.this.sections.get(section)).list.size();
                    }
                } catch (ArrayIndexOutOfBoundsException e) {
                    return 0;
                }
            }
            return 0;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public long getItemId(int section, int item) {
            return 0L;
        }

        /* JADX WARN: Removed duplicated region for block: B:13:0x0037  */
        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public boolean isSectionHeaderVisible(int r4) {
            /*
                r3 = this;
                r2 = 0
                if (r4 < 0) goto Lf
                com.vkontakte.android.fragments.FriendListFragment r1 = com.vkontakte.android.fragments.FriendListFragment.this     // Catch: java.lang.ArrayIndexOutOfBoundsException -> L39
                java.util.ArrayList r1 = com.vkontakte.android.fragments.FriendListFragment.access$300(r1)     // Catch: java.lang.ArrayIndexOutOfBoundsException -> L39
                int r1 = r1.size()     // Catch: java.lang.ArrayIndexOutOfBoundsException -> L39
                if (r4 < r1) goto L10
            Lf:
                return r2
            L10:
                com.vkontakte.android.fragments.FriendListFragment r1 = com.vkontakte.android.fragments.FriendListFragment.this     // Catch: java.lang.ArrayIndexOutOfBoundsException -> L39
                java.util.ArrayList r1 = com.vkontakte.android.fragments.FriendListFragment.access$300(r1)     // Catch: java.lang.ArrayIndexOutOfBoundsException -> L39
                java.lang.Object r1 = r1.get(r4)     // Catch: java.lang.ArrayIndexOutOfBoundsException -> L39
                com.vkontakte.android.fragments.FriendListFragment$Section r1 = (com.vkontakte.android.fragments.FriendListFragment.Section) r1     // Catch: java.lang.ArrayIndexOutOfBoundsException -> L39
                java.lang.String r1 = r1.title     // Catch: java.lang.ArrayIndexOutOfBoundsException -> L39
                if (r1 == 0) goto L37
                com.vkontakte.android.fragments.FriendListFragment r1 = com.vkontakte.android.fragments.FriendListFragment.this     // Catch: java.lang.ArrayIndexOutOfBoundsException -> L39
                java.util.ArrayList r1 = com.vkontakte.android.fragments.FriendListFragment.access$300(r1)     // Catch: java.lang.ArrayIndexOutOfBoundsException -> L39
                java.lang.Object r1 = r1.get(r4)     // Catch: java.lang.ArrayIndexOutOfBoundsException -> L39
                com.vkontakte.android.fragments.FriendListFragment$Section r1 = (com.vkontakte.android.fragments.FriendListFragment.Section) r1     // Catch: java.lang.ArrayIndexOutOfBoundsException -> L39
                java.util.ArrayList<com.vkontakte.android.UserProfile> r1 = r1.list     // Catch: java.lang.ArrayIndexOutOfBoundsException -> L39
                int r1 = r1.size()     // Catch: java.lang.ArrayIndexOutOfBoundsException -> L39
                if (r1 <= 0) goto L37
                r1 = 1
            L35:
                r2 = r1
                goto Lf
            L37:
                r1 = r2
                goto L35
            L39:
                r0 = move-exception
                goto Lf
            */
            throw new UnsupportedOperationException("Method not decompiled: com.vkontakte.android.fragments.FriendListFragment.FriendsAdapter.isSectionHeaderVisible(int):boolean");
        }

        @Override // android.widget.SectionIndexer
        public int getPositionForSection(int section) {
            if (section >= FriendListFragment.this.sections.size()) {
                return 0;
            }
            return ((Section) FriendListFragment.this.sections.get(section)).startPos;
        }

        @Override // android.widget.SectionIndexer
        public Object[] getSections() {
            return FriendListFragment.this.sections.toArray(new Section[0]);
        }
    }

    private class FriendsPhotosAdapter extends MultiSectionImageLoaderAdapter {
        private FriendsPhotosAdapter() {
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getSectionCount() {
            return FriendListFragment.this.sections.size();
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getItemCount(int section) {
            return ((Section) FriendListFragment.this.sections.get(section)).list.size();
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public boolean isSectionHeaderVisible(int section) {
            return ((Section) FriendListFragment.this.sections.get(section)).title != null && ((Section) FriendListFragment.this.sections.get(section)).list.size() > 0;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getImageCountForItem(int section, int item) {
            return 1;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public String getImageURL(int section, int item, int image) {
            try {
                return ((Section) FriendListFragment.this.sections.get(section)).list.get(item).photo;
            } catch (Exception e) {
                return null;
            }
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter, com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            int item2;
            View v;
            View vv;
            if (FriendListFragment.this.list != null && (item2 = item + FriendListFragment.this.list.getHeaderViewsCount()) >= FriendListFragment.this.list.getFirstVisiblePosition() && item2 <= FriendListFragment.this.list.getLastVisiblePosition() && (v = FriendListFragment.this.list.getChildAt(item2 - FriendListFragment.this.list.getFirstVisiblePosition())) != null && (vv = v.findViewById(R.id.flist_item_photo)) != null) {
                ((ImageView) vv).setImageBitmap(bitmap);
            }
        }
    }
}
