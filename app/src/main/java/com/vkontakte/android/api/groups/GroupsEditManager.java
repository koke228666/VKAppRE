package com.vkontakte.android.api.groups;

import com.facebook.AppEventsConstants;
import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class GroupsEditManager extends ResultlessAPIRequest {
    public GroupsEditManager(int gid, int uid, String role, boolean contact, String contactTitle) {
        super("groups.editManager");
        param("group_id", gid);
        param("user_id", uid);
        param("role", role);
        if (contact) {
            param("is_contact", AppEventsConstants.EVENT_PARAM_VALUE_YES);
            param("contact_position", contactTitle);
        } else {
            param("is_contact", AppEventsConstants.EVENT_PARAM_VALUE_NO);
        }
    }
}
