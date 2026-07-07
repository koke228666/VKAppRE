package com.vkontakte.android.api.photos;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class PhotosDelete extends ResultlessAPIRequest {
    public PhotosDelete(int oid, int pid) {
        super("photos.delete");
        param("owner_id", oid).param("photo_id", pid);
    }
}
