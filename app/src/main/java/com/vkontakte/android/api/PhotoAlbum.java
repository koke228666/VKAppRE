package com.vkontakte.android.api;

import android.os.Parcel;
import android.os.Parcelable;
import com.google.android.gms.plus.PlusShare;
import com.vkontakte.android.Log;
import com.vkontakte.android.R;
import com.vkontakte.android.VKApplication;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PhotoAlbum implements Parcelable {
    public static final Parcelable.Creator<PhotoAlbum> CREATOR = new Parcelable.Creator<PhotoAlbum>() { // from class: com.vkontakte.android.api.PhotoAlbum.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PhotoAlbum createFromParcel(Parcel in) {
            return new PhotoAlbum(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PhotoAlbum[] newArray(int size) {
            return new PhotoAlbum[size];
        }
    };
    public static final int PRIVACY_ALL = 0;
    public static final int PRIVACY_EXTENDED = 4;
    public static final int PRIVACY_FRIENDS = 1;
    public static final int PRIVACY_ME = 3;
    public static final int PRIVACY_UNKNOWN = -1;
    public static final int PRIVACY_XFRIENDS = 2;
    public boolean canUpload;
    public boolean comments_disabled;
    public int created;
    public String descr;
    public int id;
    public int numPhotos;
    public int oid;
    public int privacy;
    public int privacyComment;
    public String thumbURL;
    public String title;
    public int updated;
    public boolean upload_by_admins_only;

    public PhotoAlbum() {
    }

    public PhotoAlbum(JSONObject ja) {
        try {
            this.created = ja.optInt("created");
            this.updated = ja.optInt("updated");
            this.title = ja.getString("title");
            if (this.title.length() == 0) {
                this.title = VKApplication.context.getResources().getString(R.string.album_unnamed);
            }
            this.descr = ja.optString(PlusShare.KEY_CONTENT_DEEP_LINK_METADATA_DESCRIPTION, "");
            this.id = ja.getInt("id");
            this.oid = ja.getInt("owner_id");
            this.numPhotos = ja.getInt("size");
            this.upload_by_admins_only = ja.optInt("upload_by_admins_only", 0) == 1;
            this.comments_disabled = ja.optInt("comments_disabled", 0) == 1;
            JSONObject jpriv = ja.optJSONObject("privacy_view");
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
            JSONObject jprivc = ja.optJSONObject("privacy_comment");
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
            this.thumbURL = ja.optString("thumb_src");
        } catch (Exception x) {
            Log.w("vk", "Error parsing photo album", x);
        }
    }

    public PhotoAlbum(Parcel p) {
        this.id = p.readInt();
        this.oid = p.readInt();
        this.updated = p.readInt();
        this.created = p.readInt();
        this.numPhotos = p.readInt();
        this.title = p.readString();
        this.descr = p.readString();
        this.privacy = p.readInt();
        this.privacyComment = p.readInt();
        this.thumbURL = p.readString();
        this.canUpload = p.readInt() == 1;
        this.upload_by_admins_only = p.readInt() == 1;
        this.comments_disabled = p.readInt() == 1;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel p, int arg1) {
        p.writeInt(this.id);
        p.writeInt(this.oid);
        p.writeInt(this.updated);
        p.writeInt(this.created);
        p.writeInt(this.numPhotos);
        p.writeString(this.title);
        p.writeString(this.descr);
        p.writeInt(this.privacy);
        p.writeInt(this.privacyComment);
        p.writeString(this.thumbURL);
        p.writeInt(this.canUpload ? 1 : 0);
        p.writeInt(this.upload_by_admins_only ? 1 : 0);
        p.writeInt(this.comments_disabled ? 1 : 0);
    }
}
