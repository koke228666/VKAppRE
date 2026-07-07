package com.vkontakte.android;

import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.vkontakte.android.ui.FlowLayout;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class PollAttachment extends Attachment {
    public static final Parcelable.Creator<PollAttachment> CREATOR = new Parcelable.Creator<PollAttachment>() { // from class: com.vkontakte.android.PollAttachment.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PollAttachment createFromParcel(Parcel in) {
            return new PollAttachment(in.readString(), in.readInt(), in.readInt());
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PollAttachment[] newArray(int size) {
            return new PollAttachment[size];
        }
    };
    private PollAttachView fullView = null;
    public int oid;
    public int pid;
    public String question;

    public PollAttachment(String _question, int _oid, int _pid) {
        this.question = _question;
        this.oid = _oid;
        this.pid = _pid;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.question);
        dest.writeInt(this.oid);
        dest.writeInt(this.pid);
    }

    @Override // com.vkontakte.android.Attachment
    public View getFullView(Context context) {
        if (this.fullView != null) {
            return this.fullView;
        }
        PollAttachView pv = new PollAttachView(context, this.oid, this.pid);
        pv.loadData();
        this.fullView = pv;
        return pv;
    }

    @Override // com.vkontakte.android.Attachment
    public View getViewForList(Context context, View reuse) {
        View v = reuse == null ? Attachment.getReusableView(context, "common") : reuse;
        ((ImageView) v.findViewById(R.id.attach_icon)).setImageResource(R.drawable.ic_attach_poll);
        ((TextView) v.findViewById(R.id.attach_title)).setText(this.question);
        ((TextView) v.findViewById(R.id.attach_subtitle)).setText(R.string.attach_poll);
        v.setOnClickListener(null);
        v.setOnLongClickListener(null);
        v.setClickable(false);
        v.setLongClickable(false);
        v.setFocusable(false);
        v.setFocusableInTouchMode(false);
        return v;
    }

    @Override // com.vkontakte.android.Attachment
    public void serialize(DataOutputStream os) throws IOException {
        os.writeInt(4);
        os.writeUTF(this.question);
        os.writeInt(this.oid);
        os.writeInt(this.pid);
    }

    public String toString() {
        return "poll" + this.oid + "_" + this.pid;
    }

    @Override // com.vkontakte.android.Attachment
    public FlowLayout.LayoutParams getViewLayoutParams() {
        FlowLayout.LayoutParams lp = new FlowLayout.LayoutParams();
        lp.width = -1;
        lp.height = Global.scale(54.0f);
        return lp;
    }
}
