package com.vkontakte.android;

import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class NewsfeedList {
    public int id;
    public String title;

    public NewsfeedList() {
    }

    public NewsfeedList(int id, String title) {
        this.id = id;
        this.title = title;
    }

    public NewsfeedList(JSONObject o) throws JSONException {
        this.id = o.getInt("id");
        this.title = o.getString("title");
    }
}
