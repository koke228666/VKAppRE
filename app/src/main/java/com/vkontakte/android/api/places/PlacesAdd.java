package com.vkontakte.android.api.places;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PlacesAdd extends APIRequest<Integer> {
    public PlacesAdd(String title, String address, double lat, double lon) {
        super("places.add");
        param("title", title);
        param("address", address);
        param("latitude", lat + "");
        param("longitude", lon + "");
        param("type", 21);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Integer parse(JSONObject o) {
        try {
            return Integer.valueOf(o.getJSONObject("response").getInt("id"));
        } catch (Exception e) {
            return null;
        }
    }
}
