package com.vkontakte.android.photopicker.utils;

import android.content.Context;
import android.media.MediaScannerConnection;
import android.os.Environment;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import com.vkontakte.android.photopicker.core.AppContext;
import java.io.File;

/* JADX INFO: loaded from: classes.dex */
public class PhotoPickerUtils {

    public interface ViewCallback {
        void view(View view);
    }

    private PhotoPickerUtils() {
    }

    public static boolean isUiThread() {
        return Looper.getMainLooper().getThread() == Thread.currentThread();
    }

    public static DisplayMetrics getDisplayMetrics() {
        WindowManager windowManager = (WindowManager) AppContext.getAppContext().getSystemService("window");
        DisplayMetrics metrics = new DisplayMetrics();
        windowManager.getDefaultDisplay().getMetrics(metrics);
        return metrics;
    }

    public static int getScreenWidth() {
        return getDisplayMetrics().widthPixels;
    }

    public static int getScreenHeight() {
        return getDisplayMetrics().heightPixels;
    }

    public static int getStatusBarHeight() {
        int resourceId = AppContext.getAppContext().getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId <= 0) {
            return 0;
        }
        int result = AppContext.getAppContext().getResources().getDimensionPixelSize(resourceId);
        return result;
    }

    public static boolean isExternalStorageRemovable() {
        return Environment.isExternalStorageRemovable();
    }

    public static void addPhotoToGallery(Context context, File f, MediaScannerConnection.OnScanCompletedListener listener) {
        MediaScannerConnection.scanFile(context, new String[]{f.getAbsolutePath()}, new String[]{"image/jpeg"}, listener);
    }

    public static void iterateOverViews(ViewGroup viewGroup, ViewCallback callback) {
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            View v = viewGroup.getChildAt(i);
            callback.view(v);
            if (v instanceof ViewGroup) {
                iterateOverViews((ViewGroup) v, callback);
            }
        }
    }

    public static int getXOnScreen(View v) {
        int[] coords = new int[2];
        v.getLocationOnScreen(coords);
        return coords[0];
    }

    public static int getYOnScreen(View v) {
        int[] coords = new int[2];
        v.getLocationOnScreen(coords);
        return coords[1];
    }
}
