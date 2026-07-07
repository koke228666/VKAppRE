package com.vkontakte.android.data;

import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public abstract class Parser<T> {
    public abstract T parse(JSONObject jSONObject) throws JSONException;
}
