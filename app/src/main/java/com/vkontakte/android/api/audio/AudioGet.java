package com.vkontakte.android.api.audio;

import com.vkontakte.android.AudioFile;
import com.vkontakte.android.api.ListAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class AudioGet extends ListAPIRequest<AudioFile> {
    public AudioGet(int uid) {
        super("audio.get", AudioFile.class);
        param("owner_id", uid);
    }
}
