package com.vkontakte.android.api.places;

import com.vkontakte.android.Log;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.data.VKList;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PlacesGetCheckinProfiles extends APIRequest<PlacesGetCheckinProfiles.Result> {

    public static class Result {
        public int newOffset;
        public VKList<UserProfile> users;
    }

    public PlacesGetCheckinProfiles(int placeID, int offset, int count) {
        super("execute.getPlaceCheckinsNew");
        param("place_id", placeID);
        param("offset", offset);
        param("count", count);
        param("fields", "photo_100,photo_50");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            Result r = new Result();
            r.users = new VKList<>(o.getJSONObject("response"), UserProfile.class);
            r.newOffset = o.getJSONObject("response").getInt("new_offset");
            return r;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
