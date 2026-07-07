package com.vkontakte.android;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.account.AccountValidateAction;

/* JADX INFO: loaded from: classes.dex */
public class ConfirmActionBroadcastReceiver extends BroadcastReceiver {
    public static final String ACTION_CONFIRM = "com.vkontatke.android.ACTION_CONFIRM_ACTION";
    public static final String ACTION_DECLINE = "com.vkontatke.android.ACTION_DECLINE_ACTION";
    public static final String ACTION_OPEN_BOX = "com.vkontatke.android.ACTION_CONFIRM_OPEN_BOX";
    public static final String ACTION_OPEN_NOTIFICATION = "com.vkontatke.android.ACTION_CONFIRM_OPEN_NOTIFICATION";

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        int nc = context.getSharedPreferences(null, 0).getInt("ncode", 0);
        if (intent.getIntExtra("ncode", 0) == nc) {
            if (ACTION_CONFIRM.equals(intent.getAction())) {
                sendRequest(true, intent.getStringExtra("hash"), 0);
                if (intent.hasExtra("notification_id")) {
                    ((NotificationManager) context.getSystemService("notification")).cancel(intent.getIntExtra("notification_id", 0));
                    return;
                }
                return;
            }
            if (ACTION_DECLINE.equals(intent.getAction())) {
                sendRequest(false, intent.getStringExtra("hash"), 0);
                if (intent.hasExtra("notification_id")) {
                    ((NotificationManager) context.getSystemService("notification")).cancel(intent.getIntExtra("notification_id", 0));
                    return;
                }
                return;
            }
            if (ACTION_OPEN_BOX.equals(intent.getAction())) {
                Intent i = new Intent(context, (Class<?>) ConfirmActionActivity.class);
                i.addFlags(1484783616);
                i.putExtra("confirm_text", intent.getStringExtra("confirm_text"));
                i.putExtra("hash", intent.getStringExtra("hash"));
                i.putExtra("notification_id", intent.getIntExtra("notification_id", 0));
                context.startActivity(i);
                return;
            }
            if (ACTION_OPEN_NOTIFICATION.equals(intent.getAction())) {
                Intent i2 = new Intent(context, (Class<?>) NotificationActivity.class);
                i2.addFlags(1484783616);
                i2.putExtra(LongPollService.EXTRA_MESSAGE, intent.getStringExtra("text"));
                i2.putExtra("title", intent.getStringExtra("title"));
                i2.putExtra("button", intent.getStringExtra("button"));
                context.startActivity(i2);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendRequest(final boolean confirm, final String hash, final int retry) {
        new AccountValidateAction(hash, confirm).setCallback(new ResultlessCallback((Context) null) { // from class: com.vkontakte.android.ConfirmActionBroadcastReceiver.1
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                if ((error.code < 0 || error.code == 10) && retry < 5) {
                    try {
                        Thread.sleep(500L);
                    } catch (Exception e) {
                    }
                    ConfirmActionBroadcastReceiver.this.sendRequest(confirm, hash, retry + 1);
                }
            }
        }).exec();
    }
}
