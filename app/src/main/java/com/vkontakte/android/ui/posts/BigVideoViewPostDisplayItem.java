package com.vkontakte.android.ui.posts;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.View;
import com.vkontakte.android.VideoAttachment;

/* JADX INFO: loaded from: classes.dex */
public class BigVideoViewPostDisplayItem extends PostDisplayItem {
    public VideoAttachment video;

    public BigVideoViewPostDisplayItem(int _postID, int _postOwnerID, VideoAttachment _video) {
        super(_postID, _postOwnerID);
        this.video = _video;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public int getType() {
        return 11;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public int getImageCount() {
        return 1;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public View getView(Context context, View reuse) {
        return reuse != null ? reuse : this.video.getView(context, true);
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public String getImageURL(int image) {
        return this.video.getThumbURL();
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public void setImage(int image, View view, Bitmap bmp, boolean fromCache) {
        this.video.setImage(view, bmp, fromCache);
    }
}
