package com.vkontakte.android.upload;

import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;
import com.vkontakte.android.Log;
import com.vkontakte.android.R;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.VideoFile;
import com.vkontakte.android.api.video.VideoGetById;
import com.vkontakte.android.api.video.VideoSave;

/* JADX INFO: loaded from: classes.dex */
public class VideoUploadTask extends HTTPFileUploadTask<VideoFile> implements Parcelable {
    public static final Parcelable.Creator<VideoUploadTask> CREATOR = new Parcelable.Creator<VideoUploadTask>() { // from class: com.vkontakte.android.upload.VideoUploadTask.3
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VideoUploadTask createFromParcel(Parcel source) {
            return new VideoUploadTask(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VideoUploadTask[] newArray(int size) {
            return new VideoUploadTask[size];
        }
    };
    private String descr;
    private boolean isPrivate;
    private String name;
    private int ownerID;
    private VideoFile result;
    private boolean showNotification;
    private int videoID;

    public VideoUploadTask(Context context, String fileName, String name, String description, boolean priv, int ownerID, boolean notify) {
        super(context, fileName);
        this.name = name;
        this.descr = description;
        this.isPrivate = priv;
        this.ownerID = ownerID;
        this.showNotification = notify;
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask
    protected String getPostFieldName() {
        return "video_file";
    }

    @Override // com.vkontakte.android.upload.UploadTask
    public void getServer() throws UploadException {
        APIRequest<VideoSave.Result> callback = new VideoSave(this.ownerID, this.name, this.descr, this.isPrivate).setCallback(new Callback<VideoSave.Result>() { // from class: com.vkontakte.android.upload.VideoUploadTask.1
            @Override // com.vkontakte.android.api.Callback
            public void success(VideoSave.Result r) {
                VideoUploadTask.this.server = r.uploadUrl;
                VideoUploadTask.this.videoID = r.id;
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
        APIRequest<VideoFile> callback = new VideoGetById(this.ownerID, this.videoID, null).setCallback(new Callback<VideoFile>() { // from class: com.vkontakte.android.upload.VideoUploadTask.2
            @Override // com.vkontakte.android.api.Callback
            public void success(VideoFile video) {
                VideoUploadTask.this.result = video;
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                Log.e("vk", "Error getting video " + error);
            }
        });
        this.currentApiRequest = callback;
        boolean result = callback.execSync();
        this.currentApiRequest = null;
        if (!result) {
            throw new UploadException("can't get video");
        }
    }

    @Override // com.vkontakte.android.upload.UploadTask
    public VideoFile getResult() {
        return this.result;
    }

    @Override // com.vkontakte.android.upload.UploadTask
    protected boolean needShowNotifications() {
        return this.showNotification;
    }

    @Override // com.vkontakte.android.upload.UploadTask
    protected CharSequence getNotificationTitle() {
        return this.context.getString(R.string.uploading_video);
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask, com.vkontakte.android.upload.UploadTask, android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask, com.vkontakte.android.upload.UploadTask, android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(this.name);
        dest.writeString(this.descr);
        dest.writeByte(this.isPrivate ? (byte) 1 : (byte) 0);
        dest.writeInt(this.ownerID);
        dest.writeInt(this.videoID);
        dest.writeByte(this.showNotification ? (byte) 1 : (byte) 0);
    }

    private VideoUploadTask(Parcel in) {
        super(in);
        this.name = in.readString();
        this.descr = in.readString();
        this.isPrivate = in.readByte() != 0;
        this.ownerID = in.readInt();
        this.videoID = in.readInt();
        this.showNotification = in.readByte() != 0;
    }
}
