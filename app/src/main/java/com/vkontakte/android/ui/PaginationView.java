package com.vkontakte.android.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.support.v4.view.MotionEventCompat;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.AlphaAnimation;
import com.vkontakte.android.Global;
import java.util.Timer;
import java.util.TimerTask;

/* JADX INFO: loaded from: classes.dex */
public class PaginationView extends View {
    private Paint bgPaint;
    private boolean click;
    private int currentPage;
    private Timer fadeTimer;
    private boolean isClickable;
    private boolean isVisible;
    private Listener listener;
    private int numPages;
    private int offset;
    private int pWidth;
    private int[] pageMap;
    private float sx;
    private float sy;
    private Paint textPaint;
    private float touchslop;
    private int[] widths;

    public interface Listener {
        void onPageSelected(int i);
    }

    public PaginationView(Context context) {
        super(context);
        this.numPages = 20;
        this.currentPage = 3;
        this.isClickable = true;
        this.widths = new int[6];
        this.pageMap = new int[6];
        this.bgPaint = new Paint();
        this.bgPaint.setColor(-1610612736);
        this.bgPaint.setAntiAlias(true);
        this.textPaint = new Paint();
        this.textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        this.textPaint.setTextSize(Global.scale(22.0f));
        this.textPaint.setColor(-1);
        this.textPaint.setAntiAlias(true);
        this.touchslop = ViewConfiguration.getTouchSlop();
    }

    public void setPageCount(int c) {
        this.numPages = c;
        invalidate();
    }

    public void setCurrentPage(int p) {
        this.currentPage = p;
        invalidate();
    }

    @Override // android.view.View
    public void onMeasure(int wms, int hms) {
        setMeasuredDimension(View.MeasureSpec.getSize(wms), Math.round((-this.textPaint.ascent()) + this.textPaint.descent()) + Global.scale(23.0f));
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent ev) {
        if (!this.isClickable || !isEnabled()) {
            return false;
        }
        show();
        int x = (int) (ev.getX() - this.offset);
        if (x < 0 || x > this.pWidth) {
            return false;
        }
        if ((ev.getAction() & MotionEventCompat.ACTION_MASK) != 0) {
            return true;
        }
        int w = 0;
        for (int i = 0; i < this.widths.length; i++) {
            if (x >= w && x <= this.widths[i] + w) {
                if (this.listener != null) {
                    this.listener.onPageSelected(this.pageMap[i]);
                }
                invalidate();
                return true;
            }
            w += this.widths[i];
        }
        if (x >= this.pWidth || this.listener == null) {
            return true;
        }
        this.listener.onPageSelected(this.numPages);
        return true;
    }

    @Override // android.view.View
    public void onDraw(Canvas c) {
        int fullWidth;
        int fullWidth2;
        int offset;
        c.translate(0.0f, Global.scale(3.0f));
        for (int i = 0; i < this.widths.length; i++) {
            this.widths[i] = 0;
        }
        int fullWidth3 = Global.scale(10.0f);
        int spacing = Global.scale(20.0f);
        int i2 = 0;
        if (this.currentPage > 2) {
            this.widths[0] = ((int) this.textPaint.measureText("«")) + spacing;
            this.pageMap[0] = 1;
            fullWidth = fullWidth3 + this.widths[0];
            int[] iArr = this.widths;
            iArr[0] = iArr[0] + Global.scale(5.0f);
            i2 = 0 + 1;
        } else {
            fullWidth = fullWidth3 + Global.scale(15.0f);
        }
        if (this.currentPage > 1) {
            int w = (int) (this.textPaint.measureText((this.currentPage - 1) + "") + spacing);
            this.widths[i2] = w;
            if (i2 == 0) {
                int[] iArr2 = this.widths;
                iArr2[i2] = iArr2[i2] + Global.scale(15.0f);
            }
            this.pageMap[i2] = this.currentPage - 1;
            fullWidth += w;
            i2++;
        }
        this.widths[i2] = ((int) this.textPaint.measureText(this.currentPage + "")) + spacing;
        int fullWidth4 = fullWidth + this.widths[i2];
        if (i2 == 0 || this.currentPage == this.numPages) {
            int[] iArr3 = this.widths;
            iArr3[i2] = iArr3[i2] + Global.scale(15.0f);
        }
        this.pageMap[i2] = 0;
        int i3 = i2 + 1;
        if (this.currentPage < this.numPages) {
            this.widths[i3] = ((int) this.textPaint.measureText((this.currentPage + 1) + "")) + spacing;
            fullWidth4 += this.widths[i3];
            if (this.currentPage == this.numPages - 1) {
                int[] iArr4 = this.widths;
                iArr4[i3] = iArr4[i3] + Global.scale(15.0f);
            }
            this.pageMap[i3] = this.currentPage + 1;
            i3++;
        }
        if (this.currentPage < this.numPages - 1) {
            this.widths[i3] = ((int) this.textPaint.measureText("»")) + spacing;
            fullWidth2 = fullWidth4 + this.widths[i3];
            this.pageMap[i3] = this.numPages;
            int i4 = i3 + 1;
        } else {
            fullWidth2 = fullWidth4 + Global.scale(10.0f);
        }
        c.drawRoundRect(new RectF((getWidth() - fullWidth2) - Global.scale(3.0f), 0.0f, getWidth() - Global.scale(3.0f), Math.round((-this.textPaint.ascent()) + this.textPaint.descent()) + Global.scale(20.0f)), Global.scale(5.0f), Global.scale(5.0f), this.bgPaint);
        this.pWidth = fullWidth2;
        int offset2 = ((getWidth() - fullWidth2) - Global.scale(3.0f)) + Global.scale(15.0f);
        this.offset = (getWidth() - fullWidth2) - Global.scale(3.0f);
        this.textPaint.setAlpha(128);
        int textY = Global.scale(10.0f);
        if (this.currentPage > 2) {
            drawText(c, "«", offset2, textY, this.textPaint);
            offset = (int) (offset2 + this.textPaint.measureText("«") + spacing);
        } else {
            offset = offset2 + Global.scale(10.0f);
        }
        if (this.currentPage > 1) {
            drawText(c, (this.currentPage - 1) + "", offset, textY, this.textPaint);
            int po = offset;
            offset = (int) (offset + this.textPaint.measureText((this.currentPage - 1) + "") + spacing);
            c.drawRect(po - (spacing / 2), (textY - this.textPaint.ascent()) + this.textPaint.descent(), offset - (spacing / 2), (textY - this.textPaint.ascent()) + this.textPaint.descent() + 1.0f, this.textPaint);
        }
        this.textPaint.setAlpha(MotionEventCompat.ACTION_MASK);
        drawText(c, this.currentPage + "", offset, textY, this.textPaint);
        int po2 = offset;
        int offset3 = (int) (offset + this.textPaint.measureText(this.currentPage + "") + spacing);
        c.drawRect(po2 - (spacing / 2), (textY - this.textPaint.ascent()) + this.textPaint.descent(), offset3 - (spacing / 2), (textY - this.textPaint.ascent()) + this.textPaint.descent() + Global.scale(3.0f), this.textPaint);
        this.textPaint.setAlpha(128);
        if (this.currentPage < this.numPages) {
            drawText(c, (this.currentPage + 1) + "", offset3, textY, this.textPaint);
            offset3 = (int) (offset3 + this.textPaint.measureText((this.currentPage + 1) + "") + spacing);
            c.drawRect(offset3 - (spacing / 2), (textY - this.textPaint.ascent()) + this.textPaint.descent(), offset3 - (spacing / 2), (textY - this.textPaint.ascent()) + this.textPaint.descent() + 1.0f, this.textPaint);
        }
        if (this.currentPage < this.numPages - 1) {
            drawText(c, "»", offset3, textY, this.textPaint);
        } else {
            int iScale = offset3 + Global.scale(10.0f);
        }
        c.translate(0.0f, Global.scale(-3.0f));
    }

    private void drawText(Canvas c, String text, int x, int y, Paint paint) {
        c.drawText(text, x, y - paint.ascent(), paint);
    }

    public void hide() {
        if (this.isVisible) {
            if (this.fadeTimer != null) {
                this.fadeTimer.cancel();
            }
            this.fadeTimer = new Timer();
            this.fadeTimer.schedule(new TimerTask() { // from class: com.vkontakte.android.ui.PaginationView.1
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    PaginationView.this.post(new Runnable() { // from class: com.vkontakte.android.ui.PaginationView.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            AlphaAnimation aa = new AlphaAnimation(1.0f, 0.0f);
                            aa.setFillAfter(true);
                            aa.setDuration(200L);
                            PaginationView.this.startAnimation(aa);
                            PaginationView.this.isVisible = false;
                        }
                    });
                    PaginationView.this.postDelayed(new Runnable() { // from class: com.vkontakte.android.ui.PaginationView.1.2
                        @Override // java.lang.Runnable
                        public void run() {
                            if (!PaginationView.this.isVisible) {
                                PaginationView.this.isClickable = false;
                            }
                        }
                    }, 200L);
                }
            }, 1000L);
        }
    }

    public void hideNow() {
        AlphaAnimation aa = new AlphaAnimation(1.0f, 0.0f);
        aa.setFillAfter(true);
        aa.setDuration(0L);
        startAnimation(aa);
        this.isVisible = false;
    }

    public void show() {
        if (this.fadeTimer != null) {
            this.fadeTimer.cancel();
            this.fadeTimer = null;
        }
        if (!this.isVisible) {
            this.isClickable = true;
            AlphaAnimation aa = new AlphaAnimation(0.0f, 1.0f);
            aa.setFillAfter(true);
            aa.setDuration(200L);
            startAnimation(aa);
            this.isVisible = true;
        }
    }

    public void setListener(Listener l) {
        this.listener = l;
    }

    public int getPageCount() {
        return this.numPages;
    }
}
