package com.vkontakte.android.photopicker.controller;

import android.content.Context;
import com.vkontakte.android.photopicker.core.AppContext;
import com.vkontakte.android.photopicker.model.AlbumEntry;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/* JADX INFO: loaded from: classes.dex */
public class MainController {
    private static final float EXECUTOR_POOL_SIZE_PER_CORE = 1.0f;
    private static MainController instance;
    private List<AlbumEntry> bucketList;
    private ExecutorService cameraExecutor;
    private ExecutorService diskExecutor;
    private ImageCache imageCache;
    private MediaStoreController mediaStoreController;

    public static synchronized MainController getInstance() {
        if (instance == null) {
            instance = new MainController();
        }
        return instance;
    }

    public void init(Context context) {
        AppContext.setAppContext(context);
    }

    public void dropState() {
        getInstance().getMediaStoreController().setAlbumEntries(null);
    }

    public synchronized MediaStoreController getMediaStoreController() {
        if (this.mediaStoreController == null) {
            this.mediaStoreController = new MediaStoreController();
        }
        return this.mediaStoreController;
    }

    public synchronized ExecutorService getDiskExecutorService() {
        if (this.diskExecutor == null || this.diskExecutor.isShutdown()) {
            int numThreads = Math.round(Runtime.getRuntime().availableProcessors() * 1.0f);
            this.diskExecutor = Executors.newFixedThreadPool(numThreads, new ThreadFactory() { // from class: com.vkontakte.android.photopicker.controller.MainController.1
                @Override // java.util.concurrent.ThreadFactory
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r);
                    t.setPriority(5);
                    return t;
                }
            });
        }
        return this.diskExecutor;
    }

    public synchronized ExecutorService getCameraExecutorService() {
        if (this.cameraExecutor == null) {
            this.cameraExecutor = Executors.newSingleThreadExecutor();
        }
        return this.cameraExecutor;
    }

    public ImageCache getImageCache() {
        if (this.imageCache == null) {
            synchronized (MainController.class) {
                if (this.imageCache == null) {
                    this.imageCache = new ImageCache();
                }
            }
        }
        return this.imageCache;
    }

    public synchronized void shutdown() {
        if (this.diskExecutor != null) {
            this.diskExecutor.shutdown();
        }
        instance = null;
    }
}
