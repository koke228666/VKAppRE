package com.vkontakte.android.api.account;

import com.facebook.AppEventsConstants;
import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class AccountSetSilenceMode extends ResultlessAPIRequest {
    public AccountSetSilenceMode(int peer, int time, boolean mute) {
        super("account.setSilenceMode");
        param("time", (time == Integer.MAX_VALUE ? -1 : time) + "");
        param("sound", mute ? AppEventsConstants.EVENT_PARAM_VALUE_NO : AppEventsConstants.EVENT_PARAM_VALUE_YES);
        param("user_id", peer);
    }
}
