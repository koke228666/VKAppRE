package com.vkontakte.android.api.adsint;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class AdsintHideAd extends ResultlessAPIRequest {
    public AdsintHideAd(String data) {
        super("adsint.hideAd");
        param("ad_data", data);
    }
}
