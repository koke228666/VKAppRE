package com.vkontakte.android.api.photos;

import com.vkontakte.android.Photo;
import com.vkontakte.android.api.ListAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class PhotosGetAll extends ListAPIRequest<Photo> {
    public PhotosGetAll(int oid, int offset, int count) {
        super("photos.getAll", Photo.class);
        param("owner_id", oid).param("offset", offset).param("count", count).param("extended", 1);
        param("photo_sizes", 1);
    }
}
