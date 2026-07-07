package com.vkontakte.android;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Parcel;
import android.os.Parcelable;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.vkontakte.android.ui.FlowLayout;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class RepostAttachment extends Attachment implements ImageAttachment {
    public static final Parcelable.Creator<RepostAttachment> CREATOR = new Parcelable.Creator<RepostAttachment>() { // from class: com.vkontakte.android.RepostAttachment.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public RepostAttachment createFromParcel(Parcel in) {
            return new RepostAttachment(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public RepostAttachment[] newArray(int size) {
            return new RepostAttachment[size];
        }
    };
    public String name;
    public int ownerID;
    public String photo;
    public int postID;
    public int time;
    public int type;

    public RepostAttachment(int _ownerID, int _postID, int _time, String _name, String _photo, int _type) {
        this.ownerID = _ownerID;
        this.time = _time;
        this.name = _name;
        this.photo = _photo;
        this.postID = _postID;
        this.type = _type;
    }

    public RepostAttachment(Parcel p) {
        this.ownerID = p.readInt();
        this.postID = p.readInt();
        this.time = p.readInt();
        this.type = p.readInt();
        this.name = p.readString();
        this.photo = p.readString();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel p, int arg1) {
        p.writeInt(this.ownerID);
        p.writeInt(this.postID);
        p.writeInt(this.time);
        p.writeInt(this.type);
        p.writeString(this.name);
        p.writeString(this.photo);
    }

    @Override // com.vkontakte.android.ImageAttachment
    public String getImageURL() {
        return this.photo;
    }

    @Override // com.vkontakte.android.ImageAttachment
    public void setImage(View view, Bitmap img, boolean fromCache) {
        ((ImageView) view.findViewById(R.id.wall_retweet_photo)).setImageBitmap(img);
    }

    @Override // com.vkontakte.android.ImageAttachment
    public void clearImage(View view) {
        ((ImageView) view.findViewById(R.id.wall_retweet_photo)).setImageResource(this.ownerID < 0 ? R.drawable.group_placeholder : R.drawable.user_placeholder);
    }

    @Override // com.vkontakte.android.Attachment
    public View getFullView(Context context) {
        return getViewForList(context, null);
    }

    @Override // com.vkontakte.android.Attachment
    public View getViewForList(Context context, View reuse) {
        View v = Attachment.getReusableView(context, "repost");
        ((TextView) v.findViewById(R.id.wall_retweet_name)).setText(this.name);
        ((TextView) v.findViewById(R.id.wall_retweet_time)).setText(TimeUtils.langDate(this.time) + (this.type == 0 ? "" : " " + context.getResources().getString(R.string.ntf_to_post)));
        clearImage(v);
        v.setBackgroundDrawable(null);
        v.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.RepostAttachment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v2) {
                Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://openvk.xyz/wall" + RepostAttachment.this.ownerID + "_" + RepostAttachment.this.postID));
                v2.getContext().startActivity(intent);
            }
        });
        v.setFocusable(false);
        v.setFocusableInTouchMode(false);
        return v;
    }

    @Override // com.vkontakte.android.Attachment
    public void serialize(DataOutputStream os) throws IOException {
        os.writeInt(17);
        os.writeInt(this.ownerID);
        os.writeInt(this.postID);
        os.writeInt(this.time);
        os.writeUTF(this.name);
        os.writeUTF(this.photo);
        os.writeInt(this.type);
    }

    @Override // com.vkontakte.android.Attachment
    public FlowLayout.LayoutParams getViewLayoutParams() {
        FlowLayout.LayoutParams lp = new FlowLayout.LayoutParams();
        lp.width = -1;
        lp.height = Global.scale(53.0f);
        return lp;
    }
}
