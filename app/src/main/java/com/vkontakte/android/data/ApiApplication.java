package com.vkontakte.android.data;

import android.os.Parcel;
import android.os.Parcelable;
import com.google.android.gms.plus.PlusShare;
import com.vkontakte.android.Log;
import java.util.ArrayList;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class ApiApplication implements Parcelable {
    public String banner;
    public String description;
    public int friends;
    public ArrayList<String> friendsPhotos;
    public String genre;
    public String[] icons;
    public int id;
    public boolean isNew;
    public int members;
    public boolean notificationsEnabled;
    public String packageName;
    public String title;
    private static final int[] ICON_SIZES = {16, 25, 50, 75, 100, 200};
    public static final Parcelable.Creator<ApiApplication> CREATOR = new Parcelable.Creator<ApiApplication>() { // from class: com.vkontakte.android.data.ApiApplication.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ApiApplication createFromParcel(Parcel source) {
            return new ApiApplication(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ApiApplication[] newArray(int size) {
            return new ApiApplication[size];
        }
    };

    public ApiApplication() {
        this.icons = new String[6];
        this.friendsPhotos = new ArrayList<>();
    }

    public ApiApplication(JSONObject o) {
        this.icons = new String[6];
        this.friendsPhotos = new ArrayList<>();
        try {
            this.id = o.getInt("id");
            this.title = o.getString("title");
            this.description = o.optString(PlusShare.KEY_CONTENT_DEEP_LINK_METADATA_DESCRIPTION);
            for (int i = 0; i < ICON_SIZES.length; i++) {
                this.icons[i] = o.optString("icon_" + ICON_SIZES[i]);
            }
            this.packageName = o.optString("platform_id");
            this.isNew = o.optInt("new") == 1;
            this.members = o.optInt("members_count");
            this.banner = o.optString("banner_186");
            this.genre = o.optString("genre", "No Genre");
            this.notificationsEnabled = o.optInt("push_enabled") == 1;
            if (o.has("friends")) {
                this.friends = o.getJSONArray("friends").length();
            }
        } catch (Exception x) {
            Log.w("vk", x);
        }
    }

    public String toString() {
        return "ApiApplication{id=" + this.id + ", title='" + this.title + "', description='" + this.description + "', packageName='" + this.packageName + "', members=" + this.members + '}';
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.id);
        dest.writeString(this.title);
        dest.writeStringArray(this.icons);
        dest.writeString(this.banner);
        dest.writeString(this.description);
        dest.writeInt(this.members);
        dest.writeInt(this.friends);
        dest.writeString(this.packageName);
        dest.writeString(this.genre);
        dest.writeByte(this.isNew ? (byte) 1 : (byte) 0);
        dest.writeByte(this.notificationsEnabled ? (byte) 1 : (byte) 0);
    }

    private ApiApplication(Parcel in) {
        this.icons = new String[6];
        this.friendsPhotos = new ArrayList<>();
        this.id = in.readInt();
        this.title = in.readString();
        this.icons = in.createStringArray();
        this.banner = in.readString();
        this.description = in.readString();
        this.members = in.readInt();
        this.friends = in.readInt();
        this.packageName = in.readString();
        this.genre = in.readString();
        this.isNew = in.readByte() != 0;
        this.notificationsEnabled = in.readByte() != 0;
    }
}
