package com.vkontakte.android.photopicker.core;

import android.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class Logger {
    public static final boolean OPENGL_LOG_ENABLED = true;

    private Logger() {
    }

    public static void d(Object tag, Object msg) {
        Log.d(tag.toString(), msg.toString());
    }

    public static void d(Object tag, Object msg, Throwable tr) {
        Log.d(tag.toString(), msg.toString(), tr);
    }

    public static void v(Object tag, Object msg) {
        Log.v(tag.toString(), msg.toString());
    }

    public static void v(Object tag, Object msg, Throwable tr) {
        Log.v(tag.toString(), msg.toString(), tr);
    }

    public static void i(Object tag, Object msg) {
        Log.i(tag.toString(), msg.toString());
    }

    public static void i(Object tag, Object msg, Throwable tr) {
        Log.i(tag.toString(), msg.toString(), tr);
    }

    public static void w(Object tag, Object msg) {
        Log.w(tag.toString(), msg.toString());
    }

    public static void w(Object tag, Object msg, Throwable tr) {
        Log.w(tag.toString(), msg.toString(), tr);
    }

    public static void e(Object tag, Object msg) {
        Log.e(tag.toString(), msg.toString());
    }

    public static void e(Object tag, Object msg, Throwable tr) {
        Log.e(tag.toString(), msg.toString(), tr);
    }
}
