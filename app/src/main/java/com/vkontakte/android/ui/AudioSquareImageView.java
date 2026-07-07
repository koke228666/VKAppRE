package com.vkontakte.android.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import com.vkontakte.android.R;

/* JADX INFO: loaded from: classes.dex */
public class AudioSquareImageView extends ImageView {
    private int opB;
    private int opL;
    private int opR;
    private int opT;
    private Drawable overlay;
    private int padding;

    public AudioSquareImageView(Context context) {
        super(context);
        this.opL = -1;
        init();
    }

    public AudioSquareImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.opL = -1;
        init();
    }

    public AudioSquareImageView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.opL = -1;
        init();
    }

    private void init() {
        this.overlay = getResources().getDrawable(R.drawable.aplayer_cover_border);
        Rect pad = new Rect();
        this.overlay.getPadding(pad);
        setPadding(pad.left, pad.top, pad.right, pad.bottom);
    }

    @Override // android.widget.ImageView, android.view.View
    public void onMeasure(int wms, int hms) {
        AlbumScrollView sv = (AlbumScrollView) ((View) getParent()).getParent();
        int sh = View.MeasureSpec.getSize(sv.heightMSpec) - sv.getChildAt(0).getPaddingTop();
        int sw = View.MeasureSpec.getSize(sv.widthMSpec);
        if (this.opL == -1) {
            this.opL = getPaddingLeft();
            this.opR = getPaddingRight();
            this.opT = getPaddingTop();
            this.opB = getPaddingBottom();
        }
        if (sh < sw) {
            setMeasuredDimension(sh, sh);
            this.padding = 0;
        } else {
            setMeasuredDimension(sw, sh);
            this.padding = (sh - sw) / 2;
        }
        setPadding(this.opL, this.opT + this.padding, this.opR, this.opB + this.padding);
    }

    @Override // android.widget.ImageView, android.view.View
    public void onDraw(Canvas c) {
        c.save();
        c.clipRect(new Rect(getPaddingLeft(), getPaddingTop(), getWidth() - getPaddingRight(), getHeight() - getPaddingBottom()));
        try {
            super.onDraw(c);
        } catch (Exception e) {
        }
        c.restore();
        this.overlay.setBounds(0, getPaddingTop() - this.opT, getWidth(), getHeight() - (getPaddingBottom() - this.opB));
        this.overlay.draw(c);
    }
}
