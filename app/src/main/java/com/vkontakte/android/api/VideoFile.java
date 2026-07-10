package com.vkontakte.android.api;

import android.os.Parcel;
import android.os.Parcelable;
import com.google.android.gms.plus.PlusShare;
import com.vkontakte.android.Log;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class VideoFile implements Parcelable {
    public static final Parcelable.Creator<VideoFile> CREATOR = new Parcelable.Creator<VideoFile>() { // from class: com.vkontakte.android.api.VideoFile.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VideoFile createFromParcel(Parcel in) {
            return new VideoFile(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VideoFile[] newArray(int size) {
            return new VideoFile[size];
        }
    };
    public String accessKey;
    public boolean canComment;
    public boolean canEdit;
    public boolean canRepost;
    public int comments;
    public int date;
    public String descr;
    public int duration;
    public boolean liked;
    public int likes;
    public int oid;
    public String ownerName;
    public String ownerPhoto;
    public int privacy;
    public int privacyComment;
    public boolean repeat;
    public String title;
    public String url1080;
    public String url240;
    public String url360;
    public String url480;
    public String url720;
    public String urlBigThumb;
    public String urlEmbed;
    public String urlExternal;
    public String urlThumb;
    public int vid;
    public int views;

    public VideoFile() {
    }

    public VideoFile(Parcel p) {
        this.oid = p.readInt();
        this.vid = p.readInt();
        this.duration = p.readInt();
        this.url240 = p.readString();
        this.url360 = p.readString();
        this.url480 = p.readString();
        this.url720 = p.readString();
        this.url1080 = p.readString();
        this.urlExternal = p.readString();
        this.urlEmbed = p.readString();
        this.urlThumb = p.readString();
        this.urlBigThumb = p.readString();
        this.title = p.readString();
        this.descr = p.readString();
        this.date = p.readInt();
        this.views = p.readInt();
        this.ownerName = p.readString();
        this.ownerPhoto = p.readString();
        this.accessKey = p.readString();
        this.likes = p.readInt();
        this.comments = p.readInt();
        this.liked = p.readInt() == 1;
        this.repeat = p.readInt() == 1;
        this.canComment = p.readInt() == 1;
        this.canEdit = p.readInt() == 1;
        this.canRepost = p.readInt() == 1;
        this.privacy = p.readInt();
        this.privacyComment = p.readInt();
    }

    public VideoFile(JSONObject jv) {
        try {
            this.vid = jv.optInt("video_id", jv.optInt("id", jv.optInt("vid")));
            this.oid = jv.getInt("owner_id");
            this.title = jv.getString("title");
            this.descr = jv.getString(PlusShare.KEY_CONTENT_DEEP_LINK_METADATA_DESCRIPTION);
            this.duration = jv.optInt("duration", 0);
            this.urlThumb = jv.optString("photo_130", jv.optString("thumb", jv.optString("image")));
            this.urlBigThumb = jv.optString("photo_640", jv.optString("photo_320", jv.optString("image_medium")));
            this.date = jv.getInt("date");
            this.views = jv.optInt("views");
            JSONObject files = jv.optJSONObject("files");
            if (files != null) {
                if (files.has("flv_320")) {
                    this.url240 = files.getString("flv_320");
                }
                if (files.has("mp4_240")) {
                    this.url240 = files.getString("mp4_240");
                }
                if (files.has("mp4_360")) {
                    this.url360 = files.getString("mp4_360");
                }
                if (files.has("mp4_480")) {
                    this.url480 = files.getString("mp4_480");
                }
                if (files.has("mp4_720")) {
                    this.url720 = files.getString("mp4_720");
                }
                if (files.has("mp4_1080")) {
                    this.url720 = files.getString("mp4_1080");
                }
                if (files.has("external")) {
                    this.urlExternal = files.getString("external");
                }
            } else {
                this.urlExternal = jv.optString("player");
            }
            if (this.urlExternal != null && this.urlExternal.endsWith(".mp4")) {
                this.url240 = this.urlExternal;
                this.urlExternal = null;
            }
            this.urlEmbed = jv.optString("player");
            if (jv.has("likes")) {
                this.likes = jv.getJSONObject("likes").getInt("count");
                this.liked = jv.getJSONObject("likes").getInt("user_likes") == 1;
            }
            this.comments = jv.optInt("comments");
            this.repeat = jv.optInt("repeat") == 1;
            this.accessKey = jv.optString("access_key");
            JSONObject jpriv = jv.optJSONObject("privacy_view");
            if (jpriv != null) {
                if (jpriv.has("lists") || jpriv.has("except_lists") || jpriv.has("users") || jpriv.has("except_users")) {
                    this.privacy = 4;
                } else {
                    String type = jpriv.getString("type");
                    if ("all".equals(type)) {
                        this.privacy = 0;
                    } else if ("nobody".equals(type)) {
                        this.privacy = 3;
                    } else if ("friends".equals(type)) {
                        this.privacy = 1;
                    } else if ("friends_of_friends".equals(type)) {
                        this.privacy = 2;
                    } else {
                        this.privacy = -1;
                    }
                }
            }
            JSONObject jprivc = jv.optJSONObject("privacy_comment");
            if (jprivc != null) {
                if (jprivc.has("lists") || jprivc.has("except_lists") || jprivc.has("users") || jprivc.has("except_users")) {
                    this.privacyComment = 4;
                } else {
                    String type2 = jprivc.getString("type");
                    if ("all".equals(type2)) {
                        this.privacyComment = 0;
                    } else if ("nobody".equals(type2)) {
                        this.privacyComment = 3;
                    } else if ("friends".equals(type2)) {
                        this.privacyComment = 1;
                    } else if ("friends_of_friends".equals(type2)) {
                        this.privacyComment = 2;
                    } else {
                        this.privacyComment = -1;
                    }
                }
            }
            this.canComment = jv.optInt("can_comment") == 1;
            this.canEdit = jv.optInt("can_edit") == 1;
            this.canRepost = jv.optInt("can_repost") == 1;
        } catch (Exception x) {
            Log.w("vk", x);
        }
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel p, int flags) {
        p.writeInt(this.oid);
        p.writeInt(this.vid);
        p.writeInt(this.duration);
        p.writeString(this.url240);
        p.writeString(this.url360);
        p.writeString(this.url480);
        p.writeString(this.url720);
        p.writeString(this.url1080);
        p.writeString(this.urlExternal);
        p.writeString(this.urlEmbed);
        p.writeString(this.urlThumb);
        p.writeString(this.urlBigThumb);
        p.writeString(this.title);
        p.writeString(this.descr);
        p.writeInt(this.date);
        p.writeInt(this.views);
        p.writeString(this.ownerName);
        p.writeString(this.ownerPhoto);
        p.writeString(this.accessKey);
        p.writeInt(this.likes);
        p.writeInt(this.comments);
        p.writeInt(this.liked ? 1 : 0);
        p.writeInt(this.repeat ? 1 : 0);
        p.writeInt(this.canComment ? 1 : 0);
        p.writeInt(this.canEdit ? 1 : 0);
        p.writeInt(this.canRepost ? 1 : 0);
        p.writeInt(this.privacy);
        p.writeInt(this.privacyComment);
    }

    public void writeToStream(DataOutputStream p) throws IOException {
        p.writeInt(this.oid);
        p.writeInt(this.vid);
        p.writeInt(this.duration);
        p.writeUTF(this.url240 == null ? "" : this.url240);
        p.writeUTF(this.url360 == null ? "" : this.url360);
        p.writeUTF(this.url480 == null ? "" : this.url480);
        p.writeUTF(this.url720 == null ? "" : this.url720);
        p.writeUTF(this.url1080 == null ? "" : this.url1080);
        p.writeUTF(this.urlExternal == null ? "" : this.urlExternal);
        p.writeUTF(this.urlEmbed == null ? "" : this.urlEmbed);
        p.writeUTF(this.urlThumb == null ? "" : this.urlThumb);
        p.writeUTF(this.urlBigThumb == null ? "" : this.urlBigThumb);
        p.writeUTF(this.title);
        p.writeUTF(this.descr == null ? "" : this.descr);
        p.writeInt(this.date);
        p.writeInt(this.views);
        p.writeUTF(this.accessKey == null ? "" : this.accessKey);
        p.writeInt(this.likes);
        p.writeInt(this.comments);
        p.writeInt(this.liked ? 1 : 0);
        p.writeInt(this.repeat ? 1 : 0);
        p.writeInt(this.canComment ? 1 : 0);
        p.writeInt(this.canEdit ? 1 : 0);
        p.writeInt(this.canRepost ? 1 : 0);
        p.writeInt(this.privacy);
        p.writeInt(this.privacyComment);
    }

    public void readFromStream(DataInputStream p) throws IOException {
        this.oid = p.readInt();
        this.vid = p.readInt();
        this.duration = p.readInt();
        this.url240 = p.readUTF();
        this.url360 = p.readUTF();
        this.url480 = p.readUTF();
        this.url720 = p.readUTF();
        this.url1080 = p.readUTF();
        this.urlExternal = p.readUTF();
        this.urlEmbed = p.readUTF();
        this.urlThumb = p.readUTF();
        this.urlBigThumb = p.readUTF();
        this.title = p.readUTF();
        this.descr = p.readUTF();
        this.date = p.readInt();
        this.views = p.readInt();
        if (p.available() > 0) {
            this.accessKey = p.readUTF();
        }
        if ("".equals(this.url240)) {
            this.url240 = null;
        }
        if ("".equals(this.url360)) {
            this.url360 = null;
        }
        if ("".equals(this.url480)) {
            this.url480 = null;
        }
        if ("".equals(this.url720)) {
            this.url720 = null;
        }
        if ("".equals(this.url1080)) {
            this.url1080 = null;
        }
        if ("".equals(this.urlExternal)) {
            this.urlExternal = null;
        }
        if ("".equals(this.urlEmbed)) {
            this.urlEmbed = null;
        }
        if ("".equals(this.urlBigThumb)) {
            this.urlBigThumb = null;
        }
        if ("".equals(this.accessKey)) {
            this.accessKey = null;
        }
        this.likes = p.readInt();
        this.comments = p.readInt();
        this.liked = p.readInt() == 1;
        this.repeat = p.readInt() == 1;
        this.canComment = p.readInt() == 1;
        this.canEdit = p.readInt() == 1;
        this.canRepost = p.readInt() == 1;
        this.privacy = p.readInt();
        this.privacyComment = p.readInt();
    }

    public static VideoFile createFromStream(DataInputStream p) throws IOException {
        VideoFile v = new VideoFile();
        v.readFromStream(p);
        return v;
    }
}
