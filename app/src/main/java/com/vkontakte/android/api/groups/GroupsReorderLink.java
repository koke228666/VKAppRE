package com.vkontakte.android.api.groups;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class GroupsReorderLink extends ResultlessAPIRequest {
    public GroupsReorderLink(int gid, int lid, int after) {
        super("groups.reorderLink");
        param("group_id", gid);
        param("link_id", lid);
        param("after", after);
    }
}
