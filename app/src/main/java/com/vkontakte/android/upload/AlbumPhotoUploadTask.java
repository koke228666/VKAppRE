package com.vkontakte.android.upload;

import android.content.Context;
import android.content.Intent;
import android.os.Parcel;
import android.os.Parcelable;
import com.facebook.android.Facebook;
import com.vkontakte.android.Log;
import com.vkontakte.android.Photo;
import com.vkontakte.android.R;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.photos.PhotosGetUploadServer;
import com.vkontakte.android.api.photos.PhotosSave;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class AlbumPhotoUploadTask extends PhotoUploadTask<Photo> implements Parcelable {
    public static final Parcelable.Creator<AlbumPhotoUploadTask> CREATOR = new Parcelable.Creator<AlbumPhotoUploadTask>() { // from class: com.vkontakte.android.upload.AlbumPhotoUploadTask.3
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public AlbumPhotoUploadTask createFromParcel(Parcel source) {
            return new AlbumPhotoUploadTask(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public AlbumPhotoUploadTask[] newArray(int size) {
            return new AlbumPhotoUploadTask[size];
        }
    };
    private int albumID;
    private String description;
    private int ownerID;
    private Photo result;
    private boolean showNotification;

    public AlbumPhotoUploadTask(Context context, String fileName, int aid, int oid, String descr) {
        this(context, fileName, aid, oid, descr, true);
    }

    public AlbumPhotoUploadTask(Context context, String fileName, int aid, int oid, String descr, boolean notify) {
        super(context, fileName);
        this.showNotification = true;
        this.albumID = aid;
        this.ownerID = oid;
        this.description = descr;
        this.showNotification = notify;
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask
    protected String getPostFieldName() {
        return "file1";
    }

    @Override // com.vkontakte.android.upload.UploadTask
    public void getServer() throws UploadException {
        APIRequest<String> callback = new PhotosGetUploadServer(this.albumID, this.ownerID).setCallback(new Callback<String>() { // from class: com.vkontakte.android.upload.AlbumPhotoUploadTask.1
            @Override // com.vkontakte.android.api.Callback
            public void success(String url) {
                AlbumPhotoUploadTask.this.server = url;
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                Log.e("vk", "Error getting upload server " + error);
            }
        });
        this.currentApiRequest = callback;
        boolean result = callback.execSync();
        this.currentApiRequest = null;
        if (!result) {
            throw new UploadException("can't get upload server");
        }
    }

    @Override // com.vkontakte.android.upload.UploadTask
    public void save() throws UploadException {
        try {
            String server = this.uploadResponse.getString("server");
            String photosList = this.uploadResponse.getString("photos_list");
            String hash = this.uploadResponse.getString("hash");
            APIRequest<List<Photo>> callback = new PhotosSave(this.albumID, this.ownerID, server, photosList, hash, this.description).setCallback(new SimpleCallback<List<Photo>>() { // from class: com.vkontakte.android.upload.AlbumPhotoUploadTask.2
                @Override // com.vkontakte.android.api.Callback
                public void success(List<Photo> photos) {
                    if (photos.size() > 0) {
                        AlbumPhotoUploadTask.this.result = photos.get(0);
                    }
                }
            });
            this.currentApiRequest = callback;
            boolean res = callback.execSync();
            this.currentApiRequest = null;
            if (!res) {
                throw new UploadException("can't save photo");
            }
            if (this.result == null) {
                throw new UploadException("didn't get photo object");
            }
        } catch (Exception x) {
            throw new UploadException("can't parse upload response", x);
        }
    }

    @Override // com.vkontakte.android.upload.UploadTask
    public void afterUpload() throws UploadException {
        Intent intent = new Intent(Upload.ACTION_PHOTO_ADDED);
        intent.putExtra("photo", this.result);
        intent.putExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, this.result.albumID);
        this.context.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
    }

    @Override // com.vkontakte.android.upload.UploadTask
    protected CharSequence getNotificationTitle() {
        return this.context.getString(R.string.uploading_photo);
    }

    @Override // com.vkontakte.android.upload.UploadTask
    protected boolean needShowNotifications() {
        return this.showNotification;
    }

    @Override // com.vkontakte.android.upload.UploadTask
    public Photo getResult() {
        return this.result;
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask, com.vkontakte.android.upload.UploadTask, android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask, com.vkontakte.android.upload.UploadTask, android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeInt(this.albumID);
        dest.writeInt(this.ownerID);
        dest.writeString(this.description);
        dest.writeInt(this.showNotification ? 1 : 0);
    }

    private AlbumPhotoUploadTask(Parcel in) {
        super(in);
        this.showNotification = true;
        this.albumID = in.readInt();
        this.ownerID = in.readInt();
        this.description = in.readString();
        this.showNotification = in.readInt() == 1;
    }
}
