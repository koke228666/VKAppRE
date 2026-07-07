package com.vkontakte.android.upload;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.net.Uri;
import android.os.Parcel;
import android.os.Parcelable;
import com.squareup.okhttp.Call;
import com.squareup.okhttp.MediaType;
import com.squareup.okhttp.Request;
import com.squareup.okhttp.RequestBody;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIController;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Locale;
import okio.BufferedSink;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public abstract class HTTPFileUploadTask<S extends Parcelable> extends UploadTask<S> implements Parcelable {
    private Call currentRequest;
    protected String file;
    protected String server;
    protected JSONObject uploadResponse;

    protected abstract String getPostFieldName();

    public HTTPFileUploadTask(Context context, String fileName) {
        super(context);
        this.file = fileName;
    }

    protected String preProcessFile() {
        return null;
    }

    @Override // com.vkontakte.android.upload.UploadTask
    public void doUpload() throws UploadException {
        String newFile = preProcessFile();
        try {
            Request.Builder builderUrl = new Request.Builder().url(this.server);
            if (newFile == null) {
                newFile = this.file;
            }
            Request req = builderUrl.post(new UploadEntity(newFile, getPostFieldName())).header("User-Agent", APIController.USER_AGENT).build();
            Call call = Global.httpclient.newCall(req);
            this.currentRequest = call;
            String s = call.execute().body().string();
            if (APIController.API_DEBUG) {
                Log.d("vk", s);
            }
            this.uploadResponse = new JSONObject(s);
            this.currentRequest = null;
        } catch (IOException x) {
            Log.w("vk", x);
            throw new UploadException("can't upload", x);
        } catch (JSONException x2) {
            Log.w("vk", x2);
            throw new UploadException("can't parse response", x2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getFileName(Uri uri) {
        return uri.getScheme().equals("content") ? UploadUtils.getRealFileName(uri) : uri.getLastPathSegment();
    }

    @Override // com.vkontakte.android.upload.UploadTask
    public void cancel() {
        super.cancel();
        if (this.currentRequest != null) {
            new Thread(new Runnable() { // from class: com.vkontakte.android.upload.HTTPFileUploadTask.1
                @Override // java.lang.Runnable
                public void run() {
                    if (HTTPFileUploadTask.this.currentRequest != null) {
                        HTTPFileUploadTask.this.currentRequest.cancel();
                        HTTPFileUploadTask.this.currentRequest = null;
                    }
                }
            }).start();
        }
    }

    protected class UploadEntity extends RequestBody {
        String field;
        String file;
        byte[] header;
        int offset = 0;
        final String fileHeaderTemplate = "\r\n--VK-FILE-UPLOAD-BOUNDARY\r\nContent-Disposition: form-data; name=\"%s\"; filename=\"%s\"\r\nContent-Type: %s\r\n\r\n";
        byte[] footer = "\r\n--VK-FILE-UPLOAD-BOUNDARY--\r\n".getBytes();

        public UploadEntity(String _file, String _field) {
            this.header = null;
            try {
                this.file = _file;
                this.field = _field;
                if (this.file.startsWith("/")) {
                    this.file = new Uri.Builder().scheme("file").path(this.file).build().toString();
                }
                this.header = String.format(Locale.US, "\r\n--VK-FILE-UPLOAD-BOUNDARY\r\nContent-Disposition: form-data; name=\"%s\"; filename=\"%s\"\r\nContent-Type: %s\r\n\r\n", this.field, HTTPFileUploadTask.this.getFileName(Uri.parse(this.file)), HTTPFileUploadTask.this.context.getContentResolver().getType(Uri.parse(this.file))).getBytes("UTF-8");
                if (APIController.API_DEBUG) {
                    Log.d("vk", "Will upload " + this.file);
                }
            } catch (Exception x) {
                Log.w("vk", x);
            }
        }

        @Override // com.squareup.okhttp.RequestBody
        public MediaType contentType() {
            return MediaType.parse("multipart/form-data; boundary=\"VK-FILE-UPLOAD-BOUNDARY\"");
        }

        @Override // com.squareup.okhttp.RequestBody
        public void writeTo(BufferedSink bufferedSink) throws IOException {
            int nread;
            FileInputStream is = null;
            AssetFileDescriptor f = null;
            OutputStream os = bufferedSink.outputStream();
            try {
                try {
                    f = HTTPFileUploadTask.this.context.getContentResolver().openAssetFileDescriptor(Uri.parse(this.file), "r");
                    int total = (int) Math.ceil(f.getLength() / 1024.0d);
                    int loaded = 0;
                    long last = 0;
                    byte[] buffer = new byte[1024];
                    os.write(this.header);
                    is = f.createInputStream();
                    while (is.available() > 0 && (nread = is.read(buffer)) != -1) {
                        os.write(buffer, 0, nread);
                        os.flush();
                        if (System.currentTimeMillis() - last >= 150) {
                            int _loaded = loaded;
                            HTTPFileUploadTask.this.onProgress(_loaded, total, false);
                            last = System.currentTimeMillis();
                        }
                        this.offset += 1024;
                        loaded++;
                    }
                    HTTPFileUploadTask.this.onProgress(10, 10, true);
                    os.write(this.footer);
                    if (is != null) {
                        try {
                            is.close();
                        } catch (Exception e) {
                        }
                    }
                    if (f != null) {
                        f.close();
                    }
                } catch (IOException x) {
                    Log.w("vk", x);
                    throw x;
                } catch (Exception x2) {
                    Log.w("vk", x2);
                    if (is != null) {
                        try {
                            is.close();
                        } catch (Exception e2) {
                        }
                    }
                    if (f != null) {
                        f.close();
                    }
                }
            } finally {
            }
        }

        @Override // com.squareup.okhttp.RequestBody
        public long contentLength() {
            try {
                AssetFileDescriptor f = HTTPFileUploadTask.this.context.getContentResolver().openAssetFileDescriptor(Uri.parse(this.file), "r");
                long l = ((long) (this.header.length + this.footer.length)) + f.getLength();
                f.close();
                return l;
            } catch (Exception e) {
                return 0L;
            }
        }
    }

    @Override // com.vkontakte.android.upload.UploadTask, android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // com.vkontakte.android.upload.UploadTask, android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(this.file);
        dest.writeString(this.server);
        dest.writeInt(this.id);
    }

    protected HTTPFileUploadTask(Parcel in) {
        super(in);
        this.file = in.readString();
        this.server = in.readString();
        this.id = in.readInt();
    }
}
