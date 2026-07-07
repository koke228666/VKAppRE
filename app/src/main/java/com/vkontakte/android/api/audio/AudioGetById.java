package com.vkontakte.android.api.audio;

import android.text.TextUtils;
import com.vkontakte.android.AudioFile;
import com.vkontakte.android.api.APIRequest;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class AudioGetById extends APIRequest<ArrayList<AudioFile>> {
    public AudioGetById(List<String> audios) {
        super("audio.getById");
        param("audios", TextUtils.join(",", audios));
    }

    @Override // com.vkontakte.android.api.APIRequest
    public ArrayList<AudioFile> parse(JSONObject o) {
        try {
            ArrayList<AudioFile> files = new ArrayList<>();
            JSONArray a = o.optJSONArray("response");
            if (a == null) {
                return files;
            }
            for (int i = 0; i < a.length(); i++) {
                JSONObject f = a.getJSONObject(i);
                AudioFile af = new AudioFile(f);
                files.add(af);
            }
            return files;
        } catch (Exception e) {
            return null;
        }
    }
}
