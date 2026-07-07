package com.vkontakte.android.ui;

import android.content.Context;
import android.annotation.TargetApi;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImageCache;
import com.vkontakte.android.R;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.GiftItem;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/* JADX INFO: loaded from: classes.dex */
public class ProfileGiftsView extends ViewGroup {
    private int mCount;
    private ExecutorService mExecutor;
    private List<? extends GiftItem> mGifts;
    private int mMinHeight;
    private View.OnClickListener mOnClickDelegate;
    private ThreadGroup mThreads;

    public ProfileGiftsView(Context context) {
        super(context);
        this.mCount = 0;
        this.mThreads = new ThreadGroup(getClass().getName() + "#Executor");
        this.mExecutor = Executors.newFixedThreadPool(3);
        this.mOnClickDelegate = new View.OnClickListener() { // from class: com.vkontakte.android.ui.ProfileGiftsView.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ProfileGiftsView.this.performClick();
            }
        };
        init(context, null);
    }

    public ProfileGiftsView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mCount = 0;
        this.mThreads = new ThreadGroup(getClass().getName() + "#Executor");
        this.mExecutor = Executors.newFixedThreadPool(3);
        this.mOnClickDelegate = new View.OnClickListener() { // from class: com.vkontakte.android.ui.ProfileGiftsView.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ProfileGiftsView.this.performClick();
            }
        };
        init(context, attrs);
    }

    public ProfileGiftsView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.mCount = 0;
        this.mThreads = new ThreadGroup(getClass().getName() + "#Executor");
        this.mExecutor = Executors.newFixedThreadPool(3);
        this.mOnClickDelegate = new View.OnClickListener() { // from class: com.vkontakte.android.ui.ProfileGiftsView.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ProfileGiftsView.this.performClick();
            }
        };
        init(context, attrs);
    }

    private void init(@NonNull Context context, @Nullable AttributeSet attrs) {
        TypedArray a;
        if (attrs != null && (a = context.obtainStyledAttributes(attrs, R.styleable.ProfileGiftsView)) != null) {
            this.mMinHeight = a.getDimensionPixelSize(0, Global.scale(100.0f));
        }
    }

    @TargetApi(21)
    public ProfileGiftsView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        this.mCount = 0;
        this.mThreads = new ThreadGroup(getClass().getName() + "#Executor");
        this.mExecutor = Executors.newFixedThreadPool(3);
        this.mOnClickDelegate = new View.OnClickListener() { // from class: com.vkontakte.android.ui.ProfileGiftsView.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ProfileGiftsView.this.performClick();
            }
        };
        init(context, attrs);
    }

    @Override // android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = View.MeasureSpec.getSize(widthMeasureSpec);
        int height = this.mMinHeight;
        int xPadding = getPaddingLeft() + getPaddingRight();
        int yPadding = getPaddingBottom() + getPaddingTop();
        int pureWidth = width - xPadding;
        int pureHeight = height - yPadding;
        int maxCount = pureWidth / pureHeight;
        int childSize = pureWidth / maxCount;
        int childSpec = View.MeasureSpec.makeMeasureSpec(childSize, APIRequest.ERROR_FLAG_LOCALIZED);
        this.mCount = Math.min(maxCount, this.mGifts == null ? 0 : this.mGifts.size());
        for (int i = 0; i < getChildCount(); i++) {
            if (i < this.mCount) {
                getChildAt(i).measure(childSpec, childSpec);
                getChildAt(i).setVisibility(0);
            } else {
                getChildAt(i).setVisibility(8);
            }
        }
        int height2 = childSize + yPadding;
        setMeasuredDimension(width, height2);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        if (this.mGifts != null) {
            int offset = getPaddingLeft();
            for (int i = 0; i < this.mCount; i++) {
                View child = getChildAt(i);
                int newOffset = offset + child.getMeasuredWidth();
                child.layout(offset, getPaddingTop(), newOffset, getPaddingTop() + child.getMeasuredHeight());
                offset = newOffset;
            }
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mThreads.interrupt();
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        refresh();
    }

    @Override // android.view.View
    protected boolean verifyDrawable(Drawable who) {
        return false;
    }

    public void setGifts(List<? extends GiftItem> gifts) {
        if (gifts != this.mGifts) {
            this.mGifts = gifts;
            refresh();
        }
    }

    private void refresh() {
        removeAllViews();
        this.mThreads.interrupt();
        for (final GiftItem giftItem : this.mGifts) {
            final OverlayImageView iv = new OverlayImageView(getContext());
            iv.setOverlay(R.drawable.highlight);
            iv.setOnClickListener(this.mOnClickDelegate);
            iv.setImageResource(R.drawable.gift_placeholder);
            iv.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.vkontakte.android.ui.ProfileGiftsView.2
                @Override // android.view.ViewTreeObserver.OnPreDrawListener
                public boolean onPreDraw() {
                    iv.getViewTreeObserver().removeOnPreDrawListener(this);
                    ProfileGiftsView.this.mExecutor.submit(new ImageLoader(ProfileGiftsView.this.mThreads, giftItem, iv));
                    return false;
                }
            });
            addView(iv);
        }
    }

    private static class ImageLoader extends Thread {
        private final ImageView mImage;
        private final String mUrl;

        public ImageLoader(ThreadGroup group, GiftItem item, ImageView view) {
            super(group, "ImageLoader#" + item.id);
            String str;
            int width = view.getWidth();
            if (width < 48) {
                str = item.gift.thumb_48;
            } else {
                str = width < 96 ? item.gift.thumb_96 : item.gift.thumb_256;
            }
            this.mUrl = str;
            this.mImage = view;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            while (!isInterrupted()) {
                final Bitmap image = ImageCache.get(this.mUrl);
                if (!isInterrupted() && image != null) {
                    this.mImage.post(new Runnable() { // from class: com.vkontakte.android.ui.ProfileGiftsView.ImageLoader.1
                        @Override // java.lang.Runnable
                        public void run() {
                            ImageLoader.this.mImage.setImageBitmap(image);
                        }
                    });
                    return;
                }
            }
        }
    }
}
