package com.vkontakte.android.api.fave;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class FaveRemoveGroup extends APIRequest<Boolean> {
    public FaveRemoveGroup(int group_id) {
        super("fave.removeGroup");
        param("group_id", group_id);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Boolean parse(JSONObject r) throws Exception {
        return Boolean.valueOf(r.optInt("response") == 1);
    }
}
