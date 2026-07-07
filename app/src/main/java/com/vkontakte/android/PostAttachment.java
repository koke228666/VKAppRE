package com.vkontakte.android;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.vkontakte.android.ui.FlowLayout;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class PostAttachment extends Attachment {
    public static final Parcelable.Creator<PostAttachment> CREATOR = new Parcelable.Creator<PostAttachment>() { // from class: com.vkontakte.android.PostAttachment.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PostAttachment createFromParcel(Parcel in) {
            NewsEntry post = (NewsEntry) in.readParcelable(ClassLoader.getSystemClassLoader());
            Log.i("vk", "read from parcel " + post);
            return new PostAttachment(post);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PostAttachment[] newArray(int size) {
            return new PostAttachment[size];
        }
    };
    public NewsEntry post;

    public PostAttachment(NewsEntry entry) {
        this.post = entry;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        Log.i("vk", "write to parcel " + this.post);
        dest.writeParcelable(this.post, 0);
    }

    @Override // com.vkontakte.android.Attachment
    public View getFullView(Context context) {
        return getViewForList(context, null);
    }

    @Override // com.vkontakte.android.Attachment
    public View getViewForList(Context context, View reuse) {
        View v = reuse == null ? Attachment.getReusableView(context, "common") : reuse;
        ((ImageView) v.findViewById(R.id.attach_icon)).setImageResource(R.drawable.ic_attach_post);
        ((TextView) v.findViewById(R.id.attach_title)).setText(VKApplication.context.getResources().getString(R.string.attach_wall_post));
        ((TextView) v.findViewById(R.id.attach_subtitle)).setText(((Object) this.post.displayablePreviewText) + "");
        v.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.PostAttachment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v2) {
                Bundle args = new Bundle();
                args.putParcelable("entry", PostAttachment.this.post);
                Navigate.to("PostViewFragment", args, (Activity) v2.getContext());
            }
        });
        return v;
    }

    @Override // com.vkontakte.android.Attachment
    public void serialize(DataOutputStream os) throws IOException {
        os.writeInt(12);
        try {
            this.post.writeToStream(os);
        } catch (Exception x) {
            Log.w("vk", x);
        }
    }

    public String toString() {
        return "wall" + this.post.ownerID + "_" + this.post.postID;
    }

    @Override // com.vkontakte.android.Attachment
    public FlowLayout.LayoutParams getViewLayoutParams() {
        FlowLayout.LayoutParams lp = new FlowLayout.LayoutParams();
        lp.width = -1;
        lp.height = Global.scale(54.0f);
        return lp;
    }
}
