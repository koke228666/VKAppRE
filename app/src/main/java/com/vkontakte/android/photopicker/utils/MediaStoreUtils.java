package com.vkontakte.android.photopicker.utils;

import android.content.Context;
import android.database.Cursor;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import com.vkontakte.android.photopicker.R;
import com.vkontakte.android.photopicker.controller.MainController;
import com.vkontakte.android.photopicker.core.AppContext;
import com.vkontakte.android.photopicker.core.Logger;
import com.vkontakte.android.photopicker.events.NotificationCenter;
import com.vkontakte.android.photopicker.model.AlbumEntry;
import com.vkontakte.android.photopicker.model.ImageEntry;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/* JADX INFO: loaded from: classes.dex */
public class MediaStoreUtils {
    private static final String TAG = "MediaStoreUtils";
    private static final String[] PHOTOS_PROJECTION = {"_id", "bucket_id", "bucket_display_name", "_data", "datetaken", "orientation"};
    private static final AtomicBoolean loadingInProgress = new AtomicBoolean(false);

    /* JADX INFO: Access modifiers changed from: private */
    public static ArrayList<AlbumEntry> loadGalleryAlbumsAndPhotos() {
        Cursor cursor = MediaStore.Images.Media.query(AppContext.getAppContext().getContentResolver(), MediaStore.Images.Media.EXTERNAL_CONTENT_URI, PHOTOS_PROJECTION, "", null, "datetaken DESC");
        if (cursor == null) {
            return new ArrayList<>();
        }
        ArrayList<AlbumEntry> albumsList = new ArrayList<>();
        HashMap<Integer, AlbumEntry> albumsMap = new HashMap<>();
        String cameraFolder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM).getAbsolutePath() + "/Camera/";
        int imageIdColumn = cursor.getColumnIndex("_id");
        int bucketIdColumn = cursor.getColumnIndex("bucket_id");
        int bucketNameColumn = cursor.getColumnIndex("bucket_display_name");
        int dataColumn = cursor.getColumnIndex("_data");
        int dateColumn = cursor.getColumnIndex("datetaken");
        int orientationColumn = cursor.getColumnIndex("orientation");
        AlbumEntry cameraAlbum = null;
        while (cursor.moveToNext()) {
            try {
                int imageId = cursor.getInt(imageIdColumn);
                int bucketId = cursor.getInt(bucketIdColumn);
                String bucketName = cursor.getString(bucketNameColumn);
                String path = cursor.getString(dataColumn);
                long dateTaken = cursor.getLong(dateColumn);
                int orientation = cursor.getInt(orientationColumn);
                if (path != null && path.length() != 0) {
                    ImageEntry imageEntry = new ImageEntry(imageId, Uri.parse("file://" + path), orientation, dateTaken);
                    if (!albumsMap.containsKey(-1)) {
                        AlbumEntry albumEntry = new AlbumEntry(-1, AppContext.getAppContext().getString(R.string.all_photos), imageEntry);
                        albumsMap.put(-1, albumEntry);
                        albumsList.add(albumEntry);
                    }
                    if (!albumsMap.containsKey(Integer.valueOf(bucketId))) {
                        AlbumEntry albumEntry2 = new AlbumEntry(bucketId, bucketName, imageEntry);
                        albumsMap.put(Integer.valueOf(bucketId), albumEntry2);
                        albumsList.add(albumEntry2);
                        if (path.startsWith(cameraFolder)) {
                            albumEntry2.setCameraBucket(true);
                            cameraAlbum = albumEntry2;
                        }
                    }
                    albumsMap.get(Integer.valueOf(bucketId)).addImage(imageEntry);
                    albumsMap.get(-1).addImage(imageEntry);
                }
            } catch (Exception e) {
                Logger.e(TAG, "Error while converting Cursor to ArrayList", e);
            }
        }
        if (cameraAlbum != null && albumsList.size() > 1) {
            albumsList.remove(cameraAlbum);
            albumsList.add(1, cameraAlbum);
        }
        cursor.close();
        return albumsList;
    }

    public static void addPhotoToGallery(Context context, File f, MediaScannerConnection.OnScanCompletedListener listener) {
        MediaScannerConnection.scanFile(context, new String[]{f.getAbsolutePath()}, new String[]{"image/jpeg"}, listener);
    }

    public static synchronized void loadAlbums() {
        if (!loadingInProgress.get()) {
            loadingInProgress.set(true);
            new Thread(new Runnable() { // from class: com.vkontakte.android.photopicker.utils.MediaStoreUtils.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        ArrayList<AlbumEntry> albumEntries = MediaStoreUtils.loadGalleryAlbumsAndPhotos();
                        MainController.getInstance().getMediaStoreController().setAlbumEntries(albumEntries);
                    } catch (Exception e) {
                        MainController.getInstance().getMediaStoreController().setAlbumEntries(null);
                    }
                    NotificationCenter.getInstance().fireEvent(7);
                    MediaStoreUtils.loadingInProgress.set(false);
                }
            }).start();
        }
    }
}
