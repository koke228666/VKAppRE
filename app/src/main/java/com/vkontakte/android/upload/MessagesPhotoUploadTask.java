package com.vkontakte.android.upload;

import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;
import com.vkontakte.android.Log;
import com.vkontakte.android.PhotoAttachment;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.photos.PhotosGetMessagesUploadServer;
import com.vkontakte.android.api.photos.PhotosSaveMessagesPhoto;

/* JADX INFO: loaded from: classes.dex */
public class MessagesPhotoUploadTask extends PhotoUploadTask<PhotoAttachment> {
    public static final Parcelable.Creator<MessagesPhotoUploadTask> CREATOR = new Parcelable.Creator<MessagesPhotoUploadTask>() { // from class: com.vkontakte.android.upload.MessagesPhotoUploadTask.3
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public MessagesPhotoUploadTask createFromParcel(Parcel source) {
            return new MessagesPhotoUploadTask(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public MessagesPhotoUploadTask[] newArray(int size) {
            return new MessagesPhotoUploadTask[size];
        }
    };
    private PhotoAttachment result;

    public MessagesPhotoUploadTask(Context context, String fileName) {
        super(context, fileName);
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask
    protected String getPostFieldName() {
        return "photo";
    }

    @Override // com.vkontakte.android.upload.UploadTask
    public void getServer() throws UploadException {
        APIRequest<String> callback = new PhotosGetMessagesUploadServer().setCallback(new Callback<String>() { // from class: com.vkontakte.android.upload.MessagesPhotoUploadTask.1
            @Override // com.vkontakte.android.api.Callback
            public void success(String url) {
                MessagesPhotoUploadTask.this.server = url;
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
            APIRequest<PhotoAttachment> callback = new PhotosSaveMessagesPhoto(server, photo, hash).setCallback(new SimpleCallback<PhotoAttachment>() { // from class: com.vkontakte.android.upload.MessagesPhotoUploadTask.2
                @Override // com.vkontakte.android.api.Callback
                public void success(PhotoAttachment photo2) {
                    MessagesPhotoUploadTask.this.result = photo2;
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
    }

    private MessagesPhotoUploadTask(Parcel in) {
        super(in);
    }
}
