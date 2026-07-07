package com.vkontakte.android.fragments;

import android.os.Bundle;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.fave.FaveGetPosts;
import com.vkontakte.android.data.VKList;

/* JADX INFO: loaded from: classes.dex */
public class FavePostListFragment extends PostListFragment {
    @Override // com.vkontakte.android.fragments.PostListFragment, android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle s) {
        super.onCreate(s);
        setRefreshEnabled(false);
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, final int count) {
        int offset2 = offset == 0 ? 0 : this.offset;
        this.currentRequest = new FaveGetPosts(offset2, count).setCallback(new SimpleCallback<VKList<NewsEntry>>(this) { // from class: com.vkontakte.android.fragments.FavePostListFragment.1
            @Override // com.vkontakte.android.api.Callback
            public void success(VKList<NewsEntry> news) {
                FavePostListFragment.this.offset += count;
                FavePostListFragment.this.onDataLoaded(news, news.size() > 0);
            }
        }).exec(getActivity());
    }

    @Override // com.vkontakte.android.fragments.PostListFragment
    protected String getReferer() {
        return "fave";
    }
}
