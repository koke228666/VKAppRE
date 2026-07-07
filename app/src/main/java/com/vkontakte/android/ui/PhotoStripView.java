package com.vkontakte.android.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import com.vkontakte.android.Global;
import com.vkontakte.android.R;

/* JADX INFO: loaded from: classes.dex */
public class PhotoStripView extends View {
    private Bitmap[] bmps;
    private GestureDetector.SimpleOnGestureListener gListener;
    private GestureDetector gestureDetector;
    private OnPhotoClickListener listener;
    private float offset;
    private int padding;
    private Paint paint;
    private Drawable placeholder;

    public interface OnPhotoClickListener {
        void onPhotoClick(PhotoStripView photoStripView, int i);
    }

    public PhotoStripView(Context context) {
        super(context);
        this.bmps = new Bitmap[]{null, null, null};
        this.padding = Global.scale(3.0f);
        this.gListener = new GestureDetector.SimpleOnGestureListener() { // from class: com.vkontakte.android.ui.PhotoStripView.1
            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
            public boolean onSingleTapUp(MotionEvent ev) {
                int index = Math.round(ev.getX() / (PhotoStripView.this.getHeight() + PhotoStripView.this.padding));
                if (index < PhotoStripView.this.bmps.length) {
                    PhotoStripView.this.playSoundEffect(0);
                    if (PhotoStripView.this.listener != null) {
                        PhotoStripView.this.listener.onPhotoClick(PhotoStripView.this, index);
                        return true;
                    }
                    return true;
                }
                return true;
            }
        };
        this.offset = 0.0f;
        init();
    }

    public PhotoStripView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.bmps = new Bitmap[]{null, null, null};
        this.padding = Global.scale(3.0f);
        this.gListener = new GestureDetector.SimpleOnGestureListener() { // from class: com.vkontakte.android.ui.PhotoStripView.1
            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
            public boolean onSingleTapUp(MotionEvent ev) {
                int index = Math.round(ev.getX() / (PhotoStripView.this.getHeight() + PhotoStripView.this.padding));
                if (index < PhotoStripView.this.bmps.length) {
                    PhotoStripView.this.playSoundEffect(0);
                    if (PhotoStripView.this.listener != null) {
                        PhotoStripView.this.listener.onPhotoClick(PhotoStripView.this, index);
                        return true;
                    }
                    return true;
                }
                return true;
            }
        };
        this.offset = 0.0f;
        init();
    }

    public PhotoStripView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.bmps = new Bitmap[]{null, null, null};
        this.padding = Global.scale(3.0f);
        this.gListener = new GestureDetector.SimpleOnGestureListener() { // from class: com.vkontakte.android.ui.PhotoStripView.1
            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
            public boolean onSingleTapUp(MotionEvent ev) {
                int index = Math.round(ev.getX() / (PhotoStripView.this.getHeight() + PhotoStripView.this.padding));
                if (index < PhotoStripView.this.bmps.length) {
                    PhotoStripView.this.playSoundEffect(0);
                    if (PhotoStripView.this.listener != null) {
                        PhotoStripView.this.listener.onPhotoClick(PhotoStripView.this, index);
                        return true;
                    }
                    return true;
                }
                return true;
            }
        };
        this.offset = 0.0f;
        init();
    }

    private void init() {
        this.paint = new Paint();
        this.paint.setFilterBitmap(true);
        this.placeholder = getResources().getDrawable(R.drawable.user_placeholder);
        this.gestureDetector = new GestureDetector(getContext(), this.gListener);
    }

    public void setCount(int count) {
        this.bmps = new Bitmap[count];
    }

    public void setBitmap(int pos, Bitmap bmp) {
        if (pos >= 0 && pos < this.bmps.length) {
            this.bmps[pos] = bmp;
            invalidate();
        }
    }

    public void setOffset(float offset) {
        this.offset = offset;
        invalidate();
    }

    public float getOffset() {
        return this.offset;
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent ev) {
        if (this.listener == null) {
            return super.onTouchEvent(ev);
        }
        this.gestureDetector.onTouchEvent(ev);
        return true;
    }

    public void setListener(OnPhotoClickListener l) {
        this.listener = l;
    }

    @Override // android.view.View
    public void onDraw(Canvas c) {
        super.onDraw(c);
        int size = getHeight();
        for (int i = 0; i < this.bmps.length; i++) {
            Bitmap bmp = this.bmps[i];
            Rect dest = new Rect((size * i) + (this.padding * i), 0, (size * i) + (this.padding * i) + size, size);
            dest.offset(-Math.round(this.offset * (this.padding + size)), 0);
            if (bmp != null) {
                c.drawBitmap(bmp, (Rect) null, dest, this.paint);
            } else {
                this.placeholder.setBounds(dest);
                this.placeholder.draw(c);
            }
        }
    }
}
