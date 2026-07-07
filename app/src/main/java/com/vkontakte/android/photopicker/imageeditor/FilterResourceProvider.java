package com.vkontakte.android.photopicker.imageeditor;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.LruCache;
import com.vkontakte.android.photopicker.core.AppContext;
import com.vkontakte.android.photopicker.core.Logger;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Scanner;

/* JADX INFO: loaded from: classes.dex */
public class FilterResourceProvider {
    private static final String TAG = "FilterResourceProvider";
    private static final LruCache<String, Bitmap> bitmaps = createImageCache(0.33333334f);
    private static final HashMap<String, String> shaders = new HashMap<>();

    private static LruCache<String, Bitmap> createImageCache(float memoryPart) {
        int maxMemory = (int) (Runtime.getRuntime().maxMemory() / PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID);
        int cacheSize = (int) (maxMemory * memoryPart);
        LruCache<String, Bitmap> newImageCache = new LruCache<String, Bitmap>(cacheSize) { // from class: com.vkontakte.android.photopicker.imageeditor.FilterResourceProvider.1
            /* JADX INFO: Access modifiers changed from: protected */
            @Override // android.util.LruCache
            public int sizeOf(String key, Bitmap bitmap) {
                return bitmap.getByteCount() / 1024;
            }
        };
        return newImageCache;
    }

    public static String getShader(Filter filter) {
        String res = shaders.get(filter.shortName);
        if (res == null) {
            try {
                res = getFilterShader(filter.shortName);
                shaders.put(filter.shortName, res);
                return res;
            } catch (IOException e) {
                Logger.e(TAG, "", e);
                return res;
            }
        }
        return res;
    }

    public static Bitmap getTexture(Filter filter, String key) {
        String realKey = getKey(filter, key);
        Bitmap res = bitmaps.get(realKey);
        if (res == null) {
            try {
                res = readFilterTexture(pathForTexture(filter, key));
                if (res != null) {
                    bitmaps.put(realKey, res);
                }
            } catch (IOException e) {
                Logger.e(TAG, "", e);
            }
        }
        return res;
    }

    private static String getKey(Filter filter, String key) {
        return filter.shortName + key;
    }

    private static Bitmap readFilterTexture(String path) throws IOException {
        InputStream stream = AppContext.getAppContext().getAssets().open(path);
        return BitmapFactory.decodeStream(stream);
    }

    private static String pathForTexture(Filter filter, String textureName) {
        String folderName = textureName.startsWith("filter_") ? "common" : filter.shortName;
        if (textureName.startsWith("filter_")) {
            textureName = textureName.substring(7, textureName.length());
        } else if (textureName.startsWith(filter.shortName + "_")) {
            textureName = textureName.substring(filter.shortName.length() + 1, textureName.length());
        }
        return "photopicker/filters/" + folderName + "/" + textureName;
    }

    private static String streamToString(InputStream stream) throws IOException {
        Scanner scanner = new Scanner(stream, "UTF-8").useDelimiter("\\A");
        String result = scanner.hasNext() ? scanner.next() : null;
        stream.close();
        return result;
    }

    private static String getFilterShader(String filterName) throws IOException {
        InputStream stream = AppContext.getAppContext().getAssets().open("photopicker/filters/" + filterName + "/" + filterName + ".fsh");
        return streamToString(stream);
    }
}
