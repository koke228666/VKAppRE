package com.vkontakte.android.api.messages;

import com.vkontakte.android.Log;
import com.vkontakte.android.Message;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.APIUtils;
import com.vkontakte.android.data.Parser;
import com.vkontakte.android.data.VKList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Vector;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class MessagesGetHistory extends APIRequest {

    public static class Result {
        public VKList<Message> msgs;
        public int offset;
        public int unread;
    }

    public MessagesGetHistory(int uid, int offset, int count, int msgID) {
        super("messages.getHistory");
        param("user_id", uid).param("offset", offset).param("count", count).param("photo_sizes", 1);
        param("fields", "first_name,last_name,photo_100,photo_50");
        if (msgID > 0 && offset <= 0) {
            param("start_message_id", msgID);
        }
    }

    @Override // com.vkontakte.android.api.APIRequest
    public Object parse(JSONObject jSONObject) {
        Object obj;
        try {
            if (APIUtils.unwrapArray(jSONObject, "response").array == null && this.callback != null) {
                obj = new Object[]{0, new Vector()};
            } else {
                VKList<Message> vKList = new VKList<>(jSONObject.getJSONObject("response"), new Parser<Message>() { // from class: com.vkontakte.android.api.messages.MessagesGetHistory.1
                    /* JADX WARN: Can't rename method to resolve collision */
                    @Override // com.vkontakte.android.data.Parser
                    public Message parse(JSONObject jm) throws JSONException {
                        return new Message(jm, new HashMap(), new HashMap());
                    }
                });
                Collections.reverse(vKList);
                Result result = new Result();
                result.msgs = vKList;
                result.offset = jSONObject.getJSONObject("response").optInt("skipped");
                result.unread = jSONObject.getJSONObject("response").optInt("unread");
                obj = result;
            }
            return obj;
        } catch (Exception e) {
            Log.w("vk", e);
            return null;
        }
    }
}
