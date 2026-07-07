package com.vkontakte.android;

import android.app.Activity;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class VKFragmentActivity extends Activity {
    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setBackgroundDrawableResource(R.drawable.transparent);
        if (!isTaskRoot() && getActionBar() != null) {
            getActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() != 16908332) {
            return super.onOptionsItemSelected(item);
        }
        onBackPressed();
        return true;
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

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration cfg) {
        super.onConfigurationChanged(cfg);
        setTitleMarquee();
    }

    @Override // android.app.Activity
    public void setTitle(CharSequence title) {
        super.setTitle(title);
        setTitleMarquee();
    }

    @Override // android.app.Activity
    public void setTitle(int res) {
        super.setTitle(res);
        setTitleMarquee();
    }

    private void setTitleMarquee() {
        if (getWindow().getDecorView() != null) {
            getWindow().getDecorView().postDelayed(new Runnable() { // from class: com.vkontakte.android.VKFragmentActivity.1
                @Override // java.lang.Runnable
                public void run() {
                    int btnId;
                    try {
                        int btnId2 = Resources.getSystem().getIdentifier("action_bar_title", "id", "android");
                        if (btnId2 != 0) {
                            VKFragmentActivity.this.setTextViewMarquee((TextView) VKFragmentActivity.this.findViewById(btnId2));
                        }
                        int btnId3 = Resources.getSystem().getIdentifier("action_bar_subtitle", "id", "android");
                        if (btnId3 != 0) {
                            VKFragmentActivity.this.setTextViewMarquee((TextView) VKFragmentActivity.this.findViewById(btnId3));
                        }
                        if (Build.VERSION.SDK_INT < 17 && (btnId = Resources.getSystem().getIdentifier("action_bar", "id", "android")) != 0) {
                            ViewGroup vg = (ViewGroup) VKFragmentActivity.this.findViewById(btnId);
                            for (int i = 0; i < vg.getChildCount(); i++) {
                                if (vg.getChildAt(i) instanceof LinearLayout) {
                                    vg.getChildAt(i).setBackgroundDrawable(null);
                                    return;
                                }
                            }
                        }
                    } catch (Exception e) {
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
    }
}
