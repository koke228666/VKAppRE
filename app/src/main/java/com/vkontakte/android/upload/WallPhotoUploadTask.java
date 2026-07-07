package com.vkontakte.android.upload;

import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;
import com.vkontakte.android.Log;
import com.vkontakte.android.PhotoAttachment;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.photos.PhotosGetWallUploadServer;
import com.vkontakte.android.api.photos.PhotosSaveWallPhoto;

/* JADX INFO: loaded from: classes.dex */
public class WallPhotoUploadTask extends PhotoUploadTask<PhotoAttachment> implements Parcelable {
    public static final Parcelable.Creator<WallPhotoUploadTask> CREATOR = new Parcelable.Creator<WallPhotoUploadTask>() { // from class: com.vkontakte.android.upload.WallPhotoUploadTask.3
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public WallPhotoUploadTask createFromParcel(Parcel source) {
            return new WallPhotoUploadTask(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public WallPhotoUploadTask[] newArray(int size) {
            return new WallPhotoUploadTask[size];
        }
    };
    private int ownerID;
    private PhotoAttachment result;

    public WallPhotoUploadTask(Context context, String fileName, int oid) {
        super(context, fileName);
        this.ownerID = oid;
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask
    protected String getPostFieldName() {
        return "photo";
    }

    @Override // com.vkontakte.android.upload.UploadTask
    public void getServer() throws UploadException {
        APIRequest<String> callback = new PhotosGetWallUploadServer(this.ownerID).setCallback(new Callback<String>() { // from class: com.vkontakte.android.upload.WallPhotoUploadTask.1
            @Override // com.vkontakte.android.api.Callback
            public void success(String url) {
                WallPhotoUploadTask.this.server = url;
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
            String photo = this.uploadResponse.getString("photo");
            String hash = this.uploadResponse.getString("hash");
            APIRequest<PhotoAttachment> callback = new PhotosSaveWallPhoto(this.ownerID, server, photo, hash).setCallback(new SimpleCallback<PhotoAttachment>() { // from class: com.vkontakte.android.upload.WallPhotoUploadTask.2
                @Override // com.vkontakte.android.api.Callback
                public void success(PhotoAttachment photo2) {
                    WallPhotoUploadTask.this.result = photo2;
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
    public PhotoAttachment getResult() {
        return this.result;
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask, com.vkontakte.android.upload.UploadTask, android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask, com.vkontakte.android.upload.UploadTask, android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeInt(this.ownerID);
    }

    private WallPhotoUploadTask(Parcel in) {
        super(in);
        this.ownerID = in.readInt();
    }
}
