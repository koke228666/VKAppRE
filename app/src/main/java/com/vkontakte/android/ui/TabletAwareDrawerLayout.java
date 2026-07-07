package com.vkontakte.android.ui;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.preference.PreferenceManager;
import android.support.v4.widget.DrawerLayout;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import com.vkontakte.android.api.APIRequest;

/* JADX INFO: loaded from: classes.dex */
public class TabletAwareDrawerLayout extends DrawerLayout {
    private static final int DEFAULT_SCRIM_COLOR = -1728053248;
    private Drawable actionBarBg;
    private OnFixedStateChangedListener listener;
    private boolean showFixed;
    private int topInset;

    public interface OnFixedStateChangedListener {
        void onFixedStateChanged(boolean z);
    }

    public TabletAwareDrawerLayout(Context context) {
        super(context);
        this.showFixed = false;
        this.topInset = 0;
        this.actionBarBg = null;
        init();
    }

    public TabletAwareDrawerLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.showFixed = false;
        this.topInset = 0;
        this.actionBarBg = null;
        init();
    }

    public TabletAwareDrawerLayout(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.showFixed = false;
        this.topInset = 0;
        this.actionBarBg = null;
        init();
    }

    private void init() {
    }

    @Override // android.support.v4.widget.DrawerLayout, android.view.View
    public void onMeasure(int wms, int hms) {
        int w = View.MeasureSpec.getSize(wms);
        int h = View.MeasureSpec.getSize(hms);
        int scrSize = getResources().getConfiguration().screenLayout & 15;
        int ww = getResources().getConfiguration().screenWidthDp;
        int wh = getResources().getConfiguration().screenHeightDp;
        boolean newShowFixed = ww > wh && (scrSize == 4 || (scrSize == 3 && PreferenceManager.getDefaultSharedPreferences(getContext()).getBoolean("forceTabletUI", false)));
        if (this.showFixed != newShowFixed) {
            this.showFixed = newShowFixed;
            if (this.listener != null) {
                this.listener.onFixedStateChanged(newShowFixed);
            }
        }
        if (this.showFixed) {
            View content = getChildAt(0);
            View menu = getChildAt(1);
            DrawerLayout.LayoutParams mlp = (DrawerLayout.LayoutParams) menu.getLayoutParams();
            menu.measure(mlp.width | APIRequest.ERROR_FLAG_LOCALIZED, 1073741824 | h);
            content.measure((w - menu.getMeasuredWidth()) | APIRequest.ERROR_FLAG_LOCALIZED, 1073741824 | h);
            setMeasuredDimension(w, h);
            menu.setVisibility(0);
            setScrimColor(0);
            return;
        }
        super.onMeasure(wms, hms);
        setScrimColor(DEFAULT_SCRIM_COLOR);
    }

    @Override // android.support.v4.widget.DrawerLayout, android.view.ViewGroup, android.view.View
    public void onLayout(boolean changed, int left, int top, int right, int bottom) {
        if (this.showFixed) {
            View content = getChildAt(0);
            View menu = getChildAt(1);
            menu.layout(0, 0, menu.getMeasuredWidth(), menu.getMeasuredHeight());
            content.layout(menu.getMeasuredWidth(), 0, right, content.getMeasuredHeight());
            return;
        }
        super.onLayout(changed, left, top, right, bottom);
    }

    @Override // android.support.v4.widget.DrawerLayout, android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (this.showFixed) {
            return false;
        }
        return super.onInterceptTouchEvent(ev);
    }

    @Override // android.support.v4.widget.DrawerLayout, android.view.View
    public boolean onTouchEvent(MotionEvent ev) {
        if (this.showFixed) {
            return false;
        }
        return super.onTouchEvent(ev);
    }

    @Override // android.support.v4.widget.DrawerLayout
    public void closeDrawers() {
        if (!this.showFixed) {
            super.closeDrawers();
        }
    }

    public boolean isShownFixed() {
        return this.showFixed;
    }

    public void setOnFixedStateChangedListener(OnFixedStateChangedListener l) {
        this.listener = l;
    }
}
