package com.vkontakte.android.api.store;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class StoreReorderProducts extends ResultlessAPIRequest {
    public StoreReorderProducts(int id, int before, int after) {
        super("store.reorderProducts");
        param("product_id", id);
        param("type", "stickers");
        if (before != -1) {
            param("before", before);
        }
        if (after != -1) {
            param("after", after);
        }
    }
}
