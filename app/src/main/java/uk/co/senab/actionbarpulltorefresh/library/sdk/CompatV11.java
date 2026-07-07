package uk.co.senab.actionbarpulltorefresh.library.sdk;

import android.animation.ValueAnimator;
import android.view.View;

/* JADX INFO: loaded from: classes.dex */
class CompatV11 {
    CompatV11() {
    }

    static void setAlpha(View view, float alpha) {
        view.setAlpha(alpha);
    }

    static void postOnAnimation(View view, Runnable runnable) {
        view.postDelayed(runnable, ValueAnimator.getFrameDelay());
    }
}
