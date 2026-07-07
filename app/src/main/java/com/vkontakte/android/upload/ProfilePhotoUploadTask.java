package com.vkontakte.android.upload;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Parcel;
import android.os.Parcelable;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.Photo;
import com.vkontakte.android.R;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.photos.PhotosGetOwnerPhotoUploadServer;
import com.vkontakte.android.api.photos.PhotosSaveOwnerPhoto;
import com.vkontakte.android.data.Posts;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class ProfilePhotoUploadTask extends PhotoUploadTask<Photo> implements Parcelable {
    public static final Parcelable.Creator<ProfilePhotoUploadTask> CREATOR = new Parcelable.Creator<ProfilePhotoUploadTask>() { // from class: com.vkontakte.android.upload.ProfilePhotoUploadTask.3
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ProfilePhotoUploadTask createFromParcel(Parcel source) {
            return new ProfilePhotoUploadTask(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ProfilePhotoUploadTask[] newArray(int size) {
            return new ProfilePhotoUploadTask[size];
        }
    };
    private boolean notify;
    private int ownerID;
    private String result;

    public ProfilePhotoUploadTask(Context context, String fileName, int oid, boolean showNotification) {
        super(context, fileName);
        this.ownerID = oid;
        this.notify = showNotification;
        setDoneNotification(context.getString(R.string.photo_upload_ok), context.getString(R.string.photo_upload_ok_long), PendingIntent.getActivity(context, 0, new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://profile/" + this.ownerID)), 0));
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask
    protected String getPostFieldName() {
        return "photo";
    }

    @Override // com.vkontakte.android.upload.UploadTask
    public void getServer() throws UploadException {
        APIRequest<String> callback = new PhotosGetOwnerPhotoUploadServer(this.ownerID).setCallback(new Callback<String>() { // from class: com.vkontakte.android.upload.ProfilePhotoUploadTask.1
            @Override // com.vkontakte.android.api.Callback
            public void success(String url) {
                ProfilePhotoUploadTask.this.server = url;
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
            APIRequest req = new PhotosSaveOwnerPhoto(this.ownerID, server, photo, hash);
            this.currentApiRequest = req;
            boolean res = req.execSync();
            this.currentApiRequest = null;
            if (!res) {
                throw new UploadException("can't save photo");
            }
        } catch (Exception x) {
            throw new UploadException("can't parse upload response", x);
        }
    }

    @Override // com.vkontakte.android.upload.UploadTask
    public void afterUpload() throws UploadException {
        APIRequest<JSONObject> req = new APIRequest(this.ownerID > 0 ? "getProfiles" : "groups.getById").param(this.ownerID > 0 ? "user_ids" : "group_ids", Math.abs(this.ownerID)).param("fields", Global.displayDensity > 1.0f ? "photo_100" : "photo_50").setCallback(new Callback<JSONObject>() { // from class: com.vkontakte.android.upload.ProfilePhotoUploadTask.2
            @Override // com.vkontakte.android.api.Callback
            public void success(JSONObject r) {
                try {
                    String photo = r.getJSONArray("response").getJSONObject(0).getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                    if (ProfilePhotoUploadTask.this.ownerID == Global.uid) {
                        ProfilePhotoUploadTask.this.context.getSharedPreferences(null, 0).edit().putString("userphoto", photo).commit();
                    }
                    Intent intent = new Intent(Posts.ACTION_USER_PHOTO_CHANGED);
                    intent.putExtra("photo", photo);
                    intent.putExtra("id", ProfilePhotoUploadTask.this.ownerID);
                    ProfilePhotoUploadTask.this.context.sendBroadcast(intent);
                } catch (Exception x) {
                    Log.w("vk", x);
                }
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
            }
        });
        this.currentApiRequest = req;
        boolean res = req.execSync();
        this.currentApiRequest = null;
        if (!res) {
            throw new UploadException("can't get photo");
        }
    }

    @Override // com.vkontakte.android.upload.UploadTask
    protected boolean needShowNotifications() {
        return this.notify;
    }

    @Override // com.vkontakte.android.upload.UploadTask
    protected CharSequence getNotificationTitle() {
        return this.context.getString(R.string.uploading_photo);
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask, com.vkontakte.android.upload.UploadTask, android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask, com.vkontakte.android.upload.UploadTask, android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeInt(this.ownerID);
        dest.writeByte(this.notify ? (byte) 1 : (byte) 0);
    }

    private ProfilePhotoUploadTask(Parcel in) {
        super(in);
        this.ownerID = in.readInt();
        this.notify = in.readByte() != 0;
    }
}
