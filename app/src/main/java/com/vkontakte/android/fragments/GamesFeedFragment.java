package com.vkontakte.android.fragments;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import com.vkontakte.android.Global;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.apps.AppsGetActivity;
import com.vkontakte.android.data.GameFeedEntry;
import com.vkontakte.android.data.Games;
import com.vkontakte.android.data.VKFromList;
import com.vkontakte.android.ui.holder.GameFeedHolder;
import com.vkontakte.android.ui.holder.ListHolder;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;

/* JADX INFO: loaded from: classes.dex */
public class GamesFeedFragment extends PreloadingListFragment<GameFeedEntry> {
    private FeedAdapter adapter;
    private String from;
    private View.OnClickListener profileClickListener;

    public GamesFeedFragment() {
        super(30);
        this.profileClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.GamesFeedFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                int uid = ((Integer) v.getTag()).intValue();
                Bundle args = new Bundle();
                args.putInt("id", uid);
                Navigate.to("ProfileFragment", args, GamesFeedFragment.this.getActivity());
            }
        };
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        setTitle(R.string.games_feed);
        loadData();
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        this.currentRequest = new AppsGetActivity(offset == 0 ? "" : this.from, count).setCallback(new SimpleCallback<VKFromList<GameFeedEntry>>(this) { // from class: com.vkontakte.android.fragments.GamesFeedFragment.2
            @Override // com.vkontakte.android.api.Callback
            public void success(VKFromList<GameFeedEntry> feed) {
                GamesFeedFragment.this.from = feed.from();
                GamesFeedFragment.this.onDataLoaded(feed, feed.from() != null && feed.from().length() > 0);
            }
        }).exec(getActivity());
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        if (this.adapter == null) {
            this.adapter = new FeedAdapter();
        }
        return this.adapter;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListImageLoaderAdapter getImageLoaderAdapter() {
        return new FeedImagesAdapter();
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment, android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle state) {
        View v = super.onCreateView(inflater, parent, state);
        v.setBackgroundColor(getResources().getColor(R.color.cards_bg));
        this.list.setDividerHeight(0);
        this.list.setSelector(new ColorDrawable(0));
        this.list.setPadding(0, 0, 0, Global.scale(10.0f));
        this.list.setClipToPadding(false);
        return v;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        Games.open(((GameFeedEntry) this.data.get(position)).app.packageName, null, getActivity(), ((GameFeedEntry) this.data.get(position)).app.id, getArguments().getString("source"), "activity_full");
    }

    private class FeedAdapter extends BaseAdapter {
        private FeedAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return GamesFeedFragment.this.data.size();
        }

        @Override // android.widget.Adapter
        public GameFeedEntry getItem(int position) {
            return (GameFeedEntry) GamesFeedFragment.this.data.get(position);
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return 0L;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            ListHolder<GameFeedEntry> listHolderInflate2;
            if (convertView == null) {
                listHolderInflate2 = new GameFeedHolder(GamesFeedFragment.this.getActivity(), GamesFeedFragment.this.imgLoader, GamesFeedFragment.this.profileClickListener).inflate();
            } else {
                listHolderInflate2 = (GameFeedHolder) convertView.getTag();
            }
            View convertView2 = listHolderInflate2.setData(getItem(position));
            if (position == 0) {
                convertView2.setBackgroundResource(R.drawable.bg_post_comments_top);
            } else if (position == GamesFeedFragment.this.data.size() - 1) {
                convertView2.setBackgroundResource(R.drawable.bg_post_comments_btm);
            } else {
                convertView2.setBackgroundResource(R.drawable.bg_post_comments_mid);
            }
            return convertView2;
        }
    }

    private class FeedImagesAdapter implements ListImageLoaderAdapter {
        private FeedImagesAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return GamesFeedFragment.this.data.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return 2;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            switch (image) {
                case 0:
                    return ((GameFeedEntry) GamesFeedFragment.this.data.get(item)).user.photo;
                case 1:
                    return ((GameFeedEntry) GamesFeedFragment.this.data.get(item)).app.icons[4];
                default:
                    return null;
            }
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bmp) {
            View v;
            if (GamesFeedFragment.this.getActivity() != null && item >= GamesFeedFragment.this.list.getFirstVisiblePosition() && item <= GamesFeedFragment.this.list.getLastVisiblePosition() && (v = GamesFeedFragment.this.list.getChildAt(item - GamesFeedFragment.this.list.getFirstVisiblePosition())) != null) {
                switch (image) {
                    case 0:
                        ((ImageView) v.findViewById(R.id.nc_user_photo)).setImageBitmap(bmp);
                        break;
                    case 1:
                        ((ImageView) v.findViewById(R.id.nc_post_photo)).setImageBitmap(bmp);
                        break;
                }
            }
        }
    }
}
