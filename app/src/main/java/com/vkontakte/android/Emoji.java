package com.vkontakte.android;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.support.v4.view.ViewCompat;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import com.vkontakte.android.ui.DialogEntryView;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public class Emoji {
    private static int bigImgSize;
    private static int drawImgSize;
    private static int imgSize;
    private static Paint placeholderPaint;
    private static final int[] ROW_SIZES = {27, 29, 33, 34, 34};
    private static HashMap<Long, DrawableInfo> rects = new HashMap<>();
    private static boolean inited = true;
    private static boolean[] loading = new boolean[5];
    private static ArrayList<WeakReference<EmojiDrawable>> drawables = new ArrayList<>();
    private static WeakReference<Bitmap>[] bmps = new WeakReference[5];

    static {
        for (int i = 0; i < bmps.length; i++) {
            bmps[i] = new WeakReference<>(null);
        }
        imgSize = Math.min(Global.scale(30.0f), VKApplication.context.getResources().getDisplayMetrics().density < 1.5f ? 28 : 56);
        drawImgSize = Global.scale(20.0f);
        bigImgSize = Global.scale(30.0f);
        if (Math.abs(imgSize - bigImgSize) < 5) {
            bigImgSize = imgSize;
        }
        for (int j = 1; j < EmojiView.data.length; j++) {
            int rsize = ROW_SIZES[j - 1];
            for (int i2 = 0; i2 < EmojiView.data[j].length; i2++) {
                Rect rect = new Rect((i2 % rsize) * imgSize, (i2 / rsize) * imgSize, ((i2 % rsize) + 1) * imgSize, ((i2 / rsize) + 1) * imgSize);
                rects.put(Long.valueOf(EmojiView.data[j][i2]), new DrawableInfo(rect, j - 1));
            }
        }
        placeholderPaint = new Paint();
        placeholderPaint.setColor(1426063360);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Bitmap loadPage(int page) {
        try {
            int rsize = ROW_SIZES[page];
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            opts.inDither = false;
            if (VKApplication.context.getResources().getDisplayMetrics().density < 1.5f) {
                opts.inSampleSize = 2;
            }
            Log.i("vk", "Load emoji page " + page);
            InputStream is = VKApplication.context.getAssets().open("emoji" + page + "c.jpg");
            Bitmap color = BitmapFactory.decodeStream(is, null, opts);
            is.close();
            InputStream is2 = VKApplication.context.getAssets().open("emoji" + page + "a.jpg");
            Bitmap alpha = BitmapFactory.decodeStream(is2, null, opts);
            is2.close();
            int iw = color.getWidth();
            int ih = color.getHeight();
            Log.i("vk", "EMOJI INIT: c: " + iw + "x" + ih + ", a: " + alpha.getWidth() + "x" + alpha.getHeight());
            int[] cpx = new int[iw * ih];
            color.getPixels(cpx, 0, iw, 0, 0, iw, ih);
            color.recycle();
            int[] apx = new int[iw * ih];
            alpha.getPixels(apx, 0, iw, 0, 0, iw, ih);
            alpha.recycle();
            for (int i = 0; i < cpx.length; i++) {
                cpx[i] = (cpx[i] & ViewCompat.MEASURED_SIZE_MASK) | (apx[i] << 24);
            }
            System.gc();
            Bitmap bmp = Bitmap.createBitmap(iw, ih, opts.inPreferredConfig);
            bmp.setPixels(cpx, 0, iw, 0, 0, iw, ih);
            int ih2 = (int) Math.round(((double) imgSize) * ((double) rsize) * (((double) ih) / ((double) iw)));
            int iw2 = imgSize * rsize;
            Log.i("vk", "EMOJI INIT: resizing to " + iw2 + "x" + ih2);
            if (iw2 < bmp.getWidth() && ih2 < bmp.getWidth()) {
                bmp = Bitmap.createScaledBitmap(bmp, iw2, ih2, true);
            }
            Log.d("vk", "Emoji init ok");
            final ArrayList<EmojiDrawable> toInvalidate = new ArrayList<>();
            try {
                Iterator<WeakReference<EmojiDrawable>> it2 = drawables.iterator();
                while (it2.hasNext()) {
                    WeakReference<EmojiDrawable> wr = it2.next();
                    if (wr.get() == null) {
                        it2.remove();
                    } else {
                        EmojiDrawable ed = wr.get();
                        toInvalidate.add(ed);
                        if (ed.page == page) {
                            ed.bmp = bmp;
                        }
                    }
                }
            } catch (Exception e) {
            }
            bmps[page] = new WeakReference<>(bmp);
            if (AppStateTracker.getCurrentActivity() != null) {
                AppStateTracker.getCurrentActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.Emoji.1
                    @Override // java.lang.Runnable
                    public void run() {
                        for (EmojiDrawable ed2 : toInvalidate) {
                            if (ed2 != null) {
                                ed2.invalidateSelf();
                            }
                        }
                        try {
                            Emoji.invalidateAll(AppStateTracker.getCurrentActivity().getWindow().getDecorView());
                        } catch (Exception e2) {
                        }
                    }
                });
                return bmp;
            }
            return bmp;
        } catch (Throwable x) {
            Log.e("vk", "Error loading emoji", x);
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void loadPageAsync(final int page) {
        if (!loading[page]) {
            loading[page] = true;
            new Thread(new Runnable() { // from class: com.vkontakte.android.Emoji.2
                @Override // java.lang.Runnable
                public void run() {
                    Emoji.loadPage(page);
                    Emoji.loading[page] = false;
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void invalidateAll(View view) {
        if (view instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) view;
            for (int i = 0; i < g.getChildCount(); i++) {
                invalidateAll(g.getChildAt(i));
            }
            return;
        }
        if (view instanceof DialogEntryView) {
            view.invalidate();
        } else if (view instanceof TextView) {
            TextView tv = (TextView) view;
            if (!(tv instanceof EditText)) {
                tv.setText(tv.getText());
            }
        }
    }

    public static Drawable getEmojiDrawable(long code) {
        DrawableInfo info = rects.get(Long.valueOf(code));
        if (info == null) {
            Log.e("vk", "No emoji drawable for code " + String.format("%016X", Long.valueOf(code)));
            return null;
        }
        EmojiDrawable ed = new EmojiDrawable(info);
        ed.setBounds(0, 0, drawImgSize, drawImgSize);
        drawables.add(new WeakReference<>(ed));
        try {
            Iterator<WeakReference<EmojiDrawable>> it2 = drawables.iterator();
            while (it2.hasNext()) {
                if (it2.next().get() == null) {
                    it2.remove();
                }
            }
            return ed;
        } catch (Throwable th) {
            return ed;
        }
    }

    public static Drawable getEmojiBigDrawable(long code) {
        EmojiDrawable ed = (EmojiDrawable) getEmojiDrawable(code);
        if (ed == null) {
            return null;
        }
        ed.setBounds(0, 0, bigImgSize, bigImgSize);
        ed.fullSize = true;
        return ed;
    }

    public static class EmojiDrawable extends Drawable {
        private static Paint paint = new Paint();
        Bitmap bmp;
        int page;
        Rect rect;
        boolean fullSize = false;
        int customSize = 0;

        static {
            paint.setFilterBitmap(true);
        }

        public EmojiDrawable(DrawableInfo info) {
            this.rect = info.rect;
            this.page = info.page;
        }

        @Override // android.graphics.drawable.Drawable
        public void draw(Canvas canvas) {
            if (Emoji.bmps[this.page].get() == null) {
                canvas.drawRect(getBounds(), Emoji.placeholderPaint);
                Emoji.loadPageAsync(this.page);
                return;
            }
            if (this.bmp == null) {
                this.bmp = (Bitmap) Emoji.bmps[this.page].get();
            }
            Rect b = copyBounds();
            int cX = b.centerX();
            int cY = b.centerY();
            if (this.customSize > 0) {
                b.left = cX - (Math.min(this.fullSize ? Emoji.bigImgSize : Emoji.drawImgSize, this.customSize) / 2);
                b.right = (Math.min(this.fullSize ? Emoji.bigImgSize : Emoji.drawImgSize, this.customSize) / 2) + cX;
                b.top = cY - (Math.min(this.fullSize ? Emoji.bigImgSize : Emoji.drawImgSize, this.customSize) / 2);
                b.bottom = (Math.min(this.fullSize ? Emoji.bigImgSize : Emoji.drawImgSize, this.customSize) / 2) + cY;
            } else {
                b.left = cX - ((this.fullSize ? Emoji.bigImgSize : Emoji.drawImgSize) / 2);
                b.right = ((this.fullSize ? Emoji.bigImgSize : Emoji.drawImgSize) / 2) + cX;
                b.top = cY - ((this.fullSize ? Emoji.bigImgSize : Emoji.drawImgSize) / 2);
                b.bottom = ((this.fullSize ? Emoji.bigImgSize : Emoji.drawImgSize) / 2) + cY;
            }
            canvas.drawBitmap(this.bmp, this.rect, b, paint);
        }

        @Override // android.graphics.drawable.Drawable
        public int getOpacity() {
            return 0;
        }

        @Override // android.graphics.drawable.Drawable
        public void setAlpha(int alpha) {
        }

        @Override // android.graphics.drawable.Drawable
        public void setColorFilter(ColorFilter cf) {
        }

        public void setSize(int s) {
            this.customSize = s;
        }
    }

    private static class DrawableInfo {
        int page;
        Rect rect;

        public DrawableInfo(Rect rect, int p) {
            this.rect = rect;
            this.page = p;
        }
    }
}
