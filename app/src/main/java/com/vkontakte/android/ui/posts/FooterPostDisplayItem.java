package com.vkontakte.android.ui.posts;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import com.vkontakte.android.Auth;
import com.vkontakte.android.Global;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.R;
import com.vkontakte.android.RepostActivity;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.wall.WallLike;
import com.vkontakte.android.data.Posts;
import com.vkontakte.android.ui.OverlayTextView;

/* JADX INFO: loaded from: classes.dex */
public class FooterPostDisplayItem extends PostDisplayItem {
    private View.OnClickListener commentsOnClick;
    public NewsEntry e;
    private boolean feedback;
    private View.OnClickListener likesOnClick;
    private boolean liking;
    private View.OnClickListener repostsOnClick;
    private boolean showLikes;

    public FooterPostDisplayItem(NewsEntry _e, boolean _feedback, boolean likes) {
        super(_e.postID, _e.ownerID);
        this.e = _e;
        this.commentsOnClick = new View.OnClickListener() { // from class: com.vkontakte.android.ui.posts.FooterPostDisplayItem.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Bundle args = new Bundle();
                args.putParcelable("entry", FooterPostDisplayItem.this.e);
                args.putInt("comment", -1);
                Navigate.to("PostViewFragment", args, (Activity) v.getContext());
            }
        };
        this.likesOnClick = new View.OnClickListener() { // from class: com.vkontakte.android.ui.posts.FooterPostDisplayItem.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Posts.like(FooterPostDisplayItem.this.e, !FooterPostDisplayItem.this.e.flag(8), (Activity) v.getContext());
            }
        };
        this.repostsOnClick = new View.OnClickListener() { // from class: com.vkontakte.android.ui.posts.FooterPostDisplayItem.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (Auth.ensureLoggedIn((Activity) v.getContext())) {
                    Intent intent = new Intent(v.getContext(), (Class<?>) RepostActivity.class);
                    intent.putExtra("post", FooterPostDisplayItem.this.e);
                    v.getContext().startActivity(intent);
                }
            }
        };
        this.showLikes = likes;
        this.feedback = _feedback;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public int getType() {
        return 1;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public int getImageCount() {
        return 0;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public View getView(Context context, View reuse) {
        View view = reuse;
        if (reuse == null) {
            view = View.inflate(context, this.feedback ? R.layout.news_item_footer_feedback : R.layout.news_item_footer, null);
            ViewHolder holder = new ViewHolder();
            holder.likes = (TextView) view.findViewById(R.id.post_likes);
            holder.comments = (TextView) view.findViewById(R.id.post_comments);
            holder.reposts = (TextView) view.findViewById(R.id.post_reposts);
            view.setTag(holder);
        }
        ViewHolder holder2 = (ViewHolder) view.getTag();
        int padContent = Global.scale(15.0f);
        int padEmpty = Global.scale(20.0f);
        if (this.e.numComments > 0) {
            holder2.comments.setText(this.e.numComments + "");
            holder2.comments.setCompoundDrawablePadding(Global.scale(10.0f));
            holder2.comments.setPadding(padContent, 0, padContent, 0);
        } else {
            holder2.comments.setText("");
            holder2.comments.setCompoundDrawablePadding(0);
            holder2.comments.setPadding(padEmpty, 0, padEmpty, 0);
        }
        if (this.e.numLikes > 0) {
            holder2.likes.setText(this.e.numLikes + "");
            holder2.likes.setCompoundDrawablePadding(Global.scale(10.0f));
            holder2.likes.setPadding(padContent, 0, padContent, 0);
        } else {
            holder2.likes.setText("");
            holder2.likes.setCompoundDrawablePadding(0);
            holder2.likes.setPadding(padEmpty, 0, padEmpty, 0);
        }
        if (this.e.numRetweets > 0) {
            holder2.reposts.setText(this.e.numRetweets + "");
            holder2.reposts.setCompoundDrawablePadding(Global.scale(10.0f));
            holder2.reposts.setPadding(padContent, 0, padContent, 0);
        } else {
            holder2.reposts.setText("");
            holder2.reposts.setCompoundDrawablePadding(0);
            holder2.reposts.setPadding(padEmpty, 0, padEmpty, 0);
        }
        if (this.showLikes) {
            holder2.likes.setVisibility(0);
            holder2.reposts.setVisibility(0);
        } else {
            holder2.likes.setVisibility(4);
            holder2.reposts.setVisibility(4);
        }
        holder2.likes.setSelected(this.e.flag(8));
        holder2.reposts.setSelected(this.e.flag(4));
        view.setTag(R.id.wall_view_post, this.e);
        holder2.likes.setOnClickListener(this.likesOnClick);
        holder2.reposts.setOnClickListener(this.repostsOnClick);
        holder2.comments.setOnClickListener(this.commentsOnClick);
        if (this.feedback) {
            if (this.e.flag(8)) {
                ((OverlayTextView) holder2.likes).setBackgroundResource(R.drawable.btn_post_act);
                ((OverlayTextView) holder2.likes).setOverlay(R.drawable.btn_post_act_hl);
                ((OverlayTextView) holder2.likes).setTextColor(-1);
                ((OverlayTextView) holder2.likes).setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_post_liked, 0, 0, 0);
            } else {
                ((OverlayTextView) holder2.likes).setBackgroundResource(R.drawable.btn_post);
                ((OverlayTextView) holder2.likes).setOverlay(R.drawable.btn_post_hl);
                ((OverlayTextView) holder2.likes).setTextColor(-6710887);
                ((OverlayTextView) holder2.likes).setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_post_like, 0, 0, 0);
            }
            holder2.likes.setPadding(Global.scale(this.e.numLikes > 0 ? 10.0f : 15.0f), 0, Global.scale(this.e.numLikes > 0 ? 10.0f : 15.0f), 0);
            if (this.e.flag(4)) {
                ((OverlayTextView) holder2.reposts).setBackgroundResource(R.drawable.btn_post_act);
                ((OverlayTextView) holder2.reposts).setOverlay(R.drawable.btn_post_act_hl);
                ((OverlayTextView) holder2.reposts).setTextColor(-1);
                ((OverlayTextView) holder2.reposts).setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_post_reposted, 0, 0, 0);
            } else {
                ((OverlayTextView) holder2.reposts).setBackgroundResource(R.drawable.btn_post);
                ((OverlayTextView) holder2.reposts).setOverlay(R.drawable.btn_post_hl);
                ((OverlayTextView) holder2.reposts).setTextColor(-6710887);
                ((OverlayTextView) holder2.reposts).setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_post_repost, 0, 0, 0);
            }
            holder2.reposts.setPadding(Global.scale(this.e.numRetweets > 0 ? 10.0f : 15.0f), 0, Global.scale(this.e.numRetweets <= 0 ? 15.0f : 10.0f), 0);
            ((OverlayTextView) holder2.comments).setOverlay(R.drawable.btn_post_hl);
        }
        return view;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public String getImageURL(int image) {
        return null;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public void setImage(int image, View view, Bitmap bmp, boolean fromCache) {
    }

    private static class ViewHolder {
        TextView comments;
        TextView likes;
        TextView reposts;

        private ViewHolder() {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void like(final boolean liked, final View view) {
        this.e.flag(8, liked);
        if (liked) {
            this.e.numLikes++;
        } else {
            NewsEntry newsEntry = this.e;
            newsEntry.numLikes--;
        }
        getView(view.getContext(), (View) view.getParent());
        if (!this.liking) {
            this.liking = true;
            final int lOid = this.e.ownerID;
            final int lPid = this.e.postID;
            new WallLike(liked, this.e.ownerID, this.e.postID, false, this.e.type, 0, "").setCallback(new Callback<WallLike.Result>() { // from class: com.vkontakte.android.ui.posts.FooterPostDisplayItem.4
                @Override // com.vkontakte.android.api.Callback
                public void success(WallLike.Result res) {
                    FooterPostDisplayItem.this.liking = false;
                    NewsEntry _e = (NewsEntry) view.getTag(R.id.wall_view_post);
                    if (_e != null && lOid == _e.ownerID && lPid == _e.postID) {
                        FooterPostDisplayItem.this.e.numLikes = res.likes;
                        if (liked) {
                            FooterPostDisplayItem.this.e.numRetweets = res.retweets;
                        }
                        if (FooterPostDisplayItem.this.e.flag(8) != liked) {
                            view.post(new Runnable() { // from class: com.vkontakte.android.ui.posts.FooterPostDisplayItem.4.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    FooterPostDisplayItem.this.like(FooterPostDisplayItem.this.e.flag(8), view);
                                }
                            });
                        } else {
                            view.post(new Runnable() { // from class: com.vkontakte.android.ui.posts.FooterPostDisplayItem.4.2
                                @Override // java.lang.Runnable
                                public void run() {
                                    FooterPostDisplayItem.this.getView(view.getContext(), (View) view.getParent());
                                }
                            });
                        }
                    }
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse err) {
                    if (FooterPostDisplayItem.this.e != null && lOid == FooterPostDisplayItem.this.e.ownerID && lPid == FooterPostDisplayItem.this.e.postID) {
                        if (liked) {
                            NewsEntry newsEntry2 = FooterPostDisplayItem.this.e;
                            newsEntry2.numLikes--;
                        } else {
                            FooterPostDisplayItem.this.e.numLikes++;
                        }
                        FooterPostDisplayItem.this.e.flag(8, !liked);
                        FooterPostDisplayItem.this.liking = false;
                        view.post(new Runnable() { // from class: com.vkontakte.android.ui.posts.FooterPostDisplayItem.4.3
                            @Override // java.lang.Runnable
                            public void run() {
                                Toast.makeText(view.getContext(), R.string.error, 0).show();
                                FooterPostDisplayItem.this.getView(view.getContext(), (View) view.getParent());
                            }
                        });
                    }
                }
            }).exec();
        }
    }
}
