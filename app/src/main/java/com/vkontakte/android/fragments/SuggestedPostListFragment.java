package com.vkontakte.android.fragments;

import android.app.Activity;
import com.vkontakte.android.R;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.wall.WallGet;

/* JADX INFO: loaded from: classes.dex */
public class SuggestedPostListFragment extends PostListFragment {
    private int uid;

    @Override // com.vkontakte.android.fragments.PostListFragment, com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        this.uid = getArguments().getInt("owner_id", 0);
        setTitle(R.string.suggested_posts_title);
        super.onAttach(act);
    }

    @Override // com.vkontakte.android.fragments.PostListFragment
    protected String getReferer() {
        return "postponed";
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        this.currentRequest = new WallGet(this.uid, offset, count, "suggests").setCallback(new SimpleCallback<WallGet.Result>(this) { // from class: com.vkontakte.android.fragments.SuggestedPostListFragment.1
            @Override // com.vkontakte.android.api.Callback
            public void success(WallGet.Result res) {
                SuggestedPostListFragment.this.onDataLoaded(res.news, res.news.size() > 0);
            }
        }).exec(getActivity());
    }

    @Override // com.vkontakte.android.fragments.PostListFragment, com.vkontakte.android.fragments.BaseListFragment
    protected String getEmptyText() {
        return getString(R.string.no_suggested_posts);
    }
}
