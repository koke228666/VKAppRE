package com.vkontakte.android.api.fave;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class FaveAddUser extends APIRequest<Boolean> {
    public FaveAddUser(int user_id) {
        super("fave.addUser");
        param("user_id", user_id);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Boolean parse(JSONObject r) throws Exception {
        return Boolean.valueOf(r.optInt("response") == 1);
    }
}
