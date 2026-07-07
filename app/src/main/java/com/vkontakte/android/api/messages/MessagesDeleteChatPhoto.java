package com.vkontakte.android.api.messages;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class MessagesDeleteChatPhoto extends APIRequest<Integer> {
    public MessagesDeleteChatPhoto(int cid) {
        super("messages.deleteChatPhoto");
        param("chat_id", cid);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Integer parse(JSONObject o) {
        try {
            return Integer.valueOf(o.getJSONObject("response").getInt("message_id"));
        } catch (Exception e) {
            return null;
        }
    }
}
