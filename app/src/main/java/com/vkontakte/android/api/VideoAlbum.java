package com.vkontakte.android.api;

import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class VideoAlbum {
    public int count;
    public int id;
    public int lastUpdated;
    public int ownerID;
    public String photoBig;
    public String photoSmall;
    public int privacy;
    public String title;

    public VideoAlbum() {
    }

    public VideoAlbum(JSONObject o) throws JSONException {
        this.id = o.getInt("id");
        this.title = o.getString("title");
        this.count = o.getInt("count");
        this.ownerID = o.getInt("owner_id");
        this.photoBig = o.optString("photo_320");
        this.photoSmall = o.optString("photo_160");
        this.lastUpdated = o.getInt("updated_time");
    }
}
