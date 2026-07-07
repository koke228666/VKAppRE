package com.vkontakte.android.fragments;

import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.newsfeed.NewsfeedGetComments;
import com.vkontakte.android.data.VKFromList;

/* JADX INFO: loaded from: classes.dex */
public class CommentsPostListFragment extends PostListFragment {
    private String from = "";

    @Override // com.vkontakte.android.fragments.PostListFragment
    protected String getReferer() {
        return "news";
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        this.currentRequest = new NewsfeedGetComments(offset == 0 ? "" : this.from, count).setCallback(new SimpleCallback<VKFromList<NewsEntry>>(this) { // from class: com.vkontakte.android.fragments.CommentsPostListFragment.1
            @Override // com.vkontakte.android.api.Callback
            public void success(VKFromList<NewsEntry> news) {
                CommentsPostListFragment.this.from = news.from();
                CommentsPostListFragment.this.onDataLoaded(news, CommentsPostListFragment.this.from != null && CommentsPostListFragment.this.from.length() > 0);
            }
        }).exec(getActivity());
    }

    @Override // com.vkontakte.android.fragments.PostListFragment
    protected boolean isFeedbackStyle() {
        return true;
    }

    @Override // com.vkontakte.android.fragments.PostListFragment
    protected boolean canUnsubscribe() {
        return true;
    }
}
