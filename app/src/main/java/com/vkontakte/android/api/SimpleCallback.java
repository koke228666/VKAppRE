package com.vkontakte.android.api;

import android.app.Fragment;
import android.content.Context;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.fragments.LoaderFragment;

/* JADX INFO: loaded from: classes.dex */
public abstract class SimpleCallback<T> implements Callback<T> {
    private Context context;
    protected Fragment fragment;

    public SimpleCallback(Context context) {
        this.context = context;
    }

    public SimpleCallback(Fragment fragment) {
        this.fragment = fragment;
    }

    public SimpleCallback() {
    }

    @Override // com.vkontakte.android.api.Callback
    public void fail(APIRequest.ErrorResponse error) {
        if (this.fragment != null && (this.fragment instanceof LoaderFragment)) {
            ((LoaderFragment) this.fragment).onError(error);
            return;
        }
        if (this.context == null && this.fragment != null) {
            this.context = this.fragment.getActivity();
        }
        APIUtils.showErrorToast(this.context, error.code, error.message);
    }
}
