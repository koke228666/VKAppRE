package com.vkontakte.android.api.database;

import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.ListAPIRequest;
import com.vkontakte.android.data.database.City;

/* JADX INFO: loaded from: classes.dex */
public class DatabaseGetCities extends ListAPIRequest<City> {
    Callback callback;

    public DatabaseGetCities(int country, String q) {
        super("database.getCities", City.class);
        param("country_id", country);
        if (q != null && q.length() > 0) {
            param("q", q);
            param("count", 100);
        }
    }
}
