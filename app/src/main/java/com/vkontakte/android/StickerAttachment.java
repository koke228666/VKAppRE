package com.vkontakte.android;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.Parcel;
import android.os.Parcelable;
import android.view.View;
import android.widget.ImageView;
import com.vkontakte.android.data.Stickers;
import com.vkontakte.android.ui.FlowLayout;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class StickerAttachment extends Attachment implements ImageAttachment {
    public static final Parcelable.Creator<StickerAttachment> CREATOR = new Parcelable.Creator<StickerAttachment>() { // from class: com.vkontakte.android.StickerAttachment.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public StickerAttachment createFromParcel(Parcel in) {
            return new StickerAttachment(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public StickerAttachment[] newArray(int size) {
            return new StickerAttachment[size];
        }
    };
    private Callback callback;
    public int height;
    public int id;
    public String[] images;
    public int packID;
    public int width;

    public interface Callback {
        boolean openStickerKeyboard(int i);
    }

    public StickerAttachment() {
    }

    public StickerAttachment(int _id, String[] _images, int _width, int _height, int pack) {
        this.id = _id;
        this.images = _images;
        this.width = _width;
        this.height = _height;
        this.packID = pack;
    }

    public StickerAttachment(Parcel in) {
        this.id = in.readInt();
        this.images = in.createStringArray();
        this.width = in.readInt();
        this.height = in.readInt();
        this.packID = in.readInt();
    }

    public void setCallback(Callback c) {
        this.callback = c;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel p, int arg1) {
        p.writeInt(this.id);
        p.writeStringArray(this.images);
        p.writeInt(this.width);
        p.writeInt(this.height);
        p.writeInt(this.packID);
    }

    @Override // com.vkontakte.android.Attachment
    public View getFullView(Context context) {
        ImageView iv = new ImageView(context) { // from class: com.vkontakte.android.StickerAttachment.2
            @Override // android.widget.ImageView, android.view.View
            public void onMeasure(int wms, int hms) {
                setMeasuredDimension(Global.scale(StickerAttachment.this.width) / 2, (Global.scale(StickerAttachment.this.height) / 2) + Global.scale(8.0f));
            }
        };
        iv.setScaleType(ImageView.ScaleType.FIT_START);
        iv.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.StickerAttachment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                int state = Stickers.getPackState(StickerAttachment.this.packID);
                if (state == 4 && StickerAttachment.this.callback != null) {
                    if (!StickerAttachment.this.callback.openStickerKeyboard(StickerAttachment.this.packID)) {
                        Stickers.showPackDetails(StickerAttachment.this.packID, (Activity) v.getContext());
                        return;
                    }
                    return;
                }
                Stickers.showPackDetails(StickerAttachment.this.packID, (Activity) v.getContext());
            }
        });
        return iv;
    }

    @Override // com.vkontakte.android.Attachment
    public FlowLayout.LayoutParams getViewLayoutParams() {
        FlowLayout.LayoutParams lp = new FlowLayout.LayoutParams();
        lp.width = Global.scale(this.width) / 2;
        lp.height = (Global.scale(this.height) / 2) + Global.scale(8.0f);
        return lp;
    }

    @Override // com.vkontakte.android.Attachment
    public View getViewForList(Context context, View reuse) {
        return getFullView(context);
    }

    @Override // com.vkontakte.android.Attachment
    public void serialize(DataOutputStream os) throws IOException {
        os.writeInt(16);
        os.writeInt(this.id);
        os.writeInt(this.images.length);
        for (String s : this.images) {
            os.writeUTF(s);
        }
        os.writeInt(this.width);
        os.writeInt(this.height);
        os.writeInt(this.packID);
    }

    @Override // com.vkontakte.android.ImageAttachment
    public String getImageURL() {
        int stickerSize = Global.displayDensity > 1.0f ? 2 : 1;
        return this.images[stickerSize];
    }

    public String getKeyboardImageURL(int width) {
        int size = 0;
        if (width > 64) {
            size = 1;
        }
        if (width > 128) {
            size = 2;
        }
        String url = this.images[size];
        if (url.startsWith("A")) {
            return url.split("\\|")[1];
        }
        return url;
    }

    @Override // com.vkontakte.android.ImageAttachment
    public void setImage(View view, Bitmap img, boolean fromCache) {
        ((ImageView) view).setImageBitmap(img);
    }

    @Override // com.vkontakte.android.ImageAttachment
    public void clearImage(View view) {
        ((ImageView) view).setImageResource(R.drawable.sticker_placeholder);
    }
}
