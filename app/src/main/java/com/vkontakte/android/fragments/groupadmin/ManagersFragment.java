package com.vkontakte.android.fragments.groupadmin;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.support.v4.content.LocalBroadcastManager;
import android.view.View;
import android.widget.ImageView;
import com.google.android.gms.common.Scopes;
import com.vkontakte.android.Global;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.SimpleListCallback;
import com.vkontakte.android.api.groups.GroupsGetManagers;
import com.vkontakte.android.data.GroupsAdmin;
import com.vkontakte.android.data.VKList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public class ManagersFragment extends AbsAdminUserListFragment {
    private BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.groupadmin.ManagersFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (GroupsAdmin.ACTION_ADMIN_ADDED.equals(intent.getAction())) {
                int id = intent.getIntExtra("group_id", 0);
                if (id == ManagersFragment.this.getArguments().getInt("id")) {
                    UserProfile newAdmin = (UserProfile) intent.getParcelableExtra(Scopes.PROFILE);
                    ManagersFragment.this.data.add(0, newAdmin);
                    ManagersFragment.this.updateList();
                    return;
                }
                return;
            }
            if (GroupsAdmin.ACTION_ADMIN_CHANGED.equals(intent.getAction())) {
                int id2 = intent.getIntExtra("group_id", 0);
                if (id2 == ManagersFragment.this.getArguments().getInt("id")) {
                    UserProfile user = (UserProfile) intent.getParcelableExtra(Scopes.PROFILE);
                    int i = 0;
                    Iterator it2 = ManagersFragment.this.data.iterator();
                    while (true) {
                        if (!it2.hasNext()) {
                            break;
                        }
                        if (((UserProfile) it2.next()).uid == user.uid) {
                            ManagersFragment.this.data.set(i, user);
                            break;
                        }
                        i++;
                    }
                    ManagersFragment.this.updateList();
                    return;
                }
                return;
            }
            if (GroupsAdmin.ACTION_ADMIN_REMOVED.equals(intent.getAction())) {
                int id3 = intent.getIntExtra("group_id", 0);
                if (id3 == ManagersFragment.this.getArguments().getInt("id")) {
                    int uid = intent.getIntExtra("user_id", 0);
                    for (UserProfile p : ManagersFragment.this.data) {
                        if (p.uid == uid) {
                            ManagersFragment.this.data.remove(p);
                            return;
                        }
                    }
                }
            }
        }
    };

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        IntentFilter filter = new IntentFilter();
        filter.addAction(GroupsAdmin.ACTION_ADMIN_ADDED);
        filter.addAction(GroupsAdmin.ACTION_ADMIN_CHANGED);
        filter.addAction(GroupsAdmin.ACTION_ADMIN_REMOVED);
        LocalBroadcastManager.getInstance(VKApplication.context).registerReceiver(this.receiver, filter);
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        LocalBroadcastManager.getInstance(VKApplication.context).unregisterReceiver(this.receiver);
    }

    @Override // com.vkontakte.android.fragments.groupadmin.AbsAdminUserListFragment
    protected void onItemButtonClick(int pos, View button) {
        UserProfile user = (UserProfile) this.data.get(pos);
        Bundle args = new Bundle();
        args.putInt("id", getArguments().getInt("id"));
        args.putParcelable(Scopes.PROFILE, user);
        ManagerEditFragment.open(args, getActivity());
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        new GroupsGetManagers(getArguments().getInt("id"), offset, count).setCallback(new SimpleListCallback<UserProfile>(this) { // from class: com.vkontakte.android.fragments.groupadmin.ManagersFragment.2
            @Override // com.vkontakte.android.api.SimpleListCallback, com.vkontakte.android.api.Callback
            public void success(VKList<UserProfile> users) {
                for (UserProfile u : users) {
                    switch (u.extra.getString("role")) {
                        case "creator":
                            u.university = ManagersFragment.this.getString(R.string.group_level_creator);
                            break;
                        case "administrator":
                            u.university = ManagersFragment.this.getString(R.string.group_level_admin);
                            break;
                        case "moderator":
                            u.university = ManagersFragment.this.getString(R.string.group_level_moderator);
                            break;
                        case "editor":
                            u.university = ManagersFragment.this.getString(R.string.group_level_editor);
                            break;
                        default:
                            u.university = u.extra.getString("role");
                            break;
                    }
                }
                super.success((VKList) users);
            }
        }).exec(getActivity());
    }

    @Override // com.vkontakte.android.fragments.groupadmin.AbsAdminUserListFragment
    protected void modifyItemLayout(View item) {
        ((ImageView) item.findViewById(R.id.flist_item_online)).setImageResource(R.drawable.ic_group_edit);
        item.findViewById(R.id.flist_item_online).setPadding(Global.scale(10.0f), 0, Global.scale(10.0f), 0);
    }
}
