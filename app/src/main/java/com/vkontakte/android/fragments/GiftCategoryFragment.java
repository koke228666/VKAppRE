package com.vkontakte.android.fragments;

import android.R;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.view.KeyEvent;
import android.support.v4.view.MotionEventCompat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.TextView;
import android.widget.Toast;
import com.vkontakte.android.Global;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.CatalogedGift;
import com.vkontakte.android.api.Gift;
import com.vkontakte.android.api.gifts.GiftsGetCatalog;
import com.vkontakte.android.fragments.GiftSendFragment;
import com.vkontakte.android.ui.SquareImageView;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper;
import java.util.Arrays;

/* JADX INFO: loaded from: classes.dex */
public class GiftCategoryFragment extends VKFragment {
    private ListImageLoaderWrapper imgLoader;
    private GiftsAdapter mAdapter;
    private GiftsGetCatalog.GiftCategory mData;
    private BroadcastReceiver mGiftsReceiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.GiftCategoryFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            CatalogedGift catalogedGift;
            CatalogedGift gift = (CatalogedGift) intent.getParcelableExtra(GiftSendFragment.Extra.Gift);
            int[] user_ids = intent.getIntArrayExtra("user_ids");
            if (GiftCategoryFragment.this.mData.cache != null && (catalogedGift = GiftCategoryFragment.this.mData.cache.get(Integer.valueOf(gift.gift.id))) != null) {
                boolean notifyAdapter = false;
                if (catalogedGift.gift.stickers_product_id != null && Arrays.binarySearch(user_ids, GiftCategoryFragment.this.mTo.uid) != -1) {
                    catalogedGift.disabled = true;
                    notifyAdapter = true;
                }
                if (catalogedGift.gifts_left != null) {
                    catalogedGift.gifts_left = Integer.valueOf(catalogedGift.gifts_left.intValue() - user_ids.length);
                    if (catalogedGift.isLimitExpired()) {
                        GiftCategoryFragment.this.mData.items.remove(catalogedGift);
                    }
                    notifyAdapter = true;
                }
                if (notifyAdapter && GiftCategoryFragment.this.mAdapter != null) {
                    GiftCategoryFragment.this.mAdapter.notifyDataSetChanged();
                }
            }
        }
    };
    private int mItemWidth;
    private GridView mList;
    private UserProfile mTo;

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mTo = (UserProfile) getArguments().getParcelable(Extra.User);
        this.mData = (GiftsGetCatalog.GiftCategory) getArguments().getParcelable("data");
        getActivity().registerReceiver(this.mGiftsReceiver, new IntentFilter(GiftSendFragment.ACTION_GIFT_SENT));
    }

    @Override // com.vkontakte.android.fragments.VKFragment, android.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setTitle(this.mData.title);
    }

    @Override // android.app.Fragment
    @Nullable
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.mList = new GridView(getActivity());
        this.mList.setId(R.id.list);
        this.mList.setDrawSelectorOnTop(true);
        this.mList.setBackgroundColor(-1);
        this.mList.setHorizontalSpacing(Global.scale(1.0f));
        this.mList.setVerticalSpacing(Global.scale(1.0f));
        int padding = Global.scale(5.0f);
        this.mList.setPadding(padding, padding, padding, padding);
        this.mList.setClipToPadding(false);
        this.mList.setScrollBarStyle(33554432);
        this.mAdapter = new GiftsAdapter();
        this.mList.setAdapter((ListAdapter) this.mAdapter);
        this.mList.setOnItemClickListener(this.mAdapter);
        this.imgLoader = new ListImageLoaderWrapper(new GiftsImageAdapter(), this.mList, (ListImageLoaderWrapper.Listener) null);
        updateGrid(getResources().getConfiguration());
        return this.mList;
    }

    @Override // android.app.Fragment, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        updateGrid(newConfig);
    }

    private void updateGrid(Configuration newConfig) {
        if (this.mList != null) {
            int start = this.mList.getFirstVisiblePosition();
            int numColums = newConfig.orientation == 2 ? 7 : 4;
            this.mList.setNumColumns(numColums);
            this.mItemWidth = (((Global.scale(newConfig.screenWidthDp) - this.mList.getPaddingLeft()) - this.mList.getPaddingRight()) - ((numColums - 1) * Global.scale(1.0f))) / numColums;
            this.mItemWidth -= Global.scale(8.0f);
            this.mList.setSelection(start);
            this.mAdapter.notifyDataSetChanged();
        }
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onDestroyView() {
        super.onDestroyView();
        this.mList = null;
        this.imgLoader.deactivate();
        this.imgLoader = null;
        this.mAdapter = null;
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        getActivity().unregisterReceiver(this.mGiftsReceiver);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getGiftImage(int position) {
        Gift gift = this.mData.items.get(position).gift;
        return this.mItemWidth < 48 ? gift.thumb_48 : this.mItemWidth < 96 ? gift.thumb_96 : gift.thumb_256;
    }

    private class GiftsAdapter extends BaseAdapter implements AdapterView.OnItemClickListener {
        private GiftsAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            if (GiftCategoryFragment.this.mData == null || GiftCategoryFragment.this.mData.items == null) {
                return 0;
            }
            return GiftCategoryFragment.this.mData.items.size();
        }

        @Override // android.widget.Adapter
        public CatalogedGift getItem(int position) {
            return GiftCategoryFragment.this.mData.items.get(position);
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return getItem(position).gift.id;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            return (convertView == null ? new ItemHolder().inflate(GiftCategoryFragment.this.getActivity()) : (ItemHolder) convertView.getTag()).setData(getItem(position), GiftCategoryFragment.this.getGiftImage(position));
        }

        @Override // android.widget.AdapterView.OnItemClickListener
        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
            CatalogedGift gift = getItem(position);
            if (!gift.disabled) {
                Bundle args = new Bundle();
                args.putParcelable(GiftSendFragment.Extra.Gift, gift);
                args.putParcelable(GiftSendFragment.Extra.To, GiftCategoryFragment.this.mTo);
                Navigate.to("GiftSendFragment", args, GiftCategoryFragment.this.getActivity());
                return;
            }
            Toast.makeText(GiftCategoryFragment.this.getActivity(), gift.gift.stickers_product_id == null ? com.vkontakte.android.R.string.gift_disabled_error : com.vkontakte.android.R.string.gift_sticker_disabled_error, 0).show();
        }
    }

    private class GiftsImageAdapter implements ListImageLoaderAdapter {
        private GiftsImageAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return GiftCategoryFragment.this.mAdapter.getCount();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return 1;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            return GiftCategoryFragment.this.getGiftImage(item);
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            View v;
            AdapterView list = GiftCategoryFragment.this.mList;
            if (list != null && bitmap != null && GiftCategoryFragment.this.getActivity() != null && item >= list.getFirstVisiblePosition() && item <= list.getLastVisiblePosition() && (v = list.getChildAt(item - list.getFirstVisiblePosition())) != null) {
                View v2 = ((ViewGroup) v).getChildAt(0);
                if ((v2 instanceof ImageView) && image == 0) {
                    ((ImageView) v2).setImageBitmap(bitmap);
                    v2.setBackgroundDrawable(null);
                }
            }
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
            SquareImageView squareImageView = new SquareImageView(context);
            this.mImageView = squareImageView;
            viewGroup.addView(squareImageView, new FrameLayout.LayoutParams(-1, -1));
            int padding = Global.scale(4.0f);
            this.mImageView.setPadding(padding, padding, padding, padding);
            this.mFree = new TextView(context);
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-1, -2);
            params.gravity = 81;
            params.leftMargin = Global.scale(8.5f);
            params.rightMargin = params.leftMargin;
            this.mFree.setTextSize(1, 13.0f);
            this.mFree.setTypeface(null, 1);
            this.mFree.setPadding(this.mFree.getPaddingLeft(), Global.scale(4.0f), this.mFree.getPaddingRight(), Global.scale(5.0f));
            this.mFree.setTextColor(-12162932);
            this.mFree.setGravity(17);
            this.mFree.setBackgroundResource(com.vkontakte.android.R.drawable.gifts_catalog_free);
            this.mFree.setText(com.vkontakte.android.R.string.price_free);
            this.mRoot.addView(this.mFree, params);
            this.mRoot.setTag(this);
            return this;
        }

        public View setData(CatalogedGift item, String url) {
            if (GiftCategoryFragment.this.imgLoader.isAlreadyLoaded(url)) {
                this.mImageView.setImageBitmap(GiftCategoryFragment.this.imgLoader.get(url));
                this.mImageView.setBackgroundDrawable(null);
            } else {
                this.mImageView.setImageDrawable(null);
                this.mImageView.setBackgroundResource(com.vkontakte.android.R.drawable.gift_placeholder);
            }
            this.mImageView.setAlpha(item.disabled ? KeyEvent.KEYCODE_MEDIA_PAUSE : MotionEventCompat.ACTION_MASK);
            this.mFree.setVisibility((!item.isFree() || item.disabled) ? 8 : 0);
            return this.mRoot;
        }
    }

    static final public class Extra {
        protected static final String Data = "data";
        public static final String User = "uid";

        Extra() {
        }
    }
}
