package com.vkontakte.android.photopicker.view.swipeselection;

import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import com.vkontakte.android.photopicker.adapter.ImagePickAdapter;
import com.vkontakte.android.photopicker.controller.SelectionContext;
import com.vkontakte.android.photopicker.model.ImageEntry;
import com.vkontakte.android.photopicker.utils.PhotoPickerUtils;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class ImageGestureListener implements GestureDetector.OnGestureListener {
    private OnClickTouchListener bindedTouchListener;
    private int cellSize;
    private final int headerCount;
    private ImagePickAdapter.ImageViewHolder holder;
    private final ArrayList<ImageEntry> images;
    private int numColumns;
    private CancellableRunnable postedLongPress;
    private boolean mode = false;
    private int[] coords = new int[2];
    private int[] checkCoords = new int[2];
    private int checkBound = -1;
    private int index = -1;
    private int lastIndex = -1;

    public ImageGestureListener(ArrayList<ImageEntry> images, int headerCount) {
        this.images = images;
        this.headerCount = headerCount;
    }

    @Override // android.view.GestureDetector.OnGestureListener
    public boolean onDown(MotionEvent event) {
        this.holder = getCurrentHolder();
        if (this.holder == null) {
            return false;
        }
        this.holder.main.getLocationInWindow(this.coords);
        this.mode = this.holder.isChecked;
        this.cellSize = this.holder.main.getWidth();
        this.numColumns = PhotoPickerUtils.getScreenWidth() / this.cellSize;
        this.index = this.holder.position - this.headerCount;
        this.lastIndex = this.index;
        this.checkBound = this.cellSize;
        this.checkCoords[0] = this.holder.checkView.getLeft();
        this.checkCoords[1] = this.holder.checkView.getBottom();
        postLongPress();
        return true;
    }

    @Override // android.view.GestureDetector.OnGestureListener
    public boolean onSingleTapUp(MotionEvent event) {
        onCanceled();
        int x = (int) Math.floor(event.getX());
        int y = (int) Math.floor(event.getY());
        if (x >= this.checkBound || x < this.checkCoords[0] || y <= 0 || y > this.checkCoords[1]) {
            return false;
        }
        dropBindedTouch();
        select(this.index);
        return true;
    }

    @Override // android.view.GestureDetector.OnGestureListener
    public boolean onScroll(MotionEvent downEvent, MotionEvent event, float v, float v2) {
        cancelLongPress();
        int x = (int) Math.floor(event.getX());
        int y = (int) Math.floor(event.getY());
        int row = (int) Math.floor(y / this.cellSize);
        int col = (int) Math.floor(x / this.cellSize);
        int result = this.index + (this.numColumns * row) + col;
        if (result != this.index && result != this.lastIndex) {
            this.lastIndex = result;
            if (SelectionContext.getInstance().enterSelectionMode(this.mode)) {
                select(this.index);
                select(result);
            } else {
                select(result);
            }
        }
        if (!SelectionContext.getInstance().getIsInSelectionMode()) {
            SelectionContext.getInstance().setScrollEnabled(Math.abs(v2) > Math.abs(v) / 2.0f);
        }
        return SelectionContext.getInstance().getIsInSelectionMode();
    }

    private void select(int index) {
        if (index >= 0 && index < this.images.size()) {
            ImageEntry entry = this.images.get(index);
            selectEntry(entry);
        }
    }

    private void selectEntry(ImageEntry entry) {
        if (entry != null) {
            if (this.mode) {
                SelectionContext.getInstance().addToSelection(entry);
            } else {
                SelectionContext.getInstance().removeFromSelection(entry);
            }
            this.holder.redrawList();
        }
    }

    void postLongPress() {
        cancelLongPress();
        if (getCurrentView() != null) {
            this.postedLongPress = new CancellableRunnable() { // from class: com.vkontakte.android.photopicker.view.swipeselection.ImageGestureListener.1
                @Override // com.vkontakte.android.photopicker.view.swipeselection.CancellableRunnable
                public void run() {
                    ImageGestureListener.this.onLongPress(null);
                }
            };
            getCurrentView().postDelayed(this.postedLongPress.toOnceRunnable(), 300L);
        }
    }

    void cancelLongPress() {
        if (this.postedLongPress != null) {
            this.postedLongPress.cancel();
            this.postedLongPress = null;
        }
    }

    @Override // android.view.GestureDetector.OnGestureListener
    public void onLongPress(MotionEvent event) {
        onCanceled();
        if (SelectionContext.getInstance().enterSelectionMode(this.mode)) {
            dropBindedTouch();
            if (this.holder != null) {
                ImageEntry entry = this.holder.imageEntry;
                selectEntry(entry);
            }
        }
    }

    public void onCanceled() {
        cancelLongPress();
        SelectionContext.getInstance().setScrollEnabled(true);
    }

    private ImagePickAdapter.ImageViewHolder getCurrentHolder() {
        try {
            View v = this.bindedTouchListener.getCurrentView();
            ImagePickAdapter.ImageViewHolder holder = (ImagePickAdapter.ImageViewHolder) v.getTag();
            if (holder == null) {
                return (ImagePickAdapter.ImageViewHolder) ((View) v.getParent()).getTag();
            }
            return holder;
        } catch (Throwable th) {
            return null;
        }
    }

    private View getCurrentView() {
        if (this.bindedTouchListener == null) {
            return null;
        }
        return this.bindedTouchListener.getCurrentView();
    }

    private void dropBindedTouch() {
        if (this.bindedTouchListener != null) {
            this.bindedTouchListener.dropTouch();
        }
    }

    public ImageGestureListener bindTouchListener(OnClickTouchListener listener) {
        this.bindedTouchListener = listener;
        return this;
    }

    @Override // android.view.GestureDetector.OnGestureListener
    public boolean onFling(MotionEvent event, MotionEvent event2, float v, float v2) {
        return false;
    }

    @Override // android.view.GestureDetector.OnGestureListener
    public void onShowPress(MotionEvent event) {
    }
}
