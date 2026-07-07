package com.vkontakte.android;

import android.app.Activity;
import android.app.Fragment;
import android.content.ComponentCallbacks2;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toolbar;
import com.vkontakte.android.fragments.BackListener;
import com.vkontakte.android.fragments.HomeListener;
import com.vkontakte.android.ui.ActionBarHacks;
import com.vkontakte.android.ui.FragmentHelper;
import com.vkontakte.android.ui.NavigationDrawerDelegate;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class FragmentWrapperActivity extends Activity {
    private FrameLayout contentView;
    private List<ActivityResulter> mResulters;
    private NavigationDrawerDelegate navDelegate;

    public interface ActivityResulter {
        void onActivityResult(int i, int i2, Intent intent);
    }

    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        if (getIntent().getBooleanExtra("overlaybar", false)) {
            requestWindowFeature(9);
            setTheme(R.style.NoContentOverlay);
        }
        if (getIntent().getBooleanExtra("feature_progress", false)) {
            requestWindowFeature(2);
        }
        super.onCreate(b);
        String fn = getIntent().getStringExtra("class");
        getWindow().setBackgroundDrawableResource(R.drawable.transparent);
        if (getIntent().hasExtra("in_anim") || getIntent().hasExtra("out_anim")) {
            overridePendingTransition(getIntent().getIntExtra("in_anim", 0), getIntent().getIntExtra("out_anim", 0));
        }
        this.contentView = new FrameLayout(this);
        this.contentView.setId(R.id.fragment_wrapper);
        if (!"PhotoViewerFragment".equals(fn) && !"AudioPlayerFragment".equals(fn) && !"PhotoListFragment".equals(fn)) {
            setupMenu(this.contentView);
        } else {
            setContentView(this.contentView);
        }
        Fragment fragment = initFragment();
        if (!isTaskRoot() || (fragment instanceof HomeListener)) {
            getActionBar().setDisplayHomeAsUpEnabled(true);
        }
        setTitleMarquee();
    }

    @Nullable
    protected Fragment initFragment() {
        return FragmentHelper.replace(this, getIntent().getStringExtra("class"), getIntent().getBundleExtra("args"), this.navDelegate);
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration cfg) {
        super.onConfigurationChanged(cfg);
        setTitleMarquee();
        if (this.navDelegate != null) {
            this.navDelegate.onConfigurationChanged(cfg);
        }
    }

    private void setupMenu(View content) {
        int intro = getSharedPreferences(null, 0).getInt("intro", 0);
        if ((intro & 3) > 0) {
            setContentView(content);
        } else {
            this.navDelegate = new NavigationDrawerDelegate(this, false, false);
            this.navDelegate.setContentView(content);
        }
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (this.navDelegate == null || !this.navDelegate.onBackPressed()) {
            ComponentCallbacks2 componentCallbacks2FindFragmentById = getFragmentManager().findFragmentById(R.id.fragment_wrapper);
            if (componentCallbacks2FindFragmentById == null || !(componentCallbacks2FindFragmentById instanceof BackListener) || !((BackListener) componentCallbacks2FindFragmentById).onBackPressed()) {
                super.onBackPressed();
            }
        }
    }

    @Override // android.app.Activity
    public void setTitle(CharSequence title) {
        getActionBar().setTitle(title);
        setTitleMarquee();
    }

    @Override // android.app.Activity
    public void setTitle(int res) {
        setTitle(getString(res));
    }

    @Override // android.app.Activity
    public boolean onPrepareOptionsMenu(Menu m) {
        if (this.navDelegate != null) {
            this.navDelegate.onPrepareOptionsMenu(m);
        }
        return super.onPrepareOptionsMenu(m);
    }

    @Override // android.app.Activity
    public void onPause() {
        super.onPause();
        AppStateTracker.onActivityPaused();
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        AppStateTracker.onActivityResumed(this);
    }

    private void setTitleMarquee() {
        if (this.contentView != null) {
            this.contentView.postDelayed(new Runnable() { // from class: com.vkontakte.android.FragmentWrapperActivity.1
                @Override // java.lang.Runnable
                public void run() {
                    int btnId;
                    try {
                        if (Build.VERSION.SDK_INT < 21) {
                            int btnId2 = Resources.getSystem().getIdentifier("action_bar_title", "id", "android");
                            if (btnId2 != 0) {
                                FragmentWrapperActivity.this.setTextViewMarquee((TextView) FragmentWrapperActivity.this.findViewById(btnId2));
                            }
                            int btnId3 = Resources.getSystem().getIdentifier("action_bar_subtitle", "id", "android");
                            if (btnId3 != 0) {
                                FragmentWrapperActivity.this.setTextViewMarquee((TextView) FragmentWrapperActivity.this.findViewById(btnId3));
                            }
                            if (Build.VERSION.SDK_INT < 17 && (btnId = Resources.getSystem().getIdentifier("action_bar", "id", "android")) != 0) {
                                ViewGroup vg = (ViewGroup) FragmentWrapperActivity.this.findViewById(btnId);
                                for (int i = 0; i < vg.getChildCount(); i++) {
                                    if (vg.getChildAt(i) instanceof LinearLayout) {
                                        vg.getChildAt(i).setBackgroundDrawable(null);
                                        return;
                                    }
                                }
                                return;
                            }
                            return;
                        }
                        Toolbar ab = (Toolbar) ActionBarHacks.getActionBar(FragmentWrapperActivity.this);
                        for (int i2 = 0; i2 < ab.getChildCount(); i2++) {
                            if (ab.getChildAt(i2) instanceof TextView) {
                                FragmentWrapperActivity.this.setTextViewMarquee((TextView) ab.getChildAt(i2));
                            }
                        }
                    } catch (Exception x) {
                        Log.w("vk", x);
                    }
                }
            }, 100L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setTextViewMarquee(TextView t) {
        t.setEllipsize(TextUtils.TruncateAt.MARQUEE);
        t.setSelected(true);
        t.setHorizontalFadingEdgeEnabled(true);
        t.setFadingEdgeLength(Global.scale(10.0f));
        t.setMarqueeRepeatLimit(2);
        Log.i("vk", "Set Marquee on " + t);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 16908332) {
            ComponentCallbacks2 componentCallbacks2FindFragmentById = getFragmentManager().findFragmentById(R.id.fragment_wrapper);
            if ((componentCallbacks2FindFragmentById instanceof HomeListener) && ((HomeListener) componentCallbacks2FindFragmentById).onHomePressed()) {
                return true;
            }
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onActionModeStarted(ActionMode mode) {
        super.onActionModeStarted(mode);
        ViewUtils.setStatusBarColor(getWindow(), getResources().getColor(R.color.status_bar_action_mode_bg));
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onActionModeFinished(ActionMode mode) {
        super.onActionModeFinished(mode);
        ViewUtils.setStatusBarColor(getWindow(), getResources().getColor(R.color.status_bar_bg));
    }

    @Override // android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (this.mResulters != null) {
            for (ActivityResulter resulter : this.mResulters) {
                resulter.onActivityResult(requestCode, resultCode, data);
            }
        }
    }

    public void registerActivityResult(ActivityResulter result) {
        if (this.mResulters == null) {
            this.mResulters = new ArrayList();
        }
        this.mResulters.add(result);
    }

    public void unregisterActivityResult(ActivityResulter result) {
        if (this.mResulters != null) {
            this.mResulters.remove(result);
        }
    }
}
