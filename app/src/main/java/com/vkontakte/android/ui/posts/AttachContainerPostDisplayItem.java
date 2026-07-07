package com.vkontakte.android.ui.posts;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Parcelable;
import android.view.View;
import android.widget.FrameLayout;
import com.vkontakte.android.Attachment;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImageAttachment;
import com.vkontakte.android.ui.FlowLayout;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class AttachContainerPostDisplayItem extends PostDisplayItem {
    public ArrayList<Attachment> atts;
    private boolean fromList;

    public AttachContainerPostDisplayItem(int _postID, int _postOwnerID, ArrayList<Attachment> _atts, boolean list) {
        super(_postID, _postOwnerID);
        this.atts = new ArrayList<>();
        this.atts.addAll(_atts);
        this.fromList = list;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public int getType() {
        return 9;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public int getImageCount() {
        int count = 0;
        for (Attachment att : this.atts) {
            if (att instanceof ImageAttachment) {
                count++;
            }
        }
        return count;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public View getView(Context context, View reuse) {
        View view = reuse;
        if (reuse == null) {
            view = new FrameLayout(context);
            FlowLayout fl = new FlowLayout(context);
            ((FrameLayout) view).addView(fl);
            ViewHolder holder = new ViewHolder();
            holder.flowLayout = fl;
            view.setTag(holder);
            fl.setPadding(Global.scale(5.0f), 0, Global.scale(5.0f), 0);
        }
        ViewHolder holder2 = (ViewHolder) view.getTag();
        for (int i = 0; i < holder2.flowLayout.getChildCount(); i++) {
            View att = holder2.flowLayout.getChildAt(i);
            if (att.getTag() != null && (att.getTag() instanceof String)) {
                Attachment.reuseView(att, att.getTag().toString());
            }
        }
        holder2.flowLayout.removeAllViews();
        for (Attachment att2 : this.atts) {
            if (this.fromList) {
                holder2.flowLayout.addView(att2.getViewForList(context, null));
            } else {
                holder2.flowLayout.addView(att2.getFullView(context));
            }
        }
        return view;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public String getImageURL(int image) {
        int i = 0;
        for (Parcelable parcelable : this.atts) {
            if (parcelable instanceof ImageAttachment) {
                if (i == image) {
                    return ((ImageAttachment) parcelable).getImageURL();
                }
                i++;
            }
        }
        return null;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public void setImage(int image, View view, Bitmap bmp, boolean fromCache) {
        ViewHolder holder = (ViewHolder) view.getTag();
        int i = 0;
        int j = 0;
        for (Attachment att : this.atts) {
            if (att instanceof ImageAttachment) {
                if (i == image) {
                    View av = holder.flowLayout.getChildAt(j);
                    if (bmp == null) {
                        ((ImageAttachment) this.atts.get(j)).clearImage(av);
                    } else {
                        ((ImageAttachment) this.atts.get(j)).setImage(av, bmp, fromCache);
                    }
                }
                i++;
            }
            j++;
        }
    }

    private static class ViewHolder {
        FlowLayout flowLayout;

        private ViewHolder() {
        }
    }
}
