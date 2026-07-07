package com.vkontakte.android.api.gifts;

import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.GiftItem;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class GiftsDelete extends APIRequest<Boolean> {
    public GiftsDelete(GiftItem item) {
        super("gifts.delete");
        param("id", item.id);
        param("gift_hash", item.giftHash);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Boolean parse(JSONObject r) throws Exception {
        return Boolean.valueOf(r.optInt("response") == 1);
    }
}
