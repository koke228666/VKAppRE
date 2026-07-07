package com.vkontakte.android.fragments.groupadmin;

import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.fragments.AbsUserListFragment;

/* JADX INFO: loaded from: classes.dex */
public abstract class AbsAdminUserListFragment extends AbsUserListFragment {
    private UsersAdapter adapter;

    protected abstract void onItemButtonClick(int i, View view);

    @Override // com.vkontakte.android.fragments.AbsUserListFragment
    protected boolean hasExtended() {
        return false;
    }

    @Override // com.vkontakte.android.fragments.AbsUserListFragment, com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        if (this.adapter == null) {
            this.adapter = new UsersAdapter();
        }
        return this.adapter;
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment, android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = super.onCreateView(inflater, container, savedInstanceState);
        v.setBackgroundColor(getResources().getColor(R.color.cards_bg));
        return v;
    }

    @Override // com.vkontakte.android.fragments.AbsUserListFragment, com.vkontakte.android.fragments.BaseListFragment
    public void setListViewAppearance(ListView l) {
        l.setPadding(0, 0, 0, 0);
        l.setDividerHeight(0);
        l.setSelector(new ColorDrawable(0));
    }

    protected void modifyItemLayout(View item) {
    }

    protected void applyAdditionalData(View item, int position, UserProfile user) {
    }

    protected class UsersAdapter extends BaseAdapter {
        protected UsersAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return AbsAdminUserListFragment.this.data.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return AbsAdminUserListFragment.this.data.get(position);
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return ((UserProfile) AbsAdminUserListFragment.this.data.get(position)).uid;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = convertView;
            if (view == null) {
                view = View.inflate(AbsAdminUserListFragment.this.getActivity(), R.layout.suggest_list_item, null);
                view.findViewById(R.id.flist_item_online).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.groupadmin.AbsAdminUserListFragment.UsersAdapter.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View v) {
                        int p = ((Integer) v.getTag()).intValue();
                        AbsAdminUserListFragment.this.onItemButtonClick(p, v);
                    }
                });
                AbsAdminUserListFragment.this.modifyItemLayout(view);
            }
            if (getCount() == 1) {
                view.setBackgroundResource(R.drawable.bg_post);
            } else if (position == 0) {
                view.setBackgroundResource(R.drawable.bg_post_comments_top);
            } else if (position == getCount() - 1) {
                view.setBackgroundResource(R.drawable.bg_post_comments_btm);
            } else {
                view.setBackgroundResource(R.drawable.bg_post_comments_mid);
            }
            UserProfile u = (UserProfile) AbsAdminUserListFragment.this.data.get(position);
            ((TextView) view.findViewById(R.id.flist_item_text)).setText(u.fullName);
            ((TextView) view.findViewById(R.id.flist_item_subtext)).setText(u.university);
            if (AbsAdminUserListFragment.this.imgLoader.isAlreadyLoaded(u.photo)) {
                ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageBitmap(AbsAdminUserListFragment.this.imgLoader.get(u.photo));
            } else {
                ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageResource(u.uid < 0 ? R.drawable.group_placeholder : R.drawable.user_placeholder);
            }
            view.findViewById(R.id.flist_item_online).setTag(Integer.valueOf(position));
            AbsAdminUserListFragment.this.applyAdditionalData(view, position, u);
            return view;
        }
    }
}
