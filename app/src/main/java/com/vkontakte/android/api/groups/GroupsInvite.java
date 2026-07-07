package com.vkontakte.android.api.groups;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class GroupsInvite extends ResultlessAPIRequest {
    public GroupsInvite(int gid, int uid) {
        super("groups.invite");
        param("group_id", gid);
        param("user_id", uid);
    }
}
