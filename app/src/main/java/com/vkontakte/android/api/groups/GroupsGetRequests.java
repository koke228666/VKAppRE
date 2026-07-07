package com.vkontakte.android.api.groups;

import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.ListAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class GroupsGetRequests extends ListAPIRequest<UserProfile> {
    public GroupsGetRequests(int gid, int offset, int count) {
        super("groups.getRequests", UserProfile.class);
        param("fields", "photo_50,photo_100,city,education");
        param("group_id", gid).param("offset", offset).param("count", count);
    }
}
