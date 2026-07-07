package com.vkontakte.android.api.photos;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class PhotosDeleteAlbum extends ResultlessAPIRequest {
    public PhotosDeleteAlbum(int aid, int gid) {
        super("photos.deleteAlbum");
        param("album_id", aid);
        if (gid > 0) {
            param("group_id", gid);
        }
    }
}
