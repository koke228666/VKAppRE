package com.vkontakte.android.api.auth;

import com.facebook.internal.ServerProtocol;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.annotations.ForceHTTPS;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
@ForceHTTPS
public class AuthExternalSignup extends APIRequest<String> {
    public AuthExternalSignup(String service, String token) {
        super("auth.externalSignUp");
        param("service", service);
        param(ServerProtocol.DIALOG_RESPONSE_TYPE_TOKEN, token);
    }

    @Override // com.vkontakte.android.api.APIRequest
    public String parse(JSONObject o) {
        try {
            return o.getString("response");
        } catch (Exception e) {
            return null;
        }
    }
}
