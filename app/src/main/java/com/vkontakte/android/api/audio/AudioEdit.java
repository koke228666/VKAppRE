package com.vkontakte.android.api.audio;

import com.vkontakte.android.AudioFile;
import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class AudioEdit extends APIRequest<Integer> {
    public AudioEdit(AudioFile audio, String newName, String newArtist) {
        super("audio.edit");
        param("owner_id", audio.oid);
        param("audio_id", audio.aid);
        param("title", newName);
        param("artist", newArtist);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Integer parse(JSONObject o) {
        return Integer.valueOf(o.optInt("response", -1));
    }
}
