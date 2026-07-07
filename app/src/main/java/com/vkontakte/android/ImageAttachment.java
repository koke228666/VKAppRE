package com.vkontakte.android;

import android.graphics.Bitmap;
import android.view.View;

/* JADX INFO: loaded from: classes.dex */
public interface ImageAttachment {
    void clearImage(View view);

    String getImageURL();

    void setImage(View view, Bitmap bitmap, boolean z);
}
