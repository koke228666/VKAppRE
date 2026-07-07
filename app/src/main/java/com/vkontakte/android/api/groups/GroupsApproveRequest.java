package com.vkontakte.android.api.groups;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class GroupsApproveRequest extends ResultlessAPIRequest {
    public GroupsApproveRequest(int gid, int uid) {
        super("groups.approveRequest");
        param("group_id", gid);
        param("user_id", uid);
    }
}
