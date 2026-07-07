package com.vkontakte.android.api.execute;

import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class FindCityByName extends APIRequest<FindCityByName.Result> {

    public static class Result {
        public int cityID;
        public int countryID;
    }

    public FindCityByName(String country, String city) {
        super("execute.findCity");
        param("country", country);
        param("city", city);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            JSONObject r = o.optJSONObject("response");
            Result res = new Result();
            if (r != null) {
                res.cityID = r.getInt("city");
                res.countryID = r.getInt("country");
                return res;
            }
            return res;
        } catch (Exception x) {
            Log.w("Vk", x);
            return null;
        }
    }
}
