package com.vkontakte.android.api.auth;

import com.vkontakte.android.api.ResultlessAPIRequest;
import com.vkontakte.android.api.annotations.ForceHTTPS;

/* JADX INFO: loaded from: classes.dex */
@ForceHTTPS
public class AuthValidatePhone extends ResultlessAPIRequest {
    public AuthValidatePhone(String sid, String phone, boolean voice) {
        super("auth.validatePhone");
        param("sid", sid);
        param("phone", phone);
        if (voice) {
            param("voice", 1);
        }
    }
}
