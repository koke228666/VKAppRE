package com.vkontakte.android.ui.posts;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.vkontakte.android.Global;
import com.vkontakte.android.R;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.ui.FlowLayout;

/* JADX INFO: loaded from: classes.dex */
public class CommentPostDisplayItem extends PostDisplayItem {
    public int numComments;
    public String text;
    public int time;
    public String userName;
    public String userPhoto;

    public CommentPostDisplayItem(int _postID, int _postOwnerID, String _text, String _userName, String _userPhoto, int _numComments, int _time) {
        super(_postID, _postOwnerID);
        this.text = _text;
        this.userName = _userName;
        this.userPhoto = _userPhoto;
        this.numComments = _numComments;
        this.time = _time;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public int getType() {
        return 4;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public int getImageCount() {
        return 1;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public View getView(Context context, View reuse) {
        View view = reuse;
        if (reuse == null) {
            view = View.inflate(context, R.layout.ncomment, null);
            ViewHolder holder = new ViewHolder();
            holder.title = (TextView) view.findViewById(R.id.ncomm_ntext);
            holder.text = (TextView) view.findViewById(R.id.ncomm_comment);
            holder.name = (TextView) view.findViewById(R.id.ncomm_user);
            holder.time = (TextView) view.findViewById(R.id.ncomm_time);
            holder.photo = (ImageView) view.findViewById(R.id.ncomm_photo);
            holder.attachments = (FlowLayout) view.findViewById(R.id.ncomm_attach_wrap);
            view.setTag(holder);
        }
        ViewHolder holder2 = (ViewHolder) view.getTag();
        holder2.text.setText(Global.replaceEmoji(Global.replaceHTML(this.text).replaceAll("\\[id(\\d+)\\|([^\\]]+)\\]", "$2")));
        if (this.text.length() == 0) {
            holder2.text.setVisibility(8);
        } else {
            holder2.text.setVisibility(0);
        }
        holder2.name.setText(this.userName);
        holder2.time.setText(TimeUtils.langDateRelative(this.time, context.getResources()));
        if (this.numComments > 1) {
            holder2.title.setText(context.getResources().getQuantityString(R.plurals.ncomments_last, this.numComments, Integer.valueOf(this.numComments)));
        } else {
            holder2.title.setText(R.string.comments_one_comment);
        }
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
            holder.photo.setImageResource(R.drawable.user_placeholder);
        }
    }

    private static class ViewHolder {
        FlowLayout attachments;
        TextView name;
        ImageView photo;
        TextView text;
        TextView time;
        TextView title;

        private ViewHolder() {
        }
    }
}
