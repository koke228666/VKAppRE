package com.vkontakte.android;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.preference.DialogPreference;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceManager;
import android.view.MenuItem;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.cache.AudioCache;
import com.vkontakte.android.data.Messages;

/* JADX INFO: loaded from: classes.dex */
public class SettingsAdvancedActivity extends PreferenceActivity {
    private String initialCacheLocation;

    @Override // android.preference.PreferenceActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        Preference pref;
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(getBaseContext());
        this.initialCacheLocation = prefs.getString("imgCacheLocation", "internal");
        super.onCreate(savedInstanceState);
        addPreferencesFromResource(R.xml.preferences_adv);
        getActionBar().setDisplayHomeAsUpEnabled(true);
        if (getResources().getConfiguration().keyboard != 2) {
            Preference pref2 = findPreference("sendByEnter");
            getPreferenceScreen().removePreference(pref2);
        }
        if (!Global.maybeTablet) {
            Preference pref3 = findPreference("forceTabletUI");
            getPreferenceScreen().removePreference(pref3);
        }
        Preference pref4 = findPreference("clearImageCache");
        pref4.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.SettingsAdvancedActivity.1
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                final ProgressDialog dlg = new ProgressDialog(SettingsAdvancedActivity.this);
                dlg.setMessage(SettingsAdvancedActivity.this.getResources().getString(R.string.loading));
                dlg.show();
                dlg.setCancelable(false);
                new Thread(new Runnable() { // from class: com.vkontakte.android.SettingsAdvancedActivity.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        ImageCache.clear();
                        SettingsAdvancedActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.SettingsAdvancedActivity.1.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                dlg.dismiss();
                            }
                        });
                    }
                }).start();
                return true;
            }
        });
        Preference pref5 = findPreference("clearMessagesCache");
        pref5.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.SettingsAdvancedActivity.2
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                final ProgressDialog dlg = new ProgressDialog(SettingsAdvancedActivity.this);
                dlg.setMessage(SettingsAdvancedActivity.this.getResources().getString(R.string.loading));
                dlg.show();
                dlg.setCancelable(false);
                new Thread(new Runnable() { // from class: com.vkontakte.android.SettingsAdvancedActivity.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        Messages.reset();
                        Messages.resetCache();
                        SettingsAdvancedActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.SettingsAdvancedActivity.2.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                dlg.dismiss();
                            }
                        });
                    }
                }).start();
                return true;
            }
        });
        Preference pref6 = findPreference("clearAudioCache");
        pref6.setOnPreferenceClickListener(new AnonymousClass3());
        if (Build.VERSION.SDK_INT < 21 && (pref = findPreference("fontSize")) != null) {
            pref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.SettingsAdvancedActivity.4
                @Override // android.preference.Preference.OnPreferenceClickListener
                public boolean onPreferenceClick(Preference preference) {
                    ((DialogPreference) preference).getDialog().getWindow().setBackgroundDrawableResource(R.drawable.transparent);
                    return false;
                }
            });
        }
        getListView().setVerticalFadingEdgeEnabled(false);
    }

    /* JADX INFO: renamed from: com.vkontakte.android.SettingsAdvancedActivity$3, reason: invalid class name */
    class AnonymousClass3 implements Preference.OnPreferenceClickListener {
        AnonymousClass3() {
        }

        @Override // android.preference.Preference.OnPreferenceClickListener
        public boolean onPreferenceClick(Preference preference) {
            new VKAlertDialog.Builder(SettingsAdvancedActivity.this).setTitle(R.string.confirm).setMessage(R.string.clear_audio_cache_confirm).setIcon(17301543).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.SettingsAdvancedActivity.3.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    final ProgressDialog dlg = new ProgressDialog(SettingsAdvancedActivity.this);
                    dlg.setMessage(SettingsAdvancedActivity.this.getResources().getString(R.string.loading));
                    dlg.show();
                    dlg.setCancelable(false);
                    new Thread(new Runnable() { // from class: com.vkontakte.android.SettingsAdvancedActivity.3.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            AudioCache.clear();
                            SettingsAdvancedActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.SettingsAdvancedActivity.3.1.1.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    dlg.dismiss();
                                }
                            });
                        }
                    }).start();
                }
            }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
            return true;
        }
    }

    @Override // android.preference.PreferenceActivity, android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() != 16908332) {
            return super.onOptionsItemSelected(item);
        }
        onBackPressed();
        return true;
    }
}
