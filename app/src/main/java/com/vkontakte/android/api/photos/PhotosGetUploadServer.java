package com.vkontakte.android.api.photos;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PhotosGetUploadServer extends APIRequest<String> {
    public PhotosGetUploadServer(int albumID, int ownerID) {
        super("photos.getUploadServer");
        param("album_id", albumID);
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
