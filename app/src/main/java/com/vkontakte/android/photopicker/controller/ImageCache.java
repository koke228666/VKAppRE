package com.vkontakte.android.photopicker.controller;

import android.graphics.Bitmap;
import android.support.v4.media.session.PlaybackStateCompat;
import android.text.TextUtils;
import android.util.LruCache;
import com.vkontakte.android.photopicker.model.ImageEntry;
import com.vkontakte.android.photopicker.model.StyleEntry;
import java.util.LinkedList;

/* JADX INFO: loaded from: classes.dex */
public class ImageCache {
    private static final float IMAGE_CACHE_HEAP_PERCENTAGE = 0.16666667f;
    private LruCache<ImageCacheKey, Bitmap> filteredImageCache = createImageCache(IMAGE_CACHE_HEAP_PERCENTAGE);
    private LruCache<ImageCacheKey, Bitmap> imageCache = createImageCache(IMAGE_CACHE_HEAP_PERCENTAGE);

    public Bitmap get(ImageCacheKey key) {
        return key.isStyled() ? this.filteredImageCache.get(key) : this.imageCache.get(key);
    }

    public void put(ImageCacheKey key, Bitmap bitmap) {
        if (get(key) == null) {
            if (key.isStyled()) {
                this.filteredImageCache.put(key, bitmap);
            } else {
                this.imageCache.put(key, bitmap);
            }
        }
    }

    public void clear() {
        this.filteredImageCache.evictAll();
        this.imageCache.evictAll();
    }

    private LruCache<ImageCacheKey, Bitmap> createImageCache(float memoryPart) {
        int maxMemory = (int) (Runtime.getRuntime().maxMemory() / PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID);
        int cacheSize = (int) (maxMemory * memoryPart);
        LruCache<ImageCacheKey, Bitmap> newImageCache = new LruCache<ImageCacheKey, Bitmap>(cacheSize) { // from class: com.vkontakte.android.photopicker.controller.ImageCache.1
            /* JADX INFO: Access modifiers changed from: protected */
            @Override // android.util.LruCache
            public int sizeOf(ImageCacheKey key, Bitmap bitmap) {
                return bitmap.getByteCount() / 1024;
            }
        };
        return newImageCache;
    }

    public static class ImageCacheKey {
        public boolean enhanced;
        public int filterId;
        public boolean fullSize;
        public final LinkedList<StyleEntry.GeometryOperation> geometryOperations = new LinkedList<>();
        public int id;
        public String text;

        private ImageCacheKey() {
        }

        public ImageCacheKey(ImageEntry imageEntry, boolean fullSize) {
            this.id = imageEntry.getId();
            this.fullSize = fullSize;
            this.filterId = imageEntry.getStyleEntry().filterId;
            this.enhanced = imageEntry.getStyleEntry().enhanced;
            this.text = imageEntry.getStyleEntry().text;
            this.geometryOperations.addAll(imageEntry.getStyleEntry().geometryOperations);
        }

        public boolean isStyled() {
            return (this.filterId == 0 && !this.enhanced && TextUtils.isEmpty(this.text) && this.geometryOperations.size() == 0) ? false : true;
        }

        public void dropStyle() {
            this.filterId = 0;
            this.enhanced = false;
            this.text = null;
            this.geometryOperations.clear();
        }

        /* JADX INFO: renamed from: clone, reason: merged with bridge method [inline-methods] */
        public ImageCacheKey m11clone() {
            ImageCacheKey key = new ImageCacheKey();
            key.id = this.id;
            key.fullSize = this.fullSize;
            key.filterId = this.filterId;
            key.enhanced = this.enhanced;
            key.text = this.text;
            key.geometryOperations.addAll(this.geometryOperations);
            return key;
        }

        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            ImageCacheKey key = (ImageCacheKey) o;
            if (this.enhanced == key.enhanced && this.filterId == key.filterId && this.fullSize == key.fullSize && this.id == key.id) {
                if (this.geometryOperations == null ? key.geometryOperations != null : !this.geometryOperations.equals(key.geometryOperations)) {
                    return false;
                }
                if (this.text != null) {
                    if (this.text.equals(key.text)) {
                        return true;
                    }
                } else if (key.text == null) {
                    return true;
                }
                return false;
            }
            return false;
        }

        public int hashCode() {
            int result = this.id;
            return (((((((((result * 31) + (this.fullSize ? 1 : 0)) * 31) + this.filterId) * 31) + (this.enhanced ? 1 : 0)) * 31) + (this.text != null ? this.text.hashCode() : 0)) * 31) + (this.geometryOperations != null ? this.geometryOperations.hashCode() : 0);
        }

        public String toString() {
            return "ImageCacheKey{id=" + this.id + ", fullSize=" + this.fullSize + ", filterId=" + this.filterId + ", enhanced=" + this.enhanced + ", text='" + this.text + "', geometryOperations=" + this.geometryOperations + '}';
        }
    }
}
