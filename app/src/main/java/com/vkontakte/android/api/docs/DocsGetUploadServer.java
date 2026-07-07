package com.vkontakte.android.api.docs;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class DocsGetUploadServer extends APIRequest<String> {
    public DocsGetUploadServer(int ownerID, boolean wall) {
        super(wall ? "docs.getWallUploadServer" : "docs.getUploadServer");
        if (ownerID < 0) {
            param("group_id", -ownerID);
        }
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
