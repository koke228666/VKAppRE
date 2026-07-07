package com.vkontakte.android.photopicker.view;

import android.content.Context;
import android.graphics.Canvas;
import android.support.v4.view.ViewPager;
import android.util.AttributeSet;
import android.view.MotionEvent;

/* JADX INFO: loaded from: classes.dex */
public class VkViewPager extends ViewPager {
    private boolean isPagingEnabled;
    private float mTranslationY;

    public VkViewPager(Context context) {
        super(context);
        this.isPagingEnabled = true;
        this.mTranslationY = 0.0f;
    }

    public VkViewPager(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.isPagingEnabled = true;
        this.mTranslationY = 0.0f;
    }

    @Override // android.support.v4.view.ViewPager, android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        return this.isPagingEnabled && super.onTouchEvent(event);
    }

    @Override // android.support.v4.view.ViewPager, android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent event) {
        return this.isPagingEnabled && super.onInterceptTouchEvent(event);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        canvas.translate(0.0f, this.mTranslationY);
        super.dispatchDraw(canvas);
    }

    public void setPermanentTranslation(float aTranslationY) {
        this.mTranslationY = aTranslationY;
        invalidate();
    }

    public void setPagingEnabled(boolean b) {
        this.isPagingEnabled = b;
    }
}
