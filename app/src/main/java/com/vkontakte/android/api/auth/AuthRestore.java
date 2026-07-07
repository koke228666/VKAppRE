package com.vkontakte.android.api.auth;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class AuthRestore extends APIRequest<String> {
    public AuthRestore(String number, String sid, boolean voice) {
        super("auth.restore");
        param("phone", number);
        param("sid", sid);
        if (voice) {
            param("voice", 1);
        }
    }

    @Override // com.vkontakte.android.api.APIRequest
    public String parse(JSONObject o) {
        try {
            return o.getJSONObject("response").getString("sid");
        } catch (Exception e) {
            return null;
        }
    }
}
