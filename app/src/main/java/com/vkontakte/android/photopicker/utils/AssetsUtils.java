package com.vkontakte.android.photopicker.utils;

/* JADX INFO: loaded from: classes.dex */
public class AssetsUtils {
    public static String getBaseFolder() {
        return "imagepicker/";
    }

    public static String getFiltersFolder() {
        return getBaseFolder() + "filters/";
    }

    public static String getPreviewsFolder() {
        return getBaseFolder() + "previews/";
    }

    public static String getFontPath(String fileName) {
        return getBaseFolder() + fileName;
    }
}
