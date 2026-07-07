package com.vkontakte.android.api.store;

import android.text.TextUtils;
import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.APIUtils;
import com.vkontakte.android.data.StickerPack;
import com.vkontakte.android.data.Stickers;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class StoreGetInventory extends APIRequest<List<StickerPack>> {
    public StoreGetInventory() {
        super("execute.storeGetStockItems");
        param("type", "stickers");
        param("merchant", "google");
        if (!Stickers.isPlayStoreInstalled() || !Stickers.hasGoogleAccount()) {
            param("no_inapp", 1);
        }
    }

    public StoreGetInventory(String section) {
        super("execute.storeGetStockItems");
        param("type", "stickers");
        param("merchant", "google");
        param("section", section);
        if (!Stickers.isPlayStoreInstalled() || !Stickers.hasGoogleAccount()) {
            param("no_inapp", 1);
        }
    }

    public StoreGetInventory(int id) {
        super("store.getStockItems");
        param("type", "stickers");
        param("merchant", "google");
        param("product_ids", id);
        if (!Stickers.isPlayStoreInstalled() || !Stickers.hasGoogleAccount()) {
            param("no_inapp", 1);
        }
    }

    public StoreGetInventory(List<Integer> ids) {
        super("store.getStockItems");
        param("type", "stickers");
        param("merchant", "google");
        param("product_ids", TextUtils.join(",", ids));
        if (!Stickers.isPlayStoreInstalled() || !Stickers.hasGoogleAccount()) {
            param("no_inapp", 1);
        }
    }

    @Override // com.vkontakte.android.api.APIRequest
    public List<StickerPack> parse(JSONObject o) {
        try {
            ArrayList<StickerPack> res = new ArrayList<>();
            JSONArray arr = APIUtils.unwrapArray(o, "response").array;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject jp = arr.getJSONObject(i);
                StickerPack pack = new StickerPack(jp.getJSONObject("product"));
                pack.fillExtended(jp);
                res.add(pack);
            }
            return res;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
