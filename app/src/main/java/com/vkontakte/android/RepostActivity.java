package com.vkontakte.android;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.Toast;
import com.google.android.gms.common.Scopes;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.wall.WallRepost;
import com.vkontakte.android.cache.NewsfeedCache;
import com.vkontakte.android.cache.UserWallCache;
import com.vkontakte.android.data.Posts;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class RepostActivity extends VKActivity {
    private static final int SEL_CHAT_RESULT = 102;
    private static final int SEL_GROUP_RESULT = 101;
    private String groupName;
    private String groupPhoto;
    private NewsEntry post;

    @Override // com.vkontakte.android.VKActivity, android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        overridePendingTransition(0, 0);
        this.post = (NewsEntry) getIntent().getParcelableExtra("post");
        ArrayList<String> items = new ArrayList<>();
        final ArrayList<String> acts = new ArrayList<>();
        if ((this.post.flag(1) || ((this.post.ownerID == Global.uid && this.post.ownerID == this.post.userID) || this.post.type == 1 || this.post.type == 5 || this.post.type == 2)) && !this.post.flag(512)) {
            if ((!this.post.flag(4) && this.post.ownerID != Global.uid) || (this.post.type == 5 && this.post.userID != Global.uid)) {
                items.add(getString(R.string.repost_own_wall));
                acts.add("me");
            }
            items.add(getString(R.string.repost_group));
            acts.add("group");
        }
        if (this.post.type != 5) {
            items.add(getString(R.string.repost_message));
            acts.add("msg");
        }
        setContentView(new View(this));
        if (getIntent().hasExtra("msg")) {
            startChatChooser();
        } else {
            new VKAlertDialog.Builder(this).setTitle(this.post.type == 5 ? R.string.repost_dlg_title_comment : R.string.repost_dlg_title).setItems((CharSequence[]) items.toArray(new String[0]), new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.RepostActivity.2
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    String act = (String) acts.get(which);
                    if ("me".equals(act)) {
                        RepostActivity.this.repostWithComment(0);
                    } else if ("group".equals(act)) {
                        RepostActivity.this.startGroupChooser();
                    } else if ("msg".equals(act)) {
                        RepostActivity.this.startChatChooser();
                    }
                }
            }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.RepostActivity.1
                @Override // android.content.DialogInterface.OnCancelListener
                public void onCancel(DialogInterface dialog) {
                    RepostActivity.this.finish();
                }
            }).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startGroupChooser() {
        Bundle args = new Bundle();
        args.putBoolean("admin_only", true);
        args.putBoolean("select", true);
        Intent intent = new Intent(this, (Class<?>) FragmentWrapperActivity.class);
        intent.putExtra("class", "GroupsFragment");
        intent.putExtra("args", args);
        startActivityForResult(intent, 101);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startChatChooser() {
        Intent intent = new Intent(this, (Class<?>) ForwardMessageActivity.class);
        startActivityForResult(intent, 102);
    }

    @Override // android.app.Activity
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        if (resCode != -1) {
            finish();
            return;
        }
        if (reqCode == 101 && resCode == -1) {
            this.groupName = data.getStringExtra("name");
            this.groupPhoto = data.getStringExtra("photo");
            repostWithComment(data.getIntExtra("gid", 0));
        }
        if (reqCode == 102 && resCode == -1) {
            UserProfile profile = (UserProfile) data.getParcelableExtra(Scopes.PROFILE);
            Bundle args = new Bundle();
            args.putInt("id", profile.uid);
            args.putCharSequence("title", profile.fullName);
            if (profile.uid < 2000000000) {
                args.putCharSequence("photo", profile.photo);
            }
            args.putParcelable("post", this.post);
            Navigate.to("ChatFragment", args, this);
            finish();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void repostWithComment(final int gid) {
        final EditText ed = new EditText(this);
        ed.setLines(4);
        ed.setGravity(51);
        ed.setBackgroundColor(0);
        AlertDialog dlg = new VKAlertDialog.Builder(this).setTitle(R.string.repost_comment_title).setView(ed).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.RepostActivity.5
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                RepostActivity.this.doRepostWithComment(gid, ed.getText().toString());
            }
        }).setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.RepostActivity.4
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                RepostActivity.this.finish();
            }
        }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.RepostActivity.3
            @Override // android.content.DialogInterface.OnCancelListener
            public void onCancel(DialogInterface dialog) {
                RepostActivity.this.finish();
            }
        }).create();
        dlg.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.vkontakte.android.RepostActivity.6
            @Override // android.content.DialogInterface.OnShowListener
            public void onShow(DialogInterface dialog) {
                InputMethodManager imm = (InputMethodManager) RepostActivity.this.getSystemService("input_method");
                imm.showSoftInput(ed, 1);
            }
        });
        dlg.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doRepostWithComment(final int gid, final String comment) {
        String type = "wall";
        String akey = null;
        if (this.post.type == 1) {
            type = "photo";
            akey = ((PhotoAttachment) this.post.attachments.get(0)).accessKey;
        }
        if (this.post.type == 2) {
            type = "video";
            akey = ((VideoAttachment) this.post.attachments.get(0)).accessKey;
        }
        new WallRepost(type + this.post.ownerID + "_" + this.post.postID, gid, comment, akey).setCallback(new SimpleCallback<WallRepost.Result>(this) { // from class: com.vkontakte.android.RepostActivity.7
            @Override // com.vkontakte.android.api.Callback
            public void success(WallRepost.Result res) {
                SharedPreferences prefs = RepostActivity.this.getSharedPreferences(null, 0);
                NewsEntry newPost = new NewsEntry(RepostActivity.this.post);
                if (gid == 0) {
                    RepostActivity.this.post.flags |= 12;
                }
                newPost.postID = res.postID;
                newPost.time = TimeUtils.getCurrentTime();
                int i = gid != 0 ? -gid : Global.uid;
                newPost.userID = i;
                newPost.ownerID = i;
                newPost.userName = gid == 0 ? prefs.getString("username", "") : RepostActivity.this.groupName;
                newPost.userPhotoURL = gid == 0 ? prefs.getString("userphoto", "") : RepostActivity.this.groupPhoto;
                newPost.retweetText = comment;
                newPost.retweetType = RepostActivity.this.post.type;
                newPost.numLikes = 0;
                newPost.numRetweets = 0;
                newPost.flags &= -13;
                newPost.flags |= 162;
                if ((RepostActivity.this.post.retweetText == null || RepostActivity.this.post.retweetText.length() <= 0) && RepostActivity.this.post.repostAttachments.size() <= 0) {
                    if (RepostActivity.this.post.flag(32)) {
                        newPost.retweetOrigId = RepostActivity.this.post.retweetOrigId;
                        newPost.retweetOrigTime = RepostActivity.this.post.retweetOrigTime;
                        newPost.retweetUID = RepostActivity.this.post.retweetUID;
                        newPost.retweetUserName = RepostActivity.this.post.retweetUserName;
                        newPost.retweetUserPhoto = RepostActivity.this.post.retweetUserPhoto;
                    } else {
                        newPost.retweetOrigId = RepostActivity.this.post.postID;
                        newPost.retweetOrigTime = RepostActivity.this.post.time;
                        newPost.retweetUID = RepostActivity.this.post.ownerID;
                        newPost.retweetUserName = RepostActivity.this.post.userName;
                        newPost.retweetUserPhoto = RepostActivity.this.post.userPhotoURL;
                    }
                } else {
                    newPost.text = RepostActivity.this.post.retweetText;
                    newPost.attachments = RepostActivity.this.post.repostAttachments;
                    if (newPost.attachments.size() > 0 && (newPost.attachments.get(newPost.attachments.size() - 1) instanceof RepostAttachment)) {
                        newPost.attachments.remove(newPost.attachments.size() - 1);
                    }
                    newPost.attachments.add(new RepostAttachment(RepostActivity.this.post.retweetUID, RepostActivity.this.post.retweetOrigId, RepostActivity.this.post.retweetOrigTime, RepostActivity.this.post.retweetUserName, RepostActivity.this.post.retweetUserPhoto, 0));
                    newPost.retweetOrigId = RepostActivity.this.post.postID;
                    newPost.retweetOrigTime = RepostActivity.this.post.time;
                    newPost.retweetUID = RepostActivity.this.post.ownerID;
                    newPost.retweetUserName = RepostActivity.this.post.userName;
                    newPost.retweetUserPhoto = RepostActivity.this.post.userPhotoURL;
                }
                NewsfeedCache.add(newPost, RepostActivity.this.getApplicationContext());
                if (gid == 0) {
                    UserWallCache.add(newPost, RepostActivity.this.getApplicationContext());
                }
                Intent intent = new Intent(Posts.ACTION_NEW_POST_BROADCAST);
                intent.putExtra("entry", newPost);
                RepostActivity.this.sendBroadcast(intent);
                if (gid == 0) {
                    Toast.makeText(RepostActivity.this, R.string.repost_ok_wall, 0).show();
                } else {
                    Toast.makeText(RepostActivity.this, R.string.repost_ok_group, 0).show();
                }
                RepostActivity.this.post.numRetweets = res.retweets;
                RepostActivity.this.post.numLikes = res.likes;
                RepostActivity.this.broadcastUpdate();
                RepostActivity.this.finish();
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse err) {
                super.fail(err);
                RepostActivity.this.finish();
            }
        }).wrapProgress(this).exec(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void broadcastUpdate() {
        if (this.post.type == 0) {
            Intent intent = new Intent(Posts.ACTION_POST_UPDATED_BROADCAST);
            intent.putExtra("post_id", this.post.postID);
            intent.putExtra("owner_id", this.post.ownerID);
            intent.putExtra("comments", this.post.numComments);
            intent.putExtra("retweets", this.post.numRetweets);
            intent.putExtra("likes", this.post.numLikes);
            intent.putExtra("liked", this.post.flag(8));
            intent.putExtra("retweeted", this.post.flag(4));
            sendBroadcast(intent);
            NewsfeedCache.update(VKApplication.context, this.post.ownerID, this.post.postID, this.post.numLikes, this.post.numComments, this.post.numRetweets, this.post.flag(8), this.post.flag(4));
        }
    }
}
