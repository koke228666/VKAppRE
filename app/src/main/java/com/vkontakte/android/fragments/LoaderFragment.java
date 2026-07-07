package com.vkontakte.android.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import com.vkontakte.android.Global;
import com.vkontakte.android.R;
import com.vkontakte.android.ViewUtils;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.ui.ErrorView;

/* JADX INFO: loaded from: classes.dex */
public abstract class LoaderFragment extends ContainerFragment {
    protected View content;
    protected FrameLayout contentView;
    protected APIRequest currentRequest;
    protected ErrorView errorView;
    protected ProgressBar progress;
    protected boolean dataLoading = false;
    protected boolean loaded = false;

    protected abstract View createContentView();

    protected abstract void doLoadData();

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.contentView = new FrameLayout(getActivity());
        this.contentView.setBackgroundColor(-1);
        this.content = createContentView();
        this.contentView.addView(this.content);
        this.progress = new ProgressBar(getActivity());
        this.contentView.addView(this.progress, new FrameLayout.LayoutParams(Global.scale(40.0f), Global.scale(40.0f), 17));
        this.errorView = (ErrorView) View.inflate(getActivity(), R.layout.error, null);
        this.contentView.addView(this.errorView);
        if (!this.loaded) {
            this.content.setVisibility(8);
            this.progress.setVisibility(0);
        } else {
            this.content.setVisibility(0);
            this.progress.setVisibility(8);
        }
        this.errorView.setVisibility(8);
        this.errorView.setOnRetryListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.LoaderFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                LoaderFragment.this.onErrorRetryClick();
            }
        });
        return this.contentView;
    }

    protected void onErrorRetryClick() {
        ViewUtils.setVisibilityAnimated(this.errorView, 8);
        ViewUtils.setVisibilityAnimated(this.progress, 0);
        loadData();
    }

    protected void loadData() {
        showProgress();
        this.dataLoading = true;
        doLoadData();
    }

    protected void dataLoaded() {
        this.loaded = true;
        showContent();
    }

    protected void showContent() {
        if (this.content != null) {
            ViewUtils.setVisibilityAnimated(this.content, 0);
            ViewUtils.setVisibilityAnimated(this.errorView, 8);
            ViewUtils.setVisibilityAnimated(this.progress, 8);
        }
    }

    protected void showProgress() {
        if (this.content != null) {
            ViewUtils.setVisibilityAnimated(this.content, 8);
            ViewUtils.setVisibilityAnimated(this.errorView, 8);
            ViewUtils.setVisibilityAnimated(this.progress, 0);
        }
    }

    public void onError(APIRequest.ErrorResponse error) {
        onError(error.code, error.message);
    }

    protected void onError(int code, String msg) {
        this.dataLoading = false;
        this.currentRequest = null;
        if (this.errorView != null) {
            this.errorView.setErrorInfo(code, msg);
            ViewUtils.setVisibilityAnimated(this.errorView, 0);
            ViewUtils.setVisibilityAnimated(this.progress, 8);
            ViewUtils.setVisibilityAnimated(this.content, 8);
        }
    }
}
