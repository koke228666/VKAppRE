package com.vkontakte.android.photopicker.imageeditor;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextPaint;
import com.vkontakte.android.photopicker.core.AppContext;
import com.vkontakte.android.photopicker.model.StyleEntry;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class TextPainter {
    private static final float TEXT_OFFSET_RATIO = 0.065f;
    private static final float TEXT_RATIO = 0.068f;
    private static final float TEXT_ROW_RATIO = 0.009f;
    private static final float TEXT_WIDTH_RATIO = 0.95f;
    private static GradientDrawable gradientDrawable;
    private static TextPaint lobsterPaint;
    private static Typeface lobsterTypeface;

    private static TextPaint getLobsterPainter() {
        if (lobsterPaint == null) {
            Paint paint = new Paint(1);
            paint.setColor(-1);
            paint.setTextSize(22.0f);
            paint.setTypeface(getLobsterTypeface());
            lobsterPaint = new TextPaint(paint);
        }
        return lobsterPaint;
    }

    private static Typeface getLobsterTypeface() {
        if (lobsterTypeface == null) {
            lobsterTypeface = Typeface.createFromAsset(AppContext.getAppContext().getAssets(), "photopicker/lobster.ttf");
        }
        return lobsterTypeface;
    }

    private static GradientDrawable getGradientDrawable() {
        if (gradientDrawable == null) {
            gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, new int[]{1157627904, 0});
        }
        return gradientDrawable;
    }

    private static void drawLobsterParts(Canvas c, int width, int height, int x, int y, int left, int right, StyleEntry style) {
        float textSize = width * TEXT_RATIO;
        float rowHeight = textSize + (height * TEXT_ROW_RATIO);
        getLobsterPainter().setTextSize(textSize);
        getLobsterPainter().setShadowLayer(2.8f, 0.0f, 2.0f, -637534208);
        List<String> words = splitLinesByWidth(style, (int) (width * TEXT_WIDTH_RATIO), getLobsterPainter());
        int lines = words.size();
        int top = (int) (((y - (height * TEXT_OFFSET_RATIO)) - (lines * rowHeight)) - (0.75f * rowHeight));
        getGradientDrawable().setBounds(left, top, right, y);
        getGradientDrawable().draw(c);
        int y2 = y - ((int) (height * TEXT_OFFSET_RATIO));
        for (int i = 0; i < words.size(); i++) {
            String word = words.get(i);
            float textWidth = getLobsterPainter().measureText(word);
            int drawX = x - ((int) (textWidth / 2.0f));
            int drawY = (int) (y2 - (((words.size() - 1) - i) * rowHeight));
            c.drawText(word, drawX, drawY, getLobsterPainter());
        }
    }

    private static ArrayList<String> splitLinesByWidth(StyleEntry styleEntry, int width, TextPaint paint) {
        if (!styleEntry.isText()) {
            return null;
        }
        ArrayList<String> lines = new ArrayList<>();
        if (width <= 0 || paint.measureText(styleEntry.text) <= width) {
            lines.add(styleEntry.text.trim());
            return lines;
        }
        String text = styleEntry.text.trim();
        String remaining = text + "";
        int pos = 0;
        int i = 0;
        boolean hasNext = true;
        do {
            int i2 = i;
            i = i2 + 1;
            if (i2 >= 5000 || !hasNext || pos >= text.length()) {
                return lines;
            }
            if (paint.measureText(remaining) <= width) {
                lines.add(remaining.trim());
                pos += remaining.length();
                hasNext = pos < text.length();
                if (hasNext) {
                    remaining = text.substring(pos, text.length());
                }
            } else {
                remaining = remaining.substring(0, (!remaining.contains(" ") || remaining.startsWith(" ") || remaining.endsWith(" ")) ? remaining.length() - 1 : remaining.lastIndexOf(" "));
                if (remaining.startsWith(" ")) {
                    remaining = remaining.substring(1);
                    pos++;
                }
            }
        } while (hasNext);
        return lines;
    }

    public static void drawLobsterForBitmap(Canvas c, int width, int height, StyleEntry style) {
        if (style != null && style.isText()) {
            System.currentTimeMillis();
            drawLobsterParts(c, width, height, (int) (width / 2.0f), height, 0, width, style);
        }
    }
}
