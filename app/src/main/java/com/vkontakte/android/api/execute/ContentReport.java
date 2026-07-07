package com.vkontakte.android.api.execute;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class ContentReport extends ResultlessAPIRequest {
    public ContentReport(int ownerID, int itemID, String type, int reason) {
        super("execute.reportContent");
        param("owner_id", ownerID);
        param("item_id", itemID);
        param("type", type);
        param("reason", reason);
    }
}
