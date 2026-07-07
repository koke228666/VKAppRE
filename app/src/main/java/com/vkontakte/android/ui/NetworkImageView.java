package com.vkontakte.android.ui;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.util.AttributeSet;
import com.vkontakte.android.ImageCache;

/* JADX INFO: loaded from: classes.dex */
public class NetworkImageView extends OverlayImageView {
    private ImageCache.RequestWrapper wrapper;

    public NetworkImageView(Context context) {
        super(context);
    }

    public NetworkImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public NetworkImageView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void load(final String url) {
        new Thread(new Runnable() { // from class: com.vkontakte.android.ui.NetworkImageView.1
            @Override // java.lang.Runnable
            public void run() {
                NetworkImageView.this.wrapper = new ImageCache.RequestWrapper();
                final Bitmap bmp = ImageCache.get(url, NetworkImageView.this.wrapper, null, true);
                NetworkImageView.this.wrapper = null;
                ((Activity) NetworkImageView.this.getContext()).runOnUiThread(new Runnable() { // from class: com.vkontakte.android.ui.NetworkImageView.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        NetworkImageView.this.setImageBitmap(bmp);
                    }
                });
            }
        }).start();
    }

    public void cancel() {
        if (this.wrapper != null) {
            new Thread(new Runnable() { // from class: com.vkontakte.android.ui.NetworkImageView.2
                @Override // java.lang.Runnable
                public void run() {
                    if (NetworkImageView.this.wrapper != null) {
                        NetworkImageView.this.wrapper.cancel();
                    }
                }
            }).start();
        }
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        cancel();
    }
}
