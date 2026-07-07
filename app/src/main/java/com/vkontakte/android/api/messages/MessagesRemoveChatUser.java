package com.vkontakte.android.api.messages;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class MessagesRemoveChatUser extends ResultlessAPIRequest {
    public MessagesRemoveChatUser(int chatID, int userID) {
        super("messages.removeChatUser");
        param("chat_id", chatID).param("user_id", userID);
    }
}
