package com.vkontakte.android;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Html;
import com.vkontakte.android.VKAlertDialog;

/* JADX INFO: loaded from: classes.dex */
public class NotificationActivity extends Activity {
    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        Intent intent = getIntent();
        AlertDialog.Builder alert = new VKAlertDialog.Builder(this).setTitle(intent.hasExtra("title") ? intent.getStringExtra("title") : getResources().getString(R.string.notification)).setMessage(Html.fromHtml(intent.getStringExtra(LongPollService.EXTRA_MESSAGE))).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.NotificationActivity.1
            @Override // android.content.DialogInterface.OnCancelListener
            public void onCancel(DialogInterface dialog) {
                NotificationActivity.this.canceled();
                NotificationActivity.this.finish();
            }
        });
        if (intent.hasExtra("link")) {
            alert.setPositiveButton(R.string.view, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.NotificationActivity.3
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    Intent intent2 = new Intent("android.intent.action.VIEW", Uri.parse(NotificationActivity.this.getIntent().getStringExtra("link")));
                    NotificationActivity.this.startActivity(intent2);
                    NotificationActivity.this.opened();
                    NotificationActivity.this.finish();
                }
            }).setNegativeButton(R.string.close, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.NotificationActivity.2
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    NotificationActivity.this.canceled();
                    NotificationActivity.this.finish();
                }
            });
        } else {
            alert.setPositiveButton(intent.hasExtra("button") ? intent.getStringExtra("button") : getString(R.string.close), new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.NotificationActivity.4
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    NotificationActivity.this.opened();
                    NotificationActivity.this.finish();
                }
            });
        }
        alert.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void opened() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void canceled() {
    }
}
