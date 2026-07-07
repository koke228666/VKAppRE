package com.vkontakte.android.photopicker.utils;

import android.app.Activity;
import android.app.Fragment;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import com.vkontakte.android.photopicker.core.AppContext;
import com.vkontakte.android.photopicker.core.Logger;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/* JADX INFO: loaded from: classes.dex */
public class CameraUtils {
    private static final String DEVICE_CAMERA_FOLDER_NAME = "Camera";
    private static final String JPEG_FILE_PREFIX = "IMG_";
    private static final String JPEG_FILE_SUFFIX = ".jpg";
    public static final int PHOTO_TAKEN_RESULT = 100;
    private static final String TAG = "CameraUtils";
    private static final String VK_CAMERA_FOLDER_NAME = "VK Camera";
    private static boolean hasCamera;
    private static boolean hasCameraInitialized = false;
    private static File mCurrentFile;
    private static String mCurrentPath;
    private static String mCurrentTitle;
    private static File mStorageDir;

    private static String getTimestamp() {
        return new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
    }

    private static File getStorageDir() {
        if (mStorageDir == null) {
            mStorageDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM);
            if (mStorageDir != null) {
                mStorageDir = new File(mStorageDir.getAbsolutePath() + "/" + DEVICE_CAMERA_FOLDER_NAME);
            }
            if (mStorageDir != null && !mStorageDir.mkdirs() && !mStorageDir.exists()) {
                mStorageDir = null;
            }
        }
        return mStorageDir;
    }

    private static File getOutput() throws IOException {
        String path = getStorageDir() + "/" + JPEG_FILE_PREFIX + getTimestamp() + JPEG_FILE_SUFFIX;
        File file = new File(path);
        file.createNewFile();
        return file;
    }

    private static File prepareOutput() throws IOException {
        File file = getOutput();
        mCurrentPath = file.getAbsolutePath();
        mCurrentTitle = file.getName();
        return file;
    }

    private static File closeOutput() {
        mCurrentPath = null;
        return null;
    }

    public static void deleteImage() {
        if (mCurrentPath != null && mCurrentFile != null) {
            try {
                if (mCurrentFile.length() < 50) {
                    mCurrentFile.delete();
                }
            } catch (Throwable throwable) {
                Logger.e(TAG, "Cannot delete file " + mCurrentPath, throwable);
            }
        }
    }

    public static void addImageToGallery() {
        if (mCurrentPath != null && mCurrentTitle != null) {
            try {
                if (isExternalStorageMounted(false)) {
                    if (!isMediaScannerScanning()) {
                        try {
                            ContentValues values = new ContentValues();
                            ContentResolver resolver = AppContext.getAppContext().getContentResolver();
                            long time = System.currentTimeMillis();
                            values.put("_data", mCurrentPath);
                            values.put("title", mCurrentTitle);
                            values.put("_display_name", mCurrentTitle);
                            values.put("datetaken", Long.valueOf(time));
                            values.put("date_added", Long.valueOf(time));
                            values.put("date_modified", Long.valueOf(time));
                            values.put("mime_type", "image/jpeg");
                            Uri uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                            Logger.d(TAG, "So, added image to gallery? " + uri);
                        } catch (Throwable throwable) {
                            Logger.e(TAG, "Cannot insert image, choosing an easy way", throwable);
                            MediaScannerConnection.scanFile(AppContext.getAppContext(), new String[]{mCurrentPath}, new String[]{"image/jpeg"}, new MediaScannerConnection.OnScanCompletedListener() { // from class: com.vkontakte.android.photopicker.utils.CameraUtils.1
                                @Override // android.media.MediaScannerConnection.OnScanCompletedListener
                                public void onScanCompleted(String s, Uri uri2) {
                                }
                            });
                        }
                    } else {
                        Logger.e(TAG, "Media scanner is running, we hope that we don't need to call the scanner");
                    }
                } else {
                    Logger.e(TAG, "External storage is not mounted, so we are skipping mediascanner stuff");
                }
            } catch (Throwable t) {
                Logger.e(TAG, "Cannot add image to gallery", t);
            }
            closeOutput();
        }
    }

    public static File getCurrentPhotoFile() {
        return mCurrentFile;
    }

    public static String getCurrentPhotoPath() {
        return mCurrentPath;
    }

    public static void launchCamera(Fragment context) {
        if (getDeviceHasCamera() && "mounted".equals(Environment.getExternalStorageState()) && getStorageDir() != null) {
            context.startActivityForResult(prepareIntent(), 100);
        }
    }

    public static void launchCamera(Activity context) {
        if (getDeviceHasCamera() && "mounted".equals(Environment.getExternalStorageState()) && getStorageDir() != null) {
            context.startActivityForResult(prepareIntent(), 100);
        }
    }

    private static Intent prepareIntent() {
        Intent in = new Intent("android.media.action.IMAGE_CAPTURE");
        try {
            mCurrentFile = prepareOutput();
            in.putExtra("output", Uri.fromFile(mCurrentFile));
        } catch (Throwable t) {
            Logger.e(TAG, "Cannot start camera intent", t);
            mCurrentFile = closeOutput();
        }
        if (mCurrentFile == null || mCurrentPath == null) {
            return null;
        }
        return in;
    }

    public static boolean getDeviceHasCamera() {
        if (hasCameraInitialized) {
            return hasCamera;
        }
        PackageManager manager = AppContext.getAppContext().getPackageManager();
        hasCameraInitialized = true;
        hasCamera = manager.hasSystemFeature("android.hardware.camera");
        return hasCamera;
    }

    public static String getCameraDir() {
        return Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM).getAbsolutePath() + "/" + DEVICE_CAMERA_FOLDER_NAME;
    }

    public static String getVKCameraDir() {
        return Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM).getAbsolutePath() + "/" + VK_CAMERA_FOLDER_NAME;
    }

    public static boolean isExternalStorageMounted(boolean allowReadonly) {
        String state = Environment.getExternalStorageState();
        return "mounted".equals(state) || (allowReadonly && "mounted_ro".equals(state));
    }

    public static boolean isMediaScannerScanning() {
        boolean isRunning = false;
        Cursor cursor = AppContext.getAppContext().getContentResolver().query(MediaStore.getMediaScannerUri(), new String[]{"volume"}, null, null, null);
        if (cursor != null) {
            if (cursor.getColumnCount() == 1 && cursor.moveToFirst()) {
                String state = cursor.getString(0);
                isRunning = "external".equals(state);
            }
            cursor.close();
        }
        return isRunning;
    }
}
