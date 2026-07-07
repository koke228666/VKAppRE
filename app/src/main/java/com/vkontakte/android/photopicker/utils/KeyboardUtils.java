package com.vkontakte.android.photopicker.utils;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.inputmethod.InputMethodManager;

/* JADX INFO: loaded from: classes.dex */
public class KeyboardUtils {
    private static Handler handler = new Handler(Looper.getMainLooper());

    public static void setSoftInputModeAdjustResize(Activity activity) {
        if (activity != null) {
            activity.getWindow().setSoftInputMode(16);
        }
    }

    public static void setSoftInputModeAdjustPan(Activity activity) {
        if (activity != null) {
            activity.getWindow().setSoftInputMode(32);
        }
    }

    public static void setSoftInputModeNothing(Activity activity) {
        if (activity != null) {
            if (Build.VERSION.SDK_INT >= 11) {
                activity.getWindow().setSoftInputMode(48);
            } else {
                activity.getWindow().setSoftInputMode(0);
            }
        }
    }

    public static void showKeyboard(final View view) {
        final Activity activity;
        Context context = view.getContext();
        if (context != null && (context instanceof Activity) && (activity = (Activity) context) != null) {
            handler.postDelayed(new Runnable() { // from class: com.vkontakte.android.photopicker.utils.KeyboardUtils.1
                @Override // java.lang.Runnable
                public void run() {
                    view.requestFocus();
                    if (activity != null) {
                        InputMethodManager imm = (InputMethodManager) activity.getSystemService("input_method");
                        imm.showSoftInput(view, 1);
                    }
                }
            }, 10L);
        }
    }

    public static void hideKeyboard(Context context) {
        if (context != null && (context instanceof Activity)) {
            final Activity activity = (Activity) context;
            handler.postDelayed(new Runnable() { // from class: com.vkontakte.android.photopicker.utils.KeyboardUtils.2
                @Override // java.lang.Runnable
                public void run() {
                    InputMethodManager inputManager = (InputMethodManager) activity.getSystemService("input_method");
                    inputManager.hideSoftInputFromWindow(activity.getWindow().getDecorView().getWindowToken(), 0);
                }
            }, 10L);
        }
    }
}
