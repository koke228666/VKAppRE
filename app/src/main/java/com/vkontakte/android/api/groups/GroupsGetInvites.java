package com.vkontakte.android.api.groups;

import com.facebook.AppEventsConstants;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.Group;
import com.vkontakte.android.api.GroupInvitation;
import com.vkontakte.android.api.ListAPIRequest;
import com.vkontakte.android.data.Parser;
import com.vkontakte.android.data.VKList;
import java.util.HashMap;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class GroupsGetInvites extends ListAPIRequest<GroupInvitation> {
    private HashMap<Integer, UserProfile> inviters;

    public GroupsGetInvites(int offset, int count) {
        super("groups.getInvites");
        this.inviters = new HashMap<>();
        param("offset", offset);
        param("count", count);
        param("extended", AppEventsConstants.EVENT_PARAM_VALUE_YES);
        param("fields", "members_count");
        setParser(new Parser<GroupInvitation>() { // from class: com.vkontakte.android.api.groups.GroupsGetInvites.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // com.vkontakte.android.data.Parser
            public GroupInvitation parse(JSONObject o) throws JSONException {
                GroupInvitation inv = new GroupInvitation();
                inv.group = new Group(o);
                inv.size = o.getInt("members_count");
                inv.inviter = (UserProfile) GroupsGetInvites.this.inviters.get(Integer.valueOf(o.getInt("invited_by")));
                return inv;
            }
        });
    }

    @Override // com.vkontakte.android.api.ListAPIRequest, com.vkontakte.android.api.APIRequest
    public VKList<GroupInvitation> parse(JSONObject o) throws JSONException {
        JSONArray users = o.getJSONObject("response").getJSONArray("profiles");
        for (int i = 0; i < users.length(); i++) {
            UserProfile p = new UserProfile(users.getJSONObject(i));
            this.inviters.put(Integer.valueOf(p.uid), p);
        }
        return super.parse(o);
    }
}
