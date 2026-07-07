package com.vkontakte.android.api.store;

import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.APIUtils;
import com.vkontakte.android.data.StickerPack;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class StoreGetPurchases extends APIRequest<List<StickerPack>> {
    public StoreGetPurchases() {
        super("store.getProducts");
        param("type", "stickers");
        param("extended", 1);
        param("filters", "purchased,promoted");
        param("merchant", "google");
    }

    @Override // com.vkontakte.android.api.APIRequest
    public List<StickerPack> parse(JSONObject o) {
        try {
            ArrayList<StickerPack> res = new ArrayList<>();
            JSONArray arr = APIUtils.unwrapArray(o, "response").array;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject jp = arr.getJSONObject(i);
                StickerPack pack = new StickerPack(jp);
                pack.thumb = pack.baseURL + "thumb_" + (Global.displayDensity > 1.0f ? 102 : 51) + ".png";
                res.add(pack);
            }
            return res;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
