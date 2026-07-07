package com.vkontakte.android.api.groups;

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
public class GroupsGetManagers extends APIRequest<VKList<UserProfile>> {
    public GroupsGetManagers(int gid, int offset, int count) {
        super("execute.getGroupManagers");
        param("fields", "photo_50,photo_100,first_name_acc,last_name_acc");
        param("group_id", gid).param("offset", offset).param("count", count);
        param("filter", "managers");
        param("sort", "time_desc");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public VKList<UserProfile> parse(JSONObject o) {
        try {
            JSONArray jcontacts = o.getJSONObject("response").optJSONArray("contacts");
            final HashMap<Integer, String> contacts = new HashMap<>();
            if (jcontacts != null) {
                for (int i = 0; i < jcontacts.length(); i++) {
                    JSONObject jc = jcontacts.getJSONObject(i);
                    if (jc.has("user_id")) {
                        contacts.put(Integer.valueOf(jc.getInt("user_id")), jc.optString("desc"));
                    }
                }
            }
            return new VKList<>(o.getJSONObject("response").getJSONObject("managers"), new Parser<UserProfile>() { // from class: com.vkontakte.android.api.groups.GroupsGetManagers.1
                /* JADX WARN: Can't rename method to resolve collision */
                @Override // com.vkontakte.android.data.Parser
                public UserProfile parse(JSONObject o2) throws JSONException {
                    UserProfile p = new UserProfile(o2);
                    p.extra.putString("role", o2.getString("role"));
                    if (contacts.containsKey(Integer.valueOf(p.uid))) {
                        p.extra.putString("contact_title", (String) contacts.get(Integer.valueOf(p.uid)));
                    }
                    return p;
                }
            });
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
