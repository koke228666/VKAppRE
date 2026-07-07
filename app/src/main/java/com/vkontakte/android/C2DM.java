package com.vkontakte.android;

import com.google.android.gms.gcm.GoogleCloudMessaging;
import com.vkontakte.android.api.account.C2DMRegisterDevice;
import com.vkontakte.android.api.account.C2DMUnregisterDevice;

/* JADX INFO: loaded from: classes.dex */
public class C2DM {
    public static void start(final boolean check) {
        try {
            final int tokenVer = VKApplication.context.getSharedPreferences(GoogleCloudMessaging.MESSAGE_TYPE_MESSAGE, 0).getInt("version", 0);
            final int appVer = VKApplication.context.getPackageManager().getPackageInfo(VKApplication.context.getPackageName(), 0).versionCode;
            if (appVer != tokenVer) {
                new Thread(new Runnable() { // from class: com.vkontakte.android.C2DM.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            String token = VKApplication.context.getSharedPreferences(GoogleCloudMessaging.MESSAGE_TYPE_MESSAGE, 0).getString("reg", null);
                            boolean reg = false;
                            if (token == null || token.length() == 0 || appVer != tokenVer) {
                                GoogleCloudMessaging gcm = GoogleCloudMessaging.getInstance(VKApplication.context);
                                token = gcm.register("841415684880");
                                VKApplication.context.getSharedPreferences(GoogleCloudMessaging.MESSAGE_TYPE_MESSAGE, 0).edit().putString("reg", token).putInt("version", appVer).commit();
                                reg = true;
                            }
                            if (reg || !check) {
                                Log.d("vk", "GCM register ok, id=" + token);
                                new C2DMRegisterDevice(token).exec();
                            }
                        } catch (Exception x) {
                            C2DMReceiver.log("Registration error " + x);
                            Log.w("vk", "Error registering GCM", x);
                        }
                    }
                }).start();
            }
        } catch (Exception e) {
        }
    }

    public static void start() {
        start(false);
    }

    public static void checkForUpdate() {
        start(true);
    }

    public static boolean stop() {
        try {
            String token = VKApplication.context.getSharedPreferences(GoogleCloudMessaging.MESSAGE_TYPE_MESSAGE, 0).getString("reg", null);
            if (token == null) {
                return false;
            }
            new C2DMUnregisterDevice(token).exec();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
