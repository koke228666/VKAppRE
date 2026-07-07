package com.vkontakte.android.fragments;

import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.preference.CheckBoxPreference;
import android.preference.Preference;
import android.preference.PreferenceFragment;
import android.preference.PreferenceManager;
import android.preference.PreferenceScreen;
import android.preference.RingtonePreference;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.Switch;
import com.facebook.internal.AnalyticsEvents;
import com.vkontakte.android.Global;
import com.vkontakte.android.R;

/* JADX INFO: loaded from: classes.dex */
public class NotificationsAdvancedSettingsFragment extends PreferenceFragment {
    private Switch sw;
    private String type;

    @Override // android.preference.PreferenceFragment, android.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.type = getArguments().getString("type");
        getActivity().setTitle(getArguments().getString("title"));
        addPreferencesFromResource(R.xml.empty_pref_screen);
        PreferenceScreen screen = getPreferenceScreen();
        CheckBoxPreference prefAdvanced = new CheckBoxPreference(getActivity());
        prefAdvanced.setTitle(R.string.sett_advanced);
        prefAdvanced.setKey("notifyAdvanced" + this.type);
        prefAdvanced.setDefaultValue(false);
        screen.addPreference(prefAdvanced);
        RingtonePreference prefSound = new RingtonePreference(getActivity());
        prefSound.setTitle(R.string.sett_notify_sound);
        prefSound.setKey("notifyRingtone" + this.type);
        prefSound.setDefaultValue(PreferenceManager.getDefaultSharedPreferences(getActivity()).getString("notifyRingtone", "content://settings/system/notification_sound"));
        prefSound.setShowDefault(true);
        prefSound.setRingtoneType(2);
        screen.addPreference(prefSound);
        prefSound.setDependency("notifyAdvanced" + this.type);
        prefSound.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.vkontakte.android.fragments.NotificationsAdvancedSettingsFragment.1
            @Override // android.preference.Preference.OnPreferenceChangeListener
            public boolean onPreferenceChange(Preference preference, Object newValue) {
                NotificationsAdvancedSettingsFragment.this.updateRingtoneName((String) newValue);
                return true;
            }
        });
        CheckBoxPreference prefVibrate = new CheckBoxPreference(getActivity());
        prefVibrate.setTitle(R.string.sett_notify_vibrate);
        prefVibrate.setKey("notifyVibrate" + this.type);
        prefVibrate.setDefaultValue(Boolean.valueOf(PreferenceManager.getDefaultSharedPreferences(getActivity()).getBoolean("notifyVibrate", true)));
        screen.addPreference(prefVibrate);
        prefVibrate.setDependency("notifyAdvanced" + this.type);
        CheckBoxPreference prefLed = new CheckBoxPreference(getActivity());
        prefLed.setTitle(R.string.sett_notify_led);
        prefLed.setKey("notifyLED" + this.type);
        prefLed.setDefaultValue(Boolean.valueOf(PreferenceManager.getDefaultSharedPreferences(getActivity()).getBoolean("notifyLED", true)));
        screen.addPreference(prefLed);
        prefLed.setDependency("notifyAdvanced" + this.type);
        if (Build.VERSION.SDK_INT >= 21) {
            CheckBoxPreference prefHeadsUp = new CheckBoxPreference(getActivity());
            prefHeadsUp.setTitle(R.string.sett_heads_up_notifications);
            prefHeadsUp.setKey("notifyHeadsUp" + this.type);
            prefHeadsUp.setDefaultValue(Boolean.valueOf(PreferenceManager.getDefaultSharedPreferences(getActivity()).getBoolean("notifyHeadsUp", false)));
            screen.addPreference(prefHeadsUp);
            prefHeadsUp.setDependency("notifyAdvanced" + this.type);
        }
        setHasOptionsMenu(true);
        updateRingtoneName(null);
        getPreferenceScreen().setEnabled(PreferenceManager.getDefaultSharedPreferences(getActivity()).getBoolean("notifications" + this.type, true));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateRingtoneName(String uri) {
        Preference pref = findPreference("notifyRingtone" + this.type);
        String rt = uri != null ? uri : PreferenceManager.getDefaultSharedPreferences(getActivity()).getString("notifyRingtone" + this.type, "content://settings/system/notification_sound");
        Ringtone ringtone = RingtoneManager.getRingtone(getActivity(), Uri.parse(rt));
        String name = AnalyticsEvents.PARAMETER_DIALOG_OUTCOME_VALUE_UNKNOWN;
        if (ringtone != null || rt.length() == 0) {
            name = rt.length() > 0 ? ringtone.getTitle(getActivity()) : getString(R.string.sett_no_sound);
        }
        pref.setSummary(name);
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        if (Build.VERSION.SDK_INT < 21) {
            this.sw = new Switch(getActivity());
        } else {
            this.sw = new Switch(new ContextThemeWrapper(getActivity(), R.style.BaseStyle_WhiteAccent));
        }
        this.sw.setChecked(PreferenceManager.getDefaultSharedPreferences(getActivity()).getBoolean("notifications" + this.type, true));
        this.sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.vkontakte.android.fragments.NotificationsAdvancedSettingsFragment.2
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean checked) {
                NotificationsAdvancedSettingsFragment.this.getPreferenceScreen().setEnabled(checked);
                PreferenceManager.getDefaultSharedPreferences(NotificationsAdvancedSettingsFragment.this.getActivity()).edit().putBoolean("notifications" + NotificationsAdvancedSettingsFragment.this.type, checked).commit();
            }
        });
        FrameLayout wrap = new FrameLayout(getActivity());
        wrap.addView(this.sw);
        wrap.setPadding(0, 0, Global.scale(10.0f), 0);
        MenuItem switchItem = menu.add("");
        switchItem.setShowAsAction(2);
        switchItem.setActionView(wrap);
    }

    @Override // android.preference.PreferenceFragment, android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = super.onCreateView(inflater, container, savedInstanceState);
        v.setBackgroundColor(-1);
        return v;
    }
}
