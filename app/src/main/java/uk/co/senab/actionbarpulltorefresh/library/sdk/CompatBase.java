package uk.co.senab.actionbarpulltorefresh.library.sdk;

import android.view.View;

/* JADX INFO: loaded from: classes.dex */
class CompatBase {
    CompatBase() {
    }

    static void setAlpha(View view, float alpha) {
    }

    static void postOnAnimation(View view, Runnable runnable) {
        view.postDelayed(runnable, 10L);
    }
}
