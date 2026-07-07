package com.vkontakte.android;

import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class GeoPlace {
    public String address;
    public int checkins;
    public int distance;
    public int groupID;
    public int id;
    public double lat;
    public double lon;
    public String photo;
    public String title;

    public GeoPlace() {
        this.id = 0;
        this.title = "";
        this.photo = "";
        this.address = "";
    }

    public GeoPlace(JSONObject o) {
        this.id = 0;
        this.title = "";
        this.photo = "";
        this.address = "";
        try {
            this.id = o.getInt("id");
            this.title = o.getString("title");
            this.lat = o.getDouble("latitude");
            this.lon = o.getDouble("longitude");
            this.checkins = o.optInt("checkins");
            this.photo = o.optString("group_photo");
            this.groupID = o.optInt("group_id");
            this.distance = o.optInt("distance");
            this.address = o.optString("address", "");
        } catch (Exception x) {
            Log.w("vk", "Error parsing GeoPlace " + o, x);
        }
    }

    public String toString() {
        if (this.title != null && this.title.length() > 0) {
            return this.title;
        }
        if (this.address != null && this.address.length() > 0) {
            return this.address;
        }
        return this.lat + "," + this.lon;
    }
}
