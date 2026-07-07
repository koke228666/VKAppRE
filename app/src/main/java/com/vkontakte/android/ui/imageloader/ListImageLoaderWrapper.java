package com.vkontakte.android.ui.imageloader;

import android.graphics.Bitmap;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.ListView;
import com.vkontakte.android.ImageCache;
import com.vkontakte.android.Log;
import com.vkontakte.android.ui.ScrollListenerComposer;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: classes.dex */
public class ListImageLoaderWrapper implements AbsListView.OnScrollListener {
    private static final String TAG = "vk-img-wrapper";
    private ListImageLoader imgLoader;
    private boolean isScrolling;
    private long lastChangeTime;
    private boolean lastScrollFwd;
    private ListViewDelegate list;
    private Listener listener;
    private Runnable loadRunnable;
    private ViewTreeObserver.OnPreDrawListener preDrawListener;
    private int prevVisFirst;
    private int prevVisLast;
    private AbsListView.OnScrollListener scrollListener;
    private Runnable scrollStopRunnable;
    private int viCount;
    private int viStart;
    private boolean wasFastScrolling;

    public interface ExtendedListener extends Listener {
        void onScroll(int i, int i2, int i3);
    }

    public interface ListViewDelegate {
        int getFirstVisiblePosition();

        View getItemView(int i);

        int getLastVisiblePosition();

        View getView();

        int getVisibleItemCount();

        boolean isVertical();

        void setOnScrollListener(AbsListView.OnScrollListener onScrollListener);
    }

    public interface Listener {
        void onScrollStarted();

        void onScrollStopped();

        void onScrolledToLastItem();
    }

    public ListImageLoaderWrapper(ListImageLoaderAdapter adapter, AdapterView<?> listView, Listener listener) {
        this(adapter, new DefaultListViewDelegate(listView), listener);
    }

    public ListImageLoaderWrapper(ListImageLoaderAdapter adapter, ListViewDelegate listView, Listener listener) {
        this.lastScrollFwd = false;
        this.lastChangeTime = 0L;
        this.wasFastScrolling = false;
        this.isScrolling = false;
        this.preDrawListener = new ViewTreeObserver.OnPreDrawListener() { // from class: com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.1
            double prevPos;

            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public boolean onPreDraw() {
                double pos;
                if (ListImageLoaderWrapper.this.list.getVisibleItemCount() > 0) {
                    double pos2 = ListImageLoaderWrapper.this.list.getFirstVisiblePosition();
                    View topItem = null;
                    for (int i = 0; i < ListImageLoaderWrapper.this.list.getVisibleItemCount() && ((topItem = ListImageLoaderWrapper.this.list.getItemView(ListImageLoaderWrapper.this.list.getFirstVisiblePosition() + i)) == null || topItem.getHeight() <= 0); i++) {
                    }
                    if (topItem != null) {
                        if (ListImageLoaderWrapper.this.list.isVertical()) {
                            pos = pos2 + Math.abs(((double) (topItem.getHeight() - topItem.getTop())) / ((double) topItem.getHeight()));
                        } else {
                            pos = pos2 + Math.abs(((double) (topItem.getWidth() - topItem.getLeft())) / ((double) topItem.getWidth()));
                        }
                        if (pos != this.prevPos) {
                            ListImageLoaderWrapper.this.isScrolling = true;
                            if (ListImageLoaderWrapper.this.scrollStopRunnable != null) {
                                ListImageLoaderWrapper.this.list.getView().removeCallbacks(ListImageLoaderWrapper.this.scrollStopRunnable);
                                ListImageLoaderWrapper.this.scrollStopRunnable = null;
                            }
                            if (ListImageLoaderWrapper.this.isScrolling) {
                                ListImageLoaderWrapper.this.scrollStopRunnable = new ScrollStopDetector();
                                ListImageLoaderWrapper.this.list.getView().postDelayed(ListImageLoaderWrapper.this.scrollStopRunnable, 150L);
                            }
                        }
                        this.prevPos = pos;
                    }
                }
                return true;
            }
        };
        this.imgLoader = new ListImageLoader();
        this.imgLoader.setAdapter(adapter);
        this.listener = listener;
        this.list = listView;
        this.list.setOnScrollListener(this);
        listView.getView().getViewTreeObserver().addOnPreDrawListener(this.preDrawListener);
        ImageCache.registerLoader(this);
    }

    public void setAdapter(ListImageLoaderAdapter adapter) {
        this.imgLoader.setAdapter(adapter);
        updateImages();
    }

    public void setListView(AdapterView<?> listView) {
        setListView(new DefaultListViewDelegate(listView));
    }

    public void setListView(ListViewDelegate listView) {
        if (this.list != null) {
            this.list.setOnScrollListener(null);
            if (this.scrollStopRunnable != null) {
                this.list.getView().removeCallbacks(this.scrollStopRunnable);
                this.scrollStopRunnable = null;
            }
            this.list.getView().getViewTreeObserver().removeOnPreDrawListener(this.preDrawListener);
        }
        this.list = listView;
        this.list.setOnScrollListener(this);
        listView.getView().getViewTreeObserver().addOnPreDrawListener(this.preDrawListener);
    }

    public void setOnScrollListener(AbsListView.OnScrollListener sl) {
        this.scrollListener = sl;
    }

    public void updateImages() {
        final Runnable r = new Runnable() { // from class: com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.2
            boolean updated = false;

            @Override // java.lang.Runnable
            public void run() {
                if (!this.updated) {
                    this.updated = true;
                    ListImageLoaderWrapper.this.doUpdateImages();
                }
            }
        };
        this.list.getView().getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.3
            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public boolean onPreDraw() {
                ListImageLoaderWrapper.this.list.getView().getViewTreeObserver().removeOnPreDrawListener(this);
                r.run();
                return true;
            }
        });
        this.list.getView().postDelayed(r, 100L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doUpdateImages() {
        this.isScrolling = false;
        this.imgLoader.setIsScrolling(false);
        this.viStart = this.list.getFirstVisiblePosition();
        this.viCount = this.list.getLastVisiblePosition() - this.viStart;
        if (this.viCount <= 0) {
            this.viCount = Math.max(5, this.list.getLastVisiblePosition() - this.list.getFirstVisiblePosition());
        }
        this.imgLoader.cancelAll();
        this.imgLoader.loadRange(this.viStart - getNumHeaders(), (this.viStart + this.viCount) - getNumHeaders());
        this.imgLoader.loadRange(this.viStart + this.viCount, this.viStart + (this.viCount * 2));
        this.imgLoader.loadRange((this.viStart - getNumHeaders()) - this.viCount, this.viStart + this.viCount);
    }

    public void clear() {
    }

    public void activate() {
        updateImages();
    }

    public void deactivate() {
        this.imgLoader.cancelAll();
    }

    public boolean isAlreadyLoaded(String url) {
        return ImageCache.isInTopCache(url);
    }

    public Bitmap get(String url) {
        return ImageCache.getFromTop(url);
    }

    @Override // android.widget.AbsListView.OnScrollListener
    public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
        if (this.scrollListener != null) {
            this.scrollListener.onScroll(view, firstVisibleItem, visibleItemCount, totalItemCount);
        }
        if (this.viStart != firstVisibleItem) {
            this.lastScrollFwd = this.viStart < firstVisibleItem;
        }
        this.viCount = visibleItemCount;
        this.viStart = firstVisibleItem;
        int visLast = this.viCount + this.viStart;
        if (visLast != this.prevVisLast || this.viStart != this.prevVisFirst) {
            long tDiff = System.currentTimeMillis() - this.lastChangeTime;
            if (tDiff > 150) {
                if (this.wasFastScrolling) {
                    this.imgLoader.setIsScrolling(true);
                    this.wasFastScrolling = false;
                    this.imgLoader.loadRange(this.list.getFirstVisiblePosition() - getNumHeaders(), this.list.getLastVisiblePosition());
                    if (this.lastScrollFwd) {
                        this.imgLoader.loadRange(this.viStart + this.viCount, this.viStart + (this.viCount * 2));
                        this.imgLoader.loadRange((this.viStart - getNumHeaders()) - this.viCount, this.viStart + this.viCount);
                    } else {
                        this.imgLoader.loadRange((this.viStart - getNumHeaders()) - this.viCount, this.viStart + this.viCount);
                        this.imgLoader.loadRange(this.viStart + this.viCount, this.viStart + (this.viCount * 2));
                    }
                } else {
                    if (this.prevVisFirst > this.viStart) {
                        this.imgLoader.loadRange(this.viStart, this.prevVisFirst - 1);
                    }
                    if (this.prevVisLast < visLast) {
                        this.imgLoader.loadRange(this.prevVisLast + 1, visLast);
                    }
                    if (this.prevVisLast > visLast) {
                        this.imgLoader.cancelRange(visLast + 1, this.prevVisLast);
                    }
                    if (this.prevVisFirst < this.viStart) {
                        this.imgLoader.cancelRange(this.prevVisFirst, this.viStart - 1);
                    }
                }
            } else {
                this.imgLoader.cancelAll();
                this.wasFastScrolling = true;
            }
            this.lastChangeTime = System.currentTimeMillis();
            this.prevVisFirst = this.viStart;
            this.prevVisLast = visLast;
        }
        if (firstVisibleItem + visibleItemCount == totalItemCount && visibleItemCount != 0 && totalItemCount != 0 && this.listener != null) {
            this.listener.onScrolledToLastItem();
        }
        if (this.listener != null && (this.listener instanceof ExtendedListener)) {
            ((ExtendedListener) this.listener).onScroll(firstVisibleItem - getNumHeaders(), visibleItemCount, (totalItemCount - getNumHeaders()) - getNumFooters());
        }
    }

    @Override // android.widget.AbsListView.OnScrollListener
    public void onScrollStateChanged(AbsListView view, int scrollState) {
        if (scrollState != 0) {
            realScrollStateChanged(scrollState);
            this.isScrolling = true;
        }
    }

    public void callScrolledToLastItem() {
        if (this.listener != null) {
            this.listener.onScrolledToLastItem();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void realScrollStateChanged(int scrollState) {
        if (scrollState == 0 && this.listener != null) {
            this.listener.onScrollStopped();
        }
        if (scrollState == 1 && this.listener != null) {
            this.listener.onScrollStarted();
        }
        if (scrollState == 1) {
            this.imgLoader.cancelAll();
        }
        if (this.scrollListener != null) {
            this.scrollListener.onScrollStateChanged(this.list.getView() instanceof AbsListView ? (AbsListView) this.list.getView() : null, scrollState);
        }
        if (scrollState == 0) {
            this.imgLoader.setIsScrolling(false);
            this.wasFastScrolling = false;
            this.imgLoader.cancelAll();
            this.imgLoader.loadRange(this.viStart - getNumHeaders(), this.viStart + this.viCount);
            if (this.lastScrollFwd) {
                this.imgLoader.loadRange(this.viStart + this.viCount, this.viStart + (this.viCount * 2));
                this.imgLoader.loadRange((this.viStart - getNumHeaders()) - this.viCount, this.viStart + this.viCount);
                return;
            } else {
                this.imgLoader.loadRange((this.viStart - getNumHeaders()) - this.viCount, this.viStart + this.viCount);
                this.imgLoader.loadRange(this.viStart + this.viCount, this.viStart + (this.viCount * 2));
                return;
            }
        }
        if (this.loadRunnable != null) {
            this.list.getView().removeCallbacks(this.loadRunnable);
            this.loadRunnable = null;
        }
        this.imgLoader.setIsScrolling(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getNumHeaders() {
        if (this.list instanceof ListView) {
            return ((ListView) this.list).getHeaderViewsCount();
        }
        return 0;
    }

    private int getNumFooters() {
        if (this.list instanceof ListView) {
            return ((ListView) this.list).getFooterViewsCount();
        }
        return 0;
    }

    private class ScrollStopDetector implements Runnable {
        private ScrollStopDetector() {
        }

        @Override // java.lang.Runnable
        public void run() {
            ListImageLoaderWrapper.this.realScrollStateChanged(0);
            ListImageLoaderWrapper.this.isScrolling = false;
            ListImageLoaderWrapper.this.scrollStopRunnable = null;
        }
    }

    private class Loader implements Runnable {
        private Loader() {
        }

        @Override // java.lang.Runnable
        public void run() {
            ListImageLoaderWrapper.this.imgLoader.loadRange(ListImageLoaderWrapper.this.viStart - ListImageLoaderWrapper.this.getNumHeaders(), (ListImageLoaderWrapper.this.viStart + ListImageLoaderWrapper.this.viCount) - ListImageLoaderWrapper.this.getNumHeaders());
            if (ListImageLoaderWrapper.this.lastScrollFwd) {
                ListImageLoaderWrapper.this.imgLoader.loadRange(ListImageLoaderWrapper.this.viStart + ListImageLoaderWrapper.this.viCount, ListImageLoaderWrapper.this.viStart + (ListImageLoaderWrapper.this.viCount * 2));
                ListImageLoaderWrapper.this.imgLoader.loadRange((ListImageLoaderWrapper.this.viStart - ListImageLoaderWrapper.this.getNumHeaders()) - ListImageLoaderWrapper.this.viCount, ListImageLoaderWrapper.this.viStart + ListImageLoaderWrapper.this.viCount);
            } else {
                ListImageLoaderWrapper.this.imgLoader.loadRange((ListImageLoaderWrapper.this.viStart - ListImageLoaderWrapper.this.getNumHeaders()) - ListImageLoaderWrapper.this.viCount, ListImageLoaderWrapper.this.viStart + ListImageLoaderWrapper.this.viCount);
                ListImageLoaderWrapper.this.imgLoader.loadRange(ListImageLoaderWrapper.this.viStart + ListImageLoaderWrapper.this.viCount, ListImageLoaderWrapper.this.viStart + (ListImageLoaderWrapper.this.viCount * 2));
            }
            ListImageLoaderWrapper.this.loadRunnable = null;
        }
    }

    public static class DefaultListViewDelegate implements ListViewDelegate {
        private final AdapterView<?> adapterView;
        private final ScrollListenerComposer mScrollListeners;

        public DefaultListViewDelegate(AdapterView<?> l) {
            this.adapterView = l;
            this.mScrollListeners = null;
        }

        public DefaultListViewDelegate(AdapterView<?> l, ScrollListenerComposer s) {
            this.adapterView = l;
            this.mScrollListeners = s;
            setOnScrollListenerInternal(s);
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.ListViewDelegate
        public int getVisibleItemCount() {
            return this.adapterView.getChildCount();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.ListViewDelegate
        public int getFirstVisiblePosition() {
            return this.adapterView.getFirstVisiblePosition();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.ListViewDelegate
        public int getLastVisiblePosition() {
            return this.adapterView.getLastVisiblePosition();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.ListViewDelegate
        public View getView() {
            return this.adapterView;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.ListViewDelegate
        public View getItemView(int index) {
            if (index < this.adapterView.getFirstVisiblePosition() || index > this.adapterView.getLastVisiblePosition()) {
                return null;
            }
            return this.adapterView.getChildAt(index - this.adapterView.getFirstVisiblePosition());
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.ListViewDelegate
        public void setOnScrollListener(AbsListView.OnScrollListener listener) {
            if (this.mScrollListeners == null) {
                setOnScrollListenerInternal(listener);
            } else {
                this.mScrollListeners.addOnScrollListener(listener);
            }
        }

        private void setOnScrollListenerInternal(AbsListView.OnScrollListener listener) {
            if (this.adapterView instanceof AbsListView) {
                ((AbsListView) this.adapterView).setOnScrollListener(listener);
                return;
            }
            try {
                Class<?> c = this.adapterView.getClass();
                Method m = c.getMethod("setOnScrollListener", AbsListView.OnScrollListener.class);
                if (m != null) {
                    m.invoke(this.adapterView, listener);
                }
            } catch (Exception x) {
                Log.w("vk", x);
            }
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.ListViewDelegate
        public boolean isVertical() {
            return true;
        }
    }
}
