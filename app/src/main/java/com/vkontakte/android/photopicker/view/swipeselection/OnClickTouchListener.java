package com.vkontakte.android.photopicker.view.swipeselection;

import android.os.Build;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import com.vkontakte.android.photopicker.controller.SelectionContext;

/* JADX INFO: loaded from: classes.dex */
public abstract class OnClickTouchListener {
    private static final int DELAY_BEFORE_SELECTION = 175;
    private View currentView;
    private boolean dropClick;
    private GestureDetector gestureDetector;
    private View.OnTouchListener onTouchListener;
    private CancellableRunnable touchDowner;
    private int viewBound;
    private int viewHeight;
    private int viewSize;
    private int viewWidth;
    private int viewX;
    private int viewY;
    private boolean isPressed = false;
    private boolean preventCancelBeforeCompleted = false;
    private boolean touchUpExecuted = false;
    private boolean preventAfterPositionChanged = false;
    private boolean delayBeforeDown = false;
    private int requiredApiVersion = -1;
    private boolean dropTouch = false;

    public abstract void onTapCompleted(View view);

    public void onTapStarted(View view) {
    }

    public void onTapCanceled(View view, boolean beforeCompleted) {
    }

    public final OnClickTouchListener setRequiredApiVersionForStateListeners(int apiVersion) {
        this.requiredApiVersion = apiVersion;
        return this;
    }

    public final OnClickTouchListener setUseDelayBeforeDown(boolean use) {
        this.delayBeforeDown = use;
        return this;
    }

    public final OnClickTouchListener setCancelOnViewMove(boolean prevent) {
        this.preventAfterPositionChanged = prevent;
        return this;
    }

    public final OnClickTouchListener setPreventCancelBeforeCompleted(boolean prevent) {
        this.preventCancelBeforeCompleted = prevent;
        return this;
    }

    public final OnClickTouchListener setGestureDetector(GestureDetector gestureDetector) {
        this.gestureDetector = gestureDetector;
        return this;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean canExecuteStateListeners() {
        return Build.VERSION.SDK_INT >= this.requiredApiVersion;
    }

    public final View.OnTouchListener toOnTouchListener() {
        if (this.onTouchListener == null) {
            this.onTouchListener = new View.OnTouchListener() { // from class: com.vkontakte.android.photopicker.view.swipeselection.OnClickTouchListener.1
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view, MotionEvent event) {
                    if (view.isEnabled()) {
                        return OnClickTouchListener.this.onTouched(view, event);
                    }
                    return false;
                }
            };
        }
        return this.onTouchListener;
    }

    protected void onCanceled(View view) {
        cancelSelection(view);
    }

    private void cancelTouchDowner(View view, boolean execute) {
        if (this.touchDowner != null) {
            view.removeCallbacks(this.touchDowner.toOnceRunnable());
            if (execute) {
                this.touchDowner.toOnceRunnable().run();
            }
            this.touchDowner.cancel();
            this.touchDowner = null;
        }
    }

    private void postTouchDowner(final View view) {
        if (this.touchDowner != null) {
            this.touchDowner.cancel();
        }
        this.touchDowner = new CancellableRunnable() { // from class: com.vkontakte.android.photopicker.view.swipeselection.OnClickTouchListener.2
            @Override // com.vkontakte.android.photopicker.view.swipeselection.CancellableRunnable
            public void run() {
                if (OnClickTouchListener.this.canExecuteStateListeners()) {
                    OnClickTouchListener.this.onTapStarted(view);
                }
            }
        };
        if (this.delayBeforeDown) {
            view.postDelayed(this.touchDowner.toOnceRunnable(), 175L);
        } else {
            this.touchDowner.toOnceRunnable().run();
        }
    }

    private void cancelSelection(final View view) {
        if (this.isPressed) {
            if (canExecuteStateListeners()) {
                cancelTouchDowner(view, false);
                view.postDelayed(new Runnable() { // from class: com.vkontakte.android.photopicker.view.swipeselection.OnClickTouchListener.3
                    @Override // java.lang.Runnable
                    public void run() {
                        if (OnClickTouchListener.this.touchUpExecuted) {
                            OnClickTouchListener.this.touchUpExecuted = false;
                        } else if (OnClickTouchListener.this.canExecuteStateListeners()) {
                            OnClickTouchListener.this.onTapCanceled(view, false);
                        }
                    }
                }, 100L);
            }
            this.isPressed = false;
        }
    }

    public boolean dropTouch() {
        if (!this.dropTouch) {
            onCanceled(this.currentView);
        }
        this.dropTouch = true;
        return true;
    }

    public View getCurrentView() {
        return this.currentView;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean onTouched(View view, MotionEvent event) {
        float tap;
        if (event.getPointerCount() > 1) {
            onCanceled(view);
            return false;
        }
        int action = event.getAction();
        if (this.gestureDetector != null) {
            this.currentView = view;
            this.gestureDetector.onTouchEvent(event);
            if (!this.dropTouch && SelectionContext.getInstance().getIsInSelectionMode() && action != 0) {
                dropTouch();
            }
            if (this.dropTouch) {
                if (action != 1 && action != 3) {
                    return true;
                }
                this.dropTouch = false;
                this.currentView = null;
                SelectionContext.getInstance().leaveSelectionMode();
                return true;
            }
        }
        if (action == 0) {
            this.viewWidth = view.getMeasuredWidth();
            this.viewHeight = view.getMeasuredHeight();
            this.viewX = view.getLeft();
            this.viewY = view.getTop();
            this.viewSize = Math.max(this.viewWidth, this.viewHeight);
            if (Build.VERSION.SDK_INT >= 9) {
                tap = Math.abs(event.getTouchMinor());
            } else {
                tap = this.viewSize / 2.0f;
            }
            if (tap * 2.0f >= this.viewSize) {
                tap = this.viewSize;
            }
            this.viewBound = (int) tap;
        }
        if (this.preventAfterPositionChanged && (view.getLeft() != this.viewX || view.getTop() != this.viewY)) {
            this.dropClick = true;
        }
        if (this.dropClick) {
            if (action == 1) {
                this.dropClick = false;
            }
            return action == 0;
        }
        switch (action) {
            case 0:
                if (!this.isPressed) {
                    if (canExecuteStateListeners()) {
                        postTouchDowner(view);
                    }
                    this.isPressed = true;
                }
                break;
            case 1:
                if (this.isPressed) {
                    if (canExecuteStateListeners()) {
                        cancelTouchDowner(view, true);
                        onTapCanceled(view, true);
                    }
                    onTapCompleted(view);
                    this.isPressed = false;
                }
                break;
            case 2:
                int x = (int) event.getX();
                int y = (int) event.getY();
                if (x < (-this.viewBound) || y < (-this.viewBound) || x > this.viewWidth + this.viewBound || y > this.viewHeight + this.viewBound) {
                    if (this.isPressed) {
                        if (canExecuteStateListeners()) {
                            onTapCanceled(view, false);
                        }
                        this.isPressed = false;
                    }
                } else if (!this.isPressed) {
                    if (canExecuteStateListeners()) {
                        onTapStarted(view);
                    }
                    this.isPressed = true;
                }
                break;
            case 3:
                onCanceled(view);
                break;
        }
        return action == 0;
    }
}
