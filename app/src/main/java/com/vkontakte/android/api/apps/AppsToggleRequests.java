package com.vkontakte.android.api.apps;

import com.facebook.AppEventsConstants;
import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class AppsToggleRequests extends ResultlessAPIRequest {
    public AppsToggleRequests(int id, boolean enable) {
        super("apps.toggleRequests");
        param("id", id);
        param("enabled", enable ? AppEventsConstants.EVENT_PARAM_VALUE_YES : AppEventsConstants.EVENT_PARAM_VALUE_NO);
    }
}
