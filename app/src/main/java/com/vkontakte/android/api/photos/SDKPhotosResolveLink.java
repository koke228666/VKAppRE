package com.vkontakte.android.api.photos;

import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class SDKPhotosResolveLink extends APIRequest<String> {
    Callback callback;
    int width;

    public SDKPhotosResolveLink(String photo_id, int width) {
        super("photos.getById");
        this.width = width;
        param("photos", photo_id);
        param("extended", 0);
        param("photo_sizes", 0);
    }

    @Override // com.vkontakte.android.api.APIRequest
    public String parse(JSONObject o) {
        try {
            JSONObject p = o.getJSONArray("response").getJSONObject(0);
            return p.optString("photo_" + this.width);
        } catch (Exception e) {
            return null;
        }
    }
}
