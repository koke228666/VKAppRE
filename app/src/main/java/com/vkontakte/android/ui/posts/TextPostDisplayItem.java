package com.vkontakte.android.ui.posts;

import android.content.Context;
import android.graphics.Bitmap;
import android.preference.PreferenceManager;
import android.support.v4.view.ViewCompat;
import android.view.View;
import android.widget.TextView;
import com.facebook.AppEventsConstants;
import com.vkontakte.android.R;

/* JADX INFO: loaded from: classes.dex */
public class TextPostDisplayItem extends PostDisplayItem {
    public boolean clickableLinks;
    public boolean gray;
    public CharSequence text;

    public TextPostDisplayItem(int _postID, int _postOwnerID, CharSequence _text, boolean _gray, boolean _clickableLinks) {
        super(_postID, _postOwnerID);
        this.text = _text;
        this.gray = _gray;
        this.clickableLinks = _clickableLinks;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public int getType() {
        return 2;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public int getImageCount() {
        return 0;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public View getView(Context context, View reuse) {
        View view = reuse;
        if (reuse == null) {
            view = View.inflate(context, R.layout.news_item_text, null);
            ViewHolder holder = new ViewHolder();
            holder.text = (TextView) view.findViewById(R.id.post_view);
            int k = Integer.parseInt(PreferenceManager.getDefaultSharedPreferences(context).getString("fontSize", AppEventsConstants.EVENT_PARAM_VALUE_NO));
            holder.text.setTextSize(1, 16.0f + (k * 2.0f));
            if (this.clickableLinks) {
                holder.text.setTextIsSelectable(true);
            }
            view.setTag(holder);
        }
        ViewHolder holder2 = (ViewHolder) view.getTag();
        holder2.text.setText(this.text);
        if (this.gray) {
            holder2.text.setTextColor(1426063360);
        } else {
            holder2.text.setTextColor(ViewCompat.MEASURED_STATE_MASK);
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
        TextView text;

        private ViewHolder() {
        }
    }
}
