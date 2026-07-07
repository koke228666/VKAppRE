package com.vkontakte.android.api.apps;

import com.vkontakte.android.api.ListAPIRequest;
import com.vkontakte.android.data.ApiApplication;

/* JADX INFO: loaded from: classes.dex */
public class AppsGetCatalog extends ListAPIRequest<ApiApplication> {
    public AppsGetCatalog(String filter, int offset, int count) {
        super("apps.getCatalog", ApiApplication.class);
        param("filter", filter);
        param("offset", offset).param("count", count);
        param("platform", "android");
        param("return_friends", 1);
    }
}
