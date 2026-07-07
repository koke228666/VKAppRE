package com.vkontakte.android.api.account;

import com.facebook.internal.ServerProtocol;
import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class AccountChangePassword extends APIRequest<AccountChangePassword.Result> {

    public static class Result {
        public String secret;
        public String token;
    }

    public AccountChangePassword(String sid, String hash, String pass) {
        super("account.changePassword");
        param("restore_sid", sid);
        param("change_password_hash", hash);
        param("password", pass);
    }

    public AccountChangePassword(String oldPass, String pass) {
        super("account.changePassword");
        param("old_password", oldPass);
        param("new_password", pass);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            JSONObject o2 = o.getJSONObject("response");
            Result res = new Result();
            res.token = o2.getString(ServerProtocol.DIALOG_RESPONSE_TYPE_TOKEN);
            res.secret = o2.optString("secret");
            return res;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
