package com.vkontakte.android.photopicker.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;
import com.vkontakte.android.photopicker.core.Dp;
import com.vkontakte.android.photopicker.view.ImageViewerImageView;

/* JADX INFO: loaded from: classes.dex */
public class CropOverlay extends FrameLayout implements ImageViewerImageView.CropAreaProvider {
    private final int BOLD_LINE;
    private final int SIDE_MARGIN;
    private final int THIN_LINE;
    private Paint bgPaint;
    private Paint paint;
    private int squareSide;
    private int x1;
    private int x2;
    private int y1;
    private int y2;

    public CropOverlay(Context context) {
        super(context);
        this.THIN_LINE = Dp.toPx(1);
        this.BOLD_LINE = Dp.toPx(2);
        this.SIDE_MARGIN = Dp.toPx(15);
        init();
    }

    public CropOverlay(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.THIN_LINE = Dp.toPx(1);
        this.BOLD_LINE = Dp.toPx(2);
        this.SIDE_MARGIN = Dp.toPx(15);
        init();
    }

    public CropOverlay(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.THIN_LINE = Dp.toPx(1);
        this.BOLD_LINE = Dp.toPx(2);
        this.SIDE_MARGIN = Dp.toPx(15);
        init();
    }

    private void init() {
        this.paint = new Paint();
        this.paint.setAntiAlias(true);
        this.paint.setDither(true);
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setStrokeWidth(this.THIN_LINE);
        this.bgPaint = new Paint();
        this.bgPaint.setAntiAlias(true);
        this.bgPaint.setColor(-2013265920);
        this.bgPaint.setDither(true);
        this.bgPaint.setStyle(Paint.Style.FILL);
        addView(new OverlayView(getContext()));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initCoords(int width, int height) {
        this.squareSide = Math.min(width, height) - (this.SIDE_MARGIN * 2);
        this.y1 = (height - this.squareSide) / 2;
        this.y2 = ((height - this.squareSide) / 2) + this.squareSide;
        this.x1 = (width - this.squareSide) / 2;
        this.x2 = ((width - this.squareSide) / 2) + this.squareSide;
    }

    @Override // com.vkontakte.android.photopicker.view.ImageViewerImageView.CropAreaProvider
    public int getX1() {
        return this.x1;
    }

    @Override // com.vkontakte.android.photopicker.view.ImageViewerImageView.CropAreaProvider
    public int getX2() {
        return this.x2;
    }

    @Override // com.vkontakte.android.photopicker.view.ImageViewerImageView.CropAreaProvider
    public int getY1() {
        return this.y1;
    }

    @Override // com.vkontakte.android.photopicker.view.ImageViewerImageView.CropAreaProvider
    public int getY2() {
        return this.y2;
    }

    @Override // com.vkontakte.android.photopicker.view.ImageViewerImageView.CropAreaProvider
    public RectF getCropRect() {
        return new RectF(this.x1, this.y1, this.x2, this.y2);
    }

    private class OverlayView extends View {
        public OverlayView(Context context) {
            super(context);
        }

        public OverlayView(Context context, AttributeSet attrs) {
            super(context, attrs);
        }

        public OverlayView(Context context, AttributeSet attrs, int defStyleAttr) {
            super(context, attrs, defStyleAttr);
        }

        @Override // android.view.View
        public void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            CropOverlay.this.initCoords(canvas.getWidth(), canvas.getHeight());
            canvas.drawRect(0.0f, 0.0f, canvas.getWidth(), CropOverlay.this.y1, CropOverlay.this.bgPaint);
            canvas.drawRect(0.0f, CropOverlay.this.y2, canvas.getWidth(), canvas.getHeight(), CropOverlay.this.bgPaint);
            canvas.drawRect(0.0f, CropOverlay.this.y1, CropOverlay.this.x1, CropOverlay.this.y2, CropOverlay.this.bgPaint);
            canvas.drawRect(CropOverlay.this.x2, CropOverlay.this.y1, getWidth(), CropOverlay.this.y2, CropOverlay.this.bgPaint);
            CropOverlay.this.paint.setStyle(Paint.Style.STROKE);
            CropOverlay.this.paint.setStrokeWidth(CropOverlay.this.BOLD_LINE);
            CropOverlay.this.paint.setColor(-657931);
            canvas.drawRect(CropOverlay.this.x1, CropOverlay.this.y1, CropOverlay.this.x2, CropOverlay.this.y2, CropOverlay.this.paint);
            CropOverlay.this.paint.setStrokeWidth(CropOverlay.this.THIN_LINE);
            CropOverlay.this.paint.setStyle(Paint.Style.FILL);
            int smallSquareSide = CropOverlay.this.squareSide / 3;
            canvas.drawLine(CropOverlay.this.x1 + smallSquareSide, CropOverlay.this.y1, CropOverlay.this.x1 + smallSquareSide, CropOverlay.this.y2, CropOverlay.this.paint);
            canvas.drawLine(CropOverlay.this.x1 + (smallSquareSide * 2), CropOverlay.this.y1, CropOverlay.this.x1 + (smallSquareSide * 2), CropOverlay.this.y2, CropOverlay.this.paint);
            canvas.drawLine(CropOverlay.this.x1, CropOverlay.this.y1 + smallSquareSide, CropOverlay.this.x2, CropOverlay.this.y1 + smallSquareSide, CropOverlay.this.paint);
            canvas.drawLine(CropOverlay.this.x1, CropOverlay.this.y1 + (smallSquareSide * 2), CropOverlay.this.x2, CropOverlay.this.y1 + (smallSquareSide * 2), CropOverlay.this.paint);
        }
    }
}
