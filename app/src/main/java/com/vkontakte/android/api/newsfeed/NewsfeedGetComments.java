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
public class NewsfeedGetComments extends APIRequest<VKFromList<NewsEntry>> {
    public NewsfeedGetComments(String from, int count) {
        super("newsfeed.getComments");
        if (from != null) {
            param("start_from", from);
        }
        param("count", count).param("filters", "post,photo,topic,video").param("last_comments_count", 3);
        param("photo_sizes", 1);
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
                if (profiles != null) {
                    for (int i = 0; i < profiles.length(); i++) {
                        int uid = profiles.getJSONObject(i).getInt("id");
                        names.put(Integer.valueOf(uid), profiles.getJSONObject(i).getString("first_name") + " " + profiles.getJSONObject(i).getString("last_name"));
                        photos.put(Integer.valueOf(uid), profiles.getJSONObject(i).getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50"));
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
                    NewsEntry e = new NewsEntry(items.getJSONObject(i3), names, photos);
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
