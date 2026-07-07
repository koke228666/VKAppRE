package com.vkontakte.android.photopicker.core;

import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class SackOfViewsAdapter extends BaseAdapter {
    private List<View> views;

    public SackOfViewsAdapter(int count) {
        this.views = null;
        this.views = new ArrayList(count);
        for (int i = 0; i < count; i++) {
            this.views.add(null);
        }
    }

    public SackOfViewsAdapter(List<View> views) {
        this.views = null;
        this.views = views;
    }

    @Override // android.widget.Adapter
    public Object getItem(int position) {
        return this.views.get(position);
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.views.size();
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public int getViewTypeCount() {
        return getCount();
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public int getItemViewType(int position) {
        return position;
    }

    @Override // android.widget.BaseAdapter, android.widget.ListAdapter
    public boolean areAllItemsEnabled() {
        return false;
    }

    @Override // android.widget.BaseAdapter, android.widget.ListAdapter
    public boolean isEnabled(int position) {
        return false;
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        View result = this.views.get(position);
        if (result == null) {
            View result2 = newView(position, parent);
            this.views.set(position, result2);
            return result2;
        }
        return result;
    }

    @Override // android.widget.Adapter
    public long getItemId(int position) {
        return position;
    }

    public boolean hasView(View v) {
        return this.views.contains(v);
    }

    protected View newView(int position, ViewGroup parent) {
        throw new RuntimeException("You must override newView()!");
    }
}
