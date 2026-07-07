package com.vkontakte.android.api.messages;

import com.google.android.gms.common.Scopes;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class MessagesSearchDialogs extends APIRequest<ArrayList<UserProfile>> {
    public MessagesSearchDialogs(String q) {
        super("messages.searchDialogs");
        param("q", q).param("fields", (Global.displayDensity > 1.0f ? "photo_medium_rec" : "photo_rec") + ",online");
    }

    private UserProfile parseProfile(JSONObject p) throws JSONException {
        UserProfile profile = new UserProfile();
        profile.firstName = p.getString("first_name");
        profile.lastName = p.getString("last_name");
        profile.fullName = profile.firstName + " " + profile.lastName;
        profile.photo = p.getString(Global.displayDensity > 1.0f ? "photo_medium_rec" : "photo_rec");
        profile.uid = p.getInt("id");
        profile.online = Global.getUserOnlineStatus(p);
        return profile;
    }

    @Override // com.vkontakte.android.api.APIRequest
    public ArrayList<UserProfile> parse(JSONObject o) {
        try {
            ArrayList<UserProfile> users = new ArrayList<>();
            JSONArray a = o.getJSONArray("response");
            for (int i = 0; i < a.length(); i++) {
                JSONObject e = a.getJSONObject(i);
                if (Scopes.PROFILE.equals(e.optString("type", Scopes.PROFILE))) {
                    users.add(parseProfile(e));
                }
                if ("chat".equals(e.optString("type"))) {
                    UserProfile p = new UserProfile();
                    p.uid = 2000000000 + e.getInt("id");
                    String string = e.getString("title");
                    p.firstName = string;
                    p.fullName = string;
                    p.lastName = "";
                    users.add(p);
                }
            }
            return users;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
