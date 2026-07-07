package com.vkontakte.android.api.audio;

import android.text.TextUtils;
import com.vkontakte.android.AudioFile;
import com.vkontakte.android.api.ResultlessAPIRequest;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class AudioSetBroadcast extends ResultlessAPIRequest {
    public AudioSetBroadcast(AudioFile file, ArrayList<Integer> targets) {
        super("audio.setBroadcast");
        if (file != null) {
            param("audio", file.oid + "_" + file.aid);
        }
        param("target_ids", TextUtils.join(",", targets));
    }
}
