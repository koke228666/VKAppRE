package com.vkontakte.android.api.newsfeed;

import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class NewsfeedGetBanned extends APIRequest<NewsfeedGetBanned.Result> {

    public static class Result {
        public ArrayList<UserProfile> groups;
        public ArrayList<UserProfile> users;
    }

    public NewsfeedGetBanned() {
        super("newsfeed.getBanned");
        param("extended", 1).param("fields", "photo_rec,photo_medium_rec");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            ArrayList<UserProfile> users = new ArrayList<>();
            ArrayList<UserProfile> groups = new ArrayList<>();
            JSONArray ju = o.getJSONObject("response").optJSONArray("profiles");
            JSONArray jg = o.getJSONObject("response").optJSONArray("groups");
            if (ju != null) {
                for (int i = 0; i < ju.length(); i++) {
                    JSONObject u = ju.getJSONObject(i);
                    UserProfile p = new UserProfile();
                    p.uid = u.getInt("id");
                    p.fullName = u.getString("first_name") + " " + u.getString("last_name");
                    p.photo = u.getString(Global.displayDensity > 1.0f ? "photo_medium_rec" : "photo_rec");
                    users.add(p);
                }
            }
            if (jg != null) {
                for (int i2 = 0; i2 < jg.length(); i2++) {
                    JSONObject u2 = jg.getJSONObject(i2);
                    UserProfile p2 = new UserProfile();
                    p2.uid = -u2.getInt("id");
                    p2.fullName = u2.getString("name");
                    p2.photo = u2.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                    groups.add(p2);
                }
            }
            Result r = new Result();
            r.users = users;
            r.groups = groups;
            return r;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
