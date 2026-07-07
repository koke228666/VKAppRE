package com.vkontakte.android.api.audio;

import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class AudioGetLyrics extends APIRequest<AudioGetLyrics.Result> {
    int lid;

    public static class Result {
        public int id;
        public String text;
    }

    public AudioGetLyrics(int id) {
        super("audio.getLyrics");
        param("lyrics_id", id);
        this.lid = id;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            Result res = new Result();
            res.text = o.getJSONObject("response").getString("text");
            res.id = this.lid;
            return res;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
