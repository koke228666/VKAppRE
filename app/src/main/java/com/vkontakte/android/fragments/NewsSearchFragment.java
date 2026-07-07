package com.vkontakte.android.fragments;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SearchView;
import android.widget.TextView;
import com.vkontakte.android.Global;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.R;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.newsfeed.NewsfeedSearch;
import com.vkontakte.android.data.VKFromList;
import java.lang.reflect.Field;

/* JADX INFO: loaded from: classes.dex */
public class NewsSearchFragment extends PostListFragment {
    private Runnable delayedSearch;
    private String from;
    private Handler handler = new Handler();
    private String query;
    private SearchView searchView;

    @Override // com.vkontakte.android.fragments.PostListFragment, android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle s) {
        super.onCreate(s);
        setRefreshEnabled(false);
    }

    @Override // com.vkontakte.android.fragments.PostListFragment, com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        getActivity().getActionBar().setNavigationMode(0);
        getActivity().getActionBar().setDisplayShowTitleEnabled(false);
        setTitle(R.string.search);
        this.searchView = new SearchView(getActivity().getActionBar().getThemedContext());
        if (getArguments() != null && getArguments().containsKey("owner_name_gen")) {
            this.searchView.setQueryHint(getString(R.string.search_on_wall, new Object[]{getArguments().getString("owner_name_gen")}));
        } else {
            this.searchView.setQueryHint(getString(R.string.search));
        }
        this.searchView.setIconified(false);
        try {
            Field searchField = SearchView.class.getDeclaredField("mSearchButton");
            searchField.setAccessible(true);
            ImageView searchBtn = (ImageView) searchField.get(this.searchView);
            searchBtn.setImageResource(R.drawable.ic_ab_search);
            Field searchField2 = SearchView.class.getDeclaredField("mSearchPlate");
            searchField2.setAccessible(true);
            LinearLayout searchPlate = (LinearLayout) searchField2.get(this.searchView);
            ((TextView) searchPlate.getChildAt(0)).setHintTextColor(-2130706433);
        } catch (Exception e) {
        }
        this.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() { // from class: com.vkontakte.android.fragments.NewsSearchFragment.1
            @Override // android.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextSubmit(String query) {
                View focus = NewsSearchFragment.this.getActivity().getCurrentFocus();
                NewsSearchFragment.this.query = query;
                if (focus != null) {
                    InputMethodManager imm = (InputMethodManager) NewsSearchFragment.this.getActivity().getSystemService("input_method");
                    imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
                    focus.clearFocus();
                }
                if (NewsSearchFragment.this.delayedSearch != null) {
                    NewsSearchFragment.this.handler.removeCallbacks(NewsSearchFragment.this.delayedSearch);
                    NewsSearchFragment.this.delayedSearch.run();
                    NewsSearchFragment.this.delayedSearch = null;
                    return true;
                }
                new SearchRunner().run();
                return true;
            }

            @Override // android.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextChange(String newText) {
                NewsSearchFragment.this.query = newText;
                NewsSearchFragment.this.searchDelayed();
                return false;
            }
        });
        this.searchView.setOnCloseListener(new SearchView.OnCloseListener() { // from class: com.vkontakte.android.fragments.NewsSearchFragment.2
            @Override // android.widget.SearchView.OnCloseListener
            public boolean onClose() {
                return true;
            }
        });
        this.searchView.setMaxWidth(2147483637);
        this.searchView.onActionViewExpanded();
        super.onAttach(act);
        getActivity().getActionBar().setCustomView(this.searchView);
        getActivity().getActionBar().setDisplayShowCustomEnabled(true);
        setHasOptionsMenu(true);
        if (getArguments() != null && getArguments().containsKey("q")) {
            this.query = getArguments().getString("q");
            this.searchView.setQuery(this.query, false);
        }
    }

    @Override // com.vkontakte.android.fragments.PostListFragment, com.vkontakte.android.fragments.ContainerFragment, android.app.DialogFragment, android.app.Fragment
    public void onDetach() {
        getActivity().getActionBar().setCustomView((View) null);
        getActivity().getActionBar().setDisplayShowCustomEnabled(false);
        super.onDetach();
    }

    @Override // android.app.Fragment
    public void setArguments(Bundle args) {
        args.putBoolean("no_autoload", true);
        super.setArguments(args);
    }

    @Override // com.vkontakte.android.fragments.PostListFragment
    protected String getReferer() {
        return "news";
    }

    @Override // com.vkontakte.android.fragments.PostListFragment, com.vkontakte.android.fragments.BaseListFragment, com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
    public void onScrollStarted() {
        super.onScrollStarted();
        if (getActivity().getCurrentFocus() != null) {
            InputMethodManager imm = (InputMethodManager) getActivity().getSystemService("input_method");
            imm.hideSoftInputFromWindow(getActivity().getCurrentFocus().getWindowToken(), 0);
            getActivity().getCurrentFocus().clearFocus();
        }
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        if (this.query != null && this.query.length() != 0) {
            cancelLoading();
            if (getArguments() != null && getArguments().containsKey("domain")) {
                this.currentRequest = new NewsfeedSearch(this.query, getArguments().getString("domain"), offset, count).setCallback(new SimpleCallback<VKFromList<NewsEntry>>(this) { // from class: com.vkontakte.android.fragments.NewsSearchFragment.3
                    @Override // com.vkontakte.android.api.Callback
                    public void success(VKFromList<NewsEntry> news) {
                        NewsSearchFragment.this.from = news.from();
                        if (NewsSearchFragment.this.emptyView != null) {
                            NewsSearchFragment.this.emptyView.setText(R.string.nothing_found);
                        }
                        NewsSearchFragment.this.onDataLoaded(news, news.size() > 0);
                    }
                }).exec(getActivity());
            } else if (getArguments() != null && getArguments().containsKey("owner")) {
                this.currentRequest = new NewsfeedSearch(this.query, getArguments().getInt("owner"), offset, count).setCallback(new SimpleCallback<VKFromList<NewsEntry>>(this) { // from class: com.vkontakte.android.fragments.NewsSearchFragment.4
                    @Override // com.vkontakte.android.api.Callback
                    public void success(VKFromList<NewsEntry> news) {
                        NewsSearchFragment.this.from = news.from();
                        if (NewsSearchFragment.this.emptyView != null) {
                            NewsSearchFragment.this.emptyView.setText(R.string.nothing_found);
                        }
                        NewsSearchFragment.this.onDataLoaded(news, news.size() > 0);
                    }
                }).exec(getActivity());
            } else {
                this.currentRequest = new NewsfeedSearch(this.query, offset == 0 ? "" : this.from, count).setCallback(new SimpleCallback<VKFromList<NewsEntry>>(this) { // from class: com.vkontakte.android.fragments.NewsSearchFragment.5
                    @Override // com.vkontakte.android.api.Callback
                    public void success(VKFromList<NewsEntry> news) {
                        NewsSearchFragment.this.from = news.from();
                        if (NewsSearchFragment.this.emptyView != null) {
                            NewsSearchFragment.this.emptyView.setText(R.string.nothing_found);
                        }
                        NewsSearchFragment.this.onDataLoaded(news, NewsSearchFragment.this.from != null && NewsSearchFragment.this.from.length() > 0);
                    }
                }).exec(getActivity());
            }
        }
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment, android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle state) {
        View view = super.onCreateView(inflater, parent, state);
        FrameLayout.LayoutParams lparams = new FrameLayout.LayoutParams(-1, -2);
        lparams.gravity = 48;
        this.emptyView.setLayoutParams(lparams);
        this.emptyView.setGravity(1);
        this.emptyView.setPadding(0, Global.scale(100.0f), 0, 0);
        if (getArguments() == null || !getArguments().containsKey("q")) {
            this.contentWrap.setVisibility(0);
            this.progress.setVisibility(8);
        }
        return view;
    }

    @Override // com.vkontakte.android.fragments.PostListFragment, com.vkontakte.android.fragments.BaseListFragment
    protected String getEmptyText() {
        return getString(R.string.news_search_explain);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void searchDelayed() {
        if (this.delayedSearch != null) {
            this.handler.removeCallbacks(this.delayedSearch);
        } else {
            this.delayedSearch = new SearchRunner();
        }
        this.handler.postDelayed(this.delayedSearch, 700L);
    }

    private class SearchRunner implements Runnable {
        private SearchRunner() {
        }

        @Override // java.lang.Runnable
        public void run() {
            NewsSearchFragment.this.delayedSearch = null;
            if (NewsSearchFragment.this.getActivity() != null && NewsSearchFragment.this.query != null && NewsSearchFragment.this.query.length() != 0) {
                NewsSearchFragment.this.reload();
            }
        }
    }
}
