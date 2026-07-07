package com.vkontakte.android.fragments.userlist;

import com.vkontakte.android.api.SimpleListCallback;
import com.vkontakte.android.api.wall.LikesGetList;
import com.vkontakte.android.fragments.AbsUserListFragment;

/* JADX INFO: loaded from: classes.dex */
public class LikesUserListFragment extends AbsUserListFragment {
    @Override // com.vkontakte.android.fragments.AbsUserListFragment
    protected boolean hasExtended() {
        return false;
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        this.currentRequest = new LikesGetList(getArguments().getInt("ltype", 0), getArguments().getInt("lptype", 0), getArguments().getInt("oid", 0), getArguments().getInt("item_id", 0), offset, count, getArguments().getBoolean("friends_only"), getArguments().getString("filter")).setCallback(new SimpleListCallback(this)).exec(getActivity());
    }
}
