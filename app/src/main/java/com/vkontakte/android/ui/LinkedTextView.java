package com.vkontakte.android.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class LinkedTextView extends TextView {
    private ClickableLinksDelegate delegate;

    public LinkedTextView(Context context) {
        super(context);
        this.delegate = new ClickableLinksDelegate(this);
    }

    public LinkedTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.delegate = new ClickableLinksDelegate(this);
    }

    public LinkedTextView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.delegate = new ClickableLinksDelegate(this);
    }

    @Override // android.widget.TextView, android.view.View
    public boolean onTouchEvent(MotionEvent ev) {
        if (this.delegate.onTouch(ev)) {
            return true;
        }
        return super.onTouchEvent(ev);
    }

    @Override // android.widget.TextView, android.view.View
    public void onDraw(Canvas c) {
        super.onDraw(c);
        this.delegate.onDraw(c);
    }
}
