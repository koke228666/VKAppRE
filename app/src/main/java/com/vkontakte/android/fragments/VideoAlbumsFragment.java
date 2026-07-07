package com.vkontakte.android.fragments;

import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.vkontakte.android.Global;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.api.SimpleListCallback;
import com.vkontakte.android.api.VideoAlbum;
import com.vkontakte.android.api.video.VideoGetAlbums;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import com.vkontakte.android.ui.MultiColumnListView;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;

/* JADX INFO: loaded from: classes.dex */
public class VideoAlbumsFragment extends PreloadingListFragment<VideoAlbum> {
    private static final int SELECT_RESULT = 102;
    private VideoAdapter adapter;
    private int itemHeight;
    private int numColumns;

    public VideoAlbumsFragment() {
        super(50);
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        new VideoGetAlbums(getArguments().getInt("owner_id", 0), offset, count).setCallback(new SimpleListCallback(this)).exec(getActivity());
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        if (this.adapter == null) {
            this.adapter = new VideoAdapter();
        }
        return this.adapter;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListImageLoaderAdapter getImageLoaderAdapter() {
        return new VideoImagesAdapter();
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    public ListView createListView() {
        return new MultiColumnListView(getActivity());
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected void setListViewAppearance(ListView list) {
        list.setDividerHeight(0);
        list.setSelector(R.drawable.highlight_post);
        list.setDrawSelectorOnTop(true);
    }

    @Override // android.app.Fragment, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration cfg) {
        super.onConfigurationChanged(cfg);
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment, android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle state) {
        View v = super.onCreateView(inflater, parent, state);
        v.setBackgroundColor(getResources().getColor(R.color.cards_bg));
        ((MultiColumnListView) this.list).setOnResizeListener(new MultiColumnListView.OnResizeListener() { // from class: com.vkontakte.android.fragments.VideoAlbumsFragment.1
            @Override // com.vkontakte.android.ui.MultiColumnListView.OnResizeListener
            public void onResize(int w, int h) {
                VideoAlbumsFragment.this.updateSizes(w);
            }
        });
        return v;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSizes(int sw) {
        float maxW = Global.scale(350.0f);
        int colCount = Math.max(Math.round(sw / maxW), 1);
        ((MultiColumnListView) this.list).setColumnCount(colCount);
        this.itemHeight = Math.round(((sw / colCount) - Global.scale(4.0f)) / 1.5f);
        this.numColumns = colCount;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        VideoAlbum va = (VideoAlbum) this.data.get(position);
        Bundle args = new Bundle();
        args.putInt("album_id", va.id);
        args.putString("title", va.title);
        args.putInt(GiftCategoryFragment.Extra.User, va.ownerID);
        if (getArguments() != null && getArguments().getBoolean("select")) {
            args.putBoolean("select", true);
            startActivityForResult(Navigate.intent("OwnerVideoListFragment", args, getActivity()), 102);
        } else {
            Navigate.to("OwnerVideoListFragment", args, getActivity());
        }
    }

    @Override // android.app.Fragment
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == 102 && resultCode == -1) {
            getActivity().setResult(-1, data);
            getActivity().finish();
        }
    }

    private class VideoAdapter extends BaseAdapter {
        private VideoAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return VideoAlbumsFragment.this.data.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int arg0) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int pos) {
            VideoAlbum vf = (VideoAlbum) VideoAlbumsFragment.this.data.get(pos);
            return (((long) vf.ownerID) << 32) | ((long) vf.id);
        }

        @Override // android.widget.Adapter
        public View getView(int pos, View conv, ViewGroup group) {
            if (conv == null) {
                conv = View.inflate(VideoAlbumsFragment.this.getActivity(), R.layout.video_list_item, null);
            }
            conv.setLayoutParams(new AbsListView.LayoutParams(-1, VideoAlbumsFragment.this.itemHeight));
            VideoAlbum v = (VideoAlbum) VideoAlbumsFragment.this.data.get(pos);
            ((TextView) conv.findViewById(R.id.album_title)).setText(v.title);
            ((TextView) conv.findViewById(R.id.album_qty)).setText(VideoAlbumsFragment.this.getString(R.string.video_album_time_updated, new Object[]{TimeUtils.langDateDay(v.lastUpdated)}));
            ((TextView) conv.findViewById(R.id.album_qty)).setLines(1);
            ((TextView) conv.findViewById(R.id.video_duration)).setText(VideoAlbumsFragment.this.getResources().getQuantityString(R.plurals.album_video_count, v.count, Integer.valueOf(v.count)));
            if (VideoAlbumsFragment.this.imgLoader.isAlreadyLoaded(v.photoBig)) {
                ((ImageView) conv.findViewById(R.id.album_thumb)).setImageBitmap(VideoAlbumsFragment.this.imgLoader.get(v.photoBig));
            } else {
                ((ImageView) conv.findViewById(R.id.album_thumb)).setImageDrawable(new ColorDrawable(-855310));
            }
            conv.findViewById(R.id.album_actions).setTag(Integer.valueOf(pos));
            conv.findViewById(R.id.album_actions).setVisibility(8);
            return conv;
        }
    }

    private class VideoImagesAdapter implements ListImageLoaderAdapter {
        private VideoImagesAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return VideoAlbumsFragment.this.data.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return 1;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            return ((VideoAlbum) VideoAlbumsFragment.this.data.get(item)).photoBig;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            View v;
            if (VideoAlbumsFragment.this.getActivity() != null && VideoAlbumsFragment.this.list != null && item >= VideoAlbumsFragment.this.list.getFirstVisiblePosition() && item <= VideoAlbumsFragment.this.list.getLastVisiblePosition() && VideoAlbumsFragment.this.list != null && (v = ((MultiColumnListView) VideoAlbumsFragment.this.list).getItemView(item)) != null && v.findViewById(R.id.album_thumb) != null) {
                ((ImageView) v.findViewById(R.id.album_thumb)).setImageBitmap(bitmap);
            }
        }
    }
}
