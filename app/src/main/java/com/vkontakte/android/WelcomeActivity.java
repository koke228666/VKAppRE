package com.vkontakte.android;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.support.v4.view.ViewCompat;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.RadioButton;
import android.widget.TextView;
import com.vkontakte.android.VKAlertDialog;

/* JADX INFO: loaded from: classes.dex */
public class WelcomeActivity extends Activity {
    private View alertView;
    int currentSyncOption;
    private boolean hqPhotos;
    boolean syncAll;
    boolean syncEnabled;
    boolean syncSettingsMode = false;

    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        overridePendingTransition(0, 0);
        getWindow().setBackgroundDrawableResource(R.drawable.transparent);
        setContentView(new View(this));
        this.alertView = View.inflate(this, R.layout.welcome, null);
        SharedPreferences prefs = getApplicationContext().getSharedPreferences(null, 0);
        this.syncAll = prefs.getBoolean("sync_all", false);
        this.hqPhotos = prefs.getBoolean("sync_hq_photos", false);
        this.syncEnabled = false;
        AccountManager am = AccountManager.get(VKApplication.context);
        Account[] accounts = am.getAccountsByType(Auth.ACCOUNT_TYPE);
        if (accounts.length == 0) {
            Account account = new Account(VKApplication.context.getSharedPreferences(null, 0).getString("username", ""), Auth.ACCOUNT_TYPE);
            am.addAccountExplicitly(account, null, null);
            accounts = new Account[]{account};
        }
        this.syncEnabled = ContentResolver.getSyncAutomatically(accounts[0], "com.android.contacts");
        ((RadioButton) this.alertView.findViewById(R.id.welcome_sync_opt1)).setChecked(this.syncAll && this.syncEnabled);
        ((RadioButton) this.alertView.findViewById(R.id.welcome_sync_opt2)).setChecked(!this.syncAll && this.syncEnabled);
        ((RadioButton) this.alertView.findViewById(R.id.welcome_sync_opt3)).setChecked((this.syncAll || this.syncEnabled) ? false : true);
        ((CheckBox) this.alertView.findViewById(R.id.sync_big_pictures)).setChecked(this.hqPhotos);
        this.currentSyncOption = Auth.getCurrentSyncOption(this);
        this.alertView.findViewById(R.id.welcome_sync1).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.WelcomeActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                WelcomeActivity.this.setSyncOption(0);
            }
        });
        this.alertView.findViewById(R.id.welcome_sync2).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.WelcomeActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                WelcomeActivity.this.setSyncOption(1);
            }
        });
        this.alertView.findViewById(R.id.welcome_sync3).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.WelcomeActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                WelcomeActivity.this.setSyncOption(2);
            }
        });
        ((CheckBox) this.alertView.findViewById(R.id.sync_big_pictures)).setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.vkontakte.android.WelcomeActivity.4
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean b2) {
                WelcomeActivity.this.hqPhotos = b2;
            }
        });
        if (Build.VERSION.SDK_INT < 11) {
            setTextColor(this.alertView);
        }
        new VKAlertDialog.Builder(this).setTitle(R.string.sett_sync).setView(this.alertView).setPositiveButton(R.string.save, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.WelcomeActivity.7
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                WelcomeActivity.this.saveSyncSettings();
                Intent intent = new Intent();
                intent.putExtra("option", WelcomeActivity.this.currentSyncOption);
                WelcomeActivity.this.setResult(-1, intent);
                WelcomeActivity.this.finish();
            }
        }).setNegativeButton(R.string.close, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.WelcomeActivity.6
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                WelcomeActivity.this.finish();
            }
        }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.WelcomeActivity.5
            @Override // android.content.DialogInterface.OnCancelListener
            public void onCancel(DialogInterface dialog) {
                WelcomeActivity.this.finish();
            }
        }).show();
    }

    private void setTextColor(View v) {
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                setTextColor(g.getChildAt(i));
            }
        }
        if (v instanceof TextView) {
            TextView t = (TextView) v;
            t.setTextColor(t.getCurrentTextColor() | ViewCompat.MEASURED_SIZE_MASK);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveSyncSettings() {
        try {
            AccountManager am = AccountManager.get(VKApplication.context);
            Account[] accounts = am.getAccountsByType(Auth.ACCOUNT_TYPE);
            if (accounts.length == 0) {
                Account account = new Account(VKApplication.context.getSharedPreferences(null, 0).getString("username", ""), Auth.ACCOUNT_TYPE);
                am.addAccountExplicitly(account, null, null);
                accounts = new Account[]{account};
            }
            ContentResolver.setSyncAutomatically(accounts[0], "com.android.contacts", this.syncEnabled);
            SharedPreferences prefs = getApplicationContext().getSharedPreferences(null, 0);
            prefs.edit().putBoolean("sync_all", this.syncAll).putBoolean("sync_hq_photos", this.hqPhotos).commit();
        } catch (Exception x) {
            Log.w("vk", x);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setSyncOption(int o) {
        this.currentSyncOption = o;
        ((RadioButton) this.alertView.findViewById(R.id.welcome_sync_opt1)).setChecked(o == 0);
        ((RadioButton) this.alertView.findViewById(R.id.welcome_sync_opt2)).setChecked(o == 1);
        ((RadioButton) this.alertView.findViewById(R.id.welcome_sync_opt3)).setChecked(o == 2);
        switch (o) {
            case 0:
                this.syncAll = true;
                this.syncEnabled = true;
                break;
            case 1:
                this.syncAll = false;
                this.syncEnabled = true;
                break;
            case 2:
                this.syncEnabled = false;
                this.syncAll = false;
                break;
        }
        this.alertView.findViewById(R.id.sync_big_pictures).setEnabled(this.syncEnabled);
    }
}
