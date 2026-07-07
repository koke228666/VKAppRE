package com.vkontakte.android.fragments.userlist;

import com.vkontakte.android.api.SimpleListCallback;
import com.vkontakte.android.api.users.UsersGetSubscriptions;
import com.vkontakte.android.fragments.AbsUserListFragment;
import com.vkontakte.android.fragments.GiftCategoryFragment;

/* JADX INFO: loaded from: classes.dex */
public class SubscriptionsUserListFragment extends AbsUserListFragment {
    @Override // com.vkontakte.android.fragments.AbsUserListFragment
    protected boolean hasExtended() {
        return false;
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        this.currentRequest = new UsersGetSubscriptions(getArguments().getInt(GiftCategoryFragment.Extra.User, 0), offset, count).setCallback(new SimpleListCallback(this)).exec(getActivity());
    }
}
