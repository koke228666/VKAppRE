package com.vkontakte.android;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.newsfeed.NewsfeedDeleteBan;
import com.vkontakte.android.api.newsfeed.NewsfeedGetBanned;
import com.vkontakte.android.ui.MultiSectionAdapter;
import com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public class NewsfeedBanlistActivity extends Activity implements ListImageLoaderWrapper.Listener, AdapterView.OnItemClickListener {
    private BanListAdapter adapter;
    protected FrameLayout contentView;
    private FrameLayout contentWrap;
    private TextView emptyView;
    private ListImageLoaderWrapper imgLoader;
    protected ListView list;
    protected ProgressBar progress;
    private ArrayList<UserProfile> users = new ArrayList<>();
    private ArrayList<UserProfile> groups = new ArrayList<>();
    protected boolean dataLoading = false;

    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        this.contentView = new FrameLayout(this);
        this.contentView.setBackgroundColor(-1);
        if (getIntent().hasExtra("title")) {
            setTitle(getIntent().getStringExtra("title"));
        }
        setContentView(this.contentView);
        this.list = new ListView(this);
        this.imgLoader = new ListImageLoaderWrapper(new PhotosAdapter(), this.list, this);
        ListView listView = this.list;
        BanListAdapter banListAdapter = new BanListAdapter();
        this.adapter = banListAdapter;
        listView.setAdapter((ListAdapter) banListAdapter);
        this.list.setDivider(new ColorDrawable(-1710619));
        this.list.setDividerHeight(Global.scale(1.0f));
        if (Build.VERSION.SDK_INT >= 11) {
            this.list.setCacheColorHint(-1);
            this.list.setBackgroundColor(-1);
        }
        this.list.setVerticalFadingEdgeEnabled(false);
        this.list.setOnScrollListener(this.imgLoader);
        this.list.setSelector(R.drawable.highlight);
        this.list.setPadding(getResources().getDimensionPixelOffset(R.dimen.list_side_padding), 0, getResources().getDimensionPixelOffset(R.dimen.list_side_padding), 0);
        this.list.setScrollBarStyle(33554432);
        this.list.setOnItemClickListener(this);
        this.contentWrap = new FrameLayout(this);
        this.contentWrap.addView(this.list);
        this.emptyView = new TextView(this);
        this.emptyView.setTextAppearance(this, R.style.EmptyTextView);
        this.emptyView.setGravity(17);
        this.emptyView.setText(R.string.news_banlist_empty);
        this.emptyView.setPadding(Global.scale(10.0f), 0, Global.scale(10.0f), 0);
        this.contentWrap.addView(this.emptyView);
        this.list.setEmptyView(this.emptyView);
        this.contentWrap.setVisibility(4);
        this.contentView.addView(this.contentWrap);
        this.progress = new ProgressBar(this);
        FrameLayout.LayoutParams lp2 = new FrameLayout.LayoutParams(Global.scale(40.0f), Global.scale(40.0f));
        lp2.gravity = 17;
        this.progress.setLayoutParams(lp2);
        this.progress.setVisibility(0);
        this.contentView.addView(this.progress);
        getActionBar().setDisplayHomeAsUpEnabled(true);
        loadData();
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() != 16908332) {
            return false;
        }
        finish();
        return true;
    }

    private void loadData() {
        new NewsfeedGetBanned().setCallback(new SimpleCallback<NewsfeedGetBanned.Result>(this) { // from class: com.vkontakte.android.NewsfeedBanlistActivity.1
            @Override // com.vkontakte.android.api.Callback
            public void success(NewsfeedGetBanned.Result r) {
                NewsfeedBanlistActivity.this.users.addAll(r.users);
                NewsfeedBanlistActivity.this.groups.addAll(r.groups);
                NewsfeedBanlistActivity.this.adapter.notifyDataSetChanged();
                ViewUtils.setVisibilityAnimated(NewsfeedBanlistActivity.this.contentWrap, 0);
                ViewUtils.setVisibilityAnimated(NewsfeedBanlistActivity.this.progress, 8);
                NewsfeedBanlistActivity.this.imgLoader.updateImages();
            }
        }).exec(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unban(final int id) {
        new NewsfeedDeleteBan(id).setCallback(new ResultlessCallback(this) { // from class: com.vkontakte.android.NewsfeedBanlistActivity.2
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                if (id > 0) {
                    Iterator it2 = NewsfeedBanlistActivity.this.users.iterator();
                    while (true) {
                        if (!it2.hasNext()) {
                            break;
                        }
                        UserProfile p = (UserProfile) it2.next();
                        if (p.uid == id) {
                            NewsfeedBanlistActivity.this.users.remove(p);
                            break;
                        }
                    }
                    Toast.makeText(NewsfeedBanlistActivity.this, R.string.news_unbanned_user, 1).show();
                } else {
                    Iterator it3 = NewsfeedBanlistActivity.this.groups.iterator();
                    while (true) {
                        if (!it3.hasNext()) {
                            break;
                        }
                        UserProfile p2 = (UserProfile) it3.next();
                        if (p2.uid == id) {
                            NewsfeedBanlistActivity.this.groups.remove(p2);
                            break;
                        }
                    }
                    Toast.makeText(NewsfeedBanlistActivity.this, R.string.news_unbanned_group, 1).show();
                }
                NewsfeedBanlistActivity.this.adapter.notifyDataSetChanged();
                NewsfeedBanlistActivity.this.imgLoader.updateImages();
            }
        }).wrapProgress(this).exec(this);
    }

    @Override // android.app.Activity
    public void onPause() {
        super.onPause();
        this.imgLoader.deactivate();
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        this.imgLoader.activate();
        if (Global.isTablet) {
            this.list.postDelayed(new Runnable() { // from class: com.vkontakte.android.NewsfeedBanlistActivity.3
                @Override // java.lang.Runnable
                public void run() {
                    NewsfeedBanlistActivity.this.adapter.notifyDataSetInvalidated();
                }
            }, 10L);
        }
    }

    protected class BanListAdapter extends MultiSectionAdapter {
        protected BanListAdapter() {
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public View getView(int section, int item, View view) {
            if (view == null) {
                view = View.inflate(NewsfeedBanlistActivity.this, R.layout.news_banlist_item, null);
                view.findViewById(R.id.flist_item_btn).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.NewsfeedBanlistActivity.BanListAdapter.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View v) {
                        NewsfeedBanlistActivity.this.unban(((Integer) v.getTag()).intValue());
                    }
                });
            }
            view.setFocusable(false);
            UserProfile p = (UserProfile) (section == 0 ? NewsfeedBanlistActivity.this.users : NewsfeedBanlistActivity.this.groups).get(item);
            ((TextView) view.findViewById(R.id.flist_item_text)).setText(p.fullName);
            if (NewsfeedBanlistActivity.this.imgLoader.isAlreadyLoaded(p.photo)) {
                ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageBitmap(NewsfeedBanlistActivity.this.imgLoader.get(p.photo));
            } else {
                ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageResource(p.uid > 0 ? R.drawable.user_placeholder : R.drawable.group_placeholder);
            }
            view.findViewById(R.id.flist_item_btn).setTag(Integer.valueOf(p.uid));
            return view;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public String getSectionTitle(int section) {
            switch (section) {
                case 0:
                    return NewsfeedBanlistActivity.this.getResources().getString(R.string.people);
                case 1:
                    return NewsfeedBanlistActivity.this.getResources().getString(R.string.groups);
                default:
                    return null;
            }
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getSectionCount() {
            return 2;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemCount(int section) {
            switch (section) {
                case 0:
                    return NewsfeedBanlistActivity.this.users.size();
                case 1:
                    return NewsfeedBanlistActivity.this.groups.size();
                default:
                    return 0;
            }
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public long getItemId(int section, int item) {
            return 0L;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public boolean isSectionHeaderVisible(int section) {
            switch (section) {
                case 0:
                    return NewsfeedBanlistActivity.this.users.size() > 0;
                case 1:
                    return NewsfeedBanlistActivity.this.groups.size() > 0;
                default:
                    return false;
            }
        }
    }

    private class PhotosAdapter extends MultiSectionImageLoaderAdapter {
        private PhotosAdapter() {
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getSectionCount() {
            return 2;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getItemCount(int section) {
            switch (section) {
                case 0:
                    return NewsfeedBanlistActivity.this.users.size();
                case 1:
                    return NewsfeedBanlistActivity.this.groups.size();
                default:
                    return 0;
            }
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public boolean isSectionHeaderVisible(int section) {
            switch (section) {
                case 0:
                    return NewsfeedBanlistActivity.this.users.size() > 0;
                case 1:
                    return NewsfeedBanlistActivity.this.groups.size() > 0;
                default:
                    return false;
            }
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getImageCountForItem(int section, int item) {
            return 1;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public String getImageURL(int section, int item, int image) {
            switch (section) {
                case 0:
                    return ((UserProfile) NewsfeedBanlistActivity.this.users.get(item)).photo;
                case 1:
                    return ((UserProfile) NewsfeedBanlistActivity.this.groups.get(item)).photo;
                default:
                    return null;
            }
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter, com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            if (item >= NewsfeedBanlistActivity.this.list.getFirstVisiblePosition() && item <= NewsfeedBanlistActivity.this.list.getLastVisiblePosition()) {
                try {
                    View v = NewsfeedBanlistActivity.this.list.getChildAt(item - NewsfeedBanlistActivity.this.list.getFirstVisiblePosition());
                    ((ImageView) v.findViewById(R.id.flist_item_photo)).setImageBitmap(bitmap);
                } catch (Exception e) {
                }
            }
        }
    }

    @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
    public void onScrolledToLastItem() {
    }

    @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
    public void onScrollStarted() {
    }

    @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
    public void onScrollStopped() {
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> arg0, View arg1, int pos, long arg3) {
        int[] p = this.adapter.resolveIndex(pos - this.list.getHeaderViewsCount());
        Bundle args = new Bundle();
        args.putInt("id", (p[0] == 0 ? this.users : this.groups).get(p[1]).uid);
        Navigate.to("ProfileFragment", args, this);
    }
}
