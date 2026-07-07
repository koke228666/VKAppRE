package com.vkontakte.android.photopicker.imageeditor;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.opengl.GLES20;
import android.text.TextUtils;
import com.vkontakte.android.photopicker.R;
import com.vkontakte.android.photopicker.controller.ImageCache;
import com.vkontakte.android.photopicker.controller.MainController;
import com.vkontakte.android.photopicker.core.AppContext;
import com.vkontakte.android.photopicker.core.Logger;
import com.vkontakte.android.photopicker.imageeditor.gpuimage.GPUImage;
import com.vkontakte.android.photopicker.imageeditor.gpuimage.GPUImageAutoFixFilter;
import com.vkontakte.android.photopicker.imageeditor.gpuimage.GPUImageFilter;
import com.vkontakte.android.photopicker.imageeditor.gpuimage.GPUImageFilterGroup;
import com.vkontakte.android.photopicker.model.ImageEntry;
import com.vkontakte.android.photopicker.model.StyleEntry;
import com.vkontakte.android.photopicker.utils.BitmapUtils;
import com.vkontakte.android.photopicker.utils.ImageLoader;
import com.vkontakte.android.photopicker.utils.PhotoPickerUtils;
import java.util.LinkedList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

/* JADX INFO: loaded from: classes.dex */
public class ImageProcessor {
    private static final boolean ENABLE_DEBUG_LOG = true;
    private static final String TAG = "GLImageProcessor";
    private static Bitmap filterBitmap;
    private static ImageCache.ImageCacheKey filterKey;
    private static final ExecutorService filterExecutor = Executors.newSingleThreadExecutor();
    public static final Filter[] filters = {new Filter("Normal", "normal", R.drawable.filter_normal, new String[0]), new Filter("Pro", "pro", R.drawable.filter_pro, "filter_blackboard.jpg", "pro_overlaymap.png", "pro_map.png"), new Filter("Horus", "horus", R.drawable.filter_horus, "filter_blackboard.jpg", "horus_overlaymap.png", "horus_map.png"), new Filter("Latona", "latona", R.drawable.filter_latona, "latona_map.png", "latona_softlight.png", "latona_curves.png"), new Filter("Aurora", "aurora", R.drawable.filter_aurora, "aurora_curves.png", "aurora_overlaymap.png", "aurora_vignettemap.png", "aurora_blowout.png", "aurora_map.png"), new Filter("Liber", "liber", R.drawable.filter_liber, "liber_map.png", "liber_vignettemap.png"), new Filter("Zaria", "zaria", R.drawable.filter_zaria, "zaria_map.png"), new Filter("Vesta", "vesta", R.drawable.filter_vesta, "vesta_overlay.png", "vesta_softlight.png", "vesta_curves.png", "vesta_overlaymapwarm.png", "vesta_colorshift.png"), new Filter("Fortuna", "fortuna", R.drawable.filter_fortuna, "fortuna_map.png", "fortuna_gradientmap.png", "fortuna_softlight.png"), new Filter("Nox", "nox", R.drawable.filter_nox, "nox_map.png"), new Filter("Veles", "veles", R.drawable.filter_veles, "veles_background.jpg", "veles_overlay.png", "veles_map.png"), new Filter("Minerva", "minerva", R.drawable.filter_minerva, "minerva_map.png", "minerva_gradientmap.png", "minerva_softlight.png", "filter_metal.jpg"), new Filter("Luna", "luna", R.drawable.filter_luna, new String[0]) { // from class: com.vkontakte.android.photopicker.imageeditor.ImageProcessor.1
        @Override // com.vkontakte.android.photopicker.imageeditor.Filter
        public GPUImageFilter getGPUImageFilter() {
            GPUImageFilter filter = new GPUImageFilter(GPUImageFilter.NO_FILTER_VERTEX_SHADER, FilterResourceProvider.getShader(this));
            return filter;
        }
    }, new Filter("Iris", "iris", R.drawable.filter_iris, "iris_edgeburn.jpg", "iris_gradientmap.png", "iris_softlight.png", "filter_metal.jpg"), new Filter("Terra", "terra", R.drawable.filter_terra, "terra_map.png"), new Filter("Genius", "genius", R.drawable.filter_genius, "genius_map.png", "genius_metal.jpg", "genius_softlight.png", "genius_curves.png"), new Filter("Vesper", "vesper", R.drawable.filter_vesper, "vesper_map.png", "vesper_vignettemap.png"), new Filter("Mitra", "mitra", R.drawable.filter_mitra, "filter_blackboard.jpg", "mitra_overlaymap.png", "mitra_map.png", "mitra_bigmap.png"), new Filter("Diana", "diana", R.drawable.filter_diana, new String[0]) { // from class: com.vkontakte.android.photopicker.imageeditor.ImageProcessor.2
        @Override // com.vkontakte.android.photopicker.imageeditor.Filter
        public GPUImageFilter getGPUImageFilter() {
            GPUImageFilter filter = new GPUImageFilter(GPUImageFilter.NO_FILTER_VERTEX_SHADER, FilterResourceProvider.getShader(this)) { // from class: com.vkontakte.android.photopicker.imageeditor.ImageProcessor.2.1
                @Override // com.vkontakte.android.photopicker.imageeditor.gpuimage.GPUImageFilter
                public void onInit() {
                    super.onInit();
                    runOnDraw(new Runnable() { // from class: com.vkontakte.android.photopicker.imageeditor.ImageProcessor.2.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (getProgram() != 0) {
                                float[] matrix = {0.3588f, 0.7044f, 0.1368f, 0.0f, 0.299f, 0.587f, 0.114f, 0.0f, 0.2392f, 0.4696f, 0.0912f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f};
                                GLES20.glUniform1f(GLES20.glGetUniformLocation(getProgram(), "intensity"), 1.0f);
                                GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(getProgram(), "colorMatrix"), 1, false, matrix, 0);
                            }
                        }
                    });
                }
            };
            return filter;
        }
    }};

    public interface ImageProcessorCallback {
        void onStylingFinished(Bitmap bitmap);
    }

    public static void applyFilter(final ImageEntry entry, final int filterId, final ImageProcessorCallback callback) {
        if (filterId == 0) {
            entry.getStyleEntry().filterId = 0;
            applyStyleAsync(entry, true, callback);
        } else {
            filterExecutor.submit(new Runnable() { // from class: com.vkontakte.android.photopicker.imageeditor.ImageProcessor.3
                @Override // java.lang.Runnable
                public void run() {
                    callCallback(filter());
                }

                private Bitmap filter() {
                    ImageCache imageCache = MainController.getInstance().getImageCache();
                    ImageCache.ImageCacheKey key = entry.getDisplayImageKey();
                    key.filterId = filterId;
                    Bitmap cacheBitmap = imageCache.get(key);
                    if (cacheBitmap == null) {
                        String text = entry.getStyleEntry().text;
                        key.filterId = 0;
                        key.text = null;
                        entry.getStyleEntry().filterId = 0;
                        entry.getStyleEntry().text = null;
                        if (ImageProcessor.filterBitmap == null || !key.equals(ImageProcessor.filterKey)) {
                            initTexture(ImageProcessor.applyStyleInternal(entry, true));
                        }
                        if (ImageProcessor.filterBitmap != null) {
                            GPUImage gpuImage = new GPUImage(AppContext.getAppContext());
                            try {
                                long startImageSet = System.currentTimeMillis();
                                gpuImage.setImage(ImageProcessor.filterBitmap);
                                Logger.d("tmp", "image set " + (System.currentTimeMillis() - startImageSet) + " ms");
                                long startFilterSet = System.currentTimeMillis();
                                gpuImage.setFilter(ImageProcessor.filters[filterId].getGPUImageFilter());
                                Logger.d("tmp", "filter set " + (System.currentTimeMillis() - startFilterSet) + " ms");
                                long startFilterApply = System.currentTimeMillis();
                                Bitmap resultBitmap = gpuImage.getBitmapWithFilterApplied();
                                Logger.d("tmp", "filter apply " + (System.currentTimeMillis() - startFilterApply) + " ms");
                                entry.getStyleEntry().text = text;
                                if (entry.getStyleEntry().isText()) {
                                    TextPainter.drawLobsterForBitmap(new Canvas(resultBitmap), resultBitmap.getWidth(), resultBitmap.getHeight(), entry.getStyleEntry());
                                }
                                entry.getStyleEntry().filterId = filterId;
                                if (resultBitmap != null) {
                                    imageCache.put(entry.getDisplayImageKey(), resultBitmap);
                                }
                                gpuImage.deleteImage();
                                return resultBitmap;
                            } catch (Exception e) {
                                Logger.e(ImageProcessor.TAG, "", e);
                                gpuImage.deleteImage();
                                return null;
                            }
                        }
                        return null;
                    }
                    return cacheBitmap;
                }

                private void initTexture(Bitmap bmp) {
                    Bitmap unused = ImageProcessor.filterBitmap = bmp;
                    ImageCache.ImageCacheKey unused2 = ImageProcessor.filterKey = entry.getDisplayImageKey();
                    ImageProcessor.filterKey.filterId = 0;
                }

                private void callCallback(Bitmap bmp) {
                    entry.getStyleEntry().filterId = filterId;
                    callback.onStylingFinished(bmp);
                }
            });
        }
    }

    public static void applyStyleAsync(final ImageEntry entry, final boolean fullSize, final ImageProcessorCallback callback) {
        filterExecutor.submit(new Runnable() { // from class: com.vkontakte.android.photopicker.imageeditor.ImageProcessor.4
            @Override // java.lang.Runnable
            public void run() {
                try {
                    callback.onStylingFinished(ImageProcessor.applyStyleInternal(entry, fullSize));
                } catch (Exception e) {
                    Logger.d(ImageProcessor.TAG, "", e);
                }
            }
        });
    }

    public static Bitmap applyStyleSync(final ImageEntry entry, final boolean fullSize) {
        final Bitmap[] result = new Bitmap[1];
        final Semaphore lock = new Semaphore(0);
        filterExecutor.submit(new Runnable() { // from class: com.vkontakte.android.photopicker.imageeditor.ImageProcessor.5
            @Override // java.lang.Runnable
            public void run() {
                try {
                    result[0] = ImageProcessor.applyStyleInternal(entry, fullSize);
                } catch (Exception e) {
                    Logger.e(ImageProcessor.TAG, e);
                }
                lock.release();
            }
        });
        try {
            lock.acquire();
        } catch (InterruptedException e) {
            Logger.d(TAG, "", e);
        }
        return result[0];
    }

    public static Bitmap applyStyleSync(final ImageEntry entry, final Bitmap bmp) {
        final Bitmap[] result = new Bitmap[1];
        final Semaphore lock = new Semaphore(0);
        filterExecutor.submit(new Runnable() { // from class: com.vkontakte.android.photopicker.imageeditor.ImageProcessor.6
            @Override // java.lang.Runnable
            public void run() {
                try {
                    StyleEntry s = entry.getStyleEntry();
                    result[0] = ImageProcessor.apply(s.enhanced, s.filterId, s.geometryOperations, s.text, bmp, entry, true, false);
                } catch (Exception e) {
                    Logger.e(ImageProcessor.TAG, e);
                }
                lock.release();
            }
        });
        try {
            lock.acquire();
        } catch (InterruptedException e) {
            Logger.d(TAG, "", e);
        }
        return result[0];
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Bitmap applyStyleInternal(ImageEntry entry, boolean fullSize) {
        ImageCache imageCache = MainController.getInstance().getImageCache();
        ImageCache.ImageCacheKey imageCacheKey = fullSize ? entry.getDisplayImageKey().m11clone() : entry.getThumbnailImageKey().m11clone();
        StyleEntry styleEntry = entry.getStyleEntry();
        Bitmap bitmapFromCache = imageCache.get(imageCacheKey);
        if (bitmapFromCache != null) {
            return bitmapFromCache;
        }
        imageCacheKey.dropStyle();
        Bitmap bitmapFromCache2 = imageCache.get(imageCacheKey);
        if (bitmapFromCache2 != null) {
            return apply(styleEntry.enhanced, styleEntry.filterId, styleEntry.geometryOperations, styleEntry.text, bitmapFromCache2, entry, fullSize, true);
        }
        Bitmap bitmapFromCache3 = fullSize ? ImageLoader.getDisplayImage(entry) : ImageLoader.getThumbnailImage(entry);
        if (bitmapFromCache3 != null) {
            return apply(styleEntry.enhanced, styleEntry.filterId, styleEntry.geometryOperations, styleEntry.text, bitmapFromCache3, entry, fullSize, true);
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Bitmap apply(boolean enhance, int filterId, LinkedList<StyleEntry.GeometryOperation> geometryOperations, String text, Bitmap bitmap, ImageEntry imageEntry, boolean fullSize, boolean putToCache) {
        int rotation;
        if (fullSize) {
            Logger.d(TAG, "\n\nenhance: " + enhance + "\nfilter: " + filterId + "\ngeometry operations: " + (geometryOperations != null ? TextUtils.join(", ", geometryOperations) : "null") + "\ntext: " + text + "\nfullSize: " + fullSize);
        }
        long start = System.currentTimeMillis();
        bitmap.getWidth();
        bitmap.getHeight();
        Bitmap resultBitmap = bitmap;
        GPUImage gpuImage = new GPUImage(AppContext.getAppContext());
        if (enhance || filterId != 0) {
            System.currentTimeMillis();
            try {
                gpuImage.setImage(resultBitmap);
                if (enhance && filterId != 0) {
                    Filter filter = filters[filterId];
                    GPUImageFilterGroup multiplyAutofix = new GPUImageFilterGroup();
                    multiplyAutofix.addFilter(new GPUImageAutoFixFilter(resultBitmap));
                    multiplyAutofix.addFilter(filter.getGPUImageFilter());
                    gpuImage.setFilter(multiplyAutofix);
                } else if (enhance) {
                    gpuImage.setFilter(new GPUImageAutoFixFilter(resultBitmap));
                } else if (filterId != 0) {
                    gpuImage.setFilter(filters[filterId].getGPUImageFilter());
                }
                resultBitmap = gpuImage.getBitmapWithFilterApplied();
            } catch (Exception e) {
                Logger.e(TAG, "", e);
            }
        }
        gpuImage.deleteImage();
        long startGops = System.currentTimeMillis();
        if (geometryOperations != null && geometryOperations.size() > 0) {
            int rotation2 = 0;
            for (StyleEntry.GeometryOperation go : geometryOperations) {
                if (go.type == StyleEntry.GeometryOperationType.ROTATE) {
                    rotation2 += 90;
                } else if (go.type == StyleEntry.GeometryOperationType.CROP) {
                    if (rotation2 != 0 && (rotation2 = rotation2 % 360) != 0) {
                        Bitmap tmp = resultBitmap;
                        resultBitmap = rotateBitmap(tmp, rotation2);
                        if (tmp != resultBitmap && tmp != bitmap) {
                            tmp.recycle();
                        }
                        rotation2 = 0;
                    }
                    Bitmap tmp2 = resultBitmap;
                    resultBitmap = cropBitmap(resultBitmap, go.data);
                    if (tmp2 != resultBitmap && tmp2 != bitmap) {
                        tmp2.recycle();
                    }
                }
            }
            if (rotation2 != 0 && (rotation = rotation2 % 360) != 0) {
                Bitmap tmp3 = resultBitmap;
                resultBitmap = rotateBitmap(resultBitmap, rotation);
                if (tmp3 != resultBitmap && tmp3 != bitmap) {
                    tmp3.recycle();
                }
            }
        }
        Logger.d(TAG, "Finish geometry operations: " + (System.currentTimeMillis() - startGops) + "ms");
        if (!TextUtils.isEmpty(text)) {
            int MAX_DIMENSION = (int) ((PhotoPickerUtils.getScreenWidth() * 2.0f) / 3.0f);
            if (resultBitmap.getWidth() < MAX_DIMENSION) {
                resultBitmap = BitmapUtils.scaleBitmap(resultBitmap, MAX_DIMENSION);
            } else if (resultBitmap == bitmap) {
                resultBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true);
            }
            TextPainter.drawLobsterForBitmap(new Canvas(resultBitmap), resultBitmap.getWidth(), resultBitmap.getHeight(), imageEntry.getStyleEntry());
        }
        MainController.getInstance().getImageCache().put(fullSize ? imageEntry.getDisplayImageKey() : imageEntry.getThumbnailImageKey(), resultBitmap);
        if (fullSize) {
            Logger.d(TAG, "Apply style total time " + (System.currentTimeMillis() - start) + "ms");
        }
        return resultBitmap;
    }

    private static Bitmap rotateBitmap(Bitmap source, int angle) {
        return BitmapUtils.rotateBitmap(source, angle);
    }

    private static Bitmap cropBitmap(Bitmap source, RectF cropArea) {
        return BitmapUtils.cropBitmap(source, cropArea);
    }
}
