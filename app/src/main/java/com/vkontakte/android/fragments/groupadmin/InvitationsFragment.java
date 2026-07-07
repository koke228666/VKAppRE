package com.vkontakte.android.fragments.groupadmin;

import android.view.View;
import android.widget.ImageView;
import com.vkontakte.android.Global;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.SimpleListCallback;
import com.vkontakte.android.api.groups.GroupsGetInvitedUsers;
import com.vkontakte.android.api.groups.GroupsRemoveUser;

/* JADX INFO: loaded from: classes.dex */
public class InvitationsFragment extends AbsAdminUserListFragment {
    @Override // com.vkontakte.android.fragments.groupadmin.AbsAdminUserListFragment
    protected void onItemButtonClick(int pos, View button) {
        final UserProfile user = (UserProfile) this.data.get(pos);
        new GroupsRemoveUser(getArguments().getInt("id"), user.uid).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.groupadmin.InvitationsFragment.1
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                InvitationsFragment.this.data.remove(user);
                InvitationsFragment.this.updateList();
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        new GroupsGetInvitedUsers(getArguments().getInt("id"), offset, count).setCallback(new SimpleListCallback(this)).exec(getActivity());
    }

    @Override // com.vkontakte.android.fragments.groupadmin.AbsAdminUserListFragment
    protected void modifyItemLayout(View item) {
        ((ImageView) item.findViewById(R.id.flist_item_online)).setImageResource(R.drawable.ic_list_remove);
        item.findViewById(R.id.flist_item_online).setPadding(Global.scale(10.0f), 0, Global.scale(10.0f), 0);
    }
}
