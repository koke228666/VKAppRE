package com.vkontakte.android.api.users;

import android.text.TextUtils;
import com.vkontakte.android.Global;
import com.vkontakte.android.api.APIRequest;
import java.util.HashMap;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class GetOnlines extends APIRequest<HashMap<Integer, Integer>> {
    public GetOnlines(List<Integer> uids) {
        super("execute.getOnlines");
        param("user_ids", TextUtils.join(",", uids));
    }

    @Override // com.vkontakte.android.api.APIRequest
    public HashMap<Integer, Integer> parse(JSONObject o) {
        try {
            HashMap<Integer, Integer> result = new HashMap<>();
            JSONArray a = o.getJSONArray("response");
            for (int i = 0; i < a.length(); i++) {
                JSONObject aa = a.getJSONObject(i);
                result.put(Integer.valueOf(aa.getInt("id")), Integer.valueOf(Global.getUserOnlineStatus(aa)));
            }
            return result;
        } catch (Exception e) {
            return null;
        }
    }
}
