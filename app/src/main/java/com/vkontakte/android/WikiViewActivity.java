package com.vkontakte.android;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.webkit.JavascriptInterface;
import android.webkit.JsResult;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.ShareActionProvider;
import com.vkontakte.android.Photo;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.pages.NotesGetById;
import com.vkontakte.android.api.pages.PagesGetHTML;
import java.io.InputStream;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class WikiViewActivity extends Activity {
    private Bundle curMeta;
    private ProgressBar progress;
    private APIRequest req;
    private ShareActionProvider shareActionProvider;
    private String template;
    private WebView webView;
    private ArrayList<HistoryEntry> history = new ArrayList<>();
    private boolean isLoaded = false;
    private boolean injectedScript = false;

    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(getIntent().getStringExtra("title"));
        requestWindowFeature(2);
        getActionBar().setDisplayHomeAsUpEnabled(true);
        this.webView = new WebView(this);
        this.webView.getSettings().setJavaScriptEnabled(true);
        this.webView.setWebViewClient(new WebClient());
        this.webView.setWebChromeClient(new WebChrome());
        this.webView.addJavascriptInterface(new WebCallback(), "vknative");
        FrameLayout wrap = new FrameLayout(this);
        wrap.addView(this.webView);
        this.progress = new ProgressBar(this);
        wrap.addView(this.progress, new FrameLayout.LayoutParams(Global.scale(40.0f), Global.scale(40.0f), 17));
        setContentView(wrap);
        try {
            InputStream is = getResources().getAssets().open(getIntent().getBooleanExtra("site", false) ? "wiki_template_article.htm" : "wiki_template.htm");
            byte[] buf = new byte[is.available()];
            is.read(buf);
            this.template = new String(buf, "UTF-8");
        } catch (Exception e) {
        }
        if (getIntent().hasExtra("nid")) {
            loadNote(getIntent().getIntExtra("oid", 0), getIntent().getIntExtra("nid", 0));
        } else {
            loadPage();
        }
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() != 16908332) {
            return false;
        }
        finish();
        return true;
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        if (getIntent().getBooleanExtra("site", false)) {
            MenuItem item = menu.add(0, R.id.attach, 0, "");
            item.setShowAsAction(2);
            this.shareActionProvider = new ShareActionProvider(getActionBar().getThemedContext());
            item.setActionProvider(this.shareActionProvider);
            return true;
        }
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

    @Override // android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        if (this.req != null) {
            this.req.cancel();
            this.req = null;
        }
    }

    private void loadPage() {
        if (getIntent().getIntExtra("oid", 0) == 0) {
            this.req = new PagesGetHTML(getIntent().getStringExtra("title")).setCallback(new Callback<PagesGetHTML.Result>() { // from class: com.vkontakte.android.WikiViewActivity.1
                @Override // com.vkontakte.android.api.Callback
                public void success(PagesGetHTML.Result res) {
                    WikiViewActivity.this.curMeta = res.meta;
                    WikiViewActivity.this.displayPage(res.url);
                    WikiViewActivity.this.setTitle(res.title);
                    WikiViewActivity.this.pushHistory(0, 0, res.title);
                    WikiViewActivity.this.req = null;
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse err) {
                    WikiViewActivity.this.showError(err.code);
                    WikiViewActivity.this.req = null;
                }
            }).exec(this);
        } else if (getIntent().getIntExtra("pid", 0) == 0) {
            this.req = new PagesGetHTML(getIntent().getIntExtra("oid", 0), getIntent().getStringExtra("title")).setCallback(new Callback<PagesGetHTML.Result>() { // from class: com.vkontakte.android.WikiViewActivity.2
                @Override // com.vkontakte.android.api.Callback
                public void success(PagesGetHTML.Result res) {
                    WikiViewActivity.this.curMeta = res.meta;
                    WikiViewActivity.this.displayPage(res.url);
                    WikiViewActivity.this.setTitle(res.title);
                    WikiViewActivity.this.pushHistory(WikiViewActivity.this.getIntent().getIntExtra("oid", 0), 0, WikiViewActivity.this.getIntent().getStringExtra("title"));
                    WikiViewActivity.this.req = null;
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse err) {
                    WikiViewActivity.this.showError(err.code);
                    WikiViewActivity.this.req = null;
                }
            }).exec(this);
        } else {
            this.req = new PagesGetHTML(getIntent().getIntExtra("oid", 0), getIntent().getIntExtra("pid", 0), getIntent().getBooleanExtra("site", false)).setCallback(new Callback<PagesGetHTML.Result>() { // from class: com.vkontakte.android.WikiViewActivity.3
                @Override // com.vkontakte.android.api.Callback
                public void success(PagesGetHTML.Result res) {
                    WikiViewActivity.this.curMeta = res.meta;
                    WikiViewActivity.this.displayPage(res.url);
                    WikiViewActivity.this.setTitle(res.title);
                    WikiViewActivity.this.pushHistory(WikiViewActivity.this.getIntent().getIntExtra("oid", 0), WikiViewActivity.this.getIntent().getIntExtra("pid", 0), null);
                    WikiViewActivity.this.req = null;
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse err) {
                    WikiViewActivity.this.showError(err.code);
                    WikiViewActivity.this.req = null;
                }
            }).exec(this);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadPage(final int oid, final String title, final boolean useHistory) {
        this.req = new PagesGetHTML(oid, title).setCallback(new Callback<PagesGetHTML.Result>() { // from class: com.vkontakte.android.WikiViewActivity.4
            @Override // com.vkontakte.android.api.Callback
            public void success(PagesGetHTML.Result res) {
                WikiViewActivity.this.curMeta = res.meta;
                WikiViewActivity.this.displayPage(res.url);
                WikiViewActivity.this.setTitle(res.title);
                if (useHistory) {
                    WikiViewActivity.this.pushHistory(oid, 0, title);
                }
                WikiViewActivity.this.req = null;
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse err) {
                WikiViewActivity.this.showError(err.code);
                WikiViewActivity.this.req = null;
            }
        }).exec(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadPage(final int oid, final int id, final boolean useHistory) {
        this.req = new PagesGetHTML(oid, id, getIntent().getBooleanExtra("site", false)).setCallback(new Callback<PagesGetHTML.Result>() { // from class: com.vkontakte.android.WikiViewActivity.5
            @Override // com.vkontakte.android.api.Callback
            public void success(PagesGetHTML.Result res) {
                WikiViewActivity.this.curMeta = res.meta;
                WikiViewActivity.this.displayPage(res.url);
                WikiViewActivity.this.setTitle(res.title);
                if (useHistory) {
                    WikiViewActivity.this.pushHistory(oid, id, null);
                }
                WikiViewActivity.this.req = null;
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse err) {
                WikiViewActivity.this.showError(err.code);
                WikiViewActivity.this.req = null;
            }
        }).exec(this);
    }

    private void loadNote(int oid, int nid) {
        this.req = new NotesGetById(oid, nid).setCallback(new Callback<NotesGetById.Result>() { // from class: com.vkontakte.android.WikiViewActivity.6
            @Override // com.vkontakte.android.api.Callback
            public void success(NotesGetById.Result res) {
                WikiViewActivity.this.displayPage(res.url);
                WikiViewActivity.this.setTitle(res.title);
                WikiViewActivity.this.req = null;
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse err) {
                WikiViewActivity.this.showError(err.code);
                WikiViewActivity.this.req = null;
            }
        }).exec(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showError(int code) {
        int msg = R.string.err_text;
        if (code == 100) {
            msg = R.string.wiki_page_not_found;
        } else if (code == 15) {
            msg = R.string.wiki_page_no_access;
        }
        try {
            new AlertDialog.Builder(this).setTitle(R.string.error).setMessage(msg).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.WikiViewActivity.8
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    if (!WikiViewActivity.this.isLoaded) {
                        WikiViewActivity.this.onBackPressed();
                    }
                }
            }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.WikiViewActivity.7
                @Override // android.content.DialogInterface.OnCancelListener
                public void onCancel(DialogInterface dialog) {
                    if (!WikiViewActivity.this.isLoaded) {
                        WikiViewActivity.this.onBackPressed();
                    }
                }
            }).show();
        } catch (Exception e) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void injectScript() {
        Log.i("vk", "Injecting script!");
        this.webView.loadUrl("javascript:{var phts=document.getElementsByClassName('al_photo');var phUrls=[];for(var i=0;i<phts.length;i++){phUrls.push(phts[i].getElementsByTagName('img')[0].attributes['data-src_big'].value);phts[i].setAttribute('data-index', i);phts[i].onclick=function(){window.vknative.openPhotos(phUrls, parseInt(this.attributes['data-index'].value));return false;}}var auds={oids:[], aids:[], durations:[], artists:[], titles:[], urls:[]};var adivs=document.getElementsByClassName('audio_item');for(var i=0;i<adivs.length;i++){auds.oids.push(parseInt(adivs[i].attributes['data-id'].value.split('_')[0]));auds.aids.push(parseInt(adivs[i].attributes['data-id'].value.split('_')[1]));auds.durations.push(parseInt(adivs[i].getElementsByClassName('ai_dur')[0].attributes['data-dur'].value));auds.artists.push(adivs[i].getElementsByClassName('ai_artist')[0].innerText);auds.titles.push(adivs[i].getElementsByClassName('ai_title')[0].innerText);auds.urls.push(adivs[i].getElementsByTagName('input')[0].value);adivs[i].setAttribute('data-index', i);adivs[i].onclick=function(){window.vknative.playAudio(auds.oids, auds.aids, auds.artists, auds.titles, auds.urls, auds.durations, parseInt(this.attributes['data-index'].value));return false;}}void(0);};");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void displayPage(String html) {
        this.isLoaded = true;
        if (getIntent().getBooleanExtra("site", false) && this.shareActionProvider != null) {
            Intent intent = new Intent("android.intent.action.SEND");
            intent.putExtra("android.intent.extra.TEXT", this.curMeta.getString("title") + "\n" + this.curMeta.getString("url"));
            intent.setType("text/plain");
            this.shareActionProvider.setShareIntent(intent);
        }
        this.injectedScript = false;
        this.webView.loadUrl(html);
    }

    private class WebClient extends WebViewClient {
        private WebClient() {
        }

        /* JADX WARN: Removed duplicated region for block: B:20:0x00bb  */
        @Override // android.webkit.WebViewClient
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public boolean shouldOverrideUrlLoading(android.webkit.WebView r12, java.lang.String r13) {
            /*
                Method dump skipped, instruction units count: 223
                To view this dump change 'Code comments level' option to 'DEBUG'
            */
            throw new UnsupportedOperationException("Method not decompiled: com.vkontakte.android.WikiViewActivity.WebClient.shouldOverrideUrlLoading(android.webkit.WebView, java.lang.String):boolean");
        }

        @Override // android.webkit.WebViewClient
        public void onPageFinished(WebView wv, String url) {
            WikiViewActivity.this.injectScript();
        }
    }

    private class WebChrome extends WebChromeClient {
        private WebChrome() {
        }

        @Override // android.webkit.WebChromeClient
        public void onProgressChanged(WebView view, int newProgress) {
            WikiViewActivity.this.setProgress(newProgress * 100);
            if (newProgress > 0 && WikiViewActivity.this.progress.getVisibility() != 8) {
                WikiViewActivity.this.progress.setVisibility(8);
            }
            if (newProgress >= 50 && !WikiViewActivity.this.injectedScript) {
                WikiViewActivity.this.injectScript();
                WikiViewActivity.this.injectedScript = true;
            }
        }

        @Override // android.webkit.WebChromeClient
        public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
            Log.i("vk", "ALERT -> " + message);
            return true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pushHistory(int oid, int pid, String title) {
        HistoryEntry he = new HistoryEntry();
        he.oid = oid;
        he.pid = pid;
        he.title = title;
        this.history.add(he);
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (this.history.size() == 0) {
            super.onBackPressed();
            return;
        }
        this.history.remove(this.history.size() - 1);
        if (this.history.size() == 0) {
            super.onBackPressed();
            return;
        }
        HistoryEntry e = this.history.get(this.history.size() - 1);
        if (e.title == null) {
            loadPage(e.oid, e.pid, false);
        } else if (e.pid == 0) {
            loadPage(e.oid, e.title, false);
        } else {
            super.onBackPressed();
        }
    }

    private static class HistoryEntry {
        int oid;
        int pid;
        String title;

        private HistoryEntry() {
        }
    }

    private class WebCallback {
        private WebCallback() {
        }

        @JavascriptInterface
        public void playAudio(int[] oid, int[] aid, String[] artist, String[] title, String[] url, int[] duration, int index) {
            ArrayList<AudioFile> list = new ArrayList<>();
            for (int i = 0; i < oid.length; i++) {
                list.add(new AudioFile(aid[i], oid[i], artist[i], title[i], duration[i], url[i]));
            }
            Intent intent = new Intent(WikiViewActivity.this, (Class<?>) AudioPlayerService.class);
            intent.putExtra("action", 2);
            intent.putExtra("list_al", list);
            intent.putExtra("position", index);
            WikiViewActivity.this.startService(intent);
            Intent intent2 = new Intent(WikiViewActivity.this, (Class<?>) AudioPlayerService.class);
            intent2.putExtra("action", 4);
            WikiViewActivity.this.startService(intent2);
        }

        @JavascriptInterface
        public void openPage(int oid, int pid) {
            WikiViewActivity.this.loadPage(oid, pid, true);
        }

        @JavascriptInterface
        public void openPhotos(String[] urls, int pos) {
            ArrayList<Photo> photos = new ArrayList<>();
            for (String url : urls) {
                Photo p = new Photo();
                Photo.Image im = new Photo.Image();
                im.type = 'x';
                String[] ss = url.split("\\|");
                im.url = ss[0];
                p.sizes.add(im);
                photos.add(p);
            }
            Bundle args = new Bundle();
            args.putParcelableArrayList("list", photos);
            args.putInt("position", pos);
            Navigate.to("PhotoViewerFragment", args, WikiViewActivity.this, true, -1, -1);
        }
    }
}
