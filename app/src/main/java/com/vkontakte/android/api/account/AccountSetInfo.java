package com.vkontakte.android.api.account;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class AccountSetInfo extends ResultlessAPIRequest {
    public AccountSetInfo(int flags) {
        super("account.setInfo");
        param("intro", flags);
    }
}
