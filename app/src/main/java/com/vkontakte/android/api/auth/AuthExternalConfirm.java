package com.vkontakte.android.api.auth;

import com.vkontakte.android.api.ResultlessAPIRequest;
import com.vkontakte.android.api.annotations.ForceHTTPS;

/* JADX INFO: loaded from: classes.dex */
@ForceHTTPS
public class AuthExternalConfirm extends ResultlessAPIRequest {
    public AuthExternalConfirm(String sid, String password, String code) {
        super("auth.externalConfirm");
        param("sid", sid);
        param("password", password);
        if (code != null) {
            param("code", code);
        }
    }
}
