package com.vkontakte.android.fragments;

import com.vkontakte.android.ViewUtils;
import com.vkontakte.android.api.APIUtils;
import com.vkontakte.android.data.VKList;
import com.vkontakte.android.ui.LoadMoreFooterView;
import java.util.List;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public abstract class PreloadingListFragment<T> extends BaseListFragment<T> {
    private LoadMoreFooterView footerView;
    protected int itemsPerPage;
    protected boolean moreAvailable;
    protected boolean preloadOnReady;
    protected Vector<T> preloadedData = new Vector<>();
    protected boolean preloading;

    protected abstract void doLoadData(int i, int i2);

    public PreloadingListFragment(int perPage) {
        this.itemsPerPage = perPage;
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment
    protected void doLoadData() {
        doLoadData(0, this.itemsPerPage * 2);
    }

    protected void loadData(int offset, int count) {
        this.dataLoading = true;
        doLoadData(offset, count);
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected void beforeSetAdapter() {
        this.footerView = new LoadMoreFooterView(getActivity());
        this.list.addFooterView(this.footerView, null, false);
        super.beforeSetAdapter();
        this.footerView.setVisible(this.moreAvailable);
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.app.DialogFragment, android.app.Fragment
    public void onDestroyView() {
        super.onDestroyView();
        this.footerView = null;
    }

    public void onDataLoaded(VKList<T> d) {
        onDataLoaded(d, (this.data.size() + this.preloadedData.size()) + d.size() < d.total());
    }

    protected void onDataLoaded(List<T> d, boolean more) {
        this.loaded = true;
        this.currentRequest = null;
        if (this.refreshing) {
            this.data.clear();
            this.preloadedData.clear();
            clearItems();
        }
        if (this.preloading) {
            this.preloadedData.addAll(d);
        } else if (d.size() > this.itemsPerPage && more) {
            this.data.addAll(d.subList(0, this.itemsPerPage));
            appendItems(d.subList(0, this.itemsPerPage));
            this.preloadedData.addAll(d.subList(this.itemsPerPage, d.size()));
        } else {
            this.data.addAll(d);
            appendItems(d);
        }
        this.preloading = false;
        if (this.preloadOnReady) {
            this.preloading = true;
            this.preloadOnReady = false;
            loadData(this.data.size(), this.itemsPerPage * 2);
        }
        updateList();
        this.moreAvailable = more;
        this.dataLoading = false;
        if (this.refreshing) {
            refreshDone();
        }
        updateList();
        if (this.list != null) {
            this.footerView.setVisible(this.moreAvailable);
            ViewUtils.setVisibilityAnimated(this.contentWrap, 0);
            ViewUtils.setVisibilityAnimated(this.progress, 8);
        }
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, com.vkontakte.android.fragments.LoaderFragment
    protected void onError(int code, String msg) {
        this.dataLoading = false;
        if (this.refreshing) {
            refreshDone();
        }
        if (this.data.size() > 0 || this.refreshing) {
            APIUtils.showErrorToast(getActivity(), code, msg);
        } else {
            super.onError(code, msg);
        }
    }

    protected void appendItems(List<T> items) {
    }

    protected void prependItems(List<T> items) {
    }

    protected void clearItems() {
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
    public void onScrolledToLastItem() {
        if (!this.refreshing) {
            if ((!this.dataLoading || this.preloading) && this.moreAvailable) {
                if (this.preloading) {
                    this.preloading = false;
                    this.preloadOnReady = true;
                } else {
                    if (this.preloadedData.size() > 0) {
                        this.data.addAll(this.preloadedData);
                        appendItems(this.preloadedData);
                        updateList();
                        this.preloadedData.clear();
                        this.preloading = true;
                        loadData(this.data.size(), this.itemsPerPage);
                        return;
                    }
                    loadData(this.data.size(), this.itemsPerPage * 2);
                }
            }
        }
    }
}
