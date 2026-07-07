package com.vkontakte.android.fragments;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import com.vkontakte.android.Global;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.GiftItem;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.SimpleListCallback;
import com.vkontakte.android.api.gifts.GiftsDelete;
import com.vkontakte.android.api.gifts.GiftsGet;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;

/* JADX INFO: loaded from: classes.dex */
public class ProfileGiftsFragment extends PreloadingListFragment<GiftItem> {
    private GiftsAdapter mAdapter;
    private GiftsImageAdapter mImageAdapter;
    private Drawable mLoadingPlaceholder;

    @Nullable
    private UserProfile mProfile;
    private int mUserId;

    public static final class Extra {
        public static final String Title = "title";
        public static final String User = "user";
    }

    public ProfileGiftsFragment() {
        super(25);
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mProfile = (UserProfile) getArguments().getParcelable("user");
        this.mUserId = this.mProfile == null ? Global.uid : this.mProfile.uid;
        this.mLoadingPlaceholder = getResources().getDrawable(R.drawable.gift_placeholder);
    }

    @Override // com.vkontakte.android.fragments.VKFragment, android.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setTitle(this.mUserId == Global.uid ? getString(R.string.gifts_my) : getArguments().getString("title"));
        setRefreshEnabled(false);
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    public void setListViewAppearance(ListView l) {
        super.setListViewAppearance(l);
        this.list.setBackgroundColor(-1841946);
        this.list.setDrawSelectorOnTop(true);
        this.list.setSelector(R.drawable.highlight_post);
        this.list.setScrollBarStyle(33554432);
        this.list.setFooterDividersEnabled(false);
    }

    @Override // com.vkontakte.android.fragments.ContainerFragment, android.app.DialogFragment, android.app.Fragment
    public void onActivityCreated(Bundle state) {
        super.onActivityCreated(state);
        if (this.data == null || this.data.isEmpty()) {
            loadData();
        }
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        this.currentRequest = new GiftsGet(this.mUserId, offset, count).setCallback(new SimpleListCallback(this)).exec(getActivity());
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment, com.vkontakte.android.fragments.BaseListFragment
    protected void beforeSetAdapter() {
        if (this.list.getHeaderViewsCount() == 0 && this.mUserId != Global.uid) {
            this.list.addHeaderView(LayoutInflater.from(getActivity()).inflate(R.layout.list_item_gift_send, (ViewGroup) this.list, false), null, true);
        }
        super.beforeSetAdapter();
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        if (this.mAdapter == null) {
            this.mAdapter = new GiftsAdapter();
        }
        return this.mAdapter;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListImageLoaderAdapter getImageLoaderAdapter() {
        if (this.mImageAdapter == null) {
            this.mImageAdapter = new GiftsImageAdapter();
        }
        return this.mImageAdapter;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showGiftDeleteDialog(final GiftItem giftItem) {
        new AlertDialog.Builder(getActivity()).setTitle(R.string.confirm).setMessage(R.string.gift_delete_confirm).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileGiftsFragment.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                new GiftsDelete(giftItem).setCallback(new SimpleCallback<Boolean>() { // from class: com.vkontakte.android.fragments.ProfileGiftsFragment.1.1
                    @Override // com.vkontakte.android.api.Callback
                    public void success(Boolean result) {
                        if (result.booleanValue()) {
                            ProfileGiftsFragment.this.data.remove(giftItem);
                            ProfileGiftsFragment.this.updateList();
                            Toast.makeText(ProfileGiftsFragment.this.getActivity(), R.string.gift_deleted_successfully, 0).show();
                        }
                    }
                }).wrapProgress(ProfileGiftsFragment.this.getActivity()).exec(ProfileGiftsFragment.this.getActivity());
            }
        }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openGiftsProfile(GiftItem giftItem) {
        Bundle args = new Bundle();
        args.putParcelable("user", giftItem.from);
        args.putString("title", getString(R.string.gifts_of_placeholder, new Object[]{giftItem.from.first_name_gen}));
        Navigate.to("ProfileGiftsFragment", args, getActivity());
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        if (this.mUserId != Global.uid) {
            if (position == 0) {
                Bundle args = new Bundle();
                args.putParcelable("user", this.mProfile);
                Navigate.to("GiftsCatalogFragment", args, getActivity());
                return;
            }
            position--;
        }
        if (this.data != null) {
            Bundle args2 = new Bundle();
            args2.putInt("id", ((GiftItem) this.data.get(position)).from_id);
            Navigate.to("ProfileFragment", args2, getActivity());
        }
    }

    private final class ItemHolder {
        private View action;
        private TextView actionValue;
        private ImageView avatar;
        private View convertView;
        private TextView date;
        private ImageView gift;
        private GiftItem lastData;
        private View.OnClickListener mActionListener;
        private PopupMenu.OnMenuItemClickListener mMenuListener;
        private View options;
        private TextView subtitle;
        private TextView title;
        private TextView username;

        private ItemHolder() {
            this.mActionListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileGiftsFragment.ItemHolder.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    switch (v.getId()) {
                        case R.id.action /* 2131231015 */:
                            if (ItemHolder.this.lastData != null && ItemHolder.this.lastData.from != null && ProfileGiftsFragment.this.mUserId == Global.uid) {
                                Bundle args = new Bundle();
                                args.putParcelable("user", ItemHolder.this.lastData.from);
                                Navigate.to("GiftsCatalogFragment", args, ProfileGiftsFragment.this.getActivity());
                                break;
                            }
                            break;
                        case R.id.options /* 2131231085 */:
                            if (ItemHolder.this.lastData != null) {
                                PopupMenu menu = new PopupMenu(ProfileGiftsFragment.this.getActivity(), v);
                                if (ItemHolder.this.lastData.from != null && ItemHolder.this.lastData.from.can_see_gifts) {
                                    menu.getMenu().add(0, R.string.gifts_of_placeholder, 0, ProfileGiftsFragment.this.getString(R.string.gifts_of_placeholder, new Object[]{ItemHolder.this.lastData.from.first_name_gen}));
                                }
                                if (ProfileGiftsFragment.this.mUserId == Global.uid) {
                                    menu.getMenu().add(0, R.string.delete, 0, R.string.delete);
                                }
                                menu.setOnMenuItemClickListener(ItemHolder.this.mMenuListener);
                                menu.show();
                            }
                            break;
                    }
                }
            };
            this.mMenuListener = new PopupMenu.OnMenuItemClickListener() { // from class: com.vkontakte.android.fragments.ProfileGiftsFragment.ItemHolder.2
                @Override // android.widget.PopupMenu.OnMenuItemClickListener
                public boolean onMenuItemClick(MenuItem item) {
                    switch (item.getItemId()) {
                        case R.string.delete /* 2131624159 */:
                            ProfileGiftsFragment.this.showGiftDeleteDialog(ItemHolder.this.lastData);
                            break;
                        case R.string.gifts_of_placeholder /* 2131624339 */:
                            ProfileGiftsFragment.this.openGiftsProfile(ItemHolder.this.lastData);
                            break;
                    }
                    return true;
                }
            };
        }

        public ItemHolder inflate(ViewGroup parent) {
            this.convertView = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_gift, parent, false);
            this.avatar = (ImageView) this.convertView.findViewById(R.id.avatar);
            this.options = this.convertView.findViewById(R.id.options);
            this.gift = (ImageView) this.convertView.findViewById(R.id.gift);
            this.date = (TextView) this.convertView.findViewById(R.id.date);
            this.username = (TextView) this.convertView.findViewById(R.id.username);
            this.title = (TextView) this.convertView.findViewById(R.id.title);
            this.subtitle = (TextView) this.convertView.findViewById(R.id.subtitle);
            this.action = this.convertView.findViewById(R.id.action);
            this.actionValue = (TextView) ((ViewGroup) this.action).getChildAt(0);
            this.action.setOnClickListener(this.mActionListener);
            this.options.setOnClickListener(this.mActionListener);
            this.convertView.setTag(this);
            return this;
        }

        public View setData(GiftItem data) {
            this.lastData = data;
            this.avatar.setImageDrawable((data.from == null || !ProfileGiftsFragment.this.imgLoader.isAlreadyLoaded(data.from.photo)) ? this.avatar.getResources().getDrawable(R.drawable.user_placeholder) : new BitmapDrawable(ProfileGiftsFragment.this.imgLoader.get(data.from.photo)));
            this.gift.setImageDrawable(ProfileGiftsFragment.this.imgLoader.isAlreadyLoaded(data.gift.thumb_256) ? new BitmapDrawable(ProfileGiftsFragment.this.imgLoader.get(data.gift.thumb_256)) : null);
            this.username.setText(data.from != null ? data.from.fullName : ProfileGiftsFragment.this.getString(R.string.gifts_anonymous));
            this.date.setText(TimeUtils.langDateRelative((int) data.date, this.convertView.getResources()));
            this.title.setText(data.message);
            this.subtitle.setVisibility((data.isPrivate() && ProfileGiftsFragment.this.mUserId == Global.uid) ? 0 : 8);
            if (ProfileGiftsFragment.this.mUserId == Global.uid && data.from != null) {
                this.action.setVisibility(0);
                String longText = ProfileGiftsFragment.this.getString(R.string.profile_gifts_action_long);
                int requiredWidth = (int) (this.actionValue.getPaint().measureText(longText) + this.actionValue.getCompoundDrawablePadding() + this.actionValue.getPaddingLeft() + this.actionValue.getPaddingRight() + this.actionValue.getCompoundDrawables()[0].getIntrinsicWidth());
                int maxWidth = (((((ProfileGiftsFragment.this.list.getWidth() - ProfileGiftsFragment.this.list.getPaddingLeft()) - ProfileGiftsFragment.this.list.getPaddingRight()) - this.convertView.getPaddingLeft()) - this.convertView.getPaddingRight()) - this.action.getPaddingRight()) - this.action.getPaddingLeft();
                TextView textView = this.actionValue;
                if (requiredWidth > maxWidth) {
                    longText = ProfileGiftsFragment.this.getString(R.string.profile_gifts_action);
                }
                textView.setText(longText);
            } else {
                this.action.setVisibility(8);
            }
            this.options.setVisibility(((data.from != null && data.from.can_see_gifts) || ProfileGiftsFragment.this.mUserId == Global.uid) ? 0 : 8);
            return this.convertView;
        }
    }

    private class GiftsImageAdapter implements ListImageLoaderAdapter {
        private GiftsImageAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            if (ProfileGiftsFragment.this.data == null) {
                return 0;
            }
            return ProfileGiftsFragment.this.data.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return 2;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int position, int image) {
            GiftItem item = (GiftItem) ProfileGiftsFragment.this.data.get(position);
            if (image == 0 && item.from != null) {
                return item.from.photo;
            }
            if (image == 1) {
                return item.gift.thumb_256;
            }
            return null;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            View v;
            int item2 = item + ProfileGiftsFragment.this.list.getHeaderViewsCount();
            if (item2 >= ProfileGiftsFragment.this.list.getFirstVisiblePosition() && item2 <= ProfileGiftsFragment.this.list.getLastVisiblePosition() && (v = ProfileGiftsFragment.this.list.getChildAt(item2 - ProfileGiftsFragment.this.list.getFirstVisiblePosition())) != null) {
                View photo = v.findViewById(image == 0 ? R.id.avatar : R.id.gift);
                if (photo != null) {
                    ((ImageView) photo).setImageBitmap(bitmap);
                }
            }
        }
    }

    private class GiftsAdapter extends BaseAdapter {
        private GiftsAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            if (ProfileGiftsFragment.this.data == null) {
                return 0;
            }
            return ProfileGiftsFragment.this.data.size();
        }

        @Override // android.widget.Adapter
        public GiftItem getItem(int position) {
            return (GiftItem) ProfileGiftsFragment.this.data.get(position);
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return getItem(position).id;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            return (convertView == null ? new ItemHolder().inflate(parent) : (ItemHolder) convertView.getTag()).setData(getItem(position));
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean areAllItemsEnabled() {
            return false;
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean isEnabled(int position) {
            return getItem(position).from != null;
        }
    }
}
