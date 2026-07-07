package com.vkontakte.android.api.audio;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class AudioGetUploadServer extends APIRequest<String> {
    public AudioGetUploadServer() {
        super("audio.getUploadServer");
    }

    @Override // com.vkontakte.android.api.APIRequest
    public String parse(JSONObject o) {
        try {
            return o.getJSONObject("response").getString("upload_url");
        } catch (Exception e) {
            return null;
        }
    }
}
