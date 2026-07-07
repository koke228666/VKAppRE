package com.vkontakte.android.fragments;

import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import com.google.android.gms.common.GooglePlayServicesUtil;
import com.vkontakte.android.LinkRedirActivity;
import com.vkontakte.android.R;
import com.vkontakte.android.ViewUtils;

/* JADX INFO: loaded from: classes.dex */
public class WebViewFragment extends VKFragment implements BackListener {
    private static final int LINK_REDIR_RESULT = 101;
    private String lastUrl;
    private View mProgress;
    private WebView mWebView;
    private boolean mFirstLoadFinished = false;
    private boolean mLoading = false;
    private WebViewClient mClient = new WebViewClient() { // from class: com.vkontakte.android.fragments.WebViewFragment.1
        @Override // android.webkit.WebViewClient
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            WebViewFragment.this.mLoading = true;
            if (!WebViewFragment.this.mFirstLoadFinished) {
                WebViewFragment.this.mProgress.setVisibility(0);
                view.setVisibility(8);
            }
        }

        @Override // android.webkit.WebViewClient
        public void onPageFinished(WebView view, String url) {
            WebViewFragment.this.mLoading = false;
            WebViewFragment.this.mFirstLoadFinished = true;
            ViewUtils.setVisibilityAnimated(WebViewFragment.this.mProgress, 8);
            ViewUtils.setVisibilityAnimated(view, 0);
            WebViewFragment.this.setTitle(view.getTitle());
        }

        @Override // android.webkit.WebViewClient
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            WebViewFragment.this.lastUrl = url;
            if (WebViewFragment.this.getArguments().getBoolean("open_internally")) {
                Uri uri = Uri.parse(url);
                if (("http".equals(uri.getScheme()) || "https".equals(uri.getScheme())) && !"play.google.com".equals(uri.getHost())) {
                    view.loadUrl(url);
                } else {
                    Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(url));
                    if ("play.google.com".equals(uri.getHost())) {
                        intent.setPackage(GooglePlayServicesUtil.GOOGLE_PLAY_STORE_PACKAGE);
                    }
                    WebViewFragment.this.startActivity(intent);
                    if (!WebViewFragment.this.getActivity().isTaskRoot()) {
                        WebViewFragment.this.getActivity().finish();
                    }
                }
            } else {
                Intent intent2 = new Intent("android.intent.action.VIEW", Uri.parse(url));
                intent2.setComponent(new ComponentName(WebViewFragment.this.getActivity(), (Class<?>) LinkRedirActivity.class));
                intent2.putExtra("no_browser", true);
                WebViewFragment.this.startActivityForResult(intent2, 101);
            }
            return true;
        }
    };
    private WebChromeClient mChromeClient = new WebChromeClient() { // from class: com.vkontakte.android.fragments.WebViewFragment.2
        @Override // android.webkit.WebChromeClient
        public void onProgressChanged(WebView view, int newProgress) {
            WebViewFragment.this.getActivity().setProgress(newProgress);
        }

        @Override // android.webkit.WebChromeClient
        public void onReceivedTitle(WebView view, String title) {
            WebViewFragment.this.setTitle(title);
        }

        @Override // android.webkit.WebChromeClient
        public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
            WebView.WebViewTransport t = (WebView.WebViewTransport) resultMsg.obj;
            WebView w = new WebView(view.getContext());
            w.setWebViewClient(new WebViewClient() { // from class: com.vkontakte.android.fragments.WebViewFragment.2.1
                @Override // android.webkit.WebViewClient
                public boolean shouldOverrideUrlLoading(WebView view2, String url) {
                    Intent intent = new Intent(WebViewFragment.this.getActivity(), (Class<?>) LinkRedirActivity.class);
                    intent.setData(Uri.parse(url));
                    WebViewFragment.this.startActivity(intent);
                    view2.destroy();
                    return true;
                }
            });
            t.setWebView(w);
            resultMsg.sendToTarget();
            return true;
        }
    };

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_web_view, container, false);
    }

    @Override // android.app.Fragment
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == 101 && resultCode == 0 && this.mWebView != null) {
            this.mWebView.loadUrl(this.lastUrl);
        }
    }

    @Override // com.vkontakte.android.fragments.VKFragment, android.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        this.mWebView = (WebView) view.findViewById(R.id.webview);
        this.mWebView.setWebViewClient(this.mClient);
        this.mWebView.setWebChromeClient(this.mChromeClient);
        this.mWebView.getSettings().setSupportMultipleWindows(true);
        this.mWebView.getSettings().setJavaScriptEnabled(true);
        this.mProgress = view.findViewById(R.id.progress);
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onDestroyView() {
        super.onDestroyView();
        this.mWebView.setWebChromeClient(null);
        this.mWebView.setWebViewClient(null);
        this.mWebView = null;
        this.mProgress = null;
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        if (!this.mFirstLoadFinished && !this.mLoading) {
            this.mWebView.loadUrl(getArguments().getString("url"));
        }
    }

    @Override // com.vkontakte.android.fragments.BackListener
    public boolean onBackPressed() {
        if (this.mWebView == null || !this.mWebView.canGoBack()) {
            return false;
        }
        this.mWebView.goBack();
        return true;
    }
}
