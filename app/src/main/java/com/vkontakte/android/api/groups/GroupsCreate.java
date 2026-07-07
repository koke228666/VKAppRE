package com.vkontakte.android.api.groups;

import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Group;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class GroupsCreate extends APIRequest<Group> {
    public GroupsCreate(String title, String type, int subtype) {
        super("groups.create");
        param("title", title).param("type", type).param("subtype", subtype);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Group parse(JSONObject r) {
        try {
            return new Group(r.getJSONObject("response"));
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
