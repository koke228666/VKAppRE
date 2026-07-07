package com.vkontakte.android.fragments.groupadmin;

import android.app.Activity;
import android.app.Fragment;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.TextView;
import android.widget.Toast;
import com.vkontakte.android.Global;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.fragments.BaseListFragment;
import com.vkontakte.android.fragments.PlaceholderFragment;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class GroupAdminFragment extends BaseListFragment<GroupAdminFragment.Item> {
    private int access;
    private GroupAdminAdapter adapter;
    private int id;
    private boolean isTablet = false;
    private int type;

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        setTitle(R.string.edit_group);
        setSubtitle(getArguments().getString("title"));
        this.id = getArguments().getInt("id");
        this.type = getArguments().getInt("type");
        this.access = getArguments().getInt("access");
        setRefreshEnabled(false);
        loadData();
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        if (this.adapter == null) {
            this.adapter = new GroupAdminAdapter();
        }
        return this.adapter;
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment
    protected void doLoadData() {
        ArrayList<Item> items = new ArrayList<>();
        int adminLevel = getArguments().getInt("level");
        if (adminLevel >= 3) {
            items.add(new Item(R.drawable.ic_group_info, getString(R.string.group_info), getString(R.string.group_info_subtitle), "info"));
            items.add(new Item(R.drawable.ic_group_services, getString(R.string.group_services), getString(R.string.group_services_subtitle), "services"));
            items.add(new Item(R.drawable.ic_group_users, getString(R.string.group_users), getString(R.string.group_users_subtitle), "users"));
        }
        if (adminLevel >= 1) {
            items.add(new Item(R.drawable.ic_group_blacklist, getString(R.string.group_blacklist), getString(R.string.group_blacklist_subtitle), "blacklist"));
        }
        if (adminLevel >= 3) {
            items.add(new Item(R.drawable.ic_group_links, getString(R.string.group_links), getString(R.string.group_links_subtitle), "links"));
        }
        onDataLoaded(items);
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        String action = ((Item) this.data.get(position)).action;
        if ("info".equals(action)) {
            openSubFragment(InfoFragment.class);
            return;
        }
        if ("services".equals(action)) {
            openSubFragment(this.type == 2 ? PublicServicesFragment.class : ServicesFragment.class);
            return;
        }
        if ("users".equals(action)) {
            openSubFragment(MembersFragment.class);
        } else if ("blacklist".equals(action)) {
            openSubFragment(GroupBlacklistFragment.class);
        } else if ("links".equals(action)) {
            openSubFragment(LinksFragment.class);
        }
    }

    private void openSubFragment(Class<?> f) {
        Bundle args = new Bundle();
        args.putInt("id", this.id);
        args.putInt("type", this.type);
        args.putInt("access", this.access);
        if (this.isTablet) {
            args.putBoolean("_split", true);
            try {
                Fragment fragment = (Fragment) f.newInstance();
                fragment.setArguments(args);
                getInnerFragmentManager().beginTransaction().replace(R.id.inner_fragment_wrapper, fragment, "admin_inner").commit();
                return;
            } catch (Exception e) {
                Toast.makeText(getActivity(), "error creating instance for " + f, 0).show();
                return;
            }
        }
        Navigate.to(f.getCanonicalName().replace("com.vkontakte.android.fragments.", ""), args, getActivity());
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment, android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle state) {
        View view = super.onCreateView(inflater, parent, state);
        int scrSize = getResources().getConfiguration().screenLayout & 15;
        this.isTablet = scrSize >= 3;
        if (!this.isTablet) {
            view.setBackgroundColor(getResources().getColor(R.color.cards_bg));
            this.list.setDividerHeight(0);
            this.list.setSelector(new ColorDrawable(0));
            return view;
        }
        this.list.setDividerHeight(Global.scale(1.0f));
        LinearLayout wrap = new LinearLayout(getActivity());
        wrap.setOrientation(0);
        wrap.addView(view, new LinearLayout.LayoutParams(Global.scale(300.0f), -1));
        FrameLayout fragmentWrap = new FrameLayout(getActivity());
        fragmentWrap.setId(R.id.inner_fragment_wrapper);
        wrap.addView(fragmentWrap, new LinearLayout.LayoutParams(-1, -1));
        openSubFragment(PlaceholderFragment.class);
        return wrap;
    }

    protected class Item {
        String action;
        int icon;
        String subtitle;
        String title;

        public Item() {
        }

        public Item(int _icon, String _title, String _subtitle, String _action) {
            this.icon = _icon;
            this.title = _title;
            this.subtitle = _subtitle;
            this.action = _action;
        }
    }

    private class GroupAdminAdapter extends BaseAdapter {
        private GroupAdminAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return GroupAdminFragment.this.data.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return 0L;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = convertView;
            if (view == null) {
                view = View.inflate(GroupAdminFragment.this.getActivity(), R.layout.group_admin_item, null);
                ViewHolder holder = new ViewHolder();
                holder.title = (TextView) view.findViewById(R.id.title);
                holder.subtitle = (TextView) view.findViewById(R.id.subtitle);
                holder.icon = (ImageView) view.findViewById(R.id.icon);
                view.setTag(holder);
            }
            ViewHolder holder2 = (ViewHolder) view.getTag();
            Item item = (Item) GroupAdminFragment.this.data.get(position);
            holder2.title.setText(item.title);
            holder2.subtitle.setText(item.subtitle);
            holder2.icon.setImageResource(item.icon);
            if (!GroupAdminFragment.this.isTablet) {
                if (getCount() == 1) {
                    view.setBackgroundResource(R.drawable.bg_post);
                } else if (position == 0) {
                    view.setBackgroundResource(R.drawable.bg_post_comments_top);
                } else if (position == getCount() - 1) {
                    view.setBackgroundResource(R.drawable.bg_post_comments_btm);
                } else {
                    view.setBackgroundResource(R.drawable.bg_post_comments_mid);
                }
            }
            return view;
        }
    }

    private class ViewHolder {
        ImageView icon;
        TextView subtitle;
        TextView title;

        private ViewHolder() {
        }
    }
}
