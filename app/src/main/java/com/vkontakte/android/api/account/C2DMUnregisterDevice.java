package com.vkontakte.android.api.account;

import com.facebook.internal.ServerProtocol;
import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class C2DMUnregisterDevice extends ResultlessAPIRequest {
    public C2DMUnregisterDevice(String token) {
        super("account.unregisterDevice");
        param(ServerProtocol.DIALOG_RESPONSE_TYPE_TOKEN, token);
    }
}
