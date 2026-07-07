package com.vkontakte.android.api.messages;

import android.text.TextUtils;
import com.vkontakte.android.api.ResultlessAPIRequest;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class MessagesMarkAsRead extends ResultlessAPIRequest {
    public MessagesMarkAsRead(List<Integer> mids) {
        super("messages.markAsRead");
        param("message_ids", TextUtils.join(",", mids));
    }
}
