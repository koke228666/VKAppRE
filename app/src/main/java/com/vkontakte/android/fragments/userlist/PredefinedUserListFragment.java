package com.vkontakte.android.fragments.userlist;

import com.vkontakte.android.fragments.AbsUserListFragment;

/* JADX INFO: loaded from: classes.dex */
public class PredefinedUserListFragment extends AbsUserListFragment {
    @Override // com.vkontakte.android.fragments.AbsUserListFragment
    protected boolean hasExtended() {
        return getArguments().getBoolean("extended");
    }

    /* JADX WARN: Type inference incomplete: some casts might be missing */
    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int i, int i2) {
        onDataLoaded(getArguments().getParcelableArrayList("users"), false);
        this.data.addAll(this.preloadedData);
        this.preloadedData.clear();
    }
}
