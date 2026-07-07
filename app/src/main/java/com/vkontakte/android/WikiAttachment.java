package com.vkontakte.android;

import android.content.Context;
import android.content.Intent;
import android.os.Parcel;
import android.os.Parcelable;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.vkontakte.android.ui.FlowLayout;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class WikiAttachment extends Attachment {
    public static final Parcelable.Creator<WikiAttachment> CREATOR = new Parcelable.Creator<WikiAttachment>() { // from class: com.vkontakte.android.WikiAttachment.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public WikiAttachment createFromParcel(Parcel in) {
            return new WikiAttachment(in.readString(), in.readString(), in.readInt(), in.readInt());
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public WikiAttachment[] newArray(int size) {
            return new WikiAttachment[size];
        }
    };
    int oid;
    int pid;
    String section;
    String title;

    public WikiAttachment(String title, String section, int oid, int pid) {
        this.title = title;
        this.section = section;
        this.oid = oid;
        this.pid = pid;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel p, int flags) {
        p.writeString(this.title);
        p.writeString(this.section);
        p.writeInt(this.oid);
        p.writeInt(this.pid);
    }

    @Override // com.vkontakte.android.Attachment
    public View getFullView(Context context) {
        return getViewForList(context, null);
    }

    @Override // com.vkontakte.android.Attachment
    public View getViewForList(Context context, View reuse) {
        View v = reuse == null ? Attachment.getReusableView(context, "common") : reuse;
        ((ImageView) v.findViewById(R.id.attach_icon)).setImageResource(R.drawable.ic_attach_link);
        ((TextView) v.findViewById(R.id.attach_title)).setText(this.title);
        ((TextView) v.findViewById(R.id.attach_subtitle)).setText(R.string.attach_wiki);
        v.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.WikiAttachment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v2) {
                Intent intent = new Intent(v2.getContext(), (Class<?>) WikiViewActivity.class);
                intent.putExtra("oid", WikiAttachment.this.oid);
                intent.putExtra("pid", WikiAttachment.this.pid);
                intent.putExtra("title", WikiAttachment.this.title);
                intent.putExtra("section", WikiAttachment.this.section);
                v2.getContext().startActivity(intent);
            }
        });
        return v;
    }

    @Override // com.vkontakte.android.Attachment
    public void serialize(DataOutputStream os) throws IOException {
        os.writeInt(11);
        os.writeUTF(this.title);
        os.writeUTF(this.section);
        os.writeInt(this.oid);
        os.writeInt(this.pid);
    }

    @Override // com.vkontakte.android.Attachment
    public FlowLayout.LayoutParams getViewLayoutParams() {
        FlowLayout.LayoutParams lp = new FlowLayout.LayoutParams();
        lp.width = -1;
        lp.height = Global.scale(54.0f);
        return lp;
    }
}
