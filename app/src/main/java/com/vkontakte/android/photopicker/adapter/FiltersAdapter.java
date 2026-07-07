package com.vkontakte.android.photopicker.adapter;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.TextView;
import com.vkontakte.android.photopicker.R;
import com.vkontakte.android.photopicker.core.Dp;
import com.vkontakte.android.photopicker.core.ViewHolder;
import com.vkontakte.android.photopicker.imageeditor.Filter;
import com.vkontakte.android.photopicker.imageeditor.ImageProcessor;

/* JADX INFO: loaded from: classes.dex */
public class FiltersAdapter extends BaseAdapter {
    private Context context;
    private int currentFilter = 0;
    private static final int IMAGE_SIZE = Dp.toPx(75);
    private static final int TEXT_HEIGHT = Dp.toPx(30);
    private static final int SIDE_MARGIN = Dp.toPx(3);
    private static final int DP = Dp.toPx(1);

    public static int getItemWidth() {
        return IMAGE_SIZE + (SIDE_MARGIN * 2);
    }

    public static int getSideMargin() {
        return SIDE_MARGIN;
    }

    public FiltersAdapter(Context context) {
        this.context = context;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return ImageProcessor.filters.length;
    }

    @Override // android.widget.Adapter
    public Filter getItem(int i) {
        return ImageProcessor.filters[i];
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    @Override // android.widget.Adapter
    public View getView(int i, View convertView, ViewGroup viewGroup) {
        Holder holder;
        if (convertView == null || convertView.getTag() == null) {
            holder = new Holder();
        } else {
            holder = (Holder) convertView.getTag();
        }
        return holder.getView(this.context, convertView, i, 0, getItem(i));
    }

    public int getCurrentFilter() {
        return this.currentFilter;
    }

    public void setCurrentFilter(int currentFilter) {
        this.currentFilter = currentFilter;
    }

    private class Holder extends ViewHolder<Filter> {
        private View border;
        private FrameLayout container;
        private View filterImage;
        private TextView filterName;
        private View selectedBorder;

        private Holder() {
        }

        @Override // com.vkontakte.android.photopicker.core.ViewHolder
        public View initialize(Context context, int viewType) {
            this.container = new FrameLayout(context);
            this.container.setPadding(FiltersAdapter.SIDE_MARGIN, FiltersAdapter.SIDE_MARGIN, FiltersAdapter.SIDE_MARGIN, FiltersAdapter.SIDE_MARGIN);
            this.filterImage = new View(context);
            FrameLayout.LayoutParams filterImageLP = new FrameLayout.LayoutParams(FiltersAdapter.IMAGE_SIZE, FiltersAdapter.IMAGE_SIZE);
            filterImageLP.gravity = 49;
            filterImageLP.topMargin = FiltersAdapter.DP;
            this.container.addView(this.filterImage, filterImageLP);
            this.border = new View(context);
            FrameLayout.LayoutParams borderLP = new FrameLayout.LayoutParams(FiltersAdapter.IMAGE_SIZE + (FiltersAdapter.DP * 2), FiltersAdapter.IMAGE_SIZE + (FiltersAdapter.DP * 2));
            borderLP.gravity = 49;
            this.border.setBackgroundResource(R.drawable.white_border_2dp);
            this.container.addView(this.border, borderLP);
            this.selectedBorder = new View(context);
            FrameLayout.LayoutParams selectedBorderLP = new FrameLayout.LayoutParams(FiltersAdapter.IMAGE_SIZE + (FiltersAdapter.DP * 2), FiltersAdapter.IMAGE_SIZE + (FiltersAdapter.DP * 2));
            selectedBorderLP.gravity = 49;
            this.selectedBorder.setBackgroundResource(R.drawable.selected_border_2dp);
            this.container.addView(this.selectedBorder, selectedBorderLP);
            this.selectedBorder.setDuplicateParentStateEnabled(true);
            this.filterName = new TextView(context);
            this.filterName.setTextColor(-1);
            this.filterName.setTextSize(14.0f);
            this.filterName.setGravity(17);
            FrameLayout.LayoutParams filterNameLP = new FrameLayout.LayoutParams(FiltersAdapter.IMAGE_SIZE, FiltersAdapter.TEXT_HEIGHT);
            filterNameLP.gravity = 80;
            this.container.addView(this.filterName, filterNameLP);
            return this.container;
        }

        @Override // com.vkontakte.android.photopicker.core.ViewHolder
        public void update(Context context, int position, int viewType, Filter data) {
            this.filterImage.setBackgroundResource(data.previewResId);
            this.filterName.setText(data.filterName);
            if (position == 0) {
                this.container.setPadding(FiltersAdapter.SIDE_MARGIN * 2, FiltersAdapter.SIDE_MARGIN, FiltersAdapter.SIDE_MARGIN, FiltersAdapter.SIDE_MARGIN);
            } else if (position == ImageProcessor.filters.length - 1) {
                this.container.setPadding(FiltersAdapter.SIDE_MARGIN, FiltersAdapter.SIDE_MARGIN, FiltersAdapter.SIDE_MARGIN * 2, FiltersAdapter.SIDE_MARGIN);
            } else {
                this.container.setPadding(FiltersAdapter.SIDE_MARGIN, FiltersAdapter.SIDE_MARGIN, FiltersAdapter.SIDE_MARGIN, FiltersAdapter.SIDE_MARGIN);
            }
            if (FiltersAdapter.this.currentFilter == position) {
                this.filterName.setTypeface(null, 1);
                this.filterName.setAlpha(1.0f);
                this.border.setVisibility(0);
            } else {
                this.filterName.setTypeface(null, 0);
                this.filterName.setAlpha(0.55f);
                this.border.setVisibility(4);
            }
        }

        @Override // com.vkontakte.android.photopicker.core.ViewHolder
        public void clear() {
        }
    }
}
