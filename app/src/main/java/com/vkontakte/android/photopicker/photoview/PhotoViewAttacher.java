package com.vkontakte.android.photopicker.photoview;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.FloatMath;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Interpolator;
import android.widget.ImageView;
import com.vkontakte.android.photopicker.photoview.gestures.OnGestureListener;
import com.vkontakte.android.photopicker.photoview.gestures.VersionedGestureDetector;
import com.vkontakte.android.photopicker.photoview.log.LogManager;
import com.vkontakte.android.photopicker.photoview.scrollerproxy.ScrollerProxy;
import com.vkontakte.android.photopicker.view.ImageViewerImageView;
import java.lang.ref.WeakReference;

/* JADX INFO: loaded from: classes.dex */
public class PhotoViewAttacher implements IPhotoView, View.OnTouchListener, OnGestureListener, ViewTreeObserver.OnGlobalLayoutListener {
    static final int EDGE_BOTH = 2;
    static final int EDGE_LEFT = 0;
    static final int EDGE_NONE = -1;
    static final int EDGE_RIGHT = 1;
    private RectF blockingAnchorInManualDragMode;
    private WeakReference<ImageViewerImageView> mBigImageView;
    private FlingRunnable mCurrentFlingRunnable;
    private GestureDetector mGestureDetector;
    private int mIvBottom;
    private int mIvLeft;
    private int mIvRight;
    private int mIvTop;
    private View.OnLongClickListener mLongClickListener;
    private OnMatrixChangedListener mMatrixChangeListener;
    private OnPhotoTapListener mPhotoTapListener;
    private com.vkontakte.android.photopicker.photoview.gestures.GestureDetector mScaleDragDetector;
    private OnViewTapListener mViewTapListener;
    private boolean mZoomEnabled;
    private static final String LOG_TAG = "PhotoViewAttacher";
    private static final boolean DEBUG = Log.isLoggable(LOG_TAG, 3);
    static final Interpolator sInterpolator = new AccelerateDecelerateInterpolator();
    int ZOOM_DURATION = 200;
    private float mMinScale = 1.0f;
    private float mMidScale = 1.75f;
    private float mMaxScale = 3.0f;
    private long mLastEventStart = 0;
    private boolean mAllowParentInterceptOnEdge = true;
    private boolean manualDragMode = false;
    private final Matrix mBaseMatrix = new Matrix();
    private final Matrix mDrawMatrix = new Matrix();
    private final Matrix mSuppMatrix = new Matrix();
    private final RectF mDisplayRect = new RectF();
    private final float[] mMatrixValues = new float[9];
    private int mScrollEdge = 2;
    private ImageView.ScaleType mScaleType = ImageView.ScaleType.FIT_CENTER;

    public interface OnMatrixChangedListener {
        void onMatrixChanged(RectF rectF);
    }

    public interface OnPhotoTapListener {
        void onPhotoTap(View view, float f, float f2);
    }

    public interface OnViewTapListener {
        void onViewTap(View view, float f, float f2);
    }

    private static void checkZoomLevels(float minZoom, float midZoom, float maxZoom) {
        if (minZoom >= midZoom) {
            throw new IllegalArgumentException("MinZoom has to be less than MidZoom");
        }
        if (midZoom >= maxZoom) {
            throw new IllegalArgumentException("MidZoom has to be less than MaxZoom");
        }
    }

    private static boolean hasDrawable(ImageViewerImageView imageViewerImageView) {
        return (imageViewerImageView == null || imageViewerImageView.getDrawable() == null) ? false : true;
    }

    private static boolean isSupportedScaleType(ImageView.ScaleType scaleType) {
        if (scaleType == null) {
            return false;
        }
        switch (AnonymousClass2.$SwitchMap$android$widget$ImageView$ScaleType[scaleType.ordinal()]) {
            case 1:
                throw new IllegalArgumentException(scaleType.name() + " is not supported in PhotoView");
            default:
                return true;
        }
    }

    /* JADX INFO: renamed from: com.vkontakte.android.photopicker.photoview.PhotoViewAttacher$2, reason: invalid class name */
    static /* synthetic */ class AnonymousClass2 {
        static final /* synthetic */ int[] $SwitchMap$android$widget$ImageView$ScaleType = new int[ImageView.ScaleType.values().length];

        static {
            try {
                $SwitchMap$android$widget$ImageView$ScaleType[ImageView.ScaleType.MATRIX.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$android$widget$ImageView$ScaleType[ImageView.ScaleType.FIT_START.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$android$widget$ImageView$ScaleType[ImageView.ScaleType.FIT_END.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                $SwitchMap$android$widget$ImageView$ScaleType[ImageView.ScaleType.FIT_CENTER.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            try {
                $SwitchMap$android$widget$ImageView$ScaleType[ImageView.ScaleType.FIT_XY.ordinal()] = 5;
            } catch (NoSuchFieldError e5) {
            }
        }
    }

    private static void setBigImageViewScaleTypeMatrix(ImageViewerImageView imageViewerImageView) {
        if (imageViewerImageView != null && !(imageViewerImageView instanceof IPhotoView) && !ImageView.ScaleType.MATRIX.equals(imageViewerImageView.getScaleType())) {
            imageViewerImageView.setScaleType(ImageView.ScaleType.MATRIX);
        }
    }

    public PhotoViewAttacher(ImageViewerImageView imageViewerImageView) {
        this.mBigImageView = new WeakReference<>(imageViewerImageView);
        imageViewerImageView.setDrawingCacheEnabled(true);
        imageViewerImageView.setOnTouchListener(this);
        ViewTreeObserver observer = imageViewerImageView.getViewTreeObserver();
        if (observer != null) {
            observer.addOnGlobalLayoutListener(this);
        }
        setBigImageViewScaleTypeMatrix(imageViewerImageView);
        if (!imageViewerImageView.isInEditMode()) {
            this.mScaleDragDetector = VersionedGestureDetector.newInstance(imageViewerImageView.getContext(), this);
            this.mGestureDetector = new GestureDetector(imageViewerImageView.getContext(), new GestureDetector.SimpleOnGestureListener() { // from class: com.vkontakte.android.photopicker.photoview.PhotoViewAttacher.1
                @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
                public void onLongPress(MotionEvent e) {
                    if (PhotoViewAttacher.this.mLongClickListener != null) {
                        PhotoViewAttacher.this.mLongClickListener.onLongClick(PhotoViewAttacher.this.getImageView());
                    }
                }
            });
            this.mGestureDetector.setOnDoubleTapListener(new DefaultOnDoubleTapListener(this));
            setZoomable(true);
        }
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public void setOnDoubleTapListener(GestureDetector.OnDoubleTapListener newOnDoubleTapListener) {
        if (newOnDoubleTapListener != null) {
            this.mGestureDetector.setOnDoubleTapListener(newOnDoubleTapListener);
        } else {
            this.mGestureDetector.setOnDoubleTapListener(new DefaultOnDoubleTapListener(this));
        }
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public boolean canZoom() {
        return this.mZoomEnabled;
    }

    public void cleanup() {
        if (this.mBigImageView != null) {
            ImageViewerImageView imageViewerImageView = this.mBigImageView.get();
            if (imageViewerImageView != null) {
                ViewTreeObserver observer = imageViewerImageView.getViewTreeObserver();
                if (observer != null && observer.isAlive()) {
                    observer.removeGlobalOnLayoutListener(this);
                }
                imageViewerImageView.setOnTouchListener(null);
                cancelFling();
            }
            if (this.mGestureDetector != null) {
                this.mGestureDetector.setOnDoubleTapListener(null);
            }
            this.mMatrixChangeListener = null;
            this.mPhotoTapListener = null;
            this.mViewTapListener = null;
            this.mBigImageView = null;
        }
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public RectF getDisplayRect() {
        checkMatrixBounds();
        return getDisplayRect(getDrawMatrix());
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public boolean setDisplayMatrix(Matrix finalMatrix) {
        if (finalMatrix == null) {
            throw new IllegalArgumentException("Matrix cannot be null");
        }
        ImageViewerImageView imageViewerImageView = getImageView();
        if (imageViewerImageView == null || imageViewerImageView.getDrawable() == null) {
            return false;
        }
        this.mSuppMatrix.set(finalMatrix);
        setBigImageViewMatrix(getDrawMatrix());
        checkMatrixBounds();
        return true;
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public void setPhotoViewRotation(float degrees) {
        this.mSuppMatrix.setRotate(degrees % 360.0f);
        checkAndDisplayMatrix();
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public void setRotationTo(float degrees) {
        this.mSuppMatrix.setRotate(degrees % 360.0f);
        checkAndDisplayMatrix();
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public void setRotationBy(float degrees) {
        this.mSuppMatrix.postRotate(degrees % 360.0f);
        checkAndDisplayMatrix();
    }

    public ImageViewerImageView getImageView() {
        ImageViewerImageView imageViewerImageView = null;
        if (this.mBigImageView != null) {
            ImageViewerImageView imageViewerImageView2 = this.mBigImageView.get();
            imageViewerImageView = imageViewerImageView2;
        }
        if (imageViewerImageView == null) {
            cleanup();
            Log.i(LOG_TAG, "BigImageView no longer exists. You should not use this PhotoViewAttacher any more.");
        }
        return imageViewerImageView;
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    @Deprecated
    public float getMinScale() {
        return getMinimumScale();
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public float getMinimumScale() {
        return this.mMinScale;
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    @Deprecated
    public float getMidScale() {
        return getMediumScale();
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public float getMediumScale() {
        return this.mMidScale;
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    @Deprecated
    public float getMaxScale() {
        return getMaximumScale();
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public float getMaximumScale() {
        return this.mMaxScale;
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public float getScale() {
        return FloatMath.sqrt(((float) Math.pow(getValue(this.mSuppMatrix, 0), 2.0d)) + ((float) Math.pow(getValue(this.mSuppMatrix, 3), 2.0d)));
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public ImageView.ScaleType getScaleType() {
        return this.mScaleType;
    }

    @Override // com.vkontakte.android.photopicker.photoview.gestures.OnGestureListener
    public void onDrag(float dx, float dy) {
        if (!this.mScaleDragDetector.isScaling()) {
            if (DEBUG) {
                LogManager.getLogger().d(LOG_TAG, String.format("onDrag: dx: %.2f. dy: %.2f", Float.valueOf(dx), Float.valueOf(dy)));
            }
            ImageViewerImageView imageViewerImageView = getImageView();
            this.mSuppMatrix.postTranslate(dx, dy);
            checkAndDisplayMatrix();
            ViewParent parent = imageViewerImageView.getParent();
            if (this.mAllowParentInterceptOnEdge && !this.mScaleDragDetector.isScaling()) {
                if ((this.mScrollEdge == 2 || ((this.mScrollEdge == 0 && dx >= 1.0f) || (this.mScrollEdge == 1 && dx <= -1.0f))) && parent != null && System.currentTimeMillis() - this.mLastEventStart < 110) {
                    parent.requestDisallowInterceptTouchEvent(false);
                    return;
                }
                return;
            }
            if (parent != null) {
                parent.requestDisallowInterceptTouchEvent(true);
            }
        }
    }

    @Override // com.vkontakte.android.photopicker.photoview.gestures.OnGestureListener
    public void onFling(float startX, float startY, float velocityX, float velocityY) {
        if (!isManualDragMode()) {
            if (DEBUG) {
                LogManager.getLogger().d(LOG_TAG, "onFling. sX: " + startX + " sY: " + startY + " Vx: " + velocityX + " Vy: " + velocityY);
            }
            ImageViewerImageView imageViewerImageView = getImageView();
            this.mCurrentFlingRunnable = new FlingRunnable(imageViewerImageView.getContext());
            this.mCurrentFlingRunnable.fling(getBigImageViewWidth(imageViewerImageView), getBigImageViewHeight(imageViewerImageView), (int) velocityX, (int) velocityY);
            imageViewerImageView.post(this.mCurrentFlingRunnable);
        }
    }

    @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
    public void onGlobalLayout() {
        ImageViewerImageView imageViewerImageView = getImageView();
        if (imageViewerImageView != null) {
            if (this.mZoomEnabled) {
                int top = imageViewerImageView.getTop();
                int right = imageViewerImageView.getRight();
                int bottom = imageViewerImageView.getBottom();
                int left = imageViewerImageView.getLeft();
                if (top != this.mIvTop || bottom != this.mIvBottom || left != this.mIvLeft || right != this.mIvRight) {
                    updateBaseMatrix(imageViewerImageView.getDrawable());
                    this.mIvTop = top;
                    this.mIvRight = right;
                    this.mIvBottom = bottom;
                    this.mIvLeft = left;
                    return;
                }
                return;
            }
            updateBaseMatrix(imageViewerImageView.getDrawable());
        }
    }

    @Override // com.vkontakte.android.photopicker.photoview.gestures.OnGestureListener
    public void onScale(float scaleFactor, float focusX, float focusY) {
        if (DEBUG) {
            LogManager.getLogger().d(LOG_TAG, String.format("onScale: scale: %.2f. fX: %.2f. fY: %.2f", Float.valueOf(scaleFactor), Float.valueOf(focusX), Float.valueOf(focusY)));
        }
        boolean manualDragModeBoundsCheck = true;
        if (isManualDragMode()) {
            manualDragModeBoundsCheck = getScale() * scaleFactor >= this.mMinScale;
        }
        if (manualDragModeBoundsCheck) {
            this.mSuppMatrix.postScale(scaleFactor, scaleFactor, focusX, focusY);
            checkAndDisplayMatrix();
        }
    }

    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View v, MotionEvent ev) {
        ImageViewerImageView iv = getImageView();
        if (iv != null && iv.getPosition() != iv.getCurrentPositionInImageViewer()) {
            return false;
        }
        boolean handled = false;
        if (!this.mZoomEnabled || !hasDrawable((ImageViewerImageView) v)) {
            return false;
        }
        ViewParent parent = v.getParent();
        switch (ev.getAction()) {
            case 0:
                this.mLastEventStart = System.currentTimeMillis();
                if (parent != null) {
                    parent.requestDisallowInterceptTouchEvent(true);
                } else {
                    Log.i(LOG_TAG, "onTouch getParent() returned null");
                }
                cancelFling();
                break;
            case 1:
            case 3:
                if (getScale() < this.mMinScale) {
                    RectF rect = getDisplayRect();
                    if (rect != null) {
                        v.post(new AnimatedZoomRunnable(getScale(), this.mMinScale, rect.centerX(), rect.centerY()));
                        handled = true;
                    }
                } else if (getScale() > this.mMaxScale && iv != null) {
                    v.post(new AnimatedZoomRunnable(getScale(), this.mMaxScale, iv.getRight() / 2, iv.getBottom() / 2));
                    handled = true;
                }
                break;
        }
        if (this.mScaleDragDetector != null && this.mScaleDragDetector.onTouchEvent(ev)) {
            handled = true;
        }
        if (this.mGestureDetector != null && this.mGestureDetector.onTouchEvent(ev)) {
            return true;
        }
        return handled;
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public void setAllowParentInterceptOnEdge(boolean allow) {
        this.mAllowParentInterceptOnEdge = allow;
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    @Deprecated
    public void setMinScale(float minScale) {
        setMinimumScale(minScale);
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public void setMinimumScale(float minimumScale) {
        checkZoomLevels(minimumScale, this.mMidScale, this.mMaxScale);
        this.mMinScale = minimumScale;
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    @Deprecated
    public void setMidScale(float midScale) {
        setMediumScale(midScale);
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public void setMediumScale(float mediumScale) {
        checkZoomLevels(this.mMinScale, mediumScale, this.mMaxScale);
        this.mMidScale = mediumScale;
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    @Deprecated
    public void setMaxScale(float maxScale) {
        setMaximumScale(maxScale);
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public void setMaximumScale(float maximumScale) {
        checkZoomLevels(this.mMinScale, this.mMidScale, maximumScale);
        this.mMaxScale = maximumScale;
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public void setOnLongClickListener(View.OnLongClickListener listener) {
        this.mLongClickListener = listener;
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public void setOnMatrixChangeListener(OnMatrixChangedListener listener) {
        this.mMatrixChangeListener = listener;
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public void setOnPhotoTapListener(OnPhotoTapListener listener) {
        this.mPhotoTapListener = listener;
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public OnPhotoTapListener getOnPhotoTapListener() {
        return this.mPhotoTapListener;
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public void setOnViewTapListener(OnViewTapListener listener) {
        this.mViewTapListener = listener;
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public OnViewTapListener getOnViewTapListener() {
        return this.mViewTapListener;
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public void setScale(float scale) {
        setScale(scale, false);
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public void setScale(float scale, boolean animate) {
        ImageViewerImageView imageViewerImageView = getImageView();
        if (imageViewerImageView != null) {
            setScale(scale, imageViewerImageView.getRight() / 2, imageViewerImageView.getBottom() / 2, animate);
        }
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public void setScale(float scale, float focalX, float focalY, boolean animate) {
        ImageViewerImageView imageViewerImageView = getImageView();
        if (imageViewerImageView != null) {
            if (scale < this.mMinScale || scale > this.mMaxScale) {
                LogManager.getLogger().i(LOG_TAG, "Scale must be within the range of minScale and maxScale");
            } else if (animate) {
                imageViewerImageView.post(new AnimatedZoomRunnable(getScale(), scale, focalX, focalY));
            } else {
                this.mSuppMatrix.setScale(scale, scale, focalX, focalY);
                checkAndDisplayMatrix();
            }
        }
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public void setScaleType(ImageView.ScaleType scaleType) {
        if (isSupportedScaleType(scaleType) && scaleType != this.mScaleType) {
            this.mScaleType = scaleType;
            update();
        }
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public void setZoomable(boolean zoomable) {
        this.mZoomEnabled = zoomable;
        update();
    }

    public void update() {
        ImageViewerImageView imageViewerImageView = getImageView();
        if (imageViewerImageView != null) {
            if (this.mZoomEnabled) {
                setBigImageViewScaleTypeMatrix(imageViewerImageView);
                updateBaseMatrix(imageViewerImageView.getDrawable());
            } else {
                resetMatrix();
            }
        }
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public Matrix getDisplayMatrix() {
        return new Matrix(getDrawMatrix());
    }

    public Matrix getDrawMatrix() {
        this.mDrawMatrix.set(this.mBaseMatrix);
        this.mDrawMatrix.postConcat(this.mSuppMatrix);
        return this.mDrawMatrix;
    }

    private void cancelFling() {
        if (this.mCurrentFlingRunnable != null) {
            this.mCurrentFlingRunnable.cancelFling();
            this.mCurrentFlingRunnable = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkAndDisplayMatrix() {
        if (checkMatrixBounds()) {
            setBigImageViewMatrix(getDrawMatrix());
        }
    }

    private void checkBigImageViewScaleType() {
        ImageViewerImageView imageViewerImageView = getImageView();
        if (imageViewerImageView != null && !(imageViewerImageView instanceof IPhotoView) && !ImageView.ScaleType.MATRIX.equals(imageViewerImageView.getScaleType())) {
            throw new IllegalStateException("The BigImageView's ScaleType has been changed since attaching a PhotoViewAttacher");
        }
    }

    private boolean checkMatrixBounds() {
        RectF rect;
        ImageViewerImageView imageView = getImageView();
        if (imageView == null || (rect = getDisplayRect(getDrawMatrix())) == null) {
            return false;
        }
        int viewWidth = getBigImageViewWidth(imageView);
        int viewHeight = getBigImageViewHeight(imageView);
        float deltaX = 0.0f;
        float deltaY = 0.0f;
        if (isManualDragMode() && this.blockingAnchorInManualDragMode != null) {
            if (!rect.contains(this.blockingAnchorInManualDragMode)) {
                boolean left = rect.left > this.blockingAnchorInManualDragMode.left;
                boolean top = rect.top > this.blockingAnchorInManualDragMode.top;
                boolean right = rect.right < this.blockingAnchorInManualDragMode.right;
                boolean bottom = rect.bottom < this.blockingAnchorInManualDragMode.bottom;
                float dx = 0.0f;
                float dy = 0.0f;
                if (left && !right) {
                    dx = this.blockingAnchorInManualDragMode.left - rect.left;
                }
                if (top && !bottom) {
                    dy = this.blockingAnchorInManualDragMode.top - rect.top;
                }
                if (right && !left) {
                    dx = this.blockingAnchorInManualDragMode.right - rect.right;
                }
                if (bottom && !top) {
                    dy = this.blockingAnchorInManualDragMode.bottom - rect.bottom;
                }
                this.mSuppMatrix.postTranslate(dx, dy);
            }
        } else {
            float height = rect.height();
            float width = rect.width();
            if (height <= viewHeight) {
                switch (AnonymousClass2.$SwitchMap$android$widget$ImageView$ScaleType[this.mScaleType.ordinal()]) {
                    case 2:
                        deltaY = -rect.top;
                        break;
                    case 3:
                        deltaY = (viewHeight - height) - rect.top;
                        break;
                    default:
                        deltaY = ((viewHeight - height) / 2.0f) - rect.top;
                        break;
                }
            } else if (rect.top > 0.0f) {
                deltaY = -rect.top;
            } else if (rect.bottom < viewHeight) {
                deltaY = viewHeight - rect.bottom;
            }
            if (width <= viewWidth) {
                switch (AnonymousClass2.$SwitchMap$android$widget$ImageView$ScaleType[this.mScaleType.ordinal()]) {
                    case 2:
                        deltaX = -rect.left;
                        break;
                    case 3:
                        deltaX = (viewWidth - width) - rect.left;
                        break;
                    default:
                        deltaX = ((viewWidth - width) / 2.0f) - rect.left;
                        break;
                }
                this.mScrollEdge = 2;
            } else if (rect.left > 0.0f) {
                this.mScrollEdge = 0;
                deltaX = -rect.left;
            } else if (rect.right < viewWidth) {
                deltaX = viewWidth - rect.right;
                this.mScrollEdge = 1;
            } else {
                this.mScrollEdge = -1;
            }
            this.mSuppMatrix.postTranslate(deltaX, deltaY);
        }
        return true;
    }

    private RectF getDisplayRect(Matrix matrix) {
        Drawable d;
        ImageViewerImageView imageViewerImageView = getImageView();
        if (imageViewerImageView == null || (d = imageViewerImageView.getDrawable()) == null) {
            return null;
        }
        this.mDisplayRect.set(0.0f, 0.0f, d.getIntrinsicWidth(), d.getIntrinsicHeight());
        matrix.mapRect(this.mDisplayRect);
        return this.mDisplayRect;
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public Bitmap getVisibleRectangleBitmap() {
        ImageViewerImageView imageViewerImageView = getImageView();
        if (imageViewerImageView == null) {
            return null;
        }
        return imageViewerImageView.getDrawingCache();
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public void setZoomTransitionDuration(int milliseconds) {
        if (milliseconds < 0) {
            milliseconds = 200;
        }
        this.ZOOM_DURATION = milliseconds;
    }

    @Override // com.vkontakte.android.photopicker.photoview.IPhotoView
    public IPhotoView getIPhotoViewImplementation() {
        return this;
    }

    private float getValue(Matrix matrix, int whichValue) {
        matrix.getValues(this.mMatrixValues);
        return this.mMatrixValues[whichValue];
    }

    private void resetMatrix() {
        this.mSuppMatrix.reset();
        setBigImageViewMatrix(getDrawMatrix());
        checkMatrixBounds();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setBigImageViewMatrix(Matrix matrix) {
        RectF displayRect;
        ImageViewerImageView imageViewerImageView = getImageView();
        if (imageViewerImageView != null) {
            checkBigImageViewScaleType();
            imageViewerImageView.setImageMatrix(matrix);
            if (this.mMatrixChangeListener != null && (displayRect = getDisplayRect(matrix)) != null) {
                this.mMatrixChangeListener.onMatrixChanged(displayRect);
            }
        }
    }

    private void updateBaseMatrix(Drawable d) {
        ImageViewerImageView imageViewerImageView = getImageView();
        if (imageViewerImageView != null && d != null) {
            float viewWidth = getBigImageViewWidth(imageViewerImageView);
            float viewHeight = getBigImageViewHeight(imageViewerImageView);
            int drawableWidth = d.getIntrinsicWidth();
            int drawableHeight = d.getIntrinsicHeight();
            this.mBaseMatrix.reset();
            float widthScale = viewWidth / drawableWidth;
            float heightScale = viewHeight / drawableHeight;
            if (this.mScaleType == ImageView.ScaleType.CENTER) {
                this.mBaseMatrix.postTranslate((viewWidth - drawableWidth) / 2.0f, (viewHeight - drawableHeight) / 2.0f);
            } else if (this.mScaleType == ImageView.ScaleType.CENTER_CROP) {
                float scale = Math.max(widthScale, heightScale);
                this.mBaseMatrix.postScale(scale, scale);
                this.mBaseMatrix.postTranslate((viewWidth - (drawableWidth * scale)) / 2.0f, (viewHeight - (drawableHeight * scale)) / 2.0f);
            } else if (this.mScaleType == ImageView.ScaleType.CENTER_INSIDE) {
                float scale2 = Math.min(1.0f, Math.min(widthScale, heightScale));
                this.mBaseMatrix.postScale(scale2, scale2);
                this.mBaseMatrix.postTranslate((viewWidth - (drawableWidth * scale2)) / 2.0f, (viewHeight - (drawableHeight * scale2)) / 2.0f);
            } else {
                RectF mTempSrc = new RectF(0.0f, 0.0f, drawableWidth, drawableHeight);
                RectF mTempDst = new RectF(0.0f, 0.0f, viewWidth, viewHeight);
                switch (AnonymousClass2.$SwitchMap$android$widget$ImageView$ScaleType[this.mScaleType.ordinal()]) {
                    case 2:
                        this.mBaseMatrix.setRectToRect(mTempSrc, mTempDst, Matrix.ScaleToFit.START);
                        break;
                    case 3:
                        this.mBaseMatrix.setRectToRect(mTempSrc, mTempDst, Matrix.ScaleToFit.END);
                        break;
                    case 4:
                        this.mBaseMatrix.setRectToRect(mTempSrc, mTempDst, Matrix.ScaleToFit.CENTER);
                        break;
                    case 5:
                        this.mBaseMatrix.setRectToRect(mTempSrc, mTempDst, Matrix.ScaleToFit.FILL);
                        break;
                }
            }
            resetMatrix();
        }
    }

    private int getBigImageViewWidth(ImageViewerImageView imageViewerImageView) {
        if (imageViewerImageView == null) {
            return 0;
        }
        return (imageViewerImageView.getWidth() - imageViewerImageView.getPaddingLeft()) - imageViewerImageView.getPaddingRight();
    }

    private int getBigImageViewHeight(ImageViewerImageView imageViewerImageView) {
        if (imageViewerImageView == null) {
            return 0;
        }
        return (imageViewerImageView.getHeight() - imageViewerImageView.getPaddingTop()) - imageViewerImageView.getPaddingBottom();
    }

    public boolean isManualDragMode() {
        return this.manualDragMode;
    }

    public void setManualDragMode(boolean manualDragMode) {
        this.manualDragMode = manualDragMode;
    }

    public RectF getBlockingAnchorInManualDragMode() {
        return this.blockingAnchorInManualDragMode;
    }

    public void setBlockingAnchorInManualDragMode(RectF blockingAnchorInManualDragMode) {
        this.blockingAnchorInManualDragMode = blockingAnchorInManualDragMode;
    }

    private class AnimatedZoomRunnable implements Runnable {
        private final float mFocalX;
        private final float mFocalY;
        private final long mStartTime = System.currentTimeMillis();
        private final float mZoomEnd;
        private final float mZoomStart;

        public AnimatedZoomRunnable(float currentZoom, float targetZoom, float focalX, float focalY) {
            this.mFocalX = focalX;
            this.mFocalY = focalY;
            this.mZoomStart = currentZoom;
            this.mZoomEnd = targetZoom;
        }

        @Override // java.lang.Runnable
        public void run() {
            ImageViewerImageView imageViewerImageView = PhotoViewAttacher.this.getImageView();
            if (imageViewerImageView != null) {
                float t = interpolate();
                float scale = this.mZoomStart + ((this.mZoomEnd - this.mZoomStart) * t);
                float deltaScale = scale / PhotoViewAttacher.this.getScale();
                PhotoViewAttacher.this.mSuppMatrix.postScale(deltaScale, deltaScale, this.mFocalX, this.mFocalY);
                PhotoViewAttacher.this.checkAndDisplayMatrix();
                if (t < 1.0f) {
                    Compat.postOnAnimation(imageViewerImageView, this);
                }
            }
        }

        private float interpolate() {
            float t = ((System.currentTimeMillis() - this.mStartTime) * 1.0f) / PhotoViewAttacher.this.ZOOM_DURATION;
            return PhotoViewAttacher.sInterpolator.getInterpolation(Math.min(1.0f, t));
        }
    }

    private class FlingRunnable implements Runnable {
        private int mCurrentX;
        private int mCurrentY;
        private final ScrollerProxy mScroller;

        public FlingRunnable(Context context) {
            this.mScroller = ScrollerProxy.getScroller(context);
        }

        public void cancelFling() {
            if (PhotoViewAttacher.DEBUG) {
                LogManager.getLogger().d(PhotoViewAttacher.LOG_TAG, "Cancel Fling");
            }
            this.mScroller.forceFinished(true);
        }

        public void fling(int viewWidth, int viewHeight, int velocityX, int velocityY) {
            int maxX;
            int minX;
            int maxY;
            int minY;
            RectF rect = PhotoViewAttacher.this.getDisplayRect();
            if (rect != null) {
                int startX = Math.round(-rect.left);
                if (viewWidth < rect.width()) {
                    minX = 0;
                    maxX = Math.round(rect.width() - viewWidth);
                } else {
                    maxX = startX;
                    minX = startX;
                }
                int startY = Math.round(-rect.top);
                if (viewHeight < rect.height()) {
                    minY = 0;
                    maxY = Math.round(rect.height() - viewHeight);
                } else {
                    maxY = startY;
                    minY = startY;
                }
                this.mCurrentX = startX;
                this.mCurrentY = startY;
                if (PhotoViewAttacher.DEBUG) {
                    LogManager.getLogger().d(PhotoViewAttacher.LOG_TAG, "fling. StartX:" + startX + " StartY:" + startY + " MaxX:" + maxX + " MaxY:" + maxY);
                }
                if (startX != maxX || startY != maxY) {
                    this.mScroller.fling(startX, startY, velocityX, velocityY, minX, maxX, minY, maxY, 0, 0);
                }
            }
        }

        @Override // java.lang.Runnable
        public void run() {
            ImageViewerImageView imageViewerImageView;
            if (!this.mScroller.isFinished() && (imageViewerImageView = PhotoViewAttacher.this.getImageView()) != null && this.mScroller.computeScrollOffset()) {
                int newX = this.mScroller.getCurrX();
                int newY = this.mScroller.getCurrY();
                if (PhotoViewAttacher.DEBUG) {
                    LogManager.getLogger().d(PhotoViewAttacher.LOG_TAG, "fling run(). CurrentX:" + this.mCurrentX + " CurrentY:" + this.mCurrentY + " NewX:" + newX + " NewY:" + newY);
                }
                PhotoViewAttacher.this.mSuppMatrix.postTranslate(this.mCurrentX - newX, this.mCurrentY - newY);
                PhotoViewAttacher.this.setBigImageViewMatrix(PhotoViewAttacher.this.getDrawMatrix());
                this.mCurrentX = newX;
                this.mCurrentY = newY;
                Compat.postOnAnimation(imageViewerImageView, this);
            }
        }
    }
}
