package com.vkontakte.android.api.groups;

import com.vkontakte.android.api.Group;
import com.vkontakte.android.api.ListAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class GroupsSearch extends ListAPIRequest<Group> {
    public GroupsSearch(String q, int offset, int count) {
        super("groups.search", Group.class);
        param("q", q).param("offset", offset).param("count", count);
        param("fields", "start_date");
    }
}
