package com.vkontakte.android.fragments;

import com.facebook.AppEventsConstants;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.R;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.newsfeed.NewsfeedGet;
import com.vkontakte.android.data.VKFromList;

/* JADX INFO: loaded from: classes.dex */
public class PhotoNewsFragment extends PostListFragment {
    private String from;

    @Override // com.vkontakte.android.fragments.PostListFragment
    protected String getReferer() {
        return "";
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        this.currentRequest = new NewsfeedGet(offset == 0 ? AppEventsConstants.EVENT_PARAM_VALUE_NO : this.from, count, true, 0).setCallback(new SimpleCallback<VKFromList<NewsEntry>>(this) { // from class: com.vkontakte.android.fragments.PhotoNewsFragment.1
            @Override // com.vkontakte.android.api.Callback
            public void success(VKFromList<NewsEntry> news) {
                PhotoNewsFragment.this.from = news.from();
                PhotoNewsFragment.this.onDataLoaded(news, PhotoNewsFragment.this.from != null && PhotoNewsFragment.this.from.length() > 0);
            }
        }).exec(getActivity());
    }

    @Override // com.vkontakte.android.fragments.PostListFragment
    protected boolean isPhotosMode() {
        return true;
    }

    @Override // com.vkontakte.android.fragments.PostListFragment, com.vkontakte.android.fragments.BaseListFragment
    protected String getEmptyText() {
        return getString(R.string.no_news_photos);
    }
}
