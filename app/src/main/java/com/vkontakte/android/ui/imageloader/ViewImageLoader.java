package com.vkontakte.android.ui.imageloader;

import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import com.vkontakte.android.ImageCache;
import com.vkontakte.android.R;

/* JADX INFO: loaded from: classes.dex */
public class ViewImageLoader {
    private Handler uiHandler = new Handler(Looper.getMainLooper());

    public interface Target {
        View getView();

        void setImageBitmap(Bitmap bitmap);

        void setImageDrawable(Drawable drawable);
    }

    public void load(ImageView view, Drawable placeholder, String url) {
        load(new ImageViewTarget(view), placeholder, url);
    }

    public void load(Target target, Drawable placeholder, String url) {
        LoadTask prevTask = (LoadTask) target.getView().getTag(R.id.tag_image_load_task);
        if (prevTask != null) {
            prevTask.cancel();
            target.getView().setTag(R.id.tag_image_load_task, null);
        }
        if (ImageCache.isInTopCache(url)) {
            target.setImageBitmap(ImageCache.getFromTop(url));
            return;
        }
        target.setImageDrawable(placeholder);
        LoadTask task = new LoadTask();
        task.target = target;
        task.url = url;
        target.getView().setTag(R.id.tag_image_load_task, task);
        if (ImageCache.isInCache(url)) {
            ImageLoaderThreadPool.enqueueCachedTask(task);
        } else {
            ImageLoaderThreadPool.enqueueTask(task);
        }
        target.getView().addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() { // from class: com.vkontakte.android.ui.imageloader.ViewImageLoader.1
            @Override // android.view.View.OnAttachStateChangeListener
            public void onViewAttachedToWindow(View view) {
            }

            @Override // android.view.View.OnAttachStateChangeListener
            public void onViewDetachedFromWindow(View view) {
                LoadTask task2 = (LoadTask) view.getTag(R.id.tag_image_load_task);
                if (task2 != null) {
                    task2.cancel();
                    view.setTag(R.id.tag_image_load_task, null);
                }
            }
        });
    }

    private static class ImageViewTarget implements Target {
        private ImageView view;

        public ImageViewTarget(ImageView v) {
            this.view = v;
        }

        @Override // com.vkontakte.android.ui.imageloader.ViewImageLoader.Target
        public void setImageDrawable(Drawable d) {
            this.view.setImageDrawable(d);
        }

        @Override // com.vkontakte.android.ui.imageloader.ViewImageLoader.Target
        public void setImageBitmap(Bitmap bmp) {
            this.view.setImageBitmap(bmp);
        }

        @Override // com.vkontakte.android.ui.imageloader.ViewImageLoader.Target
        public View getView() {
            return this.view;
        }
    }

    private class LoadTask implements Runnable {
        private boolean canceled;
        private ImageCache.RequestWrapper reqWrapper;
        public Target target;
        public String url;

        private LoadTask() {
            this.canceled = false;
        }

        public void cancel() {
            this.canceled = true;
            ImageLoaderThreadPool.enqueueCancellation(new Runnable() { // from class: com.vkontakte.android.ui.imageloader.ViewImageLoader.LoadTask.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        if (LoadTask.this.reqWrapper != null) {
                            LoadTask.this.reqWrapper.cancel();
                        }
                    } catch (Exception e) {
                    }
                }
            });
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                if (!this.canceled) {
                    this.reqWrapper = new ImageCache.RequestWrapper();
                    final Bitmap bmp = ImageCache.get(this.url, this.reqWrapper, null, true);
                    this.reqWrapper = null;
                    if (bmp != null && !this.canceled) {
                        ViewImageLoader.this.uiHandler.post(new Runnable() { // from class: com.vkontakte.android.ui.imageloader.ViewImageLoader.LoadTask.2
                            @Override // java.lang.Runnable
                            public void run() {
                                if (!LoadTask.this.canceled) {
                                    LoadTask.this.target.setImageBitmap(bmp);
                                    LoadTask.this.target.getView().setAlpha(0.0f);
                                    LoadTask.this.target.getView().animate().alpha(1.0f).setDuration(200L).start();
                                }
                            }
                        });
                    }
                }
            } catch (Exception e) {
            }
        }
    }
}
