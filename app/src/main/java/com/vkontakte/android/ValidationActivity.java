package com.vkontakte.android;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.CookieSyncManager;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import com.facebook.widget.FacebookDialog;
import com.vkontakte.android.fragments.GiftCategoryFragment;

/* JADX INFO: loaded from: classes.dex */
public class ValidationActivity extends Activity {
    public static final int VRESULT_CANCEL = 1;
    public static final int VRESULT_NONE = 0;
    public static final int VRESULT_RETRY = 2;
    public static int result = 0;
    private boolean phoneEntered = false;
    private ProgressDialog progress;
    private WebView webView;

    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        getActionBar().hide();
        this.webView = new WebView(this);
        CookieSyncManager.createInstance(this);
        CookieSyncManager.getInstance().sync();
        this.webView.getSettings().setJavaScriptEnabled(true);
        this.webView.getSettings().setSupportMultipleWindows(true);
        this.webView.setWebViewClient(new WebViewClient() { // from class: com.vkontakte.android.ValidationActivity.1
            @Override // android.webkit.WebViewClient
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                Uri uri = Uri.parse(url);
                if ("openvk.xyz".equals(uri.getHost()) && "/blank.html".equals(uri.getPath())) {
                    Uri uri2 = Uri.parse(url.replace('#', '?'));
                    if (ValidationActivity.this.getIntent().getBooleanExtra("return_result", false)) {
                        if (uri2.getQueryParameter("success") != null && uri2.getQueryParameter("access_token") != null) {
                            Intent intent = new Intent();
                            intent.putExtra("access_token", uri2.getQueryParameter("access_token"));
                            intent.putExtra("secret", uri2.getQueryParameter("secret"));
                            intent.putExtra("user_id", Integer.parseInt(uri2.getQueryParameter("user_id")));
                            ValidationActivity.this.setResult(-1, intent);
                        } else {
                            ValidationActivity.this.setResult(0);
                        }
                        ValidationActivity.this.finish();
                    } else if (uri2.getQueryParameter("fail") != null) {
                        LongPollService.logOut(true, false);
                        ValidationActivity.result = 1;
                        ValidationActivity.this.finish();
                    } else if (uri2.getQueryParameter(FacebookDialog.COMPLETION_GESTURE_CANCEL) != null) {
                        ValidationActivity.result = 1;
                        ValidationActivity.this.finish();
                    } else if (uri2.getQueryParameter("success") != null) {
                        if (ValidationActivity.this.getIntent().hasExtra("device_token")) {
                            String devToken = ValidationActivity.this.getIntent().getStringExtra("device_token");
                            ValidationActivity.this.getSharedPreferences(null, 0).edit().putString("device_token" + Global.uid, devToken).commit();
                        }
                        if (uri2.getQueryParameter("access_token") != null) {
                            String token = uri2.getQueryParameter("access_token");
                            String secret = uri2.getQueryParameter("secret");
                            int uid = Integer.parseInt(uri2.getQueryParameter("user_id"));
                            if (uid != Global.uid) {
                                LongPollService.logOut(true, false);
                            }
                            Global.uid = uid;
                            Global.accessToken = token;
                            Global.secret = secret;
                            SharedPreferences prefs = VKApplication.context.getSharedPreferences(null, 0);
                            prefs.edit().putInt(GiftCategoryFragment.Extra.User, Global.uid).putString("sid", Global.accessToken).putString("secret", Global.secret).putBoolean("new_auth", true).commit();
                        }
                        ValidationActivity.result = 2;
                        ValidationActivity.this.finish();
                    }
                } else {
                    view.loadUrl(url);
                }
                return true;
            }

            @Override // android.webkit.WebViewClient
            public void onPageFinished(WebView webView, String url) {
                CookieSyncManager.getInstance().sync();
                Uri uri = Uri.parse(url);
                if (ValidationActivity.this.getIntent().hasExtra("phone") && "openvk.xyz".equals(uri.getHost()) && "/restore".equals(uri.getPath()) && uri.getQueryParameter("rh") != null) {
                    ValidationActivity.this.webView.loadUrl("javascript:document.getElementsByTagName('input')[0].value='" + ValidationActivity.this.getIntent().getStringExtra("phone") + "';void(0);");
                    ValidationActivity.this.phoneEntered = true;
                }
            }
        });
        this.webView.setWebChromeClient(new WebChromeClient() { // from class: com.vkontakte.android.ValidationActivity.2
            @Override // android.webkit.WebChromeClient
            public void onProgressChanged(WebView view, int progr) {
                boolean visible = progr < 100;
                try {
                    if (visible != ValidationActivity.this.progress.isShowing()) {
                        if (visible) {
                            ValidationActivity.this.progress.show();
                        } else {
                            ValidationActivity.this.progress.dismiss();
                        }
                    }
                } catch (Exception e) {
                }
            }

            @Override // android.webkit.WebChromeClient
            public void onCloseWindow(WebView window) {
                if (ValidationActivity.result == 0 && !ValidationActivity.this.getIntent().getBooleanExtra("return_result", false)) {
                    ValidationActivity.result = 1;
                }
                ValidationActivity.this.finish();
            }

            @Override // android.webkit.WebChromeClient
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, android.os.Message resultMsg) {
                WebView.WebViewTransport t = (WebView.WebViewTransport) resultMsg.obj;
                WebView w = new WebView(view.getContext());
                w.setWebViewClient(new WebViewClient() { // from class: com.vkontakte.android.ValidationActivity.2.1
                    @Override // android.webkit.WebViewClient
                    public boolean shouldOverrideUrlLoading(WebView view2, String url) {
                        ValidationActivity.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(url)));
                        view2.destroy();
                        return true;
                    }
                });
                t.setWebView(w);
                resultMsg.sendToTarget();
                return true;
            }
        });
        this.webView.loadUrl(getIntent().getStringExtra("url"));
        setContentView(this.webView);
        this.progress = new ProgressDialog(this);
        this.progress.setMessage(getString(R.string.loading));
    }

    @Override // android.app.Activity
    public void finish() {
        super.finish();
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (result == 0 && !getIntent().getBooleanExtra("return_result", false)) {
            result = 1;
        }
        super.onBackPressed();
    }
}
