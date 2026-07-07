package com.vkontakte.android.fragments;

import android.view.View;
import android.widget.AdapterView;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.VideoFile;
import com.vkontakte.android.api.video.VideoGet;

/* JADX INFO: loaded from: classes.dex */
public class FaveVideoListFragment extends AbsVideoListFragment {
    @Override // com.vkontakte.android.fragments.AbsVideoListFragment
    protected String getReferer() {
        return "news";
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        this.currentRequest = new VideoGet(0, offset, count, -1002, false).setCallback(new SimpleCallback<VideoGet.Result>(this) { // from class: com.vkontakte.android.fragments.FaveVideoListFragment.1
            @Override // com.vkontakte.android.api.Callback
            public void success(VideoGet.Result result) {
                FaveVideoListFragment.this.onDataLoaded(result.list, result.list.size() > 0);
            }
        }).exec(getActivity());
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> aview, View view, int pos, long id) {
        openVideoComments((VideoFile) this.data.get(pos));
    }
}
