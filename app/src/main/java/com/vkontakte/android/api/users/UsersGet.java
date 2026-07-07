package com.vkontakte.android.api.users;

import android.text.TextUtils;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class UsersGet extends APIRequest<ArrayList<UserProfile>> {
    public UsersGet(int[] uids, String[] fields) {
        super("execute.getUsersAndGroups");
        ArrayList<Integer> users = new ArrayList<>();
        ArrayList<Integer> groups = new ArrayList<>();
        for (int uid : uids) {
            if (uid > 0 || uid < -2000000000) {
                users.add(Integer.valueOf(uid));
            } else {
                groups.add(Integer.valueOf(-uid));
            }
        }
        param("fields", TextUtils.join(",", fields)).param("user_ids", TextUtils.join(",", users));
        param("group_ids", TextUtils.join(",", groups));
    }

    public UsersGet(List<Integer> uids, String[] fields) {
        super("execute.getUsersAndGroups");
        ArrayList<Integer> users = new ArrayList<>();
        ArrayList<Integer> groups = new ArrayList<>();
        Iterator<Integer> it2 = uids.iterator();
        while (it2.hasNext()) {
            int uid = it2.next().intValue();
            if (uid > 0 || uid < -2000000000) {
                users.add(Integer.valueOf(uid));
            } else {
                groups.add(Integer.valueOf(-uid));
            }
        }
        param("fields", TextUtils.join(",", fields)).param("user_ids", TextUtils.join(",", users));
        param("group_ids", TextUtils.join(",", groups));
    }

    /* JADX WARN: Illegal instructions before constructor call */
    public UsersGet(List<Integer> uids, int nameCase) {
        this(uids, new String[]{
                Global.displayDensity > 1.0f ? "photo_medium_rec" : "photo_rec",
                "is_friend",
                "sex"
        });
        switch (nameCase) {
            case 1:
                param("name_case", "gen");
                break;
            case 2:
                param("name_case", "dat");
                break;
            case 3:
                param("name_case", "acc");
                break;
            case 4:
                param("name_case", "ins");
                break;
            case 5:
                param("name_case", "abl");
                break;
        }
    }

    public UsersGet fields(String... fields) {
        param("fields", TextUtils.join(",", fields));
        return this;
    }

    @Override // com.vkontakte.android.api.APIRequest
    public ArrayList<UserProfile> parse(JSONObject o) {
        try {
            JSONArray r = o.getJSONObject("response").getJSONArray("users");
            JSONArray gr = o.getJSONObject("response").getJSONArray("groups");
            ArrayList<UserProfile> result = new ArrayList<>();
            for (int i = 0; i < r.length(); i++) {
                JSONObject jp = r.getJSONObject(i);
                UserProfile p = new UserProfile();
                p.firstName = jp.getString("first_name");
                p.lastName = jp.getString("last_name");
                p.fullName = p.firstName + " " + p.lastName;
                p.photo = jp.getString(Global.displayDensity > 1.0f ? "photo_medium_rec" : "photo_rec");
                if (jp.has("is_friend")) {
                    p.isFriend = jp.getInt("is_friend") == 1;
                }
                if (jp.has("sex")) {
                    p.f = jp.getInt("sex") == 1;
                }
                p.uid = jp.getInt("id");
                result.add(p);
            }
            for (int i2 = 0; i2 < gr.length(); i2++) {
                JSONObject jp2 = gr.getJSONObject(i2);
                UserProfile p2 = new UserProfile();
                p2.fullName = jp2.getString("name");
                p2.photo = jp2.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                p2.uid = -jp2.getInt("id");
                result.add(p2);
            }
            return result;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
