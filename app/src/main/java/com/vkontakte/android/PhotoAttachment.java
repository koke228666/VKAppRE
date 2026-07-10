package com.vkontakte.android;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.ActivityManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Parcel;
import android.os.Parcelable;
import android.support.v4.view.MotionEventCompat;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import com.vkontakte.android.Photo;
import com.vkontakte.android.ui.FlowLayout;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class PhotoAttachment extends Attachment implements ThumbAttachment, ImageAttachment {
    public static final Parcelable.Creator<PhotoAttachment> CREATOR = new Parcelable.Creator<PhotoAttachment>() { // from class: com.vkontakte.android.PhotoAttachment.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PhotoAttachment createFromParcel(Parcel in) {
            int nImgs = in.readInt();
            Image[] imgs = new Image[nImgs];
            for (int i = 0; i < nImgs; i++) {
                imgs[i] = new Image((char) in.readInt(), in.readString(), in.readInt(), in.readInt());
            }
            return new PhotoAttachment(imgs, in.readInt(), in.readInt(), in.readInt(), in.readString(), in.readInt(), in.readInt(), in.readString(), in.readInt(), in.readDouble(), in.readDouble());
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PhotoAttachment[] newArray(int size) {
            return new PhotoAttachment[size];
        }
    };
    public String accessKey;
    public int aid;
    public boolean breakAfter;
    public int date;
    public String descr;
    public int displayH;
    public int displayW;
    public boolean floating;
    public boolean hasSize;
    public HashMap<String, Image> images;
    public double lat;
    public double lon;
    public int oid;
    public boolean paddingAfter;
    public boolean photosMode;
    public int pid;
    public int postID;
    public float ratio;
    public String srcBig;
    public String srcThumb;
    public String thumbType;
    public int uid;
    boolean useSmall;

    public PhotoAttachment(Image[] _images, int _oid, int _pid, int _aid, String _descr, int _uid, int _date, String akey, int post, double lat, double lon) {
        this.images = new HashMap<>();
        this.thumbType = "m";
        this.lat = -9000.0d;
        this.lon = -9000.0d;
        this.useSmall = ((ActivityManager) VKApplication.context.getSystemService("activity")).getMemoryClass() < 20;
        for (Image img : _images) {
            if (img.url != null) {
                this.images.put(img.type + "", img);
            }
        }
        this.pid = _pid;
        this.oid = _oid;
        this.aid = _aid;
        this.descr = _descr;
        this.uid = _uid;
        this.date = _date;
        this.accessKey = akey;
        this.postID = post;
        Image im = this.images.get("x");
        if (im != null && im.width > 0 && im.height > 0) {
            this.ratio = im.width / im.height;
        } else {
            this.ratio = -1.0f;
        }
        if (this.images.containsKey("x")) {
            this.srcBig = this.images.get(((Global.displayDensity > 1.0f || Global.isTablet) && this.images.containsKey("y")) ? "y" : "x").url;
        } else {
            this.srcBig = "http://openvk.xyz/images/x_null.gif";
        }
        this.srcThumb = this.images.containsKey("m") ? this.images.get("m").url : "http://openvk.xyz/images/x_null.gif";
        this.lat = lat;
        this.lon = lon;
    }

    public PhotoAttachment(HashMap<String, Image> _images, int _oid, int _pid, int _aid, String _descr) {
        this.images = new HashMap<>();
        this.thumbType = "m";
        this.lat = -9000.0d;
        this.lon = -9000.0d;
        this.useSmall = ((ActivityManager) VKApplication.context.getSystemService("activity")).getMemoryClass() < 20;
        this.images.putAll(_images);
        this.pid = _pid;
        this.oid = _oid;
        this.aid = _aid;
        this.descr = _descr;
        Image im = this.images.get("x");
        if (im != null && im.width > 0 && im.height > 0) {
            this.ratio = im.width / im.height;
        } else {
            this.ratio = -1.0f;
        }
        if (this.images.containsKey("x")) {
            this.srcBig = this.images.get(((Global.displayDensity > 1.0f || Global.isTablet) && this.images.containsKey("y")) ? "y" : "x").url;
        }
        this.srcThumb = this.images.get("m") != null ? this.images.get("m").url : "";
    }

    public PhotoAttachment(Photo photo) {
        this.images = new HashMap<>();
        this.thumbType = "m";
        this.lat = -9000.0d;
        this.lon = -9000.0d;
        this.useSmall = ((ActivityManager) VKApplication.context.getSystemService("activity")).getMemoryClass() < 20;
        this.pid = photo.id;
        this.oid = photo.ownerID;
        this.aid = photo.albumID;
        this.uid = photo.userID;
        this.date = photo.date;
        this.descr = photo.descr;
        for (Photo.Image im : photo.sizes) {
            Image i = new Image();
            i.height = im.height;
            i.width = im.width;
            i.url = im.url;
            i.type = im.type;
            this.images.put(i.type + "", i);
        }
        Image im2 = this.images.get("x");
        if (im2 != null && im2.width > 0 && im2.height > 0) {
            this.ratio = im2.width / im2.height;
        } else {
            this.ratio = -1.0f;
        }
        this.accessKey = photo.accessKey;
        this.postID = photo.postID;
        this.lat = photo.lat;
        this.lon = photo.lon;
    }

    public PhotoAttachment(String thumb, String big, int _oid, int _pid, int _aid) {
        this(thumb, big, _oid, _pid, _aid, null);
    }

    public PhotoAttachment(String thumb, String big, int _oid, int _pid, int _aid, String _descr) {
        this(new Image[]{new Image('m', thumb, 0, 0), new Image('x', big, 0, 0)}, _oid, _pid, _aid, _descr, 0, 0, "", 0, -9000.0d, -9000.0d);
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int arg1) {
        Set<String> keys = this.images.keySet();
        parcel.writeInt(keys.size());
        for (String k : keys) {
            Image im = this.images.get(k);
            parcel.writeInt(k.charAt(0));
            parcel.writeString(im.url);
            parcel.writeInt(im.width);
            parcel.writeInt(im.height);
        }
        parcel.writeInt(this.oid);
        parcel.writeInt(this.pid);
        parcel.writeInt(this.aid);
        parcel.writeString(this.descr);
        parcel.writeInt(this.uid);
        parcel.writeInt(this.date);
        parcel.writeString(this.accessKey);
        parcel.writeInt(this.postID);
        parcel.writeDouble(this.lat);
        parcel.writeDouble(this.lon);
    }

    @Override // com.vkontakte.android.Attachment
    public View getFullView(Context context) {
        return getViewForList(context, null);
    }

    @Override // com.vkontakte.android.Attachment
    public View getViewForList(Context context, View reuse) {
        FixedSizeImageView iv = (FixedSizeImageView) Attachment.getReusableView(context, "photo");
        iv.setImageResource(R.drawable.photo_placeholder);
        iv.setId(1);
        iv.setScaleType(this.hasSize ? ImageView.ScaleType.CENTER_CROP : ImageView.ScaleType.FIT_CENTER);
        if (this.displayW == 0) {
            this.displayW = 135;
        }
        if (this.displayH == 0) {
            this.displayH = 100;
        }
        iv.setMinimumHeight(this.displayH);
        iv.setMaxHeight(this.displayH);
        iv.setMinimumWidth(this.displayW);
        iv.setMaxWidth(this.displayW);
        iv.displayW = this.displayW;
        iv.displayH = this.displayH;
        FlowLayout.LayoutParams params = new FlowLayout.LayoutParams(Global.scale(2.0f), Global.scale(this.paddingAfter ? 10.0f : 2.0f));
        if (this.breakAfter || this.floating) {
            params.breakAfter = this.breakAfter;
            params.floating = this.floating;
        }
        iv.setLayoutParams(params);
        return iv;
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

    @Override // com.vkontakte.android.Attachment
    public void serialize(DataOutputStream os) throws IOException {
        os.writeInt(1);
        Set<String> keys = this.images.keySet();
        os.writeInt(keys.size());
        for (String k : keys) {
            Image im = this.images.get(k);
            os.writeChar(k.charAt(0));
            os.writeUTF(im.url);
            os.writeInt(im.width);
            os.writeInt(im.height);
        }
        os.writeInt(this.oid);
        os.writeInt(this.pid);
        os.writeInt(this.aid);
        os.writeUTF(this.descr != null ? this.descr : "");
        os.writeInt(this.uid);
        os.writeInt(this.date);
        os.writeUTF(this.accessKey != null ? this.accessKey : "");
        os.writeInt(this.postID);
        os.writeDouble(this.lat);
        os.writeDouble(this.lon);
    }

    public static class FixedSizeImageView extends ImageView {
        private boolean animated;
        public int displayH;
        public int displayW;
        private int phAlpha;
        private Drawable placeholder;

        public FixedSizeImageView(Context context) {
            super(context);
            this.phAlpha = 0;
            this.animated = false;
            this.placeholder = new ColorDrawable(-855310);
        }

        @Override // android.widget.ImageView, android.view.View
        public void onMeasure(int w, int h) {
            setMeasuredDimension(this.displayW, this.displayH);
        }

        public void animateAlpha() {
            if (!this.animated && Build.VERSION.SDK_INT >= 11) {
                ValueAnimator anim = ObjectAnimator.ofInt(this, "drawableAlpha", MotionEventCompat.ACTION_MASK, 0);
                anim.setInterpolator(new DecelerateInterpolator(0.7f));
                anim.setDuration(400L);
                anim.start();
                this.animated = true;
            }
        }

        @Override // android.widget.ImageView
        public void setImageBitmap(Bitmap b) {
            super.setImageBitmap(b);
            if (b == null) {
                this.animated = false;
            }
        }

        public void dontAnimate() {
            this.animated = true;
        }

        public void setDrawableAlpha(int a) {
            this.phAlpha = a;
            invalidate();
        }

        @Override // android.widget.ImageView, android.view.View
        public void onDraw(Canvas c) {
            super.onDraw(c);
            if (this.phAlpha > 0) {
                this.placeholder.setAlpha(this.phAlpha);
                this.placeholder.setBounds(0, 0, getWidth(), getHeight());
                this.placeholder.draw(c);
                this.placeholder.setAlpha(MotionEventCompat.ACTION_MASK);
            }
        }
    }

    @Override // com.vkontakte.android.ThumbAttachment
    public float getRatio() {
        return this.ratio;
    }

    @Override // com.vkontakte.android.ThumbAttachment
    public int getWidth(char sz) {
        return this.images.get(sz + "").width;
    }

    public static class Image implements Serializable {
        public int height;
        public char type;
        public String url;
        public int width;

        public Image() {
        }

        public Image(char type, String url, int w, int h) {
            this.type = type;
            this.url = url;
            this.width = w;
            this.height = h;
        }
    }

    private String getThumbType(int width, int height, HashMap<String, Image> imgs) {
        int max_s = Math.max(width, height);
        if (max_s <= 75) {
            return "s";
        }
        if (max_s < 130) {
            return "m";
        }
        if (imgs.containsKey("o") && imgs.get("o").width >= width && imgs.get("o").height >= height) {
            return "o";
        }
        if (imgs.containsKey("p") && ((imgs.get("p").width >= width && imgs.get("p").height >= height) || this.useSmall)) {
            return "p";
        }
        if (imgs.containsKey("q") && imgs.get("q").width >= width && imgs.get("q").height >= height) {
            return "q";
        }
        if (imgs.containsKey("r") && imgs.get("r").width >= width && imgs.get("r").height >= height) {
            return "r";
        }
        return "x";
    }

    @Override // com.vkontakte.android.ThumbAttachment
    public void setViewSize(float width, float height, boolean breakAfter, boolean floating) {
        this.displayW = Math.round(width);
        this.displayH = Math.round(height);
        this.thumbType = getThumbType(this.displayW, this.displayH, this.images);
        this.breakAfter = breakAfter;
        this.floating = floating;
        this.hasSize = true;
    }

    @Override // com.vkontakte.android.ThumbAttachment
    public void setPaddingAfter(boolean p) {
        this.paddingAfter = p;
    }

    @Override // com.vkontakte.android.ThumbAttachment
    public int getWidth() {
        return this.displayW;
    }

    @Override // com.vkontakte.android.ThumbAttachment
    public int getHeight() {
        return this.displayH;
    }

    @Override // com.vkontakte.android.ThumbAttachment
    public String getThumbURL() {
        String str;
        try {
            if (!NetworkStateReceiver.isConnected()) {
                str = "A|" + this.images.get(this.thumbType).url + "|" + this.images.get(this.images.containsKey("p") ? "p" : "m").url;
            } else if (NetworkStateReceiver.isHighSpeed() || ImageCache.isInCache(this.images.get(this.thumbType).url)) {
                str = this.images.get(this.thumbType).url;
            } else if (this.images.containsKey("p")) {
                str = this.images.get("p").url;
            } else {
                str = this.images.get("m").url;
            }
            return str;
        } catch (Exception e) {
            return null;
        }
    }

    public String toString() {
        return "photo" + this.oid + "_" + this.pid + (this.accessKey != null ? "_" + this.accessKey : "");
    }

    @Override // com.vkontakte.android.ImageAttachment
    public String getImageURL() {
        return getThumbURL();
    }

    public void setImage(View view, Bitmap img, boolean fromCache) {
        if (view != null) {
            ((ImageView) view).setImageBitmap(img);
            if (!fromCache) {
                ((FixedSizeImageView) view).animateAlpha();
            } else {
                ((FixedSizeImageView) view).dontAnimate();
            }
        }
    }

    public void clearImage(View view) {
        ((ImageView) view).setImageDrawable(new ColorDrawable(this.photosMode ? -15592942 : -855310));
    }
}
