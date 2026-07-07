package com.vkontakte.android.photopicker.view;

import android.content.Context;
import android.support.v4.view.ViewCompat;
import android.util.AttributeSet;
import android.view.TextureView;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.vkontakte.android.photopicker.R;
import com.vkontakte.android.photopicker.core.Dp;

/* JADX INFO: loaded from: classes.dex */
public class TextureViewCameraPreview extends FrameLayout {
    private static final String TAG = "SmallCameraPreview";
    private TextureView textureView;
    private FrameLayout textureViewContainer;

    public TextureViewCameraPreview(Context context) {
        super(context);
        createInit();
    }

    public TextureViewCameraPreview(Context context, AttributeSet attrs) {
        super(context, attrs);
        createInit();
    }

    public TextureViewCameraPreview(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        createInit();
    }

    private void createInit() {
        View placeholderView = new View(getContext()) { // from class: com.vkontakte.android.photopicker.view.TextureViewCameraPreview.1
            @Override // android.view.View
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int width = getDefaultSize(getSuggestedMinimumWidth(), widthMeasureSpec);
                setMeasuredDimension(width, width);
            }

            @Override // android.view.View
            protected void onSizeChanged(int w, int h, int oldw, int oldh) {
                super.onSizeChanged(w, w, oldw, oldh);
            }
        };
        placeholderView.setBackgroundColor(ViewCompat.MEASURED_STATE_MASK);
        addView(placeholderView);
        this.textureViewContainer = new FrameLayout(getContext());
        addView(this.textureViewContainer);
        LinearLayout ll = new LinearLayout(getContext());
        ll.setOrientation(1);
        ImageView cameraIcon = new ImageView(getContext());
        cameraIcon.setImageResource(R.drawable.ic_take_photo);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(-2, -2);
        iconLp.gravity = 1;
        iconLp.bottomMargin = Dp.toPx(10);
        ll.addView(cameraIcon, iconLp);
        TextView cameraText = new TextView(getContext());
        cameraText.setText(R.string.take_a_photo);
        cameraText.setTextSize(16.0f);
        cameraText.setTextColor(-1);
        cameraText.setGravity(17);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(-2, -2);
        textLp.gravity = 1;
        ll.addView(cameraText, textLp);
        FrameLayout fadeLayout = new FrameLayout(getContext());
        fadeLayout.setBackgroundColor(1342177280);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2);
        lp.gravity = 17;
        fadeLayout.addView(ll, lp);
        addView(fadeLayout);
        int padding = Dp.toPx(1);
        setPadding(padding, padding, padding, padding);
    }

    public void createTextureView() {
        this.textureView = new TextureView(getContext());
        this.textureViewContainer.addView(this.textureView);
    }

    public void destroyTextureView() {
        this.textureViewContainer.removeAllViews();
        if (this.textureView != null) {
            this.textureView.setSurfaceTextureListener(null);
            this.textureView = null;
        }
    }

    public void configure(int viewWidth, int viewHeight, int previewWidth, int previewHeight, int rotation) {
        if (this.textureView != null) {
            this.textureView.setLayoutParams(new FrameLayout.LayoutParams(previewWidth, previewHeight, 17));
            this.textureView.setRotation(rotation);
            float scale = Math.max(viewWidth / previewWidth, viewHeight / previewHeight);
            this.textureView.setScaleX(scale);
            this.textureView.setScaleY(scale);
        }
    }

    public TextureView getTextureView() {
        return this.textureView;
    }
}
