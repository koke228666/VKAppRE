package com.vkontakte.android.api.messages;

import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class MessagesGetLastActivity extends APIRequest<MessagesGetLastActivity.Result> {

    public static class Result {
        public boolean f;
        public boolean mobile;
        public int online;
        public int time;
    }

    public MessagesGetLastActivity(int uid) {
        super("users.get");
        param("user_ids", uid);
        param("fields", "online,sex,last_seen");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            JSONObject o2 = o.getJSONArray("response").getJSONObject(0);
            int platform = o2.has("last_seen") ? o2.getJSONObject("last_seen").getInt("platform") : 0;
            Result result = new Result();
            result.time = o2.has("last_seen") ? o2.getJSONObject("last_seen").getInt("time") : 0;
            result.online = Global.getUserOnlineStatus(o2);
            result.f = o2.getInt("sex") == 1;
            result.mobile = platform == 1 || platform == 2 || platform == 3 || platform == 4 || platform == 5;
            return result;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
