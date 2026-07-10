package com.vkontakte.android.photopicker.view;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.support.v4.view.MotionEventCompat;
import android.support.v4.view.ViewCompat;
import android.support.v4.view.ViewPager;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Interpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.vkontakte.android.R;
import com.vkontakte.android.photopicker.activity.InternalImagePickerActivity;
import com.vkontakte.android.photopicker.controller.ImageCache;
import com.vkontakte.android.photopicker.controller.MainController;
import com.vkontakte.android.photopicker.controller.SelectionContext;
import com.vkontakte.android.photopicker.core.Dp;
import com.vkontakte.android.photopicker.core.Logger;
import com.vkontakte.android.photopicker.events.NotificationCenter;
import com.vkontakte.android.photopicker.imageeditor.ImageProcessor;
import com.vkontakte.android.photopicker.model.ImageEntry;
import com.vkontakte.android.photopicker.photoview.PhotoViewAttacher;
import com.vkontakte.android.photopicker.utils.AnimUtils;
import com.vkontakte.android.photopicker.utils.BitmapUtils;
import com.vkontakte.android.photopicker.utils.KeyboardUtils;
import com.vkontakte.android.photopicker.utils.OrientationLocker;
import com.vkontakte.android.photopicker.utils.PhotoPickerUtils;
import com.vkontakte.android.photopicker.view.ImageViewerBottomPanel;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/* JADX INFO: loaded from: classes.dex */
public class ImageViewer {
    public static final int ANIMATION_DURATION = 300;
    private static final String TAG = "ImageViewer";
    private View actionBarBack;
    private Button actionBarDone;
    private TextView actionBarTitle;
    private View actionBarView;
    private ClippingView animatingImageView;
    private Runnable applyCropRunnable;
    private ImageViewerBottomPanel bottomPanel;
    private FrameLayout containerView;
    private CropOverlay cropOverlay;
    private ImageViewerDialog dialog;
    private float dragY;
    private VkViewPager galleryViewPager;
    private int maximumVelocity;
    private int minimumVelocity;
    private float moveStartX;
    private float moveStartY;
    private Runnable onDismissCallback;
    private Activity parentActivity;
    private PhotoViewerProvider photoViewerProvider;
    private Runnable resetCropRunnable;
    private VelocityTracker velocityTracker;
    private WindowManager.LayoutParams windowLayoutParams;
    private FrameLayoutTouchListener windowView;
    private static final Handler handler = new Handler(Looper.getMainLooper());
    public static int BOTTOM_PADDING = Dp.toPx(48);
    public static final int FILTERS_PANEL_HEIGHT = Dp.toPx(110);
    public static final ColorDrawable backgroundDrawable = new ColorDrawable(ViewCompat.MEASURED_STATE_MASK);
    private static volatile ImageViewer instance = null;
    public static final Interpolator interpolator = new AccelerateDecelerateInterpolator();
    private int currentPosition = -1;
    private int totalCount = 0;
    private OrientationLocker orientationLocker = new OrientationLocker();
    private boolean isCropMode = false;
    private final AtomicBoolean animationInProgress = new AtomicBoolean(false);
    private final AtomicBoolean isVisible = new AtomicBoolean(false);
    private boolean draggingDown = false;
    private float translationY = 0.0f;

    public interface PhotoViewerProvider {
        PlaceProviderObject getPlaceForPhoto(int i);

        void onPhotoSelected(ImageEntry imageEntry);

        void onPhotoSwitch(int i, int i2);
    }

    public static class PlaceProviderObject {
        public View containerView;
        public LocalImageView imageView;
        public int index;
        public View parentView;
        public Bitmap thumb;
    }

    public static ImageViewer getInstance() throws Throwable {
        ImageViewer localInstance = instance;
        if (localInstance == null) {
            synchronized (ImageViewer.class) {
                try {
                    localInstance = instance;
                    if (localInstance == null) {
                        ImageViewer localInstance2 = new ImageViewer();
                        try {
                            instance = localInstance2;
                            localInstance = localInstance2;
                        } catch (Throwable th) {
                            th = th;
                            throw th;
                        }
                    }
                } catch (Throwable th2) {
                    //th = th2;
                }
            }
        }
        return localInstance;
    }

    private ImageViewerDialog createImageViewerDialog(Context context, View view, boolean disableDialogAnimations) {
        ImageViewerDialog dialog = new ImageViewerDialog(context, R.style.ImageViewerDialog);
        dialog.setContentView(view);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(false);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = -1;
        lp.height = -1;
        if (disableDialogAnimations) {
            lp.windowAnimations = R.style.DialogAnimation;
        }
        lp.softInputMode = 32;
        dialog.getWindow().setAttributes(lp);
        return dialog;
    }

    public synchronized void setParentActivity(Activity activity) {
        if (this.parentActivity != activity) {
            this.parentActivity = activity;
            if (SelectionContext.getInstance().isPreventStyling()) {
                BOTTOM_PADDING = 0;
            } else {
                BOTTOM_PADDING = Dp.toPx(48);
            }
            ViewConfiguration configuration = ViewConfiguration.get(activity);
            this.minimumVelocity = configuration.getScaledMinimumFlingVelocity() * 16;
            this.maximumVelocity = configuration.getScaledMaximumFlingVelocity();
            this.windowView = new FrameLayoutTouchListener(activity);
            this.windowView.setBackgroundDrawable(backgroundDrawable);
            this.windowView.setFocusable(false);
            this.containerView = new FrameLayout(activity);
            this.containerView.setFocusable(false);
            this.windowView.addView(this.containerView);
            FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.containerView.getLayoutParams();
            layoutParams.width = -1;
            layoutParams.height = -1;
            layoutParams.gravity = 51;
            layoutParams.bottomMargin = BOTTOM_PADDING;
            this.containerView.setLayoutParams(layoutParams);
            this.galleryViewPager = new VkViewPager(activity);
            this.galleryViewPager.setPageTransformer(true, new DepthPageTransformer());
            this.galleryViewPager.setOnPageChangeListener(new ViewPager.OnPageChangeListener() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.1
                @Override // android.support.v4.view.ViewPager.OnPageChangeListener
                public void onPageScrolled(int i, float v, int i2) {
                }

                @Override // android.support.v4.view.ViewPager.OnPageChangeListener
                public void onPageSelected(final int i) {
                    ImageViewer.this.onPhotoOpened(i);
                    ImageViewer.handler.postDelayed(new Runnable() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            ImageViewer.this.setUpPhotoViewAttachers(i);
                        }
                    }, 350L);
                }

                @Override // android.support.v4.view.ViewPager.OnPageChangeListener
                public void onPageScrollStateChanged(int i) {
                }
            });
            this.containerView.addView(this.galleryViewPager);
            this.animatingImageView = new ClippingView(activity);
            this.windowView.addView(this.animatingImageView);
            this.bottomPanel = new ImageViewerBottomPanel(activity, new ImageViewerBottomPanel.BottomPanelInterface() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.2
                @Override // com.vkontakte.android.photopicker.view.ImageViewerBottomPanel.BottomPanelInterface
                public void onFiltersListItemClick(int position) {
                    ImageViewer.this.clickFilter(position);
                }

                @Override // com.vkontakte.android.photopicker.view.ImageViewerBottomPanel.BottomPanelInterface
                public void onCropClicked() {
                    ImageViewer.this.clickCrop();
                }

                @Override // com.vkontakte.android.photopicker.view.ImageViewerBottomPanel.BottomPanelInterface
                public void onTextClicked() {
                    ImageViewer.this.clickText();
                }

                @Override // com.vkontakte.android.photopicker.view.ImageViewerBottomPanel.BottomPanelInterface
                public void onEnhanceClicked() {
                    ImageViewer.this.clickEnhance();
                }

                @Override // com.vkontakte.android.photopicker.view.ImageViewerBottomPanel.BottomPanelInterface
                public void onRotateClicked() {
                    ImageViewer.this.clickRotate();
                }

                @Override // com.vkontakte.android.photopicker.view.ImageViewerBottomPanel.BottomPanelInterface
                public void onCropResetClicked() {
                    if (ImageViewer.this.resetCropRunnable != null) {
                        ImageViewer.this.resetCropRunnable.run();
                    }
                }

                @Override // com.vkontakte.android.photopicker.view.ImageViewerBottomPanel.BottomPanelInterface
                public void onCropApplyClicked() {
                    if (ImageViewer.this.applyCropRunnable != null) {
                        ImageViewer.this.applyCropRunnable.run();
                    }
                }
            });
            FrameLayout.LayoutParams bottomPanelLayoutParams = new FrameLayout.LayoutParams(-1, -1);
            this.windowView.addView(this.bottomPanel, bottomPanelLayoutParams);
            if (SelectionContext.getInstance().isPreventStyling()) {
                this.bottomPanel.setVisibility(8);
            } else {
                this.bottomPanel.setVisibility(0);
            }
            this.actionBarView = activity.getLayoutInflater().inflate(R.layout.ab_image_viewer, (ViewGroup) null);
            this.actionBarBack = this.actionBarView.findViewById(R.id.ll_back);
            this.actionBarBack.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.3
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    ImageViewer.this.closePhoto();
                }
            });
            this.actionBarDone = (Button) this.actionBarView.findViewById(R.id.button_done);
            this.actionBarDone.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.4
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    ImageEntry currentImageEntry = ImageViewer.this.getCurrentImageEntry();
                    if (currentImageEntry != null && SelectionContext.getInstance().addToSelection(currentImageEntry) && ImageViewer.this.photoViewerProvider != null) {
                        ImageViewer.this.photoViewerProvider.onPhotoSelected(currentImageEntry);
                    }
                    ImageViewer.this.updateDoneButtonCaption();
                    if (ImageViewer.this.parentActivity != null && (ImageViewer.this.parentActivity instanceof InternalImagePickerActivity)) {
                        ((InternalImagePickerActivity) ImageViewer.this.parentActivity).finishActivityAndSetResult();
                    } else {
                        ImageViewer.this.closePhoto();
                    }
                }
            });
            updateDoneButtonCaption();
            this.actionBarTitle = (TextView) this.actionBarView.findViewById(R.id.tv_title);
            this.windowView.addView(this.actionBarView, new FrameLayout.LayoutParams(-1, (int) activity.getResources().getDimension(R.dimen.action_bar_height)));
            this.windowLayoutParams = new WindowManager.LayoutParams();
            this.windowLayoutParams.height = -1;
            this.windowLayoutParams.format = -3;
            this.windowLayoutParams.width = -1;
            this.windowLayoutParams.gravity = 48;
            this.windowLayoutParams.type = 2;
            this.windowLayoutParams.flags = 8;
            this.windowLayoutParams.softInputMode = 32;
        }
    }

    public synchronized void openPhoto(Activity activity, ArrayList<ImageEntry> photos, int index, PhotoViewerProvider provider) {
        openPhoto(activity, photos, index, provider, true);
    }

    public synchronized void openPhoto(Activity activity, ArrayList<ImageEntry> photos, final int index, PhotoViewerProvider provider, boolean disableDialogAnimations) {
        setParentActivity(activity);
        if (this.parentActivity != null && !isAnimationInProgress()) {
            try {
                if (provider != null) {
                    PlaceProviderObject object = provider.getPlaceForPhoto(index);
                    if (object != null && object.thumb != null) {
                        this.photoViewerProvider = provider;
                        closeImageViewerInternal();
                        backgroundDrawable.setAlpha(0);
                        this.bottomPanel.setAlpha(0.0f);
                        this.actionBarView.setAlpha(0.0f);
                        this.animatingImageView.setAlpha(0.0f);
                        this.dialog = createImageViewerDialog(this.parentActivity, this.windowView, disableDialogAnimations);
                        this.dialog.show();
                        updateDoneButtonCaption();
                        this.containerView.getViewTreeObserver().addOnPreDrawListener(new AnonymousClass5(object, photos, index));
                    }
                } else {
                    this.photoViewerProvider = null;
                    closeImageViewerInternal();
                    this.dialog = createImageViewerDialog(this.parentActivity, this.windowView, disableDialogAnimations);
                    this.dialog.show();
                    backgroundDrawable.setAlpha(MotionEventCompat.ACTION_MASK);
                    this.actionBarView.setAlpha(1.0f);
                    this.bottomPanel.setAlpha(1.0f);
                    initPagerAdapter(photos);
                    this.galleryViewPager.setCurrentItem(index);
                    this.galleryViewPager.setVisibility(0);
                    this.animatingImageView.setVisibility(8);
                    handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.6
                        @Override // java.lang.Runnable
                        public void run() {
                            ImageViewer.this.onPhotoOpened(index);
                        }
                    });
                    this.bottomPanel.enableButtons();
                    setIsVisible(true);
                }
            } catch (Exception e) {
                Logger.e(TAG, "", e);
                closeImageViewerInternal();
                setIsVisible(false);
                setAnimationInProgress(false);
            }
        }
    }

    /* JADX INFO: renamed from: com.vkontakte.android.photopicker.view.ImageViewer$5, reason: invalid class name */
    class AnonymousClass5 implements ViewTreeObserver.OnPreDrawListener {
        final /* synthetic */ int val$index;
        final /* synthetic */ PlaceProviderObject val$object;
        final /* synthetic */ ArrayList val$photos;

        AnonymousClass5(PlaceProviderObject placeProviderObject, ArrayList arrayList, int i) {
            this.val$object = placeProviderObject;
            this.val$photos = arrayList;
            this.val$index = i;
        }

        @Override // android.view.ViewTreeObserver.OnPreDrawListener
        public boolean onPreDraw() {
            ImageViewer.this.containerView.getViewTreeObserver().removeOnPreDrawListener(this);
            ImageViewer.this.setAnimationInProgress(true);
            ImageViewer.this.orientationLocker.lockOrientation(ImageViewer.this.parentActivity);
            ImageViewer.this.bottomPanel.disableButtons();
            ImageViewer.this.galleryViewPager.setVisibility(4);
            ImageViewer.handler.postDelayed(new AnonymousClass1(), 70L);
            return true;
        }

        /* JADX INFO: renamed from: com.vkontakte.android.photopicker.view.ImageViewer$5$1, reason: invalid class name */
        class AnonymousClass1 implements Runnable {
            AnonymousClass1() {
            }

            @Override // java.lang.Runnable
            public void run() {
                int viewX = AnonymousClass5.this.val$object.imageView.getXOnScreen();
                int viewY = AnonymousClass5.this.val$object.imageView.getYOnScreen() - PhotoPickerUtils.getStatusBarHeight();
                RectF drawRegion = LocalImageView.computeBounds(AnonymousClass5.this.val$object.imageView.getWidth(), AnonymousClass5.this.val$object.imageView.getHeight(), AnonymousClass5.this.val$object.thumb.getWidth(), AnonymousClass5.this.val$object.thumb.getHeight(), false);
                ImageViewer.this.animatingImageView.setVisibility(0);
                ImageViewer.this.animatingImageView.setImageBitmap(AnonymousClass5.this.val$object.thumb);
                ImageViewer.this.animatingImageView.setAlpha(1.0f);
                ImageViewer.this.animatingImageView.setPivotX(0.0f);
                ImageViewer.this.animatingImageView.setPivotY(0.0f);
                ImageViewer.this.animatingImageView.setScaleX(1.0f);
                ImageViewer.this.animatingImageView.setScaleY(1.0f);
                ImageViewer.this.animatingImageView.setTranslationX(viewX + drawRegion.left);
                ImageViewer.this.animatingImageView.setTranslationY(viewY + drawRegion.top);
                ViewGroup.LayoutParams layoutParams = ImageViewer.this.animatingImageView.getLayoutParams();
                layoutParams.width = (int) (drawRegion.right - drawRegion.left);
                layoutParams.height = (int) (drawRegion.bottom - drawRegion.top);
                ImageViewer.this.animatingImageView.setLayoutParams(layoutParams);
                float scaleX = layoutParams.width > 0 ? PhotoPickerUtils.getScreenWidth() / layoutParams.width : 1.0f;
                float scaleY = layoutParams.height > 0 ? ((PhotoPickerUtils.getScreenHeight() - PhotoPickerUtils.getStatusBarHeight()) - ImageViewer.BOTTOM_PADDING) / layoutParams.height : 1.0f;
                float scale = Math.min(scaleX, scaleY);
                float width = layoutParams.width * scale;
                float height = layoutParams.height * scale;
                float xPos = (PhotoPickerUtils.getScreenWidth() - width) / 2.0f;
                float yPos = (((PhotoPickerUtils.getScreenHeight() - PhotoPickerUtils.getStatusBarHeight()) - height) - ImageViewer.BOTTOM_PADDING) / 2.0f;
                int clipHorizontal = (int) Math.abs(drawRegion.left);
                int clipVertical = (int) Math.abs(drawRegion.top);
                int[] coords2 = new int[2];
                AnonymousClass5.this.val$object.parentView.getLocationOnScreen(coords2);
                int clipTop = (int) ((coords2[1] - PhotoPickerUtils.getStatusBarHeight()) - (viewY + drawRegion.top));
                if (clipTop < 0) {
                    clipTop = 0;
                }
                int clipBottom = (int) (((viewY + drawRegion.top) + layoutParams.height) - ((coords2[1] + AnonymousClass5.this.val$object.parentView.getHeight()) - PhotoPickerUtils.getStatusBarHeight()));
                if (clipBottom < 0) {
                    clipBottom = 0;
                }
                int clipTop2 = Math.max(clipTop, clipVertical);
                int clipBottom2 = Math.max(clipBottom, clipVertical);
                AnimatorSet animatorSet = new AnimatorSet();
                animatorSet.playTogether(ObjectAnimator.ofFloat(ImageViewer.this.animatingImageView, "scaleX", scale), ObjectAnimator.ofFloat(ImageViewer.this.animatingImageView, "scaleY", scale), ObjectAnimator.ofFloat(ImageViewer.this.animatingImageView, "translationX", xPos), ObjectAnimator.ofFloat(ImageViewer.this.animatingImageView, "translationY", yPos), ObjectAnimator.ofInt(ImageViewer.backgroundDrawable, "alpha", 0, MotionEventCompat.ACTION_MASK), ObjectAnimator.ofInt(ImageViewer.this.animatingImageView, "clipHorizontal", clipHorizontal, 0), ObjectAnimator.ofInt(ImageViewer.this.animatingImageView, "clipTop", clipTop2, 0), ObjectAnimator.ofInt(ImageViewer.this.animatingImageView, "clipBottom", clipBottom2, 0), ObjectAnimator.ofFloat(ImageViewer.this.bottomPanel, "alpha", 0.0f, 1.0f), ObjectAnimator.ofFloat(ImageViewer.this.actionBarView, "alpha", 0.0f, 1.0f));
                animatorSet.setInterpolator(ImageViewer.interpolator);
                animatorSet.setDuration(300L);
                animatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.5.1.1
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationStart(Animator animation) {
                        ImageViewer.handler.postDelayed(new Runnable() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.5.1.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                AnonymousClass5.this.val$object.containerView.setVisibility(4);
                            }
                        }, 70L);
                    }

                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animation) {
                        ImageViewer.this.initPagerAdapter(AnonymousClass5.this.val$photos);
                        ImageViewer.this.galleryViewPager.setCurrentItem(AnonymousClass5.this.val$index, false);
                        ImageViewer.this.galleryViewPager.setVisibility(0);
                        ImageViewer.this.animatingImageView.setVisibility(8);
                        ImageViewer.handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.5.1.1.2
                            @Override // java.lang.Runnable
                            public void run() {
                                ImageViewer.this.onPhotoOpened(AnonymousClass5.this.val$index);
                            }
                        });
                        ImageViewer.this.updateDoneButtonCaption();
                        ImageViewer.this.orientationLocker.unlockOrientation(ImageViewer.this.parentActivity);
                        ImageViewer.this.bottomPanel.enableButtons();
                        ImageViewer.this.setAnimationInProgress(false);
                        ImageViewer.this.setIsVisible(true);
                    }

                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationCancel(Animator animation) {
                        onAnimationEnd(animation);
                    }
                });
                animatorSet.start();
            }
        }
    }

    public synchronized void closePhoto() {
        Bitmap bigBitmap;
        PhotoViewAttacher currentPhotoViewAttacher;
        if (this.parentActivity != null && !isAnimationInProgress()) {
            PlaceProviderObject placeProviderObject = null;
            try {
                if (this.photoViewerProvider != null) {
                    final PlaceProviderObject placeProviderObject2 = this.photoViewerProvider.getPlaceForPhoto(this.currentPosition);
                    float currentZoom = getCurrentZoom();
                    RectF zoomDisplayRect = null;
                    ImageViewerImageView centerImage = getCurrentImageView();
                    if (centerImage != null && (currentPhotoViewAttacher = centerImage.getPhotoViewAttacher()) != null) {
                        zoomDisplayRect = currentPhotoViewAttacher.getDisplayRect();
                    }
                    this.orientationLocker.lockOrientation(this.parentActivity);
                    setAnimationInProgress(true);
                    this.animatingImageView.setVisibility(0);
                    this.galleryViewPager.setVisibility(4);
                    this.galleryViewPager.setAdapter(null);
                    this.bottomPanel.disableButtons();
                    RectF drawRegion = null;
                    ViewGroup.LayoutParams layoutParams = this.animatingImageView.getLayoutParams();
                    if (placeProviderObject2 != null) {
                        drawRegion = LocalImageView.computeBounds(placeProviderObject2.imageView.getWidth(), placeProviderObject2.imageView.getHeight(), placeProviderObject2.thumb.getWidth(), placeProviderObject2.thumb.getHeight(), false);
                        layoutParams.width = (int) (drawRegion.right - drawRegion.left);
                        layoutParams.height = (int) (drawRegion.bottom - drawRegion.top);
                        Bitmap bigBitmap2 = centerImage.getBitmap();
                        if (bigBitmap2 != null) {
                            this.animatingImageView.setImageBitmap(bigBitmap2);
                            drawRegion.set(LocalImageView.computeBounds(placeProviderObject2.imageView.getWidth(), placeProviderObject2.imageView.getHeight(), bigBitmap2.getWidth(), bigBitmap2.getHeight(), false));
                        } else {
                            this.animatingImageView.setImageBitmap(placeProviderObject2.thumb);
                        }
                    } else if (centerImage != null && (bigBitmap = centerImage.getBitmap()) != null) {
                        this.animatingImageView.setImageBitmap(bigBitmap);
                        drawRegion = LocalImageView.computeBounds(centerImage.getWidth(), centerImage.getHeight(), bigBitmap.getWidth(), bigBitmap.getHeight(), false);
                    }
                    this.animatingImageView.setLayoutParams(layoutParams);
                    float scaleX = PhotoPickerUtils.getScreenWidth() / layoutParams.width;
                    float scaleY = ((PhotoPickerUtils.getScreenHeight() - PhotoPickerUtils.getStatusBarHeight()) - BOTTOM_PADDING) / layoutParams.height;
                    float scale2 = scaleX > scaleY ? scaleY : scaleX;
                    float width = layoutParams.width * currentZoom * scale2;
                    float height = layoutParams.height * currentZoom * scale2;
                    float xPos = (PhotoPickerUtils.getScreenWidth() - width) / 2.0f;
                    float yPos = ((PhotoPickerUtils.getScreenHeight() - PhotoPickerUtils.getStatusBarHeight()) - height) / 2.0f;
                    if (currentZoom == 1.0f || zoomDisplayRect == null) {
                        this.animatingImageView.setTranslationX(xPos);
                        this.animatingImageView.setTranslationY((this.translationY + yPos) - (BOTTOM_PADDING / 2));
                    } else if (zoomDisplayRect != null) {
                        RectF normalizedAnimRect = new RectF(xPos, yPos, xPos + width, yPos + height);
                        float _translationX = zoomDisplayRect.centerX() - normalizedAnimRect.centerX();
                        float _translationY = (zoomDisplayRect.centerY() - normalizedAnimRect.centerY()) + PhotoPickerUtils.getStatusBarHeight();
                        this.animatingImageView.setTranslationX(xPos + _translationX);
                        this.animatingImageView.setTranslationY((yPos + _translationY) - (BOTTOM_PADDING / 2));
                    }
                    this.animatingImageView.setScaleX(currentZoom * scale2);
                    this.animatingImageView.setScaleY(currentZoom * scale2);
                    AnimatorSet animatorSet = new AnimatorSet();
                    if (placeProviderObject2 != null) {
                        int clipHorizontal = (int) Math.abs(drawRegion.left);
                        int clipVertical = (int) Math.abs(drawRegion.top);
                        int viewY = placeProviderObject2.imageView.getYOnScreen() - PhotoPickerUtils.getStatusBarHeight();
                        int viewX = placeProviderObject2.imageView.getXOnScreen();
                        int[] coords2 = new int[2];
                        placeProviderObject2.parentView.getLocationOnScreen(coords2);
                        int clipTop = (int) ((coords2[1] - PhotoPickerUtils.getStatusBarHeight()) - (viewY + drawRegion.top));
                        if (clipTop < 0) {
                            clipTop = 0;
                        }
                        int clipBottom = (int) (((viewY + drawRegion.top) + (drawRegion.bottom - drawRegion.top)) - ((coords2[1] + placeProviderObject2.parentView.getHeight()) - PhotoPickerUtils.getStatusBarHeight()));
                        if (clipBottom < 0) {
                            clipBottom = 0;
                        }
                        animatorSet.playTogether(ObjectAnimator.ofFloat(this.animatingImageView, "scaleX", 1.0f), ObjectAnimator.ofFloat(this.animatingImageView, "scaleY", 1.0f), ObjectAnimator.ofFloat(this.animatingImageView, "translationX", viewX + drawRegion.left), ObjectAnimator.ofFloat(this.animatingImageView, "translationY", viewY + drawRegion.top), ObjectAnimator.ofInt(backgroundDrawable, "alpha", 0), ObjectAnimator.ofInt(this.animatingImageView, "clipHorizontal", clipHorizontal), ObjectAnimator.ofInt(this.animatingImageView, "clipTop", Math.max(clipTop, clipVertical)), ObjectAnimator.ofInt(this.animatingImageView, "clipBottom", Math.max(clipBottom, clipVertical)), ObjectAnimator.ofFloat(this.bottomPanel, "alpha", 1.0f, 0.0f), ObjectAnimator.ofFloat(this.actionBarView, "alpha", 1.0f, 0.0f));
                    } else {
                        Animator[] animatorArr = new Animator[5];
                        animatorArr[0] = ObjectAnimator.ofInt(backgroundDrawable, "alpha", 0);
                        animatorArr[1] = ObjectAnimator.ofFloat(this.animatingImageView, "alpha", 0.0f);
                        ClippingView clippingView = this.animatingImageView;
                        float[] fArr = new float[1];
                        fArr[0] = this.translationY >= 0.0f ? PhotoPickerUtils.getScreenHeight() : -PhotoPickerUtils.getScreenHeight();
                        animatorArr[2] = ObjectAnimator.ofFloat(clippingView, "translationY", fArr);
                        animatorArr[3] = ObjectAnimator.ofFloat(this.bottomPanel, "alpha", 1.0f, 0.0f);
                        animatorArr[4] = ObjectAnimator.ofFloat(this.actionBarView, "alpha", 1.0f, 0.0f);
                        animatorSet.playTogether(animatorArr);
                    }
                    animatorSet.setDuration(300L);
                    animatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.7
                        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                        public void onAnimationEnd(Animator animation) {
                            ImageViewer.this.translationY = 0.0f;
                            ImageViewer.this.galleryViewPager.setTranslationY(0.0f);
                            ImageViewer.this.onPhotoClosed(placeProviderObject2);
                            ImageViewer.this.orientationLocker.unlockOrientation(ImageViewer.this.parentActivity);
                            ImageViewer.this.setAnimationInProgress(false);
                            ImageViewer.this.setIsVisible(false);
                        }

                        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                        public void onAnimationCancel(Animator animation) {
                            onAnimationEnd(animation);
                        }
                    });
                    animatorSet.setInterpolator(interpolator);
                    animatorSet.start();
                } else {
                    this.translationY = 0.0f;
                    this.galleryViewPager.setTranslationY(0.0f);
                    this.galleryViewPager.setVisibility(4);
                    this.galleryViewPager.setAdapter(null);
                    this.bottomPanel.disableButtons();
                    onPhotoClosed(null);
                    this.orientationLocker.unlockOrientation(this.parentActivity);
                    setIsVisible(false);
                }
            } catch (Exception e) {
                Logger.e(TAG, "", e);
                this.translationY = 0.0f;
                this.galleryViewPager.setTranslationY(0.0f);
                if (0 != 0) {
                    placeProviderObject.containerView.setVisibility(0);
                }
                closeImageViewerInternal();
                this.orientationLocker.unlockOrientation(this.parentActivity);
                setIsVisible(false);
                setAnimationInProgress(false);
            }
        }
    }

    public void setAnimationInProgress(boolean isAnimationInProgress) {
        this.animationInProgress.set(isAnimationInProgress);
    }

    public boolean isAnimationInProgress() {
        return this.animationInProgress.get();
    }

    public void setIsVisible(boolean isVisible) {
        this.isVisible.set(isVisible);
    }

    public boolean isVisible() {
        return this.isVisible.get();
    }

    public void setOnDismissCallback(Runnable onDismissCallback) {
        this.onDismissCallback = onDismissCallback;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateDoneButtonCaption() {
        int cnt = SelectionContext.getInstance().getSelection().size();
        if (cnt == 0 || SelectionContext.getInstance().isSingleMode()) {
            this.actionBarDone.setText(this.actionBarDone.getContext().getString(R.string.done_cap));
        } else {
            this.actionBarDone.setText(this.actionBarDone.getContext().getString(R.string.done_cap) + " (" + cnt + ")");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateThumbnail(final ImageEntry imageEntry, final Bitmap image) {
        if (imageEntry != null && image != null) {
            handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.8
                @Override // java.lang.Runnable
                public void run() {
                    ImageViewer.this.bottomPanel.initBottomPanelWithStyle(ImageViewer.this.getCurrentImageEntry());
                }
            });
            MainController.getInstance().getDiskExecutorService().submit(new Runnable() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.9
                @Override // java.lang.Runnable
                public void run() {
                    ImageCache imageCache = MainController.getInstance().getImageCache();
                    final Bitmap img = BitmapUtils.scaleBitmap(image, PhotoPickerUtils.getScreenWidth() / 3);
                    imageCache.put(imageEntry.getThumbnailImageKey(), img);
                    ImageViewer.handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.9.1
                        @Override // java.lang.Runnable
                        public void run() {
                            PlaceProviderObject placeForPhoto;
                            if (ImageViewer.this.photoViewerProvider != null && (placeForPhoto = ImageViewer.this.photoViewerProvider.getPlaceForPhoto(ImageViewer.this.currentPosition)) != null && placeForPhoto.imageView != null) {
                                placeForPhoto.imageView.setImageBitmap(img);
                            }
                            NotificationCenter.getInstance().fireEvent(3, new Object[]{imageEntry});
                        }
                    });
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onPhotoOpened(int index) {
        if (this.photoViewerProvider != null) {
            this.photoViewerProvider.onPhotoSwitch(this.currentPosition, index);
        }
        if (this.actionBarTitle != null) {
            this.actionBarTitle.setText(this.parentActivity.getString(R.string.d_of_d, new Object[]{Integer.valueOf(index + 1), Integer.valueOf(this.totalCount)}));
        }
        this.currentPosition = index;
        this.bottomPanel.initBottomPanelWithStyle(getCurrentImageEntry());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onPhotoClosed(PlaceProviderObject object) {
        if (object != null) {
            object.containerView.setVisibility(0);
        }
        this.currentPosition = -1;
        this.windowView.post(new Runnable() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.10
            @Override // java.lang.Runnable
            public void run() {
                ImageViewer.this.closeImageViewer();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initPagerAdapter(final ArrayList<ImageEntry> photos) {
        this.totalCount = photos.size();
        this.galleryViewPager.setAdapter(new ViewPagerAdapter() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.11
            final Activity activity;

            {
                this.activity = ImageViewer.this.parentActivity;
            }

            @Override // com.vkontakte.android.photopicker.view.ViewPagerAdapter
            public View getView(int position, ViewPager pager) {
                FrameLayout fl = new FrameLayout(this.activity);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, -1);
                lp.gravity = 17;
                ImageViewerImageView iv = new ImageViewerImageView(this.activity, position);
                iv.displayImage((ImageEntry) photos.get(position));
                iv.setLayoutParams(lp);
                fl.addView(iv);
                return fl;
            }

            @Override // android.support.v4.view.PagerAdapter
            public int getCount() {
                return photos.size();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public ImageViewerImageView getCurrentImageView() {
        if (this.galleryViewPager == null) {
            return null;
        }
        final ImageViewerImageView[] array = new ImageViewerImageView[1];
        PhotoPickerUtils.iterateOverViews(this.galleryViewPager, new PhotoPickerUtils.ViewCallback() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.12
            @Override // com.vkontakte.android.photopicker.utils.PhotoPickerUtils.ViewCallback
            public void view(View view) {
                if ((view instanceof ImageViewerImageView) && ((ImageViewerImageView) view).getPosition() == ImageViewer.this.currentPosition) {
                    array[0] = (ImageViewerImageView) view;
                }
            }
        });
        return array[0];
    }

    private float getCurrentZoom() {
        ImageViewerImageView currentImageView = getCurrentImageView();
        if (currentImageView == null || currentImageView.getPhotoViewAttacher() == null) {
            return 1.0f;
        }
        return currentImageView.getPhotoViewAttacher().getScale();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public ImageEntry getCurrentImageEntry() {
        ImageViewerImageView currentImageView = getCurrentImageView();
        if (currentImageView == null || currentImageView.getPhotoViewAttacher() == null) {
            return null;
        }
        return currentImageView.getCurrentImageEntry();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setUpPhotoViewAttachers(final int currentPosition) {
        if (this.galleryViewPager != null) {
            PhotoPickerUtils.iterateOverViews(this.galleryViewPager, new PhotoPickerUtils.ViewCallback() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.13
                @Override // com.vkontakte.android.photopicker.utils.PhotoPickerUtils.ViewCallback
                public void view(View view) {
                    if (view instanceof ImageViewerImageView) {
                        ImageViewerImageView biv = (ImageViewerImageView) view;
                        biv.updatePhotoViewAttacher();
                        biv.setCurrentPositionInImageViewer(currentPosition);
                    }
                }
            });
        }
    }

    private void animateViewPagerToDefaultPosition() {
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(this.galleryViewPager, "translationY", 0.0f), ObjectAnimator.ofInt(backgroundDrawable, "alpha", backgroundDrawable.getAlpha(), MotionEventCompat.ACTION_MASK));
        animatorSet.setDuration(300L);
        animatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.14
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                ImageViewer.this.translationY = 0.0f;
                ImageViewer.this.orientationLocker.unlockOrientation(ImageViewer.this.parentActivity);
            }
        });
        animatorSet.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void closeImageViewer() {
        try {
            AnimatorSet set = new AnimatorSet();
            set.playTogether(ObjectAnimator.ofFloat(this.animatingImageView, "alpha", 1.0f, 0.0f));
            set.setDuration(100L);
            set.addListener(new AnimatorListenerAdapter() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.15
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animation) {
                    super.onAnimationEnd(animation);
                    ImageViewer.this.closeImageViewerInternal();
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator animation) {
                    super.onAnimationCancel(animation);
                    onAnimationEnd(animation);
                }
            });
            set.start();
        } catch (Exception e) {
            Logger.e(TAG, e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void closeImageViewerInternal() {
        try {
            this.translationY = 0.0f;
            this.galleryViewPager.setTranslationY(0.0f);
            this.animatingImageView.setImageBitmap(null);
            if (this.windowView != null && this.windowView.getParent() != null) {
                ((ViewGroup) this.windowView.getParent()).removeView(this.windowView);
            }
            if (this.dialog != null) {
                this.dialog.realDismiss();
                this.dialog = null;
            }
            if (this.onDismissCallback != null) {
                this.onDismissCallback.run();
                this.onDismissCallback = null;
            }
            if (this.animatingImageView != null) {
                this.animatingImageView.setAlpha(1.0f);
            }
        } catch (Exception e) {
            Logger.e(TAG, "", e);
        }
    }

    public void destroyPhotoViewer() {
        if (this.parentActivity != null && this.windowView != null) {
            try {
                closeImageViewerInternal();
                this.windowView = null;
                this.windowLayoutParams = null;
                this.containerView = null;
                this.animatingImageView = null;
                this.galleryViewPager = null;
                this.bottomPanel = null;
                this.cropOverlay = null;
            } catch (Exception e) {
                Logger.e(TAG, e);
            }
            instance = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clickFilter(int position) {
        final ImageEntry imageEntry;
        ImageViewerImageView iv = getCurrentImageView();
        if (iv != null) {
            if ((iv == null || iv.getBitmap() != null) && !isAnimationInProgress()) {
                System.currentTimeMillis();
                final ImageViewerImageView currentImage = getCurrentImageView();
                if (currentImage != null && (imageEntry = currentImage.getCurrentImageEntry()) != null) {
                    ImageProcessor.applyFilter(imageEntry, position, new ImageProcessor.ImageProcessorCallback() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.16
                        @Override // com.vkontakte.android.photopicker.imageeditor.ImageProcessor.ImageProcessorCallback
                        public void onStylingFinished(final Bitmap bigImage) {
                            if (bigImage != null) {
                                ImageViewer.handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.16.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        currentImage.ignoreNextPhotoViewAttacherUpdate();
                                        currentImage.setImageBitmap(bigImage);
                                        if (currentImage.getPhotoViewAttacher() != null) {
                                            currentImage.getPhotoViewAttacher().update();
                                        }
                                        ImageViewer.this.updateThumbnail(imageEntry, bigImage);
                                    }
                                });
                            }
                        }
                    });
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clickText() {
        ImageViewerImageView iv = getCurrentImageView();
        if (iv != null) {
            if (iv == null || iv.getBitmap() != null) {
                Context context = this.parentActivity;
                final AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setTitle(context.getString(R.string.enter_text));
                int padding = Dp.toPx(10);
                LinearLayout layout = new LinearLayout(context);
                layout.setPadding(padding, padding, padding, padding);
                final EditText textView = new EditText(context);
                textView.setHint(context.getString(R.string.caption));
                textView.setTextSize(1, 17.0f);
                textView.setInputType(540673);
                textView.setSingleLine(true);
                textView.setMaxLines(1);
                layout.addView(textView, new LinearLayout.LayoutParams(-1, -2));
                builder.setView(layout);
                final TextWatcher watcher = new TextWatcher() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.17
                    final int maximumCaptionLength = 176;
                    boolean blocked = false;

                    @Override // android.text.TextWatcher
                    public void beforeTextChanged(CharSequence charSequence, int i1, int i2, int i3) {
                    }

                    @Override // android.text.TextWatcher
                    public void onTextChanged(CharSequence inputString, int i1, int i2, int i3) {
                        if (!this.blocked) {
                            this.blocked = true;
                            String input = inputString.toString();
                            if (input.length() > 0) {
                                clearTextInput(textView, input);
                            }
                            this.blocked = false;
                        }
                    }

                    @Override // android.text.TextWatcher
                    public void afterTextChanged(Editable editable) {
                    }

                    private void clearTextInput(EditText textView2, String input) {
                        if (input.length() != 0) {
                            int selection = textView2.getSelectionStart();
                            if (input.length() > 176) {
                                textView2.setText(input.substring(0, 176));
                                textView2.setSelection(selection - 1);
                            }
                        }
                    }
                };
                final Runnable applier = new Runnable() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.18
                    @Override // java.lang.Runnable
                    public void run() {
                        String result = textView.getText().toString();
                        boolean isTexted = result != null && result.length() > 0;
                        final ImageEntry imageEntry = ImageViewer.this.getCurrentImageEntry();
                        final ImageViewerImageView iv2 = ImageViewer.this.getCurrentImageView();
                        if (imageEntry != null && iv2 != null) {
                            if (isTexted) {
                                imageEntry.getStyleEntry().text = result;
                            } else {
                                imageEntry.getStyleEntry().text = null;
                            }
                            ImageProcessor.applyStyleAsync(imageEntry, true, new ImageProcessor.ImageProcessorCallback() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.18.1
                                @Override // com.vkontakte.android.photopicker.imageeditor.ImageProcessor.ImageProcessorCallback
                                public void onStylingFinished(final Bitmap styledBitmap) {
                                    if (styledBitmap != null) {
                                        ImageViewer.handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.18.1.1
                                            @Override // java.lang.Runnable
                                            public void run() {
                                                iv2.setImageBitmap(styledBitmap);
                                                if (iv2.getPhotoViewAttacher() != null) {
                                                    iv2.getPhotoViewAttacher().update();
                                                }
                                            }
                                        });
                                        ImageViewer.this.updateThumbnail(imageEntry, styledBitmap);
                                    }
                                }
                            });
                        }
                    }
                };
                final ImageEntry imageEntry = getCurrentImageEntry();
                builder.setNegativeButton(context.getText(R.string.clear), new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.19
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        textView.setText((CharSequence) null);
                        applier.run();
                    }
                });
                builder.setPositiveButton(context.getText(R.string.done), new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.20
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        applier.run();
                    }
                });
                final AlertDialog[] dialog = new AlertDialog[1];
                textView.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.21
                    @Override // android.view.ViewTreeObserver.OnPreDrawListener
                    public boolean onPreDraw() {
                        textView.getViewTreeObserver().removeOnPreDrawListener(this);
                        if (imageEntry.getStyleEntry().isText()) {
                            textView.setText(imageEntry.getStyleEntry().text);
                            textView.setSelection(textView.getText().length());
                        }
                        textView.addTextChangedListener(watcher);
                        textView.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.21.1
                            @Override // android.widget.TextView.OnEditorActionListener
                            public boolean onEditorAction(TextView textView2, int actionId, KeyEvent event) {
                                if (actionId == 6 || (actionId == 0 && event != null && event.getAction() == 0)) {
                                    applier.run();
                                    dialog[0].dismiss();
                                    return true;
                                }
                                return true;
                            }
                        });
                        return true;
                    }
                });
                this.bottomPanel.setFiltersPanelVisibility(false, 2);
                Runnable openDialogRunnable = new Runnable() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.22
                    @Override // java.lang.Runnable
                    public void run() {
                        dialog[0] = builder.show();
                        dialog[0].setCanceledOnTouchOutside(false);
                        KeyboardUtils.showKeyboard(textView);
                    }
                };
                if (this.bottomPanel.ifFiltersVisible()) {
                    handler.postDelayed(openDialogRunnable, 300L);
                } else {
                    openDialogRunnable.run();
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clickEnhance() {
        final ImageViewerImageView currentImage;
        final ImageEntry imageEntry;
        ImageViewerImageView iv = getCurrentImageView();
        if (iv != null) {
            if ((iv == null || iv.getBitmap() != null) && !isAnimationInProgress() && !this.isCropMode && (currentImage = getCurrentImageView()) != null && (imageEntry = currentImage.getCurrentImageEntry()) != null) {
                imageEntry.getStyleEntry().enhanced = !imageEntry.getStyleEntry().enhanced;
                ImageProcessor.applyStyleAsync(imageEntry, true, new ImageProcessor.ImageProcessorCallback() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.23
                    @Override // com.vkontakte.android.photopicker.imageeditor.ImageProcessor.ImageProcessorCallback
                    public void onStylingFinished(final Bitmap bigImage) {
                        if (bigImage != null) {
                            ImageViewer.handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.23.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    currentImage.ignoreNextPhotoViewAttacherUpdate();
                                    currentImage.setImageBitmap(bigImage);
                                    if (currentImage.getPhotoViewAttacher() != null) {
                                        currentImage.getPhotoViewAttacher().update();
                                    }
                                    ImageViewer.this.updateThumbnail(imageEntry, bigImage);
                                }
                            });
                        }
                    }
                });
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clickCrop() {
        ImageViewerImageView iv = getCurrentImageView();
        if (iv != null) {
            if ((iv == null || iv.getBitmap() != null) && !isAnimationInProgress() && !this.isCropMode) {
                if (this.cropOverlay == null || this.cropOverlay.getVisibility() != 0) {
                    ImageEntry imageEntry = getCurrentImageEntry();
                    final ImageViewerImageView imageView = getCurrentImageView();
                    if (imageEntry != null && imageView != null) {
                        if (!imageEntry.getStyleEntry().isCrop() && !imageEntry.getStyleEntry().isText()) {
                            internalCropClick();
                            return;
                        }
                        imageEntry.getStyleEntry().hideText();
                        imageEntry.getStyleEntry().dropCrop();
                        ImageProcessor.applyStyleAsync(imageEntry, true, new ImageProcessor.ImageProcessorCallback() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.24
                            @Override // com.vkontakte.android.photopicker.imageeditor.ImageProcessor.ImageProcessorCallback
                            public void onStylingFinished(final Bitmap styledBitmap) {
                                ImageViewer.handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.24.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        imageView.setImageBitmap(styledBitmap);
                                        ImageViewer.this.internalCropClick();
                                    }
                                });
                            }
                        });
                        return;
                    }
                    return;
                }
                internalCropClick();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void internalCropClick() {
        float alphaFrom;
        final float alphaTo;
        ImageViewerImageView iv = getCurrentImageView();
        if (iv != null) {
            if (iv == null || iv.getBitmap() != null) {
                setAnimationInProgress(true);
                if (this.cropOverlay == null || this.cropOverlay.getParent() == null || this.cropOverlay.getParent() != this.containerView) {
                    this.cropOverlay = new CropOverlay(this.parentActivity);
                    this.containerView.addView(this.cropOverlay);
                    alphaFrom = 0.0f;
                    alphaTo = 1.0f;
                } else if (this.cropOverlay.getVisibility() == 0) {
                    alphaFrom = 1.0f;
                    alphaTo = 0.0f;
                } else {
                    alphaFrom = 0.0f;
                    alphaTo = 1.0f;
                }
                this.cropOverlay.setVisibility(0);
                AnimatorSet animatorSet = new AnimatorSet();
                animatorSet.play(ObjectAnimator.ofFloat(this.cropOverlay, "alpha", alphaFrom, alphaTo));
                animatorSet.setDuration(300L);
                animatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.25
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animation) {
                        if (alphaTo == 0.0f) {
                            ImageViewer.this.cropOverlay.setVisibility(8);
                        }
                        ImageViewer.this.setAnimationInProgress(false);
                    }

                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationCancel(Animator animation) {
                        onAnimationEnd(animation);
                    }
                });
                animatorSet.start();
                handler.postDelayed(new Runnable() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.26
                    @Override // java.lang.Runnable
                    public void run() {
                        if (alphaTo == 0.0f) {
                            ImageViewer.this.disableCrop();
                        } else {
                            ImageViewer.this.enableCrop();
                        }
                    }
                }, 10L);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void enableCrop() {
        this.isCropMode = true;
        this.galleryViewPager.setPagingEnabled(false);
        this.orientationLocker.lockOrientation(this.parentActivity);
        ImageViewerImageView iv = getCurrentImageView();
        if (iv != null) {
            if (iv == null || iv.getBitmap() != null) {
                PhotoViewAttacher pva = iv.getPhotoViewAttacher();
                RectF cropRect = this.cropOverlay.getCropRect();
                pva.setManualDragMode(true);
                pva.setBlockingAnchorInManualDragMode(cropRect);
                RectF drawRect = pva.getDisplayRect();
                float imageWidth = drawRect.width() / pva.getScale();
                float imageHeight = drawRect.height() / pva.getScale();
                float widthScale = cropRect.width() / imageWidth;
                float heightScale = cropRect.height() / imageHeight;
                float scale = Math.max(widthScale, heightScale);
                try {
                    pva.setMinimumScale(scale);
                } catch (Exception e) {
                    try {
                        pva.setMaximumScale(3.0f * scale);
                        pva.setMediumScale(1.75f * scale);
                        pva.setMediumScale(scale);
                    } catch (Exception e2) {
                    }
                }
                pva.setScale(scale, true);
                this.cropOverlay.invalidate();
                this.bottomPanel.setCropMode(true);
                boolean isFiltersVisible = this.bottomPanel.ifFiltersVisible();
                if (isFiltersVisible) {
                    this.bottomPanel.setFiltersPanelVisibility(false, 2);
                }
                AnimUtils.setViewVisibility(this.actionBarView, false, 2);
                handler.postDelayed(new AnonymousClass27(pva, drawRect, iv, isFiltersVisible, scale), 300L);
            }
        }
    }

    /* JADX INFO: renamed from: com.vkontakte.android.photopicker.view.ImageViewer$27, reason: invalid class name */
    class AnonymousClass27 implements Runnable {
        final /* synthetic */ RectF val$drawRect;
        final /* synthetic */ boolean val$isFiltersVisible;
        final /* synthetic */ ImageViewerImageView val$iv;
        final /* synthetic */ PhotoViewAttacher val$pva;
        final /* synthetic */ float val$scale;

        AnonymousClass27(PhotoViewAttacher photoViewAttacher, RectF rectF, ImageViewerImageView imageViewerImageView, boolean z, float f) {
            this.val$pva = photoViewAttacher;
            this.val$drawRect = rectF;
            this.val$iv = imageViewerImageView;
            this.val$isFiltersVisible = z;
            this.val$scale = f;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public float checkCropFloat(float cropFloat) {
            if (cropFloat < 0.0f) {
                return 0.0f;
            }
            if (cropFloat > 1.0f) {
                return 1.0f;
            }
            return cropFloat;
        }

        /* JADX INFO: renamed from: com.vkontakte.android.photopicker.view.ImageViewer$27$1, reason: invalid class name */
        class AnonymousClass1 implements Runnable {
            AnonymousClass1() {
            }

            @Override // java.lang.Runnable
            public void run() {
                final RectF cropRect = ImageViewer.this.cropOverlay.getCropRect();
                RectF displayRect = new RectF(AnonymousClass27.this.val$pva.getDisplayRect());
                float xc1 = AnonymousClass27.this.checkCropFloat((cropRect.left - AnonymousClass27.this.val$drawRect.left) / (displayRect.right - displayRect.left));
                float xc2 = AnonymousClass27.this.checkCropFloat((cropRect.right - AnonymousClass27.this.val$drawRect.left) / (displayRect.right - displayRect.left));
                float yc1 = AnonymousClass27.this.checkCropFloat((cropRect.top - AnonymousClass27.this.val$drawRect.top) / (displayRect.bottom - displayRect.top));
                float yc2 = AnonymousClass27.this.checkCropFloat((cropRect.bottom - AnonymousClass27.this.val$drawRect.top) / (displayRect.bottom - displayRect.top));
                final ImageEntry imageEntry = ImageViewer.this.getCurrentImageEntry();
                if (imageEntry == null) {
                    ImageViewer.this.internalCropClick();
                    return;
                }
                imageEntry.getStyleEntry().crop(new RectF(xc1, yc1, xc2, yc2));
                imageEntry.getStyleEntry().unhideText();
                AnonymousClass27.this.val$iv.ignoreNextPhotoViewAttacherUpdate();
                ImageProcessor.applyStyleAsync(imageEntry, true, new ImageProcessor.ImageProcessorCallback() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.27.1.1
                    @Override // com.vkontakte.android.photopicker.imageeditor.ImageProcessor.ImageProcessorCallback
                    public void onStylingFinished(final Bitmap bigImage) {
                        ImageViewer.handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.27.1.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (bigImage != null) {
                                    AnonymousClass27.this.val$iv.setImageBitmap(bigImage);
                                    AnonymousClass27.this.val$iv.updatePhotoViewAttacher();
                                    RectF drawRect = AnonymousClass27.this.val$pva.getDisplayRect();
                                    float imageWidth = drawRect.width() / AnonymousClass27.this.val$pva.getScale();
                                    float imageHeight = drawRect.height() / AnonymousClass27.this.val$pva.getScale();
                                    float widthScale = cropRect.width() / imageWidth;
                                    float heightScale = cropRect.height() / imageHeight;
                                    float scale = Math.max(widthScale, heightScale);
                                    AnonymousClass27.this.val$pva.setMinimumScale(scale);
                                    AnonymousClass27.this.val$pva.setScale(scale, false);
                                }
                                if (AnonymousClass27.this.val$isFiltersVisible) {
                                    ImageViewer.this.bottomPanel.setFiltersPanelVisibility(true, 2);
                                }
                                ImageViewer.this.internalCropClick();
                                ImageViewer.this.updateThumbnail(imageEntry, bigImage);
                            }
                        });
                    }
                });
            }
        }

        @Override // java.lang.Runnable
        public void run() {
            ImageViewer.this.applyCropRunnable = new AnonymousClass1();
            ImageViewer.this.resetCropRunnable = new AnonymousClass2();
        }

        /* JADX INFO: renamed from: com.vkontakte.android.photopicker.view.ImageViewer$27$2, reason: invalid class name */
        class AnonymousClass2 implements Runnable {
            AnonymousClass2() {
            }

            @Override // java.lang.Runnable
            public void run() {
                final ImageEntry imageEntry = ImageViewer.this.getCurrentImageEntry();
                if (imageEntry == null) {
                    ImageViewer.this.internalCropClick();
                    return;
                }
                imageEntry.getStyleEntry().unhideText();
                AnonymousClass27.this.val$iv.ignoreNextPhotoViewAttacherUpdate();
                ImageProcessor.applyStyleAsync(imageEntry, true, new ImageProcessor.ImageProcessorCallback() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.27.2.1
                    @Override // com.vkontakte.android.photopicker.imageeditor.ImageProcessor.ImageProcessorCallback
                    public void onStylingFinished(final Bitmap bigImage) {
                        ImageViewer.handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.27.2.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                AnonymousClass27.this.val$iv.setImageBitmap(bigImage);
                                AnonymousClass27.this.val$iv.updatePhotoViewAttacher();
                                AnonymousClass27.this.val$pva.setScale(AnonymousClass27.this.val$scale, false);
                                AnonymousClass27.this.val$pva.setMinimumScale(1.0f);
                                if (AnonymousClass27.this.val$isFiltersVisible) {
                                    ImageViewer.this.bottomPanel.setFiltersPanelVisibility(true, 2);
                                }
                                ImageViewer.this.internalCropClick();
                                ImageViewer.this.updateThumbnail(imageEntry, bigImage);
                            }
                        });
                    }
                });
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void disableCrop() {
        this.isCropMode = false;
        this.galleryViewPager.setPagingEnabled(true);
        this.orientationLocker.unlockOrientation(this.parentActivity);
        ImageViewerImageView iv = getCurrentImageView();
        if (iv != null) {
            PhotoViewAttacher pva = iv.getPhotoViewAttacher();
            pva.setMinimumScale(1.0f);
            pva.setManualDragMode(false);
            pva.setBlockingAnchorInManualDragMode(null);
            pva.setScale(1.0f, true);
        }
        this.resetCropRunnable = null;
        this.applyCropRunnable = null;
        this.bottomPanel.setCropMode(false);
        AnimUtils.setViewVisibility(this.actionBarView, true, 2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clickRotate() {
        final ImageViewerImageView currentImage;
        final ImageEntry imageEntry;
        ImageViewerImageView iv = getCurrentImageView();
        if (iv != null) {
            if ((iv == null || iv.getBitmap() != null) && !isAnimationInProgress() && !this.isCropMode && (currentImage = getCurrentImageView()) != null && (imageEntry = currentImage.getCurrentImageEntry()) != null && currentImage.getBitmap() != null) {
                imageEntry.getStyleEntry().rotate();
                this.orientationLocker.lockOrientation(this.parentActivity);
                ImageProcessor.applyStyleAsync(imageEntry, true, new ImageProcessor.ImageProcessorCallback() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.28
                    @Override // com.vkontakte.android.photopicker.imageeditor.ImageProcessor.ImageProcessorCallback
                    public void onStylingFinished(final Bitmap bigImage) {
                        ImageViewer.handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.view.ImageViewer.28.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (bigImage != null) {
                                    ImageViewer.this.updateThumbnail(imageEntry, bigImage);
                                    currentImage.setImageBitmap(bigImage);
                                    if (currentImage.getPhotoViewAttacher() != null) {
                                        currentImage.getPhotoViewAttacher().update();
                                    }
                                }
                                ImageViewer.this.orientationLocker.unlockOrientation(ImageViewer.this.parentActivity);
                            }
                        });
                    }
                });
            }
        }
    }

    private class ImageViewerDialog extends Dialog {
        public ImageViewerDialog(Context context) {
            super(context);
        }

        public ImageViewerDialog(Context context, int theme) {
            super(context, theme);
        }

        protected ImageViewerDialog(Context context, boolean cancelable, DialogInterface.OnCancelListener cancelListener) {
            super(context, cancelable, cancelListener);
        }

        @Override // android.app.Dialog, android.content.DialogInterface
        public void dismiss() {
            if (!ImageViewer.this.isAnimationInProgress()) {
                if (ImageViewer.this.isCropMode) {
                    if (ImageViewer.this.resetCropRunnable != null) {
                        ImageViewer.this.resetCropRunnable.run();
                    }
                } else if (ImageViewer.this.isVisible()) {
                    ImageViewer.this.closePhoto();
                }
            }
        }

        public void realDismiss() {
            super.dismiss();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean _internalOnTouchEvent(MotionEvent ev) {
        if (isAnimationInProgress() || this.isCropMode || this.photoViewerProvider == null) {
            return false;
        }
        if (ev.getActionMasked() == 0 || ev.getActionMasked() == 5) {
            if (this.draggingDown || ev.getPointerCount() != 1) {
                return false;
            }
            this.moveStartX = ev.getX();
            float y = ev.getY();
            this.moveStartY = y;
            this.dragY = y;
            this.draggingDown = false;
            this.orientationLocker.lockOrientation(this.parentActivity);
            this.velocityTracker = VelocityTracker.obtain();
            this.velocityTracker.addMovement(ev);
            return false;
        }
        if (ev.getActionMasked() == 2) {
            if (ev.getPointerCount() != 1) {
                return false;
            }
            if (this.velocityTracker != null) {
                this.velocityTracker.addMovement(ev);
            }
            float dx = Math.abs(ev.getX() - this.moveStartX);
            float dy = Math.abs(ev.getY() - this.dragY);
            if (!this.draggingDown && getCurrentZoom() == 1.0f && dy >= Dp.toPx(30) && dy / 2.0f > dx) {
                this.draggingDown = true;
                this.dragY = ev.getY();
                return true;
            }
            if (this.draggingDown) {
                this.translationY = ev.getY() - this.dragY;
                float maxValue = this.windowView.getHeight() / 2.0f;
                backgroundDrawable.setAlpha((int) Math.max(127.0f, 255.0f * (1.0f - (Math.min(Math.abs(this.translationY), maxValue) / maxValue))));
                this.galleryViewPager.setTranslationY(this.translationY);
                return false;
            }
            this.moveStartX = ev.getX();
            this.moveStartY = ev.getY();
            return false;
        }
        if (ev.getActionMasked() != 3 && ev.getActionMasked() != 1 && ev.getActionMasked() != 6) {
            return false;
        }
        if ((ev.getActionMasked() == 1 || ev.getActionMasked() == 6) && this.velocityTracker != null) {
            this.velocityTracker.addMovement(ev);
            this.velocityTracker.computeCurrentVelocity(1000);
        }
        if (this.draggingDown) {
            boolean validVelocity = true;
            if (this.velocityTracker != null) {
                validVelocity = Math.abs(this.velocityTracker.getYVelocity()) > ((float) this.minimumVelocity) && Math.abs(this.velocityTracker.getYVelocity()) < ((float) this.maximumVelocity);
            }
            if (Math.abs(this.dragY - ev.getY()) > this.windowView.getHeight() / 6.0f || validVelocity) {
                closePhoto();
            } else {
                animateViewPagerToDefaultPosition();
            }
            this.draggingDown = false;
        } else {
            this.orientationLocker.unlockOrientation(this.parentActivity);
        }
        if (ev.getActionMasked() != 3 || this.velocityTracker == null) {
            return false;
        }
        this.velocityTracker.recycle();
        this.velocityTracker = null;
        return false;
    }

    private class FrameLayoutTouchListener extends FrameLayout {
        public FrameLayoutTouchListener(Context context) {
            super(context);
        }

        @Override // android.view.ViewGroup
        public boolean onInterceptTouchEvent(MotionEvent event) {
            return ImageViewer.this._internalOnTouchEvent(event);
        }

        @Override // android.view.View
        public boolean onTouchEvent(MotionEvent event) {
            return ImageViewer.this._internalOnTouchEvent(event);
        }
    }

    private static class DepthPageTransformer implements ViewPager.PageTransformer {
        private static final float MIN_SCALE = 0.6f;

        private DepthPageTransformer() {
        }

        @Override // android.support.v4.view.ViewPager.PageTransformer
        public void transformPage(View view, float position) {
            int pageWidth = view.getWidth();
            if (position < -1.0f) {
                view.setAlpha(0.0f);
                return;
            }
            if (position <= 0.0f) {
                view.setAlpha(1.0f);
                view.setTranslationX(0.0f);
                view.setScaleX(1.0f);
                view.setScaleY(1.0f);
                return;
            }
            if (position <= 1.0f) {
                view.setAlpha(1.0f - position);
                view.setTranslationX(pageWidth * (-position));
                float scaleFactor = MIN_SCALE + (0.39999998f * (1.0f - Math.abs(position)));
                view.setScaleX(scaleFactor);
                view.setScaleY(scaleFactor);
                return;
            }
            view.setAlpha(0.0f);
        }
    }
}
