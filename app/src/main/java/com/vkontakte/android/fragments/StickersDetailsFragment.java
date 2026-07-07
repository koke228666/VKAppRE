package com.vkontakte.android.fragments;

import android.app.Activity;
import android.app.Dialog;
import android.app.DialogFragment;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.support.v4.view.MotionEventCompat;
import android.support.v4.view.PagerAdapter;
import android.support.v4.view.ViewPager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Scroller;
import android.widget.TextView;
import com.google.android.gms.plus.PlusShare;
import com.vkontakte.android.BillingActivity;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImageCache;
import com.vkontakte.android.R;
import com.vkontakte.android.StickerDownloaderService;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.data.Stickers;
import com.vkontakte.android.ui.CircularProgressDrawable;
import com.vkontakte.android.ui.ParallaxDrawable;
import java.lang.reflect.Field;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class StickersDetailsFragment extends DialogFragment {
    private int id;
    private boolean payFromBalance;
    private String price;
    private int priceVotes;
    private FixedSpeedScroller scroller;
    private Bitmap[] slideBitmaps;
    private ArrayList<String> slides;
    private String storeID;
    private View view;
    private BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.StickersDetailsFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context arg0, Intent intent) {
            if (Stickers.ACTION_STICKERS_UPDATED.equals(intent.getAction())) {
                StickersDetailsFragment.this.updateState();
            }
            if (Stickers.ACTION_STICKERS_DOWNLOAD_PROGRESS.equals(intent.getAction())) {
                StickersDetailsFragment.this.updateState();
            }
        }
    };
    private Runnable autoscroller = new Runnable() { // from class: com.vkontakte.android.fragments.StickersDetailsFragment.2
        @Override // java.lang.Runnable
        public void run() {
            ViewPager pager;
            if (StickersDetailsFragment.this.view != null && (pager = (ViewPager) StickersDetailsFragment.this.view.findViewById(R.id.pager)) != null) {
                int page = (pager.getCurrentItem() + 1) % pager.getAdapter().getCount();
                StickersDetailsFragment.this.scroller.autoScroll = true;
                pager.setCurrentItem(page, true);
                pager.postDelayed(this, 5000L);
            }
        }
    };
    private boolean closeAfterDownload = false;

    @Override // android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        IntentFilter filter = new IntentFilter();
        filter.addAction(Stickers.ACTION_STICKERS_UPDATED);
        filter.addAction(Stickers.ACTION_STICKERS_DOWNLOAD_PROGRESS);
        VKApplication.context.registerReceiver(this.receiver, filter, "com.vkontakte.android.permission.ACCESS_DATA", null);
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onDetach() {
        try {
            VKApplication.context.unregisterReceiver(this.receiver);
        } catch (Exception e) {
        }
        super.onDetach();
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle b) {
        super.onCreate(b);
        setStyle(1, 0);
        this.id = getArguments().getInt("id", 0);
        this.price = getArguments().getString("price");
        this.storeID = getArguments().getString("storeID");
        this.slides = getArguments().getStringArrayList("slides");
        this.payFromBalance = getArguments().getBoolean("from_balance");
        this.priceVotes = getArguments().getInt("price_votes");
        this.slideBitmaps = new Bitmap[this.slides.size()];
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.view = inflater.inflate(R.layout.sticker_details, (ViewGroup) null);
        if (getDialog() != null) {
            getDialog().getWindow().setWindowAnimations(R.style.StickerDialogAnim);
        }
        String title = getArguments().getString("title");
        ((TextView) this.view.findViewById(R.id.title)).setText(title);
        ((TextView) this.view.findViewById(R.id.count)).setText(getArguments().getString("author"));
        ((TextView) this.view.findViewById(R.id.description)).setText(getArguments().getString(PlusShare.KEY_CONTENT_DEEP_LINK_METADATA_DESCRIPTION));
        CircularProgressDrawable pd = new CircularProgressDrawable(false);
        pd.setColors(-986896, -4210753);
        pd.setThickness(2);
        pd.setPad(false);
        pd.setDimBackground(false);
        ((ProgressBar) this.view.findViewById(R.id.sticker_progress)).setProgressDrawable(pd);
        View.OnClickListener btnClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.StickersDetailsFragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(final View v) {
                v.setEnabled(false);
                v.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.StickersDetailsFragment.3.1
                    @Override // java.lang.Runnable
                    public void run() {
                        v.setEnabled(true);
                    }
                }, 300L);
                int state = Stickers.getPackState(StickersDetailsFragment.this.id);
                if (state == 3 || state == 4 || state == 5) {
                    StickersDetailsFragment.this.downloadPack();
                    StickersDetailsFragment.this.closeAfterDownload = true;
                    return;
                }
                if (StickersDetailsFragment.this.storeID == null || StickersDetailsFragment.this.storeID.length() <= 0) {
                    Stickers.activateFreePack(StickersDetailsFragment.this.id, StickersDetailsFragment.this.getActivity(), new Runnable() { // from class: com.vkontakte.android.fragments.StickersDetailsFragment.3.2
                        @Override // java.lang.Runnable
                        public void run() {
                            int state2 = Stickers.getPackState(StickersDetailsFragment.this.id);
                            if (state2 == 3) {
                                StickersDetailsFragment.this.downloadPack();
                                StickersDetailsFragment.this.closeAfterDownload = true;
                            }
                        }
                    });
                    return;
                }
                Intent intent = new Intent(StickersDetailsFragment.this.getActivity(), (Class<?>) BillingActivity.class);
                intent.putExtra("product", StickersDetailsFragment.this.id);
                intent.putExtra("store_id", StickersDetailsFragment.this.storeID);
                if (StickersDetailsFragment.this.payFromBalance) {
                    intent.putExtra("from_balance", true);
                    intent.putExtra("price_votes", StickersDetailsFragment.this.priceVotes);
                }
                StickersDetailsFragment.this.startActivityForResult(intent, 101);
            }
        };
        this.view.findViewById(R.id.sticker_button).setOnClickListener(btnClickListener);
        this.view.findViewById(R.id.sticker_error).setOnClickListener(btnClickListener);
        final ViewPager pager = (ViewPager) this.view.findViewById(R.id.pager);
        pager.setAdapter(new SlidePagerAdapter());
        final LinearLayout dots = (LinearLayout) this.view.findViewById(R.id.pager_dots_wrap);
        int pages = pager.getAdapter().getCount();
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Global.scale(7.0f), Global.scale(7.0f));
        int iScale = Global.scale(5.0f);
        lp.rightMargin = iScale;
        lp.leftMargin = iScale;
        int i = 0;
        while (i < pages) {
            View dot = new View(getActivity());
            Drawable d = getResources().getDrawable(R.drawable.sticker_pager_dot);
            d.setColorFilter(new ColorMatrixColorFilter(new float[]{0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f}));
            dot.setBackgroundDrawable(d);
            dot.setSelected(i == 0);
            dots.addView(dot, lp);
            i++;
        }
        pager.setOnPageChangeListener(new ViewPager.OnPageChangeListener() { // from class: com.vkontakte.android.fragments.StickersDetailsFragment.4
            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageSelected(int pos) {
                int i2 = 0;
                while (i2 < dots.getChildCount()) {
                    dots.getChildAt(i2).setSelected(i2 == pos);
                    i2++;
                }
            }

            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageScrolled(int pos, float offset, int offsetPixels) {
                float position = pos + offset;
                if (pager.getBackground() instanceof ParallaxDrawable) {
                    ((ParallaxDrawable) pager.getBackground()).setOffset(position / (pager.getAdapter().getCount() - 1));
                }
            }

            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageScrollStateChanged(int state) {
                pager.removeCallbacks(StickersDetailsFragment.this.autoscroller);
                if (state == 0) {
                    pager.postDelayed(StickersDetailsFragment.this.autoscroller, 5000L);
                }
            }
        });
        pager.postDelayed(this.autoscroller, 5000L);
        updateState();
        loadImages();
        try {
            this.scroller = new FixedSpeedScroller(pager.getContext(), new DecelerateInterpolator());
            Field mScroller = ViewPager.class.getDeclaredField("mScroller");
            mScroller.setAccessible(true);
            mScroller.set(pager, this.scroller);
        } catch (Exception e) {
        }
        if (Build.VERSION.SDK_INT < 14) {
            this.view.setBackgroundColor(-1);
        }
        return this.view;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void downloadPack() {
        Intent intent = new Intent(getActivity(), (Class<?>) StickerDownloaderService.class);
        intent.putExtra("id", this.id);
        intent.putExtra("url", getActivity().getSharedPreferences("stickers", 0).getString("content" + this.id, ""));
        intent.putExtra("title", getArguments().getString("title"));
        getActivity().startService(intent);
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
        Dialog dlg = getDialog();
        if (getResources().getDisplayMetrics().widthPixels >= Global.scale(360.0f)) {
            dlg.getWindow().setLayout(Global.scale(300.0f), -2);
        }
    }

    private void loadImages() {
        new Thread(new Runnable() { // from class: com.vkontakte.android.fragments.StickersDetailsFragment.5
            @Override // java.lang.Runnable
            public void run() {
                String bgSrc = StickersDetailsFragment.this.getArguments().getString("background_src");
                final Bitmap bg = ImageCache.get(bgSrc);
                if (StickersDetailsFragment.this.getActivity() != null) {
                    StickersDetailsFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.StickersDetailsFragment.5.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (StickersDetailsFragment.this.view != null) {
                                ViewPager pager = (ViewPager) StickersDetailsFragment.this.view.findViewById(R.id.pager);
                                ParallaxDrawable pd = new ParallaxDrawable();
                                if (Build.VERSION.SDK_INT >= 14) {
                                    pd.setCornersRadius(Global.scale(2.0f), Global.scale(2.0f), 0, 0);
                                }
                                pd.setBitmap(bg);
                                pd.setOffset(pager.getCurrentItem() / pager.getAdapter().getCount());
                                pager.setBackgroundDrawable(pd);
                            }
                        }
                    });
                    for (int i = 0; i < StickersDetailsFragment.this.slides.size() && StickersDetailsFragment.this.view != null && StickersDetailsFragment.this.getActivity() != null; i++) {
                        StickersDetailsFragment.this.slideBitmaps[i] = ImageCache.get((String) StickersDetailsFragment.this.slides.get(i));
                        if (StickersDetailsFragment.this.view != null && StickersDetailsFragment.this.getActivity() != null) {
                            final ViewPager pager = (ViewPager) StickersDetailsFragment.this.view.findViewById(R.id.pager);
                            int cur = pager.getCurrentItem();
                            if (cur == i || cur == i - 1 || cur == i + 1) {
                                if (StickersDetailsFragment.this.getActivity() != null) {
                                    StickersDetailsFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.StickersDetailsFragment.5.2
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            pager.setAdapter(pager.getAdapter());
                                        }
                                    });
                                } else {
                                    return;
                                }
                            }
                        } else {
                            return;
                        }
                    }
                }
            }
        }).start();
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onDestroyView() {
        this.view = null;
        super.onDestroyView();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateState() {
        if (this.view != null) {
            int state = Stickers.getPackState(this.id);
            if (getArguments().containsKey("unavailable")) {
                state = 7;
            }
            if (StickerDownloaderService.currentInstance != null && (StickerDownloaderService.currentInstance.getCurrentPackId() == this.id || StickerDownloaderService.currentInstance.isInQueue(this.id))) {
                this.view.findViewById(R.id.sticker_button).setVisibility(8);
                this.view.findViewById(R.id.sticker_ok).setVisibility(8);
                this.view.findViewById(R.id.sticker_progress).setVisibility(0);
                this.view.findViewById(R.id.sticker_error).setVisibility(8);
                if (StickerDownloaderService.currentInstance.isInQueue(this.id)) {
                    ((ProgressBar) this.view.findViewById(R.id.sticker_progress)).setProgress(0);
                } else {
                    ((ProgressBar) this.view.findViewById(R.id.sticker_progress)).setProgress(Math.round(StickerDownloaderService.currentInstance.getCurrentProgress() * 100.0f));
                }
            } else if (state == 4) {
                this.view.findViewById(R.id.sticker_button).setVisibility(8);
                this.view.findViewById(R.id.sticker_progress).setVisibility(8);
                this.view.findViewById(R.id.sticker_ok).setVisibility(0);
                this.view.findViewById(R.id.sticker_error).setVisibility(8);
            } else if (state == 3 || state == 5) {
                ((TextView) this.view.findViewById(R.id.sticker_button)).setText(R.string.download);
                this.view.findViewById(R.id.sticker_ok).setVisibility(8);
                this.view.findViewById(R.id.sticker_progress).setVisibility(8);
                this.view.findViewById(R.id.sticker_button).setVisibility(0);
                this.view.findViewById(R.id.sticker_error).setVisibility(8);
            } else if (state != 0 && state != 7) {
                this.view.findViewById(R.id.sticker_ok).setVisibility(8);
                this.view.findViewById(R.id.sticker_progress).setVisibility(8);
                this.view.findViewById(R.id.sticker_button).setVisibility(8);
                this.view.findViewById(R.id.sticker_error).setVisibility(0);
            } else {
                ((TextView) this.view.findViewById(R.id.sticker_button)).setText(this.price != null ? this.price : getString(R.string.price_free));
                this.view.findViewById(R.id.sticker_ok).setVisibility(8);
                this.view.findViewById(R.id.sticker_progress).setVisibility(8);
                this.view.findViewById(R.id.sticker_button).setVisibility(0);
                this.view.findViewById(R.id.sticker_error).setVisibility(8);
                if (state == 7) {
                    ((TextView) this.view.findViewById(R.id.sticker_button)).setText(R.string.unavailable);
                    this.view.findViewById(R.id.sticker_button).setEnabled(false);
                    this.view.findViewById(R.id.sticker_button).getBackground().setAlpha(128);
                } else {
                    this.view.findViewById(R.id.sticker_button).setEnabled(true);
                    this.view.findViewById(R.id.sticker_button).getBackground().setAlpha(MotionEventCompat.ACTION_MASK);
                }
            }
            if (this.closeAfterDownload && state == 4) {
                new Handler(getActivity().getMainLooper()).postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.StickersDetailsFragment.6
                    @Override // java.lang.Runnable
                    public void run() {
                        if (StickersDetailsFragment.this.getActivity() != null && StickersDetailsFragment.this.isVisible()) {
                            try {
                                StickersDetailsFragment.this.dismiss();
                            } catch (Exception e) {
                            }
                        }
                    }
                }, 500L);
            }
        }
    }

    @Override // android.app.Fragment
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        int id;
        if (data != null && reqCode == 101 && resCode == -1 && this.id == (id = data.getIntExtra("product", 0))) {
            int state = Stickers.getPackState(id);
            if (state == 3) {
                downloadPack();
            }
            this.closeAfterDownload = true;
            Stickers.broadcastUpdate();
            updateState();
        }
    }

    private class SlidePagerAdapter extends PagerAdapter {
        private SlidePagerAdapter() {
        }

        @Override // android.support.v4.view.PagerAdapter
        public int getCount() {
            return StickersDetailsFragment.this.slides.size();
        }

        @Override // android.support.v4.view.PagerAdapter
        public boolean isViewFromObject(View v, Object o) {
            return v == o;
        }

        @Override // android.support.v4.view.PagerAdapter
        public Object instantiateItem(ViewGroup container, int position) {
            ImageView view = new ImageView(StickersDetailsFragment.this.getActivity());
            view.setImageBitmap(StickersDetailsFragment.this.slideBitmaps[position]);
            container.addView(view);
            return view;
        }

        @Override // android.support.v4.view.PagerAdapter
        public void destroyItem(ViewGroup container, int position, Object object) {
            container.removeView((View) object);
        }
    }

    private static class FixedSpeedScroller extends Scroller {
        public boolean autoScroll;
        private int mDuration;

        public FixedSpeedScroller(Context context) {
            super(context);
            this.mDuration = 1000;
            this.autoScroll = false;
        }

        public FixedSpeedScroller(Context context, Interpolator interpolator) {
            super(context, interpolator);
            this.mDuration = 1000;
            this.autoScroll = false;
        }

        public FixedSpeedScroller(Context context, Interpolator interpolator, boolean flywheel) {
            super(context, interpolator, flywheel);
            this.mDuration = 1000;
            this.autoScroll = false;
        }

        @Override // android.widget.Scroller
        public void startScroll(int startX, int startY, int dx, int dy, int duration) {
            if (this.autoScroll) {
                super.startScroll(startX, startY, dx, dy, this.mDuration);
                this.autoScroll = false;
            } else {
                super.startScroll(startX, startY, dx, dy, duration);
            }
        }

        @Override // android.widget.Scroller
        public void startScroll(int startX, int startY, int dx, int dy) {
            super.startScroll(startX, startY, dx, dy, this.mDuration);
        }
    }
}
