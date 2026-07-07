package com.vkontakte.android.api.groups;

import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.ListAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class GroupsGetMembers extends ListAPIRequest<UserProfile> {
    public GroupsGetMembers(int gid, int offset, int count, String filter) {
        super("groups.getMembers", UserProfile.class);
        param("fields", "photo_50,photo_100");
        param("group_id", gid).param("offset", offset).param("count", count);
        if (filter != null) {
            param("filter", filter);
        }
    }
}
