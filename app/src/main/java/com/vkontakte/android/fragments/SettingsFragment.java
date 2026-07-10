package com.vkontakte.android.fragments;

import android.content.Context;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.preference.DialogPreference;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceFragment;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.facebook.internal.AnalyticsEvents;
//import com.google.android.c2dm.C2DMessaging;
import com.vkontakte.android.Auth;
import com.vkontakte.android.C2DM;
import com.vkontakte.android.ChangePasswordActivity;
import com.vkontakte.android.DebugPrefsActivity;
import com.vkontakte.android.Log;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.MainActivity;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.NewsfeedBanlistActivity;
import com.vkontakte.android.R;
import com.vkontakte.android.SettingsAdvancedActivity;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.WelcomeActivity;

/* JADX INFO: loaded from: classes.dex */
public class SettingsFragment extends PreferenceFragment {
    public static final int REQUEST_SYNC_SETTINGS = 203;
    private Preference cancelDndPref;
    private Preference dnd1Pref;
    private Preference dnd8Pref;
    private SharedPreferences prefs;

    @Override // android.preference.PreferenceFragment, android.app.Fragment
    public void onCreate(Bundle b) {
        Preference pref;
        Preference pref2;
        super.onCreate(b);
        this.prefs = PreferenceManager.getDefaultSharedPreferences(VKApplication.context);
        addPreferencesFromResource(R.xml.preferences);
        Preference pref3 = findPreference("logOut");
        pref3.setSummary(VKApplication.context.getSharedPreferences(null, 0).getString("username", ""));
        pref3.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.1
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                SettingsFragment.this.confirmLogout();
                return true;
            }
        });
        Preference pref4 = findPreference("sync");
        updateSyncLabel(Auth.getCurrentSyncOption(getActivity()));
        pref4.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.2
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                Intent intent = new Intent(SettingsFragment.this.getActivity(), (Class<?>) WelcomeActivity.class);
                intent.setAction("syncsettings");
                SettingsFragment.this.startActivityForResult(intent, 203);
                return true;
            }
        });
        findPreference("newsBanned").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.3
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                Intent intent = new Intent(SettingsFragment.this.getActivity(), (Class<?>) NewsfeedBanlistActivity.class);
                SettingsFragment.this.startActivity(intent);
                return true;
            }
        });
        findPreference("changePassword").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.4
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                Intent intent = new Intent(SettingsFragment.this.getActivity(), (Class<?>) ChangePasswordActivity.class);
                SettingsFragment.this.startActivity(intent);
                return true;
            }
        });
        Preference pref5 = findPreference("stopc2dm");
        if (pref5 != null) {
            pref5.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.5
                @Override // android.preference.Preference.OnPreferenceClickListener
                public boolean onPreferenceClick(Preference preference) {
                    VKApplication.context.getSharedPreferences(null, 0).edit().remove("c2dm_regID").commit();
                    //C2DMessaging.unregister(VKApplication.context);
                    return true;
                }
            });
        }
        Preference pref6 = findPreference("startc2dm");
        if (pref6 != null) {
            pref6.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.6
                @Override // android.preference.Preference.OnPreferenceClickListener
                public boolean onPreferenceClick(Preference preference) {
                    SettingsFragment.this.getActivity().stopService(new Intent(SettingsFragment.this.getActivity(), (Class<?>) LongPollService.class));
                    C2DM.start();
                    return true;
                }
            });
        }
        findPreference("advanced").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.7
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                Intent intent = new Intent(SettingsFragment.this.getActivity(), (Class<?>) SettingsAdvancedActivity.class);
                SettingsFragment.this.startActivity(intent);
                return true;
            }
        });
        findPreference("blacklist").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.8
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                Navigate.to("userlist.BlacklistFragment", new Bundle(), SettingsFragment.this.getActivity());
                return true;
            }
        });
        Preference pref7 = findPreference("balance");
        pref7.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.9
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                Navigate.to("VotesFragment", new Bundle(), SettingsFragment.this.getActivity());
                return true;
            }
        });
        if (!getActivity().getSharedPreferences(null, 0).getBoolean("allow_buy_votes", false)) {
            ((PreferenceCategory) findPreference("cat_account")).removePreference(pref7);
        }
        findPreference("debug").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                Intent intent = new Intent(getActivity(), (Class<?>) DebugPrefsActivity.class);
                intent.addFlags(268435456);
                startActivity(intent);
                return true;
            }
        });
        findPreference("about").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.10
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                MainActivity.showAbout(SettingsFragment.this.getActivity());
                return true;
            }
        });
        Preference pref8 = findPreference("restart");
        if (pref8 != null) {
            pref8.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.11
                @Override // android.preference.Preference.OnPreferenceClickListener
                public boolean onPreferenceClick(Preference preference) {
                    System.exit(0);
                    return true;
                }
            });
        }
        if (Build.VERSION.SDK_INT < 21 && (pref2 = findPreference("friendsOrderNew")) != null) {
            pref2.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.12
                @Override // android.preference.Preference.OnPreferenceClickListener
                public boolean onPreferenceClick(Preference preference) {
                    ((DialogPreference) preference).getDialog().getWindow().setBackgroundDrawableResource(R.drawable.transparent);
                    return false;
                }
            });
        }
        if (Build.VERSION.SDK_INT < 21 && (pref = findPreference("notifyTypes")) != null) {
            pref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.13
                @Override // android.preference.Preference.OnPreferenceClickListener
                public boolean onPreferenceClick(Preference preference) {
                    ((DialogPreference) preference).getDialog().getWindow().setBackgroundDrawableResource(R.drawable.transparent);
                    return false;
                }
            });
        }
        Preference pref9 = findPreference("notifyRingtone");
        if (pref9 != null) {
            pref9.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.14
                @Override // android.preference.Preference.OnPreferenceChangeListener
                public boolean onPreferenceChange(Preference preference, Object newValue) {
                    SettingsFragment.this.updateRingtoneName((String) newValue);
                    return true;
                }
            });
        }
        Preference pref10 = findPreference("useHTTPS");
        pref10.setEnabled(!getActivity().getSharedPreferences(null, 0).getBoolean("forceHTTPS", false));
        if (getActivity().getSharedPreferences(null, 0).getBoolean("forceHTTPS", false)) {
            pref10.setSummary(R.string.https_only_summary);
        }
        this.cancelDndPref = findPreference("dnd_cancel");
        Preference pref11 = findPreference("dnd_hour");
        this.dnd1Pref = pref11;
        pref11.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.15
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                SettingsFragment.this.showDndDialog();
                return true;
            }
        });
        if (Build.VERSION.SDK_INT < 21) {
            Preference pref12 = findPreference("notifyHeadsUp");
            PreferenceCategory cat = (PreferenceCategory) findPreference("cat_notify");
            cat.removePreference(pref12);
        }
        findPreference("notifyPrivMessages").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.16
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                Bundle args = new Bundle();
                args.putString("type", "PrivateMessages");
                args.putString("title", ((Object) preference.getTitle()) + "");
                Navigate.to("NotificationsAdvancedSettingsFragment", args, SettingsFragment.this.getActivity());
                return true;
            }
        });
        findPreference("notifyChatMessages").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.17
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                Bundle args = new Bundle();
                args.putString("type", "ChatMessages");
                args.putString("title", ((Object) preference.getTitle()) + "");
                Navigate.to("NotificationsAdvancedSettingsFragment", args, SettingsFragment.this.getActivity());
                return true;
            }
        });
        findPreference("notifyFriendReqs").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.18
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                Bundle args = new Bundle();
                args.putString("type", "FriendRequests");
                args.putString("title", ((Object) preference.getTitle()) + "");
                Navigate.to("NotificationsAdvancedSettingsFragment", args, SettingsFragment.this.getActivity());
                return true;
            }
        });
        findPreference("notifyReplies").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.19
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                Bundle args = new Bundle();
                args.putString("type", "Replies");
                args.putString("title", ((Object) preference.getTitle()) + "");
                Navigate.to("NotificationsAdvancedSettingsFragment", args, SettingsFragment.this.getActivity());
                return true;
            }
        });
        findPreference("notifyLikes").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.20
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                Bundle args = new Bundle();
                args.putString("type", "Likes");
                args.putString("title", ((Object) preference.getTitle()) + "");
                Navigate.to("NotificationsAdvancedSettingsFragment", args, SettingsFragment.this.getActivity());
                return true;
            }
        });
        findPreference("notifyMentions").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.21
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                Bundle args = new Bundle();
                args.putString("type", "Mentions");
                args.putString("title", ((Object) preference.getTitle()) + "");
                Navigate.to("NotificationsAdvancedSettingsFragment", args, SettingsFragment.this.getActivity());
                return true;
            }
        });
        findPreference("notifyGames").setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.22
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                Bundle args = new Bundle();
                args.putString("type", "Games");
                args.putString("title", ((Object) preference.getTitle()) + "");
                Navigate.to("NotificationsAdvancedSettingsFragment", args, SettingsFragment.this.getActivity());
                return true;
            }
        });
        this.cancelDndPref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.23
            @Override // android.preference.Preference.OnPreferenceClickListener
            public boolean onPreferenceClick(Preference preference) {
                SettingsFragment.this.prefs.edit().putLong("dnd_end", 0L).commit();
                PreferenceCategory cat2 = (PreferenceCategory) SettingsFragment.this.findPreference("cat_notify");
                cat2.removePreference(SettingsFragment.this.cancelDndPref);
                cat2.addPreference(SettingsFragment.this.dnd1Pref);
                return true;
            }
        });
        long t = this.prefs.getLong("dnd_end", 0L) - (((long) TimeUtils.getOffset()) * 1000);
        if (t > System.currentTimeMillis()) {
            this.cancelDndPref.setSummary(getResources().getString(R.string.sett_dnd_desc, TimeUtils.langDate((int) (t / 1000))));
            ((PreferenceCategory) findPreference("cat_notify")).removePreference(this.dnd1Pref);
        } else {
            ((PreferenceCategory) findPreference("cat_notify")).removePreference(this.cancelDndPref);
        }
        updateRingtoneName(null);
        updateExtendedSubtitles();
    }

    private void updateExtendedSubtitles() {
        SharedPreferences p = PreferenceManager.getDefaultSharedPreferences(getActivity());
        findPreference("notifyPrivMessages").setSummary(p.getBoolean("notificationsPrivateMessages", true) ? "" : getString(R.string.disabled));
        findPreference("notifyChatMessages").setSummary(p.getBoolean("notificationsChatMessages", true) ? "" : getString(R.string.disabled));
        findPreference("notifyFriendReqs").setSummary(p.getBoolean("notificationsFriendRequests", true) ? "" : getString(R.string.disabled));
        findPreference("notifyReplies").setSummary(p.getBoolean("notificationsReplies", true) ? "" : getString(R.string.disabled));
        findPreference("notifyLikes").setSummary(p.getBoolean("notificationsLikes", true) ? "" : getString(R.string.disabled));
        findPreference("notifyMentions").setSummary(p.getBoolean("notificationsMentions", true) ? "" : getString(R.string.disabled));
        findPreference("notifyGames").setSummary(p.getBoolean("notificationsGames", true) ? "" : getString(R.string.disabled));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDndDialog() {
        new VKAlertDialog.Builder(getActivity()).setItems(R.array.sett_dnd_options, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.SettingsFragment.24
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                long t = System.currentTimeMillis();
                switch (which) {
                    case 0:
                        SettingsFragment.this.setDnd(3600000 + t);
                        break;
                    case 1:
                        SettingsFragment.this.setDnd(28800000 + t);
                        break;
                    case 2:
                        SettingsFragment.this.setDnd(86400000 + t);
                        break;
                }
            }
        }).setTitle(R.string.chat_dnd).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setDnd(long t) {
        this.prefs.edit().putLong("dnd_end", (((long) TimeUtils.getOffset()) * 1000) + t).commit();
        PreferenceCategory cat = (PreferenceCategory) findPreference("cat_notify");
        if (cat.findPreference("dnd_cancel") == null) {
            cat.addPreference(this.cancelDndPref);
        }
        this.cancelDndPref.setSummary(getResources().getString(R.string.sett_dnd_desc, TimeUtils.langDate((int) (t / 1000))));
        cat.removePreference(this.dnd1Pref);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateRingtoneName(String uri) {
        Preference pref = findPreference("notifyRingtone");
        String rt = uri != null ? uri : PreferenceManager.getDefaultSharedPreferences(getActivity()).getString("notifyRingtone", "content://settings/system/notification_sound");
        Ringtone ringtone = RingtoneManager.getRingtone(getActivity(), Uri.parse(rt));
        String name = AnalyticsEvents.PARAMETER_DIALOG_OUTCOME_VALUE_UNKNOWN;
        if (ringtone != null || rt.length() == 0) {
            name = rt.length() > 0 ? ringtone.getTitle(getActivity()) : getString(R.string.sett_no_sound);
        }
        pref.setSummary(name);
    }

    @Override // android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        act.getActionBar().setDisplayShowTitleEnabled(true);
        act.getActionBar().setNavigationMode(0);
        getActivity().setTitle(R.string.menu_settings);
    }

    @Override // android.preference.PreferenceFragment, android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = super.onCreateView(inflater, container, savedInstanceState);
        view.setBackgroundColor(-1);
        return view;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmLogout() {
        new VKAlertDialog.Builder(getActivity()).setMessage(R.string.log_out_warning).setTitle(R.string.log_out).setPositiveButton(R.string.yes, new AnonymousClass25()).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: renamed from: com.vkontakte.android.fragments.SettingsFragment$25, reason: invalid class name */
    class AnonymousClass25 implements DialogInterface.OnClickListener {
        AnonymousClass25() {
        }

        @Override // android.content.DialogInterface.OnClickListener
        public void onClick(DialogInterface dialog, int which) {
            final ProgressDialog dlg = new ProgressDialog(SettingsFragment.this.getActivity());
            dlg.setMessage(SettingsFragment.this.getResources().getString(R.string.loading));
            dlg.show();
            if (Build.VERSION.SDK_INT < 21) {
                dlg.getWindow().setBackgroundDrawableResource(R.drawable.transparent);
            }
            dlg.setCancelable(false);
            new Thread(new Runnable() { // from class: com.vkontakte.android.fragments.SettingsFragment.25.1
                @Override // java.lang.Runnable
                public void run() {
                    LongPollService.logOut(true, false);
                    SettingsFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.SettingsFragment.25.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            dlg.dismiss();
                            if (SettingsFragment.this.getActivity() instanceof MainActivity) {
                                ((MainActivity) SettingsFragment.this.getActivity()).restartAfterLogout();
                            }
                        }
                    });
                }
            }).start();
        }
    }

    private void updateSyncLabel(int syncSetting) {
        Log.i("vk", "Update sync label " + syncSetting);
        Preference pref = findPreference("sync");
        switch (syncSetting) {
            case -1:
                pref.setEnabled(false);
                pref.setSummary(R.string.sync_not_supported);
                break;
            case 0:
                pref.setSummary(R.string.sync_all);
                break;
            case 1:
                pref.setSummary(R.string.sync_existing);
                break;
            case 2:
                pref.setSummary(R.string.sync_off);
                break;
        }
    }

    @Override // android.preference.PreferenceFragment, android.app.Fragment
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 203 && resultCode == -1) {
            updateSyncLabel(data.getIntExtra("option", 0));
        }
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
        updateExtendedSubtitles();
    }
}
