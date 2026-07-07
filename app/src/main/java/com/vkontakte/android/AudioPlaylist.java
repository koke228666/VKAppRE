package com.vkontakte.android;

import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class AudioPlaylist {
    public int id;
    public String title;

    public AudioPlaylist() {
    }

    public AudioPlaylist(int _id, String _title) {
        this.id = _id;
        this.title = _title;
    }

    public AudioPlaylist(JSONObject o) {
        try {
            this.id = o.getInt("id");
            this.title = o.getString("title");
        } catch (JSONException x) {
            Log.w("vk", "error parsing audio playlist", x);
        }
    }
}
