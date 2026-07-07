package com.vkontakte.android.api.places;

import com.vkontakte.android.GeoPlace;
import com.vkontakte.android.api.ListAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class PlacesSearch extends ListAPIRequest<GeoPlace> {
    public PlacesSearch(double lat, double lon, int radius, String q) {
        super("places.search", GeoPlace.class);
        param("latitude", lat + "");
        param("longitude", lon + "");
        param("radius", radius);
        if (q != null && q.length() > 0) {
            param("q", q);
        }
    }
}
