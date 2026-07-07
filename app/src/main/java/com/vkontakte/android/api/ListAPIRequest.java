package com.vkontakte.android.api;

import com.vkontakte.android.Log;
import com.vkontakte.android.data.Parser;
import com.vkontakte.android.data.VKList;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class ListAPIRequest<I> extends APIRequest<VKList<I>> {
    private Class<I> itemType;
    private Parser<I> parser;

    public ListAPIRequest(String method, Parser<I> parser) {
        super(method);
        this.parser = parser;
    }

    public ListAPIRequest(String method, Class<I> itemType) {
        super(method);
        this.itemType = itemType;
    }

    public ListAPIRequest(String method) {
        super(method);
    }

    protected void setParser(Parser<I> p) {
        this.itemType = null;
        this.parser = p;
    }

    @Override // com.vkontakte.android.api.APIRequest
    public VKList<I> parse(JSONObject r) throws JSONException {
        try {
            if (this.itemType != null) {
                return new VKList<>(getArrayObject(r), this.itemType);
            }
            if (this.parser != null) {
                return new VKList<>(getArrayObject(r), this.parser);
            }
            throw new IllegalStateException("Can't parse because there's no parser");
        } catch (Exception x) {
            Log.w("vk", "Error parsing response", x);
            return null;
        }
    }

    protected JSONObject getArrayObject(JSONObject r) throws JSONException {
        return r.getJSONObject("response");
    }
}
