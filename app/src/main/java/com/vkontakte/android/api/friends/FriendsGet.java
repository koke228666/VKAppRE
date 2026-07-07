package com.vkontakte.android.api.friends;

import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.data.Friends;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class FriendsGet extends APIRequest<FriendsGet.Result> {

    public static class Result {
        public List<UserProfile> friends = new ArrayList();
        public List<Friends.Folder> lists;
    }

    public FriendsGet(int uid, boolean mutual) {
        super("execute.getFriendsAndLists");
        param("fields", (Global.displayDensity > 1.0f ? "photo_medium_rec" : "photo_rec") + ",online" + ((uid == Global.uid || uid == 0) ? ",bdate,first_name_gen,last_name_gen,sex" : ""));
        if (uid == 0 || uid == Global.uid) {
            param("order", "hints");
            param("need_lists", 1);
        }
        param("user_id", uid);
    }

    private UserProfile parseProfile(JSONObject p) throws JSONException {
        UserProfile profile = new UserProfile();
        profile.firstName = p.getString("first_name");
        profile.lastName = p.getString("last_name");
        profile.fullName = profile.firstName + " " + profile.lastName;
        profile.photo = p.getString(Global.displayDensity > 1.0f ? "photo_medium_rec" : "photo_rec");
        profile.uid = p.getInt("id");
        profile.online = Global.getUserOnlineStatus(p);
        profile.bdate = p.optString("bdate");
        profile.f = p.optInt("sex") == 1;
        profile.country = 0;
        if (p.has("lists")) {
            JSONArray lists = p.getJSONArray("lists");
            for (int i = 0; i < lists.length(); i++) {
                int l = lists.getInt(i);
                profile.country |= 1 << l;
            }
        }
        if (p.has("first_name_gen")) {
            profile.university = p.getString("first_name_gen") + " " + p.getString("last_name_gen");
        }
        return profile;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            ArrayList<UserProfile> users = new ArrayList<>();
            Result result = new Result();
            JSONArray a = o.getJSONObject("response").getJSONArray("items");
            if (a != null) {
                for (int i = 0; i < a.length(); i++) {
                    users.add(parseProfile(a.getJSONObject(i)));
                }
                result.friends = users;
                if (o.getJSONObject("response").has("lists")) {
                    ArrayList<Friends.Folder> lists = new ArrayList<>();
                    JSONArray jl = o.getJSONObject("response").optJSONArray("lists");
                    if (jl != null) {
                        for (int i2 = 0; i2 < jl.length(); i2++) {
                            JSONObject jlist = jl.getJSONObject(i2);
                            Friends.Folder list = new Friends.Folder();
                            list.id = jlist.getInt("id");
                            list.name = jlist.getString("name");
                            lists.add(list);
                        }
                    }
                    result.lists = lists;
                    return result;
                }
                return result;
            }
            return result;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
