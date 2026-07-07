package com.vkontakte.android.api.messages;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class MessagesDeleteDialog extends ResultlessAPIRequest {
    public MessagesDeleteDialog(int peer) {
        super("messages.deleteDialog");
        param("user_id", peer);
    }
}
