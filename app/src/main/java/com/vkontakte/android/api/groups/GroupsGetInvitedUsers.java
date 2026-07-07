package com.vkontakte.android.api.groups;

import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.ListAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class GroupsGetInvitedUsers extends ListAPIRequest<UserProfile> {
    public GroupsGetInvitedUsers(int gid, int offset, int count) {
        super("groups.getInvitedUsers", UserProfile.class);
        param("group_id", gid);
        param("fields", "photo_100,photo_50,education,city");
        param("offset", offset);
        param("count", count);
    }
}
