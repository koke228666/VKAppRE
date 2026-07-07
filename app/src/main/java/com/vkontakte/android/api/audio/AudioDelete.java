package com.vkontakte.android.api.audio;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class AudioDelete extends ResultlessAPIRequest {
    public AudioDelete(int oid, int aid) {
        super("audio.delete");
        param("owner_id", oid);
        param("audio_id", aid);
    }
}
