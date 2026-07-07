package com.vkontakte.android.ui;

import android.content.Context;
import android.text.Layout;
import android.text.Spanned;
import android.util.AttributeSet;
import com.vkontakte.android.Global;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class CorrectlyMeasuringTextView extends LinkedTextView {
    public CorrectlyMeasuringTextView(Context context) {
        super(context);
    }

    public CorrectlyMeasuringTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public CorrectlyMeasuringTextView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    @Override // android.widget.TextView, android.view.View
    public void onMeasure(int wms, int hms) {
        Spanned sp;
        Object[] sps;
        super.onMeasure(wms, hms);
        try {
            Layout l = getLayout();
            if (l.getLineCount() > 1) {
                int maxw = 0;
                CharSequence txt = getText();
                for (int i = 0; i < l.getLineCount(); i++) {
                    int emojiCount = 0;
                    CharSequence line = txt.subSequence(l.getLineStart(i), l.getLineEnd(i));
                    if ((line instanceof Spanned) && (sps = (sp = (Spanned) line).getSpans(0, line.length(), XImageSpan.class)) != null && sps.length > 0) {
                        emojiCount = sps.length;
                        ArrayList<Integer> spans = new ArrayList<>();
                        ArrayList<Integer> ends = new ArrayList<>();
                        for (Object s : sps) {
                            spans.add(Integer.valueOf(sp.getSpanStart(s)));
                            ends.add(Integer.valueOf(sp.getSpanEnd(s)));
                        }
                        boolean in = false;
                        String str = "";
                        String sstr = sp.toString();
                        for (int j = 0; j < sstr.length(); j++) {
                            if (!spans.contains(Integer.valueOf(j)) && (!in || ends.contains(Integer.valueOf(j)))) {
                                str = str + sstr.charAt(j);
                                in = false;
                            } else {
                                in = true;
                            }
                        }
                        line = str;
                    }
                    int w = Math.round(l.getPaint().measureText(line, 0, line.length()) + (Global.scale(20.0f) * emojiCount));
                    maxw = Math.max(maxw, w);
                }
                setMeasuredDimension(getPaddingLeft() + maxw + getPaddingRight(), getMeasuredHeight());
            }
        } catch (Exception e) {
        }
    }
}
