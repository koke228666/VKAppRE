package com.vkontakte.android.api.users;

import com.vkontakte.android.Global;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.ListAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class UsersGetFollowers extends ListAPIRequest<UserProfile> {
    public UsersGetFollowers(int uid, int offset, int count) {
        super("users.getFollowers", UserProfile.class);
        param("fields", Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
        param("user_id", uid);
        param("offset", offset);
        param("count", count);
    }
}
