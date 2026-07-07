package com.vkontakte.android.api.auth;

import com.vkontakte.android.Auth;
import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class AuthConfirm extends APIRequest<Integer> {
    public AuthConfirm(String phone, String code, String pass) {
        super("auth.confirm");
        param("phone", phone);
        param("code", code);
        if (pass != null) {
            param("password", pass);
        }
        param("client_id", Auth.API_ID);
        param("client_secret", Auth.API_SECRET);
        param("intro", 3);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Integer parse(JSONObject o) {
        try {
            return Integer.valueOf(o.getJSONObject("response").optInt("user_id"));
        } catch (Exception e) {
            return null;
        }
    }
}
