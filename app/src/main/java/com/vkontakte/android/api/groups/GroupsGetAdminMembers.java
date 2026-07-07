package com.vkontakte.android.api.groups;

import com.vkontakte.android.Log;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.data.VKList;
import java.util.HashMap;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class GroupsGetAdminMembers extends APIRequest<VKList<UserProfile>> {
    public GroupsGetAdminMembers(int gid, int offset, int count, String filter, String fields, String sort, String searchQuery) {
        super("execute.getAdminGroupMembers");
        param("fields", fields);
        param("group_id", gid).param("offset", offset).param("count", count);
        if (filter != null) {
            param("filter", filter);
        }
        if (sort != null) {
            param("sort", sort);
        }
        if (searchQuery != null) {
            param("q", searchQuery);
        }
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public VKList<UserProfile> parse(JSONObject o) {
        try {
            HashMap<Integer, String> roles = new HashMap<>();
            HashMap<Integer, String> titles = new HashMap<>();
            JSONArray jadmins = o.getJSONObject("response").getJSONArray("admins");
            for (int i = 0; i < jadmins.length(); i++) {
                JSONObject admin = jadmins.getJSONObject(i);
                roles.put(Integer.valueOf(admin.getInt("id")), admin.getString("role"));
            }
            JSONArray jcontacts = o.getJSONObject("response").optJSONArray("contacts");
            if (jcontacts != null) {
                for (int i2 = 0; i2 < jcontacts.length(); i2++) {
                    JSONObject contact = jcontacts.getJSONObject(i2);
                    if (contact.has("user_id")) {
                        titles.put(Integer.valueOf(contact.getInt("user_id")), contact.optString("desc"));
                    }
                }
            }
            VKList<UserProfile> res = new VKList<>(o.getJSONObject("response"), (Class<UserProfile>) UserProfile.class);
            for (UserProfile p : res) {
                if (roles.containsKey(Integer.valueOf(p.uid))) {
                    p.extra.putString("role", roles.get(Integer.valueOf(p.uid)));
                }
                if (titles.containsKey(Integer.valueOf(p.uid))) {
                    p.extra.putString("contact_title", titles.get(Integer.valueOf(p.uid)));
                }
            }
            return res;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
