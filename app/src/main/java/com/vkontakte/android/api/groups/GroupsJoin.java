package com.vkontakte.android.api.groups;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class GroupsJoin extends ResultlessAPIRequest {
    public GroupsJoin(int gid, boolean unsure) {
        super("groups.join");
        param("group_id", gid);
        if (unsure) {
            param("not_sure", 1);
        }
    }
}
