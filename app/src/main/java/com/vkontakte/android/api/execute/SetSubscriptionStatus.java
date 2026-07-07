package com.vkontakte.android.api.execute;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class SetSubscriptionStatus extends APIRequest<Integer> {
    public SetSubscriptionStatus(int id, boolean subscribe) {
        super("execute.setSubscriptionStatus");
        param("id", id);
        param("subscribe", subscribe ? 1 : 0);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Integer parse(JSONObject o) {
        try {
            return Integer.valueOf(o.getInt("response"));
        } catch (Exception e) {
            return -1;
        }
    }
}
