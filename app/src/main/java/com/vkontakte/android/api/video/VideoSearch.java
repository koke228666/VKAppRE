package com.vkontakte.android.api.video;

import com.facebook.AppEventsConstants;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.VideoFile;
import com.vkontakte.android.data.Parser;
import com.vkontakte.android.data.VKList;
import java.util.HashMap;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class VideoSearch extends APIRequest<VKList<VideoFile>> {
    public VideoSearch(String q, int offset, int count, boolean hd, int length, boolean safe, int sort) {
        super("execute.searchVideosWithProfiles");
        param("q", q);
        param("offset", offset).param("count", count);
        param("hd", hd ? AppEventsConstants.EVENT_PARAM_VALUE_YES : AppEventsConstants.EVENT_PARAM_VALUE_NO);
        if (length > 0) {
            param("filters", length == 1 ? "short" : "long");
        }
        param("adult", safe ? AppEventsConstants.EVENT_PARAM_VALUE_NO : AppEventsConstants.EVENT_PARAM_VALUE_YES);
        param("sort", sort + "");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public VKList<VideoFile> parse(JSONObject o) {
        try {
            JSONArray u = o.getJSONObject("response").optJSONArray("profiles");
            JSONArray groups = o.getJSONObject("response").optJSONArray("groups");
            final HashMap<Integer, String> names = new HashMap<>();
            final HashMap<Integer, String> photos = new HashMap<>();
            if (u != null) {
                for (int i = 0; i < u.length(); i++) {
                    int uid = u.getJSONObject(i).getInt("id");
                    names.put(Integer.valueOf(uid), u.getJSONObject(i).getString("first_name") + " " + u.getJSONObject(i).getString("last_name"));
                    photos.put(Integer.valueOf(uid), u.getJSONObject(i).getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50"));
                }
            }
            if (groups != null) {
                for (int i2 = 0; i2 < groups.length(); i2++) {
                    JSONObject ju = groups.getJSONObject(i2);
                    UserProfile p = new UserProfile();
                    p.uid = -ju.getInt("id");
                    p.fullName = ju.getString("name");
                    p.photo = ju.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                    names.put(Integer.valueOf(p.uid), p.fullName);
                    photos.put(Integer.valueOf(p.uid), p.photo);
                }
            }
            return new VKList<>(o.getJSONObject("response"), new Parser<VideoFile>() { // from class: com.vkontakte.android.api.video.VideoSearch.1
                /* JADX WARN: Can't rename method to resolve collision */
                @Override // com.vkontakte.android.data.Parser
                public VideoFile parse(JSONObject o2) throws JSONException {
                    VideoFile v = new VideoFile(o2);
                    v.ownerName = (String) names.get(Integer.valueOf(v.oid));
                    v.ownerPhoto = (String) photos.get(Integer.valueOf(v.oid));
                    return v;
                }
            });
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
