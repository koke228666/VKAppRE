package com.vkontakte.android.photopicker.utils;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.ExifInterface;
import android.provider.MediaStore;
import com.vkontakte.android.photopicker.core.AppContext;
import com.vkontakte.android.photopicker.core.Logger;
import com.vkontakte.android.photopicker.model.ImageEntry;
import java.io.File;
import java.io.FileNotFoundException;

/* JADX INFO: loaded from: classes.dex */
public class ImageLoader {
    private static final int MINI_THUMBNAIL_SIZE = 300;
    private static final String TAG = "DiskImageLoader";

    public static Bitmap getThumbnailImage(ImageEntry entry) {
        Bitmap thumb = getThumbnailImageFromMediaStore(entry);
        if (thumb != null) {
            return thumb;
        }
        try {
            Bitmap bitmap = BitmapUtils.decodeBitmapFromContentUri(AppContext.getAppContext().getContentResolver(), entry.getPath(), 150);
            return BitmapUtils.rotateBitmap(bitmap, entry.getExifRotation());
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static Bitmap getThumbnailImageFromMediaStore(ImageEntry entry) {
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = 2;
            Bitmap bitmap = MediaStore.Images.Thumbnails.getThumbnail(AppContext.getAppContext().getContentResolver(), entry.getId(), 1, opts);
            return BitmapUtils.rotateBitmap(bitmap, entry.getExifRotation());
        } catch (Exception e) {
            return null;
        }
    }

    public static Bitmap getDisplayImage(ImageEntry entry) {
        return getDisplayImage(entry, (int) ((Math.min(PhotoPickerUtils.getScreenWidth(), PhotoPickerUtils.getScreenHeight()) * 2.0f) / 3.0f));
    }

    public static Bitmap getDisplayImage(ImageEntry entry, int desiredDimension) {
        try {
            Bitmap bitmap = BitmapUtils.decodeBitmapFromContentUri(AppContext.getAppContext().getContentResolver(), entry.getPath(), desiredDimension);
            return BitmapUtils.rotateBitmap(bitmap, entry.getExifRotation());
        } catch (FileNotFoundException e) {
            Logger.d(TAG, "", e);
            return null;
        }
    }

    public static void setOrientationByPath(ImageEntry image, File file) {
        try {
            ExifInterface exif = new ExifInterface(file.getAbsolutePath());
            int orientation = exif.getAttributeInt("Orientation", 0);
            int rotation = 0;
            switch (orientation) {
                case 1:
                    rotation = 0;
                    break;
                case 3:
                    rotation = 180;
                    break;
                case 6:
                    rotation = 90;
                    break;
                case 8:
                    rotation = 270;
                    break;
            }
            image.setExifOrientation(rotation);
        } catch (Throwable throwable) {
            Logger.e(TAG, "Cannot read orientation from EXIF", throwable);
        }
    }
}
