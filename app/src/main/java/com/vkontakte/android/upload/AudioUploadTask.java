package com.vkontakte.android.upload;

import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;
import com.vkontakte.android.AudioFile;
import com.vkontakte.android.Log;
import com.vkontakte.android.R;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.audio.AudioGetUploadServer;
import com.vkontakte.android.api.audio.AudioSave;

/* JADX INFO: loaded from: classes.dex */
public class AudioUploadTask extends HTTPFileUploadTask<AudioFile> implements Parcelable {
    public static final Parcelable.Creator<AudioUploadTask> CREATOR = new Parcelable.Creator<AudioUploadTask>() { // from class: com.vkontakte.android.upload.AudioUploadTask.3
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public AudioUploadTask createFromParcel(Parcel source) {
            return new AudioUploadTask(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public AudioUploadTask[] newArray(int size) {
            return new AudioUploadTask[size];
        }
    };
    private AudioFile result;

    public AudioUploadTask(Context context, String fileName) {
        super(context, fileName);
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask
    protected String getPostFieldName() {
        return "file";
    }

    @Override // com.vkontakte.android.upload.UploadTask
    public void getServer() throws UploadException {
        APIRequest<String> callback = new AudioGetUploadServer().setCallback(new Callback<String>() { // from class: com.vkontakte.android.upload.AudioUploadTask.1
            @Override // com.vkontakte.android.api.Callback
            public void success(String url) {
                AudioUploadTask.this.server = url;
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
            String audio = this.uploadResponse.getString("audio");
            String hash = this.uploadResponse.getString("hash");
            APIRequest<AudioFile> callback = new AudioSave(server, audio, hash).setCallback(new Callback<AudioFile>() { // from class: com.vkontakte.android.upload.AudioUploadTask.2
                @Override // com.vkontakte.android.api.Callback
                public void success(AudioFile audio2) {
                    AudioUploadTask.this.result = audio2;
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse err) {
                }
            });
            this.currentApiRequest = callback;
            boolean res = callback.execSync();
            this.currentApiRequest = null;
            if (!res) {
                throw new UploadException("can't save photo");
            }
            if (this.result == null) {
                throw new UploadException("didn't get audio object");
            }
        } catch (Exception x) {
            throw new UploadException("can't parse upload response", x);
        }
    }

    @Override // com.vkontakte.android.upload.UploadTask
    public AudioFile getResult() {
        return this.result;
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask, com.vkontakte.android.upload.UploadTask, android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // com.vkontakte.android.upload.UploadTask
    protected CharSequence getNotificationTitle() {
        return this.context.getString(R.string.uploading_audio);
    }

    @Override // com.vkontakte.android.upload.UploadTask
    protected boolean needShowNotifications() {
        return true;
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask, com.vkontakte.android.upload.UploadTask, android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
    }

    private AudioUploadTask(Parcel in) {
        super(in);
    }
}
