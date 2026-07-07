package com.vkontakte.android.ui;

import android.R;
import android.graphics.Canvas;
import android.graphics.CornerPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.support.v4.view.ViewCompat;
import android.text.Layout;
import android.text.Spanned;
import android.view.MotionEvent;
import android.widget.TextView;
import com.vkontakte.android.Global;
import com.vkontakte.android.LinkSpan;

/* JADX INFO: loaded from: classes.dex */
public class ClickableLinksDelegate {
    private Paint hlPaint = new Paint();
    private Path hlPath;
    private LinkSpan selectedSpan;
    private TextView view;

    public ClickableLinksDelegate(TextView view) {
        this.view = view;
        this.hlPaint.setAntiAlias(true);
        this.hlPaint.setPathEffect(new CornerPathEffect(Global.scale(3.0f)));
        view.setHighlightColor(view.getResources().getColor(R.color.holo_blue_light));
    }

    public boolean onTouch(MotionEvent event) {
        if (event.getAction() == 0) {
            int line = -1;
            Rect rect = new Rect();
            Layout l = this.view.getLayout();
            int i = 0;
            while (true) {
                if (i >= l.getLineCount()) {
                    break;
                }
                this.view.getLineBounds(i, rect);
                if (!rect.contains((int) event.getX(), (int) event.getY())) {
                    i++;
                } else {
                    line = i;
                    break;
                }
            }
            if (line == -1) {
                return false;
            }
            CharSequence text = this.view.getText();
            if (text instanceof Spanned) {
                Spanned s = (Spanned) text;
                LinkSpan[] spans = (LinkSpan[]) s.getSpans(0, s.length() - 1, LinkSpan.class);
                if (spans.length > 0) {
                    for (LinkSpan span : spans) {
                        int start = s.getSpanStart(span);
                        int end = s.getSpanEnd(span);
                        int lstart = l.getLineForOffset(start);
                        int lend = l.getLineForOffset(end);
                        if (line >= lstart && line <= lend && ((line != lstart || event.getX() - this.view.getPaddingLeft() >= l.getPrimaryHorizontal(start)) && (line != lend || event.getX() - this.view.getPaddingLeft() <= l.getPrimaryHorizontal(end)))) {
                            this.hlPath = new Path();
                            this.selectedSpan = span;
                            this.hlPaint.setColor((span.getColor() & ViewCompat.MEASURED_SIZE_MASK) | 855638016);
                            for (int j = lstart; j <= lend; j++) {
                                Rect bounds = new Rect();
                                l.getLineBounds(j, bounds);
                                if (j == lstart) {
                                    bounds.left = Math.round(l.getPrimaryHorizontal(start));
                                }
                                if (j == lend) {
                                    bounds.right = Math.round(l.getPrimaryHorizontal(end));
                                } else {
                                    CharSequence lineChars = this.view.getText().subSequence(l.getLineStart(j), l.getLineEnd(j));
                                    bounds.right = Math.round(this.view.getPaint().measureText(lineChars.toString()));
                                }
                                bounds.inset(Global.scale(-2.0f), Global.scale(-2.0f));
                                this.hlPath.addRect(new RectF(bounds), Path.Direction.CW);
                            }
                            this.hlPath.offset(this.view.getPaddingLeft(), 0.0f);
                            this.view.invalidate();
                            return true;
                        }
                    }
                }
            }
        }
        if (event.getAction() == 1 && this.selectedSpan != null) {
            this.selectedSpan.onClick(this.view.getContext());
            this.hlPath = null;
            this.selectedSpan = null;
            this.view.invalidate();
            return false;
        }
        if (event.getAction() == 3) {
            this.hlPath = null;
            this.selectedSpan = null;
            this.view.invalidate();
            return false;
        }
        return false;
    }

    public void onDraw(Canvas canvas) {
        if (this.hlPath != null) {
            canvas.drawPath(this.hlPath, this.hlPaint);
        }
    }
}
