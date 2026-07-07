package com.vkontakte.android.ui.posts;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ImageSpan;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.vkontakte.android.AdAttachment;
import com.vkontakte.android.Attachment;
import com.vkontakte.android.LinkSpan;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.R;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.data.Analytics;

/* JADX INFO: loaded from: classes.dex */
public class HeaderPostDisplayItem extends PostDisplayItem {
    public boolean fromList;
    public View.OnClickListener menuClickListener;
    private View.OnClickListener photoOnClick;
    public boolean photosMode;
    public NewsEntry post;
    public boolean showMenu;

    public HeaderPostDisplayItem(NewsEntry _post, boolean _photosMode, boolean _list) {
        super(_post.postID, _post.ownerID);
        this.showMenu = true;
        this.photosMode = _photosMode;
        this.post = _post;
        this.fromList = _list;
        this.photoOnClick = new View.OnClickListener() { // from class: com.vkontakte.android.ui.posts.HeaderPostDisplayItem.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Bundle args = new Bundle();
                args.putInt("id", HeaderPostDisplayItem.this.post.userID);
                Navigate.to("ProfileFragment", args, (Activity) v.getContext());
            }
        };
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public int getType() {
        return 0;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public int getImageCount() {
        return 1;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public View getView(Context context, View reuse) {
        CharSequence infoHtml;
        View view = reuse;
        if (reuse == null) {
            view = View.inflate(context, R.layout.news_item_header, null);
            ViewHolder holder = new ViewHolder();
            holder.name = (TextView) view.findViewById(R.id.poster_name_view);
            holder.time = (TextView) view.findViewById(R.id.post_info_view);
            holder.photo = (ImageView) view.findViewById(R.id.user_photo);
            holder.menuBtn = view.findViewById(R.id.post_options_btn);
            holder.profileBtn = holder.photo;
            view.setTag(holder);
        }
        CharSequence name = this.post.userName;
        if (this.photosMode) {
            infoHtml = this.post.type == 7 ? context.getResources().getQuantityString(this.post.f ? R.plurals.photos_tagged_short_f : R.plurals.photos_tagged_short_m, this.post.postID, Integer.valueOf(this.post.postID)) + ", " + TimeUtils.langDateRelative(this.post.time, context.getResources()) : context.getResources().getQuantityString(R.plurals.photos, this.post.postID, Integer.valueOf(this.post.postID)) + ", " + TimeUtils.langDateRelative(this.post.time, context.getResources());
        } else if (this.post.type == 11) {
            infoHtml = this.post.retweetUserName;
        } else if (this.fromList) {
            infoHtml = TimeUtils.langDateRelative(this.post.time, context.getResources());
        } else {
            infoHtml = TimeUtils.langDate(this.post.time);
        }
        if (this.post.type == 5) {
            infoHtml = ((Object) infoHtml) + " " + context.getResources().getString(R.string.ntf_to_post);
        }
        if (this.post.flag(512) || this.post.flag(1024)) {
            SpannableStringBuilder bldr = new SpannableStringBuilder(((Object) name) + "");
            Spannable sp = Spannable.Factory.getInstance().newSpannable("F");
            Drawable d = context.getResources().getDrawable(this.post.flag(512) ? R.drawable.ic_post_friendsonly : R.drawable.ic_post_pinned);
            d.setBounds(0, 0, d.getIntrinsicWidth(), d.getIntrinsicHeight());
            sp.setSpan(new ImageSpan(d, 1), 0, 1, 0);
            bldr.append(" ");
            bldr.append((CharSequence) sp);
            name = bldr;
        }
        ViewHolder holder2 = (ViewHolder) view.getTag();
        if (this.post.platform == 8) {
            SpannableStringBuilder bldr2 = new SpannableStringBuilder(infoHtml);
            bldr2.append(" ");
            LinkSpan link = new LinkSpan(this.post.extra.getString("post_source_url"));
            link.setColor(holder2.time.getCurrentTextColor());
            Spannable sp2 = Spannable.Factory.getInstance().newSpannable(context.getString(R.string.via_instagram));
            sp2.setSpan(link, 0, sp2.length(), 0);
            bldr2.append((CharSequence) sp2);
            infoHtml = bldr2;
        } else if (this.post.platform != 0 && !this.post.flag(32)) {
            SpannableStringBuilder bldr3 = new SpannableStringBuilder(infoHtml);
            Spannable sp3 = Spannable.Factory.getInstance().newSpannable("F");
            Drawable d2 = context.getResources().getDrawable(this.post.getPlatformIconResource());
            d2.setBounds(0, 0, d2.getIntrinsicWidth(), d2.getIntrinsicHeight());
            sp3.setSpan(new ImageSpan(d2, 1), 0, 1, 0);
            bldr3.append(" ");
            bldr3.append((CharSequence) sp3);
            infoHtml = bldr3;
        }
        holder2.name.setText(name);
        holder2.time.setText(infoHtml);
        if (holder2.menuBtn != null) {
            holder2.menuBtn.setOnClickListener(this.menuClickListener);
            holder2.menuBtn.setVisibility(this.showMenu ? 0 : 4);
            holder2.menuBtn.setTag(this.post);
        }
        if (this.menuClickListener != null) {
            holder2.profileBtn.setOnClickListener(this.photoOnClick);
        }
        holder2.profileBtn.setClickable(this.post.ownerID != 0 && this.fromList);
        holder2.photo.setClickable(this.post.type != 11);
        if (this.post.type == 0) {
            Analytics.track("view_post").collapse().unique().addParam("post_ids", this.post.ownerID + "_" + this.post.postID).addParam("repost_ids", this.post.flag(32) ? this.post.retweetUID + "_" + this.post.retweetOrigId : null).commit();
        }
        if (this.post.type == 11) {
            for (Attachment att : this.post.attachments) {
                if (att instanceof AdAttachment) {
                    Analytics.track("ads/impression").collapse().unique().addParam("ad_data_impression", ((AdAttachment) att).dataImpression).commit();
                    Analytics.viewedAds.add(this.post.ownerID + "_" + this.post.postID);
                    for (String url : ((AdAttachment) att).statImpressionURLs) {
                        Analytics.trackExternal(url);
                    }
                }
            }
        }
        return view;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public String getImageURL(int image) {
        return this.post.userPhotoURL;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public void setImage(int image, View view, Bitmap bmp, boolean fromCache) {
        ViewHolder holder = (ViewHolder) view.getTag();
        if (bmp != null) {
            holder.photo.setImageBitmap(bmp);
        } else {
            holder.photo.setImageResource(this.post.userID > 0 ? R.drawable.user_placeholder : R.drawable.group_placeholder);
        }
    }

    private static class ViewHolder {
        View menuBtn;
        TextView name;
        ImageView photo;
        View profileBtn;
        TextView time;

        private ViewHolder() {
        }
    }
}
