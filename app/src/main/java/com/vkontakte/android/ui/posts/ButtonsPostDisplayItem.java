package com.vkontakte.android.ui.posts;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.view.View;
import com.vkontakte.android.NewPostActivity;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.R;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.api.Group;
import com.vkontakte.android.data.Groups;
import com.vkontakte.android.data.Posts;

/* JADX INFO: loaded from: classes.dex */
public class ButtonsPostDisplayItem extends PostDisplayItem {
    private NewsEntry post;

    public ButtonsPostDisplayItem(NewsEntry e) {
        super(e.postID, e.ownerID);
        this.post = e;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public int getType() {
        return 10;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public int getImageCount() {
        return 0;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public View getView(final Context context, View reuse) {
        View v = reuse;
        if (v == null) {
            v = View.inflate(context, R.layout.card_buttons, null);
        }
        v.findViewById(R.id.friend_req_btn_add).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.ui.posts.ButtonsPostDisplayItem.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v2) {
                Group g = Groups.getById(-ButtonsPostDisplayItem.this.post.ownerID);
                Intent intent = new Intent(v2.getContext(), (Class<?>) NewPostActivity.class);
                intent.putExtra("edit", ButtonsPostDisplayItem.this.post);
                intent.putExtra("public", true);
                if (g != null) {
                    intent.putExtra("group_title", g.name);
                    intent.putExtra("group_photo", g.photo);
                }
                v2.getContext().startActivity(intent);
            }
        });
        v.findViewById(R.id.friend_req_btn_decline).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.ui.posts.ButtonsPostDisplayItem.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v2) {
                new VKAlertDialog.Builder(v2.getContext()).setTitle(R.string.confirm).setMessage(R.string.delete_confirm).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.ui.posts.ButtonsPostDisplayItem.2.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                        Posts.deletePost(ButtonsPostDisplayItem.this.post, (Activity) context);
                    }
                }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
            }
        });
        return v;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public String getImageURL(int image) {
        return null;
    }

    @Override // com.vkontakte.android.ui.posts.PostDisplayItem
    public void setImage(int image, View view, Bitmap bmp, boolean fromCache) {
    }
}
