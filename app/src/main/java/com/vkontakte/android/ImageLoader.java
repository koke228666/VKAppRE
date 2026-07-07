package com.vkontakte.android;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.widget.ImageView;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class ImageLoader {
    Thread thread;
    Vector<QueueEntry> q = new Vector<>();
    private boolean running = false;
    private boolean waiting = false;
    public boolean isFinished = false;

    public void start() {
        Thread thread = new Thread(new Runnable() { // from class: com.vkontakte.android.ImageLoader.1
            @Override // java.lang.Runnable
            public void run() {
                ImageLoader.this.runThread();
            }
        });
        this.thread = thread;
        thread.start();
        this.thread.setPriority(1);
    }

    public void cancel() {
        this.q.clear();
    }

    public void pause() {
        this.waiting = true;
    }

    public void resume() {
        this.waiting = false;
    }

    public ImageLoader add(ImageView iv, boolean resize, long id) {
        QueueEntry qe = new QueueEntry(iv, (String) iv.getTag(), resize, id);
        this.q.add(qe);
        return this;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void runThread() {
        this.running = true;

        while (true) {
            try {
                if (this.q == null || this.q.size() == 0) {
                    this.isFinished = true;
                    this.running = false;
                    return;
                }

                final QueueEntry e = this.q.remove(0);

                if (!e.url.startsWith("M|")) {
                    final Bitmap bmp = ImageCache.get(e.url);

                    while (e.v.getHandler() == null) {
                        Thread.sleep(10L);
                    }

                    e.v.post(new Runnable() {
                        @Override
                        public void run() {
                            e.v.setImageBitmap(bmp);
                        }
                    });
                } else {
                    String[] mdUrls = e.url.split("\\|");
                    Bitmap[] bmps = new Bitmap[mdUrls.length - 1];

                    for (int i = 1; i < mdUrls.length; i++) {
                        bmps[i - 1] = ImageCache.get(mdUrls[i]);
                    }

                    final Bitmap bmp2 = drawMultichatPhoto(bmps);

                    e.v.post(new Runnable() {
                        @Override
                        public void run() {
                            e.v.setImageBitmap(bmp2);
                        }
                    });
                }

                Thread.sleep(10L);

                while (this.waiting) {
                    Thread.sleep(250L);
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                this.running = false;
                return;
            } catch (Exception x) {
                Log.w("vk", x);
            }
        }
    }

    private static class QueueEntry {
        long id;
        boolean resize;
        String url;
        ImageView v;

        public QueueEntry(ImageView _v, String _url, boolean _resize, long _id) {
            this.v = _v;
            this.url = _url;
            this.resize = _resize;
            this.id = _id;
        }
    }

    private static Bitmap drawMultichatPhoto(Bitmap[] bmps) {
        int bs = (int) (50.0f * Global.displayDensity);
        Bitmap bmp = Bitmap.createBitmap(bs, bs, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        if (bmps.length == 2) {
            drawBitmapRounded(c, bmps[0], new Rect(bmps[0].getWidth() / 4, 0, (bmps[0].getWidth() / 4) * 3, bmps[0].getHeight()), new Rect(0, 0, bs / 2, bs));
            drawBitmapRounded(c, bmps[1], new Rect(bmps[1].getWidth() / 4, 0, (bmps[1].getWidth() / 4) * 3, bmps[1].getHeight()), new Rect((bs / 2) + 1, 0, bs, bs));
        } else if (bmps.length == 3) {
            drawBitmapRounded(c, bmps[0], new Rect(bmps[0].getWidth() / 4, 0, (bmps[0].getWidth() / 4) * 3, bmps[0].getHeight()), new Rect(0, 0, bs / 2, bs));
            drawBitmapRounded(c, bmps[1], new Rect(0, 0, bmps[1].getWidth(), bmps[1].getHeight()), new Rect((bs / 2) + 1, 0, bs, bs / 2));
            drawBitmapRounded(c, bmps[2], new Rect(0, 0, bmps[2].getWidth(), bmps[2].getHeight()), new Rect((bs / 2) + 1, (bs / 2) + 1, bs, bs));
        } else if (bmps.length == 4) {
            drawBitmapRounded(c, bmps[0], new Rect(0, 0, bmps[0].getWidth(), bmps[0].getHeight()), new Rect(0, 0, bs / 2, bs / 2));
            drawBitmapRounded(c, bmps[1], new Rect(0, 0, bmps[1].getWidth(), bmps[1].getHeight()), new Rect(0, (bs / 2) + 1, bs / 2, bs));
            drawBitmapRounded(c, bmps[2], new Rect(0, 0, bmps[2].getWidth(), bmps[2].getHeight()), new Rect((bs / 2) + 1, 0, bs, bs / 2));
            drawBitmapRounded(c, bmps[3], new Rect(0, 0, bmps[3].getWidth(), bmps[3].getHeight()), new Rect((bs / 2) + 1, (bs / 2) + 1, bs, bs));
        }
        return bmp;
    }

    private static void drawBitmapRounded(Canvas c, Bitmap bmp, Rect src, Rect dst) {
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        paint.setFilterBitmap(true);
        Path p = new Path();
        if (Global.displayDensity > 1.0f) {
            p.addRoundRect(new RectF(dst), 2.8f, 2.8f, Path.Direction.CW);
        } else {
            p.addRoundRect(new RectF(dst), 2.0f, 2.0f, Path.Direction.CW);
        }
        c.save();
        c.clipPath(p);
        c.drawBitmap(bmp, src, dst, paint);
        c.restore();
    }
}
