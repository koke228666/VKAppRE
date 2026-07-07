package com.vkontakte.android.photopicker.model;

import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.Base64;
import com.vkontakte.android.photopicker.controller.ImageCache;
import com.vkontakte.android.photopicker.controller.MainController;
import com.vkontakte.android.photopicker.core.Logger;
import com.vkontakte.android.photopicker.imageeditor.ImageProcessor;
import com.vkontakte.android.photopicker.utils.ImageLoader;
import com.vkontakte.android.photopicker.utils.StreamUtils;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;

/* JADX INFO: loaded from: classes.dex */
public class ImageEntry implements Parcelable {
    private boolean corrupted;
    private long dateTaken;
    private int exifOrientation;
    private int id;
    private Uri path;
    private StyleEntry styleEntry;
    private static int tempId = -1;
    public static final Parcelable.Creator<ImageEntry> CREATOR = new Parcelable.Creator<ImageEntry>() { // from class: com.vkontakte.android.photopicker.model.ImageEntry.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ImageEntry createFromParcel(Parcel source) {
            return new ImageEntry(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ImageEntry[] newArray(int size) {
            return new ImageEntry[size];
        }
    };

    public static int getTempId() {
        int i = tempId;
        tempId = i - 1;
        return i;
    }

    public ImageEntry(String serializedEntry) {
        this.styleEntry = StyleEntry.getDefaultInstance();
        if (!serializedEntry.startsWith("impick://")) {
            throw new RuntimeException();
        }
        try {
            ByteArrayInputStream bais = new ByteArrayInputStream(Base64.decode(serializedEntry.substring(9), 0));
            this.id = StreamUtils.readInt(bais);
            this.path = Uri.parse(StreamUtils.readString(bais));
            this.exifOrientation = StreamUtils.readInt(bais);
            this.dateTaken = StreamUtils.readLong(bais);
            this.styleEntry.deserializeFromString(StreamUtils.readString(bais));
        } catch (Exception e) {
            Logger.e("ImageEntry", "", e);
        }
    }

    public ImageEntry(int id, Uri path, int exifOrientation, long dateTaken) {
        this.styleEntry = StyleEntry.getDefaultInstance();
        this.id = id;
        this.path = path;
        this.exifOrientation = exifOrientation;
        this.dateTaken = dateTaken;
    }

    public int getId() {
        return this.id;
    }

    public Uri getPath() {
        return this.path;
    }

    public int getExifRotation() {
        return this.exifOrientation;
    }

    public void setExifOrientation(int exifOrientation) {
        this.exifOrientation = exifOrientation;
    }

    public long getDateTaken() {
        return this.dateTaken;
    }

    public boolean isCorrupted() {
        return this.corrupted;
    }

    public void setCorrupted(boolean corrupted) {
        this.corrupted = corrupted;
    }

    public ImageCache.ImageCacheKey getDisplayImageKey() {
        return new ImageCache.ImageCacheKey(this, true);
    }

    public ImageCache.ImageCacheKey getThumbnailImageKey() {
        return new ImageCache.ImageCacheKey(this, false);
    }

    public StyleEntry getStyleEntry() {
        return this.styleEntry;
    }

    public String toString() {
        return "ImageEntry{id=" + this.id + ", path=" + this.path + ", exifOrientation=" + this.exifOrientation + ", dateTaken=" + this.dateTaken + ", corrupted=" + this.corrupted + ", styleEntry=" + this.styleEntry + '}';
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ImageEntry that = (ImageEntry) o;
        return this.id == that.id;
    }

    public String serializeToString() {
        if (!this.styleEntry.isDefaultInstance()) {
            try {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                StreamUtils.writeInt(baos, this.id);
                StreamUtils.writeString(baos, this.path.getScheme() + "://" + this.path.getEncodedPath());
                StreamUtils.writeInt(baos, this.exifOrientation);
                StreamUtils.writeLong(baos, this.dateTaken);
                StreamUtils.writeString(baos, this.styleEntry.serializeToString());
                return "impick://" + Base64.encodeToString(baos.toByteArray(), 0);
            } catch (Exception e) {
                return null;
            }
        }
        return this.path.getScheme() + "://" + this.path.getEncodedPath();
    }

    public int hashCode() {
        return this.id;
    }

    public Bitmap getThumbnail() {
        Bitmap bitmap;
        ImageCache.ImageCacheKey key = getThumbnailImageKey();
        Bitmap bitmap2 = MainController.getInstance().getImageCache().get(key);
        if (bitmap2 != null) {
            return bitmap2;
        }
        if (key.isStyled()) {
            bitmap = ImageProcessor.applyStyleSync(this, false);
        } else {
            bitmap = ImageLoader.getThumbnailImage(this);
        }
        MainController.getInstance().getImageCache().put(key, bitmap);
        return bitmap;
    }

    public Bitmap getStylizedBitmap(int desiredMinSize) {
        Bitmap stylizedBitmap = null;
        try {
            Bitmap originalBitmap = ImageLoader.getDisplayImage(this, desiredMinSize);
            if (this.styleEntry.isDefaultInstance()) {
                return originalBitmap;
            }
            if (originalBitmap != null) {
                try {
                    stylizedBitmap = ImageProcessor.applyStyleSync(this, originalBitmap);
                } catch (Throwable e) {
                    try {
                        originalBitmap.recycle();
                    } catch (Exception e2) {
                    }
                    Logger.d("ImagePicker", "", e);
                    return null;
                }
            }
            if (originalBitmap != null && stylizedBitmap != null && originalBitmap != stylizedBitmap) {
                try {
                    originalBitmap.recycle();
                } catch (Exception e3) {
                }
            }
            return stylizedBitmap;
        } catch (Throwable e4) {
            Logger.d("ImagePicker", "", e4);
            return null;
        }
    }

    public String getPathForStyledImage(String path, int size, int compression, String toPath) {
        try {
            File bmpFile = new File(Uri.parse(toPath).getPath());
            if (!bmpFile.exists()) {
                bmpFile.createNewFile();
            }
            Bitmap bmp = getStylizedBitmap(size);
            FileOutputStream stream = new FileOutputStream(toPath);
            bmp.compress(Bitmap.CompressFormat.JPEG, compression, stream);
            stream.flush();
            stream.close();
            bmp.recycle();
            return bmpFile.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.id);
        dest.writeParcelable(this.path, 0);
        dest.writeInt(this.exifOrientation);
        dest.writeLong(this.dateTaken);
        dest.writeParcelable(this.styleEntry, 0);
    }

    private ImageEntry(Parcel in) {
        this.styleEntry = StyleEntry.getDefaultInstance();
        this.id = in.readInt();
        this.path = (Uri) in.readParcelable(Uri.class.getClassLoader());
        this.exifOrientation = in.readInt();
        this.dateTaken = in.readLong();
        this.styleEntry = (StyleEntry) in.readParcelable(StyleEntry.class.getClassLoader());
    }
}
