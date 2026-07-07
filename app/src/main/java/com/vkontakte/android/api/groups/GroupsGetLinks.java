package com.vkontakte.android.api.groups;

import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class GroupsGetLinks extends APIRequest<List<UserProfile>> {
    public GroupsGetLinks(int gid) {
        super("groups.getById");
        param("fields", "links");
        param("group_id", gid);
    }

    @Override // com.vkontakte.android.api.APIRequest
    public List<UserProfile> parse(JSONObject o) {
        try {
            ArrayList<UserProfile> result = new ArrayList<>();
            JSONArray links = o.getJSONArray("response").getJSONObject(0).optJSONArray("links");
            if (links != null) {
                for (int i = 0; i < links.length(); i++) {
                    JSONObject link = links.getJSONObject(i);
                    UserProfile p = new UserProfile();
                    p.uid = link.getInt("id");
                    p.photo = link.optString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50", null);
                    p.university = link.optString("desc");
                    p.fullName = link.getString("name");
                    p.bdate = link.getString("url");
                    p.online = link.optInt("edit_title");
                    if (p.photo == null) {
                        int size = Global.displayDensity > 1.0f ? 100 : 50;
                        p.photo = p.bdate.contains("//openvk.xyz/") ? "http://openvk.xyz/images/lnkinner" + size + ".gif" : "http://openvk.xyz/images/lnkouter" + size + ".gif";
                    }
                    result.add(p);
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
