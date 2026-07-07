package com.vkontakte.android.api.fave;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class FaveRemoveLink extends APIRequest<Boolean> {
    public FaveRemoveLink(String group_id) {
        super("fave.removeLink");
        param("link_id", group_id);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Boolean parse(JSONObject r) throws Exception {
        return Boolean.valueOf(r.optInt("response") == 1);
    }
}
