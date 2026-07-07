package com.vkontakte.android.data.database;

import com.vkontakte.android.Log;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class City {
    public String area;
    public int id;
    public boolean important;
    public String region;
    public String title;

    public City() {
    }

    public City(JSONObject o) {
        try {
            this.id = o.getInt("id");
            this.title = o.getString("title");
            this.area = o.optString("area");
            this.region = o.optString("region");
            this.important = o.optInt("important") == 1;
        } catch (Exception x) {
            Log.w("vk", "Error parsing city", x);
        }
    }

    public String toString() {
        return this.title;
    }
}
