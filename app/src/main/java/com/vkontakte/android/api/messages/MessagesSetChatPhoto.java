package com.vkontakte.android.api.messages;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class MessagesSetChatPhoto extends ResultlessAPIRequest {
    public MessagesSetChatPhoto(int chatID, String file) {
        super("messages.setChatPhoto");
        param("chat_id", chatID);
        param("file", file);
    }
}
