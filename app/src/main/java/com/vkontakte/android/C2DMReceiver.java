package com.vkontakte.android;

import android.content.Context;
import android.content.Intent;
//import com.google.android.gcm.GCMBaseIntentService;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.account.C2DMRegisterDevice;
import com.vkontakte.android.api.account.C2DMUnregisterDevice;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Calendar;

/* JADX INFO: loaded from: classes.dex */
/*public class C2DMReceiver extends GCMBaseIntentService {
    public C2DMReceiver() {
        super("");
    }

    @Override // com.google.android.gcm.GCMBaseIntentService
    protected void onMessage(Context context, Intent _intent) {
    }

    @Override // com.google.android.gcm.GCMBaseIntentService
    public void onError(Context context, String errorId) {
        Log.e("vk", "GCM error! " + errorId);
        log("Error: " + errorId);
    }

    @Override // com.google.android.gcm.GCMBaseIntentService
    public void onRegistered(Context context, final String registrationId) {
        Log.i("vk", "GCM Registered!");
        VKApplication.context.getSharedPreferences(null, 0).edit().putString("c2dm_regID", registrationId).commit();
        new C2DMRegisterDevice(registrationId).setCallback(new ResultlessCallback((Context) null) { // from class: com.vkontakte.android.C2DMReceiver.1
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                VKApplication.context.getSharedPreferences(null, 0).edit().putString("need_update_gcm", registrationId).commit();
            }
        }).exec();
    }

    @Override // com.google.android.gcm.GCMBaseIntentService
    protected void onUnregistered(Context arg0, String s) {
        String oldToken;
        Log.i("vk", "GCM Unregistered!");
        log("Unregistered, s=" + s);
        if (VKApplication.context.getSharedPreferences(null, 0).contains(GiftCategoryFragment.Extra.User) && (oldToken = VKApplication.context.getSharedPreferences(null, 0).getString("c2dm_regID", null)) != null) {
            new C2DMUnregisterDevice(oldToken).exec();
        }
    }

    static void log(String l) {
        if (Global.uid == 1708231) {
            try {
                File f = new File("/sdcard/vkpush.log");
                FileOutputStream os = new FileOutputStream(f, true);
                Calendar c = Calendar.getInstance();
                os.write(String.format("[%02d:%02d, %02d-%02d-%d] %s\n", Integer.valueOf(c.get(11)), Integer.valueOf(c.get(12)), Integer.valueOf(c.get(5)), Integer.valueOf(c.get(2) + 1), Integer.valueOf(c.get(1)), l).getBytes("UTF-8"));
                os.close();
            } catch (Exception e) {
            }
        }
    }
}*/

public class C2DMReceiver {
    public C2DMReceiver() {
        //super("");
    }

    //@Override // com.google.android.gcm.GCMBaseIntentService
    protected void onMessage(Context context, Intent _intent) {

    }

    //@Override // com.google.android.gcm.GCMBaseIntentService
    public void onError(Context context, String errorId) {
        Log.e("vk", "GCM error! " + errorId);
        log("Error: " + errorId);
    }

    //@Override // com.google.android.gcm.GCMBaseIntentService
    public void onRegistered(Context context, final String registrationId) {
    }

    //@Override // com.google.android.gcm.GCMBaseIntentService
    protected void onUnregistered(Context arg0, String s) {

    }

    static void log(String l) {

    }
}