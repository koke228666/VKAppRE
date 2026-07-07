package com.vkontakte.android.api.store;

import com.vkontakte.android.Global;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.ListAPIRequest;
import org.acra.ACRAConstants;

/* JADX INFO: loaded from: classes.dex */
public class StoreGetFriendsList extends ListAPIRequest<UserProfile> {
    public StoreGetFriendsList(int product_id) {
        super("store.getFriendsList", UserProfile.class);
        param("type", "stickers");
        param("source_ids", "friends");
        param("count", ACRAConstants.DEFAULT_SOCKET_TIMEOUT);
        param("product_id", product_id);
        param("extended", 1);
        param("fields", (Global.displayDensity > 1.0f ? "photo_100" : "photo_50") + ",online");
    }
}
