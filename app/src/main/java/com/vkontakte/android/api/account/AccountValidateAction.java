package com.vkontakte.android.api.account;

import com.facebook.AppEventsConstants;
import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class AccountValidateAction extends ResultlessAPIRequest {
    public AccountValidateAction(String hash, boolean confirm) {
        super("account.validateAction");
        param("confirm", confirm ? AppEventsConstants.EVENT_PARAM_VALUE_YES : AppEventsConstants.EVENT_PARAM_VALUE_NO);
        param("hash", hash);
    }
}
