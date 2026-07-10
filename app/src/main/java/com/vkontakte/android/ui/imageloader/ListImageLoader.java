package com.vkontakte.android.ui.imageloader;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImageCache;
import com.vkontakte.android.Log;
import java.util.Iterator;
import java.util.Vector;
import java.util.concurrent.Semaphore;

/* JADX INFO: loaded from: classes.dex */
public class ListImageLoader {
    public static final boolean DEBUG = false;
    private static final String TAG = "vk-img-loader";
    private volatile ListImageLoaderAdapter adapter;
    private boolean isScrolling;
    private Vector<RunnableTask> incomplete = new Vector<>();
    private Semaphore semaphore = new Semaphore(1, true);
    private Handler mainThreadHandler = new Handler(Looper.getMainLooper());

    public void setAdapter(ListImageLoaderAdapter a) {
        this.adapter = a;
        cancelAll();
    }

    public ListImageLoaderAdapter getAdapter() {
        return this.adapter;
    }

    public void loadRange(int start, int end) {
        try {
            if (this.adapter == null) return;
            int start2 = Math.max(0, start);
            int end2 = Math.min(end, this.adapter.getCount() - 1);
            for (int i = start2; i <= end2; i++) {
                loadSingleItem(i);
            }
        } catch (Exception x) {
            Log.w("vk", x);
        }
    }

    public void loadSingleItem(int item) {
        try {
            this.semaphore.acquire();
        } catch (Exception e) {
        }
        try {
            int cnt = this.adapter.getImageCountForItem(item);
            for (int i = 0; i < cnt; i++) {
                RunnableTask task = new RunnableTask();
                task.item = item;
                task.image = i;
                task.url = this.adapter.getImageURL(item, i);
                task.set = !this.isScrolling;
                this.incomplete.add(task);
                if (ImageCache.isInCache(task.url)) {
                    ImageLoaderThreadPool.enqueueCachedTask(task);
                } else {
                    ImageLoaderThreadPool.enqueueTask(task);
                }
            }
        } catch (Exception e2) {
        }
        this.semaphore.release();
    }

    public boolean isLoading(int item) {
        try {
            this.semaphore.acquire();
        } catch (Exception e) {
        }
        for (RunnableTask t : this.incomplete) {
            if (t.item == item) {
                this.semaphore.release();
                return true;
            }
        }
        this.semaphore.release();
        return false;
    }

    public void cancel(int item) {
        try {
            this.semaphore.acquire();
        } catch (Exception e) {
        }
        Iterator<RunnableTask> itr = this.incomplete.iterator();
        while (itr.hasNext()) {
            RunnableTask t = itr.next();
            if (t.item == item) {
                itr.remove();
                t.cancel();
            }
        }
        this.semaphore.release();
    }

    public void cancelRange(int start, int end) {
        try {
            this.semaphore.acquire();
        } catch (Exception e) {
        }
        Iterator<RunnableTask> itr = this.incomplete.iterator();
        while (itr.hasNext()) {
            RunnableTask t = itr.next();
            if (t.item >= start && t.item <= end) {
                itr.remove();
                t.cancel();
            }
        }
        this.semaphore.release();
    }

    public void cancelAll() {
        try {
            this.semaphore.acquire();
        } catch (Exception e) {
        }
        for (RunnableTask t : this.incomplete) {
            t.cancel();
        }
        this.incomplete.clear();
        this.semaphore.release();
    }

    public void setIsScrolling(boolean s) {
        this.isScrolling = s;
        try {
            this.semaphore.acquire();
        } catch (Exception e) {
        }
        for (RunnableTask t : this.incomplete) {
            t.setDecode(!s);
        }
        this.semaphore.release();
    }

    public boolean isScrolling() {
        return this.isScrolling;
    }

    public static Bitmap drawMultichatPhoto(Bitmap[] bmps) {
        if (bmps.length < 2) {
            return null;
        }
        int bs = (int) (50.0f * Global.displayDensity);
        Bitmap bmp = Bitmap.createBitmap(bs, bs, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        paint.setFilterBitmap(true);
        if (bmps.length == 2) {
            c.drawBitmap(bmps[0], new Rect(bmps[0].getWidth() / 4, 0, (bmps[0].getWidth() / 4) * 3, bmps[0].getHeight()), new Rect(0, 0, bs / 2, bs), paint);
            c.drawBitmap(bmps[1], new Rect(bmps[1].getWidth() / 4, 0, (bmps[1].getWidth() / 4) * 3, bmps[1].getHeight()), new Rect(bs / 2, 0, bs, bs), paint);
            return bmp;
        }
        if (bmps.length == 3) {
            c.drawBitmap(bmps[0], new Rect(bmps[0].getWidth() / 4, 0, (bmps[0].getWidth() / 4) * 3, bmps[0].getHeight()), new Rect(0, 0, bs / 2, bs), paint);
            c.drawBitmap(bmps[1], new Rect(0, 0, bmps[1].getWidth(), bmps[1].getHeight()), new Rect(bs / 2, 0, bs, bs / 2), paint);
            c.drawBitmap(bmps[2], new Rect(0, 0, bmps[2].getWidth(), bmps[2].getHeight()), new Rect(bs / 2, bs / 2, bs, bs), paint);
            return bmp;
        }
        if (bmps.length == 4) {
            c.drawBitmap(bmps[0], new Rect(0, 0, bmps[0].getWidth(), bmps[0].getHeight()), new Rect(0, 0, bs / 2, bs / 2), paint);
            c.drawBitmap(bmps[1], new Rect(0, 0, bmps[1].getWidth(), bmps[1].getHeight()), new Rect(0, bs / 2, bs / 2, bs), paint);
            c.drawBitmap(bmps[2], new Rect(0, 0, bmps[2].getWidth(), bmps[2].getHeight()), new Rect(bs / 2, 0, bs, bs / 2), paint);
            c.drawBitmap(bmps[3], new Rect(0, 0, bmps[3].getWidth(), bmps[3].getHeight()), new Rect(bs / 2, bs / 2, bs, bs), paint);
            return bmp;
        }
        return bmp;
    }

    private class RunnableTask implements Runnable {
        public boolean canceled;
        public int image;
        public int item;
        private ImageCache.RequestWrapper reqWrapper;
        public boolean set;
        public String url;

        private RunnableTask() {
            this.canceled = false;
            this.set = true;
        }

        public void cancel() {
            this.canceled = true;
            ImageLoaderThreadPool.enqueueCancellation(new Runnable() { // from class: com.vkontakte.android.ui.imageloader.ListImageLoader.RunnableTask.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        if (RunnableTask.this.reqWrapper != null) {
                            RunnableTask.this.reqWrapper.cancel();
                        }
                    } catch (Exception e) {
                    }
                }
            });
        }

        @Override // java.lang.Runnable
        public void run() {
            if (!this.canceled) {
                try {
                    this.reqWrapper = new ImageCache.RequestWrapper();
                    Bitmap _bmp = null;
                    if (this.url.startsWith("M")) {
                        String[] parts = this.url.split("\\|");
                        int len = Math.min(parts.length - 1, 4);
                        Bitmap[] bmps = new Bitmap[len];
                        for (int i = 1; i < len + 1; i++) {
                            bmps[i - 1] = ImageCache.get(parts[i], this.reqWrapper, null, this.set);
                        }
                        if (this.set) {
                            _bmp = ListImageLoader.drawMultichatPhoto(bmps);
                            ImageCache.put(this.url, _bmp);
                        }
                    } else if (this.url.startsWith("A")) {
                        String[] parts2 = this.url.split("\\|");
                        for (int i2 = 1; i2 < parts2.length && (_bmp = ImageCache.get(parts2[i2], this.reqWrapper, null, this.set)) == null && this.set; i2++) {
                        }
                    } else {
                        _bmp = ImageCache.get(this.url, this.reqWrapper, null, this.set);
                    }
                    if (!this.canceled) {
                        if (this.set && _bmp != null && !this.canceled) {
                            final Bitmap bmp = _bmp;
                            ListImageLoader.this.mainThreadHandler.post(new Runnable() { // from class: com.vkontakte.android.ui.imageloader.ListImageLoader.RunnableTask.2
                                @Override // java.lang.Runnable
                                public void run() {
                                    if (RunnableTask.this.set && !RunnableTask.this.canceled) {
                                        ListImageLoader.this.adapter.imageLoaded(RunnableTask.this.item, RunnableTask.this.image, bmp);
                                    }
                                }
                            });
                        }
                    } else {
                        return;
                    }
                } catch (Exception e) {
                }
                try {
                    ListImageLoader.this.semaphore.acquire();
                } catch (Exception e2) {
                }
                ListImageLoader.this.incomplete.remove(this);
                ListImageLoader.this.semaphore.release();
            }
        }

        public void setDecode(boolean decode) {
            this.set = decode;
            if (this.reqWrapper != null) {
                this.reqWrapper.decode = decode;
            }
        }

        public String toString() {
            return "[" + this.item + "/" + this.image + "] " + this.url;
        }
    }
}
