package com.vkontakte.android.api.photos;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PhotosGetOwnerPhotoUploadServer extends APIRequest<String> {
    public PhotosGetOwnerPhotoUploadServer(int ownerID) {
        super("photos.getOwnerPhotoUploadServer");
        if (ownerID < 0) {
            param("owner_id", ownerID);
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
