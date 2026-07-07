package com.vkontakte.android.photopicker.photoview.log;

/* JADX INFO: loaded from: classes.dex */
public final class LogManager {
    private static Logger logger = new LoggerDefault();

    public static void setLogger(Logger newLogger) {
        logger = newLogger;
    }

    public static Logger getLogger() {
        return logger;
    }
}
