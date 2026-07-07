package com.vkontakte.android;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import android.view.View;
import android.widget.ImageView;
import com.vkontakte.android.StickerAttachment;
import com.vkontakte.android.data.Stickers;
import com.vkontakte.android.ui.FlowLayout;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class GiftAttachment extends Attachment implements ImageAttachment {
    public static final Parcelable.Creator<GiftAttachment> CREATOR = new Parcelable.Creator<GiftAttachment>() { // from class: com.vkontakte.android.GiftAttachment.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public GiftAttachment createFromParcel(Parcel in) {
            return new GiftAttachment(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public GiftAttachment[] newArray(int size) {
            return new GiftAttachment[size];
        }
    };
    private static final int SIZE = 300;
    private StickerAttachment.Callback callback;
    public int id;
    public String[] images;
    public int packID;

    public GiftAttachment() {
    }

    public GiftAttachment(int _id, String[] _images, int pack) {
        this.id = _id;
        this.images = _images;
        this.packID = pack;
    }

    public GiftAttachment(Parcel in) {
        this.id = in.readInt();
        this.images = in.createStringArray();
        this.packID = in.readInt();
    }

    public void setCallback(StickerAttachment.Callback c) {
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
        p.writeInt(this.packID);
    }

    @Override // com.vkontakte.android.Attachment
    public View getFullView(final Context context) {
        ImageView iv = new ImageView(context) { // from class: com.vkontakte.android.GiftAttachment.2
            @Override // android.widget.ImageView, android.view.View
            public void onMeasure(int wms, int hms) {
                setMeasuredDimension(Global.scale(300.0f) / 2, (Global.scale(300.0f) / 2) + Global.scale(8.0f));
            }
        };
        iv.setScaleType(ImageView.ScaleType.FIT_START);
        if (this.packID != 0) {
            iv.setOnClickListener(new AnonymousClass3());
        } else {
            iv.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.GiftAttachment.4
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    Navigate.to("ProfileGiftsFragment", new Bundle(), (Activity) context);
                }
            });
        }
        return iv;
    }

    /* JADX INFO: renamed from: com.vkontakte.android.GiftAttachment$3, reason: invalid class name */
    class AnonymousClass3 implements View.OnClickListener {
        AnonymousClass3() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(final View v) {
            int state = Stickers.getPackState(GiftAttachment.this.packID);
            if (state == 4 && GiftAttachment.this.callback != null) {
                if (!GiftAttachment.this.callback.openStickerKeyboard(GiftAttachment.this.packID)) {
                    Stickers.showPackDetails(GiftAttachment.this.packID, (Activity) v.getContext());
                }
            } else {
                if (state == 0) {
                    final ProgressDialog progress = new ProgressDialog(v.getContext());
                    progress.setMessage(v.getContext().getString(R.string.loading));
                    progress.show();
                    Stickers.updateInfo(new Runnable() { // from class: com.vkontakte.android.GiftAttachment.3.1
                        @Override // java.lang.Runnable
                        public void run() {
                            v.post(new Runnable() { // from class: com.vkontakte.android.GiftAttachment.3.1.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    progress.dismiss();
                                    Stickers.showPackDetails(GiftAttachment.this.packID, (Activity) v.getContext());
                                }
                            });
                        }
                    });
                    return;
                }
                Stickers.showPackDetails(GiftAttachment.this.packID, (Activity) v.getContext());
            }
        }
    }

    @Override // com.vkontakte.android.Attachment
    public FlowLayout.LayoutParams getViewLayoutParams() {
        FlowLayout.LayoutParams lp = new FlowLayout.LayoutParams();
        lp.width = Global.scale(300.0f) / 2;
        lp.height = (Global.scale(300.0f) / 2) + Global.scale(8.0f);
        return lp;
    }

    @Override // com.vkontakte.android.Attachment
    public View getViewForList(Context context, View reuse) {
        return getFullView(context);
    }

    @Override // com.vkontakte.android.Attachment
    public void serialize(DataOutputStream os) throws IOException {
        os.writeInt(19);
        os.writeInt(this.id);
        os.writeInt(this.images.length);
        for (String s : this.images) {
            os.writeUTF(s);
        }
        os.writeInt(this.packID);
    }

    @Override // com.vkontakte.android.ImageAttachment
    public String getImageURL() {
        int stickerSize = Global.displayDensity > 1.0f ? 2 : 1;
        return this.images[stickerSize];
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
