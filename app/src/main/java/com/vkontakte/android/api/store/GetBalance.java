package com.vkontakte.android.api.store;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class GetBalance extends APIRequest<Integer> {
    public GetBalance() {
        super("execute.getBalance");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Integer parse(JSONObject r) {
        try {
            return Integer.valueOf(r.getJSONObject("response").getInt("votes"));
        } catch (JSONException e) {
            e.printStackTrace();
            return 0;
        }
    }
}
