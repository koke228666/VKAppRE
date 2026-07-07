package com.vkontakte.android.ui.holder;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper;

/* JADX INFO: loaded from: classes.dex */
public abstract class ListHolder<T> {
    private final Context mContext;
    private final ListImageLoaderWrapper mImgLoader;

    @Nullable
    private final ViewGroup mParent;
    private View mRoot;

    public abstract ListHolder<T> inflate();

    public ListHolder(@NonNull ViewGroup parent, @Nullable ListImageLoaderWrapper imageLoader) {
        this.mParent = parent;
        this.mContext = parent.getContext();
        this.mImgLoader = imageLoader;
    }

    public ListHolder(@NonNull Context context, @Nullable ListImageLoaderWrapper imageLoader) {
        this.mParent = null;
        this.mContext = context;
        this.mImgLoader = imageLoader;
    }

    public ListHolder(@NonNull ViewGroup parent) {
        this(parent, (ListImageLoaderWrapper) null);
    }

    public ListHolder(@NonNull Context context) {
        this(context, (ListImageLoaderWrapper) null);
    }

    public View setData(T data) {
        return this.mRoot;
    }

    public void setContentView(int contentView) {
        this.mRoot = LayoutInflater.from(getContext()).inflate(contentView, this.mParent, false);
        this.mRoot.setTag(this);
    }

    public View findViewById(int id) {
        return this.mRoot.findViewById(id);
    }

    public Resources getResources() {
        return getContext().getResources();
    }

    public Context getContext() {
        return this.mContext;
    }

    public String getString(int id) throws Resources.NotFoundException {
        return getResources().getString(id);
    }

    public String getString(int id, Object... formatArgs) throws Resources.NotFoundException {
        return getResources().getString(id, formatArgs);
    }

    public String getQuantityString(int id, int quantity, Object... formatArgs) throws Resources.NotFoundException {
        return getResources().getQuantityString(id, quantity, formatArgs);
    }

    public String getQuantityString(int id, int quantity) throws Resources.NotFoundException {
        return getResources().getQuantityString(id, quantity);
    }

    public String[] getStringArray(int id) throws Resources.NotFoundException {
        return getResources().getStringArray(id);
    }

    public Drawable getDrawable(int id) throws Resources.NotFoundException {
        return getResources().getDrawable(id);
    }

    public boolean isImageLoaded(String url) {
        return this.mImgLoader.isAlreadyLoaded(url);
    }

    public Bitmap getImage(String url) {
        return this.mImgLoader.get(url);
    }

    public void setImage(ImageView imageView, String url, int placeholder) {
        if (this.mImgLoader.isAlreadyLoaded(url)) {
            imageView.setImageBitmap(this.mImgLoader.get(url));
        } else {
            imageView.setImageResource(placeholder);
        }
    }
}
