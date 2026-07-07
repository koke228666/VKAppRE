package com.vkontakte.android.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.os.Build;
import android.util.AttributeSet;
import android.widget.ImageView;
import com.vkontakte.android.Log;

/* JADX INFO: loaded from: classes.dex */
public class AnimatingImageView extends ImageView {
    long start;

    public AnimatingImageView(Context context) {
        super(context);
        this.start = 0L;
    }

    public AnimatingImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.start = 0L;
    }

    public AnimatingImageView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.start = 0L;
    }

    @Override // android.widget.ImageView, android.view.View
    public void onDraw(Canvas c) {
        if (this.start == 0) {
            this.start = System.currentTimeMillis();
        }
        getDrawable().setLevel(((int) ((System.currentTimeMillis() - this.start) * 3)) % 10000);
        super.onDraw(c);
        if (Build.VERSION.SDK_INT >= 11) {
            invalidate();
            return;
        }
        if (getDrawable().getClass().getName().contains("Rotate")) {
            try {
                if (!((Boolean) getDrawable().getClass().getMethod("isRunning", new Class[0]).invoke(getDrawable(), new Object[0])).booleanValue()) {
                    getDrawable().getClass().getMethod("start", new Class[0]).invoke(getDrawable(), new Object[0]);
                }
            } catch (Exception x) {
                Log.w("vk", x);
            }
        }
    }
}
