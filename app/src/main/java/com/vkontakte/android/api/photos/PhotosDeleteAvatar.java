package com.vkontakte.android.api.photos;

import com.vkontakte.android.Global;
import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PhotosDeleteAvatar extends APIRequest<String> {
    int owner;

    public PhotosDeleteAvatar(int ownerID) {
        super("execute.deleteAvatarNew");
        param("owner_id", ownerID);
        this.owner = ownerID;
    }

    @Override // com.vkontakte.android.api.APIRequest
    public String parse(JSONObject o) {
        String string;
        try {
            if (this.owner > 0) {
                string = o.getJSONObject("response").getString(Global.displayDensity > 1.0f ? "photo_medium_rec" : "photo_rec");
            } else {
                string = o.getJSONObject("response").getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
            }
            return string;
        } catch (Exception e) {
            return null;
        }
    }
}
