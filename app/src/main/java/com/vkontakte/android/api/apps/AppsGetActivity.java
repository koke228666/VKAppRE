package com.vkontakte.android.api.apps;

import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.APIUtils;
import com.vkontakte.android.data.ApiApplication;
import com.vkontakte.android.data.GameFeedEntry;
import com.vkontakte.android.data.VKFromList;
import java.util.HashMap;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class AppsGetActivity extends APIRequest<VKFromList<GameFeedEntry>> {
    public AppsGetActivity(String from, int count) {
        super("apps.getActivity");
        param("platform", "android");
        param("fields", "photo_100,photo_50,sex");
        param("start_from", from);
        param("count", count);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public VKFromList<GameFeedEntry> parse(JSONObject o) {
        try {
            HashMap<Integer, UserProfile> profiles = new HashMap<>();
            HashMap<Integer, ApiApplication> apps = new HashMap<>();
            VKFromList<GameFeedEntry> feed = new VKFromList<>(o.getJSONObject("response").optString("next_from"));
            JSONArray profiles1 = o.getJSONObject("response").getJSONArray("profiles");
            for (int i = 0; i < profiles1.length(); i++) {
                JSONObject jp = profiles1.getJSONObject(i);
                UserProfile p = new UserProfile();
                p.uid = jp.getInt("id");
                p.firstName = jp.getString("first_name");
                p.lastName = jp.getString("last_name");
                p.fullName = p.firstName + " " + p.lastName;
                p.photo = jp.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                p.f = jp.getInt("sex") == 1;
                profiles.put(Integer.valueOf(p.uid), p);
            }
            JSONArray apps1 = o.getJSONObject("response").getJSONArray("apps");
            for (int i2 = 0; i2 < apps1.length(); i2++) {
                ApiApplication app = new ApiApplication(apps1.getJSONObject(i2));
                apps.put(Integer.valueOf(app.id), app);
            }
            JSONArray jfeed = APIUtils.unwrapArray(o, "response").array;
            for (int i3 = 0; i3 < jfeed.length(); i3++) {
                GameFeedEntry e = new GameFeedEntry(jfeed.getJSONObject(i3), profiles, apps);
                if (e.user != null && e.app != null) {
                    feed.add(e);
                } else {
                    Log.e("vk", "NO USER");
                }
            }
            return feed;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
