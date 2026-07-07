package com.vkontakte.android.data;

import com.vkontakte.android.Log;
import com.vkontakte.android.UserProfile;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class GameRequest {
    public static final int TYPE_INVITE = 1;
    public static final int TYPE_REQUEST = 2;
    public ApiApplication app;
    public String button;
    public List<From> from;
    public String name;
    private Object tag;
    public String text;
    public int type;
    public boolean unread;

    public Object getTag() {
        return this.tag;
    }

    public void setTag(Object tag) {
        this.tag = tag;
    }

    public GameRequest() {
    }

    public GameRequest(JSONObject o, HashMap<Integer, UserProfile> users, HashMap<Integer, ApiApplication> apps) {
        try {
            this.app = apps.get(Integer.valueOf(o.getInt("app_id")));
            this.text = o.getString("text");
            String tp = o.getString("type");
            if ("request".equals(tp)) {
                this.type = 2;
            } else if ("invite".equals(tp)) {
                this.type = 1;
            }
            JSONArray froms = o.optJSONArray("from");
            if (froms != null) {
                this.from = new ArrayList(froms.length());
                for (int i = 0; i < froms.length(); i++) {
                    this.from.add(new From(froms.getJSONObject(i), users));
                }
            }
            this.name = o.optString("name");
            this.unread = o.optInt("unread") == 1;
            this.button = o.optString("button", null);
        } catch (Exception x) {
            Log.w("vk", x);
        }
    }

    public static class From {
        public long date;
        public UserProfile from;
        public int from_id;
        public int id;
        public String key;

        public From(JSONObject source, HashMap<Integer, UserProfile> users) {
            this.id = source.optInt("id");
            this.from_id = source.optInt("from_id");
            this.date = source.optLong("date");
            this.key = source.optString("key");
            this.from = users.get(Integer.valueOf(this.from_id));
        }
    }
}
