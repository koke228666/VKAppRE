package com.vkontakte.android.api.newsfeed;

import com.vkontakte.android.NewsfeedList;
import com.vkontakte.android.api.ListAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class NewsfeedGetLists extends ListAPIRequest<NewsfeedList> {
    public NewsfeedGetLists() {
        super("newsfeed.getLists", NewsfeedList.class);
    }
}
