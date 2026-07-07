package com.vkontakte.android.api.photos;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class PhotosEdit extends ResultlessAPIRequest {
    public PhotosEdit(int oid, int pid, String descr) {
        super("photos.edit");
        param("owner_id", oid).param("photo_id", pid).param("caption", descr);
    }
}
