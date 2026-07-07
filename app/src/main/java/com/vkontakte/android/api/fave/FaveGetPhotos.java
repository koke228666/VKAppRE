package com.vkontakte.android.api.fave;

import com.vkontakte.android.Photo;
import com.vkontakte.android.api.ListAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class FaveGetPhotos extends ListAPIRequest<Photo> {
    public FaveGetPhotos(int offset, int count) {
        super("fave.getPhotos", Photo.class);
        param("offset", offset).param("count", count);
        param("photo_sizes", 1);
    }
}
