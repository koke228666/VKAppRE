package com.vkontakte.android.photopicker.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.RelativeLayout;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import com.vkontakte.android.photopicker.R;
import com.vkontakte.android.photopicker.core.Dp;
import com.vkontakte.android.photopicker.core.ViewHolder;
import com.vkontakte.android.photopicker.model.AlbumEntry;
import com.vkontakte.android.photopicker.view.LocalImageView;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class AlbumPickSpinnerAdapter extends BaseAdapter implements SpinnerAdapter {
    private ArrayList<AlbumEntry> albumEntry;
    private Context context;

    public AlbumPickSpinnerAdapter(Context context, ArrayList<AlbumEntry> albumEntry) {
        this.context = context;
        this.albumEntry = albumEntry;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.albumEntry.size();
    }

    @Override // android.widget.Adapter
    public AlbumEntry getItem(int i) {
        return this.albumEntry.get(i);
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return 0L;
    }

    @Override // android.widget.BaseAdapter, android.widget.SpinnerAdapter
    public View getDropDownView(int i, View convertView, ViewGroup viewGroup) {
        Holder holder;
        if (convertView == null || convertView.getTag() == null) {
            holder = new Holder();
        } else {
            holder = (Holder) convertView.getTag();
        }
        return holder.getView(this.context, convertView, i, 0, this.albumEntry.get(i));
    }

    @Override // android.widget.Adapter
    public View getView(int i, View convertView, ViewGroup viewGroup) {
        Holder holder;
        if (convertView == null || convertView.getTag() == null) {
            holder = new Holder();
        } else {
            holder = (Holder) convertView.getTag();
        }
        return holder.getView(this.context, convertView, i, 1, this.albumEntry.get(i));
    }

    private class Holder extends ViewHolder<AlbumEntry> {
        private RelativeLayout main;
        private TextView photosCount;
        private LocalImageView thumbnailImageView;
        private TextView title;

        private Holder() {
        }

        @Override // com.vkontakte.android.photopicker.core.ViewHolder
        public View initialize(Context context, int viewType) {
            this.main = (RelativeLayout) LayoutInflater.from(context).inflate(R.layout.adapter_album_spinner, (ViewGroup) null);
            this.title = (TextView) this.main.findViewById(R.id.tv_title);
            this.photosCount = (TextView) this.main.findViewById(R.id.tv_photos_count);
            this.thumbnailImageView = (LocalImageView) this.main.findViewById(R.id.tiv_album_image);
            return this.main;
        }

        @Override // com.vkontakte.android.photopicker.core.ViewHolder
        public void update(Context context, int position, int viewType, AlbumEntry data) {
            if (data != null) {
                this.title.setText(data.getName());
                this.photosCount.setText(context.getResources().getQuantityString(R.plurals.photo_plural, data.getImagesCount(), Integer.valueOf(data.getImagesCount())));
                this.thumbnailImageView.setImage(data.getPreview(), false);
            }
            if (viewType == 0) {
                this.main.setPadding(Dp.toPx(10), Dp.toPx(10), Dp.toPx(10), Dp.toPx(10));
                this.title.setPadding(0, 0, 0, Dp.toPx(1));
                this.thumbnailImageView.setVisibility(0);
            } else if (viewType == 1) {
                this.main.setPadding(0, 0, Dp.toPx(10), 0);
                this.title.setPadding(0, 0, 0, 0);
                this.thumbnailImageView.setVisibility(8);
            }
        }

        @Override // com.vkontakte.android.photopicker.core.ViewHolder
        public void clear() {
        }
    }
}
