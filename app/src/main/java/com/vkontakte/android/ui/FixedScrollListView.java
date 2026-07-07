package com.vkontakte.android.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.ListView;

/* JADX INFO: loaded from: classes.dex */
public class FixedScrollListView extends ListView {
    private static final int SCROLLBAR_SIZE = 200;

    public FixedScrollListView(Context context) {
        super(context);
    }

    public FixedScrollListView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public FixedScrollListView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    @Override // android.widget.AbsListView, android.view.View
    public int computeVerticalScrollExtent() {
        if (super.computeVerticalScrollExtent() < super.computeVerticalScrollRange()) {
            return 200;
        }
        return super.computeVerticalScrollExtent();
    }

    @Override // android.widget.AbsListView, android.view.View
    public int computeVerticalScrollOffset() {
        int maxscroll = (super.computeVerticalScrollRange() - super.computeVerticalScrollExtent()) - 100;
        int offset = Math.max(super.computeVerticalScrollOffset(), 0);
        float scp = offset / maxscroll;
        return (int) ((super.computeVerticalScrollRange() - 200) * scp);
    }
}
