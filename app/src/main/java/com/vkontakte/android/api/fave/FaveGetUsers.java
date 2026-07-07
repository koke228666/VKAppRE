package com.vkontakte.android.api.fave;

import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.ListAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class FaveGetUsers extends ListAPIRequest<UserProfile> {
    public FaveGetUsers(int offset, int count) {
        super("fave.getUsers", UserProfile.class);
        param("fields", "photo_100,photo_50,online");
        param("offset", offset).param("count", count);
    }
}
