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
import com.vkontakte.android.api.Document;
import com.vkontakte.android.ui.FlowLayout;
import com.vkontakte.android.ui.GifView;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class DocumentAttachment extends Attachment implements ImageAttachment {
    public static final Parcelable.Creator<DocumentAttachment> CREATOR = new Parcelable.Creator<DocumentAttachment>() { // from class: com.vkontakte.android.DocumentAttachment.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public DocumentAttachment createFromParcel(Parcel in) {
            return new DocumentAttachment(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public DocumentAttachment[] newArray(int size) {
            return new DocumentAttachment[size];
        }
    };
    public int did;
    public GifView gifView;
    public int oid;
    public int size;
    public String thumb;
    public String title;
    public String url;

    public DocumentAttachment(String _title, String _url, int _size, String _thumb, int _oid, int _did) {
        this.title = _title;
        this.url = _url;
        this.size = _size;
        this.thumb = _thumb;
        this.oid = _oid;
        this.did = _did;
    }

    public DocumentAttachment(Document doc) {
        this.title = doc.title;
        this.url = doc.url;
        this.size = doc.size;
        this.oid = doc.oid;
        this.did = doc.did;
        this.thumb = doc.thumb;
        if (!doc.title.toLowerCase().endsWith("." + doc.ext)) {
            this.title += "." + doc.ext;
        }
    }

    public DocumentAttachment(Parcel in) {
        this(in.readString(), in.readString(), in.readInt(), in.readString(), in.readInt(), in.readInt());
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.title);
        dest.writeString(this.url);
        dest.writeInt(this.size);
        dest.writeString(this.thumb);
        dest.writeInt(this.oid);
        dest.writeInt(this.did);
    }

    @Override // com.vkontakte.android.Attachment
    public View getFullView(Context context) {
        return getViewForList(context, null);
    }

    @Override // com.vkontakte.android.Attachment
    public View getViewForList(final Context context, View reuse) {
        if (this.thumb != null && this.thumb.length() > 0) {
            DocAttachView av = (DocAttachView) Attachment.getReusableView(context, "doc_thumb");
            av.setData(this.title, this.url, this.size, this.thumb);
            return av;
        }
        View v = reuse == null ? Attachment.getReusableView(context, "common") : reuse;
        ((ImageView) v.findViewById(R.id.attach_icon)).setImageResource(R.drawable.ic_attach_document);
        ((TextView) v.findViewById(R.id.attach_title)).setText(this.title);
        ((TextView) v.findViewById(R.id.attach_subtitle)).setText(context.getResources().getString(R.string.doc) + " " + Global.langFileSize(this.size, context.getResources()));
        if (this.url != null && this.url.length() > 0) {
            v.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.DocumentAttachment.2
                @Override // android.view.View.OnClickListener
                public void onClick(View v2) {
                    if (DocumentAttachment.this.url != null && DocumentAttachment.this.url.length() > 0) {
                        try {
                            context.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(DocumentAttachment.this.url)));
                        } catch (Exception e) {
                        }
                    }
                }
            });
        }
        return v;
    }

    @Override // com.vkontakte.android.Attachment
    public void serialize(DataOutputStream os) throws IOException {
        os.writeInt(9);
        os.writeUTF(this.title);
        os.writeUTF(this.url == null ? "" : this.url);
        os.writeInt(this.size);
        if (this.thumb != null) {
            os.writeUTF(this.thumb);
        } else {
            os.writeUTF("");
        }
        os.writeInt(this.oid);
        os.writeInt(this.did);
    }

    public String toString() {
        return "doc" + this.oid + "_" + this.did;
    }

    @Override // com.vkontakte.android.Attachment
    public FlowLayout.LayoutParams getViewLayoutParams() {
        FlowLayout.LayoutParams lp = new FlowLayout.LayoutParams();
        lp.width = -1;
        lp.height = Global.scale(54.0f);
        return lp;
    }

    @Override // com.vkontakte.android.ImageAttachment
    public String getImageURL() {
        return this.thumb;
    }

    @Override // com.vkontakte.android.ImageAttachment
    public void setImage(View view, Bitmap img, boolean fromCache) {
        if (this.thumb != null) {
            ((ImageView) view.findViewById(R.id.att_doc_thumb)).setImageBitmap(img);
        }
    }

    @Override // com.vkontakte.android.ImageAttachment
    public void clearImage(View view) {
        if (this.thumb != null && view.findViewById(R.id.att_doc_thumb) != null) {
            ((ImageView) view.findViewById(R.id.att_doc_thumb)).setImageBitmap(null);
        }
    }
}
