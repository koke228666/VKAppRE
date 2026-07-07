package com.vkontakte.android.api.wall;

import com.facebook.android.Facebook;
import com.vkontakte.android.AudioFile;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.api.APIException;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.APIUtils;
import com.vkontakte.android.api.JSONArrayWithCount;
import com.vkontakte.android.data.Parser;
import com.vkontakte.android.data.VKList;
import java.util.HashMap;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class WallGet extends APIRequest<WallGet.Result> {
    public String gphoto;
    public String gtitle;
    private int uid;

    public static class Result {
        public VKList<NewsEntry> news;
        public int postponedCount;
        public Object status;
        public int suggestedCount;
    }

    public WallGet(int uid, int offset, int count, boolean owner, boolean needStatus) {
        super("execute.wallGetWrapNew");
        param("photo_sizes", 1);
        param("owner_id", uid).param("offset", offset).param("count", count).param("extended", 1);
        if (owner) {
            param("filter", "owner");
        }
        this.uid = uid;
    }

    public WallGet(int uid, int offset, int count, String filter) {
        super("wall.get");
        param("owner_id", uid).param("offset", offset).param("count", count).param("extended", 1).param("filter", filter);
        param("photo_sizes", 1);
    }

    private Object parseStatus(JSONObject o) throws Exception {
        if (o == null) {
            return null;
        }
        if (o.has("audio")) {
            AudioFile af = new AudioFile();
            af.aid = o.getJSONObject("audio").getInt(Facebook.ATTRIBUTION_ID_COLUMN_NAME);
            af.oid = o.getJSONObject("audio").getInt("owner_id");
            af.duration = o.getJSONObject("audio").getInt("duration");
            af.artist = o.getJSONObject("audio").getString("artist");
            af.title = o.getJSONObject("audio").getString("title");
            af.url = o.getJSONObject("audio").getString("url");
            af.durationS = String.format("%d:%02d", Integer.valueOf(af.duration / 60), Integer.valueOf(af.duration % 60));
            return af;
        }
        if (o.has("text")) {
            return o.getString("text");
        }
        return null;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            JSONObject resp = o.optJSONObject("response");
            if (resp == null) {
                JSONObject e = o.getJSONArray("execute_errors").getJSONObject(0);
                throw new APIException(e.getInt("error_code"), e.getString("error_msg"));
            }
            JSONArrayWithCount items = APIUtils.unwrapArray(o, "response");
            JSONArray profiles1 = o.getJSONObject("response").optJSONArray("profiles");
            JSONArray profiles2 = o.getJSONObject("response").optJSONArray("groups");
            if (items == null) {
                Result r = new Result();
                r.news = new VKList<>();
                r.status = parseStatus(o.getJSONObject("response").optJSONObject("status"));
                return r;
            }
            final HashMap<Integer, String> names = new HashMap<>();
            final HashMap<Integer, String> photos = new HashMap<>();
            final HashMap<Integer, Boolean> fs = new HashMap<>();
            if (profiles1 != null) {
                for (int i = 0; i < profiles1.length(); i++) {
                    int uid = profiles1.getJSONObject(i).getInt("id");
                    names.put(Integer.valueOf(uid), profiles1.getJSONObject(i).getString("first_name") + " " + profiles1.getJSONObject(i).getString("last_name"));
                    photos.put(Integer.valueOf(uid), profiles1.getJSONObject(i).getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50"));
                    fs.put(Integer.valueOf(uid), Boolean.valueOf(profiles1.getJSONObject(i).optInt("sex") == 1));
                }
            }
            if (profiles2 != null) {
                for (int i2 = 0; i2 < profiles2.length(); i2++) {
                    int uid2 = -profiles2.getJSONObject(i2).getInt("id");
                    if (!names.containsKey(Integer.valueOf(uid2))) {
                        names.put(Integer.valueOf(uid2), profiles2.getJSONObject(i2).getString("name"));
                        photos.put(Integer.valueOf(uid2), profiles2.getJSONObject(i2).optString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50"));
                    }
                }
            }
            JSONObject fixed = o.getJSONObject("response").optJSONObject("fixed");
            VKList<NewsEntry> result = new VKList<>(o.getJSONObject("response"), new Parser<NewsEntry>() { // from class: com.vkontakte.android.api.wall.WallGet.1
                /* JADX WARN: Can't rename method to resolve collision */
                @Override // com.vkontakte.android.data.Parser
                public NewsEntry parse(JSONObject o2) throws JSONException {
                    NewsEntry ne = new NewsEntry(o2, names, photos, fs);
                    if (WallGet.this.uid != 0) {
                        ne.ownerID = WallGet.this.uid;
                    }
                    return ne;
                }
            });
            if (fixed != null) {
                NewsEntry ne = new NewsEntry(fixed, names, photos);
                result.add(0, ne);
            }
            JSONObject r2 = o.getJSONObject("response");
            Result res = new Result();
            res.news = result;
            res.status = parseStatus(o.getJSONObject("response").optJSONObject("status"));
            res.postponedCount = r2.optInt("postponed_count");
            res.suggestedCount = r2.optInt("suggested_count");
            return res;
        } catch (Exception x) {
            Log.w("vk", x);
            if (x instanceof APIException) {
                throw new APIException(((APIException) x).code, ((APIException) x).descr);
            }
            return null;
        }
    }
}
