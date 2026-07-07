package com.vkontakte.android.fragments.groupadmin;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.Parcelable;
import android.support.v4.content.LocalBroadcastManager;
import android.view.View;
import android.widget.ImageView;
import com.google.android.gms.common.Scopes;
import com.vkontakte.android.Global;
import com.vkontakte.android.R;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.SimpleListCallback;
import com.vkontakte.android.api.groups.GroupsGetBanned;
import com.vkontakte.android.data.GroupsAdmin;
import com.vkontakte.android.data.VKList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public class GroupBlacklistFragment extends AbsAdminUserListFragment {
    private BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.groupadmin.GroupBlacklistFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            int i = R.string.added_by_f;
            if (GroupsAdmin.ACTION_BAN_ADDED.equals(intent.getAction())) {
                int id = intent.getIntExtra("group_id", 0);
                if (id == GroupBlacklistFragment.this.getArguments().getInt("id")) {
                    UserProfile u = (UserProfile) intent.getParcelableExtra(Scopes.PROFILE);
                    UserProfile admin = (UserProfile) u.extra.getParcelable("ban_admin");
                    StringBuilder sb = new StringBuilder();
                    GroupBlacklistFragment groupBlacklistFragment = GroupBlacklistFragment.this;
                    if (!admin.f) {
                        i = R.string.added_by_m;
                    }
                    u.university = sb.append(groupBlacklistFragment.getString(i, new Object[]{admin.fullName})).append("\n").append(TimeUtils.langDate(u.extra.getInt("ban_date"))).toString();
                    GroupBlacklistFragment.this.data.add(0, u);
                    GroupBlacklistFragment.this.updateList();
                    return;
                }
                return;
            }
            if (GroupsAdmin.ACTION_BAN_CHANGED.equals(intent.getAction())) {
                int id2 = intent.getIntExtra("group_id", 0);
                if (id2 == GroupBlacklistFragment.this.getArguments().getInt("id")) {
                    UserProfile u2 = (UserProfile) intent.getParcelableExtra(Scopes.PROFILE);
                    UserProfile admin2 = (UserProfile) u2.extra.getParcelable("ban_admin");
                    StringBuilder sb2 = new StringBuilder();
                    GroupBlacklistFragment groupBlacklistFragment2 = GroupBlacklistFragment.this;
                    if (!admin2.f) {
                        i = R.string.added_by_m;
                    }
                    u2.university = sb2.append(groupBlacklistFragment2.getString(i, new Object[]{admin2.fullName})).append("\n").append(TimeUtils.langDate(u2.extra.getInt("ban_date"))).toString();
                    int i2 = 0;
                    while (true) {
                        if (i2 >= GroupBlacklistFragment.this.data.size()) {
                            break;
                        }
                        if (((UserProfile) GroupBlacklistFragment.this.data.get(i2)).uid == u2.uid) {
                            GroupBlacklistFragment.this.data.set(i2, u2);
                            break;
                        }
                        i2++;
                    }
                    GroupBlacklistFragment.this.updateList();
                    return;
                }
                return;
            }
            if (GroupsAdmin.ACTION_BAN_REMOVED.equals(intent.getAction())) {
                int id3 = intent.getIntExtra("group_id", 0);
                if (id3 == GroupBlacklistFragment.this.getArguments().getInt("id")) {
                    int uid = intent.getIntExtra("user_id", 0);
                    Iterator it2 = GroupBlacklistFragment.this.data.iterator();
                    while (true) {
                        if (!it2.hasNext()) {
                            break;
                        }
                        UserProfile p = (UserProfile) it2.next();
                        if (p.uid == uid) {
                            GroupBlacklistFragment.this.data.remove(p);
                            break;
                        }
                    }
                    GroupBlacklistFragment.this.updateList();
                }
            }
        }
    };

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        IntentFilter filter = new IntentFilter();
        filter.addAction(GroupsAdmin.ACTION_BAN_ADDED);
        filter.addAction(GroupsAdmin.ACTION_BAN_CHANGED);
        filter.addAction(GroupsAdmin.ACTION_BAN_REMOVED);
        LocalBroadcastManager.getInstance(VKApplication.context).registerReceiver(this.receiver, filter);
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        LocalBroadcastManager.getInstance(VKApplication.context).unregisterReceiver(this.receiver);
    }

    @Override // com.vkontakte.android.fragments.AbsUserListFragment, com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        if (!getArguments().getBoolean("_split")) {
            setTitle(R.string.group_blacklist);
        }
    }

    @Override // com.vkontakte.android.fragments.groupadmin.AbsAdminUserListFragment
    protected void onItemButtonClick(int pos, View button) {
        Bundle args = new Bundle();
        args.putInt("id", getArguments().getInt("id"));
        args.putParcelable(Scopes.PROFILE, (Parcelable) this.data.get(pos));
        BannedUserSettingsFragment.open(args, getActivity());
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        new GroupsGetBanned(getArguments().getInt("id"), offset, count).setCallback(new SimpleListCallback<UserProfile>(this) { // from class: com.vkontakte.android.fragments.groupadmin.GroupBlacklistFragment.2
            @Override // com.vkontakte.android.api.SimpleListCallback, com.vkontakte.android.api.Callback
            public void success(VKList<UserProfile> users) {
                for (UserProfile u : users) {
                    UserProfile admin = (UserProfile) u.extra.getParcelable("ban_admin");
                    u.university = GroupBlacklistFragment.this.getString(admin.f ? R.string.added_by_f : R.string.added_by_m, new Object[]{admin.fullName}) + "\n" + TimeUtils.langDate(u.extra.getInt("ban_date"));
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

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected String getEmptyText() {
        return getString(R.string.group_blacklist_empty);
    }
}
