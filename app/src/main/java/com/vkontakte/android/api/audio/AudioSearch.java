package com.vkontakte.android.api.audio;

import com.vkontakte.android.AudioFile;
import com.vkontakte.android.api.ListAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class AudioSearch extends ListAPIRequest<AudioFile> {
    public AudioSearch(String q) {
        super("audio.search", AudioFile.class);
        param("q", q);
        param("count", 200);
    }
}
