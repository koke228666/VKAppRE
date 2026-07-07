package com.vkontakte.android.fragments;

import android.app.ActionBar;
import android.app.Activity;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.TranslateAnimation;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import com.facebook.AppEventsConstants;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.NewPostActivity;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.NewsfeedList;
import com.vkontakte.android.R;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.newsfeed.NewsfeedGet;
import com.vkontakte.android.api.newsfeed.NewsfeedGetLists;
import com.vkontakte.android.cache.NewsfeedCache;
import com.vkontakte.android.data.Analytics;
import com.vkontakte.android.data.Posts;
import com.vkontakte.android.data.VKFromList;
import com.vkontakte.android.data.VKList;
import com.vkontakte.android.ui.NavigationSpinnerAdapter;
import com.vkontakte.android.ui.OverlayTextView;
import com.vkontakte.android.ui.StubListAdapter;
import com.vkontakte.android.ui.posts.PostDisplayItem;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class NewsFragment extends PostListFragment {
    private boolean firstNav;
    private String from;
    private int listID;
    private ArrayAdapter<String> navAdapter;
    private String newFrom;
    private APIRequest newNewsReq;
    private OverlayTextView newPostsBtn;
    private int prevNavItem;
    private ArrayList<NewsfeedList> lists = new ArrayList<>();
    private ArrayList<NewsEntry> newNews = new ArrayList<>();
    private boolean needSetSelection = false;
    private boolean clearForNew = false;
    private ActionBar.OnNavigationListener navListener = new ActionBar.OnNavigationListener() { // from class: com.vkontakte.android.fragments.NewsFragment.1
        @Override // android.app.ActionBar.OnNavigationListener
        public boolean onNavigationItemSelected(int itemPosition, long itemId) {
            if (NewsFragment.this.firstNav) {
                NewsFragment.this.firstNav = false;
            } else {
                if (itemPosition == 0) {
                    NewsFragment.this.getActivity().getSharedPreferences(null, 0).edit().putInt("feed_list", 0).commit();
                    NewsFragment.this.setList(0);
                }
                if (itemPosition == 1) {
                    NewsFragment.this.getActivity().getSharedPreferences(null, 0).edit().putInt("feed_list", -1).commit();
                    NewsFragment.this.setList(-1);
                }
                if (itemPosition == 2) {
                    NewsFragment.this.getActivity().getSharedPreferences(null, 0).edit().putInt("feed_list", -2).commit();
                    NewsFragment.this.setList(-2);
                }
                if (itemPosition == 3) {
                    NewsFragment.this.getActivity().getSharedPreferences(null, 0).edit().putInt("feed_list", -3).commit();
                    NewsFragment.this.setList(-3);
                }
                if (itemPosition == 4) {
                    NewsFragment.this.getActivity().getActionBar().setSelectedNavigationItem(NewsFragment.this.prevNavItem);
                    Navigate.to("NewsSearchFragment", new Bundle(), NewsFragment.this.getActivity());
                } else {
                    NewsFragment.this.prevNavItem = itemPosition;
                }
                if (itemPosition > 4) {
                    int lid = ((NewsfeedList) NewsFragment.this.lists.get(itemPosition - 5)).id;
                    NewsFragment.this.getActivity().getSharedPreferences(null, 0).edit().putInt("feed_list", lid).commit();
                    NewsFragment.this.setList(lid);
                }
            }
            return false;
        }
    };

    public boolean setList(int id) {
        if (id == this.listID) {
            return false;
        }
        if (id != -9000) {
            this.listID = id;
        }
        cancelLoading();
        showProgress();
        this.refreshing = true;
        loadData();
        this.newNews.clear();
        updateNewPostsBtn();
        if (this.emptyView == null) {
            return true;
        }
        updateEmptyLabel();
        return true;
    }

    private void updateEmptyLabel() {
        switch (this.listID) {
            case -3:
                this.emptyView.setText(R.string.no_news_groups);
                this.emptyView.setButtonText(R.string.empty_find_groups);
                this.emptyView.setButtonVisible(true);
                break;
            case -2:
                this.emptyView.setText(R.string.no_news_friends);
                this.emptyView.setButtonText(R.string.find_friends);
                this.emptyView.setButtonVisible(true);
                break;
            case -1:
                this.emptyView.setText(R.string.no_news_recommendations);
                this.emptyView.setButtonVisible(false);
                break;
            case 0:
                this.emptyView.setText(R.string.no_news_all);
                this.emptyView.setButtonText(R.string.find_friends);
                this.emptyView.setButtonVisible(true);
                break;
            default:
                this.emptyView.setText(R.string.no_news_list);
                this.emptyView.setButtonVisible(false);
                break;
        }
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected void onEmptyViewBtnClick() {
        switch (this.listID) {
            case -3:
                Navigate.to("SuggestionsRecommendationsFragment", new Bundle(), getActivity());
                break;
            case -2:
            case 0:
                Navigate.to("SuggestionsFriendsFragment", new Bundle(), getActivity());
                break;
        }
    }

    public int getList() {
        return this.listID;
    }

    @Override // com.vkontakte.android.fragments.PostListFragment
    protected String getReferer() {
        return "news";
    }

    @Override // com.vkontakte.android.fragments.PostListFragment
    protected boolean canAddPost(NewsEntry post) {
        return post.ownerID == post.userID;
    }

    @Override // com.vkontakte.android.fragments.PostListFragment, com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(final Activity act) {
        this.firstNav = true;
        this.navAdapter = new NavigationSpinnerAdapter(act);
        this.navAdapter.add(getString(R.string.newsfeed));
        this.navAdapter.add(getString(R.string.recommendations));
        this.navAdapter.add(getString(R.string.friends));
        this.navAdapter.add(getString(R.string.groups));
        this.navAdapter.add(getString(R.string.search));
        this.navAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        new Thread(new Runnable() { // from class: com.vkontakte.android.fragments.NewsFragment.2
            @Override // java.lang.Runnable
            public void run() {
                NewsFragment.this.lists.addAll(NewsfeedCache.getLists());
                act.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.NewsFragment.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        for (NewsfeedList list : NewsFragment.this.lists) {
                            NewsFragment.this.navAdapter.add(list.title);
                        }
                        NewsFragment.this.updateLists();
                        if (NewsFragment.this.getActivity() != null) {
                            int lid = act.getSharedPreferences(null, 0).getInt("feed_list", 0);
                            if (lid == -1) {
                                act.getActionBar().setSelectedNavigationItem(1);
                            }
                            if (lid == -2) {
                                act.getActionBar().setSelectedNavigationItem(2);
                            }
                            if (lid == -3) {
                                act.getActionBar().setSelectedNavigationItem(3);
                            }
                            int i = 5;
                            for (NewsfeedList list2 : NewsFragment.this.lists) {
                                if (list2.id == lid) {
                                    act.getActionBar().setSelectedNavigationItem(i);
                                    return;
                                }
                                i++;
                            }
                        }
                    }
                });
            }
        }).start();
        int lid = act.getSharedPreferences(null, 0).getInt("feed_list", 0);
        this.listID = lid;
        if (this.emptyView != null) {
            updateEmptyLabel();
        }
        setHasOptionsMenu(true);
        super.onAttach(act);
    }

    @Override // com.vkontakte.android.fragments.PostListFragment, com.vkontakte.android.fragments.ContainerFragment, android.app.DialogFragment, android.app.Fragment
    public void onDetach() {
        int abId = Resources.getSystem().getIdentifier("action_bar_container", "id", "android");
        View actionBarView = getActivity().findViewById(abId);
        if (actionBarView != null) {
            actionBarView.setOnClickListener(null);
        }
        getActivity().getActionBar().setNavigationMode(0);
        getActivity().getActionBar().setListNavigationCallbacks(StubListAdapter.getInstance(), null);
        getActivity().getActionBar().setDisplayShowTitleEnabled(true);
        super.onDetach();
    }

    @Override // com.vkontakte.android.fragments.VKFragment, android.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        getActivity().getActionBar().setNavigationMode(1);
        getActivity().getActionBar().setListNavigationCallbacks(this.navAdapter, this.navListener);
        getActivity().getActionBar().setDisplayShowTitleEnabled(false);
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment, android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle state) {
        View v = super.onCreateView(inflater, parent, state);
        updateEmptyLabel();
        if (this.needSetSelection) {
            this.needSetSelection = false;
            this.list.setSelectionFromTop(Posts.feedItem, Posts.feedItemOffset);
        }
        this.newPostsBtn = new OverlayTextView(getActivity());
        this.newPostsBtn.setTextColor(-12607520);
        this.newPostsBtn.setTextSize(16.0f);
        this.newPostsBtn.setBackgroundResource(R.drawable.bg_panel_new_posts);
        this.newPostsBtn.setGravity(17);
        this.newPostsBtn.setVisibility(4);
        this.newPostsBtn.setOverlay(R.drawable.highlight);
        this.newPostsBtn.setPadOverlay(true);
        this.newPostsBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.NewsFragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v2) {
                NewsFragment.this.showNew();
            }
        });
        this.contentWrap.addView(this.newPostsBtn, new FrameLayout.LayoutParams(-1, -2, 48));
        updateNewPostsBtn();
        return v;
    }

    @Override // com.vkontakte.android.fragments.PostListFragment
    protected boolean canHideFromFeed() {
        return this.listID == 0 || this.listID == -2 || this.listID == -3;
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment, com.vkontakte.android.fragments.BaseListFragment, android.app.DialogFragment, android.app.Fragment
    public void onDestroyView() {
        Posts.feed.clear();
        Posts.feed.addAll(this.data);
        Posts.preloadedFeed.clear();
        Posts.preloadedFeed.addAll(this.preloadedData);
        Posts.feedItem = this.list.getFirstVisiblePosition();
        Posts.feedItemOffset = this.list.getChildCount() > 0 ? this.list.getChildAt(0).getTop() : 0;
        Posts.feedFrom = this.from;
        Posts.newNews = this.newNews;
        Posts.newNewsFrom = this.newFrom;
        Posts.feedClearForNew = this.clearForNew;
        this.newPostsBtn = null;
        super.onDestroyView();
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.newsfeed, menu);
        setFloatingMenuItem(menu.findItem(R.id.newpost));
    }

    @Override // android.app.Fragment, com.vkontakte.android.ui.FABHelper.OnOptionItemSelectedListener
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() != R.id.newpost) {
            return false;
        }
        startActivity(new Intent(getActivity(), (Class<?>) NewPostActivity.class));
        return true;
    }

    @Override // com.vkontakte.android.fragments.PostListFragment, android.app.Fragment
    public void onResume() {
        super.onResume();
        Analytics.updateDeviceID(new Runnable() { // from class: com.vkontakte.android.fragments.NewsFragment.4
            @Override // java.lang.Runnable
            public void run() {
                if (NewsfeedCache.hasEntries(VKApplication.context) && PreferenceManager.getDefaultSharedPreferences(VKApplication.context).getBoolean("refreshOnOpen", true)) {
                    if (NewsFragment.this.getArguments() == null || !NewsFragment.this.getArguments().containsKey("owner_id")) {
                        NewsFragment.this.preloadNew();
                    }
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateLists() {
        new NewsfeedGetLists().setCallback(new SimpleCallback<VKList<NewsfeedList>>() { // from class: com.vkontakte.android.fragments.NewsFragment.5
            @Override // com.vkontakte.android.api.Callback
            public void success(VKList<NewsfeedList> rlists) {
                if (NewsFragment.this.getActivity() != null) {
                    NewsFragment.this.navAdapter.clear();
                    NewsFragment.this.navAdapter.add(NewsFragment.this.getString(R.string.newsfeed));
                    NewsFragment.this.navAdapter.add(NewsFragment.this.getString(R.string.recommendations));
                    NewsFragment.this.navAdapter.add(NewsFragment.this.getString(R.string.friends));
                    NewsFragment.this.navAdapter.add(NewsFragment.this.getString(R.string.groups));
                    NewsFragment.this.navAdapter.add(NewsFragment.this.getString(R.string.search));
                    NewsFragment.this.lists.clear();
                    NewsFragment.this.lists.addAll(rlists);
                    for (NewsfeedList list : NewsFragment.this.lists) {
                        NewsFragment.this.navAdapter.add(list.title);
                    }
                    NewsfeedCache.setLists(rlists);
                }
            }
        }).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateNewPostsBtn() {
        if (this.newPostsBtn != null) {
            boolean curState = this.newPostsBtn.getVisibility() == 0;
            boolean newState = this.newNews.size() > 0;
            if (this.newNews.size() > 0) {
                if (this.clearForNew) {
                    this.newPostsBtn.setText(R.string.new_posts);
                } else {
                    this.newPostsBtn.setText(getResources().getQuantityString(R.plurals.new_posts, this.newNews.size(), Integer.valueOf(this.newNews.size())));
                }
            }
            if (curState != newState) {
                if (newState) {
                    TranslateAnimation anim = new TranslateAnimation(0.0f, 0.0f, 0.0f, Global.scale(39.0f));
                    anim.setDuration(300L);
                    anim.setInterpolator(new DecelerateInterpolator());
                    anim.setFillAfter(true);
                    anim.setAnimationListener(new Animation.AnimationListener() { // from class: com.vkontakte.android.fragments.NewsFragment.6
                        @Override // android.view.animation.Animation.AnimationListener
                        public void onAnimationStart(Animation animation) {
                        }

                        @Override // android.view.animation.Animation.AnimationListener
                        public void onAnimationRepeat(Animation animation) {
                        }

                        @Override // android.view.animation.Animation.AnimationListener
                        public void onAnimationEnd(Animation animation) {
                            NewsFragment.this.list.clearAnimation();
                            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, -1, 80);
                            lp.topMargin = Global.scale(39.0f);
                            NewsFragment.this.list.setLayoutParams(lp);
                        }
                    });
                    this.list.startAnimation(anim);
                    this.newPostsBtn.setVisibility(0);
                    TranslateAnimation ba = new TranslateAnimation(0.0f, 0.0f, Global.scale(-39.0f), 0.0f);
                    ba.setDuration(300L);
                    ba.setInterpolator(new DecelerateInterpolator());
                    this.newPostsBtn.startAnimation(ba);
                    return;
                }
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, -1);
                lp.topMargin = 0;
                this.list.setLayoutParams(lp);
                TranslateAnimation anim2 = new TranslateAnimation(0.0f, 0.0f, Global.scale(39.0f), 0.0f);
                anim2.setDuration(300L);
                anim2.setInterpolator(new DecelerateInterpolator());
                this.list.startAnimation(anim2);
                TranslateAnimation ba2 = new TranslateAnimation(0.0f, 0.0f, 0.0f, Global.scale(-39.0f));
                ba2.setDuration(300L);
                ba2.setInterpolator(new DecelerateInterpolator());
                ba2.setAnimationListener(new Animation.AnimationListener() { // from class: com.vkontakte.android.fragments.NewsFragment.7
                    @Override // android.view.animation.Animation.AnimationListener
                    public void onAnimationStart(Animation animation) {
                    }

                    @Override // android.view.animation.Animation.AnimationListener
                    public void onAnimationRepeat(Animation animation) {
                    }

                    @Override // android.view.animation.Animation.AnimationListener
                    public void onAnimationEnd(Animation animation) {
                        NewsFragment.this.newPostsBtn.clearAnimation();
                        NewsFragment.this.newPostsBtn.setVisibility(4);
                    }
                });
                this.newPostsBtn.startAnimation(ba2);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Type inference incomplete: some casts might be missing */
    public void showNew() {
        if (this.clearForNew) {
            this.data.clear();
            this.preloadedData.clear();
            this.items.clear();
            this.data.addAll(this.newNews.subList(0, Math.min(10, this.newNews.size())));
            ArrayList arrayList = new ArrayList();
            appendItems(this.data);
            this.items.addAll(0, arrayList);
            if (this.newNews.size() > 10) {
                this.preloadedData.addAll(this.newNews.subList(10, this.newNews.size()));
            }
            updateList();
            this.list.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.NewsFragment.8
                @Override // java.lang.Runnable
                public void run() {
                    NewsFragment.this.list.setSelectionFromTop(0, 0);
                    NewsFragment.this.imgLoader.updateImages();
                }
            }, 200L);
            getActivity().getSharedPreferences("news", 0).edit().putString("feed_from", this.newFrom).commit();
            this.from = this.newFrom;
            final ArrayList arrayList2 = new ArrayList();
            arrayList2.addAll(this.newNews);
            this.newNews.clear();
            new Thread(new Runnable() { // from class: com.vkontakte.android.fragments.NewsFragment.9
                @Override // java.lang.Runnable
                public void run() {
                    NewsfeedCache.replace(arrayList2, NewsFragment.this.getActivity());
                }
            }).start();
            updateNewPostsBtn();
            return;
        }
        ArrayList arrayList3 = new ArrayList();
        int currentTime = TimeUtils.getCurrentTime();
        int i = (currentTime - (currentTime % 86400)) + 14400;
        ArrayList arrayList4 = new ArrayList();
        ArrayList arrayList5 = new ArrayList();
        for (NewsEntry newsEntry : this.newNews) {
            if (newsEntry.time < i) {
                break;
            }
            if (newsEntry.type == 6) {
                arrayList4.add(Integer.valueOf(newsEntry.ownerID));
            }
            if (newsEntry.type == 7) {
                arrayList5.add(Integer.valueOf(newsEntry.ownerID));
            }
        }
        for (NewsEntry t : this.data) {
            if (t.time < i) {
                break;
            }
            if (t.type == 6 && arrayList4.contains(Integer.valueOf(t.ownerID))) {
                arrayList3.add(t);
            }
            if (t.type == 7 && arrayList5.contains(Integer.valueOf(t.ownerID))) {
                arrayList3.add(t);
            }
        }
        if (arrayList3.size() > 0) {
            this.data.removeAll(arrayList3);
            Iterator<PostDisplayItem> it2 = this.items.iterator();
            while (it2.hasNext()) {
                PostDisplayItem next = it2.next();
                Iterator it3 = arrayList3.iterator();
                while (true) {
                    if (it3.hasNext()) {
                        NewsEntry newsEntry2 = (NewsEntry) it3.next();
                        if (newsEntry2.ownerID == next.postOwnerID && newsEntry2.postID == next.postID) {
                            it2.remove();
                            break;
                        }
                    }
                }
            }
        }
        this.data.addAll(0, this.newNews);
        prependItems(this.newNews);
        updateList();
        this.list.post(new Runnable() { // from class: com.vkontakte.android.fragments.NewsFragment.10
            @Override // java.lang.Runnable
            public void run() {
                if (NewsFragment.this.list != null) {
                    NewsFragment.this.list.setSelectionFromTop(0, 0);
                    NewsFragment.this.imgLoader.updateImages();
                }
            }
        });
        final ArrayList arrayList6 = new ArrayList();
        arrayList6.addAll(this.newNews);
        this.newNews.clear();
        new Thread(new Runnable() { // from class: com.vkontakte.android.fragments.NewsFragment.11
            @Override // java.lang.Runnable
            public void run() {
                for (Object e : arrayList6) {
                    NewsfeedCache.add((NewsEntry) e, NewsFragment.this.getActivity());
                }
            }
        }).start();
        updateNewPostsBtn();
    }

    public void preloadNew() {
        if ((this.errorView == null || this.errorView.getVisibility() != 0) && getActivity() != null) {
            getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.NewsFragment.12
                @Override // java.lang.Runnable
                public void run() {
                    NewsFragment.this.updateNewPostsBtn();
                }
            });
            this.newNewsReq = new NewsfeedGet("", 20, false, this.listID).setCallback(new Callback<VKFromList<NewsEntry>>() { // from class: com.vkontakte.android.fragments.NewsFragment.13
                @Override // com.vkontakte.android.api.Callback
                public void success(VKFromList<NewsEntry> rnews) {
                    NewsFragment.this.newNewsReq = null;
                    NewsFragment.this.newFrom = rnews.from();
                    NewsFragment.this.newNews.clear();
                    int numNew = 0;
                    boolean found = false;
                    for (NewsEntry e : rnews) {
                        Iterator it2 = NewsFragment.this.data.iterator();
                        while (true) {
                            if (!it2.hasNext()) {
                                break;
                            }
                            NewsEntry ne = (NewsEntry) it2.next();
                            if (e.type == ne.type && e.postID == ne.postID && e.ownerID == ne.ownerID) {
                                Log.i("vk", "Found intersection, numNew=" + numNew);
                                found = true;
                                break;
                            }
                        }
                        if (found) {
                            break;
                        }
                        numNew++;
                        NewsFragment.this.newNews.add(e);
                    }
                    if (!found) {
                        Log.i("vk", "Not found intersection :(");
                    }
                    NewsFragment.this.clearForNew = !found;
                    NewsFragment.this.updateNewPostsBtn();
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                    NewsFragment.this.newNewsReq = null;
                }
            }).exec(getActivity());
        }
    }

    /* JADX WARN: Type inference incomplete: some casts might be missing */
    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(final int i, int i2) {
        if (i == 0 && !this.refreshing && this.data.size() == 0) {
            if (Posts.feed.size() > 0) {
                this.data.addAll(Posts.feed);
                appendItems(Posts.feed);
                this.preloadedData.addAll(Posts.preloadedFeed);
                this.loaded = true;
                this.moreAvailable = true;
                this.dataLoading = false;
                showContent();
                if (this.list != null) {
                    this.list.setSelectionFromTop(Posts.feedItem, Posts.feedItemOffset);
                } else {
                    this.needSetSelection = true;
                }
                this.from = Posts.feedFrom;
                this.newNews = Posts.newNews;
                this.newFrom = Posts.newNewsFrom;
                this.clearForNew = Posts.feedClearForNew;
                return;
            }
            if (NewsfeedCache.hasEntries(getActivity())) {
                new Thread(new Runnable() { // from class: com.vkontakte.android.fragments.NewsFragment.14
                    @Override // java.lang.Runnable
                    public void run() {
                        final ArrayList<NewsEntry> e = NewsfeedCache.get(NewsFragment.this.getActivity());
                        if (NewsFragment.this.getActivity() != null) {
                            NewsFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.NewsFragment.14.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    NewsFragment.this.onDataLoaded(e, true);
                                }
                            });
                        }
                    }
                }).start();
                return;
            }
        }
        this.currentRequest = new NewsfeedGet(i == 0 ? AppEventsConstants.EVENT_PARAM_VALUE_NO : this.from, i2, false, this.listID).setCallback(new SimpleCallback<VKFromList<NewsEntry>>(this) { // from class: com.vkontakte.android.fragments.NewsFragment.15
            @Override // com.vkontakte.android.api.Callback
            public void success(VKFromList<NewsEntry> news) {
                if (i == 0) {
                    NewsfeedCache.replace(news, VKApplication.context);
                }
                NewsFragment.this.from = news.from();
                NewsFragment.this.onDataLoaded(news, NewsFragment.this.from != null && NewsFragment.this.from.length() > 1);
            }
        }).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.vkontakte.android.fragments.PostListFragment, com.vkontakte.android.fragments.PreloadingListFragment
    public void onDataLoaded(List<NewsEntry> e, boolean more) {
        if (!this.refreshing) {
            Iterator<NewsEntry> itr = e.iterator();
            while (itr.hasNext()) {
                NewsEntry ne = itr.next();
                for (NewsEntry le : this.data) {
                    if (le.postID == ne.postID && le.ownerID == ne.ownerID && le.type == ne.type) {
                        itr.remove();
                    }
                }
            }
        }
        super.onDataLoaded(e, more);
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected void cancelLoading() {
        super.cancelLoading();
        if (this.newNewsReq != null) {
            this.newNewsReq.cancel();
            this.newNewsReq = null;
        }
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, uk.co.senab.actionbarpulltorefresh.library.listeners.OnRefreshListener
    public void onRefreshStarted(View view) {
        if (this.newNewsReq != null) {
            this.newNewsReq.cancel();
            this.newNewsReq = null;
        }
        this.newNews.clear();
        updateNewPostsBtn();
        super.onRefreshStarted(view);
    }
}
