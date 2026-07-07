package com.vkontakte.android.ui.posts;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ImageSpan;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.R;
import com.vkontakte.android.TimeUtils;

/* JADX INFO: loaded from: classes.dex */
public class RepostPostDisplayItem extends PostDisplayItem {
    private View.OnClickListener clickListener;
    public int origID;
    private NewsEntry post;
    public int repostType;
    public int time;
    public int uid;
    public String userName;
    public String userPhoto;

    public RepostPostDisplayItem(int _postID, int _postOwnerID, String _userName, String _userPhoto, int _uid, int _time, int _origID, int _repostType, NewsEntry _post) {
        super(_postID, _postOwnerID);
        this.clickListener = new View.OnClickListener() { // from class: com.vkontakte.android.ui.posts.RepostPostDisplayItem.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                String type = "wall";
                if (RepostPostDisplayItem.this.repostType == 1) {
                    type = "photo";
                }
                if (RepostPostDisplayItem.this.repostType == 2) {
                    type = "video";
                }
                Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://openvk.xyz/" + type + RepostPostDisplayItem.this.uid + "_" + RepostPostDisplayItem.this.origID));
                v.getContext().startActivity(intent);
            }
        };
        this.userName = _userName;
        this.userPhoto = _userPhoto;
        this.uid = _uid;
        this.time = _time;
        this.origID = _origID;
        this.repostType = _repostType;
        this.post = _post;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public int getType() {
        return 3;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public int getImageCount() {
        return 1;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public View getView(Context context, View reuse) {
        View view = reuse;
        if (reuse == null) {
            view = View.inflate(context, R.layout.news_item_repost, null);
            ViewHolder holder = new ViewHolder();
            holder.name = (TextView) view.findViewById(R.id.post_retweet_name);
            holder.time = (TextView) view.findViewById(R.id.post_retweet_time);
            holder.photo = (ImageView) view.findViewById(R.id.post_retweet_photo);
            view.setTag(holder);
        }
        ViewHolder holder2 = (ViewHolder) view.getTag();
        holder2.name.setText(this.userName);
        holder2.name.setOnClickListener(this.clickListener);
        String type = null;
        if (this.repostType == 1) {
            type = ", " + context.getResources().getString(R.string.photo).toLowerCase();
        }
        if (this.repostType == 2) {
            type = ", " + context.getResources().getString(R.string.video).toLowerCase();
        }
        if (this.repostType == 5) {
            type = " " + context.getResources().getString(R.string.ntf_to_post);
        }
        StringBuilder sbAppend = new StringBuilder().append(TimeUtils.langDateRelative(this.time, context.getResources()));
        if (type == null) {
            type = "";
        }
        CharSequence infoHtml = sbAppend.append(type).toString();
        if (this.post != null && this.post.platform != 0 && this.repostType != 5) {
            SpannableStringBuilder bldr = new SpannableStringBuilder(infoHtml);
            Spannable sp = Spannable.Factory.getInstance().newSpannable("F");
            Drawable d = context.getResources().getDrawable(this.post.getPlatformIconResource());
            d.setBounds(0, 0, d.getIntrinsicWidth(), d.getIntrinsicHeight());
            sp.setSpan(new ImageSpan(d, 1), 0, 1, 0);
            bldr.append(" ");
            bldr.append((CharSequence) sp);
            infoHtml = bldr;
        }
        holder2.time.setText(infoHtml);
        return view;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public String getImageURL(int image) {
        return this.userPhoto;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public void setImage(int image, View view, Bitmap bmp, boolean fromCache) {
        ViewHolder holder = (ViewHolder) view.getTag();
        if (bmp != null) {
            holder.photo.setImageBitmap(bmp);
        } else {
            holder.photo.setImageResource(this.uid > 0 ? R.drawable.user_placeholder : R.drawable.group_placeholder);
        }
    }

    private static class ViewHolder {
        TextView name;
        ImageView photo;
        TextView time;

        private ViewHolder() {
        }
    }
}
