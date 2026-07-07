package com.vkontakte.android.api;

/* JADX INFO: loaded from: classes.dex */
public class APIException extends RuntimeException {
    public int code;
    public String descr;

    public APIException(int code, String descr) {
        super("#" + code + ": " + descr);
        this.code = 0;
        this.code = code;
        this.descr = descr;
    }
}
