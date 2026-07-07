package com.vkontakte.android.api.newsfeed;

import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.data.VKFromList;
import java.util.HashMap;
import java.util.Vector;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class NewsfeedSearch extends APIRequest<VKFromList<NewsEntry>> {
    public NewsfeedSearch(String q, String from, int count) {
        super("newsfeed.search");
        param("q", q);
        param("count", count).param("start_from", from);
        param("extended", 1).param("photo_sizes", 1);
    }

    public NewsfeedSearch(String q, String domain, int offset, int count) {
        super("wall.search");
        param("query", q);
        param("domain", domain);
        param("offset", offset);
        param("count", count);
        param("extended", 1).param("photo_sizes", 1);
    }

    public NewsfeedSearch(String q, int owner, int offset, int count) {
        super("wall.search");
        param("query", q);
        param("owner_id", owner);
        param("offset", offset);
        param("count", count);
        param("extended", 1).param("photo_sizes", 1);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public VKFromList<NewsEntry> parse(JSONObject o) {
        try {
            JSONArray items = o.getJSONObject("response").optJSONArray("items");
            JSONArray profiles = o.getJSONObject("response").optJSONArray("profiles");
            JSONArray groups = o.getJSONObject("response").optJSONArray("groups");
            Vector<Integer> adminGroups = new Vector<>();
            VKFromList<NewsEntry> result = new VKFromList<>(o.getJSONObject("response").optString("next_from", null));
            if (items != null) {
                HashMap<Integer, String> names = new HashMap<>();
                HashMap<Integer, String> photos = new HashMap<>();
                HashMap<Integer, Boolean> f = new HashMap<>();
                if (profiles != null) {
                    for (int i = 0; i < profiles.length(); i++) {
                        int uid = profiles.getJSONObject(i).getInt("id");
                        names.put(Integer.valueOf(uid), profiles.getJSONObject(i).getString("first_name") + " " + profiles.getJSONObject(i).getString("last_name"));
                        photos.put(Integer.valueOf(uid), profiles.getJSONObject(i).getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50"));
                        f.put(Integer.valueOf(uid), Boolean.valueOf(profiles.getJSONObject(i).getInt("sex") == 1));
                    }
                }
                if (groups != null) {
                    for (int i2 = 0; i2 < groups.length(); i2++) {
                        int gid = groups.getJSONObject(i2).getInt("id");
                        names.put(Integer.valueOf(-gid), groups.getJSONObject(i2).getString("name"));
                        photos.put(Integer.valueOf(-gid), groups.getJSONObject(i2).getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50"));
                        if (groups.getJSONObject(i2).optInt("is_admin", 0) == 1) {
                            adminGroups.add(Integer.valueOf(gid));
                        }
                    }
                }
                for (int i3 = 0; i3 < items.length(); i3++) {
                    NewsEntry e = new NewsEntry(items.getJSONObject(i3), names, photos, f);
                    if (e.ownerID < 0 && adminGroups.contains(Integer.valueOf(-e.ownerID))) {
                        e.flags |= 64;
                    }
                    result.add(e);
                }
                return result;
            }
            return result;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
