package com.vkontakte.android.api.apps;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class AppsRemove extends ResultlessAPIRequest {
    public AppsRemove(int id) {
        super("apps.remove");
        param("id", id);
    }
}
