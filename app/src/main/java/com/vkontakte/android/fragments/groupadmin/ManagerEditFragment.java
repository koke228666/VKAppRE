package com.vkontakte.android.fragments.groupadmin;

import android.app.Activity;
import android.app.Dialog;
import android.app.DialogFragment;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.support.v4.content.LocalBroadcastManager;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;
import com.google.android.gms.common.Scopes;
import com.vkontakte.android.ImageCache;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.groups.GroupsEditManager;
import com.vkontakte.android.data.GroupsAdmin;
import com.vkontakte.android.ui.CompoundRadioGroup;

/* JADX INFO: loaded from: classes.dex */
public class ManagerEditFragment extends DialogFragment {
    private UserProfile profile;
    private View sendBtn;
    private View view;

    @Override // android.app.Fragment
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        this.profile = (UserProfile) getArguments().getParcelable(Scopes.PROFILE);
        if (!getArguments().getBoolean("_dialog")) {
            getActivity().setTitle(R.string.group_edit_manager_title);
        }
        if (this.profile.extra.containsKey("role") && !getArguments().getBoolean("_dialog")) {
            setHasOptionsMenu(true);
            this.sendBtn = View.inflate(activity, R.layout.ab_done_right, null);
            ((TextView) this.sendBtn.findViewById(R.id.ab_done_text)).setText(R.string.save);
            this.sendBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.groupadmin.ManagerEditFragment.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    ManagerEditFragment.this.save();
                }
            });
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
        View v = inflater.inflate(R.layout.group_edit_manager, (ViewGroup) null);
        this.view = v;
        ((TextView) v.findViewById(R.id.name)).setText(this.profile.fullName);
        ((TextView) v.findViewById(R.id.description)).setText(getString(R.string.group_edit_manager_description, new Object[]{this.profile.getNameInCase(3)}));
        CompoundRadioGroup radoigroup = (CompoundRadioGroup) v.findViewById(R.id.group_access_radiogroup);
        if (this.profile.extra.containsKey("role")) {
            switch (this.profile.extra.getString("role")) {
                case "administrator":
                    radoigroup.setCheckedId(R.id.admin);
                    break;
                case "moderator":
                    radoigroup.setCheckedId(R.id.moder);
                    break;
                case "editor":
                    radoigroup.setCheckedId(R.id.editor);
                    break;
            }
            if (!getArguments().getBoolean("_dialog")) {
                v.findViewById(R.id.button_done).setVisibility(8);
            } else {
                ((TextView) v.findViewById(R.id.button_done)).setText(R.string.save);
            }
            if ("creator".equals(this.profile.extra.getString("role"))) {
                v.findViewById(R.id.group_access_block).setVisibility(8);
                v.findViewById(R.id.button_remove).setVisibility(8);
            } else {
                v.findViewById(R.id.button_remove).setVisibility(0);
            }
        } else {
            radoigroup.setCheckedId(R.id.moder);
            v.findViewById(R.id.button_done).setVisibility(0);
            v.findViewById(R.id.button_remove).setVisibility(8);
        }
        boolean show = this.profile.extra.containsKey("contact_title");
        CheckBox showContact = (CheckBox) v.findViewById(R.id.show_in_contacts);
        showContact.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.vkontakte.android.fragments.groupadmin.ManagerEditFragment.2
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                ManagerEditFragment.this.view.findViewById(R.id.group_admin_contact_title).setVisibility(isChecked ? 0 : 8);
                if (ManagerEditFragment.this.view.findViewById(R.id.group_admin_contact_title_divider) != null) {
                    ManagerEditFragment.this.view.findViewById(R.id.group_admin_contact_title_divider).setVisibility(isChecked ? 0 : 8);
                }
            }
        });
        showContact.setChecked(show);
        if (show) {
            ((TextView) this.view.findViewById(R.id.group_admin_contact_title)).setText(this.profile.extra.getString("contact_title"));
        } else {
            this.view.findViewById(R.id.group_admin_contact_title).setVisibility(8);
            if (this.view.findViewById(R.id.group_admin_contact_title_divider) != null) {
                this.view.findViewById(R.id.group_admin_contact_title_divider).setVisibility(8);
            }
        }
        new Thread(new Runnable() { // from class: com.vkontakte.android.fragments.groupadmin.ManagerEditFragment.3
            @Override // java.lang.Runnable
            public void run() {
                final Bitmap bmp = ImageCache.get(ManagerEditFragment.this.profile.photo);
                if (ManagerEditFragment.this.getActivity() != null) {
                    ManagerEditFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.groupadmin.ManagerEditFragment.3.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (ManagerEditFragment.this.view != null) {
                                ((ImageView) ManagerEditFragment.this.view.findViewById(R.id.photo)).setImageBitmap(bmp);
                            }
                        }
                    });
                }
            }
        }).start();
        v.findViewById(R.id.button_done).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.groupadmin.ManagerEditFragment.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v2) {
                ManagerEditFragment.this.save();
            }
        });
        v.findViewById(R.id.button_remove).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.groupadmin.ManagerEditFragment.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v2) {
                ManagerEditFragment.this.remove();
            }
        });
        View cancelBtn = this.view.findViewById(R.id.button_close);
        if (cancelBtn != null) {
            cancelBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.groupadmin.ManagerEditFragment.6
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    ManagerEditFragment.this.dismiss();
                }
            });
        }
        return v;
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onDestroyView() {
        super.onDestroyView();
        this.view = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void save() {
        String role;
        final String displayableRole;
        CompoundRadioGroup radoigroup = (CompoundRadioGroup) this.view.findViewById(R.id.group_access_radiogroup);
        switch (radoigroup.getCheckedId()) {
            case R.id.moder /* 2131231064 */:
                role = "moderator";
                displayableRole = getString(R.string.group_level_moderator);
                break;
            case R.id.editor /* 2131231065 */:
                role = "editor";
                displayableRole = getString(R.string.group_level_editor);
                break;
            case R.id.admin /* 2131231066 */:
                role = "administrator";
                displayableRole = getString(R.string.group_level_admin);
                break;
            default:
                role = null;
                displayableRole = "";
                break;
        }
        CheckBox showContact = (CheckBox) this.view.findViewById(R.id.show_in_contacts);
        final String contactTitle = ((TextView) this.view.findViewById(R.id.group_admin_contact_title)).getText().toString();
        final boolean show = showContact.isChecked();
        final String str = role;
        new GroupsEditManager(getArguments().getInt("id"), this.profile.uid, role, show, contactTitle).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.groupadmin.ManagerEditFragment.7
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                boolean added = !ManagerEditFragment.this.profile.extra.containsKey("role");
                ManagerEditFragment.this.profile.university = displayableRole;
                if (str != null) {
                    ManagerEditFragment.this.profile.extra.putString("role", str);
                }
                if (show) {
                    ManagerEditFragment.this.profile.extra.putString("contact_title", contactTitle);
                } else {
                    ManagerEditFragment.this.profile.extra.remove("contact_title");
                }
                Intent intent = new Intent(added ? GroupsAdmin.ACTION_ADMIN_ADDED : GroupsAdmin.ACTION_ADMIN_CHANGED);
                intent.putExtra("group_id", ManagerEditFragment.this.getArguments().getInt("id"));
                intent.putExtra(Scopes.PROFILE, ManagerEditFragment.this.profile);
                LocalBroadcastManager.getInstance(VKApplication.context).sendBroadcast(intent);
                if (ManagerEditFragment.this.getArguments().getBoolean("_dialog")) {
                    ManagerEditFragment.this.dismiss();
                } else {
                    ManagerEditFragment.this.getActivity().finish();
                }
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void remove() {
        new VKAlertDialog.Builder(getActivity()).setTitle(R.string.confirm).setMessage(Html.fromHtml(getString(R.string.group_remove_manager_confirm, new Object[]{"<b>" + this.profile.getNameInCase(3) + "</b>"}))).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.groupadmin.ManagerEditFragment.8
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                new GroupsEditManager(ManagerEditFragment.this.getArguments().getInt("id"), ManagerEditFragment.this.profile.uid, null, false, null).setCallback(new ResultlessCallback(ManagerEditFragment.this.getActivity()) { // from class: com.vkontakte.android.fragments.groupadmin.ManagerEditFragment.8.1
                    @Override // com.vkontakte.android.api.ResultlessCallback
                    public void success() {
                        Intent intent = new Intent(GroupsAdmin.ACTION_ADMIN_REMOVED);
                        intent.putExtra("group_id", ManagerEditFragment.this.getArguments().getInt("id"));
                        intent.putExtra("user_id", ManagerEditFragment.this.profile.uid);
                        LocalBroadcastManager.getInstance(VKApplication.context).sendBroadcast(intent);
                        if (ManagerEditFragment.this.getArguments().getBoolean("_dialog")) {
                            ManagerEditFragment.this.dismiss();
                        } else {
                            ManagerEditFragment.this.getActivity().finish();
                        }
                    }
                }).wrapProgress(ManagerEditFragment.this.getActivity()).exec(ManagerEditFragment.this.getActivity());
            }
        }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
    }

    @Override // android.app.DialogFragment
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Dialog dlg = super.onCreateDialog(savedInstanceState);
        dlg.setTitle(R.string.group_edit_manager_title);
        return dlg;
    }

    public static void open(Bundle args, Activity act) {
        int scrSize = act.getResources().getConfiguration().screenLayout & 15;
        if (scrSize >= 3) {
            ManagerEditFragment fragment = new ManagerEditFragment();
            args.putBoolean("_dialog", true);
            fragment.setArguments(args);
            fragment.show(act.getFragmentManager(), "manager_edit");
            return;
        }
        Navigate.to("groupadmin.ManagerEditFragment", args, act);
    }
}
