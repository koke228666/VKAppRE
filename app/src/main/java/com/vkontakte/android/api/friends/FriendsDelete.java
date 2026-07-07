package com.vkontakte.android.api.friends;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class FriendsDelete extends APIRequest<Integer> {
    public FriendsDelete(int uid) {
        super("friends.delete");
        param("user_id", uid);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Integer parse(JSONObject o) {
        try {
            return Integer.valueOf(o.getJSONObject("response").getInt("success"));
        } catch (Exception e) {
            return null;
        }
    }
}
