package com.vkontakte.android.ui;

import android.content.Context;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Parcel;
import android.os.ParcelFileDescriptor;
import android.os.Parcelable;
import android.view.View;
import com.vkontakte.android.Attachment;
import com.vkontakte.android.Global;
import com.vkontakte.android.R;
import com.vkontakte.android.ThumbAttachment;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.photopicker.model.ImageEntry;
import com.vkontakte.android.ui.FlowLayout;
import com.vkontakte.android.upload.Upload;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class PendingPhotoAttachment extends Attachment implements ThumbAttachment, Parcelable {
    public static final Parcelable.Creator<PendingPhotoAttachment> CREATOR = new Parcelable.Creator<PendingPhotoAttachment>() { // from class: com.vkontakte.android.ui.PendingPhotoAttachment.2
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PendingPhotoAttachment createFromParcel(Parcel source) {
            return new PendingPhotoAttachment(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PendingPhotoAttachment[] newArray(int size) {
            return new PendingPhotoAttachment[size];
        }
    };
    private boolean breakAfter;
    private int displayH;
    private int displayW;
    public String fileUri;
    private boolean floating;
    public int h;
    public int id;
    private boolean paddingAfter;
    public int w;

    public PendingPhotoAttachment(String file) {
        this.fileUri = file;
        this.id = Upload.getNewID();
        fillSize();
    }

    public PendingPhotoAttachment(String file, int id) {
        this.fileUri = file;
        this.id = id;
        fillSize();
    }

    private void fillSize() {
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            Uri u = Uri.parse(this.fileUri);
            if ("impick".equals(u.getScheme())) {
                if (u.getQueryParameter("crop") != null) {
                    this.h = 500;
                    this.w = 500;
                    return;
                } else {
                    ImageEntry imageEntry = new ImageEntry(this.fileUri);
                    u = imageEntry.getPath();
                }
            }
            ParcelFileDescriptor fd = VKApplication.context.getContentResolver().openFileDescriptor(u, "r");
            BitmapFactory.decodeFileDescriptor(fd.getFileDescriptor(), null, opts);
            fd.close();
            this.w = opts.outWidth;
            this.h = opts.outHeight;
        } catch (Exception e) {
        }
    }

    @Override // com.vkontakte.android.Attachment
    public View getFullView(Context context) {
        View v = new View(context) { // from class: com.vkontakte.android.ui.PendingPhotoAttachment.1
            @Override // android.view.View
            public void onMeasure(int wms, int hms) {
                setMeasuredDimension(PendingPhotoAttachment.this.displayW, PendingPhotoAttachment.this.displayH);
            }
        };
        v.setBackgroundResource(R.drawable.photo_placeholder);
        FlowLayout.LayoutParams params = new FlowLayout.LayoutParams(Global.scale(2.0f), Global.scale(this.paddingAfter ? 10.0f : 2.0f));
        if (this.breakAfter || this.floating) {
            params.breakAfter = this.breakAfter;
            params.floating = this.floating;
        }
        v.setLayoutParams(params);
        return v;
    }

    @Override // com.vkontakte.android.Attachment
    public View getViewForList(Context context, View reuse) {
        return getFullView(context);
    }

    @Override // com.vkontakte.android.Attachment
    public void serialize(DataOutputStream os) throws IOException {
        os.writeInt(14);
        os.writeUTF(this.fileUri);
        os.writeInt(this.id);
    }

    @Override // com.vkontakte.android.ThumbAttachment
    public float getRatio() {
        return this.w / this.h;
    }

    @Override // com.vkontakte.android.ThumbAttachment
    public void setViewSize(float width, float height, boolean breakAfter, boolean floating) {
        this.displayW = (int) width;
        this.displayH = (int) height;
        this.breakAfter = breakAfter;
        this.floating = floating;
    }

    @Override // com.vkontakte.android.ThumbAttachment
    public void setPaddingAfter(boolean p) {
        this.paddingAfter = p;
    }

    @Override // com.vkontakte.android.ThumbAttachment
    public int getWidth() {
        return this.w;
    }

    @Override // com.vkontakte.android.ThumbAttachment
    public int getHeight() {
        return this.h;
    }

    @Override // com.vkontakte.android.ThumbAttachment
    public String getThumbURL() {
        return null;
    }

    @Override // com.vkontakte.android.ThumbAttachment
    public int getWidth(char size) {
        return this.w;
    }

    @Override // com.vkontakte.android.Attachment
    public FlowLayout.LayoutParams getViewLayoutParams() {
        FlowLayout.LayoutParams lp = new FlowLayout.LayoutParams(Global.scale(2.0f), Global.scale(this.paddingAfter ? 10.0f : 2.0f));
        if (this.breakAfter || this.floating) {
            lp.breakAfter = this.breakAfter;
            lp.floating = this.floating;
        }
        lp.width = this.displayW;
        lp.height = this.displayH;
        return lp;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.fileUri);
        dest.writeInt(this.id);
        dest.writeInt(this.w);
        dest.writeInt(this.h);
    }

    private PendingPhotoAttachment(Parcel in) {
        this.fileUri = in.readString();
        this.id = in.readInt();
        this.w = in.readInt();
        this.h = in.readInt();
    }
}
