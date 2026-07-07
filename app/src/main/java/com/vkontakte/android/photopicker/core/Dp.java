package com.vkontakte.android.photopicker.core;

import android.content.Context;

/* JADX INFO: loaded from: classes.dex */
public class Dp {
    public static int toPx(int dp) {
        Context context = AppContext.getAppContext();
        if (context == null) {
            return 0;
        }
        float scale = context.getResources().getDisplayMetrics().density;
        return (int) ((dp * scale) + 0.5f);
    }
}
