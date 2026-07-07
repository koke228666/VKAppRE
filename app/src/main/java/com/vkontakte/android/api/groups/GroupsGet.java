package com.vkontakte.android.api.groups;

import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Group;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class GroupsGet extends APIRequest<ArrayList<Group>> {
    public GroupsGet(int uid) {
        super("groups.get");
        param("user_id", uid);
        param("extended", 1);
        param("fields", "start_date");
    }

    @Override // com.vkontakte.android.api.APIRequest
    public ArrayList<Group> parse(JSONObject o) {
        try {
            ArrayList<Group> result = new ArrayList<>();
            JSONArray a = o.getJSONObject("response").getJSONArray("items");
            if (a != null) {
                for (int i = 0; i < a.length(); i++) {
                    JSONObject gr = a.getJSONObject(i);
                    Group g = new Group(gr);
                    result.add(g);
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
