package com.vkontakte.android.upload;

import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;
import com.vkontakte.android.DocumentAttachment;
import com.vkontakte.android.Log;
import com.vkontakte.android.R;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.Document;
import com.vkontakte.android.api.docs.DocsGetUploadServer;
import com.vkontakte.android.api.docs.DocsSave;

/* JADX INFO: loaded from: classes.dex */
public class DocumentUploadTask extends HTTPFileUploadTask<DocumentAttachment> implements Parcelable {
    public static final Parcelable.Creator<DocumentUploadTask> CREATOR = new Parcelable.Creator<DocumentUploadTask>() { // from class: com.vkontakte.android.upload.DocumentUploadTask.3
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public DocumentUploadTask createFromParcel(Parcel source) {
            return new DocumentUploadTask(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public DocumentUploadTask[] newArray(int size) {
            return new DocumentUploadTask[size];
        }
    };
    private int ownerID;
    private Document result;
    private boolean wall;

    public DocumentUploadTask(Context context, String fileName, int oid, boolean wall) {
        super(context, fileName);
        this.ownerID = oid;
        this.wall = wall;
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask
    protected String getPostFieldName() {
        return "file";
    }

    @Override // com.vkontakte.android.upload.UploadTask
    public void getServer() throws UploadException {
        APIRequest<String> callback = new DocsGetUploadServer(this.ownerID, this.wall).setCallback(new Callback<String>() { // from class: com.vkontakte.android.upload.DocumentUploadTask.1
            @Override // com.vkontakte.android.api.Callback
            public void success(String url) {
                DocumentUploadTask.this.server = url;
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
            String file = this.uploadResponse.getString("file");
            APIRequest<Document> callback = new DocsSave(file).setCallback(new Callback<Document>() { // from class: com.vkontakte.android.upload.DocumentUploadTask.2
                @Override // com.vkontakte.android.api.Callback
                public void success(Document doc) {
                    DocumentUploadTask.this.result = doc;
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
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
    public DocumentAttachment getResult() {
        return new DocumentAttachment(this.result);
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask, com.vkontakte.android.upload.UploadTask, android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // com.vkontakte.android.upload.HTTPFileUploadTask, com.vkontakte.android.upload.UploadTask, android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeInt(this.ownerID);
        dest.writeByte(this.wall ? (byte) 1 : (byte) 0);
        dest.writeParcelable(this.result, 0);
    }

    @Override // com.vkontakte.android.upload.UploadTask
    protected CharSequence getNotificationTitle() {
        return this.context.getString(R.string.uploading_document);
    }

    private DocumentUploadTask(Parcel in) {
        super(in);
        this.ownerID = in.readInt();
        this.wall = in.readByte() != 0;
        this.result = (Document) in.readParcelable(Document.class.getClassLoader());
    }
}
