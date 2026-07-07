package com.vkontakte.android.api.messages;

import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIRequest;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class MessagesGetRecentStickers extends APIRequest<List<Integer>> {
    public MessagesGetRecentStickers() {
        super("messages.getRecentStickers");
    }

    @Override // com.vkontakte.android.api.APIRequest
    public List<Integer> parse(JSONObject o) {
        try {
            ArrayList<Integer> res = new ArrayList<>();
            JSONArray arr = o.getJSONObject("response").getJSONArray("sticker_ids");
            for (int i = 0; i < arr.length(); i++) {
                res.add(Integer.valueOf(arr.getInt(i)));
            }
            return res;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
