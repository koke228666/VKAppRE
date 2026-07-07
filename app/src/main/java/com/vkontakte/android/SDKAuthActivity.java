package com.vkontakte.android;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.Signature;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.Toast;
import com.facebook.AppEventsConstants;
import com.facebook.android.Facebook;
import com.facebook.internal.ServerProtocol;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.ui.ErrorView;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class SDKAuthActivity extends VKActivity {
    private static final String TAG = "vk_sdk_auth";
    private FrameLayout contentView;
    private ErrorView error;
    private ProgressBar progress;
    private WebView webView;

    @Override // com.vkontakte.android.VKActivity, android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        if (getCallingPackage() == null) {
            Toast.makeText(this, "Be sure to call this using startActivityForResult()", 1).show();
            finish();
            return;
        }
        this.progress = new ProgressBar(this);
        this.contentView = new FrameLayout(this);
        this.contentView.setBackgroundColor(-1);
        this.webView = new WebView(this);
        this.webView.setWebViewClient(new WebClient());
        this.webView.setWebChromeClient(new ChromeClient());
        this.webView.getSettings().setJavaScriptEnabled(true);
        this.webView.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.vkontakte.android.SDKAuthActivity.1
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                return true;
            }
        });
        this.webView.setLongClickable(false);
        this.contentView.addView(this.webView);
        this.contentView.addView(this.progress, new FrameLayout.LayoutParams(Global.scale(40.0f), Global.scale(40.0f), 17));
        this.error = (ErrorView) View.inflate(this, R.layout.error, null);
        this.error.setVisibility(8);
        this.contentView.addView(this.error);
        setContentView(this.contentView);
        this.webView.setVisibility(8);
        this.error.setOnRetryListener(new View.OnClickListener() { // from class: com.vkontakte.android.SDKAuthActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SDKAuthActivity.this.error.setVisibility(8);
                SDKAuthActivity.this.webView.reload();
            }
        });
        if (Global.accessToken != null) {
            loadPage();
        } else {
            startActivityForResult(new Intent(this, (Class<?>) AuthActivity.class), 100);
        }
    }

    public String getSig(HashMap<String, String> params) {
        Set<String> e = params.keySet();
        ArrayList<String> parts = new ArrayList<>();
        for (String key : e) {
            parts.add(key + "=" + params.get(key));
        }
        String src = "/authorize?" + TextUtils.join("&", parts);
        return APIRequest.md5(src + Global.secret);
    }

    private void loadPage() {
        String pkg = getCallingPackage();
        String certFp = "";
        try {
            PackageInfo info = getPackageManager().getPackageInfo(pkg, 64);
            Signature sig = info.signatures[0];
            MessageDigest md = MessageDigest.getInstance("SHA1");
            md.update(sig.toByteArray());
            byte[] sha = md.digest();
            certFp = "";
            for (byte sb : sha) {
                certFp = certFp + String.format("%02X", Byte.valueOf(sb));
            }
        } catch (Exception x) {
            Log.w(TAG, x);
        }
        LinkedHashMap<String, String> params = new LinkedHashMap<>();
        params.put("client_id", getIntent().getIntExtra("client_id", 0) + "");
        params.put("scope", getIntent().getStringExtra("scope"));
        params.put(ServerProtocol.DIALOG_PARAM_REDIRECT_URI, "https://oauth.vk.com/blank.html");
        params.put(ServerProtocol.DIALOG_PARAM_DISPLAY, "android");
        params.put(ServerProtocol.DIALOG_PARAM_RESPONSE_TYPE, ServerProtocol.DIALOG_RESPONSE_TYPE_TOKEN);
        params.put("access_token", Global.accessToken);
        params.put("sdk_package", pkg);
        params.put("sdk_fingerprint", certFp);
        params.put("lang", Global.getDeviceLang());
        if (getIntent().hasExtra("revoke")) {
            params.put("revoke", AppEventsConstants.EVENT_PARAM_VALUE_YES);
        }
        Uri.Builder bldr = new Uri.Builder().scheme("https").authority("oauth.vk.com").path("/authorize");
        Set<String> e = params.keySet();
        for (String k : e) {
            bldr.appendQueryParameter(k, params.get(k));
        }
        bldr.appendQueryParameter("sig", getSig(params));
        String url = bldr.build().toString();
        this.webView.loadUrl(url);
    }

    @Override // android.app.Activity
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        if (reqCode == 100) {
            if (resCode == -1) {
                loadPage();
            } else {
                setResult(0);
                finish();
            }
        }
    }

    private class ChromeClient extends WebChromeClient {
        private ChromeClient() {
        }

        @Override // android.webkit.WebChromeClient
        public void onProgressChanged(WebView view, int progr) {
            boolean visible = progr < 100;
            if (visible != (SDKAuthActivity.this.progress.getVisibility() == 0)) {
                if (visible) {
                    SDKAuthActivity.this.progress.setVisibility(0);
                } else {
                    SDKAuthActivity.this.progress.setVisibility(8);
                }
            }
            SDKAuthActivity.this.webView.setVisibility((visible || SDKAuthActivity.this.error.getVisibility() == 0) ? 8 : 0);
        }
    }

    private class WebClient extends WebViewClient {
        private WebClient() {
        }

        @Override // android.webkit.WebViewClient
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            Uri uri = Uri.parse(url);
            if ("oauth.vk.com".equals(uri.getHost()) && "/blank.html".equals(uri.getPath())) {
                Uri uri2 = Uri.parse(url.replace('#', '?'));
                if (uri2.getQueryParameter("error") != null) {
                    Log.w(SDKAuthActivity.TAG, "Auth not successful [fail]: " + url);
                    Intent result = new Intent();
                    result.putExtra("error", uri2.getQueryParameter("error"));
                    result.putExtra("error_reason", uri2.getQueryParameter("error_reason"));
                    result.putExtra("error_description", uri2.getQueryParameter("error_description"));
                    SDKAuthActivity.this.setResult(0, result);
                    SDKAuthActivity.this.finish();
                    return true;
                }
                if (uri2.getQueryParameter("access_token") != null) {
                    String token = uri2.getQueryParameter("access_token");
                    String secret = uri2.getQueryParameter("secret");
                    String expiresIn = uri2.getQueryParameter(Facebook.EXPIRES);
                    String email = uri2.getQueryParameter("email");
                    int uid = Integer.parseInt(uri2.getQueryParameter("user_id"));
                    Intent result2 = new Intent();
                    result2.putExtra("access_token", token);
                    if (secret != null) {
                        result2.putExtra("secret", secret);
                    }
                    if (email != null) {
                        result2.putExtra("email", email);
                    }
                    result2.putExtra("user_id", uid);
                    result2.putExtra("https_required", VKApplication.context.getSharedPreferences(null, 0).getBoolean("forceHTTPS", false) ? AppEventsConstants.EVENT_PARAM_VALUE_YES : AppEventsConstants.EVENT_PARAM_VALUE_NO);
                    if (expiresIn != null) {
                        try {
                            result2.putExtra(Facebook.EXPIRES, Integer.parseInt(expiresIn));
                        } catch (Exception e) {
                        }
                    }
                    Log.i(SDKAuthActivity.TAG, "Auth ok");
                    SDKAuthActivity.this.setResult(-1, result2);
                    SDKAuthActivity.this.finish();
                    return true;
                }
                Log.w(SDKAuthActivity.TAG, "Auth not successful [unknown]: " + url);
                SDKAuthActivity.this.setResult(0);
                SDKAuthActivity.this.finish();
                return true;
            }
            view.loadUrl(url);
            return true;
        }

        @Override // android.webkit.WebViewClient
        public void onReceivedError(WebView view, int errCode, String descr, String url) {
            SDKAuthActivity.this.error.setErrorInfo(errCode, descr);
            SDKAuthActivity.this.error.setVisibility(0);
            SDKAuthActivity.this.webView.setVisibility(8);
        }
    }
}
