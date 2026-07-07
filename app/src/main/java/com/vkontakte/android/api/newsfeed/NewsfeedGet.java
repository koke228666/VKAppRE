package com.vkontakte.android.api.newsfeed;

import android.os.Build;
import android.preference.PreferenceManager;
import com.vkontakte.android.AdAttachment;
import com.vkontakte.android.Attachment;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.data.Analytics;
import com.vkontakte.android.data.VKFromList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Vector;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class NewsfeedGet extends APIRequest<VKFromList<NewsEntry>> {
    public NewsfeedGet(String from, int count, boolean photosMode, int list) {
        super(list == -1 ? "newsfeed.getRecommended" : "execute.getNewsfeed");
        String str;
        param("start_from", from);
        param("count", count);
        if (photosMode) {
            str = "photo,photo_tag,wall_photo";
        } else {
            str = "post,photo,photo_tag" + (PreferenceManager.getDefaultSharedPreferences(VKApplication.context).getBoolean("__dbg_no_ads", false) ? "" : ",ads");
        }
        param("filters", str);
        if (photosMode) {
            param("source_ids", "friends,following");
            param("return_banned", 1);
        }
        if (list > 0) {
            param("source_ids", "list" + list);
        }
        if (list == -2) {
            param("source_ids", "friends");
        }
        if (list == -3) {
            param("source_ids", "groups,pages");
        }
        param("photo_sizes", 1);
        try {
            String appVersion = VKApplication.context.getPackageManager().getPackageInfo(VKApplication.context.getPackageName(), 0).versionName;
            JSONObject devInfo = new JSONObject();
            devInfo.put("app_version", appVersion);
            devInfo.put("system_name", "Android");
            devInfo.put("system_version", Build.VERSION.RELEASE);
            devInfo.put("manufacturer", Build.MANUFACTURER);
            devInfo.put("device_model", Build.MODEL);
            String adId = Analytics.getDeviceID();
            if ("-3".equals(adId)) {
                devInfo.put("ads_tracking_disabled", 1);
            } else if (!"-1".equals(adId) && !"-2".equals(adId)) {
                devInfo.put("ads_device_id", adId);
                if (Analytics.isLimitAdTrackingEnabled()) {
                    devInfo.put("ads_tracking_disabled", 1);
                }
            }
            param("device_info", devInfo.toString());
            param("app_package_id", VKApplication.context.getPackageName());
        } catch (Exception e) {
        }
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public VKFromList<NewsEntry> parse(JSONObject o) {
        NewsEntry e;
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
                    JSONObject je = items.getJSONObject(i3);
                    if ("ads".equals(je.optString("type"))) {
                        e = NewsEntry.parseAd(je);
                        if (result.size() > 0) {
                            e.time = result.get(result.size() - 1).time + 1;
                        } else {
                            e.time = TimeUtils.getCurrentTime();
                        }
                        Iterator<Attachment> it2 = e.attachments.iterator();
                        while (true) {
                            if (!it2.hasNext()) {
                                break;
                            }
                            Attachment att = it2.next();
                            if (att instanceof AdAttachment) {
                                AdAttachment ad = (AdAttachment) att;
                                for (String url : ad.statLoadURLs) {
                                    Analytics.trackExternal(url);
                                }
                            }
                        }
                    } else {
                        e = new NewsEntry(je, names, photos, f);
                        if (e.ownerID < 0 && adminGroups.contains(Integer.valueOf(-e.ownerID))) {
                            e.flags |= 64;
                        }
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
