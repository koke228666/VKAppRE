package com.vkontakte.android.api.wall;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class WallSetFixed extends ResultlessAPIRequest {
    public WallSetFixed(int postID, int ownerID, boolean fixed) {
        super(fixed ? "wall.pin" : "wall.unpin");
        param("post_id", postID).param("owner_id", ownerID);
    }
}
