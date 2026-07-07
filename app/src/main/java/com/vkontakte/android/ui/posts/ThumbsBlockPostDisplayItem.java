package com.vkontakte.android.ui.posts;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.support.v4.view.ViewCompat;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import com.vkontakte.android.AlbumAttachment;
import com.vkontakte.android.Attachment;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImageAttachment;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.Photo;
import com.vkontakte.android.PhotoAttachment;
import com.vkontakte.android.ThumbAttachment;
import com.vkontakte.android.VideoAttachment;
import com.vkontakte.android.ViewUtils;
import com.vkontakte.android.fragments.PhotoViewerFragment;
import com.vkontakte.android.ui.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class ThumbsBlockPostDisplayItem extends PostDisplayItem {
    public ArrayList<ThumbAttachment> atts;
    public boolean photosMode;
    public NewsEntry post;
    public String referer;
    public boolean useBigVideoView;

    public ThumbsBlockPostDisplayItem(NewsEntry _post, List<ThumbAttachment> _atts, boolean _photosMode, String _referer) {
        super(_post.postID, _post.ownerID);
        this.atts = new ArrayList<>();
        this.useBigVideoView = false;
        this.atts.addAll(_atts);
        this.photosMode = _photosMode;
        this.post = _post;
        this.referer = _referer;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public int getType() {
        return 5;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public int getImageCount() {
        return this.atts.size();
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public View getView(Context context, View reuse) {
        View av;
        View view = reuse;
        if (reuse == null) {
            FrameLayout frameLayout = new FrameLayout(context) { // from class: com.vkontakte.android.ui.posts.ThumbsBlockPostDisplayItem.1
                @Override // android.widget.FrameLayout, android.view.View
                public void onMeasure(int wms, int hms) {
                    super.onMeasure(wms, hms);
                    setMeasuredDimension(View.MeasureSpec.getSize(wms), getMeasuredHeight());
                }
            };
            FlowLayout f = new FlowLayout(context);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2, 17);
            lp.leftMargin = Global.scale(5.0f);
            lp.rightMargin = Global.scale(5.0f);
            f.setLayoutParams(lp);
            frameLayout.addView(f);
            ViewHolder holder = new ViewHolder();
            holder.flowLayout = f;
            frameLayout.setTag(holder);
            view = frameLayout;
        }
        ViewHolder holder2 = (ViewHolder) view.getTag();
        for (int i = 0; i < holder2.flowLayout.getChildCount(); i++) {
            View att = holder2.flowLayout.getChildAt(i);
            if (att.getTag() != null && (att.getTag() instanceof String)) {
                Attachment.reuseView(att, att.getTag().toString());
            }
        }
        final ArrayList<Photo> photos = new ArrayList<>();
        for (ThumbAttachment att2 : this.atts) {
            if ((att2 instanceof PhotoAttachment) && !(att2 instanceof AlbumAttachment)) {
                photos.add(new Photo((PhotoAttachment) att2));
            }
        }
        holder2.flowLayout.removeAllViews();
        int i2 = 0;
        for (Object obj : this.atts) {
            if ((obj instanceof VideoAttachment) && this.useBigVideoView) {
                av = ((VideoAttachment) obj).getView(context, true);
                av.setLayoutParams(new FlowLayout.LayoutParams());
                view.setBackgroundColor(ViewCompat.MEASURED_STATE_MASK);
            } else {
                av = ((Attachment) obj).getViewForList(context, null);
            }
            if ((obj instanceof PhotoAttachment) && !(obj instanceof AlbumAttachment)) {
                final int index = i2;
                final View container = holder2.flowLayout;
                if (this.post.type != 11) {
                    av.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.ui.posts.ThumbsBlockPostDisplayItem.2
                        @Override // android.view.View.OnClickListener
                        public void onClick(View v) {
                            ThumbsBlockPostDisplayItem.this.openPhotoList(index, v, photos, ThumbsBlockPostDisplayItem.this.post, (ViewGroup) container);
                        }
                    });
                } else {
                    av.setOnClickListener(null);
                    av.setClickable(false);
                }
            }
            if (obj instanceof VideoAttachment) {
                ((VideoAttachment) obj).referer = this.referer;
            }
            i2++;
            holder2.flowLayout.addView(av);
        }
        return view;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public String getImageURL(int image) {
        return ((ImageAttachment) this.atts.get(image)).getImageURL();
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public void setImage(int image, View view, Bitmap bmp, boolean fromCache) {
        ViewHolder holder = (ViewHolder) view.getTag();
        View av = holder.flowLayout.getChildAt(image);
        if (bmp == null) {
            ((ImageAttachment) this.atts.get(image)).clearImage(av);
        } else {
            ((ImageAttachment) this.atts.get(image)).setImage(av, bmp, fromCache);
        }
    }

    private static class ViewHolder {
        FlowLayout flowLayout;

        private ViewHolder() {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openPhotoList(int index, View view, ArrayList<Photo> photos, NewsEntry e, ViewGroup attachContainer) {
        for (int i = 0; i < Math.min(attachContainer.getChildCount(), photos.size()); i++) {
            View v = attachContainer.getChildAt(i);
            int[] pos = {0, 0};
            v.getLocationOnScreen(pos);
            photos.get(i).viewBounds = new Rect(pos[0], pos[1], pos[0] + v.getWidth(), pos[1] + v.getHeight());
            int top = ViewUtils.getViewOffset(v, (View) ((View) attachContainer.getParent()).getParent()).y;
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
            if (this.photosMode) {
                args.putInt("bg_color", -15066598);
            }
            Navigate.to("PhotoViewerFragment", args, (Activity) view.getContext(), true, -1, -1);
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
        if (this.photosMode) {
            args2.putInt("bg_color", -15066598);
        }
        Navigate.to("PhotoViewerFragment", args2, (Activity) view.getContext(), true, -1, -1);
    }
}
