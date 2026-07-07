package com.vkontakte.android.photopicker.view;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.TextView;
import com.vkontakte.android.photopicker.R;
import com.vkontakte.android.photopicker.adapter.FiltersAdapter;
import com.vkontakte.android.photopicker.core.Dp;
import com.vkontakte.android.photopicker.model.ImageEntry;
import com.vkontakte.android.photopicker.model.StyleEntry;
import com.vkontakte.android.photopicker.utils.AnimUtils;
import com.vkontakte.android.photopicker.utils.PhotoPickerUtils;
import it.sephiroth.android.library.widget.AdapterView;
import it.sephiroth.android.library.widget.HListView;

/* JADX INFO: loaded from: classes.dex */
public class ImageViewerBottomPanel extends FrameLayout {
    private static final Handler handler = new Handler(Looper.getMainLooper());
    private BottomPanelInterface adapter;
    private View applyCropButton;
    private LinearLayout bottomCropLayout;
    private LinearLayout bottomMainLayout;
    private FrameLayout bottomPanel;
    private View cancelCropButton;
    private ImageButton cropButton;
    private ImageButton enhanceButton;
    private FiltersAdapter filtersAdapter;
    private ImageButton filtersButton;
    private HListView filtersView;
    private ImageButton rotateButton;
    private ImageButton textButton;

    public interface BottomPanelInterface {
        void onCropApplyClicked();

        void onCropClicked();

        void onCropResetClicked();

        void onEnhanceClicked();

        void onFiltersListItemClick(int i);

        void onRotateClicked();

        void onTextClicked();
    }

    public ImageViewerBottomPanel(Context context, BottomPanelInterface bottomPanelInterface) {
        super(context);
        this.adapter = bottomPanelInterface;
        init();
    }

    private void init() {
        this.filtersView = new HListView(getContext());
        this.filtersAdapter = new FiltersAdapter(getContext());
        this.filtersView.setAdapter((ListAdapter) this.filtersAdapter);
        this.filtersView.setBackgroundDrawable(new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, new int[]{1711276032, 0}));
        this.filtersView.setSelector(new ColorDrawable(0));
        this.filtersView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.vkontakte.android.photopicker.view.ImageViewerBottomPanel.1
            @Override // it.sephiroth.android.library.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {
                ImageViewerBottomPanel.this.adapter.onFiltersListItemClick(position);
            }
        });
        FrameLayout.LayoutParams filtersViewLayoutParams = new FrameLayout.LayoutParams(-1, ImageViewer.FILTERS_PANEL_HEIGHT);
        filtersViewLayoutParams.bottomMargin = ImageViewer.BOTTOM_PADDING;
        filtersViewLayoutParams.gravity = 80;
        setFiltersPanelVisibility(false, 0);
        addView(this.filtersView, filtersViewLayoutParams);
        this.bottomPanel = new FrameLayout(getContext());
        this.bottomPanel.setBackgroundColor(-13948117);
        FrameLayout.LayoutParams bottomPanelLayoutParams = new FrameLayout.LayoutParams(-1, ImageViewer.BOTTOM_PADDING);
        bottomPanelLayoutParams.gravity = 80;
        addView(this.bottomPanel, bottomPanelLayoutParams);
        this.bottomMainLayout = new LinearLayout(getContext());
        this.bottomPanel.addView(this.bottomMainLayout, new LinearLayout.LayoutParams(-1, -1));
        this.bottomCropLayout = new LinearLayout(getContext());
        this.bottomCropLayout.setDividerDrawable(getResources().getDrawable(R.drawable.bottom_divider));
        this.bottomCropLayout.setShowDividers(2);
        this.bottomCropLayout.setDividerPadding(Dp.toPx(10));
        this.bottomPanel.addView(this.bottomCropLayout, new LinearLayout.LayoutParams(-1, -1));
        this.cancelCropButton = LayoutInflater.from(getContext()).inflate(R.layout.layout_image_button, (ViewGroup) null);
        ((TextView) this.cancelCropButton.findViewById(R.id.tv_text)).setText(R.string.reset_cap);
        ((ImageView) this.cancelCropButton.findViewById(R.id.iv_image)).setImageResource(R.drawable.ic_action_cancel);
        this.bottomCropLayout.addView(this.cancelCropButton, new LinearLayout.LayoutParams(0, -1, 1.0f));
        this.cancelCropButton.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.photopicker.view.ImageViewerBottomPanel.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ImageViewerBottomPanel.this.adapter.onCropResetClicked();
            }
        });
        this.applyCropButton = LayoutInflater.from(getContext()).inflate(R.layout.layout_image_button, (ViewGroup) null);
        ((TextView) this.applyCropButton.findViewById(R.id.tv_text)).setText(R.string.crop_cap);
        ((ImageView) this.applyCropButton.findViewById(R.id.iv_image)).setImageResource(R.drawable.ic_ab_done);
        this.bottomCropLayout.addView(this.applyCropButton, new LinearLayout.LayoutParams(0, -1, 1.0f));
        this.applyCropButton.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.photopicker.view.ImageViewerBottomPanel.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ImageViewerBottomPanel.this.adapter.onCropApplyClicked();
            }
        });
        this.bottomCropLayout.setVisibility(4);
        this.filtersButton = new ImageButton(getContext());
        this.filtersButton.setBackgroundResource(R.drawable.btn_bottom_bar);
        this.filtersButton.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.photopicker.view.ImageViewerBottomPanel.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ImageViewerBottomPanel.this.clickFilters();
            }
        });
        this.bottomMainLayout.addView(this.filtersButton, new LinearLayout.LayoutParams(0, -1, 1.0f));
        this.cropButton = new ImageButton(getContext());
        this.cropButton.setBackgroundResource(R.drawable.btn_bottom_bar);
        this.cropButton.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.photopicker.view.ImageViewerBottomPanel.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ImageViewerBottomPanel.this.adapter.onCropClicked();
            }
        });
        this.bottomMainLayout.addView(this.cropButton, new LinearLayout.LayoutParams(0, -1, 1.0f));
        this.textButton = new ImageButton(getContext());
        this.textButton.setBackgroundResource(R.drawable.btn_bottom_bar);
        this.textButton.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.photopicker.view.ImageViewerBottomPanel.6
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ImageViewerBottomPanel.this.adapter.onTextClicked();
            }
        });
        this.bottomMainLayout.addView(this.textButton, new LinearLayout.LayoutParams(0, -1, 1.0f));
        this.enhanceButton = new ImageButton(getContext());
        this.enhanceButton.setBackgroundResource(R.drawable.btn_bottom_bar);
        this.enhanceButton.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.photopicker.view.ImageViewerBottomPanel.7
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ImageViewerBottomPanel.this.adapter.onEnhanceClicked();
            }
        });
        this.bottomMainLayout.addView(this.enhanceButton, new LinearLayout.LayoutParams(0, -1, 1.0f));
        this.rotateButton = new ImageButton(getContext());
        this.rotateButton.setBackgroundResource(R.drawable.btn_bottom_bar);
        this.rotateButton.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.photopicker.view.ImageViewerBottomPanel.8
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ImageViewerBottomPanel.this.adapter.onRotateClicked();
            }
        });
        this.bottomMainLayout.addView(this.rotateButton, new LinearLayout.LayoutParams(0, -1, 1.0f));
        initBottomPanelWithStyle(null);
    }

    public void scrollFiltersViewToCenter(final int position) {
        handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.view.ImageViewerBottomPanel.9
            @Override // java.lang.Runnable
            public void run() {
                try {
                    if (position < ImageViewerBottomPanel.this.filtersView.getFirstVisiblePosition()) {
                        ImageViewerBottomPanel.this.filtersView.setSelection(position);
                        ImageViewerBottomPanel.handler.post(this);
                        return;
                    }
                    if (position > ImageViewerBottomPanel.this.filtersView.getLastVisiblePosition()) {
                        ImageViewerBottomPanel.this.filtersView.setSelection((position - ImageViewerBottomPanel.this.filtersView.getChildCount()) + 1);
                        ImageViewerBottomPanel.handler.post(this);
                        return;
                    }
                    View view = ImageViewerBottomPanel.this.filtersView.getChildAt(position - ImageViewerBottomPanel.this.filtersView.getFirstVisiblePosition());
                    int desiredPosition = (PhotoPickerUtils.getScreenWidth() / 2) - (view.getWidth() / 2);
                    int targetPosition = (int) (view.getX() - desiredPosition);
                    if (targetPosition < 0) {
                        View firstView = ImageViewerBottomPanel.this.filtersView.getChildAt(0);
                        int i = -((int) firstView.getX());
                        FiltersAdapter unused = ImageViewerBottomPanel.this.filtersAdapter;
                        int leftScrollAvailable = -(i + (FiltersAdapter.getItemWidth() * ImageViewerBottomPanel.this.filtersView.getFirstVisiblePosition()));
                        if (ImageViewerBottomPanel.this.filtersView.getFirstVisiblePosition() != 0) {
                            FiltersAdapter unused2 = ImageViewerBottomPanel.this.filtersAdapter;
                            leftScrollAvailable -= FiltersAdapter.getSideMargin();
                        }
                        ImageViewerBottomPanel.this.filtersView.smoothScrollBy(Math.max(targetPosition, leftScrollAvailable), 300, false);
                        return;
                    }
                    if (targetPosition > 0) {
                        View lastView = ImageViewerBottomPanel.this.filtersView.getChildAt(ImageViewerBottomPanel.this.filtersView.getChildCount() - 1);
                        int rightOffsetX = lastView.getRight() - ImageViewerBottomPanel.this.filtersView.getRight();
                        FiltersAdapter unused3 = ImageViewerBottomPanel.this.filtersAdapter;
                        int rightScrollAvailable = rightOffsetX + (FiltersAdapter.getItemWidth() * ((ImageViewerBottomPanel.this.filtersAdapter.getCount() - ImageViewerBottomPanel.this.filtersView.getLastVisiblePosition()) - 1));
                        if (ImageViewerBottomPanel.this.filtersView.getLastVisiblePosition() != ImageViewerBottomPanel.this.filtersAdapter.getCount() - 1) {
                            FiltersAdapter unused4 = ImageViewerBottomPanel.this.filtersAdapter;
                            rightScrollAvailable += FiltersAdapter.getSideMargin();
                        }
                        ImageViewerBottomPanel.this.filtersView.smoothScrollBy(Math.min(targetPosition, rightScrollAvailable), 300, false);
                    }
                } catch (Exception e) {
                }
            }
        });
    }

    public void setFiltersPanelVisibility(boolean visible, int animation) {
        AnimUtils.setViewVisibility(this.filtersView, visible, animation);
    }

    public boolean ifFiltersVisible() {
        return this.filtersView.getVisibility() == 0;
    }

    public void setCropMode(final boolean isInCropMode) {
        handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.view.ImageViewerBottomPanel.10
            @Override // java.lang.Runnable
            public void run() {
                if (isInCropMode) {
                    ImageViewerBottomPanel.this.bottomMainLayout.setVisibility(4);
                    ImageViewerBottomPanel.this.bottomCropLayout.setVisibility(0);
                } else {
                    ImageViewerBottomPanel.this.bottomMainLayout.setVisibility(0);
                    ImageViewerBottomPanel.this.bottomCropLayout.setVisibility(4);
                }
            }
        });
        if (isInCropMode) {
            disableButtons();
        } else {
            enableButtons();
        }
    }

    public void initBottomPanelWithStyle(ImageEntry imageEntry) {
        StyleEntry styleEntry;
        if (imageEntry == null) {
            styleEntry = null;
        } else {
            styleEntry = imageEntry.getStyleEntry();
        }
        if (styleEntry == null) {
            this.filtersButton.setImageResource(R.drawable.ic_photoeditor_filters);
            this.cropButton.setImageResource(R.drawable.ic_photoeditor_crop);
            this.textButton.setImageResource(R.drawable.ic_photoeditor_text);
            this.enhanceButton.setImageResource(R.drawable.ic_photoeditor_auto);
            this.rotateButton.setImageResource(R.drawable.ic_photoeditor_rotate);
            this.filtersAdapter.setCurrentFilter(0);
            scrollFiltersViewToCenter(0);
        } else {
            this.filtersButton.setImageResource(styleEntry.isFilter() ? R.drawable.ic_photoeditor_filters_hl : R.drawable.ic_photoeditor_filters);
            this.cropButton.setImageResource(styleEntry.isCrop() ? R.drawable.ic_photoeditor_crop_hl : R.drawable.ic_photoeditor_crop);
            this.textButton.setImageResource(styleEntry.isText() ? R.drawable.ic_photoeditor_text_hl : R.drawable.ic_photoeditor_text);
            this.enhanceButton.setImageResource(styleEntry.isEnhanced() ? R.drawable.ic_photoeditor_auto_hl : R.drawable.ic_photoeditor_auto);
            this.rotateButton.setImageResource(styleEntry.isRotate() ? R.drawable.ic_photoeditor_rotate_hl : R.drawable.ic_photoeditor_rotate);
            this.filtersAdapter.setCurrentFilter(styleEntry.filterId);
            scrollFiltersViewToCenter(styleEntry.filterId);
        }
        this.filtersAdapter.notifyDataSetChanged();
    }

    public void disableButtons() {
        this.filtersButton.setEnabled(false);
        this.cropButton.setEnabled(false);
        this.textButton.setEnabled(false);
        this.enhanceButton.setEnabled(false);
        this.rotateButton.setEnabled(false);
    }

    public void enableButtons() {
        this.filtersButton.setEnabled(true);
        this.cropButton.setEnabled(true);
        this.textButton.setEnabled(true);
        this.enhanceButton.setEnabled(true);
        this.rotateButton.setEnabled(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clickFilters() {
        if (this.filtersView.getVisibility() == 0) {
            setFiltersPanelVisibility(false, 1);
        } else {
            setFiltersPanelVisibility(true, 1);
        }
    }
}
