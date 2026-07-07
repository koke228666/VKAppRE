package com.vkontakte.android.api.audio;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class AudioAdd extends APIRequest<Integer> {
    public AudioAdd(int oid, int aid, int gid) {
        super("audio.add");
        param("owner_id", oid);
        param("audio_id", aid);
        if (gid != 0) {
            param("group_id", gid);
        }
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Integer parse(JSONObject o) {
        try {
            return Integer.valueOf(o.getInt("response"));
        } catch (Exception e) {
            return 0;
        }
    }
}
