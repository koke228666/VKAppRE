package com.vkontakte.android.api.newsfeed;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class NewsfeedAddBan extends ResultlessAPIRequest {
    public NewsfeedAddBan(int id) {
        super("newsfeed.addBan");
        if (id <= 0) {
            param("group_ids", -id);
        } else {
            param("user_ids", id);
        }
    }
}
