package com.vkontakte.android.data;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Parcelable;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import com.vkontakte.android.AdAttachment;
import com.vkontakte.android.Attachment;
import com.vkontakte.android.AudioAttachment;
import com.vkontakte.android.AudioFile;
import com.vkontakte.android.Auth;
import com.vkontakte.android.DocumentAttachment;
import com.vkontakte.android.GeoAttachment;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImageAttachment;
import com.vkontakte.android.LinkParser;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.PollAttachment;
import com.vkontakte.android.R;
import com.vkontakte.android.RepostAttachment;
import com.vkontakte.android.SignatureLinkAttachment;
import com.vkontakte.android.StickerAttachment;
import com.vkontakte.android.ThumbAttachment;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.wall.WallDelete;
import com.vkontakte.android.api.wall.WallEdit;
import com.vkontakte.android.api.wall.WallLike;
import com.vkontakte.android.api.wall.WallPost;
import com.vkontakte.android.api.wall.WallSetFixed;
import com.vkontakte.android.cache.NewsfeedCache;
import com.vkontakte.android.cache.UserWallCache;
import com.vkontakte.android.ui.posts.AttachContainerPostDisplayItem;
import com.vkontakte.android.ui.posts.AudioPostDisplayItem;
import com.vkontakte.android.ui.posts.ButtonsPostDisplayItem;
import com.vkontakte.android.ui.posts.CommentPostDisplayItem;
import com.vkontakte.android.ui.posts.CommonAttachmentPostDisplayItem;
import com.vkontakte.android.ui.posts.FooterPostDisplayItem;
import com.vkontakte.android.ui.posts.HeaderPostDisplayItem;
import com.vkontakte.android.ui.posts.PostDisplayItem;
import com.vkontakte.android.ui.posts.RepostPostDisplayItem;
import com.vkontakte.android.ui.posts.SignaturePostDisplayItem;
import com.vkontakte.android.ui.posts.TextPostDisplayItem;
import com.vkontakte.android.ui.posts.ThumbsBlockPostDisplayItem;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class Posts {
    public static final String ACTION_NEW_POST_BROADCAST = "com.vkontakte.android.NEW_POST_ADDED";
    public static final String ACTION_POST_DELETED_BROADCAST = "com.vkontakte.android.POST_DELETED";
    public static final String ACTION_POST_REPLACED_BROADCAST = "com.vkontakte.android.POST_REPLACED";
    public static final String ACTION_POST_UPDATED_BROADCAST = "com.vkontakte.android.POST_UPDATED";
    public static final String ACTION_RELOAD_FEED = "com.vkontakte.android.RELOAD_FEED";
    public static final String ACTION_RELOAD_PROFILE = "com.vkontakte.android.RELOAD_PROFILE";
    public static final String ACTION_USER_NAME_CHANGED = "com.vkontakte.android.USER_NAME_CHANGED";
    public static final String ACTION_USER_PHOTO_CHANGED = "com.vkontakte.android.USER_PHOTO_CHANGED";
    public static boolean feedClearForNew;
    public static String feedFrom;
    public static int feedItem;
    public static int feedItemOffset;
    public static int feedOffset;
    public static String newNewsFrom;
    public static ArrayList<NewsEntry> feed = new ArrayList<>();
    public static ArrayList<NewsEntry> preloadedFeed = new ArrayList<>();
    public static ArrayList<NewsEntry> newNews = new ArrayList<>();
    private static ArrayList<Long> liking = new ArrayList<>();

    public static void publishPostponed(final NewsEntry e, final Activity context, final Runnable runAfter) {
        new WallPost(e.ownerID, e.postID).setCallback(new SimpleCallback<Integer>(context) { // from class: com.vkontakte.android.data.Posts.1
            @Override // com.vkontakte.android.api.Callback
            public void success(Integer id) {
                Intent intent = new Intent(Posts.ACTION_POST_DELETED_BROADCAST);
                intent.putExtra("owner_id", e.ownerID);
                intent.putExtra("post_id", e.postID);
                intent.putExtra("post", e);
                context.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
                NewsEntry n = new NewsEntry(e);
                n.flag(2048, false);
                n.flags |= 2;
                n.postID = id.intValue();
                n.time = TimeUtils.getCurrentTime();
                Intent intent2 = new Intent(Posts.ACTION_NEW_POST_BROADCAST);
                intent2.putExtra("entry", n);
                context.sendBroadcast(intent2, "com.vkontakte.android.permission.ACCESS_DATA");
                Toast.makeText(context, R.string.wall_ok, 0).show();
                if (runAfter != null) {
                    runAfter.run();
                }
            }
        }).wrapProgress(context).exec(context);
    }

    public static List<PostDisplayItem> buildAttachItems(List<Attachment> attachments, int postID, int ownerID, NewsEntry e, String referer, boolean fromList) {
        ArrayList<PostDisplayItem> result = new ArrayList<>();
        ArrayList<ThumbAttachment> tAtts = new ArrayList<>();
        ArrayList<AudioAttachment> audios = new ArrayList<>();
        ArrayList arrayList = new ArrayList();
        ArrayList<Attachment> arrayList2 = new ArrayList();
        ArrayList<Attachment> arrayList3 = new ArrayList();
        SignatureLinkAttachment sig = null;
        RepostAttachment repost = null;
        for (Attachment parcelable : attachments) {
            if (parcelable != null) {
                if (parcelable instanceof ThumbAttachment) {
                    tAtts.add((ThumbAttachment) parcelable);
                } else if (parcelable instanceof AudioAttachment) {
                    audios.add((AudioAttachment) parcelable);
                } else if (parcelable instanceof SignatureLinkAttachment) {
                    sig = (SignatureLinkAttachment) parcelable;
                } else if (parcelable instanceof RepostAttachment) {
                    repost = (RepostAttachment) parcelable;
                } else if (!fromList && (parcelable instanceof PollAttachment)) {
                    arrayList.add(parcelable);
                } else if (parcelable instanceof StickerAttachment) {
                    arrayList.add(parcelable);
                } else if (fromList && (parcelable instanceof PollAttachment)) {
                    arrayList3.add(parcelable);
                } else if ((!(parcelable instanceof DocumentAttachment) || ((ImageAttachment) parcelable).getImageURL() == null) && ((!(parcelable instanceof GeoAttachment) || ((GeoAttachment) parcelable).id > 0) && !(parcelable instanceof AdAttachment))) {
                    arrayList2.add(parcelable);
                } else {
                    arrayList.add(parcelable);
                }
            }
        }
        if (tAtts.size() > 0) {
            result.add(new ThumbsBlockPostDisplayItem(e, tAtts, false, referer));
        }
        if (audios.size() > 0) {
            AudioFile[] pl = new AudioFile[audios.size()];
            for (int i = 0; i < audios.size(); i++) {
                pl[i] = new AudioFile(audios.get(i));
            }
            int i2 = 0;
            for (AudioAttachment aa : audios) {
                aa.playlist = pl;
                aa.playlistPos = i2;
                aa.referer = referer;
                result.add(new AudioPostDisplayItem(postID, ownerID, aa));
                i2++;
            }
        }
        if (arrayList3.size() > 0) {
            for (Attachment aa2 : arrayList3) {
                result.add(new CommonAttachmentPostDisplayItem(postID, ownerID, aa2));
            }
        }
        if (arrayList.size() > 0) {
            result.add(new AttachContainerPostDisplayItem(postID, ownerID, arrayList, fromList));
        }
        if (arrayList2.size() > 0) {
            for (Attachment aa3 : arrayList2) {
                result.add(new CommonAttachmentPostDisplayItem(postID, ownerID, aa3));
            }
        }
        if (sig != null) {
            result.add(new SignaturePostDisplayItem(postID, ownerID, sig));
        }
        if (repost != null) {
            result.add(new RepostPostDisplayItem(postID, ownerID, repost.name, repost.photo, repost.ownerID, repost.time, repost.postID, repost.type, null));
        }
        return result;
    }

    public static List<PostDisplayItem> buildItems(NewsEntry e, boolean photosMode, String referer, boolean feedbackStyle, boolean canHideFromFeed, View.OnClickListener menuClickListener, boolean fromList) {
        ArrayList<PostDisplayItem> result = new ArrayList<>();
        HeaderPostDisplayItem hdr = new HeaderPostDisplayItem(e, photosMode, fromList);
        hdr.menuClickListener = menuClickListener;
        hdr.showMenu = menuClickListener != null && (!(e.type == 6 || e.type == 7 || e.type == 9) || (canHideFromFeed && e.ownerID != Global.uid));
        result.add(hdr);
        if (e.flag(32)) {
            if (e.retweetText != null && e.retweetText.length() > 0) {
                result.add(new TextPostDisplayItem(e.postID, e.ownerID, fromList ? e.displayableRetweetText : Global.replaceEmoji(LinkParser.parseLinks(e.retweetText)), false, !fromList));
            }
            if (e.repostAttachments.size() > 0) {
                result.addAll(buildAttachItems(e.repostAttachments, e.postID, e.ownerID, e, referer, fromList));
            }
            result.add(new RepostPostDisplayItem(e.postID, e.ownerID, e.retweetUserName, e.retweetUserPhoto, e.retweetUID, e.retweetOrigTime, e.retweetOrigId, e.retweetType, e));
        }
        if (e.flag(32768)) {
            if (e.text.length() > 0) {
                result.add(new TextPostDisplayItem(e.postID, e.ownerID, VKApplication.context.getResources().getString(e.f ? R.string.page_deleted_f : R.string.page_deleted_m), true, false));
            } else {
                result.add(new TextPostDisplayItem(e.postID, e.ownerID, VKApplication.context.getResources().getString(e.f ? R.string.page_deleted_silent_f : R.string.page_deleted_silent_m), true, false));
            }
        }
        if (e.text.length() > 0 && !photosMode) {
            result.add(new TextPostDisplayItem(e.postID, e.ownerID, fromList ? e.displayablePreviewText : Global.replaceEmoji(LinkParser.parseLinks(e.text)), e.flag(16), !fromList));
        }
        result.addAll(buildAttachItems(e.attachments, e.postID, e.ownerID, e, referer, fromList));
        if (fromList) {
            if (e.type != 5 && e.type != 11 && e.type != 6 && e.type != 7 && e.type != 9 && !e.flag(4096) && !e.flag(2048)) {
                result.add(new FooterPostDisplayItem(e, feedbackStyle, e.type != 4));
            }
            if (e.flag(4096) && Groups.getAdminLevel(-e.ownerID) >= 2) {
                result.add(new ButtonsPostDisplayItem(e));
            }
            if (e.lastComment != null) {
                result.add(new CommentPostDisplayItem(e.postID, e.ownerID, e.lastComment, e.lastCommentUserName, e.lastCommentUserPhoto, e.numComments, e.lastCommentTime));
            }
        }
        result.get(0).bgType = 1;
        result.get(result.size() - 1).bgType = 2;
        if (e.type == 7 || e.type == 6 || e.type == 9) {
            for (PostDisplayItem di : result) {
                di.clickable = false;
            }
        }
        return result;
    }

    public static void editRepostComment(final NewsEntry e, String text, final Activity act) {
        final EditText edit = new EditText(act);
        edit.setText(text);
        edit.setLines(4);
        edit.setGravity(48);
        edit.setSelection(edit.getText().length());
        edit.setBackgroundColor(0);
        new VKAlertDialog.Builder(act).setTitle(R.string.add_comment_hint).setView(edit).setPositiveButton(R.string.save, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.data.Posts.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                Posts.saveRepostComment(e, edit.getText().toString(), act);
            }
        }).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void saveRepostComment(final NewsEntry e, final String newComment, final Activity act) {
        new WallEdit(e.postID, e.ownerID, newComment).setCallback(new ResultlessCallback(act) { // from class: com.vkontakte.android.data.Posts.3
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                Toast.makeText(act, R.string.post_edit_saved, 0).show();
                e.retweetText = newComment;
                if (e.ownerID == Global.uid) {
                    UserWallCache.remove(e.postID, act);
                    UserWallCache.add(e, act);
                }
                if (e.ownerID == e.userID) {
                    NewsfeedCache.remove(e.ownerID, e.postID, act);
                    NewsfeedCache.add(e, act);
                }
                Intent intent = new Intent(Posts.ACTION_POST_REPLACED_BROADCAST);
                intent.putExtra("entry", e);
                act.sendBroadcast(intent);
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse err) {
                super.fail(err);
                Posts.editRepostComment(e, newComment, act);
            }
        }).wrapProgress(act).exec(act);
    }

    public static void deletePost(final NewsEntry e, final Activity act) {
        try {
            new WallDelete(e.ownerID, e.postID, e.type).setCallback(new ResultlessCallback(act) { // from class: com.vkontakte.android.data.Posts.4
                @Override // com.vkontakte.android.api.ResultlessCallback
                public void success() {
                    NewsfeedCache.remove(e.ownerID, e.postID, act);
                    Intent intent = new Intent(Posts.ACTION_POST_DELETED_BROADCAST);
                    intent.putExtra("owner_id", e.ownerID);
                    intent.putExtra("post_id", e.postID);
                    intent.putExtra("post", e);
                    act.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
                }
            }).wrapProgress(act).exec(act);
        } catch (Exception e2) {
        }
    }

    public static void like(final NewsEntry e, final boolean liked, final Activity act) {
        if (Auth.ensureLoggedIn(act)) {
            e.flag(8, liked);
            final long id = (((long) e.type) << 60) | (((long) e.ownerID) << 32) | ((long) e.postID);
            if (liked) {
                e.numLikes++;
            } else {
                e.numLikes--;
            }
            broadcastPostUpdate(e);
            if (!liking.contains(Long.valueOf(id))) {
                liking.add(Long.valueOf(id));
                final int lOid = e.ownerID;
                final int lPid = e.postID;
                new WallLike(liked, e.ownerID, e.postID, false, e.type, 0, "").setCallback(new Callback<WallLike.Result>() { // from class: com.vkontakte.android.data.Posts.5
                    @Override // com.vkontakte.android.api.Callback
                    public void success(WallLike.Result res) {
                        Posts.liking.remove(Long.valueOf(id));
                        e.numLikes = res.likes;
                        if (liked) {
                            e.numRetweets = res.retweets;
                        }
                        if (e.flag(8) == liked) {
                            Posts.broadcastPostUpdate(e);
                        } else {
                            Posts.like(e, e.flag(8), act);
                        }
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse err) {
                        if (e != null && lOid == e.ownerID && lPid == e.postID) {
                            if (liked) {
                                NewsEntry newsEntry = e;
                                newsEntry.numLikes--;
                            } else {
                                e.numLikes++;
                            }
                            e.flag(8, !liked);
                            Posts.liking.remove(Long.valueOf(id));
                            act.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.data.Posts.5.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    Toast.makeText(act, R.string.error, 0).show();
                                }
                            });
                            Posts.broadcastPostUpdate(e);
                        }
                    }
                }).exec();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void broadcastPostUpdate(NewsEntry post) {
        Intent intent = new Intent(ACTION_POST_UPDATED_BROADCAST);
        intent.putExtra("post_id", post.postID);
        intent.putExtra("owner_id", post.ownerID);
        intent.putExtra("post_type", post.type);
        intent.putExtra("comments", post.numComments);
        intent.putExtra("retweets", post.numRetweets);
        intent.putExtra("likes", post.numLikes);
        intent.putExtra("liked", post.flag(8));
        intent.putExtra("retweeted", post.flag(4));
        VKApplication.context.sendBroadcast(intent);
        if (post.type == 0) {
            NewsfeedCache.update(VKApplication.context, post.ownerID, post.postID, post.numLikes, post.numComments, post.numRetweets, post.flag(8), post.flag(4));
        }
    }

    public static void toggleFixed(final NewsEntry post, final Activity act, final Runnable runAfter) {
        new WallSetFixed(post.postID, post.ownerID, !post.flag(1024)).setCallback(new ResultlessCallback(act) { // from class: com.vkontakte.android.data.Posts.6
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                Intent intent = new Intent();
                intent.setAction(Posts.ACTION_RELOAD_PROFILE);
                intent.putExtra("id", post.ownerID);
                act.sendBroadcast(intent);
                if (runAfter != null) {
                    runAfter.run();
                }
            }
        }).wrapProgress(act).exec(act);
    }
}
