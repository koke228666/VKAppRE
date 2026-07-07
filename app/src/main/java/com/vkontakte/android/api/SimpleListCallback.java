package com.vkontakte.android.api;

import com.vkontakte.android.data.VKList;
import com.vkontakte.android.fragments.PreloadingListFragment;

/* JADX INFO: loaded from: classes.dex */
public class SimpleListCallback<S> extends SimpleCallback<VKList<S>> {
    public SimpleListCallback(PreloadingListFragment<S> fragment) {
        super(fragment);
    }

    @Override // com.vkontakte.android.api.Callback
    public void success(VKList<S> result) {
        ((PreloadingListFragment) this.fragment).onDataLoaded((VKList) result);
    }
}
