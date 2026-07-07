package com.vkontakte.android.photopicker.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.GridView;
import com.vkontakte.android.photopicker.controller.SelectionContext;
import com.vkontakte.android.photopicker.events.NotificationCenter;

/* JADX INFO: loaded from: classes.dex */
public class VkGridView extends GridView {
    public VkGridView(Context context) {
        super(context);
    }

    public VkGridView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public VkGridView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    @Override // android.widget.AbsListView, android.view.View
    public void onOverScrolled(int scrollX, int scrollY, boolean clampedX, boolean clampedY) {
        super.onOverScrolled(scrollX, scrollY, clampedX, clampedY);
        NotificationCenter.getInstance().fireEvent(5, new Object[]{Integer.valueOf(scrollX), Integer.valueOf(scrollY), Boolean.valueOf(clampedX), Boolean.valueOf(clampedY)});
    }

    @Override // android.widget.AbsListView, android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case 0:
                if (!SelectionContext.getInstance().getIsInSelectionMode() && SelectionContext.getInstance().getScrollEnabled()) {
                    break;
                }
                break;
        }
        return super.onTouchEvent(event);
    }

    @Override // android.widget.AbsListView, android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent event) {
        if (SelectionContext.getInstance().getIsInSelectionMode() || !SelectionContext.getInstance().getScrollEnabled()) {
            return false;
        }
        return super.onInterceptTouchEvent(event);
    }
}
