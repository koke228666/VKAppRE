package com.vkontakte.android.photopicker.core;

import android.content.Context;

/* JADX INFO: loaded from: classes.dex */
public class AppContext {
    private static volatile Context appContext;

    public static Context getAppContext() {
        return appContext;
    }

    public static void setAppContext(Context appContext2) {
        appContext = appContext2;
    }
}
