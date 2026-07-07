package com.vkontakte.android.api.store;

import com.vkontakte.android.LongPollService;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.data.StickerPack;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class StorePurchase extends APIRequest<StorePurchase.Result> {

    public static class Result {
        public boolean fatal;
        public String msg;
        public StickerPack pack;
        public int state;
    }

    public StorePurchase(int id, String storeID, String transaction, String token, String type) {
        super("store.purchase");
        param("type", type);
        param("product_id", id);
        param("merchant", "google");
        if (storeID != null) {
            param("merchant_product_id", storeID);
            param("merchant_transaction_id", transaction);
            param("receipt", token);
        }
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            JSONObject r = o.getJSONObject("response");
            int state = r.getInt("state");
            StickerPack pack = null;
            String msg = r.optString(LongPollService.EXTRA_MESSAGE, r.optString("error_message"));
            if (msg != null && msg.length() == 0) {
                msg = null;
            }
            if (r.has("product")) {
                pack = new StickerPack(r.getJSONObject("product"));
            }
            Result res = new Result();
            res.state = state;
            res.pack = pack;
            res.msg = msg;
            res.fatal = r.optInt("error_fatal") == 1;
            return res;
        } catch (Exception e) {
            return null;
        }
    }
}
