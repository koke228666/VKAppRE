package com.vkontakte.android.fragments;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.ClipboardManager;
import android.text.Html;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.Toast;
import com.google.android.gms.common.GooglePlayServicesUtil;
import com.vkontakte.android.AdAttachment;
import com.vkontakte.android.Attachment;
import com.vkontakte.android.Global;
import com.vkontakte.android.LinkRedirActivity;
import com.vkontakte.android.Log;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.NewPostActivity;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.PackageAddedReceiver;
import com.vkontakte.android.R;
import com.vkontakte.android.ReportContentActivity;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.adsint.AdsintHideAd;
import com.vkontakte.android.api.adsint.AdsintReportAd;
import com.vkontakte.android.api.newsfeed.NewsfeedAddBan;
import com.vkontakte.android.api.newsfeed.NewsfeedUnsubscribe;
import com.vkontakte.android.data.Analytics;
import com.vkontakte.android.data.Posts;
import com.vkontakte.android.ui.CubicBezierInterpolator;
import com.vkontakte.android.ui.FixedScrollListView;
import com.vkontakte.android.ui.HardwareLayerAnimatorListener;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import com.vkontakte.android.ui.posts.PostDisplayItem;
import com.vkontakte.android.ui.posts.PostHighlightDrawable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public abstract class PostListFragment extends PreloadingListFragment<NewsEntry> {
    protected NewsAdapter adapter;
    private PostHighlightDrawable highlight;
    private CubicBezierInterpolator interpolator;
    protected ArrayList<PostDisplayItem> items;
    private View.OnClickListener menuClickListener;
    protected int offset;
    private BroadcastReceiver receiver;
    private ArrayList<Animator> runningAnims;

    protected abstract String getReferer();

    public PostListFragment() {
        super(10);
        this.items = new ArrayList<>();
        this.interpolator = new CubicBezierInterpolator(0.0d, 0.56d, 0.59d, 1.0d);
        this.menuClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PostListFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                PostListFragment.this.showItemOptions(v, (NewsEntry) v.getTag());
            }
        };
        this.offset = 0;
        this.receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.PostListFragment.2
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                if (Posts.ACTION_NEW_POST_BROADCAST.equals(intent.getAction())) {
                    NewsEntry post = (NewsEntry) intent.getParcelableExtra("entry");
                    if (PostListFragment.this.canAddPost(post)) {
                        PostListFragment.this.prepend(post);
                    } else {
                        return;
                    }
                }
                if (Posts.ACTION_POST_DELETED_BROADCAST.equals(intent.getAction())) {
                    PostListFragment.this.remove(intent.getIntExtra("owner_id", 0), intent.getIntExtra("post_id", 0));
                    NewsEntry post2 = (NewsEntry) intent.getParcelableExtra("post");
                    if (post2 != null) {
                        PostListFragment.this.onPostDeleted(post2);
                    }
                }
                if (Posts.ACTION_POST_UPDATED_BROADCAST.equals(intent.getAction())) {
                    PostListFragment.this.update(intent.getIntExtra("owner_id", 0), intent.getIntExtra("post_id", 0), intent.getIntExtra("likes", 0), intent.getIntExtra("comments", -1), intent.getIntExtra("retweets", -1), intent.getBooleanExtra("liked", false), intent.getBooleanExtra("retweeted", false));
                }
                if (Posts.ACTION_POST_REPLACED_BROADCAST.equals(intent.getAction())) {
                    NewsEntry post3 = (NewsEntry) intent.getParcelableExtra("entry");
                    if (PostListFragment.this.getArguments() != null) {
                        String mode = PostListFragment.this.getArguments().getString("mode");
                        if (!"postponed".equals(mode) || post3.flag(2048)) {
                            if ("suggested".equals(mode) && !post3.flag(4096)) {
                                return;
                            }
                        } else {
                            return;
                        }
                    }
                    PostListFragment.this.replace(post3);
                }
                if (Posts.ACTION_RELOAD_FEED.equals(intent.getAction())) {
                    PostListFragment.this.loadData();
                }
            }
        };
        this.runningAnims = new ArrayList<>();
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle state) {
        super.onCreate(state);
        IntentFilter filter = new IntentFilter();
        filter.addAction(Posts.ACTION_NEW_POST_BROADCAST);
        filter.addAction(Posts.ACTION_POST_DELETED_BROADCAST);
        filter.addAction(Posts.ACTION_POST_UPDATED_BROADCAST);
        filter.addAction(Posts.ACTION_POST_REPLACED_BROADCAST);
        filter.addAction(Posts.ACTION_RELOAD_FEED);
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

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        if (getArguments() == null || !getArguments().getBoolean("no_autoload")) {
            loadData();
        }
        int abId = Resources.getSystem().getIdentifier("action_bar_container", "id", "android");
        View actionBarView = getActivity().findViewById(abId);
        if (actionBarView != null) {
            actionBarView.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PostListFragment.3
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    if (PostListFragment.this.list != null) {
                        PostListFragment.this.list.setSelection(0);
                    }
                }
            });
        }
    }

    @Override // com.vkontakte.android.fragments.ContainerFragment, android.app.DialogFragment, android.app.Fragment
    public void onDetach() {
        int abId = Resources.getSystem().getIdentifier("action_bar_container", "id", "android");
        View actionBarView = getActivity().findViewById(abId);
        if (actionBarView != null) {
            actionBarView.setOnClickListener(null);
        }
        super.onDetach();
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListView createListView() {
        return new FixedScrollListView(getActivity()) { // from class: com.vkontakte.android.fragments.PostListFragment.4
            long upTime = 0;

            @Override // android.widget.AbsListView, android.view.View
            public boolean onTouchEvent(MotionEvent ev) {
                if (ev.getAction() == 1) {
                    this.upTime = System.currentTimeMillis();
                    invalidate();
                }
                return super.onTouchEvent(ev);
            }

            @Override // android.widget.ListView, android.widget.AbsListView, android.view.ViewGroup, android.view.View
            public void dispatchDraw(Canvas c) {
                super.dispatchDraw(c);
                if (System.currentTimeMillis() - this.upTime < 400) {
                    invalidate();
                }
            }
        };
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
        for (NewsEntry e : this.data) {
            if (e.type == 11) {
                if (e.retweetOrigTime != 0 && e.retweetOrigTime < TimeUtils.getCurrentTime()) {
                    remove(e.ownerID, e.postID);
                    return;
                }
                for (Attachment att : e.attachments) {
                    if (att instanceof AdAttachment) {
                        ((AdAttachment) att).updateInstallationState();
                    }
                }
                updateList();
            }
        }
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        if (this.adapter == null) {
            this.adapter = new NewsAdapter();
        }
        return this.adapter;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListImageLoaderAdapter getImageLoaderAdapter() {
        return new NewsPhotosAdapter(getPostsOffset());
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected void setListViewAppearance(ListView l) {
        this.contentView.setBackgroundColor(getResources().getColor(R.color.cards_bg));
        l.setDivider(null);
        l.setDividerHeight(0);
        l.setHeaderDividersEnabled(false);
        this.highlight = new PostHighlightDrawable(new Drawable[]{getResources().getDrawable(R.drawable.highlight_post_padded)});
        l.setSelector(this.highlight);
        l.setDrawSelectorOnTop(true);
        l.setOnTouchListener(new View.OnTouchListener() { // from class: com.vkontakte.android.fragments.PostListFragment.5
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v, MotionEvent event) {
                int pos;
                int vpos;
                try {
                    if (event.getAction() == 0 && (pos = PostListFragment.this.list.pointToPosition((int) event.getX(), (int) event.getY())) >= PostListFragment.this.getPostsOffset() + PostListFragment.this.list.getHeaderViewsCount()) {
                        PostDisplayItem sItem = PostListFragment.this.items.get((pos - PostListFragment.this.getPostsOffset()) - PostListFragment.this.list.getHeaderViewsCount());
                        View itemView = PostListFragment.this.list.getChildAt(pos - PostListFragment.this.list.getFirstVisiblePosition());
                        int vTop = itemView.getTop();
                        int vBtm = itemView.getTop() + itemView.getHeight();
                        int top = vTop;
                        int btm = vBtm;
                        int i = 0;
                        for (PostDisplayItem item : PostListFragment.this.items) {
                            if (item.postID == sItem.postID && item.postOwnerID == sItem.postOwnerID && (vpos = PostListFragment.this.getPostsOffset() + i + PostListFragment.this.list.getHeaderViewsCount()) >= PostListFragment.this.list.getFirstVisiblePosition() && vpos <= PostListFragment.this.list.getLastVisiblePosition()) {
                                View vview = PostListFragment.this.list.getChildAt(vpos - PostListFragment.this.list.getFirstVisiblePosition());
                                top = Math.min(top, vview.getTop());
                                btm = Math.max(btm, vview.getTop() + vview.getHeight());
                            }
                            i++;
                        }
                        int extendTop = vTop - top;
                        int extendBtm = btm - vBtm;
                        PostListFragment.this.highlight.extendBottom = extendBtm;
                        PostListFragment.this.highlight.extendTop = extendTop;
                        return false;
                    }
                    return false;
                } catch (Exception e) {
                    return false;
                }
            }
        });
    }

    protected int getPostsOffset() {
        return 0;
    }

    protected void onPostDeleted(NewsEntry post) {
    }

    protected boolean canHideFromFeed() {
        return false;
    }

    protected boolean useFrom() {
        return false;
    }

    protected boolean isFeedbackStyle() {
        return false;
    }

    protected boolean canUnsubscribe() {
        return false;
    }

    protected boolean isPhotosMode() {
        return false;
    }

    protected boolean canAddPost(NewsEntry post) {
        return false;
    }

    /* JADX WARN: Type inference incomplete: some casts might be missing */
    public void prepend(NewsEntry newsEntry) {
        int i = 0;
        int i2 = 0;
        if (this.data.size() > 0 && ((NewsEntry) this.data.get(0)).flag(1024)) {
            i2 = 0 + 1;
            Iterator<PostDisplayItem> it2 = this.items.iterator();
            while (it2.hasNext() && it2.next().postID == ((NewsEntry) this.data.get(0)).postID) {
                i++;
            }
        }
        this.data.add(i2, newsEntry);
        this.offset++;
        this.items.addAll(i, Posts.buildItems(newsEntry, isPhotosMode(), getReferer(), isFeedbackStyle(), canHideFromFeed(), this.menuClickListener, true));
        updateList();
    }

    public void remove(int oid, int pid) {
        Iterator<PostDisplayItem> itr = this.items.iterator();
        while (itr.hasNext()) {
            PostDisplayItem item = itr.next();
            if (item.postID == pid && item.postOwnerID == oid) {
                itr.remove();
            }
        }
        Iterator it2 = this.data.iterator();
        while (true) {
            if (!it2.hasNext()) {
                break;
            }
            NewsEntry e = (NewsEntry) it2.next();
            if (oid == 0 || e.ownerID == oid) {
                if (e.postID == pid) {
                    this.data.remove(e);
                    this.offset--;
                    break;
                }
            }
        }
        updateList();
        if (this.list.getLastVisiblePosition() - this.list.getHeaderViewsCount() >= this.list.getCount()) {
            this.imgLoader.callScrolledToLastItem();
        }
    }

    public void update(int oid, int pid, int likes, int comments, int retweets, boolean liked, boolean retweeted) {
        for (NewsEntry e : this.data) {
            if (oid == 0 || e.ownerID == oid) {
                if (e.postID == pid) {
                    e.numLikes = likes;
                    if (comments != -1) {
                        e.numComments = comments;
                    }
                    if (retweets != -1) {
                        e.numRetweets = retweets;
                    }
                    e.flag(8, liked);
                    if (retweets != -1) {
                        e.flag(4, retweeted);
                    }
                    updateList();
                    return;
                }
            }
        }
    }

    /* JADX WARN: Type inference incomplete: some casts might be missing */
    public void replace(NewsEntry newsEntry) {
        int i = 0;
        int i2 = -1;
        Iterator<PostDisplayItem> it2 = this.items.iterator();
        while (it2.hasNext()) {
            PostDisplayItem next = it2.next();
            if (next.postID == newsEntry.postID && next.postOwnerID == newsEntry.ownerID) {
                if (i2 == -1) {
                    i2 = i;
                }
                it2.remove();
            }
            i++;
        }
        if (i2 != -1) {
            this.items.addAll(Math.max(i2, 0), Posts.buildItems(newsEntry, isPhotosMode(), getReferer(), isFeedbackStyle(), canHideFromFeed(), this.menuClickListener, true));
            int i3 = 0;
            Iterator it3 = this.data.iterator();
            while (true) {
                if (!it3.hasNext()) {
                    break;
                }
                NewsEntry newsEntry2 = (NewsEntry) it3.next();
                if ((newsEntry.ownerID == 0 || newsEntry2.ownerID == newsEntry.ownerID) && newsEntry2.postID == newsEntry.postID) {
                    this.data.set(i3, newsEntry);
                    break;
                }
                i3++;
            }
            updateList();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showItemOptions(View view, final NewsEntry e) {
        ArrayList<String> items = new ArrayList<>();
        final ArrayList<String> acts = new ArrayList<>();
        if (canHideFromFeed() && e.ownerID != Global.uid && e.type != 11 && Global.uid > 0) {
            items.add(getResources().getString(R.string.hide_from_newsfeed));
            acts.add("hide");
        }
        if (e.flag(32) && e.retweetOrigTime > 0) {
            items.add(getResources().getString(R.string.show_original_post));
            acts.add("orig");
        }
        if (e.flag(128) && e.type != 5 && ((e.time + 86400 > TimeUtils.getCurrentTime() || e.flag(4096)) && Global.uid > 0)) {
            items.add(getResources().getString(R.string.edit));
            acts.add("edit");
        }
        if (e.flag(2048)) {
            items.add(getResources().getString(R.string.publish_now));
            acts.add("publish");
        }
        if (e.type != 6 && e.type != 5 && e.type != 7 && e.type != 11) {
            items.add(getResources().getString(R.string.copy_link));
            acts.add("link");
            if (e.flag(64) || e.ownerID == Global.uid || e.userID == Global.uid) {
                items.add(getResources().getString(R.string.delete));
                acts.add("del");
            }
        }
        if (e.flag(65536)) {
            items.add(e.flag(1024) ? getString(R.string.post_unfix) : getString(R.string.post_fix));
            acts.add("fix");
        }
        if (e.type == 11) {
            items.add(getString(R.string.hide));
            acts.add("hide");
        }
        if (Global.uid > 0 && e.userID != Global.uid && ((e.type == 0 || e.type == 1 || e.type == 2 || e.type == 11) && !e.flag(4096) && !e.flag(2048))) {
            items.add(getResources().getString(R.string.report_content));
            acts.add("report");
        }
        if (canUnsubscribe() && Global.uid > 0) {
            items.add(getResources().getString(R.string.comments_unsubscribe));
            acts.add("unsubscribe");
        }
        if (e.extra != null && e.extra.containsKey("ads_debug")) {
            items.add("Ads Debug");
            acts.add("ads_debug");
        }
        PopupMenu pm = new PopupMenu(getActivity(), view);
        for (int i = 0; i < items.size(); i++) {
            pm.getMenu().add(0, i, 0, items.get(i));
        }
        pm.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: com.vkontakte.android.fragments.PostListFragment.6
            @Override // android.widget.PopupMenu.OnMenuItemClickListener
            public boolean onMenuItemClick(MenuItem item) {
                PostListFragment.this.performPostAction((String) acts.get(item.getItemId()), e);
                return true;
            }
        });
        pm.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void performPostAction(String act, final NewsEntry e) {
        if ("hide".equals(act)) {
            hideSource(e);
        }
        if ("link".equals(act)) {
            String ln = "http://openvk.xyz/";
            if (e.type == 0) {
                ln = "http://openvk.xyz/wall";
            } else if (e.type == 2) {
                ln = "http://openvk.xyz/video";
            } else if (e.type == 1) {
                ln = "http://openvk.xyz/photo";
            } else if (e.type == 4) {
                ln = "http://openvk.xyz/topic";
            }
            String ln2 = ln + e.ownerID + "_" + e.postID;
            ClipboardManager cm = (ClipboardManager) getActivity().getSystemService("clipboard");
            cm.setText(ln2);
            Toast.makeText(getActivity(), R.string.link_copied, 0).show();
        }
        if ("orig".equals(act)) {
            String type = "wall";
            if (e.retweetType == 1) {
                type = "photo";
            }
            if (e.retweetType == 2) {
                type = "video";
            }
            getActivity().startActivity(new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://openvk.xyz/" + type + e.retweetUID + "_" + e.retweetOrigId)));
        }
        if ("edit".equals(act)) {
            if (e.flag(32)) {
                Posts.editRepostComment(e, Html.fromHtml(e.retweetText).toString(), getActivity());
                return;
            }
            Intent intent = new Intent(getActivity(), (Class<?>) NewPostActivity.class);
            intent.putExtra("edit", e);
            if (e.flag(2048)) {
                intent.putExtra("public", true);
            }
            getActivity().startActivity(intent);
        }
        if ("del".equals(act)) {
            new VKAlertDialog.Builder(getActivity()).setTitle(R.string.confirm).setMessage(R.string.delete_confirm).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.PostListFragment.7
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    Posts.deletePost(e, PostListFragment.this.getActivity());
                }
            }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
        }
        if ("report".equals(act)) {
            if (e.type == 11) {
                showReportAdDialog(e);
            } else {
                Intent intent2 = new Intent(getActivity(), (Class<?>) ReportContentActivity.class);
                intent2.putExtra("itemID", e.postID);
                intent2.putExtra("ownerID", e.ownerID);
                String type2 = "post";
                if (e.type == 1) {
                    type2 = "photo";
                }
                if (e.type == 2) {
                    type2 = "video";
                }
                intent2.putExtra("type", type2);
                getActivity().startActivity(intent2);
            }
        }
        if ("publish".equals(act)) {
            Posts.publishPostponed(e, getActivity(), null);
        }
        if ("unsubscribe".equals(act)) {
            new NewsfeedUnsubscribe(e.ownerID, e.postID, e.type).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.PostListFragment.8
                @Override // com.vkontakte.android.api.ResultlessCallback
                public void success() {
                    PostListFragment.this.remove(e.ownerID, e.postID);
                }
            }).wrapProgress(getActivity()).exec(getActivity());
        }
        if ("fix".equals(act)) {
            Posts.toggleFixed(e, getActivity(), null);
        }
        if ("ads_debug".equals(act)) {
            final WebView wv = new WebView(getActivity());
            wv.loadData(e.extra.getString("ads_debug"), "text/html", "UTF-8");
            AlertDialog dlg = new VKAlertDialog.Builder(getActivity()).setTitle("Ads Debug").setView(wv).setPositiveButton(R.string.close, (DialogInterface.OnClickListener) null).show();
            dlg.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.vkontakte.android.fragments.PostListFragment.9
                @Override // android.content.DialogInterface.OnDismissListener
                public void onDismiss(DialogInterface dialog) {
                    wv.destroy();
                }
            });
        }
    }

    private void showReportAdDialog(final NewsEntry e) {
        new VKAlertDialog.Builder(getActivity()).setTitle(R.string.report_content).setItems(R.array.ad_report_reasons, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.PostListFragment.10
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                String data = null;
                for (Attachment att : e.attachments) {
                    if (att instanceof AdAttachment) {
                        data = ((AdAttachment) att).data;
                    }
                }
                if (data != null) {
                    new AdsintReportAd(data, PostListFragment.this.getResources().getStringArray(R.array.ad_report_reasons_api)[which]).persist(null, null).exec();
                    PostListFragment.this.remove(e.ownerID, e.postID);
                    Toast.makeText(PostListFragment.this.getActivity(), R.string.report_sent, 0).show();
                }
            }
        }).show();
    }

    private void hideSource(final NewsEntry de) {
        if (de.type == 11) {
            String data = null;
            for (Attachment att : de.attachments) {
                if (att instanceof AdAttachment) {
                    data = ((AdAttachment) att).data;
                }
            }
            if (data != null) {
                new AdsintHideAd(data).persist(null, null).exec();
                remove(de.ownerID, de.postID);
                return;
            }
            return;
        }
        new NewsfeedAddBan(de.ownerID).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.PostListFragment.11
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                ArrayList<NewsEntry> toRemove = new ArrayList<>();
                for (NewsEntry e : PostListFragment.this.data) {
                    if (e.userID == de.ownerID) {
                        toRemove.add(e);
                    }
                }
                for (NewsEntry e2 : PostListFragment.this.preloadedData) {
                    if (e2.userID == de.ownerID) {
                        toRemove.add(e2);
                    }
                }
                Iterator<NewsEntry> it2 = toRemove.iterator();
                while (it2.hasNext()) {
                    PostListFragment.this.data.remove(it2.next());
                }
                Iterator<PostDisplayItem> itr = PostListFragment.this.items.iterator();
                while (itr.hasNext()) {
                    PostDisplayItem item = itr.next();
                    if (item.postOwnerID == de.ownerID) {
                        itr.remove();
                    }
                }
                Toast.makeText(PostListFragment.this.getActivity(), de.ownerID > 0 ? R.string.news_banned_user : R.string.news_banned_group, 1).show();
                PostListFragment.this.updateList();
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> adapterView, View view, int pos, long id) {
        Intent intent;
        try {
            PostDisplayItem item = this.items.get((pos - this.list.getHeaderViewsCount()) - getPostsOffset());
            NewsEntry e = null;
            Iterator it2 = this.data.iterator();
            while (true) {
                if (!it2.hasNext()) {
                    break;
                }
                NewsEntry post = (NewsEntry) it2.next();
                if (post.ownerID == item.postOwnerID && post.postID == item.postID) {
                    e = post;
                    break;
                }
            }
            if (e != null && e.type != 6 && e.type != 7) {
                if (e.type == 11) {
                    for (Attachment att : e.attachments) {
                        if (att instanceof AdAttachment) {
                            AdAttachment ad = (AdAttachment) att;
                            for (String url : ad.statClickURLs) {
                                Analytics.trackExternal(url);
                            }
                            if (ad.appPackage == null || ad.appPackage.length() == 0) {
                                if ("play.google.com".equals(Uri.parse(ad.link).getHost())) {
                                    Intent intent2 = new Intent("android.intent.action.VIEW", Uri.parse(ad.link));
                                    intent2.setPackage(GooglePlayServicesUtil.GOOGLE_PLAY_STORE_PACKAGE);
                                    startActivity(intent2);
                                } else if (ad.linkTarget == 1) {
                                    final ProgressDialog progress = new ProgressDialog(getActivity());
                                    progress.setMessage(getString(R.string.loading));
                                    progress.setCancelable(false);
                                    progress.show();
                                    final WebView wv = new WebView(getActivity());
                                    wv.setVisibility(8);
                                    wv.setWebViewClient(new WebViewClient() { // from class: com.vkontakte.android.fragments.PostListFragment.12
                                        @Override // android.webkit.WebViewClient
                                        public boolean shouldOverrideUrlLoading(WebView view2, String url2) {
                                            Uri uri = Uri.parse(url2);
                                            if (("http".equals(uri.getScheme()) || "https".equals(uri.getScheme())) && !"play.google.com".equals(uri.getHost())) {
                                                view2.loadUrl(url2);
                                                return true;
                                            }
                                            Intent intent3 = new Intent("android.intent.action.VIEW", uri);
                                            if ("play.google.com".equals(uri.getHost())) {
                                                intent3.setPackage(GooglePlayServicesUtil.GOOGLE_PLAY_STORE_PACKAGE);
                                            }
                                            PostListFragment.this.startActivity(intent3);
                                            view2.destroy();
                                            progress.dismiss();
                                            ((ViewGroup) PostListFragment.this.getActivity().getWindow().getDecorView()).removeView(view2);
                                            return true;
                                        }

                                        @Override // android.webkit.WebViewClient
                                        public void onReceivedError(WebView view2, int errorCode, String description, String failingUrl) {
                                            Toast.makeText(PostListFragment.this.getActivity(), R.string.err_text, 0).show();
                                            view2.destroy();
                                            progress.dismiss();
                                            ((ViewGroup) PostListFragment.this.getActivity().getWindow().getDecorView()).removeView(view2);
                                        }
                                    });
                                    wv.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.PostListFragment.13
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            if (PostListFragment.this.getActivity() != null && wv.getParent() != null) {
                                                wv.destroy();
                                                ((ViewGroup) wv.getParent()).removeView(wv);
                                                progress.dismiss();
                                                Toast.makeText(PostListFragment.this.getActivity(), R.string.err_text, 0).show();
                                            }
                                        }
                                    }, 10000L);
                                    ((ViewGroup) getActivity().getWindow().getDecorView()).addView(wv);
                                    wv.getSettings().setJavaScriptEnabled(true);
                                    wv.loadUrl(ad.link);
                                } else if (ad.linkTarget == 2) {
                                    Bundle args = new Bundle();
                                    args.putString("url", ad.link);
                                    args.putBoolean("open_internally", true);
                                    Navigate.to("WebViewFragment", args, getActivity());
                                } else {
                                    Intent intent3 = new Intent("android.intent.action.VIEW", Uri.parse(ad.link));
                                    if (ad.link.contains("//openvk.xyz")) {
                                        intent3.setComponent(new ComponentName(getActivity(), (Class<?>) LinkRedirActivity.class));
                                    }
                                    startActivity(intent3);
                                }
                                Analytics.track("ads/click_open_link_url").addParam("ad_data", ad.data).addParam("ads_device_id", Analytics.getDeviceID()).sendNow();
                            } else if (ad.installed) {
                                if (ad.deepLink != null && ad.deepLink.length() > 0) {
                                    intent = new Intent("android.intent.action.VIEW", Uri.parse(ad.deepLink));
                                    intent.setPackage(ad.appPackage);
                                } else {
                                    intent = getActivity().getPackageManager().getLaunchIntentForPackage(ad.appPackage);
                                }
                                startActivity(intent);
                                Analytics.track("ads/click_open_app").addParam("ad_data", ad.data).addParam("ads_device_id", Analytics.getDeviceID()).sendNow();
                            } else {
                                try {
                                    startActivity(new Intent("android.intent.action.VIEW", Uri.parse("market://details?id=" + ad.appPackage)));
                                    getActivity().getSharedPreferences("pending_installs", 0).edit().putString(ad.appPackage, ((System.currentTimeMillis() / 1000) + 86400) + "~" + ad.data).commit();
                                    Analytics.track("ads/click_install_app").addParam("ad_data", ad.data).addParam("ads_device_id", Analytics.getDeviceID()).sendNow();
                                    getActivity().getPackageManager().setComponentEnabledSetting(new ComponentName(getActivity(), (Class<?>) PackageAddedReceiver.class), 1, 1);
                                } catch (ActivityNotFoundException e2) {
                                    startActivity(new Intent("android.intent.action.VIEW", Uri.parse(ad.link)));
                                    Analytics.track("ads/click_open_link_url").addParam("ad_data", ad.data).addParam("ads_device_id", Analytics.getDeviceID()).addParam("no_google_play", 1).sendNow();
                                }
                            }
                        }
                    }
                    return;
                }
                if (e.type == 4) {
                    Bundle args2 = new Bundle();
                    args2.putCharSequence("title", e.text);
                    args2.putInt("gid", -e.ownerID);
                    args2.putInt("tid", e.postID);
                    args2.putInt("offset", e.numComments - (e.numComments % 20));
                    Navigate.to("BoardTopicViewFragment", args2, getActivity());
                    return;
                }
                if (e.type == 5) {
                    startActivity(new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://openvk.xyz/wall" + e.ownerID + "_" + e.extra.getInt("parent_post") + "?reply=" + e.postID)));
                    return;
                }
                Bundle args3 = new Bundle();
                args3.putParcelable("entry", e);
                Navigate.to("PostViewFragment", args3, getActivity());
            }
        } catch (Exception x) {
            Log.w("vk", x);
        }
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void appendItems(List<NewsEntry> posts) {
        Iterator<NewsEntry> itr = posts.iterator();
        while (itr.hasNext()) {
            NewsEntry e = itr.next();
            if (e.type == 11) {
                if (e.retweetOrigTime != 0 && e.retweetOrigTime < TimeUtils.getCurrentTime()) {
                    itr.remove();
                } else {
                    for (Attachment att : e.attachments) {
                        if (att instanceof AdAttachment) {
                            ((AdAttachment) att).updateInstallationState();
                        }
                    }
                }
            }
            this.items.addAll(Posts.buildItems(e, isPhotosMode(), getReferer(), isFeedbackStyle(), canHideFromFeed(), this.menuClickListener, true));
        }
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void prependItems(List<NewsEntry> posts) {
        Log.i("vk", "prepend " + posts.size() + " items");
        ArrayList<PostDisplayItem> tmp = new ArrayList<>();
        for (NewsEntry e : posts) {
            tmp.addAll(Posts.buildItems(e, isPhotosMode(), getReferer(), isFeedbackStyle(), canHideFromFeed(), this.menuClickListener, true));
        }
        this.items.addAll(0, tmp);
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void clearItems() {
        Log.v("vk", "clear items");
        this.items.clear();
        updateList();
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected String getEmptyText() {
        return getString(R.string.no_posts);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    public void onDataLoaded(final List<NewsEntry> d, final boolean more) {
        if (this.refreshing) {
            ArrayList<Animator> anims = new ArrayList<>();
            for (int i = 0; i < this.list.getChildCount(); i++) {
                View c = this.list.getChildAt(i);
                String id = (String) c.getTag(R.id.tag_real_post);
                if (id != null) {
                    ObjectAnimator oa = ObjectAnimator.ofFloat(c, "alpha", 1.0f, 0.0f);
                    oa.addListener(new HardwareLayerAnimatorListener());
                    anims.add(oa);
                }
            }
            AnimatorSet anim = new AnimatorSet();
            anim.playTogether(anims);
            anim.setDuration(200L);
            this.runningAnims.add(anim);
            anim.addListener(new AnimatorListenerAdapter() { // from class: com.vkontakte.android.fragments.PostListFragment.14
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator anim2) {
                    PostListFragment.super.onDataLoaded(d, more);
                    PostListFragment.this.runningAnims.remove(anim2);
                    PostListFragment.this.animateItemsIn();
                }
            });
            anim.start();
            return;
        }
        boolean needAnim = this.data.size() == 0;
        super.onDataLoaded(d, more);
        if (needAnim) {
            animateItemsIn();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void animateItemsIn() {
        if (this.list != null) {
            this.list.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.vkontakte.android.fragments.PostListFragment.15
                @Override // android.view.ViewTreeObserver.OnPreDrawListener
                public boolean onPreDraw() {
                    if (PostListFragment.this.list == null) {
                        return false;
                    }
                    PostListFragment.this.list.getViewTreeObserver().removeOnPreDrawListener(this);
                    HashMap<String, Integer> heights = new HashMap<>();
                    for (int i = 0; i < PostListFragment.this.list.getChildCount(); i++) {
                        View c = PostListFragment.this.list.getChildAt(i);
                        String id = (String) c.getTag(R.id.tag_real_post);
                        if (id != null) {
                            if (!heights.containsKey(id)) {
                                heights.put(id, 0);
                            }
                            heights.put(id, Integer.valueOf(heights.get(id).intValue() + c.getHeight()));
                        }
                    }
                    int offset = 0;
                    int delay = -60;
                    String prevId = "";
                    ArrayList<Animator> anims = new ArrayList<>();
                    for (int i2 = 0; i2 < PostListFragment.this.list.getChildCount(); i2++) {
                        View c2 = PostListFragment.this.list.getChildAt(i2);
                        String id2 = (String) c2.getTag(R.id.tag_real_post);
                        if (id2 != null) {
                            if (!prevId.equals(id2)) {
                                offset = 0;
                                delay += 60;
                            }
                            c2.setPivotY((heights.get(id2).intValue() / 2) - offset);
                            c2.setPivotX(c2.getWidth() / 2);
                            offset += c2.getHeight();
                            prevId = id2;
                            ObjectAnimator oa = ObjectAnimator.ofFloat(c2, "alpha", 0.0f, 1.0f);
                            oa.setStartDelay(delay);
                            anims.add(oa);
                            ObjectAnimator oa2 = ObjectAnimator.ofFloat(c2, "translationY", PostListFragment.this.list.getHeight() / 2, 0.0f);
                            oa2.setStartDelay(delay);
                            oa2.addListener(new HardwareLayerAnimatorListener());
                            anims.add(oa2);
                            c2.setAlpha(0.0f);
                        }
                    }
                    final AnimatorSet set = new AnimatorSet();
                    set.playTogether(anims);
                    set.setDuration(300L);
                    set.setInterpolator(PostListFragment.this.interpolator);
                    PostListFragment.this.runningAnims.add(set);
                    set.addListener(new AnimatorListenerAdapter() { // from class: com.vkontakte.android.fragments.PostListFragment.15.1
                        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                        public void onAnimationEnd(Animator anim) {
                            PostListFragment.this.runningAnims.remove(set);
                            if (PostListFragment.this.list != null) {
                                for (int i3 = 0; i3 < PostListFragment.this.list.getChildCount(); i3++) {
                                    View c3 = PostListFragment.this.list.getChildAt(i3);
                                    String id3 = (String) c3.getTag(R.id.tag_real_post);
                                    if (id3 != null) {
                                        c3.setTranslationY(0.0f);
                                        c3.setAlpha(1.0f);
                                    }
                                }
                            }
                        }
                    });
                    set.start();
                    return true;
                }
            });
        }
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
    public void onScrollStarted() {
        super.onScrollStarted();
        if (this.runningAnims.size() > 0) {
            for (Animator anim : this.runningAnims) {
                anim.cancel();
            }
            this.runningAnims.clear();
        }
    }

    protected class NewsAdapter extends BaseAdapter {
        protected NewsAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return PostListFragment.this.items.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int pos) {
            return Integer.valueOf(pos);
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return position;
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean isEnabled(int position) {
            return PostListFragment.this.items.get(position).clickable;
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean areAllItemsEnabled() {
            return false;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getViewTypeCount() {
            return 20;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getItemViewType(int pos) {
            return PostListFragment.this.items.get(pos).getType();
        }

        @Override // android.widget.Adapter
        public View getView(int position, View cview, ViewGroup group) {
            View view;
            PostDisplayItem item = PostListFragment.this.items.get(position);
            try {
                view = item.getView(PostListFragment.this.getActivity(), cview);
            } catch (Exception e) {
                view = item.getView(PostListFragment.this.getActivity(), null);
            }
            for (int i = 0; i < item.getImageCount(); i++) {
                String url = item.getImageURL(i);
                if (PostListFragment.this.imgLoader.isAlreadyLoaded(url)) {
                    item.setImage(i, view, PostListFragment.this.imgLoader.get(url), true);
                } else {
                    item.setImage(i, view, null, false);
                }
            }
            int bg = 0;
            switch (item.bgType) {
                case 0:
                    bg = R.drawable.bg_post_comments_mid_nosep;
                    break;
                case 1:
                    bg = R.drawable.bg_post_comments_top;
                    break;
                case 2:
                    bg = R.drawable.bg_post_comments_btm_nosep;
                    break;
            }
            if (bg != 0) {
                view.setBackgroundResource(bg);
            }
            view.setLayoutParams(new AbsListView.LayoutParams(-1, -2));
            view.setTag(R.id.tag_real_post, item.postOwnerID + "_" + item.postID);
            view.setAlpha(1.0f);
            view.setTranslationY(0.0f);
            return view;
        }
    }

    protected class NewsPhotosAdapter implements ListImageLoaderAdapter {
        int offset;

        public NewsPhotosAdapter(int offset) {
            this.offset = offset;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return PostListFragment.this.items.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return PostListFragment.this.items.get(item).getImageCount();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            return PostListFragment.this.items.get(item).getImageURL(image);
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int _item, int image, Bitmap bitmap) {
            int item;
            View view;
            if (PostListFragment.this.list != null && (item = _item + PostListFragment.this.getPostsOffset() + PostListFragment.this.list.getHeaderViewsCount()) >= PostListFragment.this.list.getFirstVisiblePosition() && item <= PostListFragment.this.list.getLastVisiblePosition() && (view = PostListFragment.this.list.getChildAt(item - PostListFragment.this.list.getFirstVisiblePosition())) != null) {
                try {
                    PostListFragment.this.items.get(_item).setImage(image, view, bitmap, false);
                } catch (Exception x) {
                    Log.w("vk", x);
                }
            }
        }
    }
}
