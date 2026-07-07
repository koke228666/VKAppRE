package com.vkontakte.android.fragments.userlist;

import com.vkontakte.android.api.SimpleListCallback;
import com.vkontakte.android.api.polls.PollsGetVoters;
import com.vkontakte.android.fragments.AbsUserListFragment;

/* JADX INFO: loaded from: classes.dex */
public class PollVotersListFragment extends AbsUserListFragment {
    @Override // com.vkontakte.android.fragments.AbsUserListFragment
    protected boolean hasExtended() {
        return false;
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        this.currentRequest = new PollsGetVoters(getArguments().getInt("oid", 0), getArguments().getInt("poll_id", 0), getArguments().getInt("answer_id", 0), offset, count).setCallback(new SimpleListCallback(this)).exec(getActivity());
    }
}
