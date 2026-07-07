package com.vkontakte.android.ui.imageloader;

import android.os.Process;
import com.vkontakte.android.background.WorkerThread;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: classes.dex */
public class ImageLoaderThreadPool {
    private static final int THREAD_COUNT = 4;
    private static ThreadPoolExecutor cacheExecutor;
    private static WorkerThread canceler = new WorkerThread("ImageLoader canceler");
    private static ThreadPoolExecutor networkExecutor;

    static {
        networkExecutor = new ThreadPoolExecutor(4, 4, 60L, TimeUnit.SECONDS, new LinkedBlockingQueue(), new LoaderThreadFactory());
        cacheExecutor = new ThreadPoolExecutor(4, 4, 60L, TimeUnit.SECONDS, new LinkedBlockingQueue(), new LoaderThreadFactory());
        canceler.start();
    }

    static void enqueueTask(Runnable task) {
        networkExecutor.execute(task);
    }

    static void enqueueCachedTask(Runnable task) {
        cacheExecutor.execute(task);
    }

    static void enqueueCancellation(Runnable task) {
        canceler.postRunnable(task, 0);
    }

    private static class LoaderThreadFactory implements ThreadFactory {
        private int num;

        private LoaderThreadFactory() {
            this.num = 0;
        }

        static /* synthetic */ int access$104(LoaderThreadFactory x0) {
            int i = x0.num + 1;
            x0.num = i;
            return i;
        }

        @Override // java.util.concurrent.ThreadFactory
        public Thread newThread(Runnable r) {
            return new Thread(r) { // from class: com.vkontakte.android.ui.imageloader.ImageLoaderThreadPool.LoaderThreadFactory.1
                @Override // java.lang.Thread, java.lang.Runnable
                public void run() {
                    Process.setThreadPriority(10);
                    setName("ImageLoaderThread #" + LoaderThreadFactory.access$104(LoaderThreadFactory.this));
                    super.run();
                }
            };
        }
    }
}
