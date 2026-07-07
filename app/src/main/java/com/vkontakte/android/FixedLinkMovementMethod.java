package com.vkontakte.android;

import android.app.Activity;
import android.text.Layout;
import android.text.Selection;
import android.text.Spannable;
import android.text.method.LinkMovementMethod;
import android.text.method.MovementMethod;
import android.text.style.ClickableSpan;
import android.view.MotionEvent;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class FixedLinkMovementMethod extends LinkMovementMethod {
    private static FixedLinkMovementMethod sInstance;

    private FixedLinkMovementMethod() {
    }

    public static MovementMethod getInstance() {
        if (sInstance != null) {
            return sInstance;
        }
        FixedLinkMovementMethod fixedLinkMovementMethod = new FixedLinkMovementMethod();
        sInstance = fixedLinkMovementMethod;
        return fixedLinkMovementMethod;
    }

    @Override // android.text.method.LinkMovementMethod, android.text.method.ScrollingMovementMethod, android.text.method.BaseMovementMethod, android.text.method.MovementMethod
    public boolean onTouchEvent(TextView widget, Spannable buffer, MotionEvent event) {
        int action = event.getAction();
        if (action == 1 || action == 0) {
            int x = (int) event.getX();
            int y = (int) event.getY();
            int x2 = x - widget.getTotalPaddingLeft();
            int y2 = y - widget.getTotalPaddingTop();
            int x3 = x2 + widget.getScrollX();
            int y3 = y2 + widget.getScrollY();
            Layout layout = widget.getLayout();
            int line = layout.getLineForVertical(y3);
            int off = layout.getOffsetForHorizontal(line, x3);
            ClickableSpan[] link = (ClickableSpan[]) buffer.getSpans(off, off, ClickableSpan.class);
            if (link.length != 0) {
                if (action == 1) {
                    link[0].onClick(widget);
                    return true;
                }
                if (action != 0) {
                    return true;
                }
                Selection.setSelection(buffer, buffer.getSpanStart(link[0]), buffer.getSpanEnd(link[0]));
                return true;
            }
            event.setLocation(0.0f, event.getY());
            return ((Activity) widget.getContext()).getWindow().getDecorView().onTouchEvent(event);
        }
        event.setLocation(0.0f, event.getY());
        return ((Activity) widget.getContext()).getWindow().getDecorView().onTouchEvent(event);
    }

    @Override // android.text.method.LinkMovementMethod, android.text.method.BaseMovementMethod, android.text.method.MovementMethod
    public boolean canSelectArbitrarily() {
        return false;
    }
}
