package com.vkontakte.android.api.fave;

import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.data.Parser;
import com.vkontakte.android.data.VKList;
import java.util.ArrayList;
import java.util.HashMap;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class FaveGetPosts extends APIRequest<VKList<NewsEntry>> {
    public FaveGetPosts(int offset, int count) {
        super("fave.getPosts");
        param("photo_sizes", 1);
        param("offset", offset).param("count", count);
        param("extended", 1);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public VKList<NewsEntry> parse(JSONObject o) {
        try {
            JSONArray profiles1 = o.getJSONObject("response").optJSONArray("profiles");
            JSONArray profiles2 = o.getJSONObject("response").optJSONArray("groups");
            new ArrayList();
            final HashMap<Integer, String> names = new HashMap<>();
            final HashMap<Integer, String> photos = new HashMap<>();
            final HashMap<Integer, Boolean> f = new HashMap<>();
            if (profiles1 != null) {
                for (int i = 0; i < profiles1.length(); i++) {
                    int uid = profiles1.getJSONObject(i).getInt("id");
                    names.put(Integer.valueOf(uid), profiles1.getJSONObject(i).getString("first_name") + " " + profiles1.getJSONObject(i).getString("last_name"));
                    photos.put(Integer.valueOf(uid), profiles1.getJSONObject(i).getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50"));
                    f.put(Integer.valueOf(uid), Boolean.valueOf(profiles1.getJSONObject(i).getInt("sex") == 1));
                }
            }
            if (profiles2 != null) {
                for (int i2 = 0; i2 < profiles2.length(); i2++) {
                    int uid2 = -profiles2.getJSONObject(i2).getInt("id");
                    if (!names.containsKey(Integer.valueOf(uid2))) {
                        names.put(Integer.valueOf(uid2), profiles2.getJSONObject(i2).getString("name"));
                        photos.put(Integer.valueOf(uid2), profiles2.getJSONObject(i2).getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50"));
                    }
                }
            }
            return new VKList<>(o.getJSONObject("response"), new Parser<NewsEntry>() { // from class: com.vkontakte.android.api.fave.FaveGetPosts.1
                /* JADX WARN: Can't rename method to resolve collision */
                @Override // com.vkontakte.android.data.Parser
                public NewsEntry parse(JSONObject o2) throws JSONException {
                    return new NewsEntry(o2, names, photos, f);
                }
            });
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
