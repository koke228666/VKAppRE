package com.vkontakte.android;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.os.Build;
import android.preference.PreferenceManager;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.webkit.WebView;
import java.io.File;
import java.lang.Thread;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.acra.ACRA;
import org.acra.ErrorReporter;
import org.acra.ReportField;
import org.acra.annotation.ReportsCrashes;

/* JADX INFO: loaded from: classes.dex */
@ReportsCrashes(customReportContent = {ReportField.APP_VERSION_NAME, ReportField.PHONE_MODEL, ReportField.BRAND, ReportField.PRODUCT, ReportField.ANDROID_VERSION, ReportField.CUSTOM_DATA, ReportField.STACK_TRACE, ReportField.APP_VERSION_CODE, ReportField.PACKAGE_NAME}, formKey = "", formUri = "http://188.93.18.154/android/report.php")
public class VKApplication extends Application {
    public static Context context;
    public static long deviceID = 0;
    public static final boolean hasLollipop;

    static {
        hasLollipop = Build.VERSION.SDK_INT >= 21;
    }

    @Override // android.app.Application
    public void onCreate() {
        try {
            ACRA.init(this);
        } catch (Exception e) {
            Log.e("vk", "OH SHIT, unable to init error reporting");
        }
        ErrorReporter.getInstance().checkReportsOnApplicationStart();
        final Thread.UncaughtExceptionHandler xHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() { // from class: com.vkontakte.android.VKApplication.1
            @Override // java.lang.Thread.UncaughtExceptionHandler
            public void uncaughtException(Thread thread, Throwable throwable) {
                if (throwable.getMessage() == null || !throwable.getMessage().contains("during runtime shutdown")) {
                    xHandler.uncaughtException(thread, throwable);
                }
            }
        });
        if (!getSharedPreferences(null, 0).contains("ncode")) {
            getSharedPreferences(null, 0).edit().putInt("ncode", new Random().nextInt()).commit();
        }
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
        if (prefs.contains("notifyTypes")) {
            List<String> ntypes = Arrays.asList(prefs.getString("notifyTypes", "").split(";"));
            prefs.edit().putBoolean("notificationsPrivateMessages", ntypes.contains("messages")).putBoolean("notificationsChatMessages", ntypes.contains("messages")).putBoolean("notificationsFriendRequests", ntypes.contains("friends")).putBoolean("notificationsReplies", ntypes.contains("replies")).putBoolean("notificationsMentions", ntypes.contains("mentions")).putBoolean("notificationsGames", ntypes.contains("games")).remove("notifyTypes").commit();
        }
        try {
            String aid = Settings.Secure.getString(getApplicationContext().getContentResolver(), "android_id");
            deviceID = Long.parseLong(aid, 16);
        } catch (Exception e2) {
        }
        if (Build.VERSION.SDK_INT >= 19) {
            try {
                ApplicationInfo applicationInfo = getApplicationInfo();
                int i = applicationInfo.flags & 2;
                applicationInfo.flags = i;
                if (i != 0) {
                    WebView.setWebContentsDebuggingEnabled(true);
                }
            } catch (Exception e3) {
            }
        }
        File thumbsDir = new File(getApplicationContext().getCacheDir(), "thumbs");
        if (!thumbsDir.exists()) {
            thumbsDir.mkdirs();
        }
        File[] thumbs = thumbsDir.listFiles();
        for (File file : thumbs) {
            file.delete();
        }
        if (context == null) {
            context = getApplicationContext();
            getApplicationContext().getSharedPreferences(null, 0);
            Global.isTablet = (getResources().getConfiguration().screenLayout & 15) == 4;
            if (!Global.isTablet) {
                DisplayMetrics dm = getResources().getDisplayMetrics();
                Global.maybeTablet = (getResources().getConfiguration().screenLayout & 15) == 3 || (dm.density < 1.25f && Math.max(dm.heightPixels, dm.widthPixels) > 640);
                SharedPreferences prefs2 = PreferenceManager.getDefaultSharedPreferences(this);
                Log.i("vk", "MT " + Global.maybeTablet + " pref " + prefs2.getBoolean("forceTabletUI", false));
                if (Global.maybeTablet && prefs2.getBoolean("forceTabletUI", false)) {
                    Global.isTablet = true;
                }
            }
            if (Global.isTablet && Build.VERSION.SDK_INT < 11) {
                Global.isTablet = false;
            }
            Global.displayDensity = getResources().getDisplayMetrics().density;
        }
        super.onCreate();
    }
}
