package com.vkontakte.android.fragments.groupadmin;

import android.app.Activity;
import android.app.Dialog;
import android.app.DialogFragment;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.support.v4.content.LocalBroadcastManager;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import com.google.android.gms.common.Scopes;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImageCache;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.groups.GroupsBanUser;
import com.vkontakte.android.data.GroupsAdmin;

/* JADX INFO: loaded from: classes.dex */
public class BannedUserSettingsFragment extends DialogFragment {
    private static final int[] BLOCK_DURATIONS = {0, 31536000, 2678400, 604800, 86400, 3600};
    private EditText commentEdit;
    private ArrayAdapter<DurationOption> durationAdapter;
    private Spinner durationSpinner;
    private UserProfile profile;
    private ArrayAdapter<CharSequence> reasonAdapter;
    private Spinner reasonSpinner;
    private View sendBtn;
    private CheckBox showCommentCheck;
    private View view;

    @Override // android.app.Fragment
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        this.profile = (UserProfile) getArguments().getParcelable(Scopes.PROFILE);
        this.profile.extra.setClassLoader(UserProfile.class.getClassLoader());
        if (this.profile.extra.containsKey("ban_admin") && !getArguments().getBoolean("_dialog")) {
            setHasOptionsMenu(true);
            this.sendBtn = View.inflate(activity, R.layout.ab_done_right, null);
            ((TextView) this.sendBtn.findViewById(R.id.ab_done_text)).setText(R.string.save);
            this.sendBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.groupadmin.BannedUserSettingsFragment.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    BannedUserSettingsFragment.this.save();
                }
            });
        }
        if (!getArguments().getBoolean("_dialog")) {
            getActivity().setTitle(R.string.group_ban_user_title);
        }
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        MenuItem item = menu.add(R.string.save);
        item.setActionView(this.sendBtn);
        item.setShowAsAction(2);
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        int endDate;
        this.view = inflater.inflate(R.layout.group_banned_user, (ViewGroup) null);
        this.durationSpinner = (Spinner) this.view.findViewById(R.id.group_ban_duration);
        this.reasonSpinner = (Spinner) this.view.findViewById(R.id.group_ban_reason);
        this.commentEdit = (EditText) this.view.findViewById(R.id.group_ban_comment);
        this.showCommentCheck = (CheckBox) this.view.findViewById(R.id.group_ban_show_comment);
        this.reasonAdapter = ArrayAdapter.createFromResource(getActivity(), R.array.group_ban_reasons, getArguments().getBoolean("_dialog") ? android.R.layout.simple_spinner_item : R.layout.card_spinner_item);
        this.reasonAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.reasonSpinner.setAdapter((SpinnerAdapter) this.reasonAdapter);
        UserProfile admin = (UserProfile) this.profile.extra.getParcelable("ban_admin");
        this.durationAdapter = new ArrayAdapter<DurationOption>(getActivity(), getArguments().getBoolean("_dialog") ? android.R.layout.simple_spinner_item : R.layout.card_spinner_item) { // from class: com.vkontakte.android.fragments.groupadmin.BannedUserSettingsFragment.2
            @Override // android.widget.ArrayAdapter, android.widget.BaseAdapter, android.widget.SpinnerAdapter
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View v = convertView != null ? convertView : View.inflate(BannedUserSettingsFragment.this.getActivity(), R.layout.spinner_item_subtitle, null);
                DurationOption opt = getItem(position);
                ((TextView) v.findViewById(android.R.id.text1)).setText(opt.title);
                TextView subtitle = (TextView) v.findViewById(android.R.id.text2);
                if (opt.subtitle != null) {
                    subtitle.setVisibility(0);
                    subtitle.setText(opt.subtitle);
                } else {
                    subtitle.setVisibility(8);
                }
                return v;
            }
        };
        String[] durations = getResources().getStringArray(R.array.group_ban_duration_options);
        if (this.profile.extra.containsKey("ban_end_date") && (endDate = this.profile.extra.getInt("ban_end_date")) > 0) {
            DurationOption opt = new DurationOption();
            opt.title = getString(R.string.group_ban_subtitle_auto, new Object[]{TimeUtils.langDate(endDate)});
            opt.time = endDate;
            this.durationAdapter.add(opt);
        }
        for (int i = 0; i < durations.length; i++) {
            DurationOption opt2 = new DurationOption();
            opt2.title = durations[i];
            if (i == 0) {
                opt2.subtitle = getString(R.string.group_ban_subtitle_manual);
            } else {
                opt2.time = TimeUtils.getCurrentTime() + BLOCK_DURATIONS[i];
                opt2.subtitle = getString(R.string.group_ban_subtitle_auto, new Object[]{TimeUtils.langDate(opt2.time)});
            }
            this.durationAdapter.add(opt2);
        }
        this.durationSpinner.setAdapter((SpinnerAdapter) this.durationAdapter);
        ((TextView) this.view.findViewById(R.id.name)).setText(this.profile.fullName);
        if (admin != null) {
            ((TextView) this.view.findViewById(R.id.description)).setText(this.profile.f ? R.string.group_ban_banned_f : R.string.group_ban_banned_m);
            ((TextView) this.view.findViewById(R.id.description2)).setText(getString(admin.f ? R.string.added_by_f : R.string.added_by_m, new Object[]{admin.fullName}) + " " + TimeUtils.langDate(this.profile.extra.getInt("ban_date")));
            this.reasonSpinner.setSelection(Math.max(0, Math.min(this.reasonAdapter.getCount() - 1, this.profile.extra.getInt("ban_reason"))));
            this.commentEdit.setText(this.profile.extra.getString("ban_comment"));
            this.showCommentCheck.setChecked(this.profile.extra.getBoolean("ban_comment_visible"));
            if (!getArguments().getBoolean("_dialog")) {
                this.view.findViewById(R.id.button_done).setVisibility(8);
            } else {
                ((TextView) this.view.findViewById(R.id.button_done)).setText(R.string.save);
            }
        } else {
            this.view.findViewById(R.id.description2).setVisibility(8);
            ((TextView) this.view.findViewById(R.id.description)).setText((this.profile.extra.getBoolean("is_group_member") || getArguments().getBoolean("is_group_member")) ? R.string.group_ban_member : R.string.group_ban_not_member);
            this.view.findViewById(R.id.button_remove).setVisibility(8);
        }
        new Thread(new Runnable() { // from class: com.vkontakte.android.fragments.groupadmin.BannedUserSettingsFragment.3
            @Override // java.lang.Runnable
            public void run() {
                final Bitmap bmp = ImageCache.get(BannedUserSettingsFragment.this.profile.photo);
                if (BannedUserSettingsFragment.this.getActivity() != null) {
                    BannedUserSettingsFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.groupadmin.BannedUserSettingsFragment.3.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (BannedUserSettingsFragment.this.view != null) {
                                ((ImageView) BannedUserSettingsFragment.this.view.findViewById(R.id.photo)).setImageBitmap(bmp);
                            }
                        }
                    });
                }
            }
        }).start();
        this.view.findViewById(R.id.button_done).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.groupadmin.BannedUserSettingsFragment.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                BannedUserSettingsFragment.this.save();
            }
        });
        this.view.findViewById(R.id.button_remove).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.groupadmin.BannedUserSettingsFragment.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                BannedUserSettingsFragment.this.unban();
            }
        });
        View cancelBtn = this.view.findViewById(R.id.button_close);
        if (cancelBtn != null) {
            cancelBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.groupadmin.BannedUserSettingsFragment.6
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    BannedUserSettingsFragment.this.dismiss();
                }
            });
        }
        return this.view;
    }

    public static void open(Bundle args, Activity act) {
        int scrSize = act.getResources().getConfiguration().screenLayout & 15;
        if (scrSize >= 3) {
            BannedUserSettingsFragment fragment = new BannedUserSettingsFragment();
            args.putBoolean("_dialog", true);
            fragment.setArguments(args);
            fragment.show(act.getFragmentManager(), "ban_settings");
            return;
        }
        Navigate.to("groupadmin.BannedUserSettingsFragment", args, act);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void save() {
        final int endDate = ((DurationOption) this.durationSpinner.getSelectedItem()).time;
        final int reason = this.reasonSpinner.getSelectedItemPosition();
        final String comment = this.commentEdit.getText().toString();
        final boolean showComment = this.showCommentCheck.isChecked();
        new GroupsBanUser(getArguments().getInt("id"), this.profile.uid, true, endDate, reason, comment, showComment).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.groupadmin.BannedUserSettingsFragment.7
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                boolean wasBanned = BannedUserSettingsFragment.this.profile.extra.containsKey("ban_admin");
                if (!wasBanned) {
                    UserProfile me = new UserProfile();
                    me.fullName = BannedUserSettingsFragment.this.getActivity().getSharedPreferences(null, 0).getString("username", "DELETED");
                    me.f = BannedUserSettingsFragment.this.getActivity().getSharedPreferences(null, 0).getBoolean("usersex", false);
                    me.uid = Global.uid;
                    BannedUserSettingsFragment.this.profile.extra.putParcelable("ban_admin", me);
                    BannedUserSettingsFragment.this.profile.extra.putInt("ban_date", TimeUtils.getCurrentTime());
                }
                if (endDate > 0) {
                    BannedUserSettingsFragment.this.profile.extra.putInt("ban_end_date", endDate);
                } else {
                    BannedUserSettingsFragment.this.profile.extra.remove("ban_end_date");
                }
                BannedUserSettingsFragment.this.profile.extra.putString("ban_comment", comment);
                BannedUserSettingsFragment.this.profile.extra.putInt("ban_reason", reason);
                BannedUserSettingsFragment.this.profile.extra.putBoolean("ban_comment_visible", showComment);
                Intent intent = new Intent(wasBanned ? GroupsAdmin.ACTION_BAN_CHANGED : GroupsAdmin.ACTION_BAN_ADDED);
                intent.putExtra("group_id", BannedUserSettingsFragment.this.getArguments().getInt("id"));
                intent.putExtra(Scopes.PROFILE, BannedUserSettingsFragment.this.profile);
                LocalBroadcastManager.getInstance(VKApplication.context).sendBroadcast(intent);
                if (BannedUserSettingsFragment.this.getArguments().getBoolean("_dialog")) {
                    BannedUserSettingsFragment.this.dismiss();
                } else {
                    BannedUserSettingsFragment.this.getActivity().finish();
                }
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unban() {
        new GroupsBanUser(getArguments().getInt("id"), this.profile.uid, false, 0, 0, null, false).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.groupadmin.BannedUserSettingsFragment.8
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                Intent intent = new Intent(GroupsAdmin.ACTION_BAN_REMOVED);
                intent.putExtra("group_id", BannedUserSettingsFragment.this.getArguments().getInt("id"));
                intent.putExtra("user_id", BannedUserSettingsFragment.this.profile.uid);
                LocalBroadcastManager.getInstance(VKApplication.context).sendBroadcast(intent);
                if (BannedUserSettingsFragment.this.getArguments().getBoolean("_dialog")) {
                    BannedUserSettingsFragment.this.dismiss();
                } else {
                    BannedUserSettingsFragment.this.getActivity().finish();
                }
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    @Override // android.app.DialogFragment
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Dialog dlg = super.onCreateDialog(savedInstanceState);
        dlg.setTitle(R.string.group_ban_user_title);
        return dlg;
    }

    private static class DurationOption {
        String subtitle;
        int time;
        String title;

        private DurationOption() {
        }

        public String toString() {
            return this.title;
        }
    }
}
