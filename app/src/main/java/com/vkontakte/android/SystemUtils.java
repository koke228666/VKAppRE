package com.vkontakte.android;

import android.os.Build;

/* JADX INFO: loaded from: classes.dex */
public class SystemUtils {
    public static final boolean IS_ART_RUNTIME;

    static {
        IS_ART_RUNTIME = Build.VERSION.SDK_INT >= 21 || isArt();
    }

    private static boolean isArt() {
        String ver = System.getProperty("java.vm.version");
        if (ver == null) {
            return false;
        }
        try {
            int version = Integer.parseInt(ver.split("\\.")[0]);
            return version >= 2;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
