package com.vkontakte.android.api.newsfeed;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class NewsfeedUnsubscribe extends ResultlessAPIRequest {
    public NewsfeedUnsubscribe(int oid, int id, int type) {
        super("newsfeed.unsubscribe");
        param("owner_id", oid).param("item_id", id);
        switch (type) {
            case 1:
                param("type", "photo");
                break;
            case 2:
                param("type", "video");
                break;
            case 3:
                param("type", "note");
                break;
            case 4:
                param("type", "topic");
                break;
            default:
                param("type", "post");
                break;
        }
    }
}
