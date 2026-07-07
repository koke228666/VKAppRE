package com.vkontakte.android.data;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class VKList<T> extends ArrayList<T> {
    private int total;

    public VKList() {
    }

    public VKList(JSONObject obj, Class<T> cls) throws JSONException {
        this(obj, new ReflectionParser(cls));
    }

    public VKList(JSONObject obj, Parser<T> parser) throws JSONException {
        this.total = obj.getInt("count");
        JSONArray items = obj.getJSONArray("items");
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.getJSONObject(i);
            T t = parser.parse(item);
            if (t != null) {
                add(t);
            }
        }
    }

    public int total() {
        return this.total;
    }

    public void setTotal(int t) {
        this.total = t;
    }

    private static class ReflectionParser<T> extends Parser<T> {
        private Constructor<T> jsonConstructor;

        public ReflectionParser(Class<T> cls) {
            try {
                this.jsonConstructor = cls.getConstructor(JSONObject.class);
            } catch (NoSuchMethodException x) {
                throw new RuntimeException("Parameter class should have constructor accepting JSONObject", x);
            }
        }

        @Override // com.vkontakte.android.data.Parser
        public T parse(JSONObject o) throws JSONException {
            try {
                return this.jsonConstructor.newInstance(o);
            } catch (IllegalAccessException | InstantiationException | InvocationTargetException x) {
                throw new RuntimeException("Error instantiating item using constructor " + this.jsonConstructor, x);
            }
        }
    }
}
