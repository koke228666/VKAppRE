package com.vkontakte.android.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class AlwaysSelectedTextView extends TextView {
    public AlwaysSelectedTextView(Context context) {
        super(context);
    }

    public AlwaysSelectedTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public AlwaysSelectedTextView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    @Override // android.view.View
    public boolean isSelected() {
        return true;
    }
}
