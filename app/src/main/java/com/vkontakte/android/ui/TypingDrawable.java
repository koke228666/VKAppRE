package com.vkontakte.android.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.view.animation.Interpolator;

/* JADX INFO: loaded from: classes.dex */
public class TypingDrawable extends Drawable {
    private static final float DIVIDER = 0.38f;
    private static final float DURATION = 1500.0f;
    private static final Interpolator INTERPOLATOR = new Interpolator() { // from class: com.vkontakte.android.ui.TypingDrawable.1
        @Override // android.animation.TimeInterpolator
        public float getInterpolation(float input) {
            return Math.min(1.5f * input, 1.0f);
        }
    };
    private final Bitmap mBitmap;
    private final float mBitmapRatio;
    private final Paint mPaint = new Paint(6);
    private final Rect mBounds = new Rect();
    private boolean mAnimating = false;
    private long mStartTime = 0;

    public TypingDrawable(Context context, int typingImage) {
        this.mBitmap = ((BitmapDrawable) context.getResources().getDrawable(typingImage)).getBitmap();
        this.mBitmapRatio = this.mBitmap.getWidth() / this.mBitmap.getHeight();
    }

    @Override // android.graphics.drawable.Drawable
    protected void onBoundsChange(Rect bounds) {
        float newHeight;
        float newWidth;
        super.onBoundsChange(bounds);
        float rectRatio = bounds.width() / bounds.height();
        if (this.mBitmapRatio > rectRatio) {
            float scaleFactor = bounds.width() / this.mBitmap.getWidth();
            newWidth = Math.min(this.mBitmap.getWidth() * scaleFactor, this.mBitmap.getWidth());
            newHeight = newWidth / this.mBitmapRatio;
        } else {
            float scaleFactor2 = bounds.height() / this.mBitmap.getHeight();
            newHeight = Math.min(this.mBitmap.getHeight() * scaleFactor2, this.mBitmap.getHeight());
            newWidth = newHeight * this.mBitmapRatio;
        }
        int dx = ((int) (bounds.width() - newWidth)) >> 1;
        int dy = ((int) (bounds.height() - newHeight)) >> 1;
        this.mBounds.set(bounds.left + dx, bounds.top + dy, bounds.right - dx, bounds.bottom - dy);
        invalidateSelf();
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        if (this.mAnimating) {
            int currentTime = (int) ((System.currentTimeMillis() - this.mStartTime) % DURATION);
            float currentPercent = currentTime / DURATION;
            float interpolatedPercent = INTERPOLATOR.getInterpolation(currentPercent);
            float dividerPosition = this.mBounds.width() * DIVIDER;
            float dx = dividerPosition * interpolatedPercent;
            int count = canvas.save();
            canvas.clipRect(this.mBounds.left, this.mBounds.top, this.mBounds.left + dx, this.mBounds.bottom);
            canvas.drawBitmap(this.mBitmap, (Rect) null, this.mBounds, this.mPaint);
            canvas.restoreToCount(count);
            int count2 = canvas.save();
            canvas.clipRect(this.mBounds.left + dx, this.mBounds.top, this.mBounds.right, this.mBounds.bottom);
            canvas.translate(dx - dividerPosition, 0.0f);
            canvas.drawBitmap(this.mBitmap, (Rect) null, this.mBounds, this.mPaint);
            canvas.restoreToCount(count2);
            invalidateSelf();
        }
    }

    @Override // android.graphics.drawable.Drawable
    public void setAlpha(int alpha) {
    }

    @Override // android.graphics.drawable.Drawable
    public void setColorFilter(ColorFilter cf) {
    }

    @Override // android.graphics.drawable.Drawable
    public int getOpacity() {
        return 0;
    }

    public void start() {
        if (!this.mAnimating) {
            this.mAnimating = true;
            this.mStartTime = System.currentTimeMillis();
            invalidateSelf();
        }
    }

    public void stop() {
        if (this.mAnimating) {
            this.mAnimating = false;
            this.mStartTime = 0L;
        }
    }
}
