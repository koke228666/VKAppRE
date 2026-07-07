package com.vkontakte.android.fragments;

import android.app.Activity;
import com.vkontakte.android.R;
import com.vkontakte.android.api.FriendRequest;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.friends.FriendsGetRequests;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class SuggestedFriendsFragment extends AbsFriendRequestsFragment {
    @Override // com.vkontakte.android.fragments.AbsFriendRequestsFragment, com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        setTitle(R.string.friends_recommend);
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        this.currentRequest = new FriendsGetRequests(offset, count, true).setCallback(new SimpleCallback<ArrayList<FriendRequest>>(this) { // from class: com.vkontakte.android.fragments.SuggestedFriendsFragment.1
            @Override // com.vkontakte.android.api.Callback
            public void success(ArrayList<FriendRequest> reqs) {
                SuggestedFriendsFragment.this.onDataLoaded(reqs, reqs.size() > 0);
            }
        }).exec(getActivity());
    }

    @Override // com.vkontakte.android.fragments.AbsFriendRequestsFragment
    protected CharSequence getRequestAcceptedText() {
        return getString(R.string.friend_req_sent);
    }
}
