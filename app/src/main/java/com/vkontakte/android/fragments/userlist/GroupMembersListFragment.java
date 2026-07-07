package com.vkontakte.android.fragments.userlist;

import com.vkontakte.android.api.SimpleListCallback;
import com.vkontakte.android.api.groups.GroupsGetMembers;
import com.vkontakte.android.fragments.AbsUserListFragment;

/* JADX INFO: loaded from: classes.dex */
public class GroupMembersListFragment extends AbsUserListFragment {
    @Override // com.vkontakte.android.fragments.AbsUserListFragment
    protected boolean hasExtended() {
        return false;
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        String filter = null;
        if (getArguments() != null) {
            filter = getArguments().getString("filter");
        }
        this.currentRequest = new GroupsGetMembers(getArguments().getInt("gid", 0), offset, count, filter).setCallback(new SimpleListCallback(this)).exec(getActivity());
    }
}
