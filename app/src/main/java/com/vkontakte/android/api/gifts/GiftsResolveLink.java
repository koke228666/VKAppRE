package com.vkontakte.android.api.gifts;

import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.gifts.GiftsGet;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class GiftsResolveLink extends APIRequest<GiftsGet.UserProfile> {
    public GiftsResolveLink(String user_id) {
        super("users.get");
        param("user_ids", user_id);
        param("fields", "can_see_gifts,first_name_gen");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public GiftsGet.UserProfile parse(JSONObject r) throws Exception {
        return new GiftsGet.UserProfile(r.getJSONArray("response").getJSONObject(0));
    }
}
