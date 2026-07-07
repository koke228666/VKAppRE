package com.vkontakte.android.api.status;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class StatusSet extends ResultlessAPIRequest {
    public StatusSet(String status, int groupID) {
        super("status.set");
        param("text", status);
        if (groupID > 0) {
            param("group_id", groupID);
        }
    }
}
