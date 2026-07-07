package com.vkontakte.android.upload;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Environment;
import android.os.Parcel;
import android.os.Parcelable;
import android.preference.PreferenceManager;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImageCache;
import com.vkontakte.android.Log;
import com.vkontakte.android.photopicker.model.ImageEntry;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Arrays;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public abstract class PhotoUploadTask<S extends Parcelable> extends HTTPFileUploadTask<S> {
    public PhotoUploadTask(Context context, String fileName) {
        super(context, fileName);
    }

    protected PhotoUploadTask(Parcel in) {
        super(in);
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask
    protected String preProcessFile() {
        float sample;
        Bitmap bmp;
        String realName;
        String filePath;
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this.context);
        if (this.file.startsWith("impick://")) {
            if (PreferenceManager.getDefaultSharedPreferences(this.context).getBoolean("saveProcessedImage", false)) {
                filePath = new File(Environment.getExternalStorageDirectory(), "VK/" + (System.currentTimeMillis() / 100) + ".jpg").getAbsolutePath();
                File folder = new File(Environment.getExternalStorageDirectory(), "VK");
                if (!folder.exists()) {
                    folder.mkdir();
                }
            } else {
                filePath = new File(Environment.getExternalStorageDirectory(), ".vkontakte/temp_upload.jpg").getAbsolutePath();
                File folder2 = new File(Environment.getExternalStorageDirectory(), ".vkontakte");
                if (!folder2.exists()) {
                    folder2.mkdir();
                }
            }
            ImageEntry imageEntry = new ImageEntry(this.file);
            String result = imageEntry.getPathForStyledImage(this.file, Global.displayDensity >= 2.0f ? 2048 : 1024, 92, filePath);
            copyExifLocation(UploadUtils.getRealPathFromURI(Uri.parse(this.file).buildUpon().scheme("file").build()), result);
            MediaScannerConnection.scanFile(this.context, new String[]{filePath}, new String[]{"image/jpeg"}, null);
            return result;
        }
        if (!prefs.getBoolean("compressPhotos", true)) {
            return null;
        }
        String res = null;
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            AssetFileDescriptor f = this.context.getContentResolver().openAssetFileDescriptor(Uri.parse(this.file), "r");
            FileInputStream is = f.createInputStream();
            BitmapFactory.decodeStream(is, null, opts);
            is.getChannel().position(0L);
            Log.i("vk", "in img size " + opts.outWidth + "x" + opts.outHeight);
            if ((opts.outWidth > opts.outHeight && opts.outWidth > 1280) || (opts.outWidth <= opts.outHeight && opts.outHeight > 1024)) {
                if (opts.outWidth > opts.outHeight) {
                    sample = Math.max(opts.outWidth, opts.outHeight) / 1280.0f;
                } else {
                    sample = Math.max(opts.outWidth, opts.outHeight) / 1024.0f;
                }
                Log.d("vk", "sample size=" + sample);
                int i = opts.outWidth;
                int i2 = opts.outHeight;
                Log.d("vk", "new size=" + (opts.outWidth / sample) + "x" + (opts.outHeight / sample));
                opts.inJustDecodeBounds = false;
                opts.inSampleSize = (int) Math.floor(sample);
                try {
                    bmp = BitmapFactory.decodeStream(is, null, opts);
                } catch (OutOfMemoryError e) {
                    Log.w("vk", "fallback!");
                    ImageCache.clearTopLevel();
                    bmp = BitmapFactory.decodeStream(is, null, opts);
                }
                File vkDir = new File(Environment.getExternalStorageDirectory(), ".vkontakte");
                if (!vkDir.exists()) {
                    vkDir.mkdirs();
                }
                File outfile = new File(Environment.getExternalStorageDirectory(), ".vkontakte/temp_upload.jpg");
                int rotation = 0;
                if (this.file.startsWith("content:")) {
                    try {
                        String[] projection = {"orientation"};
                        Cursor c = this.context.getContentResolver().query(Uri.parse(this.file), projection, null, null, null);
                        if (c.moveToFirst()) {
                            rotation = c.getInt(0);
                        }
                        Log.i("vk", "img rotation is " + rotation);
                    } catch (Exception e2) {
                    }
                }
                if ((!this.file.startsWith("content:") || rotation == 0) && (realName = UploadUtils.getRealPathFromURI(Uri.parse(this.file))) != null) {
                    ExifInterface exif = new ExifInterface(realName);
                    int o = exif.getAttributeInt("Orientation", 0);
                    Log.i("vk", "Exif orientation " + o);
                    switch (o) {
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
                }
                if (rotation != 0) {
                    Matrix matrix = new Matrix();
                    matrix.preRotate(rotation);
                    try {
                        bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), matrix, false);
                    } catch (OutOfMemoryError e3) {
                        ImageCache.clearTopLevel();
                        bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), matrix, false);
                    }
                }
                FileOutputStream out = new FileOutputStream(outfile);
                bmp.compress(Bitmap.CompressFormat.JPEG, 90, out);
                Log.i("vk", "out img size = " + bmp.getWidth() + " x " + bmp.getHeight());
                out.close();
                String str = this.file;
                String path = UploadUtils.getRealPathFromURI(Uri.parse(this.file));
                copyExifLocation(path, outfile.getAbsolutePath());
                Log.d("vk", "file size = " + outfile.length());
                res = outfile.getAbsolutePath();
            }
            is.close();
            f.close();
        } catch (Throwable x) {
            Log.w("vk", x);
        }
        return res;
    }

    private void copyExifLocation(String from, String to) {
        try {
            ExifInterface srcExif = new ExifInterface(from);
            ExifInterface dstExif = new ExifInterface(to);
            List<String> attrs = Arrays.asList("GPSAltitude", "GPSAltitudeRef", "GPSLatitude", "GPSLatitudeRef", "GPSLongitude", "GPSLongitudeRef", "Make", "Model");
            for (String attr : attrs) {
                if (srcExif.getAttribute(attr) != null) {
                    dstExif.setAttribute(attr, srcExif.getAttribute(attr));
                }
            }
            dstExif.saveAttributes();
        } catch (Exception e) {
        }
    }
}
