package com.vkontakte.android.api.audio;

import com.vkontakte.android.AudioFile;
import com.vkontakte.android.api.ListAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class AudioGetRecommendations extends ListAPIRequest<AudioFile> {
    public AudioGetRecommendations(int uid) {
        super("audio.getRecommendations", AudioFile.class);
        param("user_id", uid);
        param("count", 200);
    }
}
