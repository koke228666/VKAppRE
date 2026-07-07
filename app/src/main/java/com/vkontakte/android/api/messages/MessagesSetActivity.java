package com.vkontakte.android.api.messages;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class MessagesSetActivity extends ResultlessAPIRequest {
    public MessagesSetActivity(int peerID) {
        super("messages.setActivity");
        param("user_id", peerID);
        param("type", "typing");
    }
}
