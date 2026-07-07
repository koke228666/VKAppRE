package com.vkontakte.android.photopicker.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.widget.ImageView;
import com.vkontakte.android.photopicker.controller.ImageCache;
import com.vkontakte.android.photopicker.controller.MainController;
import com.vkontakte.android.photopicker.imageeditor.ImageProcessor;
import com.vkontakte.android.photopicker.model.ImageEntry;
import com.vkontakte.android.photopicker.utils.BitmapUtils;
import com.vkontakte.android.photopicker.utils.ImageLoader;
import com.vkontakte.android.photopicker.utils.PhotoPickerUtils;
import java.util.concurrent.Future;

/* JADX INFO: loaded from: classes.dex */
public class LocalImageView extends ImageView {
    public static Bitmap imageCorruptedStub;
    private ImageEntry currentImageEntry;
    private Future<?> currentRunnable;
    private static final Handler handler = new Handler(Looper.getMainLooper());
    private static final ColorDrawable defaultPlaceholder = new ColorDrawable(0);

    public interface ImageDisplayListener {
        void onImageDisplayed(Bitmap bitmap);
    }

    public LocalImageView(Context context) {
        super(context);
        this.currentImageEntry = null;
    }

    public LocalImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.currentImageEntry = null;
    }

    public LocalImageView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.currentImageEntry = null;
    }

    public void cancelRequest() {
        if (this.currentRunnable != null) {
            this.currentRunnable.cancel(true);
            this.currentRunnable = null;
        }
    }

    public void setImage(ImageEntry image, boolean fullSize) {
        setImage(image, fullSize, null, true);
    }

    public void setImage(ImageEntry image, boolean fullSize, ImageDisplayListener listener, boolean usePlaceholder) {
        cancelRequest();
        if (usePlaceholder) {
            setImageDrawable(defaultPlaceholder);
        }
        this.currentImageEntry = image;
        if (this.currentImageEntry.isCorrupted() && imageCorruptedStub != null) {
            setImageBitmap(imageCorruptedStub);
            return;
        }
        Bitmap img = null;
        ImageCache lruCache = MainController.getInstance().getImageCache();
        if (!fullSize) {
            img = lruCache.get(image.getThumbnailImageKey());
            if (img == null) {
                this.currentRunnable = MainController.getInstance().getDiskExecutorService().submit(new PhotoLoadRunnable(image, fullSize, listener));
            }
        } else if (image != null && (img = lruCache.get(image.getDisplayImageKey())) == null) {
            img = lruCache.get(image.getThumbnailImageKey());
            this.currentRunnable = MainController.getInstance().getDiskExecutorService().submit(new PhotoLoadRunnable(image, fullSize, listener));
        }
        if (img != null) {
            setPadding(0, 0, 0, 0);
            setImageBitmap(img);
            if (listener != null) {
                listener.onImageDisplayed(img);
            }
        }
    }

    public ImageEntry getCurrentImageEntry() {
        return this.currentImageEntry;
    }

    private final class PhotoLoadRunnable implements Runnable {
        private final boolean fullSize;
        private final ImageEntry imageEntry;
        private final ImageDisplayListener listener;

        public PhotoLoadRunnable(ImageEntry image, boolean fullSize, ImageDisplayListener listener) {
            this.imageEntry = image;
            this.fullSize = fullSize;
            this.listener = listener;
        }

        @Override // java.lang.Runnable
        public void run() {
            Bitmap bitmap;
            ImageCache.ImageCacheKey key = this.fullSize ? this.imageEntry.getDisplayImageKey() : this.imageEntry.getThumbnailImageKey();
            if (key.isStyled()) {
                bitmap = ImageProcessor.applyStyleSync(this.imageEntry, this.fullSize);
            } else {
                bitmap = this.fullSize ? ImageLoader.getDisplayImage(this.imageEntry) : ImageLoader.getThumbnailImage(this.imageEntry);
            }
            if (!isInterrupted()) {
                if (bitmap != null) {
                    MainController.getInstance().getImageCache().put(key, bitmap);
                    final Bitmap finalBitmap = bitmap;
                    LocalImageView.handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.view.LocalImageView.PhotoLoadRunnable.1
                        @Override // java.lang.Runnable
                        public void run() {
                            LocalImageView.this.setPadding(0, 0, 0, 0);
                            LocalImageView.this.setImageBitmap(finalBitmap);
                            if (PhotoLoadRunnable.this.listener != null) {
                                PhotoLoadRunnable.this.listener.onImageDisplayed(finalBitmap);
                            }
                        }
                    });
                } else {
                    this.imageEntry.setCorrupted(true);
                    if (LocalImageView.imageCorruptedStub == null || LocalImageView.imageCorruptedStub.isRecycled()) {
                        LocalImageView.imageCorruptedStub = BitmapUtils.getFailedBitmap(PhotoPickerUtils.getScreenWidth());
                    }
                    LocalImageView.handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.view.LocalImageView.PhotoLoadRunnable.2
                        @Override // java.lang.Runnable
                        public void run() {
                            LocalImageView.this.setImageBitmap(LocalImageView.imageCorruptedStub);
                        }
                    });
                }
            }
        }

        private boolean isInterrupted() {
            return Thread.currentThread().isInterrupted();
        }
    }

    public Bitmap getBitmap() {
        Drawable d = getDrawable();
        if (d == null || !(d instanceof BitmapDrawable)) {
            return null;
        }
        return ((BitmapDrawable) d).getBitmap();
    }

    public int getXOnScreen() {
        int[] coords = new int[2];
        getLocationOnScreen(coords);
        return coords[0];
    }

    public int getYOnScreen() {
        int[] coords = new int[2];
        getLocationOnScreen(coords);
        return coords[1];
    }

    public static RectF computeBounds(int viewWidth, int viewHeight, int bitmapWidth, int bitmapHeight, boolean isAspectFit) {
        float scaleW = bitmapWidth / viewWidth;
        float scaleH = bitmapHeight / viewHeight;
        RectF drawRegion = new RectF();
        if (isAspectFit) {
            float scale = Math.max(scaleW, scaleH);
            int bitmapW = (int) (bitmapWidth / scale);
            int bitmapH = (int) (bitmapHeight / scale);
            drawRegion.set((viewWidth - bitmapW) / 2, (viewHeight - bitmapH) / 2, (viewWidth + bitmapW) / 2, (viewHeight + bitmapH) / 2);
        } else if (Math.abs(scaleW - scaleH) <= 1.0E-5f) {
            drawRegion.set(0.0f, 0.0f, viewWidth, viewHeight);
        } else if (bitmapWidth / scaleH > viewWidth) {
            int bitmapW2 = (int) (bitmapWidth / scaleH);
            drawRegion.set((-(bitmapW2 - viewWidth)) / 2, 0.0f, (bitmapW2 + viewWidth) / 2, viewHeight);
        } else {
            int bitmapH2 = (int) (bitmapHeight / scaleW);
            drawRegion.set(0.0f, (-(bitmapH2 - viewHeight)) / 2, viewWidth, (bitmapH2 + viewHeight) / 2);
        }
        return drawRegion;
    }
}
