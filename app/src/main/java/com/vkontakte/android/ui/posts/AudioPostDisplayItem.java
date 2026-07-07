package com.vkontakte.android.ui.posts;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.View;
import android.widget.FrameLayout;
import com.vkontakte.android.AudioAttachView;
import com.vkontakte.android.AudioAttachment;
import com.vkontakte.android.Global;

/* JADX INFO: loaded from: classes.dex */
public class AudioPostDisplayItem extends PostDisplayItem {
    public AudioAttachment att;

    public AudioPostDisplayItem(int _postID, int _postOwnerID, AudioAttachment _att) {
        super(_postID, _postOwnerID);
        this.att = _att;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public int getType() {
        return 6;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public int getImageCount() {
        return 0;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public View getView(Context context, View reuse) {
        View view = reuse;
        View attachView = null;
        if (reuse == null) {
            view = new FrameLayout(context);
        } else {
            attachView = ((FrameLayout) view).getChildAt(0);
        }
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, -2, 17);
        lp.leftMargin = Global.scale(5.0f);
        lp.rightMargin = Global.scale(5.0f);
        View av = this.att.getViewForList(context, attachView);
        ((AudioAttachView) av).playlist = this.att.playlist;
        ((AudioAttachView) av).playlistPos = this.att.playlistPos;
        ((AudioAttachView) av).referer = this.att.referer;
        if (attachView == null) {
            av.setLayoutParams(lp);
            ((FrameLayout) view).addView(av);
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
}
