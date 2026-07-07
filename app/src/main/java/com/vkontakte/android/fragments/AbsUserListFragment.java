package com.vkontakte.android.fragments;

import android.app.Activity;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;

/* JADX INFO: loaded from: classes.dex */
public abstract class AbsUserListFragment extends PreloadingListFragment<UserProfile> {
    private UserListAdapter adapter;

    protected abstract boolean hasExtended();

    public AbsUserListFragment() {
        super(50);
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        if ((getArguments() == null || !getArguments().getBoolean("no_autoload")) && this.data.size() == 0) {
            loadData();
        }
        if (getArguments() != null && getArguments().containsKey("title")) {
            setTitle(getArguments().getString("title"));
        }
        setRefreshEnabled(false);
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    public void setListViewAppearance(ListView l) {
        super.setListViewAppearance(l);
        this.list.setPadding(getResources().getDimensionPixelOffset(R.dimen.list_side_padding), 0, getResources().getDimensionPixelOffset(R.dimen.list_side_padding), 0);
        this.list.setScrollBarStyle(33554432);
        this.list.setFooterDividersEnabled(false);
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> aview, View view, int pos, long id) {
        int pos2 = pos - this.list.getHeaderViewsCount();
        Bundle args = new Bundle();
        args.putInt("id", ((UserProfile) this.data.get(pos2)).uid);
        Navigate.to("ProfileFragment", args, getActivity());
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        if (this.adapter == null) {
            this.adapter = new UserListAdapter();
        }
        return this.adapter;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListImageLoaderAdapter getImageLoaderAdapter() {
        return new UserPhotosAdapter();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public class UserListAdapter extends BaseAdapter {
        protected UserListAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return AbsUserListFragment.this.data.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int pos) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int pos) {
            return pos;
        }

        @Override // android.widget.Adapter
        public View getView(int pos, View view, ViewGroup group) {
            if (view == null) {
                view = View.inflate(AbsUserListFragment.this.getActivity(), AbsUserListFragment.this.hasExtended() ? R.layout.friend_list_item_subtitle : R.layout.friend_list_item, null);
                if (AbsUserListFragment.this.hasExtended()) {
                    ((ImageView) view.findViewById(R.id.flist_item_online)).setImageResource(R.drawable.ic_online);
                }
            }
            view.setFocusable(false);
            UserProfile p = (UserProfile) AbsUserListFragment.this.data.get(pos);
            ((TextView) view.findViewById(R.id.flist_item_text)).setText(p.fullName);
            view.findViewById(R.id.flist_item_online).setVisibility(p.online > 0 ? 0 : 8);
            ((ImageView) view.findViewById(R.id.flist_item_online)).setImageResource(p.online == 1 ? R.drawable.ic_online : R.drawable.ic_online_mobile);
            if (AbsUserListFragment.this.hasExtended()) {
                ((TextView) view.findViewById(R.id.flist_item_subtext)).setText(p.firstName);
            }
            if (AbsUserListFragment.this.imgLoader.isAlreadyLoaded(p.photo)) {
                ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageBitmap(AbsUserListFragment.this.imgLoader.get(p.photo));
            } else {
                ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageResource(R.drawable.user_placeholder);
            }
            return view;
        }
    }

    private class UserPhotosAdapter implements ListImageLoaderAdapter {
        private UserPhotosAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return AbsUserListFragment.this.data.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return 1;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            return ((UserProfile) AbsUserListFragment.this.data.get(item)).photo;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            int item2;
            View v;
            View vv;
            if (AbsUserListFragment.this.list != null && AbsUserListFragment.this.getActivity() != null && (item2 = item + AbsUserListFragment.this.list.getHeaderViewsCount()) >= AbsUserListFragment.this.list.getFirstVisiblePosition() && item2 <= AbsUserListFragment.this.list.getLastVisiblePosition() && (v = AbsUserListFragment.this.list.getChildAt(item2 - AbsUserListFragment.this.list.getFirstVisiblePosition())) != null && (vv = v.findViewById(R.id.flist_item_photo)) != null) {
                ((ImageView) vv).setImageBitmap(bitmap);
            }
        }
    }
}
