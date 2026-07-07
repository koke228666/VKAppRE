package com.vkontakte.android.photopicker.photoview.scrollerproxy;

import android.annotation.TargetApi;
import android.content.Context;

/* JADX INFO: loaded from: classes.dex */
@TargetApi(14)
public class IcsScroller extends GingerScroller {
    public IcsScroller(Context context) {
        super(context);
    }

    @Override // com.vkontakte.android.photopicker.photoview.scrollerproxy.GingerScroller, com.vkontakte.android.photopicker.photoview.scrollerproxy.ScrollerProxy
    public boolean computeScrollOffset() {
        return this.mScroller.computeScrollOffset();
    }
}
