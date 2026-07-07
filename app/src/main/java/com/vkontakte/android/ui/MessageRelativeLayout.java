package com.vkontakte.android.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.RelativeLayout;

/* JADX INFO: loaded from: classes.dex */
public class MessageRelativeLayout extends RelativeLayout {
    public MessageRelativeLayout(Context context) {
        super(context);
    }

    public MessageRelativeLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public MessageRelativeLayout(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (isEnabled()) {
            return super.dispatchTouchEvent(ev);
        }
        return false;
    }
}
