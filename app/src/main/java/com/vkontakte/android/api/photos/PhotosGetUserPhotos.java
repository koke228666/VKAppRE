package com.vkontakte.android.api.photos;

import com.vkontakte.android.Photo;
import com.vkontakte.android.api.ListAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class PhotosGetUserPhotos extends ListAPIRequest<Photo> {
    public PhotosGetUserPhotos(int oid, int offset, int count) {
        super("photos.getUserPhotos", Photo.class);
        param("user_id", oid).param("offset", offset).param("count", count).param("extended", 1).param("sort", "desc").param("photo_sizes", 1);
    }
}
