package com.vkontakte.android.api.friends;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class FriendsAdd extends APIRequest<Integer> {
    public FriendsAdd(int uid, String message) {
        super("friends.add");
        param("user_id", uid);
        if (message != null) {
            param("text", message);
        }
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Integer parse(JSONObject o) {
        try {
            return Integer.valueOf(o.getInt("response"));
        } catch (Exception e) {
            return null;
        }
    }
}
