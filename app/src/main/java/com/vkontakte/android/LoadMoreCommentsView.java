package com.vkontakte.android;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.FrameLayout;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class LoadMoreCommentsView extends FrameLayout {
    public LoadMoreCommentsView(Context context) {
        super(context);
    }

    public LoadMoreCommentsView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void showProgress(boolean show) {
        findViewById(R.id.loadmore_progress).setVisibility(show ? 0 : 4);
        findViewById(R.id.loadmore_text).setVisibility(show ? 4 : 0);
    }

    public void setNumComments(int n) {
        ((TextView) findViewById(R.id.loadmore_text)).setText(getResources().getQuantityString(R.plurals.wallview_comments, n, Integer.valueOf(n)));
    }
}
