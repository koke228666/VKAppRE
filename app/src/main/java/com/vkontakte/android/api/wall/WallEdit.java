package com.vkontakte.android.api.wall;

import com.vkontakte.android.LongPollService;
import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class WallEdit extends ResultlessAPIRequest {
    public WallEdit(int postID, int oid, String text) {
        super("wall.edit");
        param("owner_id", oid);
        param("post_id", postID);
        param(LongPollService.EXTRA_MESSAGE, text);
    }
}
