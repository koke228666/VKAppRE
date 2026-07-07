package com.vkontakte.android.api.apps;

import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.APIUtils;
import com.vkontakte.android.data.ApiApplication;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.data.GameFeedEntry;
import com.vkontakte.android.data.GameRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class AppsGetGamesPage extends APIRequest<AppsGetGamesPage.Result> {

    public static class Result {
        public List<ApiApplication> catalog;
        public List<GameFeedEntry> feed;
        public List<GameRequest> reqs;
    }

    public AppsGetGamesPage() {
        super("execute.getGamesNew");
        param("fields", "photo_100,photo_50,sex");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            ArrayList<GameRequest> reqs = new ArrayList<>();
            ArrayList<GameFeedEntry> feed = new ArrayList<>();
            ArrayList<ApiApplication> catalog = new ArrayList<>();
            HashMap<Integer, UserProfile> profiles = new HashMap<>();
            HashMap<Integer, ApiApplication> apps = new HashMap<>();
            JSONObject o2 = o.getJSONObject("response");
            JSONArray jcatalog = APIUtils.unwrapArray(o2, "catalog").array;
            for (int i = 0; i < jcatalog.length(); i++) {
                ApiApplication app = new ApiApplication(jcatalog.getJSONObject(i));
                JSONArray fids = jcatalog.getJSONObject(i).optJSONArray("friends");
                if (fids != null) {
                    for (int j = 0; j < fids.length(); j++) {
                        int id = fids.getInt(j);
                        UserProfile user = Friends.get(id);
                        if (user != null) {
                            app.friendsPhotos.add(user.photo);
                        }
                    }
                }
                app.friends = fids.length();
                catalog.add(app);
            }
            JSONArray profiles1 = o2.getJSONObject("reqs").getJSONArray("profiles");
            JSONArray profiles2 = o2.getJSONObject("act").getJSONArray("profiles");
            for (int i2 = 0; i2 < profiles1.length(); i2++) {
                JSONObject jp = profiles1.getJSONObject(i2);
                UserProfile p = new UserProfile();
                p.uid = jp.getInt("id");
                p.firstName = jp.getString("first_name");
                p.lastName = jp.getString("last_name");
                p.fullName = p.firstName + " " + p.lastName;
                p.photo = jp.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                p.f = jp.getInt("sex") == 1;
                profiles.put(Integer.valueOf(p.uid), p);
            }
            for (int i3 = 0; i3 < profiles2.length(); i3++) {
                JSONObject jp2 = profiles2.getJSONObject(i3);
                UserProfile p2 = new UserProfile();
                p2.uid = jp2.getInt("id");
                p2.firstName = jp2.getString("first_name");
                p2.lastName = jp2.getString("last_name");
                p2.fullName = p2.firstName + " " + p2.lastName;
                p2.photo = jp2.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                p2.f = jp2.getInt("sex") == 1;
                profiles.put(Integer.valueOf(p2.uid), p2);
            }
            JSONArray apps1 = o2.getJSONObject("reqs").getJSONArray("apps");
            JSONArray apps2 = o2.getJSONObject("act").getJSONArray("apps");
            for (int i4 = 0; i4 < apps1.length(); i4++) {
                ApiApplication app2 = new ApiApplication(apps1.getJSONObject(i4));
                apps.put(Integer.valueOf(app2.id), app2);
            }
            for (int i5 = 0; i5 < apps2.length(); i5++) {
                ApiApplication app3 = new ApiApplication(apps2.getJSONObject(i5));
                apps.put(Integer.valueOf(app3.id), app3);
            }
            JSONArray jreqs = APIUtils.unwrapArray(o2, "reqs").array;
            for (int i6 = 0; i6 < jreqs.length(); i6++) {
                reqs.add(new GameRequest(jreqs.getJSONObject(i6), profiles, apps));
            }
            JSONArray jfeed = APIUtils.unwrapArray(o2, "act").array;
            for (int i7 = 0; i7 < jfeed.length(); i7++) {
                GameFeedEntry gfe = new GameFeedEntry(jfeed.getJSONObject(i7), profiles, apps);
                if (gfe.user != null && gfe.app != null) {
                    feed.add(gfe);
                }
            }
            Result res = new Result();
            res.reqs = reqs;
            res.feed = feed;
            res.catalog = catalog;
            return res;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
