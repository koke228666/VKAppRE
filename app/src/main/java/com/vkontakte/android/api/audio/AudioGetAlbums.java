package com.vkontakte.android.api.audio;

import com.vkontakte.android.AudioPlaylist;
import com.vkontakte.android.api.ListAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class AudioGetAlbums extends ListAPIRequest<AudioPlaylist> {
    public AudioGetAlbums(int oid) {
        super("audio.getAlbums", AudioPlaylist.class);
        param("owner_id", oid);
        param("count", 100);
    }
}
