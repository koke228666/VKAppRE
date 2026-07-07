package com.vkontakte.android.fragments;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.support.v4.view.ViewCompat;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.TextView;
import com.vkontakte.android.Global;
import com.vkontakte.android.MultiSectionImageLoaderAdapter;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.apps.AppsDeleteRequest;
import com.vkontakte.android.api.apps.AppsGetGamesPage;
import com.vkontakte.android.data.Analytics;
import com.vkontakte.android.data.ApiApplication;
import com.vkontakte.android.data.GameFeedEntry;
import com.vkontakte.android.data.GameRequest;
import com.vkontakte.android.data.Games;
import com.vkontakte.android.ui.MergeAdapter;
import com.vkontakte.android.ui.MultiSectionAdapter;
import com.vkontakte.android.ui.OverlayTextView;
import com.vkontakte.android.ui.holder.GameFeedHolder;
import com.vkontakte.android.ui.holder.ListHolder;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import com.vkontakte.android.ui.imageloader.MergeImageLoaderAdapter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class GamesFragment extends BaseListFragment<Object> {
    private static final int REQ_COUNT = 2;
    private MergeAdapter adapter;
    private MergeImageLoaderAdapter imageAdapter;
    private String source;
    private ArrayList<ApiApplication> catalog = new ArrayList<>();
    private ArrayList<GameRequest> reqs = new ArrayList<>();
    private ArrayList<GameFeedEntry> feed = new ArrayList<>();
    private boolean reqsCollapsed = true;
    private boolean firstResume = true;
    private View.OnClickListener reqPlayListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.GamesFragment.1
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            int idx = ((Integer) v.getTag()).intValue();
            GamesFragment.this.openReq((GameRequest) GamesFragment.this.reqs.get(idx));
        }
    };
    private View.OnClickListener reqHideListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.GamesFragment.2
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            int idx = ((Integer) v.getTag()).intValue();
            GamesFragment.this.hideReq((GameRequest) GamesFragment.this.reqs.get(idx));
        }
    };
    private View.OnClickListener profileClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.GamesFragment.3
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            int uid = ((Integer) v.getTag()).intValue();
            Bundle args = new Bundle();
            args.putInt("id", uid);
            Navigate.to("ProfileFragment", args, GamesFragment.this.getActivity());
        }
    };
    private BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.GamesFragment.4
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (Games.ACTION_RELOAD_REQUESTS.equals(intent.getAction())) {
                GamesFragment.this.refresh();
            }
        }
    };

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        setTitle(R.string.games);
        loadData();
        setHasOptionsMenu(true);
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
        if (!this.firstResume) {
            refresh();
        } else {
            this.firstResume = false;
        }
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.games, menu);
    }

    @Override // android.app.Fragment, com.vkontakte.android.ui.FABHelper.OnOptionItemSelectedListener
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.settings) {
            Navigate.to("InstalledGamesFragment", new Bundle(), getActivity());
            return true;
        }
        return true;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        if (this.adapter == null) {
            this.adapter = new MergeAdapter();
            this.adapter.addAdapter(new RequestsAdapter());
            this.adapter.addAdapter(new FeedAdapter());
            this.adapter.addAdapter(new CatalogAdapter());
        }
        return this.adapter;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListImageLoaderAdapter getImageLoaderAdapter() {
        if (this.imageAdapter == null) {
            this.imageAdapter = new MergeImageLoaderAdapter();
            this.imageAdapter.addAdapter(new RequestsImagesAdapter());
            this.imageAdapter.addAdapter(new FeedImagesAdapter());
            this.imageAdapter.addAdapter(new CatalogImagesAdapter());
        }
        return this.imageAdapter;
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle b) {
        super.onCreate(b);
        IntentFilter filter = new IntentFilter();
        filter.addAction(Games.ACTION_RELOAD_REQUESTS);
        VKApplication.context.registerReceiver(this.receiver, filter, "com.vkontakte.android.permission.ACCESS_DATA", null);
        this.source = (getArguments() == null || !getArguments().getBoolean("from_notification")) ? "direct" : "push";
        Analytics.track("games_visit").addParam("visit_source", this.source).commit();
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        try {
            VKApplication.context.unregisterReceiver(this.receiver);
        } catch (Exception e) {
        }
        super.onDestroy();
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment
    protected void doLoadData() {
        this.currentRequest = new AppsGetGamesPage().setCallback(new SimpleCallback<AppsGetGamesPage.Result>(this) { // from class: com.vkontakte.android.fragments.GamesFragment.5
            @Override // com.vkontakte.android.api.Callback
            public void success(AppsGetGamesPage.Result res) {
                GamesFragment.this.catalog.clear();
                GamesFragment.this.feed.clear();
                GamesFragment.this.reqs.clear();
                GamesFragment.this.catalog.addAll(res.catalog);
                GamesFragment.this.feed.addAll(res.feed);
                GamesFragment.this.reqs.addAll(res.reqs);
                GamesFragment.this.onDataLoaded(new ArrayList());
            }
        }).exec(getActivity());
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        int off = 0;
        for (int i = 0; i < this.adapter.getCount(); i++) {
            int len = this.adapter.getAdapterAt(i).getCount();
            if (position >= off && position < off + len) {
                int item = (position - off) - 1;
                switch (i) {
                    case 0:
                        if (!this.reqsCollapsed || item < 2) {
                            openReq(this.reqs.get(item));
                        } else {
                            expandReqs();
                        }
                        break;
                    case 1:
                        if (item < this.feed.size()) {
                            Games.open(this.feed.get(item).app.packageName, null, getActivity(), this.feed.get(item).app.id, this.source, "activity");
                        } else {
                            openFeed();
                        }
                        break;
                    case 2:
                        Games.open(this.catalog.get(item).packageName, null, getActivity(), this.catalog.get(item).id, this.source, "catalog");
                        break;
                }
                return;
            }
            off += len;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openReq(GameRequest req) {
        Bundle extras = new Bundle();
        String key = req.from.get(0).key;
        extras.putString("key", key);
        extras.putString("name", req.name);
        extras.putBoolean("request", true);
        Games.open(req.app.packageName, extras, getActivity(), req.app.id, this.source, "request");
        hideReq(req);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideReq(GameRequest req) {
        this.reqs.remove(req);
        updateList();
        List<Integer> ids = new ArrayList<>(req.from.size());
        for (GameRequest.From from : req.from) {
            ids.add(Integer.valueOf(from.id));
        }
        new AppsDeleteRequest(ids).persist(null, null).exec(getActivity());
    }

    private void expandReqs() {
        this.reqsCollapsed = false;
        updateList();
    }

    private void openFeed() {
        Bundle args = new Bundle();
        args.putString("source", this.source);
        Navigate.to("GamesFeedFragment", args, getActivity());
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

    private class CatalogAdapter extends MultiSectionAdapter {
        private CatalogAdapter() {
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemCount(int section) {
            return GamesFragment.this.catalog.size();
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter, android.widget.Adapter
        public Object getItem(int position) {
            return GamesFragment.this.catalog.get(position);
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public long getItemId(int section, int position) {
            return ((ApiApplication) GamesFragment.this.catalog.get(position)).id;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public View getView(int section, int position, View convertView) {
            View view = convertView;
            if (view == null) {
                view = View.inflate(GamesFragment.this.getActivity(), R.layout.apps_catalog_item, null);
                ViewHolder holder = new ViewHolder();
                holder.title = (TextView) view.findViewById(R.id.title);
                holder.subtitle = (TextView) view.findViewById(R.id.subtitle);
                holder.subtitle2 = (TextView) view.findViewById(R.id.subtitle2);
                holder.icon = (ImageView) view.findViewById(R.id.photo);
                holder.newText = (TextView) view.findViewById(R.id.is_new);
                view.setTag(holder);
            }
            ApiApplication app = (ApiApplication) GamesFragment.this.catalog.get(position);
            ViewHolder holder2 = (ViewHolder) view.getTag();
            holder2.title.setText(app.title);
            holder2.subtitle.setText(app.genre);
            holder2.subtitle2.setText(app.friends > 0 ? GamesFragment.this.getResources().getQuantityString(R.plurals.games_friends, app.friends, Integer.valueOf(app.friends)) : GamesFragment.this.getResources().getQuantityString(R.plurals.group_members, app.members, Integer.valueOf(app.members)));
            holder2.newText.setVisibility(app.isNew ? 0 : 8);
            if (GamesFragment.this.imgLoader.isAlreadyLoaded(app.icons[Global.displayDensity > 1.0f ? (char) 5 : (char) 4])) {
                holder2.icon.setImageBitmap(GamesFragment.this.imgLoader.get(app.icons[Global.displayDensity > 1.0f ? (char) 5 : (char) 4]));
            } else {
                holder2.icon.setImageResource(R.drawable.group_placeholder);
            }
            view.setBackgroundResource(R.drawable.bg_post);
            return view;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public String getSectionTitle(int section) {
            return GamesFragment.this.getString(R.string.games_catalog);
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getSectionCount() {
            return 1;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public boolean isSectionHeaderVisible(int section) {
            return GamesFragment.this.catalog.size() > 0;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getHeaderLayoutResource() {
            return R.layout.list_cards_section_header;
        }

        private class ViewHolder {
            public ImageView icon;
            public TextView newText;
            public TextView subtitle;
            public TextView subtitle2;
            public TextView title;

            private ViewHolder() {
            }
        }
    }

    private class CatalogImagesAdapter extends MultiSectionImageLoaderAdapter {
        private CatalogImagesAdapter() {
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getSectionCount() {
            return 1;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getItemCount(int section) {
            return GamesFragment.this.catalog.size();
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public boolean isSectionHeaderVisible(int section) {
            return GamesFragment.this.catalog.size() > 0;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getImageCountForItem(int section, int item) {
            return 1;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public String getImageURL(int section, int item, int image) {
            if (image == 0) {
                return ((ApiApplication) GamesFragment.this.catalog.get(item)).icons[Global.displayDensity > 1.0f ? (char) 5 : (char) 4];
            }
            return ((ApiApplication) GamesFragment.this.catalog.get(item)).friendsPhotos.get(image - 1);
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter, com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bmp) {
            View v;
            ImageView photo;
            if (GamesFragment.this.list != null && bmp != null && GamesFragment.this.getActivity() != null && item >= GamesFragment.this.list.getFirstVisiblePosition() && item <= GamesFragment.this.list.getLastVisiblePosition() && (v = GamesFragment.this.list.getChildAt(item - GamesFragment.this.list.getFirstVisiblePosition())) != null && image == 0 && (photo = (ImageView) v.findViewById(R.id.photo)) != null) {
                photo.setImageBitmap(bmp);
            }
        }
    }

    private class FeedAdapter extends MultiSectionAdapter {
        private FeedAdapter() {
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemCount(int section) {
            if (GamesFragment.this.feed.size() == 0) {
                return 0;
            }
            return GamesFragment.this.feed.size() + 1;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter, android.widget.Adapter
        public GameFeedEntry getItem(int position) {
            return (GameFeedEntry) GamesFragment.this.feed.get(position);
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public long getItemId(int section, int position) {
            return 0L;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter, android.widget.BaseAdapter, android.widget.Adapter
        public int getViewTypeCount() {
            return 3;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemViewType(int section, int position) {
            return position == GamesFragment.this.feed.size() ? 2 : 0;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public View getView(int section, int position, View convertView) {
            ListHolder<GameFeedEntry> listHolderInflate2;
            TextView tv;
            if (position == GamesFragment.this.feed.size()) {
                if (convertView != null) {
                    tv = (TextView) convertView;
                } else {
                    tv = new OverlayTextView(GamesFragment.this.getActivity());
                }
                if (convertView == null) {
                    tv.setText(R.string.show_all_feed);
                    tv.setBackgroundResource(R.drawable.bg_post_comments_btm);
                    ((OverlayTextView) tv).setOverlay(R.drawable.highlight);
                    ((OverlayTextView) tv).setOverlayPadding(tv.getPaddingLeft(), 0, tv.getPaddingRight(), tv.getPaddingBottom());
                    tv.setPadding(tv.getPaddingLeft(), Global.scale(10.0f), tv.getPaddingRight(), tv.getPaddingBottom() + Global.scale(10.0f));
                    tv.setGravity(17);
                    tv.setTextColor(-13398839);
                    tv.setTextSize(1, 18.0f);
                    return tv;
                }
                return tv;
            }
            if (convertView == null) {
                listHolderInflate2 = new GameFeedHolder(GamesFragment.this.getActivity(), GamesFragment.this.imgLoader, GamesFragment.this.profileClickListener).inflate();
            } else {
                listHolderInflate2 = (GameFeedHolder) convertView.getTag();
            }
            View convertView2 = listHolderInflate2.setData(getItem(position));
            if (position == 0) {
                convertView2.setBackgroundResource(R.drawable.bg_post_comments_top);
            } else {
                convertView2.setBackgroundResource(R.drawable.bg_post_comments_mid);
            }
            return convertView2;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public String getSectionTitle(int section) {
            return GamesFragment.this.getString(R.string.games_feed);
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getSectionCount() {
            return 1;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public boolean isSectionHeaderVisible(int section) {
            return GamesFragment.this.feed.size() > 0;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getHeaderLayoutResource() {
            return R.layout.list_cards_section_header;
        }
    }

    private class FeedImagesAdapter extends MultiSectionImageLoaderAdapter {
        private FeedImagesAdapter() {
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getSectionCount() {
            return 1;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getItemCount(int section) {
            if (GamesFragment.this.feed.size() == 0) {
                return 0;
            }
            return GamesFragment.this.feed.size() + 1;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public boolean isSectionHeaderVisible(int section) {
            return GamesFragment.this.feed.size() > 0;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getImageCountForItem(int section, int item) {
            return item >= GamesFragment.this.feed.size() ? 0 : 2;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public String getImageURL(int section, int item, int image) {
            switch (image) {
                case 0:
                    return ((GameFeedEntry) GamesFragment.this.feed.get(item)).user.photo;
                case 1:
                    return ((GameFeedEntry) GamesFragment.this.feed.get(item)).app.icons[4];
                default:
                    return null;
            }
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter, com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(final int item, final int image, final Bitmap bmp) {
            if (GamesFragment.this.getActivity() != null && item >= GamesFragment.this.list.getFirstVisiblePosition() && item <= GamesFragment.this.list.getLastVisiblePosition()) {
                GamesFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.GamesFragment.FeedImagesAdapter.1
                    @Override // java.lang.Runnable
                    public void run() {
                        View v = GamesFragment.this.list.getChildAt(item - GamesFragment.this.list.getFirstVisiblePosition());
                        if (v != null && v.findViewById(R.id.nc_user_photo) != null) {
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
                });
            }
        }
    }

    private class RequestsAdapter extends MultiSectionAdapter {
        private RequestsAdapter() {
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemCount(int section) {
            if (!GamesFragment.this.reqsCollapsed || GamesFragment.this.reqs.size() <= 2) {
                return GamesFragment.this.reqs.size();
            }
            return 3;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter, android.widget.Adapter
        public Object getItem(int position) {
            return GamesFragment.this.reqs.get(position);
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public long getItemId(int section, int position) {
            return ((GameRequest) GamesFragment.this.reqs.get(position)).from.get(0).id;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter, android.widget.BaseAdapter, android.widget.Adapter
        public int getViewTypeCount() {
            return 4;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemViewType(int section, int item) {
            if (GamesFragment.this.reqsCollapsed && item == 2) {
                return 2;
            }
            return ((GameRequest) GamesFragment.this.reqs.get(item)).type == 1 ? 0 : 3;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public View getView(int section, int position, View convertView) {
            View view = convertView;
            if (!GamesFragment.this.reqsCollapsed || position != 2) {
                GameRequest gameRequest = (GameRequest) GamesFragment.this.reqs.get(position);
                if (view == null) {
                    view = View.inflate(GamesFragment.this.getActivity(), gameRequest.type == 2 ? R.layout.apps_req_item : R.layout.apps_req_item_invite, null);
                    ViewHolder holder = new ViewHolder();
                    holder.name = (TextView) view.findViewById(R.id.friend_req_name);
                    holder.msg = (TextView) view.findViewById(R.id.friend_req_info);
                    holder.appName = (TextView) view.findViewById(R.id.app_title);
                    holder.appSubtitle = (TextView) view.findViewById(R.id.app_subtitle);
                    holder.photo = (ImageView) view.findViewById(R.id.friend_req_photo);
                    holder.icon = (ImageView) view.findViewById(R.id.app_icon);
                    holder.btnAccept = (TextView) ((ViewGroup) view.findViewById(R.id.friend_req_btn_add)).getChildAt(0);
                    holder.photo.setOnClickListener(GamesFragment.this.profileClickListener);
                    view.findViewById(R.id.friend_req_btn_add).setOnClickListener(GamesFragment.this.reqPlayListener);
                    view.findViewById(R.id.friend_req_btn_decline).setOnClickListener(GamesFragment.this.reqHideListener);
                    view.setTag(holder);
                }
                ViewHolder holder2 = (ViewHolder) view.getTag();
                if (holder2.appName != null) {
                    holder2.appName.setText(gameRequest.app.title);
                }
                if (holder2.appSubtitle != null) {
                    holder2.appSubtitle.setText(gameRequest.app.genre);
                }
                UserProfile activeUser = gameRequest.from.get(0).from;
                SpannableStringBuilder title = (SpannableStringBuilder) gameRequest.getTag();
                if (title == null) {
                    title = new SpannableStringBuilder();
                    Set<Integer> ids = new HashSet<>();
                    Spannable.Factory factory = Spannable.Factory.getInstance();
                    if (gameRequest.from != null && !gameRequest.from.isEmpty()) {
                        for (int i = 0; i < gameRequest.from.size(); i++) {
                            UserProfile profile = gameRequest.from.get(i).from;
                            if (!ids.contains(Integer.valueOf(profile.uid))) {
                                ids.add(Integer.valueOf(profile.uid));
                                if (i != 0) {
                                    if (i == gameRequest.from.size() - 1) {
                                        Spannable sb = factory.newSpannable(' ' + GamesFragment.this.getString(R.string.ntf_two_users_c) + ' ');
                                        sb.setSpan(new ForegroundColorSpan(-6512474), 0, sb.length(), 0);
                                        title.append((CharSequence) sb);
                                    } else {
                                        Spannable sb2 = factory.newSpannable(", ");
                                        sb2.setSpan(new ForegroundColorSpan(-6512474), 0, sb2.length(), 0);
                                        title.append((CharSequence) sb2);
                                    }
                                }
                                Spannable sb3 = factory.newSpannable(profile.fullName);
                                sb3.setSpan(new ForegroundColorSpan(ViewCompat.MEASURED_STATE_MASK), 0, sb3.length(), 0);
                                title.append((CharSequence) sb3);
                            }
                        }
                    }
                    if (gameRequest.type == 1) {
                        title.append(' ');
                        Spannable sp = factory.newSpannable(GamesFragment.this.getString(ids.size() > 1 ? R.string.games_invites : R.string.games_invite));
                        sp.setSpan(new ForegroundColorSpan(-6512474), 0, sp.length(), 0);
                        title.append((CharSequence) sp);
                    }
                    gameRequest.setTag(title);
                }
                holder2.name.setText(title);
                if (gameRequest.type == 1) {
                    holder2.msg.setVisibility(8);
                } else {
                    holder2.msg.setText(gameRequest.text.length() > 0 ? gameRequest.text : GamesFragment.this.getString(gameRequest.from.size() > 1 ? R.string.games_notify_requests : activeUser.f ? R.string.games_notify_request_f : R.string.games_notify_request_m, new Object[]{gameRequest.app.title}));
                }
                holder2.photo.setTag(Integer.valueOf(activeUser.uid));
                view.findViewById(R.id.friend_req_btn_add).setTag(Integer.valueOf(position));
                holder2.btnAccept.setText(gameRequest.button != null ? gameRequest.button : GamesFragment.this.getString(R.string.games_play));
                view.findViewById(R.id.friend_req_btn_decline).setTag(Integer.valueOf(position));
                if (GamesFragment.this.imgLoader.isAlreadyLoaded(activeUser.photo)) {
                    holder2.photo.setImageBitmap(GamesFragment.this.imgLoader.get(activeUser.photo));
                } else {
                    holder2.photo.setImageResource(R.drawable.user_placeholder);
                }
                if (GamesFragment.this.imgLoader.isAlreadyLoaded(gameRequest.app.icons[4])) {
                    holder2.icon.setImageBitmap(GamesFragment.this.imgLoader.get(gameRequest.app.icons[4]));
                } else {
                    holder2.icon.setImageResource(R.drawable.group_placeholder);
                }
                return view;
            }
            if (view == null) {
                view = View.inflate(GamesFragment.this.getActivity(), R.layout.games_reqs_show_all, null);
            }
            ((TextView) view.findViewById(R.id.text)).setText(GamesFragment.this.getResources().getQuantityString(R.plurals.games_show_more_reqs, GamesFragment.this.reqs.size() - 2, Integer.valueOf(GamesFragment.this.reqs.size() - 2)));
            return view;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public String getSectionTitle(int section) {
            return GamesFragment.this.getResources().getQuantityString(R.plurals.games_requests, GamesFragment.this.reqs.size(), Integer.valueOf(GamesFragment.this.reqs.size()));
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getSectionCount() {
            return 1;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public boolean isSectionHeaderVisible(int section) {
            return GamesFragment.this.reqs.size() > 0;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getHeaderLayoutResource() {
            return R.layout.list_cards_section_header;
        }

        private class ViewHolder {
            public TextView appName;
            public TextView appSubtitle;
            public TextView btnAccept;
            public ImageView icon;
            public TextView msg;
            public TextView name;
            public ImageView photo;

            private ViewHolder() {
            }
        }
    }

    private class RequestsImagesAdapter extends MultiSectionImageLoaderAdapter {
        private RequestsImagesAdapter() {
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getSectionCount() {
            return 1;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getItemCount(int section) {
            if (!GamesFragment.this.reqsCollapsed || GamesFragment.this.reqs.size() <= 2) {
                return GamesFragment.this.reqs.size();
            }
            return 3;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public boolean isSectionHeaderVisible(int section) {
            return GamesFragment.this.reqs.size() > 0;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getImageCountForItem(int section, int item) {
            return (GamesFragment.this.reqsCollapsed && item == 2) ? 0 : 2;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public String getImageURL(int section, int item, int image) {
            switch (image) {
                case 0:
                    return ((GameRequest) GamesFragment.this.reqs.get(item)).from.get(0).from.photo;
                case 1:
                    return ((GameRequest) GamesFragment.this.reqs.get(item)).app.icons[4];
                default:
                    return null;
            }
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter, com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bmp) {
            View v;
            if (GamesFragment.this.getActivity() != null && item >= GamesFragment.this.list.getFirstVisiblePosition() && item <= GamesFragment.this.list.getLastVisiblePosition() && (v = GamesFragment.this.list.getChildAt(item - GamesFragment.this.list.getFirstVisiblePosition())) != null) {
                try {
                    switch (image) {
                        case 0:
                            ((ImageView) v.findViewById(R.id.friend_req_photo)).setImageBitmap(bmp);
                            break;
                        case 1:
                            ((ImageView) v.findViewById(R.id.app_icon)).setImageBitmap(bmp);
                            break;
                        default:
                            return;
                    }
                } catch (Exception e) {
                }
            }
        }
    }
}
