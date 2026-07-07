package com.vkontakte.android.api.video;

import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.VideoFile;
import com.vkontakte.android.data.Parser;
import com.vkontakte.android.data.VKList;
import java.util.HashMap;
import java.util.Vector;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class VideoGet extends APIRequest<VideoGet.Result> {

    public static class Result {
        public int albumsCount;
        public VKList<VideoFile> list;
        public int uploadedCount;
        public int userVideosCount;
    }

    public VideoGet(int uid, int offset, int count, int album, boolean needTabs) {
        super("execute.getVideosWithProfiles");
        param("owner_id", uid).param("offset", offset).param("count", count).param("album_id", album);
        param("extended", 1).param("new_albums", 1);
        if (needTabs) {
            param("need_tabs", 1);
        }
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            new Vector();
            JSONArray users = o.getJSONObject("response").optJSONArray("profiles");
            JSONArray groups = o.getJSONObject("response").optJSONArray("groups");
            final HashMap<Integer, UserProfile> profiles = new HashMap<>();
            if (users != null) {
                for (int i = 0; i < users.length(); i++) {
                    JSONObject ju = users.getJSONObject(i);
                    UserProfile p = new UserProfile();
                    p.uid = ju.getInt("id");
                    p.firstName = ju.getString("first_name");
                    p.lastName = ju.getString("last_name");
                    p.fullName = p.firstName + " " + p.lastName;
                    p.photo = ju.optString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                    profiles.put(Integer.valueOf(p.uid), p);
                }
            }
            if (groups != null) {
                for (int i2 = 0; i2 < groups.length(); i2++) {
                    JSONObject ju2 = groups.getJSONObject(i2);
                    UserProfile p2 = new UserProfile();
                    p2.uid = -ju2.getInt("id");
                    p2.fullName = ju2.getString("name");
                    p2.photo = ju2.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                    profiles.put(Integer.valueOf(p2.uid), p2);
                }
            }
            Result res = new Result();
            res.list = new VKList<>(o.getJSONObject("response"), new Parser<VideoFile>() { // from class: com.vkontakte.android.api.video.VideoGet.1
                /* JADX WARN: Can't rename method to resolve collision */
                @Override // com.vkontakte.android.data.Parser
                public VideoFile parse(JSONObject o2) throws JSONException {
                    VideoFile v = new VideoFile(o2);
                    if (profiles.containsKey(Integer.valueOf(v.oid))) {
                        v.ownerName = ((UserProfile) profiles.get(Integer.valueOf(v.oid))).fullName;
                        v.ownerPhoto = ((UserProfile) profiles.get(Integer.valueOf(v.oid))).photo;
                    }
                    return v;
                }
            });
            if (o.getJSONObject("response").has("tabs")) {
                JSONObject tabs = o.getJSONObject("response").getJSONObject("tabs");
                res.albumsCount = tabs.optInt("albums");
                res.userVideosCount = tabs.optInt("user_videos");
                res.uploadedCount = tabs.optInt("uploaded");
                return res;
            }
            return res;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
