package com.vkontakte.android.fragments.userlist;

import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.places.PlacesGetCheckinProfiles;
import com.vkontakte.android.data.VKList;
import com.vkontakte.android.fragments.AbsUserListFragment;

/* JADX INFO: loaded from: classes.dex */
public class CheckinsListFragment extends AbsUserListFragment {
    private int offset;

    @Override // com.vkontakte.android.fragments.AbsUserListFragment
    protected boolean hasExtended() {
        return false;
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int _offset, int count) {
        this.currentRequest = new PlacesGetCheckinProfiles(getArguments().getInt("place_id"), _offset == 0 ? 0 : this.offset, count).setCallback(new SimpleCallback<PlacesGetCheckinProfiles.Result>(this) { // from class: com.vkontakte.android.fragments.userlist.CheckinsListFragment.1
            @Override // com.vkontakte.android.api.Callback
            public void success(PlacesGetCheckinProfiles.Result r) {
                CheckinsListFragment.this.offset = r.newOffset;
                CheckinsListFragment.this.onDataLoaded((VKList) r.users);
            }
        }).exec(getActivity());
    }
}
