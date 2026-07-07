package com.vkontakte.android.ui.imageloader;

import android.graphics.Bitmap;

/* JADX INFO: loaded from: classes.dex */
public interface ListImageLoaderAdapter {
    int getCount();

    int getImageCountForItem(int i);

    String getImageURL(int i, int i2);

    void imageLoaded(int i, int i2, Bitmap bitmap);
}
