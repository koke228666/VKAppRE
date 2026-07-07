package com.vkontakte.android.api.account;

import com.vkontakte.android.api.ResultlessAPIRequest;
import com.vkontakte.android.fragments.GiftCategoryFragment;

/* JADX INFO: loaded from: classes.dex */
public class AccountBanUser extends ResultlessAPIRequest {
    public AccountBanUser(int uid, boolean ban) {
        super(ban ? "account.banUser" : "account.unbanUser");
        param("user_id", uid);
        param(GiftCategoryFragment.Extra.User, uid);
    }
}
