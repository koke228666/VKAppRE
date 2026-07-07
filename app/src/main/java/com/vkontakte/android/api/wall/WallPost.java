package com.vkontakte.android.api.wall;

import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class WallPost extends APIRequest<Integer> {
    public WallPost(int ownerID, int postID) {
        super("wall.post");
        param("post_id", postID).param("owner_id", ownerID);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Integer parse(JSONObject o) {
        try {
            return Integer.valueOf(o.getJSONObject("response").getInt("post_id"));
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
