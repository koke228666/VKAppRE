package com.vkontakte.android.fragments;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.SectionIndexer;
import android.widget.TextView;
import com.vkontakte.android.Global;
import com.vkontakte.android.MultiSectionImageLoaderAdapter;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.SearchIndexer;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Group;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.groups.GroupsSearch;
import com.vkontakte.android.data.Groups;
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
import uk.co.senab.actionbarpulltorefresh.library.ActionBarPullToRefresh;
import uk.co.senab.actionbarpulltorefresh.library.PullToRefreshLayout;
import uk.co.senab.actionbarpulltorefresh.library.listeners.OnRefreshListener;

/* JADX INFO: loaded from: classes.dex */
public class GroupListFragment extends VKFragment implements OnRefreshListener {
    private FriendsAdapter adapter;
    private PullToRefreshLayout contentView;
    private APIRequest currentSearchReq;
    private EmptyView emptyView;
    private LoadMoreFooterView footerView;
    private ListImageLoaderWrapper imgLoader;
    private boolean isMe;
    private PinnedHeaderListView list;
    private Runnable runAfterInit;
    private SelectionListener selListener;
    private ArrayList<Section> sections = new ArrayList<>();
    private ArrayList<Group> groups = new ArrayList<>();
    private boolean showOnline = false;
    private boolean showHints = true;
    private SearchIndexer<Group> indexer = new SearchIndexer<>();
    private String searchQuery = null;
    private ArrayList<Group> preloadedSearch = new ArrayList<>();
    private boolean preloadOnReady = false;
    private boolean moreAvailable = true;
    private boolean useSections = true;

    public interface SelectionListener {
        void onItemSelected(Group group);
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
        this.contentView.addView(this.list);
        this.list.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.vkontakte.android.fragments.GroupListFragment.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> arg0, View arg1, int pos, long arg3) {
                int[] s = GroupListFragment.this.adapter.resolveIndex(pos - GroupListFragment.this.list.getHeaderViewsCount());
                int uid = ((Section) GroupListFragment.this.sections.get(s[0])).list.get(s[1]).id;
                if (GroupListFragment.this.selListener != null) {
                    for (Group p : GroupListFragment.this.groups) {
                        if (p.id == uid) {
                            GroupListFragment.this.selListener.onItemSelected(p);
                            return;
                        }
                    }
                }
                Bundle args = new Bundle();
                args.putInt("id", -uid);
                Navigate.to("ProfileFragment", args, GroupListFragment.this.getActivity());
            }
        });
        this.emptyView = EmptyView.create(getActivity());
        this.contentView.addView(this.emptyView);
        this.list.setEmptyView(this.emptyView);
        this.emptyView.setButtonText(R.string.empty_find_groups);
        this.emptyView.setOnBtnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.GroupListFragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Navigate.to("SuggestionsRecommendationsFragment", new Bundle(), GroupListFragment.this.getActivity());
            }
        });
        this.imgLoader = new ListImageLoaderWrapper(new FriendsPhotosAdapter(), this.list, new ListImageLoaderWrapper.Listener() { // from class: com.vkontakte.android.fragments.GroupListFragment.3
            @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
            public void onScrolledToLastItem() {
                GroupListFragment.this.loadMore();
            }

            @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
            public void onScrollStopped() {
            }

            @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
            public void onScrollStarted() {
                Activity act = GroupListFragment.this.getActivity();
                if (act.getCurrentFocus() != null) {
                    InputMethodManager imm = (InputMethodManager) act.getSystemService("input_method");
                    imm.hideSoftInputFromWindow(act.getCurrentFocus().getWindowToken(), 2);
                    act.getCurrentFocus().clearFocus();
                }
            }
        });
        EmptyView emptyView = this.emptyView;
        if (this.showHints) {
            i = R.string.no_events;
        } else {
            i = this.isMe ? R.string.no_groups_me : R.string.no_groups;
        }
        emptyView.setText(i);
        this.emptyView.setButtonVisible(!this.showHints && this.isMe);
        ActionBarPullToRefresh.from(getActivity()).allChildrenArePullable().listener(this).setup(this.contentView);
        return this.contentView;
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onDestroyView() {
        this.list = null;
        this.adapter = null;
        this.imgLoader = null;
        this.footerView = null;
        this.emptyView = null;
        this.contentView = null;
        super.onDestroyView();
    }

    public void updateList() {
        if (getActivity() != null) {
            getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.GroupListFragment.4
                @Override // java.lang.Runnable
                public void run() {
                    if (GroupListFragment.this.adapter != null) {
                        GroupListFragment.this.adapter.notifyDataSetChanged();
                    }
                }
            });
            if (this.list != null) {
                this.list.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.GroupListFragment.5
                    @Override // java.lang.Runnable
                    public void run() {
                        if (GroupListFragment.this.imgLoader != null) {
                            GroupListFragment.this.imgLoader.updateImages();
                        }
                    }
                }, 100L);
            }
        }
    }

    public void runAfterInit(Runnable r) {
        this.runAfterInit = r;
    }

    public void setSelectionListener(SelectionListener l) {
        this.selListener = l;
    }

    private class Section {
        public ArrayList<Group> list;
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

    public void setData(ArrayList<Group> l, boolean showHints, boolean me) {
        int i;
        this.isMe = me;
        this.groups.clear();
        this.groups.addAll(l);
        this.indexer.bind(this.groups);
        this.indexer.build();
        this.showHints = showHints;
        createSections();
        if (this.list != null) {
            if (this.contentView.isRefreshing()) {
                this.contentView.setRefreshComplete();
            }
            updateList();
            EmptyView emptyView = this.emptyView;
            if (showHints) {
                i = R.string.no_events;
            } else {
                i = me ? R.string.no_groups_me : R.string.no_groups;
            }
            emptyView.setText(i);
            this.emptyView.setButtonVisible(!showHints && me);
        }
    }

    public void updateFilter(final String filter) {
        int i;
        if (this.currentSearchReq != null) {
            this.currentSearchReq.cancel();
            this.currentSearchReq = null;
        }
        if (this.footerView == null) {
            new Handler().postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.GroupListFragment.6
                @Override // java.lang.Runnable
                public void run() {
                    GroupListFragment.this.updateFilter(filter);
                }
            }, 100L);
            return;
        }
        if (!this.contentView.isRefreshing()) {
            this.preloadedSearch.clear();
            this.moreAvailable = true;
            this.preloadOnReady = false;
            if (filter == null || filter.length() == 0) {
                this.searchQuery = null;
                this.footerView.setVisible(false);
                createSections();
                updateList();
                this.list.setSelection(0);
                EmptyView emptyView = this.emptyView;
                if (this.showHints) {
                    i = R.string.no_events;
                } else {
                    i = this.isMe ? R.string.no_groups_me : R.string.no_groups;
                }
                emptyView.setText(i);
                this.emptyView.setButtonVisible(!this.showHints && this.isMe);
                this.contentView.setEnabled(true);
                return;
            }
            this.contentView.setEnabled(false);
            this.emptyView.setButtonVisible(false);
            this.emptyView.setText(R.string.nothing_found);
            this.footerView.setVisible(true);
            this.searchQuery = filter;
            this.list.setFastScrollEnabled(false);
            this.sections.clear();
            Section search = new Section();
            this.sections.add(search);
            search.title = getResources().getString(R.string.search_results);
            Collection<? extends Group> collectionSearch = this.indexer.search(filter);
            search.list = new ArrayList<>();
            search.list.addAll(collectionSearch);
            Section gsearch = new Section();
            gsearch.title = getResources().getString(R.string.search_global);
            gsearch.list = new ArrayList<>();
            this.sections.add(gsearch);
            updateList();
            this.list.setSelection(0);
        }
    }

    public void setUserSections(boolean use) {
        this.useSections = use;
        createSections();
    }

    public void createSections() {
        if (this.showHints) {
            Collections.sort(this.groups, new Comparator<Group>() { // from class: com.vkontakte.android.fragments.GroupListFragment.7
                @Override // java.util.Comparator
                public int compare(Group lhs, Group rhs) {
                    return lhs.startTime == rhs.startTime ? lhs.id > rhs.id ? 1 : -1 : lhs.startTime <= rhs.startTime ? -1 : 1;
                }
            });
            int now = TimeUtils.getCurrentTime();
            Section future = new Section();
            future.list = new ArrayList<>();
            future.title = VKApplication.context.getResources().getString(R.string.groups_upcoming_events);
            Section past = new Section();
            past.list = new ArrayList<>();
            past.title = VKApplication.context.getResources().getString(R.string.groups_past_events);
            for (Group g : this.groups) {
                if (g.startTime > now) {
                    future.list.add(g);
                } else {
                    past.list.add(0, g);
                }
            }
            this.sections.clear();
            if (future.list.size() > 0) {
                this.sections.add(future);
            }
            if (past.list.size() > 0) {
                this.sections.add(past);
            }
        } else {
            Section s = new Section();
            s.list = this.groups;
            this.sections.clear();
            this.sections.add(s);
        }
        if (this.runAfterInit != null) {
            this.runAfterInit.run();
            this.runAfterInit = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadMore() {
        if (this.searchQuery != null && this.currentSearchReq == null) {
            if (this.preloadedSearch.size() > 0) {
                this.sections.get(1).list.addAll(this.preloadedSearch);
                this.preloadedSearch.clear();
                updateList();
            } else if (this.sections.get(1).list.size() > 0) {
                this.preloadOnReady = true;
            }
            if (this.moreAvailable) {
                this.currentSearchReq = new GroupsSearch(this.searchQuery, this.sections.get(1).list.size(), this.sections.get(1).list.size() == 0 ? 100 : 50).setCallback(new SimpleCallback<VKList<Group>>(this) { // from class: com.vkontakte.android.fragments.GroupListFragment.8
                    @Override // com.vkontakte.android.api.Callback
                    public void success(VKList<Group> results) {
                        try {
                            if (results.size() <= 50) {
                                if (GroupListFragment.this.preloadOnReady) {
                                    ((Section) GroupListFragment.this.sections.get(1)).list.addAll(results);
                                } else {
                                    GroupListFragment.this.preloadedSearch.addAll(results);
                                }
                            } else {
                                ((Section) GroupListFragment.this.sections.get(1)).list.addAll(results.subList(0, 50));
                                GroupListFragment.this.preloadedSearch.addAll(results.subList(50, results.size()));
                            }
                            GroupListFragment.this.updateList();
                            GroupListFragment.this.currentSearchReq = null;
                            if (GroupListFragment.this.preloadOnReady) {
                                GroupListFragment.this.preloadOnReady = false;
                                GroupListFragment.this.loadMore();
                            }
                            GroupListFragment.this.moreAvailable = results.size() > 0;
                            if (GroupListFragment.this.getActivity() != null) {
                                GroupListFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.GroupListFragment.8.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        GroupListFragment.this.footerView.setVisible(GroupListFragment.this.moreAvailable);
                                    }
                                });
                            } else {
                                return;
                            }
                        } catch (Exception e) {
                        }
                        if (GroupListFragment.this.list != null && GroupListFragment.this.contentView.isRefreshing()) {
                            GroupListFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.GroupListFragment.8.2
                                @Override // java.lang.Runnable
                                public void run() {
                                    GroupListFragment.this.contentView.setRefreshComplete();
                                }
                            });
                        }
                    }

                    @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse error) {
                        GroupListFragment.this.currentSearchReq = null;
                        if (GroupListFragment.this.getActivity() != null) {
                            super.fail(error);
                            if (GroupListFragment.this.list != null && GroupListFragment.this.contentView.isRefreshing()) {
                                GroupListFragment.this.contentView.setRefreshComplete();
                            }
                        }
                    }
                }).exec();
            }
        }
    }

    @Override // uk.co.senab.actionbarpulltorefresh.library.listeners.OnRefreshListener
    public void onRefreshStarted(View view) {
        if (this.searchQuery != null) {
            updateFilter(this.searchQuery);
        } else {
            Groups.reload(true);
        }
    }

    private class FriendsAdapter extends MultiSectionAdapter implements SectionIndexer {
        private FriendsAdapter() {
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public View getView(int section, int item, View convertView) {
            View view = convertView;
            if (view == null) {
                view = View.inflate(GroupListFragment.this.getActivity(), R.layout.friend_list_item_subtitle, null);
            }
            Group grp = ((Section) GroupListFragment.this.sections.get(section)).list.get(item);
            ((TextView) view.findViewById(R.id.flist_item_text)).setText(grp.name);
            String subtitle = "";
            if (grp.type == 0) {
                switch (grp.isClosed) {
                    case 0:
                        subtitle = GroupListFragment.this.getResources().getString(R.string.open_group);
                        break;
                    case 1:
                        subtitle = GroupListFragment.this.getResources().getString(R.string.closed_group);
                        break;
                    case 2:
                        subtitle = GroupListFragment.this.getResources().getString(R.string.private_group);
                        break;
                }
            } else if (grp.type == 2) {
                subtitle = GroupListFragment.this.getResources().getString(R.string.public_page);
            } else if (grp.type == 1) {
                subtitle = TimeUtils.langDate(grp.startTime);
            }
            ((TextView) view.findViewById(R.id.flist_item_subtext)).setText(subtitle);
            view.findViewById(R.id.flist_item_online).setVisibility(8);
            if (GroupListFragment.this.imgLoader.isAlreadyLoaded(grp.photo)) {
                ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageBitmap(GroupListFragment.this.imgLoader.get(grp.photo));
            } else {
                ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageResource(R.drawable.group_placeholder);
            }
            return view;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public String getSectionTitle(int section) {
            return ((Section) GroupListFragment.this.sections.get(section)).title;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getSectionCount() {
            return GroupListFragment.this.sections.size();
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemCount(int section) {
            return ((Section) GroupListFragment.this.sections.get(section)).list.size();
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public long getItemId(int section, int item) {
            return 0L;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public boolean isSectionHeaderVisible(int section) {
            return ((Section) GroupListFragment.this.sections.get(section)).title != null && ((Section) GroupListFragment.this.sections.get(section)).list.size() > 0;
        }

        @Override // android.widget.SectionIndexer
        public int getPositionForSection(int section) {
            if (section >= GroupListFragment.this.sections.size()) {
                return 0;
            }
            return ((Section) GroupListFragment.this.sections.get(section)).startPos;
        }

        @Override // android.widget.SectionIndexer
        public Object[] getSections() {
            return GroupListFragment.this.sections.toArray(new Section[0]);
        }
    }

    private class FriendsPhotosAdapter extends MultiSectionImageLoaderAdapter {
        private FriendsPhotosAdapter() {
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getSectionCount() {
            return GroupListFragment.this.sections.size();
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getItemCount(int section) {
            return ((Section) GroupListFragment.this.sections.get(section)).list.size();
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public boolean isSectionHeaderVisible(int section) {
            return ((Section) GroupListFragment.this.sections.get(section)).title != null && ((Section) GroupListFragment.this.sections.get(section)).list.size() > 0;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getImageCountForItem(int section, int item) {
            return 1;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public String getImageURL(int section, int item, int image) {
            try {
                return ((Section) GroupListFragment.this.sections.get(section)).list.get(item).photo;
            } catch (Exception e) {
                return null;
            }
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter, com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            int item2;
            View v;
            View vv;
            if (GroupListFragment.this.list != null && (item2 = item + GroupListFragment.this.list.getHeaderViewsCount()) >= GroupListFragment.this.list.getFirstVisiblePosition() && item2 <= GroupListFragment.this.list.getLastVisiblePosition() && (v = GroupListFragment.this.list.getChildAt(item2 - GroupListFragment.this.list.getFirstVisiblePosition())) != null && (vv = v.findViewById(R.id.flist_item_photo)) != null) {
                ((ImageView) vv).setImageBitmap(bitmap);
            }
        }
    }
}
