package com.vkontakte.android.photopicker.adapter;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.GestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;
import com.vkontakte.android.photopicker.R;
import com.vkontakte.android.photopicker.controller.SelectionContext;
import com.vkontakte.android.photopicker.core.AppContext;
import com.vkontakte.android.photopicker.core.Dp;
import com.vkontakte.android.photopicker.core.ViewHolder;
import com.vkontakte.android.photopicker.model.ImageEntry;
import com.vkontakte.android.photopicker.view.ThumbnailImageView;
import com.vkontakte.android.photopicker.view.swipeselection.ImageGestureListener;
import com.vkontakte.android.photopicker.view.swipeselection.ImageTouchListener;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class ImagePickAdapter extends BaseAdapter {
    private final Context context;
    private GridView gridView;
    private int headersCount;
    private GestureDetector imageGestureDetector;
    private final ArrayList<ImageEntry> images;
    private ImageGestureListener onGestureListener;
    private ImageTouchListener onImageTouchListener;
    private final int borderPadding = Dp.toPx(1);
    private Handler handler = new Handler(Looper.getMainLooper());

    public ImagePickAdapter(Context context, int headersCount, ArrayList<ImageEntry> images, GridView listView) {
        this.context = context;
        this.images = images;
        this.gridView = listView;
        this.headersCount = headersCount;
        this.onGestureListener = new ImageGestureListener(images, headersCount);
        this.imageGestureDetector = new GestureDetector(AppContext.getAppContext(), this.onGestureListener);
        this.imageGestureDetector.setIsLongpressEnabled(false);
        this.onImageTouchListener = new ImageTouchListener();
        this.onImageTouchListener.setImageGestureListener(this.imageGestureDetector, this.onGestureListener);
        this.onGestureListener.bindTouchListener(this.onImageTouchListener);
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.images.size();
    }

    @Override // android.widget.Adapter
    public ImageEntry getItem(int position) {
        return this.images.get(position);
    }

    @Override // android.widget.Adapter
    public long getItemId(int position) {
        return position;
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        ImageViewHolder holder;
        if (convertView == null || convertView.getTag() == null) {
            holder = new ImageViewHolder();
        } else {
            holder = (ImageViewHolder) convertView.getTag();
        }
        return holder.getView(this.context, convertView, position, 0, getItem(position));
    }

    public void updateViews() {
        int start = this.gridView.getFirstVisiblePosition();
        int j = this.gridView.getLastVisiblePosition();
        for (int i = this.gridView.getFirstVisiblePosition(); i <= j; i++) {
            View view = this.gridView.getChildAt((i - start) + this.headersCount);
            if (view != null && view.getTag() != null) {
                getView(i, view, this.gridView);
            }
        }
    }

    public class ImageViewHolder extends ViewHolder<ImageEntry> {
        public ImageView checkView;
        public ThumbnailImageView image;
        public ImageEntry imageEntry;
        public FrameLayout main;
        public int position;
        public ImageView selectionCountBackgroundView;
        public TextView selectionCountView;
        public View selectionView;
        final int CHECK_SIZE = Dp.toPx(25);
        final int CHECK_BORDER_SIZE = Dp.toPx(20);
        final int CHECK_PADDING = Dp.toPx(2);
        public boolean isChecked = false;

        public ImageViewHolder() {
        }

        @Override // com.vkontakte.android.photopicker.core.ViewHolder
        public View initialize(Context context, int viewType) {
            this.image = new ThumbnailImageView(context);
            this.image.setId(R.id.id_image_thumbnail);
            this.main = new FrameLayout(context);
            this.main.setPadding(ImagePickAdapter.this.borderPadding, ImagePickAdapter.this.borderPadding, ImagePickAdapter.this.borderPadding, ImagePickAdapter.this.borderPadding);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, -1);
            lp.gravity = 17;
            this.main.addView(this.image, lp);
            this.checkView = new ImageView(context);
            this.checkView.setPadding(this.CHECK_BORDER_SIZE, 0, 0, this.CHECK_BORDER_SIZE);
            FrameLayout.LayoutParams checkViewLayoutParams = new FrameLayout.LayoutParams(this.CHECK_SIZE + this.CHECK_BORDER_SIZE, this.CHECK_SIZE + this.CHECK_BORDER_SIZE);
            checkViewLayoutParams.gravity = 53;
            checkViewLayoutParams.setMargins(this.CHECK_PADDING, this.CHECK_PADDING, this.CHECK_PADDING, this.CHECK_PADDING);
            this.checkView.setImageResource(R.drawable.ic_photo_check);
            this.main.addView(this.checkView, checkViewLayoutParams);
            this.selectionView = new View(context);
            this.selectionView.setBackgroundResource(R.drawable.selected_border_filled_2dp);
            FrameLayout.LayoutParams selectionViewLayoutParams = new FrameLayout.LayoutParams(-1, -1);
            selectionViewLayoutParams.gravity = 17;
            this.main.addView(this.selectionView, selectionViewLayoutParams);
            this.selectionCountBackgroundView = new ImageView(context);
            this.selectionCountBackgroundView.setPadding(this.CHECK_BORDER_SIZE, 0, 0, this.CHECK_BORDER_SIZE);
            FrameLayout.LayoutParams selectionCountBackgroundViewLayoutParams = new FrameLayout.LayoutParams(this.CHECK_SIZE + this.CHECK_BORDER_SIZE, this.CHECK_SIZE + this.CHECK_BORDER_SIZE);
            selectionCountBackgroundViewLayoutParams.gravity = 53;
            selectionCountBackgroundViewLayoutParams.setMargins(this.CHECK_PADDING, this.CHECK_PADDING, this.CHECK_PADDING, this.CHECK_PADDING);
            this.selectionCountBackgroundView.setImageDrawable(new ColorDrawable(context.getResources().getColor(R.color.bottom_selection)));
            this.main.addView(this.selectionCountBackgroundView, selectionCountBackgroundViewLayoutParams);
            this.selectionCountView = new TextView(context);
            this.selectionCountView.setTextSize(15.0f);
            this.selectionCountView.setTypeface(null, 1);
            this.selectionCountView.setTextColor(-1);
            this.selectionCountView.setGravity(17);
            FrameLayout.LayoutParams countViewLayoutParams = new FrameLayout.LayoutParams(this.CHECK_SIZE + this.CHECK_PADDING, this.CHECK_SIZE + this.CHECK_PADDING);
            countViewLayoutParams.gravity = 53;
            this.main.addView(this.selectionCountView, countViewLayoutParams);
            ImagePickAdapter.this.onImageTouchListener.setGestureDetector(SelectionContext.getInstance().isSingleMode() ? null : ImagePickAdapter.this.imageGestureDetector);
            this.main.setOnTouchListener(ImagePickAdapter.this.onImageTouchListener.toOnTouchListener());
            this.checkView.setOnTouchListener(ImagePickAdapter.this.onImageTouchListener.toOnTouchListener());
            this.selectionCountBackgroundView.setOnTouchListener(ImagePickAdapter.this.onImageTouchListener.toOnTouchListener());
            return this.main;
        }

        @Override // com.vkontakte.android.photopicker.core.ViewHolder
        public void update(Context context, int position, int viewType, final ImageEntry data) {
            this.position = ImagePickAdapter.this.headersCount + position;
            this.imageEntry = data;
            this.image.setImage(data, false);
            int selection = SelectionContext.getInstance().positionInSelection(data);
            this.isChecked = selection == -1;
            if (!SelectionContext.getInstance().isSingleMode()) {
                if (this.isChecked) {
                    this.checkView.setVisibility(0);
                    this.selectionView.setVisibility(4);
                    this.selectionCountBackgroundView.setVisibility(4);
                    this.selectionCountView.setVisibility(4);
                    this.checkView.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.photopicker.adapter.ImagePickAdapter.ImageViewHolder.1
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            if (SelectionContext.getInstance().addToSelection(data)) {
                                ImagePickAdapter.this.handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.adapter.ImagePickAdapter.ImageViewHolder.1.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        ImagePickAdapter.this.updateViews();
                                    }
                                });
                            }
                        }
                    });
                    this.selectionCountBackgroundView.setOnClickListener(null);
                    return;
                }
                this.checkView.setVisibility(4);
                this.selectionView.setVisibility(0);
                this.selectionCountBackgroundView.setVisibility(0);
                this.selectionCountView.setVisibility(0);
                this.selectionCountView.setText(String.valueOf(selection + 1));
                this.checkView.setOnClickListener(null);
                this.selectionCountBackgroundView.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.photopicker.adapter.ImagePickAdapter.ImageViewHolder.2
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        SelectionContext.getInstance().removeFromSelection(data);
                        ImagePickAdapter.this.handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.adapter.ImagePickAdapter.ImageViewHolder.2.1
                            @Override // java.lang.Runnable
                            public void run() {
                                ImagePickAdapter.this.updateViews();
                            }
                        });
                    }
                });
                return;
            }
            this.checkView.setVisibility(8);
            this.selectionView.setVisibility(8);
            this.selectionCountBackgroundView.setVisibility(8);
            this.selectionCountView.setVisibility(8);
        }

        @Override // com.vkontakte.android.photopicker.core.ViewHolder
        public void clear() {
        }

        public void redrawList() {
            ImagePickAdapter.this.updateViews();
        }

        public AdapterView.OnItemClickListener getOnItemClickListener() {
            return ImagePickAdapter.this.gridView.getOnItemClickListener();
        }
    }
}
