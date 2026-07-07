package com.vkontakte.android;

import android.content.Context;
import android.content.Intent;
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
public class LinkAttachment extends Attachment {
    public static final Parcelable.Creator<LinkAttachment> CREATOR = new Parcelable.Creator<LinkAttachment>() { // from class: com.vkontakte.android.LinkAttachment.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public LinkAttachment createFromParcel(Parcel in) {
            return new LinkAttachment(in.readString(), in.readString(), in.readString());
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public LinkAttachment[] newArray(int size) {
            return new LinkAttachment[size];
        }
    };
    public String previewPage;
    public String title;
    public String url;

    public LinkAttachment(String _url, String _title, String preview) {
        this.url = _url;
        this.title = _title;
        this.previewPage = preview;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.url);
        dest.writeString(this.title);
        dest.writeString(this.previewPage);
    }

    @Override // com.vkontakte.android.Attachment
    public View getFullView(Context context) {
        return getViewForList(context, null);
    }

    @Override // com.vkontakte.android.Attachment
    public View getViewForList(final Context context, View reuse) {
        View v = reuse == null ? Attachment.getReusableView(context, "common") : reuse;
        ((ImageView) v.findViewById(R.id.attach_icon)).setImageResource(R.drawable.ic_attach_link);
        ((TextView) v.findViewById(R.id.attach_title)).setText(this.title.length() > 0 ? this.title : context.getResources().getString(R.string.attach_link));
        ((TextView) v.findViewById(R.id.attach_subtitle)).setText(this.url.replaceAll("http(s){0,1}://", ""));
        v.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.LinkAttachment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v2) {
                if (LinkAttachment.this.previewPage != null && LinkAttachment.this.previewPage.length() > 0) {
                    Intent intent = new Intent(v2.getContext(), (Class<?>) WikiViewActivity.class);
                    String[] sp = LinkAttachment.this.previewPage.split("_");
                    intent.putExtra("oid", Integer.parseInt(sp[0]));
                    intent.putExtra("pid", Integer.parseInt(sp[1]));
                    intent.putExtra("site", true);
                    context.startActivity(intent);
                    return;
                }
                context.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("vklink://view/?" + LinkAttachment.this.url)));
            }
        });
        v.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.vkontakte.android.LinkAttachment.3
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v2) {
                if (LinkAttachment.this.previewPage == null || LinkAttachment.this.previewPage.length() <= 0) {
                    return false;
                }
                context.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("vklink://view/?" + LinkAttachment.this.url)));
                return true;
            }
        });
        return v;
    }

    @Override // com.vkontakte.android.Attachment
    public void serialize(DataOutputStream os) throws IOException {
        os.writeInt(5);
        os.writeUTF(this.url);
        os.writeUTF(this.title);
        os.writeUTF(this.previewPage);
    }

    public String toString() {
        return (this.url.startsWith("http:") || this.url.startsWith("https:")) ? this.url : "http://" + this.url;
    }

    @Override // com.vkontakte.android.Attachment
    public FlowLayout.LayoutParams getViewLayoutParams() {
        FlowLayout.LayoutParams lp = new FlowLayout.LayoutParams();
        lp.width = -1;
        lp.height = Global.scale(54.0f);
        return lp;
    }
}
