package com.vkontakte.android;

import android.app.ActivityManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Looper;
import android.support.v4.view.MotionEventCompat;
import com.jakewharton.disklrucache.DiskLruCache;
import com.squareup.okhttp.Call;
import com.squareup.okhttp.ConnectionPool;
import com.squareup.okhttp.OkHttpClient;
import com.squareup.okhttp.Request;
import com.squareup.okhttp.Response;
import com.squareup.okhttp.ResponseBody;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.APIController;
import com.vkontakte.android.cache.LruCache;
import com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.PhantomReference;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: classes.dex */
public class ImageCache {
    public static final boolean DEBUG = false;
    private static OkHttpClient httpClient;
    public static File cacheDir = null;
    public static final int MAX_CACHE_SIZE_RAM = ((((ActivityManager) VKApplication.context.getSystemService("activity")).getMemoryClass() / 7) * 1024) * 1024;
    public static final long MAX_CACHE_SIZE_INTERNAL = 20971520;
    public static long maxCacheSize = MAX_CACHE_SIZE_INTERNAL;
    private static ArrayList<PhantomReference<Bitmap>> uncachedBitmaps = new ArrayList<>();
    private static ArrayList<WeakReference<ListImageLoaderWrapper>> registeredLoaders = new ArrayList<>();
    private static LruCache<String, Bitmap> cache = new LruCache<String, Bitmap>(MAX_CACHE_SIZE_RAM) { // from class: com.vkontakte.android.ImageCache.1
        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.vkontakte.android.cache.LruCache
        public int sizeOf(String key, Bitmap value) {
            return value.getRowBytes() * value.getHeight();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.vkontakte.android.cache.LruCache
        public void entryRemoved(boolean evicted, String key, Bitmap oldValue, Bitmap newValue) {
        }
    };
    private static DiskLruCache diskCache = null;
    private static final Object diskCacheLock = new Object();

    public interface ProgressCallback {
        void onProgressChanged(int i, int i2);
    }

    static {
        open();
    }

    public static void clearTopLevel() {
        cache.evictAll();
    }

    public static LruCache<String, Bitmap> getLruCache() {
        return cache;
    }

    public static void remove(String url) {
        cache.remove(url);
    }

    public static void put(String url, Bitmap bmp) {
        cache.put(url, bmp);
    }

    public static boolean isInTopCache(String url) {
        if (url == null) {
            return false;
        }
        if (url.startsWith("A")) {
            String[] urls = url.split("\\|");
            for (int i = 1; i < urls.length; i++) {
                if (_isInTopCache(urls[i])) {
                    return true;
                }
            }
        }
        return _isInTopCache(url);
    }

    private static boolean _isInTopCache(String url) {
        return (cache == null || url == null || !cache.contains(url) || cache.get(url) == null) ? false : true;
    }

    public static Bitmap getFromTop(String url) {
        if (url.startsWith("A")) {
            String[] urls = url.split("\\|");
            for (int i = 1; i < urls.length; i++) {
                if (_isInTopCache(urls[i])) {
                    return cache.get(urls[i]);
                }
            }
        }
        return cache.get(url);
    }

    public static boolean isInCache(String url) {
        Boolean dcache = false;
        if (cache.contains(url)) {
            return true;
        }
        try {
            waitForDiskCache();
            dcache = diskCache.get(fn(url)) != null;
        } catch (Exception e) {
            dcache = false;
        }
        return dcache;
    }

    private static String fn(String url) {
        return APIRequest.md5(url);
    }

    private static void open() {
        new Thread(new Runnable() { // from class: com.vkontakte.android.ImageCache.2
            @Override // java.lang.Runnable
            public void run() {
                synchronized (ImageCache.diskCacheLock) {
                    try {
                        DiskLruCache unused = ImageCache.diskCache = DiskLruCache.open(new File(VKApplication.context.getCacheDir(), "images"), 1, 1, ImageCache.MAX_CACHE_SIZE_INTERNAL);
                        for (WeakReference<ListImageLoaderWrapper> ref : ImageCache.registeredLoaders) {
                            if (ref.get() != null) {
                                ref.get().updateImages();
                            }
                        }
                        ImageCache.diskCacheLock.notifyAll();
                    } catch (Exception e) {
                        File journal = new File(VKApplication.context.getCacheDir(), "images/journal");
                        if (journal.exists()) {
                            journal.delete();
                        }
                        try {
                            ImageCache.diskCache = DiskLruCache.open(new File(VKApplication.context.getCacheDir(), "images"), 1, 1, ImageCache.MAX_CACHE_SIZE_INTERNAL);
                        } catch (Exception e2) {
                        }
                        ImageCache.diskCacheLock.notifyAll();
                    }
                }
            }
        }).start();
    }

    private static void waitForDiskCache() {
        if (diskCache == null && Looper.myLooper() != Looper.getMainLooper()) {
            synchronized (diskCacheLock) {
                if (diskCache == null) {
                    try {
                        diskCacheLock.wait();
                    } catch (Exception e) {
                    }
                }
            }
        }
    }

    public static void registerLoader(ListImageLoaderWrapper loader) {
        registeredLoaders.add(new WeakReference<>(loader));
        Iterator<WeakReference<ListImageLoaderWrapper>> itr = registeredLoaders.iterator();
        while (itr.hasNext()) {
            WeakReference<ListImageLoaderWrapper> ref = itr.next();
            if (ref.get() == null) {
                itr.remove();
            }
        }
    }

    private static int[] getSizeFromURL(String url) {
        String[] parts = url.split("\\|");
        int[] size = {0, 0};
        for (int i = 1; i < parts.length; i++) {
            String part = parts[i];
            if (part.length() != 0) {
                if (part.startsWith("w")) {
                    try {
                        size[0] = Integer.parseInt(part.substring(1));
                    } catch (Exception e) {
                    }
                } else if (part.startsWith("h")) {
                    try {
                        size[1] = Integer.parseInt(part.substring(1));
                    } catch (Exception e2) {
                    }
                }
            }
        }
        return size;
    }

    public static Bitmap get(String url) {
        return get(url, null, null, true);
    }

    public static Bitmap get(String url, RequestWrapper w, ProgressCallback pc, boolean decode) {
        DiskLruCache.Editor editor = null;
        DiskLruCache.Editor editor2 = null;
        if (url == null || url.length() == 0) {
            return null;
        }
        String realURL = url.split("\\|")[0];
        try {
            if (cache.contains(url)) {
                if (!decode) {
                    return null;
                }
                Bitmap bmp = cache.get(url);
                if (bmp == null) {
                    cache.remove(url);
                } else {
                    return bmp;
                }
            }
            waitForDiskCache();
            DiskLruCache.Snapshot entry = diskCache.get(fn(realURL));
            if (entry != null && (!decode || isValidBitmap(entry))) {
                InputStream in = entry.getInputStream(0);
                int[] size = getSizeFromURL(url);
                Bitmap bmp2 = decode ? decodeImage(in, size[0], size[1]) : null;
                in.close();
                if (decode) {
                    try {
                        cache.put(url, bmp2);
                        return bmp2;
                    } catch (Exception e) {
                        return bmp2;
                    }
                }
                return bmp2;
            }
            if (url.startsWith("content:")) {
                InputStream in2 = VKApplication.context.getContentResolver().openInputStream(Uri.parse(url));
                Bitmap bmp3 = decode ? decodeImage(in2, 0, 0) : null;
                in2.close();
                if (decode) {
                    try {
                        cache.put(url, bmp3);
                        return bmp3;
                    } catch (Exception e2) {
                        return bmp3;
                    }
                }
                return bmp3;
            }
            if (url.startsWith("file:")) {
                Uri uri = Uri.parse(url);
                int width = 0;
                if (uri.getQueryParameter("w") != null) {
                    width = Integer.parseInt(uri.getQueryParameter("w"));
                }
                BitmapFactory.Options opts = new BitmapFactory.Options();
                if (width > 0) {
                    opts.inJustDecodeBounds = true;
                    BitmapFactory.decodeFile(uri.getPath(), opts);
                    opts.inJustDecodeBounds = false;
                    int ssize = (int) Math.floor(opts.outWidth / width);
                    opts.inSampleSize = ssize;
                }
                Bitmap bmp4 = BitmapFactory.decodeFile(uri.getPath(), opts);
                try {
                    cache.put(url, bmp4);
                    return bmp4;
                } catch (Exception e3) {
                    return bmp4;
                }
            }
            DiskLruCache.Editor editor3 = null;
            try {
                editor = diskCache.edit(fn(realURL));
            } catch (Exception x) {
                Log.w("vk", x);
                if (0 != 0) {
                    editor3.abort();
                }
            }
            if (editor == null) {
                int editRetries = 0;
                while (editRetries < 50) {
                    editor2 = diskCache.edit(fn(realURL));
                    if (editor2 != null) {
                        break;
                    }
                    Thread.sleep(10L);
                    editRetries++;
                }
                if (editor2 != null) {
                    editor2.abort();
                    return get(url, w, pc, decode);
                }
                return null;
            }
            OutputStream out = editor.newOutputStream(0);
            boolean ok = downloadFile(realURL, w, pc, out);
            out.close();
            if (ok) {
                editor.commit();
                DiskLruCache.Snapshot entry2 = diskCache.get(fn(realURL));
                InputStream in3 = entry2.getInputStream(0);
                if (w != null) {
                    decode = w.decode;
                }
                if (decode && !isValidBitmap(entry2)) {
                    in3.close();
                    diskCache.remove(fn(realURL));
                    return null;
                }
                int[] size2 = getSizeFromURL(url);
                Bitmap bmp5 = decode ? decodeImage(in3, size2[0], size2[1]) : null;
                if (decode) {
                    try {
                        cache.put(url, bmp5);
                        return bmp5;
                    } catch (Exception e4) {
                        return bmp5;
                    }
                }
                return bmp5;
            }
            editor.abort();
            diskCache.remove(fn(url));
            return null;
        } catch (Throwable x2) {
            Log.w("vk", url, x2);
            Log.e("vk", "WTF2");
            return null;
        }
    }

    private static boolean isValidBitmap(DiskLruCache.Snapshot e) {
        int header = 0;
        int trailer = 0;
        InputStream is = e.getInputStream(0);
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            DataInputStream in = new DataInputStream(is);
            header = in.readInt();
            ((FileInputStream) is).getChannel().position(e.getLength(0) - 4);
            trailer = in.readInt();
        } catch (Throwable x) {
            Log.w("vk", x);
        }
        if (((-65536) & header) == -2621440 && (65535 & trailer) == 65497) {
            return true;
        }
        if (header == 1195984440 && (trailer & MotionEventCompat.ACTION_MASK) == 59) {
            return true;
        }
        if (header == -1991225785 && trailer == -1371381630) {
            return true;
        }
        try {
            is.close();
        } catch (Exception e2) {
        }
        return false;
    }

    private static Bitmap decodeImage(InputStream data, int w, int h) {
        if (data == null) {
            Log.w("vk", "tried to decode null image");
            return null;
        }
        try {
            BitmapFactory.Options opts1 = new BitmapFactory.Options();
            opts1.inJustDecodeBounds = true;
            if (data instanceof FileInputStream) {
                ((FileInputStream) data).getChannel().position(0L);
            }
            BitmapFactory.decodeStream(data, null, opts1);
            if (data instanceof FileInputStream) {
                ((FileInputStream) data).getChannel().position(0L);
            }
            int sampleSize = 1;
            if (w != 0 || h != 0) {
                if (w != 0) {
                    sampleSize = (int) Math.floor(opts1.outWidth / w);
                } else if (h != 0) {
                    sampleSize = (int) Math.floor(opts1.outHeight / h);
                }
            } else if (opts1.outWidth > 1500 || opts1.outHeight > 1500) {
                Log.e("vk", "Image too big: " + opts1.outWidth + "x" + opts1.outHeight);
                return null;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inDither = false;
            opts.inSampleSize = sampleSize;
            Bitmap bmp = BitmapFactory.decodeStream(data, null, opts);
            if (w != 0) {
                int dh = Math.round((bmp.getHeight() / bmp.getWidth()) * w);
                return Bitmap.createScaledBitmap(bmp, w, dh, true);
            }
            if (h != 0) {
                int dw = Math.round((bmp.getWidth() / bmp.getHeight()) * h);
                return Bitmap.createScaledBitmap(bmp, dw, h, true);
            }
            return bmp;
        } catch (Throwable t) {
            Log.e("vk", "OH SHI~", t);
            if (cache.size() > 1024) {
                cache.evictAll();
                System.gc();
                return decodeImage(data, w, h);
            }
            Log.e("vk", "WTF?!");
            return null;
        }
    }

    public static boolean downloadFile(String url, RequestWrapper w, ProgressCallback pc, OutputStream out) {
        if (httpClient == null) {
            httpClient = new OkHttpClient();
            httpClient.setConnectTimeout(15, TimeUnit.SECONDS);
            httpClient.setReadTimeout(15, TimeUnit.SECONDS);
            httpClient.setWriteTimeout(15, TimeUnit.SECONDS);
            httpClient.setConnectionPool(new ConnectionPool(20, 180000));
            httpClient.setCache(null);
        }
        InputStream is = null;
        ResponseBody rb = null;
        try {
            Request req = new Request.Builder()
                    .url(url)
                    .header("User-Agent", APIController.USER_AGENT)
                    .build();
            Call call = httpClient.newCall(req);
            if (w != null) {
                w.call = call;
            }
            Response resp = call.execute();
            rb = resp.body();
            is = rb.byteStream();
            int len = (int) rb.contentLength();
            int loaded = 0;
            byte[] rd = new byte[5120];
            int l;
            while ((l = is.read(rd)) > 0) {
                out.write(rd, 0, l);
                loaded += l;
                if (pc != null) {
                    pc.onProgressChanged(loaded, len);
                }
            }
            if (w != null) {
                w.call = null;
            }
            boolean success = len <= 0 || loaded == len;
            if (is != null) {
                try { is.close(); } catch (Exception e) {}
            }
            if (rb != null) {
                try { rb.close(); } catch (Exception e) {}
            }
            if (w != null) {
                w.call = null;
            }
            return success;
        } catch (Throwable e) {
            Log.w("vk", url, e);
            if (is != null) {
                try { is.close(); } catch (Exception ex) {}
            }
            if (rb != null) {
                try { rb.close(); } catch (Exception ex) {}
            }
            if (w != null) {
                w.call = null;
            }
            return false;
        }
    }

    public static void clear() {
        try {
            waitForDiskCache();
            diskCache.delete();
        } catch (Exception e) {
        }
        open();
    }

    public static class RequestWrapper {
        public Call call;
        public boolean decode = true;

        public void cancel() {
            if (this.call != null) {
                this.call.cancel();
            }
            this.call = null;
        }
    }
}
