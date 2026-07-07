package com.vkontakte.android;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.facebook.AppEventsConstants;
import com.vkontakte.android.PhotoAttachment;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.wall.WallLike;
import com.vkontakte.android.fragments.PhotoViewerFragment;
import com.vkontakte.android.ui.FlowLayout;
import com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class NewsItemView extends RelativeLayout implements ViewTreeObserver.OnPreDrawListener {
    private ArrayList<AttachmentViewInfo> attViews;
    private FlowLayout attachContainer;
    protected AudioFile[] audioPlaylist;
    NewsEntry e;
    private ListImageLoaderWrapper imgLoader;
    boolean imgRemoved;
    private boolean liking;
    private long lst;
    private TextView name;
    int nlikes;
    protected View.OnClickListener photoClickListener;
    private boolean photosMode;
    private TextView post;
    private TextView postComments;
    private TextView postLikes;
    private TextView postReposts;
    private FlowLayout repostAttachContainer;
    private TextView retweetName;
    private ImageView retweetPhoto;
    private TextView retweetText;
    private TextView retweetTime;
    public boolean showDateAgo;
    String ta;
    private OnInfoUpdateListener updListener;

    public interface OnInfoUpdateListener {
        void onInfoUpdate(NewsItemView newsItemView, NewsEntry newsEntry);
    }

    public NewsItemView(Context context) {
        super(context);
        this.e = null;
        this.showDateAgo = true;
        this.ta = "";
        this.nlikes = 0;
        this.imgRemoved = true;
        this.photosMode = false;
        this.liking = false;
        this.attViews = new ArrayList<>();
    }

    public NewsItemView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.e = null;
        this.showDateAgo = true;
        this.ta = "";
        this.nlikes = 0;
        this.imgRemoved = true;
        this.photosMode = false;
        this.liking = false;
        this.attViews = new ArrayList<>();
    }

    @Override // android.view.View
    public void onFinishInflate() {
        this.attachContainer = (FlowLayout) findViewById(R.id.post_attach_container);
        this.repostAttachContainer = (FlowLayout) findViewById(R.id.post_repost_attach_container);
        this.postComments = (TextView) findViewById(R.id.post_comments);
        this.postLikes = (TextView) findViewById(R.id.post_likes);
        this.postReposts = (TextView) findViewById(R.id.post_reposts);
        this.retweetName = (TextView) findViewById(R.id.post_retweet_name);
        this.retweetTime = (TextView) findViewById(R.id.post_retweet_time);
        this.retweetPhoto = (ImageView) findViewById(R.id.post_retweet_photo);
        this.name = (TextView) findViewById(R.id.poster_name_view);
        this.retweetText = (TextView) findViewById(R.id.post_retweet_text);
        this.post = (TextView) findViewById(R.id.post_view);
        int k = Integer.parseInt(PreferenceManager.getDefaultSharedPreferences(getContext()).getString("fontSize", AppEventsConstants.EVENT_PARAM_VALUE_NO));
        this.post.setTextSize(1, (k * 2.0f) + 16.0f);
        this.retweetText.setTextSize(1, (k * 2.0f) + 16.0f);
        if (findViewById(R.id.post_comments) != null) {
            this.postComments.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.NewsItemView.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    Bundle args = new Bundle();
                    args.putParcelable("entry", NewsItemView.this.e);
                    args.putBoolean("comment", true);
                    Navigate.to("PostViewFragment", args, (Activity) NewsItemView.this.getContext());
                }
            });
            this.postLikes.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.NewsItemView.2
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    NewsItemView.this.like(!NewsItemView.this.e.flag(8));
                }
            });
            this.postReposts.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.NewsItemView.3
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    Intent intent = new Intent(NewsItemView.this.getContext(), (Class<?>) RepostActivity.class);
                    intent.putExtra("post", NewsItemView.this.e);
                    NewsItemView.this.getContext().startActivity(intent);
                }
            });
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        ((View) getParent()).getViewTreeObserver().addOnPreDrawListener(this);
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        getViewTreeObserver().removeOnPreDrawListener(this);
    }

    public void reset() {
        this.liking = false;
        this.e = null;
        this.attViews.clear();
        this.audioPlaylist = null;
        this.photoClickListener = null;
        this.attachContainer.resetParams();
    }

    private static void logtime(long t) {
        Log.d("vk", "- " + (System.currentTimeMillis() - t));
    }

    public void setData(NewsEntry entry, boolean photosMode, ListImageLoaderWrapper imgLoader) {
        String rtime;
        System.currentTimeMillis();
        this.imgLoader = imgLoader;
        this.photosMode = photosMode;
        if (this.e != null) {
            throw new IllegalStateException();
        }
        this.e = entry;
        if (this.e.userName == null) {
            this.e.userName = "DELETED";
        }
        this.name.setText(this.e.userName);
        if (this.e.type == 0) {
            if (this.e.flag(32)) {
                this.retweetName.setVisibility(0);
                this.retweetPhoto.setVisibility(0);
                this.retweetTime.setVisibility(0);
                this.retweetName.setText(this.e.retweetUserName);
                if (this.e.retweetOrigTime == -1) {
                    rtime = getResources().getString(R.string.photo);
                } else if (this.e.retweetOrigTime == -2) {
                    rtime = getResources().getString(R.string.video);
                } else {
                    rtime = this.e.retweetOrigTime > 0 ? TimeUtils.langDateRelative(this.e.retweetOrigTime, getResources()) : "";
                }
                this.retweetTime.setText(rtime);
                if (this.e.retweetText != null && this.e.retweetText.length() > 0) {
                    this.retweetText.setVisibility(0);
                    this.retweetText.setText(this.e.displayableRetweetText);
                } else {
                    this.retweetText.setVisibility(8);
                }
            } else {
                this.retweetName.setVisibility(8);
                this.retweetPhoto.setVisibility(8);
                this.retweetTime.setVisibility(8);
                this.retweetText.setVisibility(8);
            }
        } else if (findViewById(R.id.post_retweet_name) != null) {
            this.retweetName.setVisibility(8);
            this.retweetPhoto.setVisibility(8);
            this.retweetTime.setVisibility(8);
            this.retweetText.setVisibility(8);
        }
        Log.i("vk", "Attachments = " + this.e.attachments);
        if (!photosMode) {
            if (this.e.flag(16)) {
                this.post.setTextColor(getResources().getColorStateList(R.color.hint));
            } else {
                this.post.setTextColor(getResources().getColorStateList(R.color.main_text));
            }
            this.post.setText(this.e.displayablePreviewText);
        }
        this.nlikes = entry.numLikes;
        if (this.e.type != 6 && this.e.type != 7 && this.e.type != 9) {
            this.post.setVisibility(this.e.text.length() == 0 ? 8 : 0);
            if (!photosMode) {
                this.postLikes.setVisibility(0);
                this.postComments.setVisibility(0);
                this.postReposts.setVisibility(this.e.type != 4 ? 0 : 8);
                if (findViewById(R.id.post_divider) != null) {
                    findViewById(R.id.post_divider).setVisibility(0);
                }
            }
        } else if (!photosMode) {
            this.postLikes.setVisibility(8);
            this.postComments.setVisibility(8);
            this.postReposts.setVisibility(8);
            findViewById(R.id.post_divider).setVisibility(8);
        }
        resetAttachments();
        if (this.e.attachments.size() > 0) {
            this.attachContainer.setVisibility(0);
            addAttachments(this, this.e.attachments, this.e, R.id.post_attach_container);
        } else {
            this.attachContainer.setVisibility(8);
        }
        if (!photosMode) {
            if (this.e.repostAttachments.size() > 0) {
                this.repostAttachContainer.setVisibility(0);
                addAttachments(this, this.e.repostAttachments, this.e, R.id.post_repost_attach_container);
            } else {
                this.repostAttachContainer.setVisibility(8);
            }
        }
        updateInfoLine();
        if (this.e.lastComment != null) {
            View lcv = findViewById(R.id.post_ncomment);
            if (lcv == null) {
                lcv = View.inflate(getContext(), R.layout.ncomment, null);
                lcv.setId(R.id.post_ncomment);
                lcv.setClickable(false);
                lcv.setFocusable(false);
                RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(-1, -2);
                lp.addRule(3, R.id.post_comments);
                lcv.setLayoutParams(lp);
                addView(lcv);
            }
            ((TextView) lcv.findViewById(R.id.ncomm_comment)).setText(Global.replaceEmoji(Global.replaceHTML(this.e.lastComment).replaceAll("\\[id(\\d+)\\|([^\\]]+)\\]", "$2")));
            ((TextView) lcv.findViewById(R.id.ncomm_user)).setText(this.e.lastCommentUserName);
            ((TextView) lcv.findViewById(R.id.ncomm_time)).setText(TimeUtils.langDate(this.e.lastCommentTime));
            lcv.findViewById(R.id.ncomm_photo).setTag(this.e.lastCommentUserPhoto);
            if (this.e.numComments > 1) {
                ((TextView) findViewById(R.id.ncomm_ntext)).setText(getResources().getQuantityString(R.plurals.ncomments_last, this.e.numComments, Integer.valueOf(this.e.numComments)));
            } else {
                ((TextView) findViewById(R.id.ncomm_ntext)).setText(R.string.comments_one_comment);
            }
        }
    }

    @Override // android.widget.RelativeLayout, android.view.ViewGroup, android.view.View
    public void onLayout(boolean c, int l, int t, int r, int b) {
        long tm = System.currentTimeMillis();
        super.onLayout(c, l, t, r, b);
        Log.i("vk", "Layout = " + (System.currentTimeMillis() - tm));
    }

    public void resetAttachments() {
        if (this.attachContainer != null) {
            for (int i = 0; i < this.attachContainer.getChildCount(); i++) {
                View att = this.attachContainer.getChildAt(i);
                if (att.getTag() != null && (att.getTag() instanceof String)) {
                    Attachment.reuseView(att, att.getTag().toString());
                }
            }
            this.attachContainer.removeAllViews();
            if (this.repostAttachContainer != null) {
                for (int i2 = 0; i2 < this.repostAttachContainer.getChildCount(); i2++) {
                    View att2 = this.repostAttachContainer.getChildAt(i2);
                    if (att2.getTag() != null && (att2.getTag() instanceof String)) {
                        Attachment.reuseView(att2, att2.getTag().toString());
                    }
                }
                this.repostAttachContainer.removeAllViews();
            }
        }
    }

    public static void addAttachments(final View item, ArrayList<Attachment> atts, final NewsEntry e, final int containerID) {
        FlowLayout.LayoutParams lp;
        Log.i("vk", "begin add atts");
        long t = System.currentTimeMillis();
        int pi = 0;
        int ai = 0;
        final ArrayList<Photo> photos = new ArrayList<>();
        ArrayList<AudioFile> audios = new ArrayList<>();
        int nPhotos = 0;
        for (Attachment att : atts) {
            if ((att instanceof PhotoAttachment) && !(att instanceof AlbumAttachment)) {
                nPhotos++;
                photos.add(new Photo((PhotoAttachment) att));
            }
            if (att instanceof AudioAttachment) {
                AudioAttachment aa = (AudioAttachment) att;
                aa.referer = "comments";
                audios.add(new AudioFile(aa.aid, aa.oid, aa.artist, aa.title, aa.duration, null));
            }
        }
        AudioFile[] audioPlaylist = null;
        if (audios.size() > 0) {
            audioPlaylist = (AudioFile[]) audios.toArray(new AudioFile[audios.size()]);
        }
        View thumb = null;
        for (Attachment att2 : atts) {
            if (att2 != null) {
                View v = e != null ? att2.getViewForList(item.getContext(), null) : att2.getFullView(item.getContext());
                logtime(t);
                if (nPhotos > 0 && (att2 instanceof PhotoAttachment) && !(att2 instanceof AlbumAttachment)) {
                    new Photo((PhotoAttachment) att2);
                    final int idx = pi;
                    v.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.NewsItemView.4
                        @Override // android.view.View.OnClickListener
                        public void onClick(View v2) {
                            NewsItemView.openPhotoList(idx, v2, photos, e, item, containerID);
                        }
                    });
                    pi++;
                    if (nPhotos == 1) {
                        ((ImageView) v).setScaleType(ImageView.ScaleType.FIT_START);
                    }
                }
                if (att2 instanceof AudioAttachment) {
                    AudioAttachView aav = (AudioAttachView) v;
                    aav.playlist = audioPlaylist;
                    aav.playlistPos = ai;
                    ai++;
                }
                if (att2 instanceof VideoAttachment) {
                    ((VideoAttachment) att2).referer = "comments";
                }
                if ((att2 instanceof ThumbAttachment) || (att2 instanceof DocumentAttachment)) {
                    thumb = v;
                }
                logtime(t);
                ((ViewGroup) item.findViewById(containerID)).addView(v);
                logtime(t);
            }
        }
        if (thumb != null && (lp = (FlowLayout.LayoutParams) thumb.getLayoutParams()) != null) {
            lp.breakAfter = true;
            thumb.setLayoutParams(lp);
        }
        logtime(t);
        Log.i("vk", "end add atts");
    }

    /* JADX WARN: Removed duplicated region for block: B:13:0x0033  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    protected void updateInfoLine() {
        /*
            Method dump skipped, instruction units count: 497
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vkontakte.android.NewsItemView.updateInfoLine():void");
    }

    public void setOnInfoUpdateListener(OnInfoUpdateListener l) {
        this.updListener = l;
    }

    private void updateAttachViews() {
        if (getParent() != null && this.e != null && this.e.attachments.size() >= 5) {
            int bOffset = getHeight() - getInvisPartBottom();
            int bOffset2 = bOffset - this.attachContainer.getTop();
            int i = 0;
            for (AttachmentViewInfo info : this.attViews) {
                if (info.view == null && info.rect.top <= bOffset2) {
                    Attachment att = this.e.attachments.get(i);
                    View view = att.getViewForList(getContext(), null);
                    info.view = view;
                    if (view instanceof AudioAttachView) {
                        AudioAttachment aa = (AudioAttachment) att;
                        int j = 0;
                        while (true) {
                            if (j >= this.audioPlaylist.length) {
                                break;
                            }
                            if (this.audioPlaylist[j].oid != aa.oid || this.audioPlaylist[j].aid != aa.aid) {
                                j++;
                            } else {
                                ((AudioAttachView) view).playlistPos = j;
                                break;
                            }
                        }
                        ((AudioAttachView) view).playlist = this.audioPlaylist;
                    }
                    if ((att instanceof PhotoAttachment) && !(att instanceof AlbumAttachment)) {
                        view.setTag(R.id.photo_image, Integer.valueOf(i));
                        view.setOnClickListener(this.photoClickListener);
                    }
                    this.attachContainer.addView(view);
                    if (att instanceof AlbumAttachment) {
                        String src = ((PhotoAttachment) att).getThumbURL();
                        if (this.imgLoader.isAlreadyLoaded(src) && this.imgLoader.get(src) != null) {
                            ((ImageView) view.findViewById(R.id.attach_album_image)).setImageBitmap(this.imgLoader.get(src));
                            ((PhotoAttachment.FixedSizeImageView) view.findViewById(R.id.attach_album_image)).dontAnimate();
                        } else {
                            ((ImageView) view.findViewById(R.id.attach_album_image)).setImageDrawable(new ColorDrawable(this.photosMode ? -15592942 : -855310));
                        }
                    } else if (att instanceof PhotoAttachment) {
                        String src2 = ((PhotoAttachment) att).getThumbURL();
                        if (this.imgLoader.isAlreadyLoaded(src2) && this.imgLoader.get(src2) != null) {
                            ((ImageView) view).setImageBitmap(this.imgLoader.get(src2));
                            ((PhotoAttachment.FixedSizeImageView) view).dontAnimate();
                        } else {
                            ((ImageView) view).setImageDrawable(new ColorDrawable(this.photosMode ? -15592942 : -855310));
                        }
                    } else if (att instanceof VideoAttachment) {
                        String src3 = ((VideoAttachment) att).image;
                        if (this.imgLoader.isAlreadyLoaded(src3)) {
                            ((VideoAttachView) view).setImageBitmap(this.imgLoader.get(src3));
                        }
                    }
                }
                i++;
            }
        }
    }

    public void updateDate() {
        String t = TimeUtils.langDateRelative(this.e.time, getResources());
        if (!this.ta.equals(t)) {
            ((TextView) findViewById(R.id.post_info_view)).setText(t);
            this.ta = t;
        }
    }

    public void updateLikes() {
        updateInfoLine();
    }

    public View getImageAttachView(int idx) {
        int cnt = 0;
        int i = 0;
        for (Attachment att : this.e.repostAttachments) {
            if (att instanceof ImageAttachment) {
                if (cnt == idx) {
                    return this.repostAttachContainer.getChildAt(i);
                }
                cnt++;
            }
            i++;
        }
        int i2 = 0;
        for (Attachment att2 : this.e.attachments) {
            if (att2 instanceof ImageAttachment) {
                if (cnt == idx) {
                    return this.attachContainer.getChildAt(i2);
                }
                cnt++;
            }
            i2++;
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void openPhotoList(int index, View view, ArrayList<Photo> photos, NewsEntry e, View container, int vID) {
        ViewGroup attachContainer = (ViewGroup) container.findViewById(vID);
        for (int i = 0; i < Math.min(attachContainer.getChildCount(), photos.size()); i++) {
            View v = attachContainer.getChildAt(i);
            int[] pos = {0, 0};
            v.getLocationOnScreen(pos);
            photos.get(i).viewBounds = new Rect(pos[0], pos[1], pos[0] + v.getWidth(), pos[1] + v.getHeight());
            int top = ViewUtils.getViewOffset(v, (View) container.getParent()).y;
            photos.get(i).viewClipTop = top < 0 ? -top : 0;
        }
        if (e != null && ((e.type == 6 || e.type == 7 || e.type == 9) && e.postID > 5)) {
            Bundle args = new Bundle();
            Drawable d = ((ImageView) attachContainer.getChildAt(index)).getDrawable();
            if (d != null && (d instanceof BitmapDrawable)) {
                PhotoViewerFragment.sharedThumb = ((BitmapDrawable) d).getBitmap();
            }
            args.putInt("orientation", view.getResources().getConfiguration().orientation);
            args.putParcelableArrayList("list", photos);
            args.putInt("position", index);
            args.putParcelable("feed_entry", e);
            if ((container instanceof NewsItemView) && ((NewsItemView) container).photosMode) {
                args.putInt("bg_color", -15066598);
            }
            Navigate.to("PhotoViewerFragment", args, (Activity) container.getContext(), true, -1, -1);
            return;
        }
        Drawable d2 = ((ImageView) attachContainer.getChildAt(index)).getDrawable();
        if (d2 != null && (d2 instanceof BitmapDrawable)) {
            PhotoViewerFragment.sharedThumb = ((BitmapDrawable) d2).getBitmap();
        }
        Bundle args2 = new Bundle();
        args2.putInt("orientation", view.getResources().getConfiguration().orientation);
        args2.putParcelableArrayList("list", photos);
        args2.putInt("position", index);
        if ((container instanceof NewsItemView) && ((NewsItemView) container).photosMode) {
            args2.putInt("bg_color", -15066598);
        }
        Navigate.to("PhotoViewerFragment", args2, (Activity) container.getContext(), true, -1, -1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void like(final boolean liked) {
        this.e.flag(8, liked);
        if (liked) {
            this.e.numLikes++;
        } else {
            NewsEntry newsEntry = this.e;
            newsEntry.numLikes--;
        }
        updateInfoLine();
        if (!this.liking) {
            this.liking = true;
            final int lOid = this.e.ownerID;
            final int lPid = this.e.postID;
            new WallLike(liked, this.e.ownerID, this.e.postID, false, this.e.type, 0, "").setCallback(new Callback<WallLike.Result>() { // from class: com.vkontakte.android.NewsItemView.5
                @Override // com.vkontakte.android.api.Callback
                public void success(WallLike.Result res) {
                    if (NewsItemView.this.e != null && lOid == NewsItemView.this.e.ownerID && lPid == NewsItemView.this.e.postID) {
                        NewsItemView.this.e.numLikes = res.likes;
                        if (liked) {
                            NewsItemView.this.e.numRetweets = res.retweets;
                        }
                        NewsItemView.this.liking = false;
                        if (NewsItemView.this.e.flag(8) != liked) {
                            NewsItemView.this.post(new Runnable() { // from class: com.vkontakte.android.NewsItemView.5.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    NewsItemView.this.like(NewsItemView.this.e.flag(8));
                                }
                            });
                        } else {
                            NewsItemView.this.post(new Runnable() { // from class: com.vkontakte.android.NewsItemView.5.2
                                @Override // java.lang.Runnable
                                public void run() {
                                    NewsItemView.this.updateInfoLine();
                                }
                            });
                        }
                    }
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse err) {
                    if (NewsItemView.this.e != null && lOid == NewsItemView.this.e.ownerID && lPid == NewsItemView.this.e.postID) {
                        if (liked) {
                            NewsEntry newsEntry2 = NewsItemView.this.e;
                            newsEntry2.numLikes--;
                        } else {
                            NewsItemView.this.e.numLikes++;
                        }
                        NewsItemView.this.e.flag(8, !liked);
                        NewsItemView.this.liking = false;
                        NewsItemView.this.post(new Runnable() { // from class: com.vkontakte.android.NewsItemView.5.3
                            @Override // java.lang.Runnable
                            public void run() {
                                Toast.makeText(NewsItemView.this.getContext(), R.string.error, 0).show();
                                NewsItemView.this.updateInfoLine();
                            }
                        });
                    }
                }
            }).exec();
        }
    }

    private int getInvisPartBottom() {
        int pHeight = ((View) getParent()).getHeight();
        if (getBottom() <= pHeight) {
            return 0;
        }
        int invisPart = getBottom() - pHeight;
        return invisPart;
    }

    private int getInvisPartTop() {
        return -Math.min(0, getTop());
    }

    @Override // android.view.ViewTreeObserver.OnPreDrawListener
    public boolean onPreDraw() {
        if (getParent() != null) {
            updateAttachViews();
            return true;
        }
        return true;
    }

    private static class AttachmentViewInfo {
        Rect rect;
        View view;

        private AttachmentViewInfo() {
        }
    }
}
