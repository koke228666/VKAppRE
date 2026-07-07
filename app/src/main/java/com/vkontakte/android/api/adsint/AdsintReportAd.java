package com.vkontakte.android.api.adsint;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class AdsintReportAd extends ResultlessAPIRequest {
    public AdsintReportAd(String data, String reason) {
        super("adsint.reportAd");
        param("ad_data", data);
        param("reason", reason);
    }
}
