package com.vkontakte.android.api.video;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class VideoAdd extends APIRequest<Integer> {
    public VideoAdd(int oid, int vid) {
        super("video.add");
        param("video_id", vid).param("owner_id", oid);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Integer parse(JSONObject o) {
        try {
            return Integer.valueOf(o.getInt("response"));
        } catch (Exception e) {
            return null;
        }
    }
}
