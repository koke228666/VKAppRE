package com.vkontakte.android.api.auth;

import com.vkontakte.android.Auth;
import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class AuthCheckPhone extends ResultlessAPIRequest {
    public AuthCheckPhone(String phone) {
        super("auth.checkPhone");
        param("phone", phone);
        param("client_id", Auth.API_ID);
        param("client_secret", Auth.API_SECRET);
    }
}
