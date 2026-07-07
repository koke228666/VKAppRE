package uk.co.senab.actionbarpulltorefresh.library.sdk;

import android.view.View;

/* JADX INFO: loaded from: classes.dex */
class CompatV16 {
    CompatV16() {
    }

    static void postOnAnimation(View view, Runnable runnable) {
        view.postOnAnimation(runnable);
    }
}
