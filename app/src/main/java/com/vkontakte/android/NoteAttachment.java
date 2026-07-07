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
public class NoteAttachment extends Attachment {
    public static final Parcelable.Creator<NoteAttachment> CREATOR = new Parcelable.Creator<NoteAttachment>() { // from class: com.vkontakte.android.NoteAttachment.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public NoteAttachment createFromParcel(Parcel in) {
            return new NoteAttachment(in.readString(), in.readInt(), in.readInt());
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public NoteAttachment[] newArray(int size) {
            return new NoteAttachment[size];
        }
    };
    int nid;
    int oid;
    String title;

    public NoteAttachment(String _title, int _oid, int _nid) {
        this.title = _title;
        this.oid = _oid;
        this.nid = _nid;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.title);
        dest.writeInt(this.oid);
        dest.writeInt(this.nid);
    }

    @Override // com.vkontakte.android.Attachment
    public View getFullView(Context context) {
        return getViewForList(context, null);
    }

    @Override // com.vkontakte.android.Attachment
    public View getViewForList(final Context context, View reuse) {
        View v = reuse == null ? Attachment.getReusableView(context, "common") : reuse;
        ((ImageView) v.findViewById(R.id.attach_icon)).setImageResource(R.drawable.ic_attach_note);
        ((TextView) v.findViewById(R.id.attach_title)).setText(this.title);
        ((TextView) v.findViewById(R.id.attach_subtitle)).setText(R.string.attach_note);
        v.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.NoteAttachment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v2) {
                Intent intent = new Intent(context, (Class<?>) WikiViewActivity.class);
                intent.putExtra("oid", NoteAttachment.this.oid);
                intent.putExtra("nid", NoteAttachment.this.nid);
                intent.putExtra("title", NoteAttachment.this.title);
                context.startActivity(intent);
            }
        });
        return v;
    }

    @Override // com.vkontakte.android.Attachment
    public FlowLayout.LayoutParams getViewLayoutParams() {
        FlowLayout.LayoutParams lp = new FlowLayout.LayoutParams();
        lp.width = -1;
        lp.height = Global.scale(54.0f);
        return lp;
    }

    @Override // com.vkontakte.android.Attachment
    public void serialize(DataOutputStream os) throws IOException {
        os.writeInt(7);
        os.writeUTF(this.title);
        os.writeInt(this.oid);
        os.writeInt(this.nid);
    }
}
