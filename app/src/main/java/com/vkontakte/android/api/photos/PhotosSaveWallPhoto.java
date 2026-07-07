package com.vkontakte.android.api.photos;

import com.vkontakte.android.Log;
import com.vkontakte.android.Photo;
import com.vkontakte.android.PhotoAttachment;
import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PhotosSaveWallPhoto extends APIRequest<PhotoAttachment> {
    public PhotosSaveWallPhoto(int ownerID, String server, String photo, String hash) {
        super("photos.saveWallPhoto");
        if (ownerID < 0) {
            param("group_id", -ownerID);
        }
        param("server", server).param("photo", photo).param("hash", hash);
        param("photo_sizes", 1);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public PhotoAttachment parse(JSONObject o) {
        try {
            return new PhotoAttachment(new Photo(o.getJSONArray("response").getJSONObject(0)));
        } catch (Exception x) {
            Log.w("Vk", x);
            return null;
        }
    }
}
