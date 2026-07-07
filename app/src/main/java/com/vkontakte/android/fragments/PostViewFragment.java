package com.vkontakte.android.fragments;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.TransitionDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Parcelable;
import android.preference.PreferenceManager;
import android.support.v4.content.LocalBroadcastManager;
import android.text.ClipboardManager;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.text.style.ImageSpan;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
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
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.facebook.AppEventsConstants;
import com.google.android.gms.common.Scopes;
import com.google.android.gms.drive.DriveFile;
import com.vkontakte.android.ActivityUtils;
import com.vkontakte.android.Attachment;
import com.vkontakte.android.Auth;
import com.vkontakte.android.EmojiPopup;
import com.vkontakte.android.ExTextView;
import com.vkontakte.android.FragmentWrapperActivity;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImageAttachment;
import com.vkontakte.android.LinkParser;
import com.vkontakte.android.LoadMoreCommentsView;
import com.vkontakte.android.Log;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.NewPostActivity;
import com.vkontakte.android.NewsComment;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.NewsItemView;
import com.vkontakte.android.Photo;
import com.vkontakte.android.PhotoAttachment;
import com.vkontakte.android.R;
import com.vkontakte.android.ReportContentActivity;
import com.vkontakte.android.RepostActivity;
import com.vkontakte.android.StickerAttachment;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.VideoAttachment;
import com.vkontakte.android.ViewUtils;
import com.vkontakte.android.ZhukovLayout;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.Group;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.groups.GroupsGetBanned;
import com.vkontakte.android.api.video.VideoAdd;
import com.vkontakte.android.api.video.VideoGetInfo;
import com.vkontakte.android.api.wall.WallAddComment;
import com.vkontakte.android.api.wall.WallDelete;
import com.vkontakte.android.api.wall.WallDeleteComment;
import com.vkontakte.android.api.wall.WallEdit;
import com.vkontakte.android.api.wall.WallGetComments;
import com.vkontakte.android.api.wall.WallLike;
import com.vkontakte.android.api.wall.WallRestoreComment;
import com.vkontakte.android.cache.NewsfeedCache;
import com.vkontakte.android.cache.UserWallCache;
import com.vkontakte.android.data.Analytics;
import com.vkontakte.android.data.Groups;
import com.vkontakte.android.data.GroupsAdmin;
import com.vkontakte.android.data.Posts;
import com.vkontakte.android.data.VKList;
import com.vkontakte.android.fragments.groupadmin.BannedUserSettingsFragment;
import com.vkontakte.android.ui.ErrorView;
import com.vkontakte.android.ui.FixedScrollListView;
import com.vkontakte.android.ui.InverseAbsListViewDelegate;
import com.vkontakte.android.ui.MergeAdapter;
import com.vkontakte.android.ui.PhotoStripView;
import com.vkontakte.android.ui.SoftInputStateDetector;
import com.vkontakte.android.ui.WriteBar;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper;
import com.vkontakte.android.ui.imageloader.MergeImageLoaderAdapter;
import com.vkontakte.android.ui.posts.BigVideoViewPostDisplayItem;
import com.vkontakte.android.ui.posts.PostDisplayItem;
import com.vkontakte.android.ui.posts.RepostPostDisplayItem;
import com.vkontakte.android.ui.posts.TextPostDisplayItem;
import com.vkontakte.android.ui.posts.ThumbsBlockPostDisplayItem;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import uk.co.senab.actionbarpulltorefresh.library.ActionBarPullToRefresh;
import uk.co.senab.actionbarpulltorefresh.library.PullToRefreshLayout;
import uk.co.senab.actionbarpulltorefresh.library.listeners.OnRefreshListener;

/* JADX INFO: loaded from: classes.dex */
public class PostViewFragment extends VKFragment implements OnRefreshListener, StickerAttachment.Callback {
    private static final int EDIT_COMMENT_REQUEST = 4329;
    private static final int EDIT_REQUEST = 4328;
    private static final int REPORT_RESULT = 4330;
    public static final int RESULT_DELETED = 2;
    public static final int TYPE_PHOTO = 1;
    public static final int TYPE_POST = 0;
    private MergeAdapter adapter;
    private WriteBar commentBar;
    private FrameLayout commentsProgress;
    private LinearLayout contentView;
    private APIRequest currentReq;
    private NewsEntry e;
    private EmojiPopup emojiPopup;
    private ErrorView error;
    private ListImageLoaderWrapper imgLoader;
    private SoftInputStateDetector keyboardDetector;
    private ObjectAnimator likeAnim;
    private View likesView;
    private ListView list;
    private LoadMoreCommentsView loadMoreView;
    private PullToRefreshLayout ptr;
    private boolean replyFromGroup;
    private ArrayList<NewsComment> comments = new ArrayList<>();
    private boolean loadingComments = false;
    private boolean canAdmin = false;
    private int replyTo = -1;
    private int replyToUid = -1;
    private String replyToRName = null;
    private String replyToName = null;
    private int type = 0;
    private ArrayList<String> likePhotos = new ArrayList<>();
    private boolean liking = false;
    private BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.PostViewFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (Posts.ACTION_POST_UPDATED_BROADCAST.equals(intent.getAction())) {
                int oid = intent.getIntExtra("owner_id", 0);
                int pid = intent.getIntExtra("post_id", 0);
                if (oid == PostViewFragment.this.e.ownerID && pid == PostViewFragment.this.e.postID) {
                    PostViewFragment.this.e.numLikes = intent.getIntExtra("likes", 0);
                    if (intent.hasExtra("comments")) {
                        PostViewFragment.this.e.numComments = intent.getIntExtra("comments", 0);
                    }
                    if (intent.hasExtra("retweets")) {
                        PostViewFragment.this.e.numRetweets = intent.getIntExtra("retweets", 0);
                    }
                    if (intent.hasExtra("retweeted")) {
                        PostViewFragment.this.e.flag(4, intent.getBooleanExtra("retweeted", false));
                    }
                    boolean wasLiked = PostViewFragment.this.e.flag(8);
                    PostViewFragment.this.e.flag(8, intent.getBooleanExtra("liked", false));
                    PostViewFragment.this.updateButtons();
                    if (wasLiked != PostViewFragment.this.e.flag(8)) {
                        PostViewFragment.this.animateLikePhotos();
                    }
                }
            }
            if (GroupsAdmin.ACTION_BAN_ADDED.equals(intent.getAction())) {
                UserProfile p = (UserProfile) intent.getParcelableExtra(Scopes.PROFILE);
                for (NewsComment c : PostViewFragment.this.comments) {
                    if (c.uid == p.uid) {
                        c.isBanned = true;
                    }
                }
                PostViewFragment.this.updateList();
            }
        }
    };
    private String accessKey = null;
    private int scrollToComment = 0;
    private ArrayList<PostDisplayItem> postItems = new ArrayList<>();
    private ArrayList<View> views = new ArrayList<>();
    private View.OnClickListener profileOnClick = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.2
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            Bundle args = new Bundle();
            args.putInt("id", PostViewFragment.this.e.userID);
            Navigate.to("ProfileFragment", args, PostViewFragment.this.getActivity());
        }
    };
    private View.OnClickListener repostOnClick = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.3
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            RepostPostDisplayItem item = (RepostPostDisplayItem) v.getTag(R.id.tag_real_post);
            String type = "wall";
            if (item.repostType == 1) {
                type = "photo";
            }
            if (item.repostType == 2) {
                type = "video";
            }
            PostViewFragment.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://openvk.xyz/" + type + item.uid + "_" + item.origID)));
        }
    };
    private boolean canBanUsers = false;

    /* JADX WARN: Type inference incomplete: some casts might be missing */
    @Override // android.app.Fragment
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        this.e = (NewsEntry) getArguments().getParcelable("entry");
        if (this.e.userID == 0) {
            this.e.userID = this.e.ownerID;
        }
        String str = "";
        if (this.e.type == 0) {
            str = "wall";
        } else if (this.e.type == 2) {
            str = "video";
        } else if (this.e.type == 1) {
            str = "photo";
        } else if (this.e.type == 4) {
            str = "topic";
        }
        ActivityUtils.setBeamLink(activity, str + this.e.ownerID + "_" + this.e.postID);
        this.type = getArguments().getInt("type", 0);
        Activity activity2 = getActivity();
        activity2.getActionBar().setNavigationMode(0);
        activity2.getActionBar().setDisplayShowTitleEnabled(true);
        if (this.e.type == 1) {
            setTitle(R.string.photo);
            this.accessKey = ((PhotoAttachment) this.e.attachments.get(0)).accessKey;
        } else if (this.e.type == 2) {
            setTitle(R.string.video);
            this.accessKey = ((VideoAttachment) this.e.attachments.get(0)).accessKey;
        } else {
            setTitle(R.string.wall_view);
        }
        if (this.e.type == 0) {
            Analytics.track("view_post").collapse().unique().addParam("post_ids", this.e.ownerID + "_" + this.e.postID).addParam("repost_ids", this.e.flag(32) ? this.e.retweetUID + "_" + this.e.retweetOrigId : null).commit();
        }
        if (this.e.type != 0 && this.e.type != 1 && this.e.type != 2) {
            activity.finish();
            return;
        }
        this.scrollToComment = getArguments().getInt("comment");
        DisplayMetrics displayMetrics = VKApplication.context.getResources().getDisplayMetrics();
        int iMin = Math.min(displayMetrics.widthPixels, displayMetrics.heightPixels) - Math.round(Global.scale(5.0f) * 2);
        ZhukovLayout.processThumbs(iMin, (int) (iMin * 0.666f), this.e.attachments);
        this.keyboardDetector = new SoftInputStateDetector(activity) { // from class: com.vkontakte.android.fragments.PostViewFragment.4
            @Override // com.vkontakte.android.ui.SoftInputStateDetector
            public void onKeyboardStateChanged(boolean open, int height) {
                PostViewFragment.this.emojiPopup.onKeyboardStateChanged(open, height);
            }
        };
        this.contentView = new LinearLayout(activity) { // from class: com.vkontakte.android.fragments.PostViewFragment.5
            @Override // android.view.View
            public void onSizeChanged(int w, int h, int oldw, int oldh) {
                super.onSizeChanged(w, h, oldw, oldh);
                PostViewFragment.this.keyboardDetector.onContentViewResize(w, h, oldw, oldh);
            }
        };
        this.contentView.setOrientation(1);
        this.ptr = new PullToRefreshLayout(activity);
        this.list = new FixedScrollListView(activity);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -1);
        layoutParams.weight = 1.0f;
        this.ptr.setLayoutParams(layoutParams);
        this.ptr.addView(this.list);
        this.emojiPopup = new EmojiPopup(getActivity(), this.contentView, R.drawable.ic_msg_panel_smiles, true);
        this.emojiPopup.setStickerClickListener(new EmojiPopup.StickerClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.6
            @Override // com.vkontakte.android.EmojiPopup.StickerClickListener
            public void onStickerSelected(StickerAttachment sticker) {
                PostViewFragment.this.sendStickerComment(sticker);
            }
        });
        this.contentView.addView(this.ptr, new LinearLayout.LayoutParams(-1, -1, 1.0f));
        this.contentView.setBackgroundColor(-1);
        ActionBarPullToRefresh.from(activity).allChildrenArePullable().useViewDelegate(AbsListView.class, new InverseAbsListViewDelegate()).listener(this).setup(this.ptr);
        this.ptr.setInverse(true);
        this.commentBar = new WriteBar(activity);
        if (this.e.flag(2)) {
            View view = new View(activity);
            view.setBackgroundResource(R.drawable.bottom_shadow_comments);
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, Global.scale(2.0f));
            layoutParams2.topMargin = Global.scale(-2.0f);
            this.contentView.addView(view, layoutParams2);
            this.contentView.addView(this.commentBar);
            ((TextView) this.commentBar.findViewById(R.id.writebar_edit)).setImeOptions(DriveFile.MODE_READ_ONLY);
        }
        this.adapter = new MergeAdapter();
        this.adapter.addAdapter(new NewsAdapter());
        this.adapter.addAdapter(new ViewListAdapter());
        this.adapter.addAdapter(new PostCommentsAdapter());
        ArrayList<View> arrayList = this.views;
        View viewInflate = View.inflate(getActivity(), R.layout.post_view_likes, null);
        this.likesView = viewInflate;
        arrayList.add(viewInflate);
        ArrayList<View> arrayList2 = this.views;
        LoadMoreCommentsView loadMoreCommentsView = (LoadMoreCommentsView) View.inflate(getActivity(), R.layout.load_more_comments, null);
        this.loadMoreView = loadMoreCommentsView;
        arrayList2.add(loadMoreCommentsView);
        this.views.remove(this.loadMoreView);
        ((PhotoStripView) this.likesView.findViewById(R.id.wall_view_like_photos)).setCount(0);
        this.list.setDivider(new ColorDrawable(-1710619));
        this.list.setDividerHeight(Global.scale(1.0f));
        this.list.setAdapter((ListAdapter) this.adapter);
        this.list.setHeaderDividersEnabled(false);
        this.list.setFooterDividersEnabled(false);
        this.list.setSelector(R.drawable.highlight);
        this.list.setDrawSelectorOnTop(true);
        this.canAdmin = getArguments().getBoolean("is_admin", false) || this.e.flag(64) || this.e.userID == Global.uid || this.e.ownerID == Global.uid || this.e.ownerID == 0 || Groups.getAdminLevel(-this.e.ownerID) >= 1;
        this.postItems.addAll(Posts.buildItems(this.e, false, "news", true, false, null, false));
        if (this.e.type == 2) {
            Iterator<PostDisplayItem> it2 = this.postItems.iterator();
            while (true) {
                if (!it2.hasNext()) {
                    break;
                } else if (it2.next() instanceof ThumbsBlockPostDisplayItem) {
                    it2.remove();
                    break;
                }
            }
            this.postItems.add(0, new BigVideoViewPostDisplayItem(this.e.ownerID, this.e.postID, (VideoAttachment) this.e.attachments.get(0)));
        }
        this.loadMoreView.setLayoutParams(new AbsListView.LayoutParams(-1, Global.scale(43.0f)));
        this.loadMoreView.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.7
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                PostViewFragment.this.loadMoreView.showProgress(true);
                PostViewFragment.this.updateList();
                PostViewFragment.this.loadComments(false);
            }
        });
        if (this.e.flag(2048) || this.e.flag(4096)) {
            this.views.remove(this.likesView);
            this.ptr.setEnabled(false);
        } else {
            loadComments(true);
        }
        MergeImageLoaderAdapter mergeImageLoaderAdapter = new MergeImageLoaderAdapter();
        mergeImageLoaderAdapter.addAdapter(new NewsPhotosAdapter(0));
        mergeImageLoaderAdapter.addAdapter(new ViewsImagesAdapter());
        mergeImageLoaderAdapter.addAdapter(new PostCommentsImagesAdapter());
        this.imgLoader = new ListImageLoaderWrapper(mergeImageLoaderAdapter, this.list, (ListImageLoaderWrapper.Listener) null);
        this.commentBar.findViewById(R.id.writebar_send).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.8
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (PostViewFragment.this.commentBar.isUploading()) {
                    PostViewFragment.this.waitAndSendComment();
                } else {
                    PostViewFragment.this.sendComment();
                }
            }
        });
        this.commentBar.findViewById(R.id.writebar_send).setOnLongClickListener(new View.OnLongClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.9
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View view2) {
                if (Groups.getAdminLevel(-PostViewFragment.this.e.ownerID) < 2) {
                    return false;
                }
                PopupMenu menu = new PopupMenu(PostViewFragment.this.getActivity(), PostViewFragment.this.commentBar.findViewById(R.id.writebar_send));
                menu.getMenu().add(R.string.reply_from_group);
                menu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.9.1
                    @Override // android.widget.PopupMenu.OnMenuItemClickListener
                    public boolean onMenuItemClick(MenuItem menuItem) {
                        PostViewFragment.this.replyFromGroup = true;
                        if (PostViewFragment.this.commentBar.isUploading()) {
                            PostViewFragment.this.waitAndSendComment();
                        } else {
                            PostViewFragment.this.sendComment();
                        }
                        return true;
                    }
                });
                menu.show();
                return true;
            }
        });
        if (!this.e.flag(2048) && !this.e.flag(4096)) {
            this.commentsProgress = new FrameLayout(activity);
            ProgressBar progressBar = new ProgressBar(activity);
            FrameLayout.LayoutParams layoutParams3 = new FrameLayout.LayoutParams(Global.scale(30.0f), Global.scale(30.0f));
            layoutParams3.gravity = 1;
            progressBar.setLayoutParams(layoutParams3);
            this.commentsProgress.addView(progressBar);
            this.views.add(this.commentsProgress);
        }
        this.list.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.10
            @Override // android.widget.AdapterView.OnItemLongClickListener
            public boolean onItemLongClick(AdapterView<?> aview, View view2, int pos, long id) {
                if (pos != 0) {
                    return false;
                }
                new VKAlertDialog.Builder(PostViewFragment.this.getActivity()).setItems(new String[]{PostViewFragment.this.getResources().getString(R.string.copy_text)}, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.10.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                        Toast.makeText(PostViewFragment.this.getActivity(), R.string.text_copied, 0).show();
                    }
                }).show();
                return true;
            }
        });
        this.list.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.11
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> aview, View view2, int pos, long id) {
                PostViewFragment.this.showCommentActions(pos - PostViewFragment.this.list.getHeaderViewsCount());
            }
        });
        updateButtons();
        this.likesView.findViewById(R.id.wall_view_like_wrap).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.12
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                PostViewFragment.this.like(!PostViewFragment.this.e.flag(8));
            }
        });
        this.likesView.findViewById(R.id.wall_view_repost_wrap).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.13
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                PostViewFragment.this.repost();
            }
        });
        this.likesView.findViewById(R.id.wall_view_like_photos).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.14
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (PostViewFragment.this.e.numLikes != 0) {
                    Bundle args = new Bundle();
                    args.putCharSequence("title", PostViewFragment.this.getString(R.string.liked));
                    args.putInt("ltype", PostViewFragment.this.e.type);
                    args.putInt("oid", PostViewFragment.this.e.ownerID);
                    args.putInt("item_id", PostViewFragment.this.e.postID);
                    Navigate.to("LikesListFragment", args, PostViewFragment.this.getActivity());
                }
            }
        });
        if (this.e.type == 2) {
            loadVideoInfo();
        }
        updateLikePhotos();
        this.commentBar.setFragment(this);
        this.commentBar.setUploadType(true, this.e.ownerID);
        this.commentBar.setAttachLimits(2, false);
        this.commentBar.findViewById(R.id.writebar_attach).setOnLongClickListener(new View.OnLongClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.15
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                if (PostViewFragment.this.emojiPopup.isShowing()) {
                    return false;
                }
                PostViewFragment.this.emojiPopup.showEmojiPopup(true);
                return true;
            }
        });
        ((ImageView) this.commentBar.findViewById(R.id.writebar_attach)).setImageResource(R.drawable.ic_msg_panel_smiles);
        this.commentBar.findViewById(R.id.writebar_attach).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.16
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                boolean shown = PostViewFragment.this.emojiPopup != null && PostViewFragment.this.emojiPopup.isShowing();
                PostViewFragment.this.emojiPopup.showEmojiPopup(shown ? false : true);
            }
        });
        ((EditText) this.commentBar.findViewById(R.id.writebar_edit)).addTextChangedListener(new TextWatcher() { // from class: com.vkontakte.android.fragments.PostViewFragment.17
            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                ImageSpan[] spans = (ImageSpan[]) s.getSpans(0, s.length(), ImageSpan.class);
                for (ImageSpan sp : spans) {
                    s.removeSpan(sp);
                }
                Global.replaceEmoji(s);
            }

            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
        });
        this.error = (ErrorView) View.inflate(activity, R.layout.error, null);
        this.error.setIsInline(true);
        this.error.setOnRetryListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.18
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                PostViewFragment.this.loadComments(true);
            }
        });
        if (this.scrollToComment != 0) {
            this.list.setSelection(999);
        }
        if (this.e.ownerID < 0 && Groups.getAdminLevel(-this.e.ownerID) >= 1) {
            this.canBanUsers = true;
        }
        setHasOptionsMenu(true);
        if (Global.uid == 0) {
            this.commentBar.setVisibility(8);
            this.e.flag(2, false);
            getActivity().invalidateOptionsMenu();
        }
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle s) {
        super.onCreate(s);
        IntentFilter filter = new IntentFilter();
        filter.addAction(Posts.ACTION_POST_UPDATED_BROADCAST);
        VKApplication.context.registerReceiver(this.receiver, filter, "com.vkontakte.android.permission.ACCESS_DATA", null);
        IntentFilter filter2 = new IntentFilter();
        filter2.addAction(GroupsAdmin.ACTION_BAN_ADDED);
        LocalBroadcastManager.getInstance(VKApplication.context).registerReceiver(this.receiver, filter2);
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        try {
            VKApplication.context.unregisterReceiver(this.receiver);
        } catch (Exception e) {
        }
        LocalBroadcastManager.getInstance(VKApplication.context).unregisterReceiver(this.receiver);
        if (this.currentReq != null) {
            this.currentReq.cancel();
        }
    }

    @Override // android.app.Fragment
    public void onPause() {
        super.onPause();
        this.imgLoader.deactivate();
        if (this.emojiPopup != null && this.emojiPopup.isShowing()) {
            this.emojiPopup.hide();
        }
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
        this.imgLoader.activate();
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return this.contentView;
    }

    public View getImageAttachView(int idx) {
        return null;
    }

    @Override // android.app.Fragment, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration cfg) {
        updateLikePhotos();
    }

    @Override // android.app.Fragment
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        super.onActivityResult(reqCode, resCode, data);
        if (reqCode > 10000) {
            this.commentBar.onActivityResult(reqCode, resCode, data);
        }
        if (reqCode == EDIT_REQUEST && ((resCode == -1 || resCode == 1) && (getActivity() instanceof FragmentWrapperActivity))) {
            getActivity().finish();
        }
        if (reqCode == EDIT_COMMENT_REQUEST && resCode == -1) {
            NewsEntry ce = (NewsEntry) data.getParcelableExtra("comment");
            Iterator<NewsComment> it2 = this.comments.iterator();
            while (true) {
                if (!it2.hasNext()) {
                    break;
                }
                NewsComment comm = it2.next();
                if (comm.cid == ce.postID) {
                    comm.setText(ce.text);
                    comm.attachments = ce.attachments;
                    DisplayMetrics metrics = VKApplication.context.getResources().getDisplayMetrics();
                    int tSize = Math.min(Math.min(metrics.widthPixels, metrics.heightPixels) - Global.scale(95.0f), 604);
                    for (NewsComment newsComment : this.comments) {
                        ZhukovLayout.processThumbs(tSize, (int) (tSize * 0.666f), comm.attachments);
                    }
                    comm.links.clear();
                    comm.linkTitles.clear();
                    Pattern ptn1 = Pattern.compile("((?:(?:http|https)://)?[a-zA-Z�-��-�0-9-]+\\.[a-zA-Z�-��-�]{2,4}[a-zA-Z/?\\.=#%&-_]+)");
                    Pattern ptn2 = Pattern.compile("\\[id(\\d+)\\|([^\\]]+)\\]");
                    Pattern ptn3 = Pattern.compile("\\[club(\\d+)\\|([^\\]]+)\\]");
                    Matcher matcher = ptn2.matcher(ce.text);
                    while (matcher.find()) {
                        comm.links.add("vkontakte://profile/" + matcher.group(1));
                        comm.linkTitles.add(matcher.group(2));
                    }
                    Matcher matcher2 = ptn3.matcher(ce.text);
                    while (matcher2.find()) {
                        comm.links.add("vkontakte://profile/-" + matcher2.group(1));
                        comm.linkTitles.add(matcher2.group(2));
                    }
                    Matcher matcher3 = ptn1.matcher(ce.text);
                    while (matcher3.find()) {
                        comm.links.add("vklink://view/?" + matcher3.group());
                        comm.linkTitles.add(matcher3.group());
                    }
                    updateList();
                }
            }
        }
        if (reqCode == REPORT_RESULT && resCode == -1) {
            int id = data.getIntExtra("itemID", 0);
            for (NewsComment comm2 : this.comments) {
                if (comm2.cid == id) {
                    comm2.isReported = true;
                    updateList();
                    return;
                }
            }
        }
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.wallview, menu);
        if (this.canAdmin) {
            if (this.e.type != 0) {
                menu.findItem(R.id.edit).setVisible(false);
            }
            if (this.e.type != 0) {
                menu.removeItem(R.id.edit);
            } else if ((this.e.time < TimeUtils.getCurrentTime() - 86400 && !this.e.flag(4096)) || !this.e.flag(128)) {
                menu.findItem(R.id.edit).setEnabled(false);
            }
        } else {
            menu.findItem(R.id.edit).setVisible(false);
            menu.findItem(R.id.delete).setVisible(false);
        }
        menu.findItem(R.id.show_original_post).setVisible(this.e.flag(32));
        menu.findItem(R.id.attach).setVisible(this.e.flag(2));
        menu.findItem(R.id.report).setVisible((Global.uid <= 0 || this.e.userID == Global.uid || this.e.flag(4096) || this.e.flag(2048)) ? false : true);
        menu.findItem(R.id.publish_now).setVisible(this.e.flag(2048));
        menu.findItem(R.id.toggle_fix).setVisible(this.e.flag(65536));
        menu.findItem(R.id.toggle_fix).setTitle(this.e.flag(1024) ? R.string.post_unfix : R.string.post_fix);
        if (this.e.type == 2) {
            MenuItem add = menu.add(0, R.id.add, 0, R.string.add);
            add.setVisible(this.e.ownerID != Global.uid);
        }
    }

    @Override // android.app.Fragment
    public void onPrepareOptionsMenu(Menu menu) {
    }

    @Override // android.app.Fragment, com.vkontakte.android.ui.FABHelper.OnOptionItemSelectedListener
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.delete) {
            int msg = R.string.delete_confirm;
            if (this.e.type == 1) {
                msg = R.string.delete_photo_confirm;
            }
            if (this.e.type == 2) {
                msg = R.string.delete_video_confirm;
            }
            new VKAlertDialog.Builder(getActivity()).setTitle(R.string.confirm).setMessage(msg).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.19
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    PostViewFragment.this.deletePost();
                }
            }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
        } else if (item.getItemId() == R.id.edit) {
            if (this.e.flag(32)) {
                editRepostComment(this.e.retweetText);
            } else {
                Intent intent = new Intent(getActivity(), (Class<?>) NewPostActivity.class);
                intent.putExtra("edit", this.e);
                if (this.e.flag(2048) && this.e.ownerID < 0) {
                    intent.putExtra("public", true);
                }
                startActivityForResult(intent, EDIT_REQUEST);
            }
        } else if (item.getItemId() == R.id.copy_link) {
            String ln = "http://openvk.xyz/";
            if (this.e.type == 0) {
                ln = "http://openvk.xyz/wall";
            } else if (this.e.type == 2) {
                ln = "http://openvk.xyz/video";
            } else if (this.e.type == 1) {
                ln = "http://openvk.xyz/photo";
            } else if (this.e.type == 4) {
                ln = "http://openvk.xyz/topic";
            }
            String ln2 = ln + this.e.ownerID + "_" + this.e.postID;
            ClipboardManager cm = (ClipboardManager) getActivity().getSystemService("clipboard");
            cm.setText(ln2);
            Toast.makeText(getActivity(), R.string.link_copied, 0).show();
        } else if (item.getItemId() == R.id.show_original_post) {
            String type = "wall";
            if (this.e.retweetType == 1) {
                type = "photo";
            }
            if (this.e.retweetType == 2) {
                type = "video";
            }
            getActivity().startActivity(new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://openvk.xyz/" + type + this.e.retweetUID + "_" + this.e.retweetOrigId)));
        } else if (item.getItemId() == R.id.attach) {
            this.commentBar.openAttachMenu(53, 0, getActivity().getActionBar().getHeight() - Global.scale(12.0f), R.drawable.attach_dropdown);
        } else if (item.getItemId() == R.id.report) {
            Intent intent2 = new Intent(getActivity(), (Class<?>) ReportContentActivity.class);
            intent2.putExtra("itemID", this.e.postID);
            intent2.putExtra("ownerID", this.e.ownerID);
            String type2 = "post";
            if (this.e.type == 1) {
                type2 = "photo";
            }
            if (this.e.type == 2) {
                type2 = "video";
            }
            intent2.putExtra("type", type2);
            startActivity(intent2);
        } else if (item.getItemId() == R.id.publish_now) {
            Posts.publishPostponed(this.e, getActivity(), new Runnable() { // from class: com.vkontakte.android.fragments.PostViewFragment.20
                @Override // java.lang.Runnable
                public void run() {
                    PostViewFragment.this.getActivity().finish();
                }
            });
        } else if (item.getItemId() == R.id.toggle_fix) {
            Posts.toggleFixed(this.e, getActivity(), new Runnable() { // from class: com.vkontakte.android.fragments.PostViewFragment.21
                @Override // java.lang.Runnable
                public void run() {
                    PostViewFragment.this.e.flag(1024, !PostViewFragment.this.e.flag(1024));
                    PostViewFragment.this.updateList();
                    if (PostViewFragment.this.getActivity() != null) {
                        PostViewFragment.this.getActivity().invalidateOptionsMenu();
                    }
                }
            });
        } else if (item.getItemId() == R.id.add) {
            new VideoAdd(this.e.ownerID, this.e.postID).setCallback(new SimpleCallback<Integer>(getActivity()) { // from class: com.vkontakte.android.fragments.PostViewFragment.22
                @Override // com.vkontakte.android.api.Callback
                public void success(Integer vid) {
                    VideoAttachment va = (VideoAttachment) PostViewFragment.this.e.attachments.get(0);
                    Toast.makeText(PostViewFragment.this.getActivity(), PostViewFragment.this.getResources().getString(R.string.video_added, va.title), 0).show();
                }
            }).wrapProgress(getActivity()).exec(getActivity());
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deletePost() {
        new WallDelete(this.e.ownerID, this.e.postID, this.e.type).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.PostViewFragment.23
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                Intent intent = new Intent(Posts.ACTION_POST_DELETED_BROADCAST);
                intent.putExtra("owner_id", PostViewFragment.this.e.ownerID);
                intent.putExtra("post_id", PostViewFragment.this.e.postID);
                intent.putExtra("type", PostViewFragment.this.e.type);
                intent.putExtra("post", PostViewFragment.this.e);
                PostViewFragment.this.getActivity().sendBroadcast(intent);
                if (PostViewFragment.this.e.ownerID == Global.uid) {
                    UserWallCache.remove(PostViewFragment.this.e.postID, PostViewFragment.this.getActivity());
                }
                NewsfeedCache.remove(PostViewFragment.this.e.ownerID, PostViewFragment.this.e.postID, PostViewFragment.this.getActivity());
                if (PostViewFragment.this.getActivity() instanceof FragmentWrapperActivity) {
                    Intent intent1 = new Intent();
                    intent1.putExtra("oid", PostViewFragment.this.e.ownerID);
                    intent1.putExtra("pid", PostViewFragment.this.e.postID);
                    PostViewFragment.this.getActivity().setResult(2, intent1);
                    PostViewFragment.this.getActivity().finish();
                }
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void editRepostComment(String text) {
        final EditText edit = new EditText(getActivity());
        edit.setText(text);
        edit.setLines(4);
        edit.setGravity(48);
        edit.setSelection(edit.getText().length());
        new VKAlertDialog.Builder(getActivity()).setTitle(R.string.add_comment_hint).setView(edit).setPositiveButton(R.string.save, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.24
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                PostViewFragment.this.saveRepostComment(edit.getText().toString());
            }
        }).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveRepostComment(final String newComment) {
        new WallEdit(this.e.postID, this.e.ownerID, newComment).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.PostViewFragment.25
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                Toast.makeText(PostViewFragment.this.getActivity(), R.string.post_edit_saved, 0).show();
                PostViewFragment.this.e.retweetText = newComment;
                if (PostViewFragment.this.e.ownerID == Global.uid) {
                    UserWallCache.remove(PostViewFragment.this.e.postID, PostViewFragment.this.getActivity());
                    UserWallCache.add(PostViewFragment.this.e, PostViewFragment.this.getActivity());
                }
                if (PostViewFragment.this.e.ownerID == PostViewFragment.this.e.userID) {
                    NewsfeedCache.remove(PostViewFragment.this.e.ownerID, PostViewFragment.this.e.postID, PostViewFragment.this.getActivity());
                    NewsfeedCache.add(PostViewFragment.this.e, PostViewFragment.this.getActivity());
                }
                Intent intent = new Intent(Posts.ACTION_POST_REPLACED_BROADCAST);
                intent.putExtra("entry", PostViewFragment.this.e);
                PostViewFragment.this.getActivity().sendBroadcast(intent);
                ((ExTextView) PostViewFragment.this.contentView.findViewById(R.id.wall_retweet_text)).setText(Global.replaceEmoji(LinkParser.parseLinks(PostViewFragment.this.e.retweetText)));
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                super.fail(error);
                PostViewFragment.this.editRepostComment(newComment);
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateHeaderBackground() {
        if (this.likesView != null) {
            this.likesView.findViewById(R.id.divider).setVisibility(this.comments.size() > 0 ? 0 : 8);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateLikePhotos() {
        this.contentView.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.PostViewFragment.26
            @Override // java.lang.Runnable
            public void run() {
                PhotoStripView lpwrap = (PhotoStripView) PostViewFragment.this.likesView.findViewById(R.id.wall_view_like_photos);
                lpwrap.setCount(PostViewFragment.this.likePhotos.size());
                lpwrap.setOffset(PostViewFragment.this.e.flag(8) ? 0.0f : 1.0f);
            }
        }, 100L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showCommentActions(int pos) {
        boolean canDelete = true;
        int pos2 = (pos - this.views.size()) - this.postItems.size();
        if (pos2 >= 0 && pos2 < this.comments.size()) {
            final NewsComment comm = this.comments.get(pos2);
            if (!comm.isDeleted) {
                ArrayList<String> items = new ArrayList<>();
                final ArrayList<String> acts = new ArrayList<>();
                items.add(getString(R.string.profile));
                acts.add(Scopes.PROFILE);
                if (Global.uid > 0) {
                    items.add(getString(R.string.reply_to));
                    acts.add("reply");
                }
                if (Groups.getAdminLevel(-this.e.ownerID) >= 2) {
                    items.add(getString(R.string.reply_from_group));
                    acts.add("reply_group");
                }
                items.add(getString(R.string.copy_text));
                acts.add("copy");
                if (Global.uid > 0) {
                    items.add(getString(comm.isLiked ? R.string.unlike : R.string.like));
                    acts.add("like");
                }
                if (this.e.type == 0 && !this.e.flag(512) && this.e.flag(1) && Global.uid > 0) {
                    items.add(getString(R.string.repost));
                    acts.add("repost");
                }
                if (comm.numLikes > 0) {
                    items.add(getString(R.string.liked));
                    acts.add("liked");
                }
                if (!comm.canDelete && comm.uid != Global.uid && this.e.ownerID != Global.uid && this.e.userID != Global.uid && ((this.e.ownerID >= 0 || Groups.getAdminLevel(-this.e.ownerID) != 1 || comm.uid <= 0 || comm.uid == 101) && (this.e.ownerID >= 0 || Groups.getAdminLevel(-this.e.ownerID) <= 1))) {
                    canDelete = false;
                }
                if (canDelete) {
                    items.add(getString(R.string.delete));
                    acts.add("delete");
                    if (comm.canEdit) {
                        items.add(getString(R.string.edit));
                        acts.add("edit");
                    }
                }
                if (comm.uid != Global.uid && Global.uid > 0 && !canDelete) {
                    items.add(getString(R.string.report_content));
                    acts.add("report");
                }
                for (int i = 0; i < comm.links.size(); i++) {
                    items.add(comm.linkTitles.elementAt(i));
                    acts.add(comm.links.get(i));
                }
                new VKAlertDialog.Builder(getActivity()).setItems((CharSequence[]) items.toArray(new String[0]), new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.27
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                        String act = (String) acts.get(which);
                        if (Scopes.PROFILE.equals(act)) {
                            Bundle args = new Bundle();
                            args.putInt("id", comm.uid);
                            Navigate.to("ProfileFragment", args, PostViewFragment.this.getActivity());
                            return;
                        }
                        if ("reply".equals(act) || "reply_group".equals(act)) {
                            PostViewFragment.this.replyTo = comm.cid;
                            PostViewFragment.this.replyToUid = comm.uid;
                            PostViewFragment.this.replyToRName = comm.userRName;
                            PostViewFragment.this.replyToName = comm.userName.split(" ")[0];
                            PostViewFragment.this.replyFromGroup = "reply_group".equals(act);
                            if (PostViewFragment.this.e.flag(2)) {
                                if (PostViewFragment.this.commentBar.isTextEmpty()) {
                                    PostViewFragment.this.commentBar.setText(PostViewFragment.this.replyToName + ", ");
                                }
                                PostViewFragment.this.commentBar.focus();
                                PostViewFragment.this.list.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.PostViewFragment.27.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        InputMethodManager imm = (InputMethodManager) PostViewFragment.this.getActivity().getSystemService("input_method");
                                        imm.showSoftInput(PostViewFragment.this.commentBar.findViewById(R.id.writebar_edit), 1);
                                    }
                                }, 200L);
                                return;
                            }
                            return;
                        }
                        if ("copy".equals(act)) {
                            ClipboardManager clipboard = (ClipboardManager) PostViewFragment.this.getActivity().getSystemService("clipboard");
                            clipboard.setText(Global.replaceHTML(comm.text).replace("<br/>", "\n"));
                            Toast.makeText(PostViewFragment.this.getActivity(), R.string.text_copied, 0).show();
                            return;
                        }
                        if ("like".equals(act)) {
                            PostViewFragment.this.likeComment(comm);
                            return;
                        }
                        if ("liked".equals(act)) {
                            Bundle args2 = new Bundle();
                            args2.putCharSequence("title", PostViewFragment.this.getString(R.string.liked));
                            args2.putInt("ltype", 5);
                            args2.putInt("lptype", PostViewFragment.this.e.type);
                            args2.putInt("oid", PostViewFragment.this.e.ownerID);
                            args2.putInt("item_id", comm.cid);
                            Navigate.to("LikesListFragment", args2, PostViewFragment.this.getActivity());
                            return;
                        }
                        if ("delete".equals(act)) {
                            PostViewFragment.this.deleteComment(comm.cid);
                            return;
                        }
                        if ("edit".equals(act)) {
                            PostViewFragment.this.editComment(comm);
                            return;
                        }
                        if ("report".equals(act)) {
                            PostViewFragment.this.reportComment(comm);
                        } else if ("repost".equals(act)) {
                            PostViewFragment.this.repostComment(comm);
                        } else {
                            Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(act));
                            PostViewFragment.this.startActivity(intent);
                        }
                    }
                }).show();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reportComment(NewsComment comm) {
        Intent intent = new Intent(getActivity(), (Class<?>) ReportContentActivity.class);
        intent.putExtra("itemID", comm.cid);
        intent.putExtra("ownerID", this.e.ownerID);
        String type = "post_comment";
        if (this.e.type == 1) {
            type = "photo_comment";
        }
        if (this.e.type == 2) {
            type = "video_comment";
        }
        intent.putExtra("type", type);
        startActivityForResult(intent, REPORT_RESULT);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void likeComment(final NewsComment comm) {
        new WallLike(!comm.isLiked, this.e.ownerID, comm.cid, false, 5, this.e.type, "").setCallback(new Callback<WallLike.Result>() { // from class: com.vkontakte.android.fragments.PostViewFragment.28
            @Override // com.vkontakte.android.api.Callback
            public void success(WallLike.Result res) {
                comm.isLiked = !comm.isLiked;
                comm.numLikes = res.likes;
                PostViewFragment.this.updateList();
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse err) {
                if (PostViewFragment.this.getActivity() != null) {
                    Toast.makeText(PostViewFragment.this.getActivity(), R.string.error, 1).show();
                }
            }
        }).exec(this.contentView);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void repostComment(NewsComment comm) {
        NewsEntry entry = new NewsEntry();
        entry.ownerID = this.e.ownerID;
        entry.userID = comm.uid;
        entry.postID = comm.cid;
        entry.type = 5;
        entry.text = comm.text;
        entry.attachments = comm.attachments;
        entry.flag(1, true);
        entry.time = comm.time;
        entry.userName = comm.userName;
        entry.userPhotoURL = comm.userPhoto;
        Intent intent = new Intent(getActivity(), (Class<?>) RepostActivity.class);
        intent.putExtra("post", entry);
        getActivity().startActivity(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteComment(final int cid) {
        new WallDeleteComment(this.e.ownerID, this.e.postID, cid, this.e.type, this.accessKey).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.PostViewFragment.29
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                Iterator it2 = PostViewFragment.this.comments.iterator();
                while (true) {
                    if (!it2.hasNext()) {
                        break;
                    }
                    NewsComment c = (NewsComment) it2.next();
                    if (c.cid == cid) {
                        c.isDeleted = true;
                        NewsEntry newsEntry = PostViewFragment.this.e;
                        newsEntry.numComments--;
                        break;
                    }
                }
                PostViewFragment.this.updateList();
                PostViewFragment.this.broadcastUpdate();
            }
        }).wrapProgress(getActivity()).exec(this.contentView);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void editComment(NewsComment comm) {
        NewsEntry ce = new NewsEntry();
        ce.text = comm.text;
        ce.attachments = comm.attachments;
        ce.ownerID = this.e.ownerID;
        ce.postID = comm.cid;
        ce.userID = comm.uid;
        ce.type = 5;
        switch (this.e.type) {
            case 1:
                ce.retweetText = "photos";
                break;
            case 2:
                ce.retweetText = "video";
                break;
            default:
                ce.retweetText = "wall";
                break;
        }
        Intent intent = new Intent(getActivity(), (Class<?>) NewPostActivity.class);
        intent.putExtra("edit", ce);
        startActivityForResult(intent, EDIT_COMMENT_REQUEST);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void waitAndSendComment() {
        final ProgressDialog progress = new ProgressDialog(getActivity());
        progress.setMessage(getString(R.string.loading));
        progress.setCancelable(true);
        progress.setCanceledOnTouchOutside(false);
        progress.show();
        Runnable onDone = new Runnable() { // from class: com.vkontakte.android.fragments.PostViewFragment.30
            @Override // java.lang.Runnable
            public void run() {
                progress.dismiss();
                PostViewFragment.this.sendComment();
            }
        };
        Runnable onFailed = new Runnable() { // from class: com.vkontakte.android.fragments.PostViewFragment.31
            @Override // java.lang.Runnable
            public void run() {
                progress.dismiss();
                Toast.makeText(PostViewFragment.this.getActivity(), R.string.error, 0).show();
            }
        };
        this.commentBar.waitForUploads(onDone, onFailed);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendComment() {
        String txt = this.commentBar.getText().replaceAll("\\*((?:id|club)[0-9-]+) \\(([^\\)]+)\\)", "[$1|$2]");
        sendComment(txt, this.commentBar.getAttachments(), true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendStickerComment(StickerAttachment att) {
        sendComment("", Arrays.asList(att), false);
    }

    private void sendComment(String txt, List<Attachment> atts, boolean clearCommentBar) {
        if (txt.length() != 0 || atts.size() != 0) {
            new WallAddComment(this.e.ownerID, this.e.postID, txt, this.replyTo, this.e.type, atts, this.accessKey, this.replyFromGroup).setCallback(new AnonymousClass32(getActivity(), clearCommentBar, txt, atts)).wrapProgress(getActivity()).exec(this.contentView);
        }
    }

    /* JADX INFO: renamed from: com.vkontakte.android.fragments.PostViewFragment$32, reason: invalid class name */
    class AnonymousClass32 extends SimpleCallback<Integer> {
        final /* synthetic */ List val$atts;
        final /* synthetic */ boolean val$clearCommentBar;
        final /* synthetic */ String val$txt;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        AnonymousClass32(Context context, boolean z, String str, List list) {
            super(context);
            this.val$clearCommentBar = z;
            this.val$txt = str;
            this.val$atts = list;
        }

        @Override // com.vkontakte.android.api.Callback
        public void success(Integer cid) {
            if (this.val$clearCommentBar) {
                PostViewFragment.this.commentBar.setText("");
                PostViewFragment.this.commentBar.clearAttachments();
            }
            SharedPreferences prefs = PostViewFragment.this.getActivity().getSharedPreferences(null, 0);
            NewsComment comment = new NewsComment();
            comment.cid = cid.intValue();
            comment.setText(this.val$txt.replaceAll("\\[(id|club)([\\d]+)\\|([^\\]]+)\\]", "$3"));
            if (PostViewFragment.this.replyFromGroup) {
                comment.uid = PostViewFragment.this.e.ownerID;
                Group g = Groups.getById(-PostViewFragment.this.e.ownerID);
                if (g != null) {
                    comment.userName = g.name;
                    comment.userPhoto = g.photo;
                } else {
                    comment.userName = "DELETED";
                    comment.userPhoto = null;
                }
            } else {
                comment.uid = Global.uid;
                comment.userName = prefs.getString("username", "DELETED");
                comment.userPhoto = prefs.getString("userphoto", "http://vkontakte.ru/images/question_b.gif");
            }
            comment.links = new Vector<>();
            comment.linkTitles = new Vector<>();
            comment.attachments = new ArrayList<>();
            comment.attachments.addAll(this.val$atts);
            if (this.val$atts.size() == 0 || !(this.val$atts.get(0) instanceof StickerAttachment)) {
                comment.canEdit = true;
            }
            DisplayMetrics metrics = VKApplication.context.getResources().getDisplayMetrics();
            int tSize = Math.min(Math.min(metrics.widthPixels, metrics.heightPixels) - Global.scale(95.0f), 604);
            ZhukovLayout.processThumbs(tSize, (int) (tSize * 0.666f), comment.attachments);
            Matcher matcher = Pattern.compile("\\[(id|club)([\\d-]+)\\|([^\\]]+)\\]").matcher(this.val$txt);
            while (matcher.find()) {
                boolean grp = "club".equals(matcher.group(1));
                comment.links.add("vkontakte://profile/" + (grp ? "-" : "") + matcher.group(2));
                comment.linkTitles.add(matcher.group(3));
            }
            ArrayList<String> lnks = Global.extractLinks(comment.text);
            for (String lnk : lnks) {
                comment.links.add("vklink://view/?" + lnk);
            }
            comment.linkTitles.addAll(lnks);
            comment.time = TimeUtils.getCurrentTime();
            if (PostViewFragment.this.replyTo > 0) {
                comment.resp_to = PostViewFragment.this.replyTo;
                comment.respToName = PostViewFragment.this.replyToRName;
            }
            PostViewFragment.this.comments.add(comment);
            PostViewFragment.this.updateList();
            if (this.val$clearCommentBar) {
                PostViewFragment.this.replyTo = -1;
                PostViewFragment.this.replyFromGroup = false;
            }
            PostViewFragment.this.list.post(new Runnable() { // from class: com.vkontakte.android.fragments.PostViewFragment.32.1
                @Override // java.lang.Runnable
                public void run() {
                    InputMethodManager inputManager = (InputMethodManager) PostViewFragment.this.getActivity().getSystemService("input_method");
                    inputManager.hideSoftInputFromWindow(PostViewFragment.this.getActivity().getCurrentFocus().getWindowToken(), 2);
                    PostViewFragment.this.getActivity().getCurrentFocus().clearFocus();
                    if (PostViewFragment.this.emojiPopup.isShowing()) {
                        PostViewFragment.this.emojiPopup.hide();
                    }
                    PostViewFragment.this.list.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.PostViewFragment.32.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            PostViewFragment.this.list.setSelection(99999999);
                        }
                    }, 200L);
                }
            });
            PostViewFragment.this.e.numComments++;
            Intent intent = new Intent(Posts.ACTION_POST_UPDATED_BROADCAST);
            intent.putExtra("post_id", PostViewFragment.this.e.postID);
            intent.putExtra("owner_id", PostViewFragment.this.e.ownerID);
            intent.putExtra("comments", PostViewFragment.this.e.numComments);
            intent.putExtra("likes", PostViewFragment.this.e.numLikes);
            intent.putExtra("liked", PostViewFragment.this.e.flag(8));
            PostViewFragment.this.getActivity().sendBroadcast(intent);
            NewsfeedCache.update(VKApplication.context, PostViewFragment.this.e.ownerID, PostViewFragment.this.e.postID, PostViewFragment.this.e.numLikes, PostViewFragment.this.e.numComments, PostViewFragment.this.e.numRetweets, PostViewFragment.this.e.flag(8), PostViewFragment.this.e.flag(4));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void broadcastUpdate() {
        try {
            if (this.e.type == 0) {
                Intent intent = new Intent(Posts.ACTION_POST_UPDATED_BROADCAST);
                intent.putExtra("post_id", this.e.postID);
                intent.putExtra("owner_id", this.e.ownerID);
                intent.putExtra("comments", this.e.numComments);
                intent.putExtra("retweets", this.e.numRetweets);
                intent.putExtra("likes", this.e.numLikes);
                intent.putExtra("liked", this.e.flag(8));
                intent.putExtra("retweeted", this.e.flag(4));
                getActivity().sendBroadcast(intent);
                NewsfeedCache.update(VKApplication.context, this.e.ownerID, this.e.postID, this.e.numLikes, this.e.numComments, this.e.numRetweets, this.e.flag(8), this.e.flag(4));
            }
        } catch (Exception e) {
        }
    }

    private void openPhotoList(int index, View view, ViewGroup attachContainer, ArrayList<Photo> photos) {
        if (!getArguments().getBoolean("photo_viewer")) {
            for (int i = 0; i < Math.min(attachContainer.getChildCount(), photos.size()); i++) {
                View v = attachContainer.getChildAt(i);
                int[] pos = {0, 0};
                v.getLocationOnScreen(pos);
                photos.get(i).viewBounds = new Rect(pos[0], pos[1], pos[0] + v.getWidth(), pos[1] + v.getHeight());
                int top = ViewUtils.getViewOffset(v, this.list).y;
                photos.get(i).viewClipTop = top < 0 ? -top : 0;
            }
            Drawable d = ((ImageView) view).getDrawable();
            if (d != null && (d instanceof BitmapDrawable)) {
                PhotoViewerFragment.sharedThumb = ((BitmapDrawable) d).getBitmap();
            }
            Bundle args = new Bundle();
            args.putInt("orientation", view.getResources().getConfiguration().orientation);
            args.putParcelableArrayList("list", photos);
            args.putInt("position", index);
            Navigate.to("PhotoViewerFragment", args, getActivity(), true, 0, 0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateList() {
        if (getActivity() != null) {
            getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.PostViewFragment.33
                @Override // java.lang.Runnable
                public void run() {
                    PostViewFragment.this.adapter.notifyDataSetChanged();
                    PostViewFragment.this.updateHeaderBackground();
                }
            });
            this.contentView.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.PostViewFragment.34
                @Override // java.lang.Runnable
                public void run() {
                    PostViewFragment.this.imgLoader.updateImages();
                }
            }, 400L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadComments(final boolean clear) {
        if (!this.loadingComments) {
            int csize = clear ? 0 : this.comments.size();
            int count = 10;
            if (!clear) {
                count = Math.min(100, this.e.numComments - csize);
                int offset = (this.e.numComments - csize) - count;
            }
            if (this.scrollToComment != 0) {
                count = 50;
            }
            if (this.comments.size() == 0) {
                if (!this.views.contains(this.commentsProgress)) {
                    this.views.add(this.commentsProgress);
                }
                this.views.remove(this.error);
                updateList();
            }
            int offset2 = csize;
            this.loadingComments = true;
            this.currentReq = new WallGetComments(this.e.ownerID, this.e.postID, offset2, count, this.e.type, clear, this.accessKey).setCallback(new SimpleCallback<WallGetComments.Result>(this) { // from class: com.vkontakte.android.fragments.PostViewFragment.35
                @Override // com.vkontakte.android.api.Callback
                public void success(WallGetComments.Result r) {
                    if (PostViewFragment.this.getActivity() != null) {
                        PostViewFragment.this.currentReq = null;
                        PostViewFragment.this.loadingComments = false;
                        if (!r.canComment) {
                            PostViewFragment.this.commentBar.setVisibility(8);
                            PostViewFragment.this.e.flag(2, false);
                            PostViewFragment.this.getActivity().invalidateOptionsMenu();
                        }
                        PostViewFragment.this.e.numComments = r.comments.total();
                        if (r.totalLikes != -1 && clear) {
                            PostViewFragment.this.likePhotos.clear();
                            PostViewFragment.this.likePhotos.addAll(r.likes);
                            String userphoto = PostViewFragment.this.getActivity().getSharedPreferences(null, 0).getString("userphoto", "");
                            PostViewFragment.this.likePhotos.add(0, userphoto);
                            PostViewFragment.this.e.numLikes = r.totalLikes;
                            PostViewFragment.this.updateLikePhotos();
                            PostViewFragment.this.updateButtons();
                        }
                        PostViewFragment.this.broadcastUpdate();
                        int firstVisible = PostViewFragment.this.list.getFirstVisiblePosition();
                        int itemIndex = PostViewFragment.this.views.size() + PostViewFragment.this.postItems.size() + 1;
                        int itemOffset = -1;
                        if (itemIndex >= firstVisible && itemIndex <= PostViewFragment.this.list.getLastVisiblePosition()) {
                            itemOffset = PostViewFragment.this.list.getChildAt(itemIndex - firstVisible).getTop();
                        }
                        int countBefore = PostViewFragment.this.list.getCount();
                        DisplayMetrics metrics = VKApplication.context.getResources().getDisplayMetrics();
                        int tSize = Math.min(Math.min(metrics.widthPixels, metrics.heightPixels) - Global.scale(95.0f), 604);
                        for (NewsComment c : r.comments) {
                            ZhukovLayout.processThumbs(tSize, (int) (tSize * 0.666f), c.attachments);
                        }
                        PostViewFragment.this.views.remove(PostViewFragment.this.commentsProgress);
                        PostViewFragment.this.ptr.setRefreshComplete();
                        if (clear) {
                            PostViewFragment.this.comments.clear();
                        }
                        for (int i = 0; i < r.comments.size(); i++) {
                            NewsComment comm = r.comments.get(i);
                            comm.setText(comm.text);
                            r.comments.set(i, comm);
                        }
                        PostViewFragment.this.comments.addAll(0, r.comments);
                        PostViewFragment.this.views.remove(PostViewFragment.this.loadMoreView);
                        if (r.comments.total() > PostViewFragment.this.comments.size()) {
                            PostViewFragment.this.loadMoreView.showProgress(false);
                            PostViewFragment.this.loadMoreView.setNumComments(r.comments.total() - PostViewFragment.this.comments.size());
                            PostViewFragment.this.views.add(PostViewFragment.this.loadMoreView);
                        }
                        PostViewFragment.this.updateList();
                        if (PostViewFragment.this.scrollToComment == 0) {
                            if (PostViewFragment.this.comments.size() > 10 && itemOffset != -1) {
                                PostViewFragment.this.list.setSelectionFromTop((PostViewFragment.this.list.getCount() - countBefore) + itemIndex, itemOffset);
                                return;
                            }
                            return;
                        }
                        int pos = -1;
                        int i2 = 0;
                        Iterator it2 = PostViewFragment.this.comments.iterator();
                        while (true) {
                            if (!it2.hasNext()) {
                                break;
                            }
                            if (((NewsComment) it2.next()).cid == PostViewFragment.this.scrollToComment) {
                                pos = i2;
                                break;
                            }
                            i2++;
                        }
                        if (pos != -1) {
                            int pos2 = pos + PostViewFragment.this.list.getHeaderViewsCount() + PostViewFragment.this.postItems.size() + PostViewFragment.this.views.size();
                            PostViewFragment.this.list.setSelectionFromTop(pos2, Global.scale(50.0f));
                            PostViewFragment.this.highlightComment(pos2);
                        }
                        PostViewFragment.this.scrollToComment = 0;
                    }
                }

                @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse err) {
                    PostViewFragment.this.loadingComments = false;
                    if (PostViewFragment.this.comments.size() == 0) {
                        PostViewFragment.this.error.setErrorInfo(err);
                        if (!PostViewFragment.this.views.contains(PostViewFragment.this.error)) {
                            PostViewFragment.this.views.add(PostViewFragment.this.error);
                        }
                        PostViewFragment.this.views.remove(PostViewFragment.this.commentsProgress);
                        PostViewFragment.this.updateList();
                    } else {
                        super.fail(err);
                    }
                    PostViewFragment.this.currentReq = null;
                }
            }).exec(getActivity());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void highlightComment(final int pos) {
        this.list.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.36
            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public boolean onPreDraw() {
                PostViewFragment.this.list.getViewTreeObserver().removeOnPreDrawListener(this);
                int childPos = pos - PostViewFragment.this.list.getFirstVisiblePosition();
                if (childPos >= 0 && childPos < PostViewFragment.this.list.getChildCount()) {
                    View item = PostViewFragment.this.list.getChildAt(childPos);
                    final TransitionDrawable td = new TransitionDrawable(new Drawable[]{new ColorDrawable(563063239), new ColorDrawable(9415111)});
                    item.setBackgroundDrawable(td);
                    td.setCrossFadeEnabled(true);
                    PostViewFragment.this.list.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.PostViewFragment.36.1
                        @Override // java.lang.Runnable
                        public void run() {
                            td.startTransition(2000);
                        }
                    }, 2000L);
                }
                return true;
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateButtons() {
        if (getActivity() != null) {
            if (this.e.numLikes > 0) {
                ((TextView) this.likesView.findViewById(R.id.wall_view_like)).setText("" + this.e.numLikes);
                ((TextView) this.likesView.findViewById(R.id.wall_view_like)).setCompoundDrawablePadding(Global.scale(8.0f));
            } else {
                ((TextView) this.likesView.findViewById(R.id.wall_view_like)).setText("");
                ((TextView) this.likesView.findViewById(R.id.wall_view_like)).setCompoundDrawablePadding(0);
            }
            if (this.e.flag(8)) {
                this.likesView.findViewById(R.id.wall_view_like_wrap).setBackgroundResource(R.drawable.btn_post_act);
                ((FrameLayout) this.likesView.findViewById(R.id.wall_view_like_wrap)).setForeground(getResources().getDrawable(R.drawable.btn_post_act_hl));
                ((TextView) this.likesView.findViewById(R.id.wall_view_like)).setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_post_liked, 0, 0, 0);
                ((TextView) this.likesView.findViewById(R.id.wall_view_like)).setTextColor(-1);
                if (this.likeAnim == null) {
                    ((PhotoStripView) this.likesView.findViewById(R.id.wall_view_like_photos)).setOffset(0.0f);
                }
            } else {
                this.likesView.findViewById(R.id.wall_view_like_wrap).setBackgroundResource(R.drawable.btn_post);
                ((FrameLayout) this.likesView.findViewById(R.id.wall_view_like_wrap)).setForeground(getResources().getDrawable(R.drawable.btn_post_hl));
                ((TextView) this.likesView.findViewById(R.id.wall_view_like)).setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_post_like, 0, 0, 0);
                ((TextView) this.likesView.findViewById(R.id.wall_view_like)).setTextColor(-5000269);
                if (this.likeAnim == null) {
                    ((PhotoStripView) this.likesView.findViewById(R.id.wall_view_like_photos)).setOffset(1.0f);
                }
            }
            if (this.e.numRetweets > 0) {
                ((TextView) this.likesView.findViewById(R.id.wall_view_repost)).setText("" + this.e.numRetweets);
                ((TextView) this.likesView.findViewById(R.id.wall_view_repost)).setCompoundDrawablePadding(Global.scale(8.0f));
            } else {
                ((TextView) this.likesView.findViewById(R.id.wall_view_repost)).setText("");
                ((TextView) this.likesView.findViewById(R.id.wall_view_repost)).setCompoundDrawablePadding(0);
            }
            if (this.e.flag(4)) {
                this.likesView.findViewById(R.id.wall_view_repost_wrap).setBackgroundResource(R.drawable.btn_post_act);
                ((FrameLayout) this.likesView.findViewById(R.id.wall_view_repost_wrap)).setForeground(getResources().getDrawable(R.drawable.btn_post_act_hl));
                ((TextView) this.likesView.findViewById(R.id.wall_view_repost)).setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_post_reposted, 0, 0, 0);
                ((TextView) this.likesView.findViewById(R.id.wall_view_repost)).setTextColor(-1);
                return;
            }
            this.likesView.findViewById(R.id.wall_view_repost_wrap).setBackgroundResource(R.drawable.btn_post);
            ((FrameLayout) this.likesView.findViewById(R.id.wall_view_repost_wrap)).setForeground(getResources().getDrawable(R.drawable.btn_post_hl));
            ((TextView) this.likesView.findViewById(R.id.wall_view_repost)).setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_post_repost, 0, 0, 0);
            ((TextView) this.likesView.findViewById(R.id.wall_view_repost)).setTextColor(-5000269);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void animateLikePhotos() {
        PhotoStripView lpwrap = (PhotoStripView) this.likesView.findViewById(R.id.wall_view_like_photos);
        if (this.e.flag(8)) {
            if (this.likeAnim != null) {
                this.likeAnim.cancel();
            }
            this.likeAnim = ObjectAnimator.ofFloat(lpwrap, "offset", 0.0f).setDuration(300L);
            this.likeAnim.addListener(new AnimatorListenerAdapter() { // from class: com.vkontakte.android.fragments.PostViewFragment.37
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator anim) {
                    if (PostViewFragment.this.likeAnim == anim) {
                        PostViewFragment.this.likeAnim = null;
                    }
                }
            });
            this.likeAnim.start();
            return;
        }
        if (this.likeAnim != null) {
            this.likeAnim.cancel();
        }
        this.likeAnim = ObjectAnimator.ofFloat(lpwrap, "offset", 1.0f).setDuration(300L);
        this.likeAnim.addListener(new AnimatorListenerAdapter() { // from class: com.vkontakte.android.fragments.PostViewFragment.38
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator anim) {
                if (PostViewFragment.this.likeAnim == anim) {
                    PostViewFragment.this.likeAnim = null;
                }
            }
        });
        this.likeAnim.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void like(final boolean liked) {
        if (Auth.ensureLoggedIn(getActivity())) {
            this.e.flag(8, liked);
            if (liked) {
                this.e.numLikes++;
            } else {
                NewsEntry newsEntry = this.e;
                newsEntry.numLikes--;
            }
            broadcastUpdate();
            animateLikePhotos();
            updateButtons();
            if (!this.liking) {
                this.liking = true;
                String akey = "";
                if (this.e.type == 2) {
                    akey = ((VideoAttachment) this.e.attachments.get(0)).accessKey;
                }
                if (this.e.type == 1) {
                    akey = ((PhotoAttachment) this.e.attachments.get(0)).accessKey;
                }
                new WallLike(liked, this.e.ownerID, this.e.postID, false, this.e.type, 0, akey).setCallback(new Callback<WallLike.Result>() { // from class: com.vkontakte.android.fragments.PostViewFragment.39
                    @Override // com.vkontakte.android.api.Callback
                    public void success(WallLike.Result res) {
                        PostViewFragment.this.e.numLikes = res.likes;
                        if (liked) {
                            PostViewFragment.this.e.numRetweets = res.retweets;
                        }
                        PostViewFragment.this.broadcastUpdate();
                        PostViewFragment.this.liking = false;
                        if (PostViewFragment.this.contentView != null) {
                            if (PostViewFragment.this.e.flag(8) != liked) {
                                PostViewFragment.this.contentView.post(new Runnable() { // from class: com.vkontakte.android.fragments.PostViewFragment.39.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        PostViewFragment.this.like(PostViewFragment.this.e.flag(8));
                                    }
                                });
                            } else {
                                PostViewFragment.this.contentView.post(new Runnable() { // from class: com.vkontakte.android.fragments.PostViewFragment.39.2
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        PostViewFragment.this.updateButtons();
                                    }
                                });
                            }
                        }
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse err) {
                        PostViewFragment.this.e.flag(8, !liked);
                        if (liked) {
                            NewsEntry newsEntry2 = PostViewFragment.this.e;
                            newsEntry2.numLikes--;
                        } else {
                            PostViewFragment.this.e.numLikes++;
                        }
                        PostViewFragment.this.liking = false;
                        if (PostViewFragment.this.contentView != null) {
                            PostViewFragment.this.contentView.post(new Runnable() { // from class: com.vkontakte.android.fragments.PostViewFragment.39.3
                                @Override // java.lang.Runnable
                                public void run() {
                                    Toast.makeText(PostViewFragment.this.getActivity(), R.string.error, 0).show();
                                    PostViewFragment.this.updateButtons();
                                }
                            });
                        }
                    }
                }).exec();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void repost() {
        if (Auth.ensureLoggedIn(getActivity())) {
            Intent intent = new Intent(getActivity(), (Class<?>) RepostActivity.class);
            intent.putExtra("post", this.e);
            startActivity(intent);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void restoreComment(final int cid) {
        new WallRestoreComment(this.e.ownerID, this.e.postID, cid, this.e.type, this.accessKey).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.PostViewFragment.40
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                Iterator it2 = PostViewFragment.this.comments.iterator();
                while (true) {
                    if (!it2.hasNext()) {
                        break;
                    }
                    NewsComment c = (NewsComment) it2.next();
                    if (c.cid == cid) {
                        PostViewFragment.this.e.numComments++;
                        c.isDeleted = false;
                        break;
                    }
                }
                PostViewFragment.this.updateList();
                PostViewFragment.this.broadcastUpdate();
            }
        }).wrapProgress(getActivity()).exec(this.contentView);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void banUser(final NewsComment comment) {
        new GroupsGetBanned(-this.e.ownerID, comment.uid).setCallback(new SimpleCallback<VKList<UserProfile>>(getActivity()) { // from class: com.vkontakte.android.fragments.PostViewFragment.41
            @Override // com.vkontakte.android.api.Callback
            public void success(VKList<UserProfile> users) {
                UserProfile p = new UserProfile();
                p.uid = comment.uid;
                p.fullName = comment.userName;
                p.photo = comment.userPhoto;
                p.extra = new Bundle();
                if (users.size() <= 0) {
                    PostViewFragment.this.openBanUserFragment(p);
                    return;
                }
                UserProfile r = users.get(0);
                if (r.uid != 0) {
                    PostViewFragment.this.openBanUserFragment(users.get(0));
                } else {
                    p.extra = r.extra;
                    PostViewFragment.this.openBanUserFragment(p);
                }
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                if (error.code == 104) {
                    UserProfile p = new UserProfile();
                    p.uid = comment.uid;
                    p.fullName = comment.userName;
                    p.photo = comment.userPhoto;
                    p.extra = new Bundle();
                    PostViewFragment.this.openBanUserFragment(p);
                    return;
                }
                super.fail(error);
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openBanUserFragment(UserProfile p) {
        Bundle args = new Bundle();
        args.putInt("id", -this.e.ownerID);
        args.putParcelable(Scopes.PROFILE, p);
        BannedUserSettingsFragment.open(args, getActivity());
    }

    private void loadVideoInfo() {
        new VideoGetInfo(this.e.ownerID, this.e.postID).setCallback(new SimpleCallback<VideoGetInfo.Result>() { // from class: com.vkontakte.android.fragments.PostViewFragment.42
            @Override // com.vkontakte.android.api.Callback
            public void success(VideoGetInfo.Result r) {
                PostViewFragment.this.e.flag(8, r.isLiked);
                PostViewFragment.this.e.numLikes = r.numLikes;
                PostViewFragment.this.updateButtons();
                if (r.tags.size() > 0) {
                    SpannableStringBuilder ssb = new SpannableStringBuilder();
                    ssb.append((CharSequence) PostViewFragment.this.getResources().getString(R.string.in_this_video));
                    ssb.setSpan(new ForegroundColorSpan(-5592406), 0, ssb.length(), 0);
                    ArrayList<String> tt = new ArrayList<>();
                    for (UserProfile p : r.tags) {
                        tt.add("[id" + p.uid + "|" + p.fullName + "]");
                    }
                    String t = TextUtils.join(", ", tt);
                    ssb.append((CharSequence) " ");
                    ssb.append(LinkParser.parseLinks(t, 2));
                    TextPostDisplayItem item = new TextPostDisplayItem(0, 0, ssb, false, true);
                    PostViewFragment.this.postItems.add(item);
                    PostViewFragment.this.updateList();
                }
            }
        }).exec(this.contentView);
    }

    @Override // com.vkontakte.android.StickerAttachment.Callback
    public boolean openStickerKeyboard(int pack) {
        if (!this.e.flag(2)) {
            return false;
        }
        this.emojiPopup.showEmojiPopup(true);
        this.emojiPopup.selectStickersTab(pack);
        return true;
    }

    private class PostCommentsAdapter extends BaseAdapter {
        private PostCommentsAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return PostViewFragment.this.comments.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return 0L;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getViewTypeCount() {
            return 2;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getItemViewType(int pos) {
            return ((NewsComment) PostViewFragment.this.comments.get(pos)).isDeleted ? 1 : 0;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View view, ViewGroup parent) {
            String info;
            NewsComment comment = (NewsComment) PostViewFragment.this.comments.get(position);
            if (comment.isDeleted) {
                if (view == null) {
                    view = View.inflate(PostViewFragment.this.getActivity(), R.layout.deleted_comment, null);
                    view.findViewById(R.id.comment_restore_btn).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.PostCommentsAdapter.1
                        @Override // android.view.View.OnClickListener
                        public void onClick(View v) {
                            PostViewFragment.this.restoreComment(((Integer) v.getTag()).intValue());
                        }
                    });
                    view.findViewById(R.id.comment_block_btn).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.PostCommentsAdapter.2
                        @Override // android.view.View.OnClickListener
                        public void onClick(View v) {
                            PostViewFragment.this.banUser((NewsComment) v.getTag());
                        }
                    });
                    view.findViewById(R.id.comment_report_btn).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.PostCommentsAdapter.3
                        @Override // android.view.View.OnClickListener
                        public void onClick(View v) {
                            PostViewFragment.this.reportComment((NewsComment) v.getTag());
                        }
                    });
                }
                view.findViewById(R.id.comment_restore_btn).setTag(Integer.valueOf(comment.cid));
                view.findViewById(R.id.comment_block_btn).setTag(comment);
                view.findViewById(R.id.comment_report_btn).setTag(comment);
                boolean canBan = PostViewFragment.this.canBanUsers && comment.uid > 0 && comment.uid != Global.uid;
                boolean canReport = comment.uid != Global.uid;
                ((LinearLayout) view).setOrientation(((PostViewFragment.this.getResources().getConfiguration().screenLayout & 15) >= 3 || !(canBan || canReport)) ? 0 : 1);
                view.findViewById(R.id.comment_block_btn).setVisibility(canBan ? 0 : 8);
                view.findViewById(R.id.comment_report_btn).setVisibility(canReport ? 0 : 8);
                if (comment.isReported) {
                    view.findViewById(R.id.comment_restore_btn).setVisibility(8);
                    view.findViewById(R.id.comment_report_btn).setEnabled(false);
                    ((TextView) view.findViewById(R.id.comment_report_btn)).setText(R.string.report_sent);
                } else {
                    view.findViewById(R.id.comment_report_btn).setEnabled(true);
                    ((TextView) view.findViewById(R.id.comment_report_btn)).setText(R.string.report_content);
                }
                if (comment.isBanned) {
                    view.findViewById(R.id.comment_block_btn).setEnabled(false);
                    ((TextView) view.findViewById(R.id.comment_block_btn)).setText(R.string.user_blocked);
                } else {
                    view.findViewById(R.id.comment_block_btn).setEnabled(true);
                    ((TextView) view.findViewById(R.id.comment_block_btn)).setText(R.string.block_user_long);
                }
                view.setBackgroundDrawable(null);
            } else {
                if (view == null) {
                    view = View.inflate(PostViewFragment.this.getActivity(), R.layout.wall_comment, null);
                    view.findViewById(R.id.poster_photo).setTag(1);
                    view.findViewById(R.id.poster_photo).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PostViewFragment.PostCommentsAdapter.4
                        @Override // android.view.View.OnClickListener
                        public void onClick(View v) {
                            Bundle args = new Bundle();
                            args.putInt("id", ((NewsComment) PostViewFragment.this.comments.get(((Integer) ((View) v.getParent()).getTag()).intValue())).uid);
                            Navigate.to("ProfileFragment", args, PostViewFragment.this.getActivity());
                        }
                    });
                    int k = Integer.parseInt(PreferenceManager.getDefaultSharedPreferences(PostViewFragment.this.getActivity()).getString("fontSize", AppEventsConstants.EVENT_PARAM_VALUE_NO));
                    ((TextView) view.findViewById(R.id.post_view)).setTextSize(1, 16.0f + (k * 2.0f));
                }
                view.setBackgroundDrawable(null);
                view.setTag(Integer.valueOf(position));
                ((TextView) view.findViewById(R.id.post_view)).setText(comment.displayableText);
                ((TextView) view.findViewById(R.id.poster_name_view)).setText(comment.userName);
                if (comment.respToName != null) {
                    info = PostViewFragment.this.getString(R.string.comments_reply_format, new Object[]{TimeUtils.langDate(comment.time), comment.respToName});
                } else {
                    info = TimeUtils.langDate(comment.time);
                }
                ((TextView) view.findViewById(R.id.post_info_view)).setText(info);
                view.findViewById(R.id.post_view).setVisibility(comment.text.length() > 0 ? 0 : 8);
                if (comment.numLikes > 0) {
                    view.findViewById(R.id.post_likes).setVisibility(0);
                    ((TextView) view.findViewById(R.id.post_likes)).setText(comment.numLikes + "");
                    ((TextView) view.findViewById(R.id.post_likes)).setTextColor(comment.isLiked ? -13070905 : -5855578);
                    ((TextView) view.findViewById(R.id.post_likes)).setCompoundDrawablesWithIntrinsicBounds(PostViewFragment.this.getResources().getDrawable(comment.isLiked ? R.drawable.ic_comment_liked : R.drawable.ic_comment_like), (Drawable) null, (Drawable) null, (Drawable) null);
                } else {
                    view.findViewById(R.id.post_likes).setVisibility(8);
                }
                ((ViewGroup) view.findViewById(R.id.post_attach_container)).removeAllViews();
                if (comment.attachments.size() > 0) {
                    view.findViewById(R.id.post_attach_container).setVisibility(0);
                    NewsItemView.addAttachments(view, comment.attachments, null, R.id.post_attach_container);
                    int idx = 0;
                    for (Parcelable parcelable : comment.attachments) {
                        if (parcelable instanceof ImageAttachment) {
                            String src = ((ImageAttachment) parcelable).getImageURL();
                            if (PostViewFragment.this.imgLoader.isAlreadyLoaded(src)) {
                                ((ImageAttachment) parcelable).setImage(((ViewGroup) view.findViewById(R.id.post_attach_container)).getChildAt(idx), PostViewFragment.this.imgLoader.get(src), true);
                            } else {
                                ((ImageAttachment) parcelable).clearImage(((ViewGroup) view.findViewById(R.id.post_attach_container)).getChildAt(idx));
                            }
                        }
                        if (parcelable instanceof StickerAttachment) {
                            ((StickerAttachment) parcelable).setCallback(PostViewFragment.this);
                        }
                        idx++;
                    }
                } else {
                    view.findViewById(R.id.post_attach_container).setVisibility(8);
                }
                if (PostViewFragment.this.imgLoader.isAlreadyLoaded(comment.userPhoto)) {
                    ((ImageView) view.findViewById(R.id.poster_photo)).setImageBitmap(PostViewFragment.this.imgLoader.get(comment.userPhoto));
                } else {
                    ((ImageView) view.findViewById(R.id.poster_photo)).setImageResource(R.drawable.user_placeholder);
                }
            }
            return view;
        }
    }

    private class PostCommentsImagesAdapter implements ListImageLoaderAdapter {
        private PostCommentsImagesAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return PostViewFragment.this.comments.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            int count = 1;
            for (Attachment att : ((NewsComment) PostViewFragment.this.comments.get(item)).attachments) {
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
                com.vkontakte.android.fragments.PostViewFragment r2 = com.vkontakte.android.fragments.PostViewFragment.this     // Catch: java.lang.Exception -> L40
                java.util.ArrayList r2 = com.vkontakte.android.fragments.PostViewFragment.access$300(r2)     // Catch: java.lang.Exception -> L40
                java.lang.Object r2 = r2.get(r5)     // Catch: java.lang.Exception -> L40
                com.vkontakte.android.NewsComment r2 = (com.vkontakte.android.NewsComment) r2     // Catch: java.lang.Exception -> L40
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
                com.vkontakte.android.fragments.PostViewFragment r2 = com.vkontakte.android.fragments.PostViewFragment.this     // Catch: java.lang.Exception -> L40
                java.util.ArrayList r2 = com.vkontakte.android.fragments.PostViewFragment.access$300(r2)     // Catch: java.lang.Exception -> L40
                java.lang.Object r2 = r2.get(r5)     // Catch: java.lang.Exception -> L40
                com.vkontakte.android.NewsComment r2 = (com.vkontakte.android.NewsComment) r2     // Catch: java.lang.Exception -> L40
                java.lang.String r2 = r2.userPhoto     // Catch: java.lang.Exception -> L40
                goto L30
            L40:
                r2 = move-exception
            L41:
                r2 = 0
                goto L30
            */
            throw new UnsupportedOperationException("Method not decompiled: com.vkontakte.android.fragments.PostViewFragment.PostCommentsImagesAdapter.getImageURL(int, int):java.lang.String");
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int _image, Bitmap bitmap) {
            if (item >= PostViewFragment.this.list.getFirstVisiblePosition() && item <= PostViewFragment.this.list.getLastVisiblePosition()) {
                View view = PostViewFragment.this.list.getChildAt(item - PostViewFragment.this.list.getFirstVisiblePosition());
                try {
                    if (_image == 0) {
                        ((ImageView) view.findViewById(R.id.poster_photo)).setImageBitmap(bitmap);
                    } else {
                        int imgindex = 0;
                        int index = 0;
                        Iterator<Attachment> it2 = ((NewsComment) PostViewFragment.this.comments.get((item - PostViewFragment.this.views.size()) - PostViewFragment.this.postItems.size())).attachments.iterator();
                        while (true) {
                            if (it2.hasNext()) {
                                Parcelable parcelable = (Attachment) it2.next();
                                if ((parcelable instanceof ImageAttachment) && (imgindex = imgindex + 1) == _image) {
                                    ((ImageAttachment) parcelable).setImage(((ViewGroup) view.findViewById(R.id.post_attach_container)).getChildAt(index), bitmap, false);
                                    break;
                                }
                                index++;
                            }
                        }
                    }
                } catch (Exception x) {
                    Log.w("vk", x);
                }
            }
        }
    }

    protected class NewsAdapter extends BaseAdapter {
        protected NewsAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return PostViewFragment.this.postItems.size();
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
            return false;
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
            return ((PostDisplayItem) PostViewFragment.this.postItems.get(pos)).getType();
        }

        @Override // android.widget.Adapter
        public View getView(int position, View cview, ViewGroup group) {
            PostDisplayItem item = (PostDisplayItem) PostViewFragment.this.postItems.get(position);
            View view = item.getView(PostViewFragment.this.getActivity(), cview);
            for (int i = 0; i < item.getImageCount(); i++) {
                String url = item.getImageURL(i);
                if (PostViewFragment.this.imgLoader.isAlreadyLoaded(url)) {
                    item.setImage(i, view, PostViewFragment.this.imgLoader.get(url), true);
                } else {
                    item.setImage(i, view, null, false);
                }
            }
            if (item.getType() == 0) {
                view.setOnClickListener(PostViewFragment.this.profileOnClick);
                view.setBackgroundResource(R.drawable.highlight);
            }
            if (item.getType() == 3) {
                view.setTag(R.id.tag_real_post, item);
                view.setOnClickListener(PostViewFragment.this.repostOnClick);
                if (cview == null) {
                    LayerDrawable bgwrap = new LayerDrawable(new Drawable[]{PostViewFragment.this.getResources().getDrawable(R.drawable.highlight)});
                    bgwrap.setLayerInset(0, 0, 0, 0, Global.scale(10.0f));
                    view.setBackgroundDrawable(bgwrap);
                }
            }
            view.setLayoutParams(new AbsListView.LayoutParams(-1, -2));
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
            return PostViewFragment.this.postItems.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return ((PostDisplayItem) PostViewFragment.this.postItems.get(item)).getImageCount();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            return ((PostDisplayItem) PostViewFragment.this.postItems.get(item)).getImageURL(image);
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int _item, int image, Bitmap bitmap) {
            int item;
            View view;
            if (PostViewFragment.this.list != null && (item = _item + PostViewFragment.this.list.getHeaderViewsCount()) >= PostViewFragment.this.list.getFirstVisiblePosition() && item <= PostViewFragment.this.list.getLastVisiblePosition() && (view = PostViewFragment.this.list.getChildAt(item - PostViewFragment.this.list.getFirstVisiblePosition())) != null) {
                try {
                    ((PostDisplayItem) PostViewFragment.this.postItems.get(_item)).setImage(image, view, bitmap, false);
                } catch (Exception x) {
                    Log.w("vk", x);
                }
            }
        }
    }

    private class ViewListAdapter extends BaseAdapter {
        private ViewListAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return PostViewFragment.this.views.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return 0L;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getViewTypeCount() {
            return 5;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getItemViewType(int pos) {
            return pos;
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean isEnabled(int pos) {
            return false;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            return (View) PostViewFragment.this.views.get(position);
        }
    }

    private class ViewsImagesAdapter implements ListImageLoaderAdapter {
        private ViewsImagesAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return PostViewFragment.this.views.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            if (item == 0) {
                return PostViewFragment.this.likePhotos.size();
            }
            return 0;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            return (String) PostViewFragment.this.likePhotos.get(image);
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, final int image, final Bitmap bitmap) {
            if (PostViewFragment.this.getActivity() != null) {
                PostViewFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.PostViewFragment.ViewsImagesAdapter.1
                    @Override // java.lang.Runnable
                    public void run() {
                        PhotoStripView lpwrap = (PhotoStripView) PostViewFragment.this.likesView.findViewById(R.id.wall_view_like_photos);
                        lpwrap.setBitmap(image, bitmap);
                    }
                });
            }
        }
    }

    @Override // uk.co.senab.actionbarpulltorefresh.library.listeners.OnRefreshListener
    public void onRefreshStarted(View view) {
        loadComments(true);
    }
}
