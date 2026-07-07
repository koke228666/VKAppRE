package com.vkontakte.android.api.audio;

import com.vkontakte.android.AudioFile;
import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIRequest;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class AudioSave extends APIRequest<AudioFile> {
    public AudioSave(String audio, String hash, String server) {
        super("audio.save");
        param("audio", audio);
        param("hash", hash);
        param("server", server);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public AudioFile parse(JSONObject o) {
        try {
            JSONArray a = o.getJSONArray("response");
            return new AudioFile(a.getJSONObject(0));
        } catch (Exception x) {
            Log.w("Vk", x);
            return null;
        }
    }
}
