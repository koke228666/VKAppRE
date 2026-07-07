package com.vkontakte.android.api.store;

import com.vkontakte.android.Global;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.data.StickerPack;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class StoreBuyProduct extends APIRequest<StickerPack> {
    public StoreBuyProduct(int productID) {
        super("store.buyProduct");
        param("type", "stickers");
        param("product_id", productID);
        int guid = productID ^ (((Global.accessToken.charAt(0) | (Global.accessToken.charAt(1) << '\b')) | (Global.accessToken.charAt(2) << 16)) | (Global.accessToken.charAt(3) << 24));
        param("guid", guid);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public StickerPack parse(JSONObject r) throws Exception {
        return new StickerPack(r.getJSONObject("response").getJSONObject("product"));
    }
}
