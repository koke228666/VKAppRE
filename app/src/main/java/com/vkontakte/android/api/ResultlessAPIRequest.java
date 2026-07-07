package com.vkontakte.android.api;

import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class ResultlessAPIRequest extends APIRequest<Boolean> {
    public ResultlessAPIRequest(String method) {
        super(method);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Boolean parse(JSONObject r) {
        return true;
    }
}
