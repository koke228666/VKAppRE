package com.vkontakte.android.api.execute;

import com.google.android.gms.common.Scopes;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIRequest;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class GetWallInfo extends APIRequest<GetWallInfo.Result> {

    public static class Result {
        public ArrayList<String> adsFilter;
        public boolean allowBuyVotes;
        public int country;
        public boolean exportFb;
        public boolean exportTwi;
        public boolean f;
        public int intro;
        public String name;
        public int numNewStickers;
        public String photo;
        public String supportUrl;
        public int time;
        public boolean useVigo;
        public int vigoConnectTimeout;
        public int vigoReadTimeout;
    }

    public GetWallInfo(int id) {
        super("execute.getUserInfo");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            JSONObject o2 = o.getJSONObject("response");
            JSONObject jp = o2.getJSONObject(Scopes.PROFILE);
            int intro = o2.getJSONObject("info").getInt("intro");
            JSONObject jx = jp.optJSONObject("exports");
            int country = 0;
            if (jp.has("country")) {
                country = jp.getJSONObject("country").getInt("id");
            }
            Result res = new Result();
            res.name = jp.getString("first_name") + " " + jp.getString("last_name");
            res.photo = jp.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
            res.exportTwi = jx != null && jx.optInt("twitter") == 1;
            res.exportFb = jx != null && jx.optInt("facebook") == 1;
            res.time = o2.getInt("time");
            res.country = country;
            res.intro = intro;
            res.numNewStickers = o2.optInt("has_new_items", 0);
            res.f = jp.optInt("sex") == 1;
            res.supportUrl = o2.getJSONObject("info").optString("support_url");
            res.adsFilter = new ArrayList<>();
            if (jp.has("ads_stop_list")) {
                JSONArray list = jp.getJSONArray("ads_stop_list");
                for (int i = 0; i < list.length(); i++) {
                    res.adsFilter.add(list.getString(i));
                }
            }
            res.allowBuyVotes = o2.optBoolean("allow_buy_votes");
            res.useVigo = o2.optBoolean("use_vigo");
            res.vigoConnectTimeout = o2.optInt("vigo_connect_timeout", 1000);
            res.vigoReadTimeout = o2.optInt("vigo_read_timeout", 1000);
            return res;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
