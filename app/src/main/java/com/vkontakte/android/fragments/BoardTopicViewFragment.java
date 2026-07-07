package com.vkontakte.android.fragments;

import android.app.Activity;
import android.app.Fragment;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Parcelable;
import android.support.v4.widget.ExploreByTouchHelper;
import android.text.ClipboardManager;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.vkontakte.android.ActivityUtils;
import com.vkontakte.android.Attachment;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImageAttachment;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.NewsItemView;
import com.vkontakte.android.PollAttachView;
import com.vkontakte.android.R;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.ZhukovLayout;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.PollOption;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.board.BoardAddComment;
import com.vkontakte.android.api.board.BoardComment;
import com.vkontakte.android.api.board.BoardDeleteComment;
import com.vkontakte.android.api.board.BoardGetComments;
import com.vkontakte.android.ui.FixedScrollListView;
import com.vkontakte.android.ui.InverseAbsListViewDelegate;
import com.vkontakte.android.ui.PaginationView;
import com.vkontakte.android.ui.WriteBar;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import uk.co.senab.actionbarpulltorefresh.library.ActionBarPullToRefresh;
import uk.co.senab.actionbarpulltorefresh.library.PullToRefreshLayout;
import uk.co.senab.actionbarpulltorefresh.library.listeners.OnRefreshListener;

/* JADX INFO: loaded from: classes.dex */
public class BoardTopicViewFragment extends VKFragment implements ListImageLoaderWrapper.ExtendedListener, AdapterView.OnItemClickListener, AdapterView.OnItemLongClickListener, View.OnClickListener, PaginationView.Listener, OnRefreshListener {
    private CommentsAdapter adapter;
    private ProgressBar bigProgress;
    private WriteBar commentBar;
    private LinearLayout contentView;
    private TextView createHint;
    private View focusable;
    protected FrameLayout footerView;
    protected FrameLayout headerView;
    private ListImageLoaderWrapper imgLoader;
    private int lastUpdated;
    private ListView list;
    protected TextView noNewsView;
    private PaginationView pagination;
    private LinearLayout pollWrap;
    private PullToRefreshLayout wrapView;
    private ArrayList<BoardComment> comments = new ArrayList<>();
    private ArrayList<BoardComment> preloadedComments = new ArrayList<>();
    private ArrayList<BoardComment> preloadedUpComments = new ArrayList<>();
    private boolean preloading = false;
    private boolean preloadOnReady = false;
    private boolean moreAvailable = false;
    private boolean dataLoading = false;
    private boolean preloadingUp = false;
    private boolean preloadUpOnReady = false;
    private ArrayList<View> visibleViews = new ArrayList<>();
    private int currentPage = -1;
    private int startOffset = 0;
    private boolean resetScroll = false;
    private boolean sendingComment = false;
    private APIRequest refreshReq = null;
    private APIRequest loadUpReq = null;
    private boolean ignoreNextScroll = false;
    private boolean ignoreScrollEvents = true;
    private boolean firstLoad = true;

    @Override // android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        if (getArguments().containsKey("title")) {
            setTitle(getArguments().getCharSequence("title"));
        }
        ActivityUtils.setBeamLink(act, "topic-" + getArguments().getInt("gid", 0) + "_" + getArguments().getInt("tid"));
        this.startOffset = getArguments().getInt("offset", 0);
        if (this.startOffset < 0) {
            this.startOffset = 0;
        }
        if (this.startOffset > 0) {
            this.resetScroll = true;
        }
        this.wrapView = new PullToRefreshLayout(act);
        this.wrapView.setBackgroundColor(-1);
        this.footerView = new FrameLayout(act);
        ProgressBar pb = new ProgressBar(act);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Global.scale(30.0f), Global.scale(30.0f));
        lp.gravity = 17;
        pb.setLayoutParams(lp);
        this.footerView.setPadding(0, Global.scale(7.0f), 0, Global.scale(7.0f));
        this.footerView.addView(pb);
        pb.setVisibility(8);
        this.headerView = new FrameLayout(act);
        ProgressBar pb2 = new ProgressBar(act);
        FrameLayout.LayoutParams lp2 = new FrameLayout.LayoutParams(Global.scale(30.0f), Global.scale(44.0f));
        lp2.gravity = 17;
        pb2.setLayoutParams(lp2);
        pb2.setPadding(0, Global.scale(7.0f), 0, Global.scale(7.0f));
        this.headerView.addView(pb2);
        pb2.setVisibility(8);
        this.pollWrap = new LinearLayout(act);
        this.pollWrap.setPadding(Global.scale(5.0f), 0, Global.scale(5.0f), 0);
        this.list = new FixedScrollListView(act);
        this.list.addFooterView(this.footerView, null, false);
        this.list.addHeaderView(this.headerView, null, false);
        this.list.addHeaderView(this.pollWrap, null, false);
        ListView listView = this.list;
        CommentsAdapter commentsAdapter = new CommentsAdapter();
        this.adapter = commentsAdapter;
        listView.setAdapter((ListAdapter) commentsAdapter);
        this.list.setDivider(null);
        this.list.setBackgroundColor(-2039584);
        this.list.setVerticalFadingEdgeEnabled(false);
        this.list.setVerticalScrollBarEnabled(false);
        this.list.setOnItemClickListener(this);
        this.list.setOnItemLongClickListener(this);
        this.list.setSelector(new ColorDrawable(0));
        this.wrapView.addView(this.list);
        this.noNewsView = new TextView(act);
        this.noNewsView.setTextColor(-8947849);
        this.noNewsView.setText(R.string.no_news);
        this.noNewsView.setTextSize(17.0f);
        this.noNewsView.setGravity(17);
        FrameLayout.LayoutParams lparams = new FrameLayout.LayoutParams(-1, -2);
        lparams.gravity = 17;
        this.noNewsView.setLayoutParams(lparams);
        this.noNewsView.setVisibility(8);
        this.wrapView.addView(this.noNewsView);
        this.bigProgress = new ProgressBar(act);
        FrameLayout.LayoutParams lp22 = new FrameLayout.LayoutParams(-2, -2);
        lp22.gravity = 17;
        this.bigProgress.setLayoutParams(lp22);
        this.bigProgress.setVisibility(0);
        this.wrapView.addView(this.bigProgress);
        this.pagination = new PaginationView(act);
        this.pagination.setVisibility(8);
        this.pagination.setListener(this);
        this.wrapView.addView(this.pagination);
        this.imgLoader = new ListImageLoaderWrapper(new CommentPhotosAdapter(), this.list, this);
        this.contentView = new LinearLayout(act);
        this.contentView.setOrientation(1);
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(-1, -1, 1.0f);
        this.wrapView.setLayoutParams(lp1);
        this.contentView.addView(this.wrapView);
        this.focusable = new View(act);
        this.focusable.setFocusable(true);
        this.focusable.setFocusableInTouchMode(true);
        this.focusable.setLayoutParams(new LinearLayout.LayoutParams(0, 0));
        this.focusable.requestFocus();
        this.contentView.addView(this.focusable);
        this.commentBar = new WriteBar(act);
        View shadow = new View(act);
        shadow.setBackgroundResource(R.drawable.bottom_shadow_comments);
        LinearLayout.LayoutParams lpcbs = new LinearLayout.LayoutParams(-1, Global.scale(2.0f));
        lpcbs.topMargin = Global.scale(-2.0f);
        this.contentView.addView(shadow, lpcbs);
        this.contentView.addView(this.commentBar);
        if (getArguments().containsKey("is_closed")) {
            this.commentBar.setVisibility(8);
        }
        this.commentBar.findViewById(R.id.writebar_send).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.BoardTopicViewFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (BoardTopicViewFragment.this.commentBar.isUploading()) {
                    BoardTopicViewFragment.this.waitAndSendComment();
                } else {
                    BoardTopicViewFragment.this.sendComment();
                }
            }
        });
        this.commentBar.setFragment(this);
        this.commentBar.setUploadType(true, -getArguments().getInt("gid", 0));
        this.commentBar.setAttachLimits(10, false);
        if (getArguments().getInt("tid", 0) != -1) {
            loadData();
        } else {
            this.bigProgress.setVisibility(8);
            this.createHint = new TextView(act);
            this.createHint.setText(R.string.create_topic_explain);
            this.createHint.setTextColor(ExploreByTouchHelper.INVALID_ID);
            this.createHint.setTextSize(18.0f);
            this.createHint.setPadding(Global.scale(12.0f), 0, Global.scale(12.0f), 0);
            this.createHint.setGravity(17);
            this.wrapView.addView(this.createHint);
        }
        ActionBarPullToRefresh.from(getActivity()).allChildrenArePullable().listener(this).useViewDelegate(AbsListView.class, new InverseAbsListViewDelegate()).setup(this.wrapView);
        this.wrapView.setInverse(true);
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return this.contentView;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void waitAndSendComment() {
        final ProgressDialog progress = new ProgressDialog(getActivity());
        progress.setMessage(getString(R.string.loading));
        progress.setCancelable(true);
        progress.setCanceledOnTouchOutside(false);
        progress.show();
        Runnable onDone = new Runnable() { // from class: com.vkontakte.android.fragments.BoardTopicViewFragment.2
            @Override // java.lang.Runnable
            public void run() {
                progress.dismiss();
                BoardTopicViewFragment.this.sendComment();
            }
        };
        Runnable onFailed = new Runnable() { // from class: com.vkontakte.android.fragments.BoardTopicViewFragment.3
            @Override // java.lang.Runnable
            public void run() {
                progress.dismiss();
                Toast.makeText(BoardTopicViewFragment.this.getActivity(), R.string.error, 0).show();
            }
        };
        this.commentBar.waitForUploads(onDone, onFailed);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadData() {
        this.dataLoading = true;
        this.refreshReq = new BoardGetComments(getArguments().getInt("gid", 0), getArguments().getInt("tid", 0), this.startOffset + this.comments.size(), (this.preloading || this.comments.size() == 0) ? 40 : 20).setCallback(new Callback<BoardGetComments.Result>() { // from class: com.vkontakte.android.fragments.BoardTopicViewFragment.4
            @Override // com.vkontakte.android.api.Callback
            public void success(BoardGetComments.Result res) {
                for (BoardComment comment : res.comments) {
                    DisplayMetrics metrics = VKApplication.context.getResources().getDisplayMetrics();
                    int tSize = Math.min(Math.min(metrics.widthPixels, metrics.heightPixels) - Global.scale(95.0f), 604);
                    ZhukovLayout.processThumbs(tSize, (int) (tSize * 0.666f), comment.attachments);
                }
                if (BoardTopicViewFragment.this.preloading) {
                    BoardTopicViewFragment.this.preloadedComments.addAll(BoardTopicViewFragment.this.comments);
                } else if (res.comments.size() > 20) {
                    BoardTopicViewFragment.this.comments.addAll(res.comments.subList(0, 20));
                    BoardTopicViewFragment.this.preloadedComments.addAll(res.comments.subList(20, res.comments.size()));
                } else {
                    BoardTopicViewFragment.this.comments.addAll(res.comments);
                }
                BoardTopicViewFragment.this.preloading = false;
                if (BoardTopicViewFragment.this.preloadOnReady) {
                    BoardTopicViewFragment.this.preloading = true;
                    BoardTopicViewFragment.this.preloadOnReady = false;
                    BoardTopicViewFragment.this.loadData();
                }
                BoardTopicViewFragment.this.list.setVisibility(0);
                BoardTopicViewFragment.this.updateList();
                if (BoardTopicViewFragment.this.resetScroll) {
                    BoardTopicViewFragment.this.list.setSelection(BoardTopicViewFragment.this.list.getHeaderViewsCount());
                    BoardTopicViewFragment.this.resetScroll = false;
                }
                BoardTopicViewFragment.this.moreAvailable = BoardTopicViewFragment.this.comments.size() + BoardTopicViewFragment.this.startOffset < res.total;
                BoardTopicViewFragment.this.bigProgress.setVisibility(8);
                BoardTopicViewFragment.this.footerView.getChildAt(0).setVisibility(BoardTopicViewFragment.this.moreAvailable ? 0 : 8);
                BoardTopicViewFragment.this.headerView.getChildAt(0).setVisibility(BoardTopicViewFragment.this.startOffset > 0 ? 0 : 8);
                int pages = (int) Math.ceil(res.total / 20.0f);
                if (pages > 1) {
                    BoardTopicViewFragment.this.pagination.setPageCount(pages);
                    if (BoardTopicViewFragment.this.firstLoad) {
                        BoardTopicViewFragment.this.pagination.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.BoardTopicViewFragment.4.1
                            @Override // java.lang.Runnable
                            public void run() {
                                BoardTopicViewFragment.this.ignoreNextScroll = true;
                                BoardTopicViewFragment.this.ignoreScrollEvents = false;
                                BoardTopicViewFragment.this.pagination.setVisibility(0);
                                BoardTopicViewFragment.this.pagination.hideNow();
                            }
                        }, 300L);
                        BoardTopicViewFragment.this.firstLoad = false;
                    }
                }
                if (res.pollQuestion != null && BoardTopicViewFragment.this.pollWrap.getChildCount() == 0) {
                    PollAttachView av = new PollAttachView(BoardTopicViewFragment.this.getActivity(), -BoardTopicViewFragment.this.getArguments().getInt("gid", 0), res.pollID);
                    av.isBoard = true;
                    av.onLoaded(res.pollQuestion, res.pollUserAnswer, (PollOption[]) res.pollOptions.toArray(new PollOption[0]), false);
                    BoardTopicViewFragment.this.pollWrap.addView(av);
                    BoardTopicViewFragment.this.pollWrap.setBackgroundResource(R.drawable.bg_post);
                }
                BoardTopicViewFragment.this.refreshReq = null;
                BoardTopicViewFragment.this.dataLoading = false;
                BoardTopicViewFragment.this.lastUpdated = (int) (System.currentTimeMillis() / 1000);
                if (BoardTopicViewFragment.this.wrapView.isRefreshing()) {
                    BoardTopicViewFragment.this.wrapView.setRefreshComplete();
                }
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                BoardTopicViewFragment.this.refreshReq = null;
                BoardTopicViewFragment.this.dataLoading = false;
            }
        }).exec(this.contentView);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadDataUp() {
        this.dataLoading = true;
        this.loadUpReq = new BoardGetComments(getArguments().getInt("gid", 0), getArguments().getInt("tid", 0), this.startOffset - 20, 20).setCallback(new Callback<BoardGetComments.Result>() { // from class: com.vkontakte.android.fragments.BoardTopicViewFragment.5
            @Override // com.vkontakte.android.api.Callback
            public void success(BoardGetComments.Result res) {
                for (BoardComment comment : BoardTopicViewFragment.this.comments) {
                    DisplayMetrics metrics = VKApplication.context.getResources().getDisplayMetrics();
                    int tSize = Math.min(Math.min(metrics.widthPixels, metrics.heightPixels) - Global.scale(95.0f), 604);
                    ZhukovLayout.processThumbs(tSize, (int) (tSize * 0.666f), comment.attachments);
                }
                if (!BoardTopicViewFragment.this.preloadingUp || BoardTopicViewFragment.this.comments.size() > 20) {
                    if (BoardTopicViewFragment.this.comments.size() > 20) {
                        BoardTopicViewFragment.this.comments.addAll(0, res.comments.subList(20, res.comments.size()));
                        BoardTopicViewFragment.this.preloadedUpComments.addAll(res.comments.subList(0, 20));
                    } else {
                        BoardTopicViewFragment.this.comments.addAll(0, res.comments);
                    }
                } else {
                    BoardTopicViewFragment.this.preloadedUpComments.addAll(res.comments);
                }
                BoardTopicViewFragment.this.preloadingUp = false;
                int firstVisible = BoardTopicViewFragment.this.list.getFirstVisiblePosition();
                int itemOffset = -1;
                if (firstVisible == 0) {
                    if (BoardTopicViewFragment.this.list.getChildCount() > 3) {
                        firstVisible += 2;
                        itemOffset = BoardTopicViewFragment.this.list.getChildAt(3).getTop();
                    }
                } else if (firstVisible == 1) {
                    if (BoardTopicViewFragment.this.list.getChildCount() > 2) {
                        firstVisible++;
                        itemOffset = BoardTopicViewFragment.this.list.getChildAt(2).getTop();
                    }
                } else if (BoardTopicViewFragment.this.list.getChildCount() > 1) {
                    itemOffset = BoardTopicViewFragment.this.list.getChildAt(1).getTop();
                }
                if (BoardTopicViewFragment.this.preloadUpOnReady) {
                    BoardTopicViewFragment.this.preloadingUp = true;
                    BoardTopicViewFragment.this.preloadUpOnReady = false;
                    BoardTopicViewFragment.this.loadDataUp();
                }
                BoardTopicViewFragment.this.updateList();
                BoardTopicViewFragment.this.moreAvailable = BoardTopicViewFragment.this.comments.size() + BoardTopicViewFragment.this.startOffset < res.total;
                BoardTopicViewFragment.this.bigProgress.setVisibility(8);
                BoardTopicViewFragment.this.startOffset -= BoardTopicViewFragment.this.comments.size();
                BoardTopicViewFragment.this.footerView.getChildAt(0).setVisibility(BoardTopicViewFragment.this.moreAvailable ? 0 : 8);
                BoardTopicViewFragment.this.headerView.getChildAt(0).setVisibility(BoardTopicViewFragment.this.startOffset > 0 ? 0 : 8);
                int pages = (int) Math.ceil(res.total / 20.0f);
                if (pages > 1) {
                    BoardTopicViewFragment.this.pagination.setPageCount(pages);
                    BoardTopicViewFragment.this.pagination.setVisibility(0);
                    BoardTopicViewFragment.this.pagination.show();
                    BoardTopicViewFragment.this.pagination.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.BoardTopicViewFragment.5.1
                        @Override // java.lang.Runnable
                        public void run() {
                            BoardTopicViewFragment.this.pagination.hide();
                        }
                    }, 500L);
                    BoardTopicViewFragment.this.pagination.setEnabled(true);
                }
                BoardTopicViewFragment.this.list.setSelection(BoardTopicViewFragment.this.list.getHeaderViewsCount());
                BoardTopicViewFragment.this.list.setSelectionFromTop(firstVisible + 1 + Math.min(BoardTopicViewFragment.this.comments.size(), 20), itemOffset);
                BoardTopicViewFragment.this.dataLoading = false;
                BoardTopicViewFragment.this.loadUpReq = null;
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                BoardTopicViewFragment.this.dataLoading = false;
                BoardTopicViewFragment.this.loadUpReq = null;
            }
        }).exec(this.contentView);
    }

    public void updateList() {
        getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.BoardTopicViewFragment.6
            @Override // java.lang.Runnable
            public void run() {
                BoardTopicViewFragment.this.adapter.notifyDataSetChanged();
                BoardTopicViewFragment.this.imgLoader.updateImages();
            }
        });
    }

    private class CommentsAdapter extends BaseAdapter {
        private CommentsAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return BoardTopicViewFragment.this.comments.size();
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
                view = View.inflate(BoardTopicViewFragment.this.getActivity(), R.layout.wall_comment, null);
                BoardTopicViewFragment.this.visibleViews.add(view);
                view.findViewById(R.id.poster_photo).setOnClickListener(BoardTopicViewFragment.this);
                view.findViewById(R.id.post_likes).setVisibility(8);
            }
            view.setTag(Integer.valueOf(position));
            BoardComment c = (BoardComment) BoardTopicViewFragment.this.comments.get(position);
            ((TextView) view.findViewById(R.id.poster_name_view)).setText(c.userName);
            ((TextView) view.findViewById(R.id.post_view)).setText(c.text);
            ((TextView) view.findViewById(R.id.post_info_view)).setText(TimeUtils.langDateRelative(c.time, BoardTopicViewFragment.this.getResources()));
            view.findViewById(R.id.post_view).setVisibility(c.text.length() > 0 ? 0 : 8);
            if (BoardTopicViewFragment.this.imgLoader.isAlreadyLoaded(c.userPhoto)) {
                ((ImageView) view.findViewById(R.id.poster_photo)).setImageBitmap(BoardTopicViewFragment.this.imgLoader.get(c.userPhoto));
            } else {
                ((ImageView) view.findViewById(R.id.poster_photo)).setImageResource(R.drawable.user_placeholder);
            }
            view.findViewById(R.id.poster_photo).setTag(Integer.valueOf(c.uid));
            ViewGroup attview = (ViewGroup) view.findViewById(R.id.post_attach_container);
            for (int i = 0; i < attview.getChildCount(); i++) {
                View av = attview.getChildAt(i);
                if (av.getTag() != null && (av.getTag() instanceof String)) {
                    Attachment.reuseView(av, av.getTag().toString());
                }
            }
            attview.removeAllViews();
            if (c.attachments.size() > 0) {
                NewsItemView.addAttachments(view, c.attachments, null, R.id.post_attach_container);
                attview.setVisibility(0);
            } else {
                attview.setVisibility(8);
            }
            int idx = 0;
            for (Parcelable parcelable : c.attachments) {
                if (parcelable instanceof ImageAttachment) {
                    String src = ((ImageAttachment) parcelable).getImageURL();
                    if (BoardTopicViewFragment.this.imgLoader.isAlreadyLoaded(src)) {
                        ((ImageAttachment) parcelable).setImage(((ViewGroup) view.findViewById(R.id.post_attach_container)).getChildAt(idx), BoardTopicViewFragment.this.imgLoader.get(src), true);
                    } else {
                        ((ImageAttachment) parcelable).clearImage(((ViewGroup) view.findViewById(R.id.post_attach_container)).getChildAt(idx));
                    }
                }
                idx++;
            }
            if (position == 0) {
                view.setBackgroundResource(R.drawable.bg_post_comments_top);
            } else if (position == getCount() - 1) {
                view.setBackgroundResource(R.drawable.bg_post_comments_btm);
            } else {
                view.setBackgroundResource(R.drawable.bg_post_comments_mid);
            }
            return view;
        }
    }

    private class CommentPhotosAdapter implements ListImageLoaderAdapter {
        private CommentPhotosAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return BoardTopicViewFragment.this.comments.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            int count = 1;
            for (Attachment att : ((BoardComment) BoardTopicViewFragment.this.comments.get(item)).attachments) {
                if (att instanceof ImageAttachment) {
                    count++;
                }
            }
            return count;
        }

        /* JADX WARN: Code restructure failed: missing block: B:20:0x0030, code lost:
        
            r2 = null;
         */
        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public java.lang.String getImageURL(int r5, int r6) {
            /*
                r4 = this;
                switch(r6) {
                    case 0: goto L31;
                    default: goto L3;
                }
            L3:
                r1 = 0
                com.vkontakte.android.fragments.BoardTopicViewFragment r2 = com.vkontakte.android.fragments.BoardTopicViewFragment.this     // Catch: java.lang.Exception -> L40
                java.util.ArrayList r2 = com.vkontakte.android.fragments.BoardTopicViewFragment.access$600(r2)     // Catch: java.lang.Exception -> L40
                java.lang.Object r2 = r2.get(r5)     // Catch: java.lang.Exception -> L40
                com.vkontakte.android.api.board.BoardComment r2 = (com.vkontakte.android.api.board.BoardComment) r2     // Catch: java.lang.Exception -> L40
                java.util.ArrayList<com.vkontakte.android.Attachment> r2 = r2.attachments     // Catch: java.lang.Exception -> L40
                java.util.Iterator r2 = r2.iterator()     // Catch: java.lang.Exception -> L40
            L16:
                boolean r3 = r2.hasNext()     // Catch: java.lang.Exception -> L40
                if (r3 == 0) goto L41
                java.lang.Object r0 = r2.next()     // Catch: java.lang.Exception -> L40
                com.vkontakte.android.Attachment r0 = (com.vkontakte.android.Attachment) r0     // Catch: java.lang.Exception -> L40
                boolean r3 = r0 instanceof com.vkontakte.android.ImageAttachment     // Catch: java.lang.Exception -> L40
                if (r3 == 0) goto L16
                int r1 = r1 + 1
                if (r1 != r6) goto L16
                com.vkontakte.android.ImageAttachment r0 = (com.vkontakte.android.ImageAttachment) r0     // Catch: java.lang.Exception -> L40
                java.lang.String r2 = r0.getImageURL()     // Catch: java.lang.Exception -> L40
            L30:
                return r2
            L31:
                com.vkontakte.android.fragments.BoardTopicViewFragment r2 = com.vkontakte.android.fragments.BoardTopicViewFragment.this     // Catch: java.lang.Exception -> L40
                java.util.ArrayList r2 = com.vkontakte.android.fragments.BoardTopicViewFragment.access$600(r2)     // Catch: java.lang.Exception -> L40
                java.lang.Object r2 = r2.get(r5)     // Catch: java.lang.Exception -> L40
                com.vkontakte.android.api.board.BoardComment r2 = (com.vkontakte.android.api.board.BoardComment) r2     // Catch: java.lang.Exception -> L40
                java.lang.String r2 = r2.userPhoto     // Catch: java.lang.Exception -> L40
                goto L30
            L40:
                r2 = move-exception
            L41:
                r2 = 0
                goto L30
            */
            throw new UnsupportedOperationException("Method not decompiled: com.vkontakte.android.fragments.BoardTopicViewFragment.CommentPhotosAdapter.getImageURL(int, int):java.lang.String");
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            for (View view : BoardTopicViewFragment.this.visibleViews) {
                if (((Integer) view.getTag()).intValue() == item) {
                    try {
                        if (image == 0) {
                            ((ImageView) view.findViewById(R.id.poster_photo)).setImageBitmap(bitmap);
                        } else {
                            int imgindex = 0;
                            int index = 0;
                            Iterator<Attachment> it2 = ((BoardComment) BoardTopicViewFragment.this.comments.get(item)).attachments.iterator();
                            while (true) {
                                if (it2.hasNext()) {
                                    Parcelable parcelable = (Attachment) it2.next();
                                    if ((parcelable instanceof ImageAttachment) && (imgindex = imgindex + 1) == image) {
                                        ((ImageAttachment) parcelable).setImage(((ViewGroup) view.findViewById(R.id.post_attach_container)).getChildAt(index), bitmap, false);
                                        break;
                                    }
                                    index++;
                                }
                            }
                        }
                        return;
                    } catch (Exception e) {
                        return;
                    }
                }
            }
        }
    }

    @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
    public void onScrolledToLastItem() {
        if ((!this.dataLoading || this.preloading) && this.moreAvailable) {
            if (this.preloading) {
                this.preloading = false;
                this.preloadOnReady = true;
            } else {
                if (this.preloadedComments.size() > 0) {
                    this.comments.addAll(this.preloadedComments);
                    updateList();
                    this.preloadedComments.clear();
                    this.preloading = true;
                    loadData();
                    return;
                }
                loadData();
            }
        }
    }

    @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
    public void onScrollStarted() {
        this.pagination.show();
    }

    @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
    public void onScrollStopped() {
        this.pagination.hide();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendComment() {
        if (!this.sendingComment) {
            this.sendingComment = true;
            String _txt = this.commentBar.getText();
            if (_txt.length() != 0 || this.commentBar.getAttachments().size() != 0) {
                ArrayList<Attachment> atts = this.commentBar.getAttachments();
                new BoardAddComment(getArguments().getInt("gid", 0), getArguments().getInt("tid", 0), _txt, atts, getArguments().getCharSequence("title").toString()).setCallback(new AnonymousClass7(this, _txt, atts)).wrapProgress(getActivity()).exec(this.contentView);
            }
        }
    }

    /* JADX INFO: renamed from: com.vkontakte.android.fragments.BoardTopicViewFragment$7, reason: invalid class name */
    class AnonymousClass7 extends SimpleCallback<Integer> {
        final /* synthetic */ ArrayList val$atts;
        final /* synthetic */ String val$txt;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        AnonymousClass7(Fragment fragment, String str, ArrayList arrayList) {
            super(fragment);
            this.val$txt = str;
            this.val$atts = arrayList;
        }

        @Override // com.vkontakte.android.api.Callback
        public void success(Integer cid) {
            BoardTopicViewFragment.this.commentBar.setText("");
            BoardTopicViewFragment.this.commentBar.clearAttachments();
            BoardTopicViewFragment.this.focusable.requestFocus();
            if (BoardTopicViewFragment.this.getArguments().getInt("tid", 0) == -1) {
                BoardTopicViewFragment.this.createHint.setVisibility(8);
                BoardTopicViewFragment.this.getArguments().putInt("tid", cid.intValue());
                BoardTopicViewFragment.this.sendingComment = false;
                BoardTopicViewFragment.this.bigProgress.setVisibility(0);
                BoardTopicViewFragment.this.loadData();
                return;
            }
            if (BoardTopicViewFragment.this.pagination.getPageCount() > 1 && (BoardTopicViewFragment.this.startOffset + BoardTopicViewFragment.this.comments.size() < (BoardTopicViewFragment.this.currentPage - 1) * 20 || (BoardTopicViewFragment.this.startOffset + BoardTopicViewFragment.this.comments.size()) / 20 < BoardTopicViewFragment.this.pagination.getPageCount())) {
                Toast.makeText(BoardTopicViewFragment.this.getActivity(), R.string.board_comment_sent, 0).show();
                BoardTopicViewFragment.this.sendingComment = false;
                return;
            }
            Pattern ptn1 = Pattern.compile("((?:(?:http|https)://)?[a-zA-Zа-яА-Я0-9-]+\\.[a-zA-Zа-яА-Я]{2,4}[a-zA-Z/?\\.=#%&-_]+)");
            SharedPreferences prefs = BoardTopicViewFragment.this.getActivity().getSharedPreferences(null, 0);
            BoardComment comment = new BoardComment();
            comment.id = cid.intValue();
            comment.text = this.val$txt.replaceAll("\\[post(\\d+)\\|([^\\]]+)\\]", "$2");
            comment.uid = Global.uid;
            comment.userName = prefs.getString("username", "DELETED");
            comment.userPhoto = prefs.getString("userphoto", "http://vkontakte.ru/images/question_b.gif");
            comment.linkTitles = new ArrayList<>();
            comment.linkUrls = new ArrayList<>();
            comment.time = TimeUtils.getCurrentTime();
            comment.attachments = new ArrayList<>();
            comment.attachments.addAll(this.val$atts);
            DisplayMetrics metrics = VKApplication.context.getResources().getDisplayMetrics();
            int tSize = Math.min(Math.min(metrics.widthPixels, metrics.heightPixels) - Global.scale(95.0f), 604);
            ZhukovLayout.processThumbs(tSize, (int) (tSize * 0.666f), comment.attachments);
            Matcher matcher = ptn1.matcher(comment.text);
            while (matcher.find()) {
                comment.linkUrls.add("vklink://view/?" + matcher.group());
                comment.linkTitles.add(matcher.group());
            }
            BoardTopicViewFragment.this.comments.add(comment);
            BoardTopicViewFragment.this.updateList();
            BoardTopicViewFragment.this.list.post(new Runnable() { // from class: com.vkontakte.android.fragments.BoardTopicViewFragment.7.1
                @Override // java.lang.Runnable
                public void run() {
                    InputMethodManager inputManager = (InputMethodManager) BoardTopicViewFragment.this.getActivity().getSystemService("input_method");
                    inputManager.hideSoftInputFromWindow(BoardTopicViewFragment.this.getActivity().getCurrentFocus().getWindowToken(), 2);
                    BoardTopicViewFragment.this.list.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.BoardTopicViewFragment.7.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            BoardTopicViewFragment.this.list.setSelection(99999);
                        }
                    }, 200L);
                }
            });
            BoardTopicViewFragment.this.sendingComment = false;
        }

        @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
        public void fail(APIRequest.ErrorResponse error) {
            super.fail(error);
            BoardTopicViewFragment.this.sendingComment = false;
        }
    }

    @Override // android.app.Fragment
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        super.onActivityResult(reqCode, resCode, data);
        if (reqCode > 10000) {
            this.commentBar.onActivityResult(reqCode, resCode, data);
        }
    }

    @Override // android.widget.AdapterView.OnItemLongClickListener
    public boolean onItemLongClick(AdapterView<?> aview, View view, int pos, long id) {
        int pos2 = pos - this.list.getHeaderViewsCount();
        if (pos2 < 0 || pos2 >= this.comments.size()) {
            return false;
        }
        final BoardComment comment = this.comments.get(pos2);
        ArrayList<String> options = new ArrayList<>();
        options.addAll(comment.linkTitles);
        options.add(getResources().getString(R.string.copy_text));
        if ((getArguments().containsKey("is_admin") || comment.uid == Global.uid) && (pos2 != 0 || this.startOffset != 0)) {
            options.add(getResources().getString(R.string.delete));
        }
        new VKAlertDialog.Builder(getActivity()).setItems((CharSequence[]) options.toArray(new String[0]), new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.BoardTopicViewFragment.8
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                if (which < comment.linkUrls.size()) {
                    Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(comment.linkUrls.get(which)));
                    BoardTopicViewFragment.this.startActivity(intent);
                }
                switch (which - comment.linkUrls.size()) {
                    case 0:
                        ClipboardManager clipboard = (ClipboardManager) BoardTopicViewFragment.this.getActivity().getSystemService("clipboard");
                        clipboard.setText(comment.text);
                        Toast.makeText(BoardTopicViewFragment.this.getActivity(), R.string.text_copied, 0).show();
                        break;
                    case 1:
                        BoardTopicViewFragment.this.deleteComment(comment);
                        break;
                }
            }
        }).show();
        return true;
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> aview, View view, int pos, long id) {
        int pos2;
        if (!getArguments().containsKey("is_closed") && (pos2 = pos - this.list.getHeaderViewsCount()) >= 0 && pos2 < this.comments.size()) {
            BoardComment comment = this.comments.get(pos2);
            String text = this.commentBar.getText();
            if (text.indexOf("[post" + comment.id + "|") <= -1) {
                this.commentBar.setText(text + "[post" + comment.id + "|" + comment.userName.split(" ")[0] + "], ");
                this.commentBar.focus();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteComment(final BoardComment comment) {
        new BoardDeleteComment(getArguments().getInt("gid", 0), getArguments().getInt("tid", 0), comment.id).setCallback(new ResultlessCallback(this) { // from class: com.vkontakte.android.fragments.BoardTopicViewFragment.9
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                BoardTopicViewFragment.this.comments.remove(comment);
                BoardTopicViewFragment.this.updateList();
            }
        }).wrapProgress(getActivity()).exec(this.contentView);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        if (v.getTag() != null) {
            Bundle args = new Bundle();
            args.putInt("id", ((Integer) v.getTag()).intValue());
            Navigate.to("ProfileFragment", args, getActivity());
        }
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        if (this.loadUpReq != null) {
            this.loadUpReq.cancel();
        }
        if (this.refreshReq != null) {
            this.refreshReq.cancel();
        }
    }

    @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.ExtendedListener
    public void onScroll(int firstItem, int visibleCount, int total) {
        if (!this.ignoreScrollEvents) {
            if (this.ignoreNextScroll) {
                this.ignoreNextScroll = false;
            } else {
                this.pagination.show();
                this.pagination.hide();
            }
        }
        int page = ((int) Math.floor((((firstItem + visibleCount) + this.startOffset) - 1) / 20.0f)) + 1;
        if (page != this.currentPage) {
            this.currentPage = page;
            this.pagination.setCurrentPage(page);
        }
        if (firstItem <= -1) {
            if ((!this.dataLoading || this.preloadingUp) && this.startOffset > 0) {
                if (this.preloadingUp) {
                    this.preloadingUp = false;
                    this.preloadUpOnReady = true;
                    return;
                }
                if (this.preloadedUpComments.size() > 0) {
                    this.comments.addAll(0, this.preloadedUpComments);
                    updateList();
                    int firstVisible = this.list.getFirstVisiblePosition();
                    int itemOffset = -1;
                    if (firstVisible == 0) {
                        if (this.list.getChildCount() > 2) {
                            firstVisible++;
                            itemOffset = this.list.getChildAt(2).getTop();
                        }
                    } else if (this.list.getChildCount() > 1) {
                        itemOffset = this.list.getChildAt(1).getTop();
                    }
                    this.list.setSelectionFromTop(firstVisible + 1 + Math.min(this.preloadedUpComments.size(), 20), itemOffset);
                    this.preloadedUpComments.clear();
                    this.preloadingUp = true;
                    loadDataUp();
                    return;
                }
                loadDataUp();
            }
        }
    }

    private void refresh() {
        this.list.setVisibility(8);
        this.comments.clear();
        this.preloadedComments.clear();
        this.preloadedUpComments.clear();
        updateList();
        this.list.setSelection(this.list.getHeaderViewsCount());
        this.bigProgress.setVisibility(0);
        this.resetScroll = true;
        if (this.refreshReq != null) {
            this.refreshReq.cancel();
            this.refreshReq = null;
        }
        if (this.loadUpReq != null) {
            this.loadUpReq.cancel();
            this.loadUpReq = null;
        }
        loadData();
    }

    @Override // com.vkontakte.android.ui.PaginationView.Listener
    public void onPageSelected(int num) {
        if (num > 0) {
            int offset = (num - 1) * 20;
            this.currentPage = num;
            this.pagination.setCurrentPage(num);
            if (offset >= this.startOffset && offset < this.startOffset + this.comments.size() + this.preloadedComments.size()) {
                this.list.setSelection(this.list.getHeaderViewsCount() + offset);
                this.pagination.hide();
                if (this.refreshReq != null) {
                    this.refreshReq.cancel();
                    this.refreshReq = null;
                    return;
                }
                return;
            }
            this.startOffset = offset;
            this.pagination.show();
            refresh();
            return;
        }
        TextView tv = new TextView(getActivity());
        tv.setText(getResources().getString(R.string.page_explain, Integer.valueOf(this.pagination.getPageCount())));
        final EditText edit = new EditText(getActivity());
        edit.setInputType(3);
        edit.setWidth(Global.scale(200.0f));
        edit.setText(this.currentPage + "");
        LinearLayout ll = new LinearLayout(getActivity());
        ll.setOrientation(1);
        ll.addView(tv);
        ll.addView(edit);
        int padding = Global.scale(10.0f);
        ll.setPadding(padding, padding, padding, padding);
        new VKAlertDialog.Builder(getActivity()).setTitle(R.string.jump_to_page).setView(ll).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.BoardTopicViewFragment.10
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                try {
                    int n = Integer.parseInt(edit.getText().toString());
                    if (n > 0 && n <= BoardTopicViewFragment.this.pagination.getPageCount()) {
                        BoardTopicViewFragment.this.onPageSelected(n);
                    }
                } catch (Exception e) {
                }
            }
        }).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).show();
    }

    @Override // uk.co.senab.actionbarpulltorefresh.library.listeners.OnRefreshListener
    public void onRefreshStarted(View view) {
        loadData();
    }

    @Override // android.app.Fragment
    public void onPause() {
        super.onPause();
        this.imgLoader.deactivate();
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
        this.imgLoader.activate();
    }
}
