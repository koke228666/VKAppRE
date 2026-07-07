package com.vkontakte.android;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Fragment;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.support.v4.widget.ExploreByTouchHelper;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.Toast;
import com.vkontakte.android.fragments.PhotoViewerFragment;

/* JADX INFO: loaded from: classes.dex */
public class PhotoViewerActivity extends Activity {
    private FrameLayout contentView;
    private Fragment fragment;

    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        requestWindowFeature(9);
        super.onCreate(b);
        if (!isTaskRoot()) {
            getActionBar().setDisplayHomeAsUpEnabled(true);
        }
        if (Build.VERSION.SDK_INT >= 21) {
            this.contentView = new FrameLayout(this);
            getWindow().addFlags(ExploreByTouchHelper.INVALID_ID);
            getWindow().setStatusBarColor(0);
            getWindow().setNavigationBarColor(0);
            getWindow().getDecorView().setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { // from class: com.vkontakte.android.PhotoViewerActivity.1
                @Override // android.view.View.OnApplyWindowInsetsListener
                @TargetApi(21)
                public WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
                    FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(-1, -1);
                    flp.topMargin = -windowInsets.getSystemWindowInsetTop();
                    flp.bottomMargin = -windowInsets.getSystemWindowInsetBottom();
                    PhotoViewerActivity.this.findViewById(R.id.fragment_wrapper).setLayoutParams(flp);
                    PhotoViewerActivity.this.getWindow().getDecorView().setPadding(0, windowInsets.getSystemWindowInsetTop(), 0, windowInsets.getSystemWindowInsetBottom());
                    ((ViewGroup) ((ViewGroup) PhotoViewerActivity.this.getWindow().getDecorView()).getChildAt(0)).setClipToPadding(false);
                    ((ViewGroup) ((ViewGroup) PhotoViewerActivity.this.getWindow().getDecorView()).getChildAt(0)).setClipChildren(false);
                    ((ViewGroup) PhotoViewerActivity.this.getWindow().getDecorView()).setClipToPadding(false);
                    ((ViewGroup) PhotoViewerActivity.this.getWindow().getDecorView()).setClipChildren(false);
                    ((PhotoViewerFragment) PhotoViewerActivity.this.fragment).setPaddings(windowInsets.getSystemWindowInsetTop(), windowInsets.getSystemWindowInsetBottom(), 0);
                    return windowInsets.replaceSystemWindowInsets(windowInsets.getSystemWindowInsetLeft(), 0, windowInsets.getSystemWindowInsetRight(), 0);
                }
            });
        } else if (Build.VERSION.SDK_INT >= 19) {
            this.contentView = new FrameLayout(this) { // from class: com.vkontakte.android.PhotoViewerActivity.2
                @Override // android.view.View
                protected boolean fitSystemWindows(Rect insets) {
                    int abHeight = insets.top - ViewUtils.getStatusBarHeight();
                    ((PhotoViewerFragment) PhotoViewerActivity.this.fragment).setPaddings(ViewUtils.getStatusBarHeight(), insets.bottom, abHeight);
                    Rect newInsets = new Rect(insets);
                    newInsets.bottom = 0;
                    newInsets.top = 0;
                    return super.fitSystemWindows(newInsets);
                }
            };
            getWindow().addFlags(67108864);
            getWindow().addFlags(134217728);
        } else {
            this.contentView = new FrameLayout(this);
        }
        this.contentView.setId(R.id.fragment_wrapper);
        setContentView(this.contentView);
        getIntent().getBundleExtra("args");
        String fn = getIntent().getStringExtra("class");
        try {
            Class<?> cls = Class.forName("com.vkontakte.android.fragments." + fn);
            this.fragment = (Fragment) cls.newInstance();
            this.fragment.setArguments(getIntent().getBundleExtra("args"));
            getFragmentManager().beginTransaction().replace(R.id.fragment_wrapper, this.fragment, "news").commit();
        } catch (Exception e) {
            Toast.makeText(this, R.string.error, 0).show();
            finish();
        }
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        super.onBackPressed();
        ((PhotoViewerFragment) this.fragment).onPrepareDismiss();
    }

    @Override // android.app.Activity
    public void finish() {
        ((PhotoViewerFragment) this.fragment).animateOut(new Runnable() { // from class: com.vkontakte.android.PhotoViewerActivity.3
            @Override // java.lang.Runnable
            public void run() {
                PhotoViewerActivity.super.finish();
                PhotoViewerActivity.this.overridePendingTransition(0, 0);
            }
        });
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() != 16908332) {
            return super.onOptionsItemSelected(item);
        }
        onBackPressed();
        return true;
    }

    public void forceFinish() {
        super.finish();
    }
}
