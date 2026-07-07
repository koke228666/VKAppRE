package com.vkontakte.android.upload;

import android.content.Context;
import android.content.Intent;
import android.os.Parcel;
import android.os.Parcelable;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.Photo;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.messages.MessagesSetChatPhoto;
import com.vkontakte.android.api.photos.PhotosGetChatUploadServer;
import com.vkontakte.android.data.Posts;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class ChatPhotoUploadTask extends PhotoUploadTask<Photo> implements Parcelable {
    public static final Parcelable.Creator<ChatPhotoUploadTask> CREATOR = new Parcelable.Creator<ChatPhotoUploadTask>() { // from class: com.vkontakte.android.upload.ChatPhotoUploadTask.3
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ChatPhotoUploadTask createFromParcel(Parcel source) {
            return new ChatPhotoUploadTask(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ChatPhotoUploadTask[] newArray(int size) {
            return new ChatPhotoUploadTask[size];
        }
    };
    private int chatID;
    private String result;

    public ChatPhotoUploadTask(Context context, String fileName, int oid) {
        super(context, fileName);
        this.chatID = oid;
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask
    protected String getPostFieldName() {
        return "file";
    }

    @Override // com.vkontakte.android.upload.UploadTask
    public void getServer() throws UploadException {
        APIRequest<String> callback = new PhotosGetChatUploadServer(this.chatID).setCallback(new Callback<String>() { // from class: com.vkontakte.android.upload.ChatPhotoUploadTask.1
            @Override // com.vkontakte.android.api.Callback
            public void success(String url) {
                ChatPhotoUploadTask.this.server = url;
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
            String file = this.uploadResponse.getString("response");
            APIRequest req = new MessagesSetChatPhoto(this.chatID, file);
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
        APIRequest req = new APIRequest(this.chatID > 0 ? "getProfiles" : "groups.getById").param(this.chatID > 0 ? "user_ids" : "group_ids", Math.abs(this.chatID)).param("fields", Global.displayDensity > 1.0f ? "photo_100" : "photo_50").setCallback(new Callback<JSONObject>() { // from class: com.vkontakte.android.upload.ChatPhotoUploadTask.2
            @Override // com.vkontakte.android.api.Callback
            public void success(JSONObject r) {
                try {
                    String photo = r.getJSONArray("response").getJSONObject(0).getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                    if (ChatPhotoUploadTask.this.chatID == Global.uid) {
                        ChatPhotoUploadTask.this.context.getSharedPreferences(null, 0).edit().putString("userphoto", photo).commit();
                    }
                    Intent intent = new Intent(Posts.ACTION_USER_PHOTO_CHANGED);
                    intent.putExtra("photo", photo);
                    intent.putExtra("id", ChatPhotoUploadTask.this.chatID);
                    ChatPhotoUploadTask.this.context.sendBroadcast(intent);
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

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask, com.vkontakte.android.upload.UploadTask, android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask, com.vkontakte.android.upload.UploadTask, android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeInt(this.chatID);
    }

    private ChatPhotoUploadTask(Parcel in) {
        super(in);
        this.chatID = in.readInt();
    }
}
