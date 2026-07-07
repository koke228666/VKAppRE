package com.vkontakte.android.data;

import com.vkontakte.android.Log;
import com.vkontakte.android.UserProfile;
import java.util.HashMap;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class GameFeedEntry {
    public static final int TYPE_INSTALL = 1;
    public static final int TYPE_LEVEL = 2;
    public ApiApplication app;
    public int level;
    private Object mTag;
    public String text_format;
    public JSONObject text_parameters;
    public int type;
    public UserProfile user;

    public Object getTag() {
        return this.mTag;
    }

    public void setTag(Object mTag) {
        this.mTag = mTag;
    }

    public GameFeedEntry() {
    }

    public GameFeedEntry(JSONObject o, HashMap<Integer, UserProfile> users, HashMap<Integer, ApiApplication> apps) {
        try {
            String tp = o.getString("type");
            if ("level".equals(tp)) {
                this.type = 2;
                this.level = o.getInt("level");
            } else if ("install".equals(tp)) {
                this.type = 1;
            }
            this.user = users.get(Integer.valueOf(o.getInt("user_id")));
            this.app = apps.get(Integer.valueOf(o.getInt("app_id")));
            this.text_format = o.optString("text_format");
            this.text_parameters = o.optJSONObject("text_parameters");
        } catch (Exception x) {
            Log.w("vk", x);
        }
    }
}
