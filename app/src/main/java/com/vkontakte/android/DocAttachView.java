package com.vkontakte.android;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.vkontakte.android.ui.GifView;
import java.io.File;

/* JADX INFO: loaded from: classes.dex */
public class DocAttachView extends LinearLayout implements View.OnClickListener, View.OnLongClickListener {
    private static GifView gifView;
    public String fileName;
    public String thumb;
    String url;

    public DocAttachView(Context context) {
        super(context);
        this.url = "";
    }

    public DocAttachView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.url = "";
        setOnClickListener(this);
        setOnLongClickListener(this);
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (gifView != null && gifView.getParent() == this) {
            gifView = null;
        }
    }

    public void setData(String docName, String dlLink, int size, String thumb) {
        this.url = dlLink;
        this.fileName = docName;
        this.thumb = thumb;
        ((TextView) findViewById(R.id.att_doc_title)).setText(docName);
        if (this.url == null || this.url.length() == 0) {
            setOnClickListener(null);
            setOnLongClickListener(null);
            setBackgroundColor(-1);
            getChildAt(0).setLayoutParams(new LinearLayout.LayoutParams(Global.scale(150.0f), Global.scale(150.0f)));
        }
    }

    @Override // android.widget.LinearLayout, android.view.View
    public void onMeasure(int w, int h) {
        super.onMeasure(w, h);
        if (this.thumb == null || this.thumb.length() == 0 || (gifView != null && gifView.getParent() == this)) {
            setMeasuredDimension(View.MeasureSpec.getSize(w), getMeasuredHeight());
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        if (this.fileName.endsWith(".gif")) {
            if (gifView == null) {
                gifView = new GifView(getContext());
                getChildAt(0).setVisibility(8);
                addView(gifView);
                gifView.loadURL(this.url);
                return;
            }
            boolean otherView = gifView.getParent() != this;
            ((ViewGroup) gifView.getParent()).getChildAt(0).setVisibility(0);
            ((ViewGroup) gifView.getParent()).removeView(gifView);
            gifView = null;
            requestLayout();
            if (otherView) {
                onClick(v);
                return;
            }
            return;
        }
        if (this.url.startsWith("http")) {
            if (this.thumb != null && this.thumb.length() > 0) {
                Bundle args = new Bundle();
                args.putString("doc_url", this.url);
                args.putString("doc_title", this.fileName);
                Navigate.to("PhotoViewerFragment", args, (Activity) getContext(), true, -1, -1);
                return;
            }
            if (Build.VERSION.SDK_INT >= 14) {
                Uri uri = Uri.parse(this.url);
                DownloadManager.Request req = new DownloadManager.Request(uri);
                req.setDestinationUri(Uri.fromFile(new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), uri.getLastPathSegment())));
                if (Build.VERSION.SDK_INT >= 14) {
                    req.setNotificationVisibility(1);
                    req.allowScanningByMediaScanner();
                }
                DownloadManager mgr = (DownloadManager) getContext().getSystemService("download");
                mgr.enqueue(req);
                return;
            }
            Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(this.url));
            getContext().startActivity(intent);
        }
    }

    public void reset() {
        if (gifView != null && gifView.getParent() == this) {
            ((ViewGroup) gifView.getParent()).getChildAt(0).setVisibility(0);
            ((ViewGroup) gifView.getParent()).removeView(gifView);
            gifView = null;
            requestLayout();
        }
    }

    @Override // android.view.View.OnLongClickListener
    public boolean onLongClick(View v) {
        if (!this.fileName.endsWith(".gif")) {
            return false;
        }
        Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(this.url));
        getContext().startActivity(intent);
        return true;
    }
}
