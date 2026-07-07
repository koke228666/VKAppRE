package com.vkontakte.android.api;

import com.vkontakte.android.Global;
import com.vkontakte.android.Indexable;
import com.vkontakte.android.Log;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class Group implements Indexable {
    public static final int ADMIN_LEVEL_ADMIN = 3;
    public static final int ADMIN_LEVEL_EDITOR = 2;
    public static final int ADMIN_LEVEL_MODERATOR = 1;
    public static final int ADMIN_LEVEL_NONE = 0;
    public static final int TYPE_EVENT = 1;
    public static final int TYPE_GROUP = 0;
    public static final int TYPE_PUBLIC = 2;
    public int adminLevel;
    public int id;
    public boolean isAdmin;
    public int isClosed;
    public String name;
    public String photo;
    public int startTime;
    public int type;

    public Group() {
    }

    public Group(JSONObject gr) {
        try {
            this.id = gr.getInt("id");
            this.name = gr.getString("name");
            this.isAdmin = gr.optInt("is_admin", 0) > 0;
            this.adminLevel = gr.optInt("admin_level");
            this.isClosed = gr.getInt("is_closed");
            this.photo = gr.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
            this.type = 0;
            this.startTime = gr.optInt("start_date");
            this.adminLevel = gr.optInt("admin_level");
            if ("event".equals(gr.optString("type"))) {
                this.type = 1;
            }
            if ("page".equals(gr.optString("type"))) {
                this.type = 2;
            }
        } catch (Exception x) {
            Log.w("vk", "Error parsing group", x);
        }
    }

    @Override // com.vkontakte.android.Indexable
    public char[] getIndexChars() {
        String[] words = this.name.split(" ");
        char[] result = new char[words.length];
        for (int i = 0; i < words.length; i++) {
            if (words[i].length() != 0) {
                result[i] = Character.toLowerCase(words[i].charAt(0));
            }
        }
        return result;
    }

    @Override // com.vkontakte.android.Indexable
    public boolean matches(String q) {
        return this.name.toLowerCase().indexOf(q) > -1;
    }
}
