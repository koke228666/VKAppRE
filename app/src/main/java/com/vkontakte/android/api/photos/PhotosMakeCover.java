package com.vkontakte.android.api.photos;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class PhotosMakeCover extends ResultlessAPIRequest {
    public PhotosMakeCover(int oid, int pid, int aid) {
        super("photos.makeCover");
        param("owner_id", oid).param("photo_id", pid).param("album_id", aid);
    }
}
