package com.vkontakte.android.api.photos;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PhotosCopy extends APIRequest<Integer> {
    public PhotosCopy(int oid, int pid, String akey) {
        super("photos.copy");
        param("owner_id", oid);
        param("photo_id", pid);
        if (akey != null) {
            param("access_key", akey);
        }
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Integer parse(JSONObject o) {
        try {
            return Integer.valueOf(o.getInt("response"));
        } catch (Exception e) {
            return -1;
        }
    }
}
