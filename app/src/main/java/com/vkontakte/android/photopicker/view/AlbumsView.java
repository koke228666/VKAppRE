package com.vkontakte.android.photopicker.view;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.vkontakte.android.photopicker.R;
import com.vkontakte.android.photopicker.core.Dp;

/* JADX INFO: loaded from: classes.dex */
public class AlbumsView extends FrameLayout {
    public AlbumsView(Context context) {
        super(context);
        init();
    }

    private void init() {
        View placeholderView = new View(getContext()) { // from class: com.vkontakte.android.photopicker.view.AlbumsView.1
            @Override // android.view.View
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int width = getDefaultSize(getSuggestedMinimumWidth(), widthMeasureSpec);
                setMeasuredDimension(width, width);
            }

            @Override // android.view.View
            protected void onSizeChanged(int w, int h, int oldw, int oldh) {
                super.onSizeChanged(w, w, oldw, oldh);
            }
        };
        placeholderView.setBackgroundColor(-6183509);
        addView(placeholderView);
        int padding = Dp.toPx(1);
        setPadding(padding, padding, padding, padding);
        LinearLayout ll = new LinearLayout(getContext());
        ll.setOrientation(1);
        ImageView albumIcon = new ImageView(getContext());
        albumIcon.setImageResource(R.drawable.ic_select_albums);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(-2, -2);
        iconLp.gravity = 1;
        iconLp.bottomMargin = Dp.toPx(10);
        ll.addView(albumIcon, iconLp);
        TextView albumText = new TextView(getContext());
        albumText.setText(R.string.albums);
        albumText.setTextSize(16.0f);
        albumText.setTextColor(-1);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(-2, -2);
        textLp.gravity = 1;
        ll.addView(albumText, textLp);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2);
        lp.gravity = 17;
        addView(ll, lp);
    }
}
