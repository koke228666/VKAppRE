package com.vkontakte.android.api.apps;

import com.vkontakte.android.LongPollService;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.annotations.ForceHTTPS;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
@ForceHTTPS
public class SDKAppSendRequest extends APIRequest<Integer> {
    public SDKAppSendRequest(int user_id, String message, String photo, int app_id) {
        super("apps.sendRequest");
        param("user_id", user_id);
        param(LongPollService.EXTRA_MESSAGE, message);
        param("type", "invite");
        param("attachment", "photo" + photo);
        param("id", app_id);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Integer parse(JSONObject r) {
        return Integer.valueOf(r.optInt("response"));
    }
}
