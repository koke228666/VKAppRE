package com.vkontakte.android.api.friends;

import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import java.util.ArrayList;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class FriendsGetSuggestions extends APIRequest<ArrayList<UserProfile>> {
    boolean mutual;

    public FriendsGetSuggestions(boolean onlyMutual) {
        super("execute");
        this.mutual = false;
        this.mutual = onlyMutual;
        Locale locale = Locale.US;
        Object[] objArr = new Object[3];
        objArr[0] = Global.displayDensity > 1.0f ? "photo_medium_rec" : "photo_rec";
        objArr[1] = onlyMutual ? ",filter:\"mutual\"" : "";
        objArr[2] = Integer.valueOf(Global.uid);
        param("code", String.format(locale, "var f=API.friends.getSuggestions({fields:\"%s,education,city,country,common_count\",count:200%s}).items;return {f:f,mc:API.getProfiles({user_ids:%d,fields:\"country\"})[0].country.id};", objArr));
    }

    @Override // com.vkontakte.android.api.APIRequest
    public ArrayList<UserProfile> parse(JSONObject o) {
        try {
            int myCountry = o.getJSONObject("response").optInt("mc");
            ArrayList<UserProfile> users = new ArrayList<>();
            JSONArray a = o.getJSONObject("response").getJSONArray("f");
            for (int i = 0; i < a.length(); i++) {
                JSONObject p = a.getJSONObject(i);
                UserProfile profile = new UserProfile();
                profile.firstName = p.getString("first_name");
                profile.lastName = p.getString("last_name");
                profile.fullName = profile.firstName + " " + profile.lastName;
                profile.photo = p.getString(Global.displayDensity > 1.0f ? "photo_medium_rec" : "photo_rec");
                profile.uid = p.getInt("id");
                profile.university = "";
                if (this.mutual && p.has("common_count") && p.getInt("common_count") > 0) {
                    profile.university = VKApplication.context.getResources().getQuantityString(R.plurals.num_mutual_friends_req, p.optInt("common_count"), Integer.valueOf(p.optInt("common_count")));
                } else if ((myCountry == 0 || myCountry == p.optInt("country")) && p.optString("university_name", "").length() > 0) {
                    profile.university = p.getString("university_name").replace("\r\n", "");
                    if (p.optInt("graduation", 0) > 0) {
                        profile.university += " '" + String.format("%02d", Integer.valueOf(p.getInt("graduation") % 100));
                    }
                } else if (p.has("country")) {
                    profile.university = p.getJSONObject("country").getString("title");
                    if (p.has("city")) {
                        profile.university += ", " + p.getJSONObject("city").getString("title");
                    }
                }
                users.add(profile);
            }
            return users;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
