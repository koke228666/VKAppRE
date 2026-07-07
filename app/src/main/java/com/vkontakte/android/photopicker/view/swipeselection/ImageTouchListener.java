package com.vkontakte.android.photopicker.view.swipeselection;

import android.view.GestureDetector;
import android.view.View;
import android.widget.AdapterView;
import com.vkontakte.android.photopicker.adapter.ImagePickAdapter;
import com.vkontakte.android.photopicker.controller.SelectionContext;
import com.vkontakte.android.photopicker.core.Logger;

/* JADX INFO: loaded from: classes.dex */
public class ImageTouchListener extends OnClickTouchListener {
    private ImageGestureListener gestureListener;

    public ImageTouchListener() {
        setUseDelayBeforeDown(true);
    }

    public void setImageGestureListener(GestureDetector detector, ImageGestureListener listener) {
        setGestureDetector(detector);
        this.gestureListener = listener;
    }

    @Override // com.vkontakte.android.photopicker.view.swipeselection.OnClickTouchListener
    protected void onCanceled(View view) {
        super.onCanceled(view);
        this.gestureListener.onCanceled();
    }

    @Override // com.vkontakte.android.photopicker.view.swipeselection.OnClickTouchListener
    public void onTapStarted(View view) {
        if (!SelectionContext.getInstance().isSingleMode()) {
        }
    }

    @Override // com.vkontakte.android.photopicker.view.swipeselection.OnClickTouchListener
    public void onTapCanceled(View view, boolean beforeCompleted) {
        this.gestureListener.cancelLongPress();
        if (!SelectionContext.getInstance().isSingleMode()) {
        }
    }

    @Override // com.vkontakte.android.photopicker.view.swipeselection.OnClickTouchListener
    public void onTapCompleted(View view) {
        try {
            ImagePickAdapter.ImageViewHolder holder = (ImagePickAdapter.ImageViewHolder) view.getTag();
            if (holder == null) {
                holder = (ImagePickAdapter.ImageViewHolder) ((View) view.getParent()).getTag();
            }
            if (holder != null) {
                int index = holder.position;
                AdapterView.OnItemClickListener onItemClickListener = holder.getOnItemClickListener();
                if (onItemClickListener != null) {
                    if (view.getParent() instanceof AdapterView) {
                        onItemClickListener.onItemClick(holder == null ? null : (AdapterView) view.getParent(), view, index, view.getId());
                    } else {
                        view.performClick();
                    }
                }
            }
        } catch (Exception e) {
            Logger.e("ImageTouchListener", "", e);
        }
    }
}
