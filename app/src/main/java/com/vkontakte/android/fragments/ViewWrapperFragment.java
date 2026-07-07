package com.vkontakte.android.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

/* JADX INFO: loaded from: classes.dex */
public class ViewWrapperFragment extends VKFragment {
    private View wrapped;

    public ViewWrapperFragment(View wrapped) {
        this.wrapped = wrapped;
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle state) {
        if (this.wrapped.getParent() != null) {
            ((ViewGroup) this.wrapped.getParent()).removeView(this.wrapped);
        }
        return this.wrapped;
    }
}
