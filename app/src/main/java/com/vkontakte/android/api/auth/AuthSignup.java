package com.vkontakte.android.api.auth;

import com.vkontakte.android.Auth;
import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class AuthSignup extends APIRequest<String> {
    public AuthSignup(String firstName, String lastName, int gender, String phone, String sid, boolean voice) {
        super("auth.signup");
        param("first_name", firstName);
        param("last_name", lastName);
        param("sex", gender);
        param("phone", phone);
        param("client_id", Auth.API_ID);
        param("client_secret", Auth.API_SECRET);
        if (voice) {
            param("voice", 1);
        }
        if (sid != null) {
            param("sid", sid);
        }
    }

    @Override // com.vkontakte.android.api.APIRequest
    public String parse(JSONObject o) {
        try {
            return o.getJSONObject("response").optString("sid");
        } catch (Exception e) {
            return null;
        }
    }
}
