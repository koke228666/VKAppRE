package com.vkontakte.android.api.newsfeed;

import com.google.android.gms.common.Scopes;
import com.vkontakte.android.Global;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class NewsfeedGetSuggestedSources extends APIRequest<List<UserProfile>> {
    public NewsfeedGetSuggestedSources() {
        super("newsfeed.getSuggestedSources");
        param("count", 200);
        param("fields", "photo_50,photo_100,activity");
    }

    @Override // com.vkontakte.android.api.APIRequest
    public List<UserProfile> parse(JSONObject o) {
        try {
            ArrayList<UserProfile> result = new ArrayList<>();
            JSONArray r = o.getJSONObject("response").getJSONArray("items");
            for (int i = 0; i < r.length(); i++) {
                JSONObject u = r.getJSONObject(i);
                UserProfile p = new UserProfile();
                if (u.getString("type").equals(Scopes.PROFILE)) {
                    p.uid = u.getInt("id");
                    p.firstName = u.getString("first_name");
                    p.lastName = u.getString("last_name");
                    p.fullName = p.firstName + " " + p.lastName;
                } else {
                    p.uid = -u.getInt("id");
                    p.fullName = u.getString("name");
                }
                p.photo = u.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                p.university = u.getString("activity");
                result.add(p);
            }
            return result;
        } catch (Exception e) {
            return null;
        }
    }
}
