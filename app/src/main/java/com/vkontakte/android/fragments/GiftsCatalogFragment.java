package com.vkontakte.android.fragments;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.KeyEvent;
import android.support.v4.view.MotionEventCompat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import com.vkontakte.android.Global;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.CatalogedGift;
import com.vkontakte.android.api.gifts.GiftsGetCatalog;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import com.vkontakte.android.fragments.GiftSendFragment;
import com.vkontakte.android.ui.imageloader.ViewImageLoader;
import com.vkontakte.android.ui.twowaysgridview.TwoWayAbsListView;
import com.vkontakte.android.ui.twowaysgridview.TwoWayAdapterView;
import com.vkontakte.android.ui.twowaysgridview.TwoWayGridView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class GiftsCatalogFragment extends BaseListFragment<GiftsGetCatalog.GiftCategory> {
    private static final int GRID_ITEM_COUNT_LANDSCAPE = 1;
    private static final int GRID_ITEM_COUNT_PORTAIT = 2;
    private GiftsCatalogAdapter mAdapter;
    private UserProfile mTo;
    private static final int GRID_ITEM_SIZE = Global.scale(98.0f);
    private static final int LIST_PADDING = Global.scale(12.0f);
    private static final int GRID_SPACING = Global.scale(9.0f);
    private ViewImageLoader imgLoader = new ViewImageLoader();
    private BroadcastReceiver mGiftsReceiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.GiftsCatalogFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            CatalogedGift catalogedGift;
            CatalogedGift gift = (CatalogedGift) intent.getParcelableExtra(GiftSendFragment.Extra.Gift);
            int[] user_ids = intent.getIntArrayExtra("user_ids");
            if (GiftsCatalogFragment.this.data != null) {
                for (GiftsGetCatalog.GiftCategory category : GiftsCatalogFragment.this.data) {
                    if (category.cache != null && (catalogedGift = category.cache.get(Integer.valueOf(gift.gift.id))) != null) {
                        boolean notifyAdapter = false;
                        if (catalogedGift.isStickerPack() && Arrays.binarySearch(user_ids, GiftsCatalogFragment.this.mTo.uid) != -1) {
                            catalogedGift.disabled = true;
                            notifyAdapter = true;
                        }
                        if (catalogedGift.gifts_left != null) {
                            catalogedGift.gifts_left = Integer.valueOf(catalogedGift.gifts_left.intValue() - user_ids.length);
                            if (catalogedGift.isLimitExpired()) {
                                category.items.remove(catalogedGift);
                            }
                            notifyAdapter = true;
                        }
                        if (notifyAdapter && category.getTag() != null) {
                            ((BaseAdapter) category.getTag()).notifyDataSetChanged();
                            return;
                        }
                        return;
                    }
                }
            }
        }
    };

    public static final class Extra {
        public static final String User = "user";
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mTo = (UserProfile) getArguments().getParcelable("user");
        setRefreshEnabled(false);
        getActivity().registerReceiver(this.mGiftsReceiver, new IntentFilter(GiftSendFragment.ACTION_GIFT_SENT));
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        getActivity().unregisterReceiver(this.mGiftsReceiver);
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected void setListViewAppearance(ListView l) {
        super.setListViewAppearance(l);
        l.setScrollBarStyle(33554432);
        l.setClipToPadding(false);
        l.setClipChildren(false);
        l.setDivider(null);
        l.setDividerHeight(0);
        l.setBackgroundColor(-1512981);
        l.setPadding(0, Global.scale(1.0f), 0, 0);
    }

    @Override // com.vkontakte.android.fragments.VKFragment, android.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setTitle(R.string.select_gift);
    }

    @Override // com.vkontakte.android.fragments.ContainerFragment, android.app.DialogFragment, android.app.Fragment
    public void onActivityCreated(Bundle state) {
        super.onActivityCreated(state);
        if (this.data == null || this.data.isEmpty()) {
            doLoadData();
        }
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment
    protected void doLoadData() {
        this.currentRequest = new GiftsGetCatalog(getActivity(), this.mTo.uid).setCallback(new Callback<ArrayList<GiftsGetCatalog.GiftCategory>>() { // from class: com.vkontakte.android.fragments.GiftsCatalogFragment.2
            @Override // com.vkontakte.android.api.Callback
            public void success(ArrayList<GiftsGetCatalog.GiftCategory> result) {
                GiftsCatalogFragment.this.onDataLoaded(result);
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                GiftsCatalogFragment.this.onError(error.code, error.message);
            }
        }).exec(getActivity());
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        if (this.mAdapter == null) {
            this.mAdapter = new GiftsCatalogAdapter();
        }
        return this.mAdapter;
    }

    private class GiftsCatalogAdapter extends BaseAdapter {
        private Map<Integer, Parcelable> mGridStates;
        private TwoWayAbsListView.OnScrollListener mScrollListener;

        private GiftsCatalogAdapter() {
            this.mGridStates = new HashMap();
            this.mScrollListener = new TwoWayAbsListView.OnScrollListener() { // from class: com.vkontakte.android.fragments.GiftsCatalogFragment.GiftsCatalogAdapter.1
                @Override // com.vkontakte.android.ui.twowaysgridview.TwoWayAbsListView.OnScrollListener
                public void onScrollStateChanged(TwoWayAbsListView view, int scrollState) {
                    GiftsCatalogFragment.this.list.requestDisallowInterceptTouchEvent(scrollState != 0);
                }

                @Override // com.vkontakte.android.ui.twowaysgridview.TwoWayAbsListView.OnScrollListener
                public void onScroll(TwoWayAbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                }
            };
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getItemViewType(int position) {
            return position % 2;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getViewTypeCount() {
            return 2;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public boolean isEmpty() {
            return GiftsCatalogFragment.this.data == null || GiftsCatalogFragment.this.data.isEmpty();
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return GiftsCatalogFragment.this.data.size() * 2;
        }

        @Override // android.widget.Adapter
        public GiftsGetCatalog.GiftCategory getItem(int position) {
            return (GiftsGetCatalog.GiftCategory) GiftsCatalogFragment.this.data.get((position - (position % 2)) / 2);
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return position;
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean areAllItemsEnabled() {
            return false;
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean isEnabled(int position) {
            return false;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            switch (getItemViewType(position)) {
                case 0:
                    return getHeader(position, convertView, parent);
                case 1:
                    return getInternalGrid(position, convertView, parent);
                default:
                    return null;
            }
        }

        private View getHeader(int position, View convertView, ViewGroup parent) {
            return (convertView == null ? new HeaderHolder().inflate(parent) : (HeaderHolder) convertView.getTag()).setData(getItem(position));
        }

        private View getInternalGrid(int position, View convertView, ViewGroup parent) {
            TwoWayGridView gridView;
            if (convertView == null) {
                gridView = new TwoWayGridView(GiftsCatalogFragment.this.getActivity());
                gridView.setBackgroundResource(R.drawable.bg_panel_gifts);
                gridView.setHorizontalScrollBarEnabled(true);
                gridView.setVerticalScrollBarEnabled(true);
                gridView.setPadding(GiftsCatalogFragment.LIST_PADDING, gridView.getPaddingTop(), GiftsCatalogFragment.LIST_PADDING, gridView.getPaddingBottom());
                gridView.setHorizontalSpacing(GiftsCatalogFragment.GRID_SPACING);
                gridView.setVerticalSpacing(GiftsCatalogFragment.GRID_SPACING);
                gridView.setClipToPadding(false);
                gridView.setDrawSelectorOnTop(true);
                gridView.setSelector(R.drawable.highlight);
                gridView.setScrollDirectionPortrait(1);
                gridView.setScrollDirectionLandscape(1);
                gridView.setOnScrollListener(this.mScrollListener);
                int numRows = parent.getResources().getConfiguration().orientation == 2 ? 1 : 2;
                gridView.setLayoutParams(new AbsListView.LayoutParams(parent.getWidth(), (GiftsCatalogFragment.GRID_ITEM_SIZE * numRows) + (GiftsCatalogFragment.GRID_SPACING * (numRows - 1)) + gridView.getPaddingBottom() + gridView.getPaddingTop()));
                gridView.setNumRows(numRows);
            } else {
                gridView = (TwoWayGridView) convertView;
                int width = parent.getWidth();
                if (convertView.getLayoutParams().width != width) {
                    int numRows2 = parent.getResources().getConfiguration().orientation == 2 ? 1 : 2;
                    gridView.setLayoutParams(new AbsListView.LayoutParams(width, (GiftsCatalogFragment.GRID_ITEM_SIZE * numRows2) + (GiftsCatalogFragment.GRID_SPACING * (numRows2 - 1)) + gridView.getPaddingBottom() + gridView.getPaddingTop()));
                    int oldPosition = gridView.getFirstVisiblePosition();
                    gridView.setNumRows(numRows2);
                    gridView.setSelection(oldPosition);
                }
            }
            GridAdapter prevAdapter = (GridAdapter) gridView.getAdapter();
            if (prevAdapter != null) {
                this.mGridStates.put(Integer.valueOf(prevAdapter.position), gridView.onSaveInstanceState());
            }
            GiftsGetCatalog.GiftCategory category = getItem(position);
            GridAdapter newAdapter = (GridAdapter) category.getTag();
            if (newAdapter == null) {
                newAdapter = new GridAdapter(category, position);
                category.setTag(newAdapter);
            }
            gridView.stopScroll();
            gridView.setAdapter((ListAdapter) newAdapter);
            gridView.setOnItemClickListener(newAdapter);
            Parcelable state = this.mGridStates.get(Integer.valueOf(position));
            if (state != null) {
                gridView.onRestoreInstanceState(state);
            }
            return gridView;
        }
    }

    private class GridAdapter extends BaseAdapter implements TwoWayAdapterView.OnItemClickListener {
        private final GiftsGetCatalog.GiftCategory mCategory;
        private final int position;

        private GridAdapter(GiftsGetCatalog.GiftCategory category, int itemPosition) {
            this.mCategory = category;
            this.position = itemPosition;
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return this.mCategory.items.size();
        }

        @Override // android.widget.Adapter
        public CatalogedGift getItem(int position) {
            return this.mCategory.items.get(position);
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return position;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            return (convertView == null ? new ItemHolder().inflate(GiftsCatalogFragment.this.getActivity()) : (ItemHolder) convertView.getTag()).setData(getItem(position));
        }

        @Override // com.vkontakte.android.ui.twowaysgridview.TwoWayAdapterView.OnItemClickListener
        public void onItemClick(TwoWayAdapterView<?> parent, View view, int position, long id) {
            CatalogedGift gift = getItem(position);
            if (!gift.disabled) {
                Bundle args = new Bundle();
                args.putParcelable(GiftSendFragment.Extra.Gift, gift);
                args.putParcelable(GiftSendFragment.Extra.To, GiftsCatalogFragment.this.mTo);
                Navigate.to("GiftSendFragment", args, GiftsCatalogFragment.this.getActivity());
                return;
            }
            Toast.makeText(GiftsCatalogFragment.this.getActivity(), gift.gift.stickers_product_id == null ? R.string.gift_disabled_error : R.string.gift_sticker_disabled_error, 0).show();
        }
    }

    private final class HeaderHolder {
        private GiftsGetCatalog.GiftCategory mData;
        private View.OnClickListener mListener;
        private View mRoot;
        private TextView mTitle;

        private HeaderHolder() {
            this.mListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.GiftsCatalogFragment.HeaderHolder.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    Bundle args = new Bundle();
                    args.putParcelable("data", HeaderHolder.this.mData);
                    args.putParcelable(GiftCategoryFragment.Extra.User, GiftsCatalogFragment.this.mTo);
                    Navigate.to("GiftCategoryFragment", args, GiftsCatalogFragment.this.getActivity());
                }
            };
        }

        public HeaderHolder inflate(ViewGroup parent) {
            this.mRoot = LayoutInflater.from(parent.getContext()).inflate(R.layout.gifts_section_header, parent, false);
            this.mTitle = (TextView) this.mRoot.findViewById(R.id.title);
            this.mRoot.findViewById(R.id.action).setOnClickListener(this.mListener);
            this.mRoot.setTag(this);
            return this;
        }

        public View setData(GiftsGetCatalog.GiftCategory data) {
            this.mData = data;
            this.mTitle.setText(data.title);
            return this.mRoot;
        }
    }

    private final class ItemHolder {
        private TextView mFree;
        private ImageView mImageView;
        private ViewGroup mRoot;

        private ItemHolder() {
        }

        public ItemHolder inflate(Context context) {
            this.mRoot = new FrameLayout(context);
            ViewGroup viewGroup = this.mRoot;
            ImageView imageView = new ImageView(context);
            this.mImageView = imageView;
            viewGroup.addView(imageView, new FrameLayout.LayoutParams(-1, -1));
            this.mFree = new TextView(context);
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-1, -2);
            params.gravity = 81;
            params.leftMargin = Global.scale(12.5f);
            params.rightMargin = params.leftMargin;
            this.mFree.setTextSize(1, 12.0f);
            this.mFree.setTypeface(null, 1);
            this.mFree.setTextColor(-12162932);
            this.mFree.setPadding(this.mFree.getPaddingLeft(), Global.scale(3.5f), this.mFree.getPaddingRight(), Global.scale(4.5f));
            this.mFree.setGravity(17);
            this.mFree.setBackgroundResource(R.drawable.gifts_catalog_free);
            this.mFree.setText(R.string.price_free);
            this.mRoot.addView(this.mFree, params);
            this.mRoot.setLayoutParams(new TwoWayAbsListView.LayoutParams(GiftsCatalogFragment.GRID_ITEM_SIZE, GiftsCatalogFragment.GRID_ITEM_SIZE));
            this.mRoot.setTag(this);
            return this;
        }

        public View setData(CatalogedGift item) {
            GiftsCatalogFragment.this.imgLoader.load(this.mImageView, (Drawable) null, item.gift.thumb_256);
            this.mImageView.setAlpha(item.disabled ? KeyEvent.KEYCODE_MEDIA_PAUSE : MotionEventCompat.ACTION_MASK);
            this.mFree.setVisibility((!item.isFree() || item.disabled) ? 8 : 0);
            return this.mRoot;
        }
    }
}
