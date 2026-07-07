package com.vkontakte.android.api.wall;

import android.text.TextUtils;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.api.APIRequest;
import java.util.HashMap;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class WallGetById extends APIRequest<NewsEntry[]> {
    public String gphoto;
    public String gtitle;

    public WallGetById(String[] idsArray) {
        super("wall.getById");
        param("posts", TextUtils.join(",", idsArray));
        param("extended", 1).param("fields", "photo_rec,photo_medium_rec");
        param("photo_sizes", 1);
    }

    @Override // com.vkontakte.android.api.APIRequest
    public NewsEntry[] parse(JSONObject o) {
        try {
            JSONArray items = o.getJSONObject("response").optJSONArray("items");
            JSONArray profiles = o.getJSONObject("response").optJSONArray("profiles");
            JSONArray groups = o.getJSONObject("response").optJSONArray("groups");
            if (items == null) {
                return new NewsEntry[0];
            }
            HashMap<Integer, String> names = new HashMap<>();
            HashMap<Integer, String> photos = new HashMap<>();
            if (profiles != null) {
                for (int i = 0; i < profiles.length(); i++) {
                    Log.i("vk", profiles.getJSONObject(i) + "");
                    int uid = profiles.getJSONObject(i).getInt("id");
                    names.put(Integer.valueOf(uid), profiles.getJSONObject(i).getString("first_name") + " " + profiles.getJSONObject(i).getString("last_name"));
                    photos.put(Integer.valueOf(uid), profiles.getJSONObject(i).getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50"));
                }
            }
            if (groups != null) {
                for (int i2 = 0; i2 < groups.length(); i2++) {
                    int uid2 = -groups.getJSONObject(i2).getInt("id");
                    names.put(Integer.valueOf(uid2), groups.getJSONObject(i2).getString("name"));
                    photos.put(Integer.valueOf(uid2), groups.getJSONObject(i2).getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50"));
                }
            }
            return doParse(names, photos, items);
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }

    private NewsEntry[] doParse(HashMap<Integer, String> names, HashMap<Integer, String> photos, JSONArray items) throws Exception {
        NewsEntry[] result = new NewsEntry[items.length()];
        for (int i = 0; i < items.length(); i++) {
            result[i] = new NewsEntry(items.getJSONObject(i), names, photos);
        }
        return result;
    }
}
