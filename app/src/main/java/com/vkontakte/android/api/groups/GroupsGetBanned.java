package com.vkontakte.android.api.groups;

import android.os.Bundle;
import android.os.Parcelable;
import com.vkontakte.android.Log;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.data.Parser;
import com.vkontakte.android.data.VKList;
import java.util.HashMap;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class GroupsGetBanned extends APIRequest<VKList<UserProfile>> {
    public GroupsGetBanned(int gid, int offset, int count) {
        super("execute.getGroupBannedUsers");
        param("fields", "photo_100,photo_50,first_name_acc,last_name_acc,sex");
        param("group_id", gid).param("offset", offset).param("count", count);
    }

    public GroupsGetBanned(int gid, int uid) {
        super("execute.getGroupBannedUsers");
        param("fields", "photo_100,photo_50,first_name_acc,last_name_acc,sex");
        param("group_id", gid).param("user_id", uid);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public VKList<UserProfile> parse(JSONObject o) {
        try {
            final HashMap<Integer, UserProfile> admins = new HashMap<>();
            JSONArray jadmins = o.getJSONObject("response").getJSONArray("admins");
            for (int i = 0; i < jadmins.length(); i++) {
                UserProfile p = new UserProfile(jadmins.getJSONObject(i));
                admins.put(Integer.valueOf(p.uid), p);
            }
            VKList<UserProfile> res = new VKList<>(o.getJSONObject("response"), new Parser<UserProfile>() { // from class: com.vkontakte.android.api.groups.GroupsGetBanned.1
                /* JADX WARN: Can't rename method to resolve collision */
                @Override // com.vkontakte.android.data.Parser
                public UserProfile parse(JSONObject o2) throws JSONException {
                    if (!o2.has("id")) {
                        return null;
                    }
                    UserProfile p2 = new UserProfile(o2);
                    JSONObject ban = o2.getJSONObject("ban_info");
                    p2.extra.putParcelable("ban_admin", (Parcelable) admins.get(Integer.valueOf(ban.getInt("admin_id"))));
                    p2.extra.putInt("ban_date", ban.getInt("date"));
                    p2.extra.putInt("ban_end_date", ban.getInt("end_date"));
                    p2.extra.putInt("ban_reason", ban.getInt("reason"));
                    p2.extra.putString("ban_comment", ban.getString("comment"));
                    p2.extra.putBoolean("ban_comment_visible", ban.optInt("comment_visible") == 1);
                    return p2;
                }
            });
            if (res.size() == 0 && o.getJSONObject("response").has("is_member")) {
                UserProfile p2 = new UserProfile();
                p2.extra = new Bundle();
                p2.extra.putBoolean("is_group_member", o.getJSONObject("response").getInt("is_member") == 1);
                res.add(p2);
                return res;
            }
            return res;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
