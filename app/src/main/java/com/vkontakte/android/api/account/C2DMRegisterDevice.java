package com.vkontakte.android.api.account;

import android.os.Build;
import android.provider.Settings;
import com.facebook.internal.ServerProtocol;
import com.google.android.gms.gcm.GoogleCloudMessaging;
import com.vkontakte.android.Global;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class C2DMRegisterDevice extends ResultlessAPIRequest {
    public C2DMRegisterDevice(String token) {
        super("account.registerDevice");
        param(ServerProtocol.DIALOG_RESPONSE_TYPE_TOKEN, token);
        param("system_version", Build.VERSION.RELEASE);
        String vendor = Build.MANUFACTURER;
        boolean allLower = true;
        for (int i = 0; i < vendor.length(); i++) {
            if (Character.isUpperCase(vendor.charAt(i))) {
                allLower = false;
            }
        }
        vendor = allLower ? vendor.substring(0, 1).toUpperCase() + vendor.substring(1) : vendor;
        String deviceID = Settings.Secure.getString(VKApplication.context.getContentResolver(), "android_id");
        param("device_model", vendor + " " + Build.MODEL);
        param("type", 4);
        param(GoogleCloudMessaging.MESSAGE_TYPE_MESSAGE, 1);
        param("subscribe", "msg,friend,call,reply,mention,group,sdk,like");
        param("device_id", deviceID);
        try {
            param("app_version", VKApplication.context.getPackageManager().getPackageInfo(VKApplication.context.getPackageName(), 0).versionCode);
        } catch (Exception e) {
        }
        if (VKApplication.context.getSharedPreferences(null, 0).contains("device_token" + Global.uid)) {
            String deviceToken = VKApplication.context.getSharedPreferences(null, 0).getString("device_token" + Global.uid, "");
            String sig = token + deviceToken + deviceID + Global.uid;
            param("token_sig", APIRequest.md5(sig));
        }
    }
}
