package com.vkontakte.android.api.photos;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PhotosGetWallUploadServer extends APIRequest<String> {
    public PhotosGetWallUploadServer(int ownerID) {
        super("photos.getWallUploadServer");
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
