package com.vkontakte.android;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.os.Parcel;
import android.os.Parcelable;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import com.vkontakte.android.api.VideoFile;
import com.vkontakte.android.ui.FlowLayout;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class VideoAttachment extends Attachment implements ThumbAttachment, ImageAttachment {
    public static final Parcelable.Creator<VideoAttachment> CREATOR = new Parcelable.Creator<VideoAttachment>() { // from class: com.vkontakte.android.VideoAttachment.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VideoAttachment createFromParcel(Parcel in) {
            int t = in.readInt();
            if (t == 0) {
                VideoAttachment va = new VideoAttachment(in.readString(), in.readString(), in.readInt(), in.readInt(), in.readInt(), in.readString());
                return va;
            }
            VideoAttachment va2 = new VideoAttachment(VideoFile.CREATOR.createFromParcel(in));
            return va2;
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VideoAttachment[] newArray(int size) {
            return new VideoAttachment[size];
        }
    };
    public String accessKey;
    public String bigImage;
    private transient boolean breakAfter;
    private transient int displayH;
    private transient int displayW;
    public int duration;
    private transient boolean floating;
    public String image;
    public int oid;
    private transient boolean paddingAfter;
    public String referer;
    public String title;
    public VideoFile vfile;
    public int vid;

    public VideoAttachment(String _title, String _image, int _oid, int _vid, int _duration) {
        this.title = _title;
        this.image = _image;
        this.oid = _oid;
        this.vid = _vid;
        this.duration = _duration;
    }

    public VideoAttachment(String _title, String _image, int _oid, int _vid, int _duration, String _akey) {
        this.title = _title;
        this.image = _image;
        this.oid = _oid;
        this.vid = _vid;
        this.duration = _duration;
        this.accessKey = _akey;
        if ("".equals(_akey)) {
            this.accessKey = null;
        }
    }

    public VideoAttachment(VideoFile vf) {
        this.title = vf.title;
        this.image = vf.urlBigThumb;
        this.oid = vf.oid;
        this.vid = vf.vid;
        this.duration = vf.duration;
        this.bigImage = vf.urlBigThumb;
        this.vfile = vf;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.vfile == null ? 0 : 1);
        if (this.vfile == null) {
            dest.writeString(this.title);
            dest.writeString(this.image);
            dest.writeString(this.bigImage);
            dest.writeInt(this.oid);
            dest.writeInt(this.vid);
            dest.writeInt(this.duration);
            dest.writeString(this.accessKey);
            return;
        }
        this.vfile.writeToParcel(dest, 0);
    }

    @Override // com.vkontakte.android.Attachment
    public View getFullView(Context context) {
        return getViewForList(context, null);
    }

    @Override // com.vkontakte.android.Attachment
    public View getViewForList(Context context, View reuse) {
        return getView(context, false);
    }

    public View getView(Context context, boolean big) {
        VideoAttachView vav;
        if (!big) {
            vav = (VideoAttachView) Attachment.getReusableView(context, "video");
        } else {
            vav = (VideoAttachView) View.inflate(context, R.layout.attach_video_big, null);
        }
        if (this.vfile == null) {
            vav.file = new VideoFile();
            vav.file.vid = this.vid;
            vav.file.oid = this.oid;
            vav.file.title = this.title;
            vav.file.duration = this.duration;
            vav.file.accessKey = this.accessKey;
        } else {
            vav.file = this.vfile;
        }
        Log.i("vk", "get view ref " + this.referer);
        vav.referer = this.referer;
        vav.findViewById(R.id.video_preview).setLayoutParams(new FrameLayout.LayoutParams(this.displayW, this.displayH));
        FlowLayout.LayoutParams lp = new FlowLayout.LayoutParams(Global.scale(2.0f), Global.scale(this.paddingAfter ? 10.0f : 2.0f));
        lp.breakAfter = this.breakAfter;
        lp.floating = this.floating;
        lp.width = this.displayW;
        lp.height = this.displayH;
        if (this.displayW < Global.scale(100.0f) || this.displayH < Global.scale(100.0f)) {
            vav.findViewById(R.id.video_play_icon).setVisibility(8);
        } else {
            vav.findViewById(R.id.video_play_icon).setVisibility(0);
        }
        if (this.displayW > Global.scale(250.0f)) {
            vav.findViewById(R.id.attach_title).setVisibility(0);
        } else {
            vav.findViewById(R.id.attach_title).setVisibility(4);
        }
        ((TextView) vav.findViewById(R.id.attach_title)).setText(this.title);
        if (this.duration < 3600) {
            ((TextView) vav.findViewById(R.id.attach_duration)).setText(String.format("%d:%02d", Integer.valueOf(this.duration / 60), Integer.valueOf(this.duration % 60)));
        } else {
            ((TextView) vav.findViewById(R.id.attach_duration)).setText(String.format("%d:%02d:%02d", Integer.valueOf(this.duration / 3600), Integer.valueOf((this.duration / 60) % 60), Integer.valueOf(this.duration % 60)));
        }
        vav.findViewById(R.id.attach_duration).setVisibility(this.duration > 0 ? 0 : 4);
        if (big) {
            TextView textView = (TextView) vav.findViewById(R.id.attach_views);
            Resources resources = context.getResources();
            int i = this.vfile != null ? this.vfile.views : 0;
            Object[] objArr = new Object[1];
            objArr[0] = Integer.valueOf(this.vfile != null ? this.vfile.views : 0);
            textView.setText(resources.getQuantityString(R.plurals.video_views, i, objArr));
        }
        ((ImageView) vav.findViewById(R.id.video_preview)).setImageBitmap(null);
        vav.setLayoutParams(lp);
        return vav;
    }

    @Override // com.vkontakte.android.ThumbAttachment
    public void setPaddingAfter(boolean p) {
        this.paddingAfter = p;
    }

    @Override // com.vkontakte.android.Attachment
    public void serialize(DataOutputStream os) throws IOException {
        os.writeInt(2);
        os.writeInt(this.vfile == null ? 0 : 1);
        if (this.vfile == null) {
            os.writeUTF(this.title);
            os.writeUTF(this.image);
            os.writeInt(this.oid);
            os.writeInt(this.vid);
            os.writeInt(this.duration);
            os.writeUTF(this.accessKey == null ? "" : this.accessKey);
        } else {
            this.vfile.writeToStream(os);
        }
        os.writeUTF(this.referer != null ? this.referer : "");
    }

    @Override // com.vkontakte.android.ThumbAttachment
    public float getRatio() {
        return 1.7777778f;
    }

    @Override // com.vkontakte.android.ThumbAttachment
    public void setViewSize(float width, float height, boolean breakAfter, boolean floating) {
        this.displayW = Math.round(width);
        this.displayH = Math.round(height);
        this.breakAfter = breakAfter;
        this.floating = floating;
    }

    @Override // com.vkontakte.android.ThumbAttachment
    public int getWidth() {
        return 6400;
    }

    @Override // com.vkontakte.android.ThumbAttachment
    public int getHeight() {
        return 3600;
    }

    @Override // com.vkontakte.android.ThumbAttachment
    public String getThumbURL() {
        return this.image;
    }

    @Override // com.vkontakte.android.ThumbAttachment
    public int getWidth(char size) {
        return 6400;
    }

    public String toString() {
        return "video" + this.oid + "_" + this.vid + (this.accessKey != null ? "_" + this.accessKey : "");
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

    @Override // com.vkontakte.android.ImageAttachment
    public String getImageURL() {
        return this.image;
    }

    @Override // com.vkontakte.android.ImageAttachment
    public void setImage(View view, Bitmap img, boolean fromCache) {
        ((VideoAttachView) view).setImageBitmap(img);
    }

    @Override // com.vkontakte.android.ImageAttachment
    public void clearImage(View view) {
        ((VideoAttachView) view).setImageBitmap(null);
    }
}
