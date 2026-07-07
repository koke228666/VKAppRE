package com.vkontakte.android.api.groups;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class GroupsLeave extends ResultlessAPIRequest {
    public GroupsLeave(int gid) {
        super("groups.leave");
        param("group_id", gid);
    }
}
