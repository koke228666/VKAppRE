package com.vkontakte.android;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Environment;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.widget.DatePicker;
import android.widget.Toast;
import com.google.android.gms.gcm.GoogleCloudMessaging;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.cache.AddMessageAction;
import com.vkontakte.android.cache.Cache;
import com.vkontakte.android.cache.MessagesAction;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Date;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class DebugPrefsActivity extends PreferenceActivity {
    @Override // android.preference.PreferenceActivity, android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        addPreferencesFromResource(R.xml.preferences_debug);
        findPreference("terminate").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.DebugPrefsActivity.1
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                System.exit(0);
                return true;
            }
        });
        Preference pref = findPreference("logToFile");
        if (Log.logFile != null) {
            pref.setEnabled(false);
            pref.setSummary("Уже включено");
        } else {
            pref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.DebugPrefsActivity.2
                @Override // android.preference.Preference.OnPreferenceClickListener
                public boolean onPreferenceClick(Preference pref2) {
                    Log.logFile = new File(Environment.getExternalStorageDirectory(), "VK.log");
                    Toast.makeText(DebugPrefsActivity.this, String.format("Отладочная информация записывается в файл \"%s\"", Log.logFile.getAbsolutePath()), 1).show();
                    pref2.setEnabled(false);
                    pref2.setSummary("Уже включено");
                    return true;
                }
            });
        }
        findPreference("bdayTest").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.DebugPrefsActivity.3
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                Date date = new Date();
                DatePickerDialog dpd = new DatePickerDialog(DebugPrefsActivity.this, new DatePickerDialog.OnDateSetListener() { // from class: com.vkontakte.android.DebugPrefsActivity.3.1
                    @Override // android.app.DatePickerDialog.OnDateSetListener
                    public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                        Date date2 = new Date(0L);
                        date2.setDate(dayOfMonth);
                        date2.setMonth(monthOfYear);
                        date2.setYear(year - 1900);
                        Intent intent = new Intent(DebugPrefsActivity.this, (Class<?>) BirthdayBroadcastReceiver.class);
                        intent.putExtra("force", true);
                        intent.putExtra("date", date2.getTime());
                        DebugPrefsActivity.this.sendBroadcast(intent);
                    }
                }, date.getYear() + 1900, date.getMonth(), date.getDate());
                dpd.show();
                return true;
            }
        });
        findPreference("validationTest").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.DebugPrefsActivity.4
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                new APIRequest("account.testValidation").setCallback(new Callback<JSONObject>() { // from class: com.vkontakte.android.DebugPrefsActivity.4.1
                    @Override // com.vkontakte.android.api.Callback
                    public void success(JSONObject j) {
                        Toast.makeText(DebugPrefsActivity.this, j.toString(), 1).show();
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse error) {
                        Toast.makeText(DebugPrefsActivity.this, error.toString(), 1).show();
                    }
                }).wrapProgress(DebugPrefsActivity.this).exec(DebugPrefsActivity.this);
                return true;
            }
        });
        findPreference("copyDatabases").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.DebugPrefsActivity.5
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                DebugPrefsActivity.this.copyDatabases();
                return true;
            }
        });
        findPreference("downloadMessages").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.DebugPrefsActivity.6
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                DebugPrefsActivity.this.downloadMessages();
                return true;
            }
        });
        findPreference("clearTrustedHash").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.DebugPrefsActivity.7
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                DebugPrefsActivity.this.getSharedPreferences("2fa", 0).edit().clear().commit();
                return true;
            }
        });
        findPreference("reRegisterGCM").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.DebugPrefsActivity.8
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                boolean res = C2DM.stop();
                Toast.makeText(DebugPrefsActivity.this, res ? "Регистрация GCM отменена" : "GCM и так не зарегистрирован", 0).show();
                VKApplication.context.getSharedPreferences(GoogleCloudMessaging.MESSAGE_TYPE_MESSAGE, 0).edit().clear().commit();
                DebugPrefsActivity.this.getListView().postDelayed(new Runnable() { // from class: com.vkontakte.android.DebugPrefsActivity.8.1
                    @Override // java.lang.Runnable
                    public void run() {
                        C2DM.start();
                        Toast.makeText(DebugPrefsActivity.this, "Регистрация GCM обновлена.", 0).show();
                    }
                }, 1000L);
                return true;
            }
        });
        Preference pref2 = findPreference("invis");
        if (!getSharedPreferences(null, 0).getBoolean("sinv", false)) {
            getPreferenceScreen().removePreference(pref2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void copyDatabases() {
        String report = "";
        try {
            File dbDir = new File(getDatabasePath("qwe").getParent());
            File outDir = new File(Environment.getExternalStorageDirectory(), ".vkontakte/cache_debug");
            if (!outDir.exists()) {
                outDir.mkdirs();
            }
            File[] list = dbDir.listFiles();
            for (File f : list) {
                if (f.getName().endsWith(".db")) {
                    File outFile = new File(outDir, f.getName());
                    outFile.createNewFile();
                    FileOutputStream out = new FileOutputStream(outFile);
                    FileInputStream in = new FileInputStream(f);
                    int count = 0;
                    byte[] buf = new byte[10240];
                    while (true) {
                        int read = in.read(buf);
                        if (read <= 0) {
                            break;
                        }
                        count += read;
                        out.write(buf, 0, read);
                    }
                    out.close();
                    in.close();
                    report = report + f.getAbsolutePath() + " -> " + outFile.getAbsolutePath() + " [" + Global.langFileSize(count, getResources()) + "]\n";
                }
            }
        } catch (Exception x) {
            report = report + x.getLocalizedMessage();
        }
        new AlertDialog.Builder(this).setMessage(report).setPositiveButton("ok", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void downloadMessages() {
        ProgressDialog dlg = new ProgressDialog(this);
        dlg.setIndeterminate(false);
        dlg.setProgressStyle(1);
        dlg.setProgress(0);
        dlg.setMessage("Скачиваем историю сообщений...");
        dlg.show();
        new Thread(new AnonymousClass9(dlg)).start();
    }

    /* JADX INFO: renamed from: com.vkontakte.android.DebugPrefsActivity$9, reason: invalid class name */
    class AnonymousClass9 implements Runnable {
        final /* synthetic */ ProgressDialog val$dlg;

        AnonymousClass9(ProgressDialog progressDialog) {
            this.val$dlg = progressDialog;
        }

        @Override // java.lang.Runnable
        public void run() {
            for (int out = 0; out < 2; out++) {
                final boolean[] ended = {false};
                final int[] offset = {0};
                final int[] total = {0};
                while (!ended[0]) {
                    new APIRequest("messages.get").param("offset", offset[0]).param("count", 200).param("photo_sizes", 1).param("out", out).setCallback(new Callback<JSONObject>() { // from class: com.vkontakte.android.DebugPrefsActivity.9.1
                        @Override // com.vkontakte.android.api.Callback
                        public void success(JSONObject o) {
                            try {
                                JSONObject o2 = o.getJSONObject("response");
                                total[0] = o2.getInt("count");
                                JSONArray a = o2.getJSONArray("items");
                                ended[0] = a.length() == 0;
                                int[] iArr = offset;
                                iArr[0] = iArr[0] + a.length();
                                ArrayList<MessagesAction> acts = new ArrayList<>();
                                for (int i = 0; i < a.length(); i++) {
                                    Message msg = new Message(a.getJSONObject(i));
                                    acts.add(new AddMessageAction(msg));
                                }
                                Cache.applyMessagesActions(acts);
                                DebugPrefsActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.DebugPrefsActivity.9.1.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        AnonymousClass9.this.val$dlg.setMax(total[0]);
                                        AnonymousClass9.this.val$dlg.setProgress(offset[0]);
                                    }
                                });
                            } catch (Exception x) {
                                Log.w("vk", x);
                                ended[0] = true;
                            }
                        }

                        @Override // com.vkontakte.android.api.Callback
                        public void fail(APIRequest.ErrorResponse error) {
                            Log.w("vk", "error " + error);
                            try {
                                Thread.sleep(200L);
                            } catch (Exception e) {
                            }
                        }
                    }).execSync();
                }
            }
            DebugPrefsActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.DebugPrefsActivity.9.2
                @Override // java.lang.Runnable
                public void run() {
                    AnonymousClass9.this.val$dlg.dismiss();
                }
            });
        }
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        AppStateTracker.onActivityResumed(this);
    }

    @Override // android.app.Activity
    public void onPause() {
        super.onPause();
        AppStateTracker.onActivityPaused();
    }
}
