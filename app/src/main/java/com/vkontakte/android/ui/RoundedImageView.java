package com.vkontakte.android.ui;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.support.v4.view.ViewCompat;
import android.support.v4.widget.ExploreByTouchHelper;
import android.util.AttributeSet;
import android.widget.ImageView;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImageCache;
import com.vkontakte.android.R;

/* JADX INFO: loaded from: classes.dex */
public class RoundedImageView extends ImageView {
    private Bitmap bitmap;
    private float cornerRadius;
    private Drawable image;
    private boolean needRecreateBitmap;
    private Bitmap overlay;
    private String title;

    public RoundedImageView(Context context) {
        super(context);
        this.cornerRadius = 4.0f;
        this.needRecreateBitmap = true;
        this.bitmap = null;
        this.overlay = null;
        this.title = null;
        init(context, null, 0);
    }

    public RoundedImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.cornerRadius = 4.0f;
        this.needRecreateBitmap = true;
        this.bitmap = null;
        this.overlay = null;
        this.title = null;
        init(context, attrs, 0);
    }

    public RoundedImageView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.cornerRadius = 4.0f;
        this.needRecreateBitmap = true;
        this.bitmap = null;
        this.overlay = null;
        this.title = null;
        init(context, attrs, defStyle);
    }

    private void init(Context context, AttributeSet attrs, int defStyle) {
        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.RoundedImageView, defStyle, 0);
            this.cornerRadius = a.getDimensionPixelSize(0, 0);
        }
    }

    @Override // android.widget.ImageView
    public void setImageBitmap(Bitmap b) {
        setImageDrawable(new BitmapDrawable(b));
    }

    @Override // android.widget.ImageView
    public void setImageResource(int resID) {
        setImageDrawable(getResources().getDrawable(resID));
    }

    @Override // android.widget.ImageView
    public void setImageDrawable(Drawable d) {
        this.image = d;
        this.needRecreateBitmap = true;
        invalidate();
    }

    public void setCornerRadius(int r) {
        this.cornerRadius = r;
        this.needRecreateBitmap = true;
    }

    public void setOverlay(Bitmap overlay) {
        this.overlay = overlay;
        this.needRecreateBitmap = true;
    }

    public void setTitle(String title) {
        this.title = title;
        this.needRecreateBitmap = true;
    }

    private void recreateBitmap() {
        Rect imgRect;
        try {
            int w = getWidth();
            int h = getHeight();
            int pr = getPaddingRight();
            int pl = getPaddingLeft();
            int pt = getPaddingTop();
            int pb = getPaddingBottom();
            this.bitmap = Bitmap.createBitmap((w - pr) - pl, (h - pb) - pt, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(this.bitmap);
            Paint paint = new Paint();
            Rect rect = new Rect(0, 0, (w - pl) - pr, (h - pb) - pt);
            RectF rectF = new RectF(rect);
            paint.setAntiAlias(true);
            canvas.drawARGB(0, 0, 0, 0);
            paint.setColor(-1);
            canvas.drawRoundRect(rectF, this.cornerRadius, this.cornerRadius, paint);
            paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
            paint.setFilterBitmap(true);
            if (this.image instanceof BitmapDrawable) {
                Bitmap img = ((BitmapDrawable) this.image).getBitmap();
                if (img != null) {
                    new Rect();
                    float vratio = ((w - pl) - pr) / ((h - pb) - pt);
                    float iratio = img.getWidth() / img.getHeight();
                    if (getScaleType() != ImageView.ScaleType.CENTER_CROP ? vratio <= iratio : vratio > iratio) {
                        float ih = img.getHeight() * (rectF.width() / img.getWidth());
                        imgRect = new Rect(0, (int) ((rectF.height() / 2.0f) - (ih / 2.0f)), rect.width(), (int) ((rectF.height() / 2.0f) + (ih / 2.0f)));
                    } else {
                        float iw = img.getWidth() * (rectF.height() / img.getHeight());
                        imgRect = new Rect((int) ((rectF.width() / 2.0f) - (iw / 2.0f)), 0, (int) ((rectF.width() / 2.0f) + (iw / 2.0f)), rect.height());
                    }
                    canvas.drawBitmap(img, new Rect(0, 0, img.getWidth(), img.getHeight()), imgRect, paint);
                }
            } else {
                this.image.setBounds(0, 0, (w - pr) - pl, (h - pb) - pt);
                this.image.draw(canvas);
            }
            if (this.overlay != null) {
                canvas.drawBitmap(this.overlay, (((w - pr) - pl) / 2) - (this.overlay.getWidth() / 2), (((h - pb) - pt) / 2) - (this.overlay.getHeight() / 2), (Paint) null);
            }
            if (this.title != null) {
                Paint bpaint = new Paint();
                bpaint.setColor(ExploreByTouchHelper.INVALID_ID);
                bpaint.setAntiAlias(true);
                Paint tpaint = new Paint();
                tpaint.setTextSize(Global.scale(12.0f));
                tpaint.setAntiAlias(true);
                tpaint.setColor(-1);
                tpaint.setShadowLayer(1.0E-8f, 0.0f, 1.0f, ViewCompat.MEASURED_STATE_MASK);
                int th = ((int) ((-tpaint.ascent()) + tpaint.descent())) + Global.scale(6.0f);
                int len = tpaint.breakText(this.title, true, ((w - pl) - pr) - Global.scale(10.0f), null);
                canvas.save();
                canvas.clipRect(new Rect(0, (int) (((h - pt) - pb) - this.cornerRadius), (w - pl) - pr, (h - pt) - pb));
                canvas.drawRoundRect(new RectF(0.0f, ((h - pt) - pb) - th, (w - pr) - pl, (h - pt) - pb), this.cornerRadius, this.cornerRadius, bpaint);
                canvas.restore();
                canvas.drawRect(0.0f, ((h - pt) - pb) - th, (w - pr) - pl, (int) (((h - pt) - pb) - this.cornerRadius), bpaint);
                if (len < this.title.length()) {
                    canvas.drawText(this.title.substring(0, len) + "...", Global.scale(3.0f), ((((h - pt) - pb) - th) - tpaint.ascent()) + Global.scale(4.0f), tpaint);
                } else {
                    canvas.drawText(this.title, (((w - pl) - pr) / 2) - (tpaint.measureText(this.title) / 2.0f), ((((h - pt) - pb) - th) - tpaint.ascent()) + Global.scale(4.0f), tpaint);
                }
            }
        } catch (Throwable th2) {
            ImageCache.clearTopLevel();
        }
    }

    @Override // android.widget.ImageView, android.view.View
    public void onDraw(Canvas c) {
        getWidth();
        getHeight();
        getPaddingRight();
        int pl = getPaddingLeft();
        int pt = getPaddingTop();
        getPaddingBottom();
        if (this.image != null) {
            if (this.needRecreateBitmap) {
                recreateBitmap();
                this.needRecreateBitmap = false;
            }
            if (this.bitmap != null) {
                c.drawBitmap(this.bitmap, pl, pt, (Paint) null);
            }
        }
    }

    public void finalize() {
    }
}
