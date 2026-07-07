package com.vkontakte.android.api.places;

import com.vkontakte.android.GeoPlace;
import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIRequest;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PlacesGetInfo extends APIRequest<PlacesGetInfo.Result> {

    public static class Result {
        public String groupPhoto;
        public String groupStatus;
        public GeoPlace place;
        public ArrayList<String> userPhotos;
    }

    public PlacesGetInfo(int placeID) {
        super("execute.getPlaceInfoNew");
        param("place_id", placeID);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            JSONObject r = o.getJSONObject("response");
            GeoPlace place = new GeoPlace(r.getJSONObject("place"));
            ArrayList<String> photos = new ArrayList<>();
            JSONArray arr = r.getJSONArray("user_photos");
            for (int i = 0; i < arr.length(); i++) {
                photos.add(arr.getString(i));
            }
            JSONObject g = r.optJSONObject("group");
            Result res = new Result();
            res.place = place;
            res.userPhotos = photos;
            res.groupStatus = g != null ? g.getString("status") : null;
            res.groupPhoto = g != null ? g.getString("photo_100") : null;
            return res;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
