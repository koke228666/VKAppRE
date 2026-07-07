package com.vkontakte.android.fragments;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.vkontakte.android.Global;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.SimpleListCallback;
import com.vkontakte.android.api.apps.AppsGetCatalog;
import com.vkontakte.android.data.ApiApplication;
import com.vkontakte.android.data.Games;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;

/* JADX INFO: loaded from: classes.dex */
public class InstalledGamesFragment extends PreloadingListFragment<ApiApplication> {
    private AppsAdapter adapter;
    private BroadcastReceiver receiver;

    public InstalledGamesFragment() {
        super(50);
        this.receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.InstalledGamesFragment.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                if (Games.ACTION_RELOAD_INSTALLED.equals(intent.getAction())) {
                    InstalledGamesFragment.this.onRefreshStarted(InstalledGamesFragment.this.contentView);
                }
            }
        };
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        loadData();
        setTitle(R.string.installed_games_title);
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected void setListViewAppearance(ListView l) {
        this.contentView.setBackgroundColor(getResources().getColor(R.color.cards_bg));
        l.setDivider(null);
        l.setDividerHeight(0);
        l.setHeaderDividersEnabled(false);
        l.setSelector(new ColorDrawable(0));
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        IntentFilter filter = new IntentFilter();
        filter.addAction(Games.ACTION_RELOAD_INSTALLED);
        VKApplication.context.registerReceiver(this.receiver, filter, "com.vkontakte.android.permission.ACCESS_DATA", null);
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        try {
            VKApplication.context.unregisterReceiver(this.receiver);
        } catch (Exception e) {
        }
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        this.currentRequest = new AppsGetCatalog("installed", offset, count).setCallback(new SimpleListCallback(this)).exec(Looper.getMainLooper());
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        if (this.adapter == null) {
            this.adapter = new AppsAdapter();
        }
        return this.adapter;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        ApiApplication app = (ApiApplication) this.data.get(position);
        Bundle args = new Bundle();
        args.putParcelable("app", app);
        Navigate.to("InstalledGameSettingsFragment", args, getActivity());
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListImageLoaderAdapter getImageLoaderAdapter() {
        return new AppIconsAdapter();
    }

    private class AppsAdapter extends BaseAdapter {
        private AppsAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return InstalledGamesFragment.this.data.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return InstalledGamesFragment.this.data.get(position);
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return ((ApiApplication) InstalledGamesFragment.this.data.get(position)).id;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = convertView;
            if (convertView == null) {
                view = View.inflate(InstalledGamesFragment.this.getActivity(), R.layout.installed_apps_item, null);
                ViewHolder holder = new ViewHolder();
                holder.icon = (ImageView) view.findViewById(R.id.app_icon);
                holder.title = (TextView) view.findViewById(R.id.app_title);
                view.setTag(holder);
            }
            ApiApplication app = (ApiApplication) InstalledGamesFragment.this.data.get(position);
            ViewHolder vh = (ViewHolder) view.getTag();
            vh.title.setText(app.title);
            String icon = app.icons[Global.displayDensity > 1.0f ? (char) 4 : (char) 2];
            if (InstalledGamesFragment.this.imgLoader.isAlreadyLoaded(icon)) {
                vh.icon.setImageBitmap(InstalledGamesFragment.this.imgLoader.get(icon));
            } else {
                vh.icon.setImageResource(R.drawable.group_placeholder);
            }
            if (InstalledGamesFragment.this.data.size() == 1) {
                view.setBackgroundResource(R.drawable.bg_post);
            } else if (position == 0) {
                view.setBackgroundResource(R.drawable.bg_post_comments_top);
            } else if (position == InstalledGamesFragment.this.data.size() - 1) {
                view.setBackgroundResource(R.drawable.bg_post_comments_btm);
            } else {
                view.setBackgroundResource(R.drawable.bg_post_comments_mid);
            }
            return view;
        }
    }

    private static class ViewHolder {
        ImageView icon;
        TextView title;

        private ViewHolder() {
        }
    }

    private class AppIconsAdapter implements ListImageLoaderAdapter {
        private AppIconsAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return InstalledGamesFragment.this.data.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return 1;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            return ((ApiApplication) InstalledGamesFragment.this.data.get(item)).icons[Global.displayDensity > 1.0f ? (char) 4 : (char) 2];
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            View v;
            View vv;
            int item2 = item + InstalledGamesFragment.this.list.getHeaderViewsCount();
            if (item2 >= InstalledGamesFragment.this.list.getFirstVisiblePosition() && item2 <= InstalledGamesFragment.this.list.getLastVisiblePosition() && (v = InstalledGamesFragment.this.list.getChildAt(item2 - InstalledGamesFragment.this.list.getFirstVisiblePosition())) != null && (vv = v.findViewById(R.id.app_icon)) != null) {
                ((ImageView) vv).setImageBitmap(bitmap);
            }
        }
    }
}
