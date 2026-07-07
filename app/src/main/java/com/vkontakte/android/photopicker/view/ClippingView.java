package com.vkontakte.android.photopicker.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.View;
import com.vkontakte.android.photopicker.core.Logger;

/* JADX INFO: loaded from: classes.dex */
public class ClippingView extends View {
    private Bitmap bmp;
    private int clipBottom;
    private int clipLeft;
    private int clipRight;
    private int clipTop;
    private OnDrawListener drawListener;
    private final Rect drawRect;
    private final Paint paint;

    public interface OnDrawListener {
        void onDraw();
    }

    public ClippingView(Context context) {
        super(context);
        this.paint = new Paint();
        this.paint.setFilterBitmap(true);
        this.drawRect = new Rect();
    }

    public int getClipBottom() {
        return this.clipBottom;
    }

    public int getClipHorizontal() {
        return this.clipRight;
    }

    public int getClipLeft() {
        return this.clipLeft;
    }

    public int getClipRight() {
        return this.clipRight;
    }

    public int getClipTop() {
        return this.clipTop;
    }

    @Override // android.view.View
    public void onDraw(Canvas canvas) {
        if (this.bmp != null) {
            if (this.drawListener != null && getScaleY() != 1.0f) {
                this.drawListener.onDraw();
            }
            canvas.save();
            canvas.clipRect(this.clipLeft / getScaleY(), this.clipTop / getScaleY(), getWidth() - (this.clipRight / getScaleY()), getHeight() - (this.clipBottom / getScaleY()));
            this.drawRect.set(0, 0, getWidth(), getHeight());
            try {
                canvas.drawBitmap(this.bmp, (Rect) null, this.drawRect, this.paint);
            } catch (Exception e) {
                Logger.e("ClippingImageView", e);
            }
            canvas.restore();
        }
    }

    public void setClipBottom(int value) {
        this.clipBottom = value;
        invalidate();
    }

    public void setClipHorizontal(int value) {
        this.clipRight = value;
        this.clipLeft = value;
        invalidate();
    }

    public void setClipLeft(int value) {
        this.clipLeft = value;
        invalidate();
    }

    public void setClipRight(int value) {
        this.clipRight = value;
        invalidate();
    }

    public void setClipTop(int value) {
        this.clipTop = value;
        invalidate();
    }

    public void setClipVertical(int value) {
        this.clipBottom = value;
        this.clipTop = value;
        invalidate();
    }

    public void setImageBitmap(Bitmap bitmap) {
        this.bmp = bitmap;
        invalidate();
    }

    public void setOnDrawListener(OnDrawListener listener) {
        this.drawListener = listener;
    }
}
