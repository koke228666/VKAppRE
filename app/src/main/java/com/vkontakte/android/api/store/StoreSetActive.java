package com.vkontakte.android.api.store;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class StoreSetActive extends ResultlessAPIRequest {
    public StoreSetActive(int item, boolean active) {
        super(active ? "store.activateProduct" : "store.deactivateProduct");
        param("type", "stickers");
        param("product_id", item);
    }
}
