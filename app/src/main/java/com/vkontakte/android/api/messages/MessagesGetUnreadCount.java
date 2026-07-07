package com.vkontakte.android.api.messages;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class MessagesGetUnreadCount extends APIRequest<Integer> {
    public MessagesGetUnreadCount(int peer) {
        super("execute.getUnreadCount");
        param("peer", peer);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Integer parse(JSONObject o) {
        try {
            return Integer.valueOf(o.getInt("response"));
        } catch (Exception e) {
            return 0;
        }
    }
}
