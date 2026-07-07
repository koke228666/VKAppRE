package com.vkontakte.android.api.account;

import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.ListAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class AccountGetBanned extends ListAPIRequest<UserProfile> {
    public AccountGetBanned(int offset, int count) {
        super("account.getBanned", UserProfile.class);
        param("offset", offset).param("count", count);
        param("fields", "photo_100,photo_50");
    }
}
