package com.vkontakte.android.api.newsfeed;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class NewsfeedDeleteBan extends ResultlessAPIRequest {
    public NewsfeedDeleteBan(int id) {
        super("newsfeed.deleteBan");
        if (id <= 0) {
            param("group_ids", -id);
        } else {
            param("user_ids", id);
        }
    }
}
