package com.vkontakte.android.api.wall;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class WallDelete extends ResultlessAPIRequest {
    private static final String[] methods = {"wall.delete", "photos.delete", "video.delete"};

    public WallDelete(int ownerID, int postID, int type) {
        super(methods[type]);
        if (type == 0) {
            param("owner_id", ownerID).param("post_id", postID);
        }
        if (type == 1) {
            param("owner_id", ownerID).param("photo_id", postID);
        }
        if (type == 2) {
            param("owner_id", ownerID).param("video_id", postID);
        }
    }
}
