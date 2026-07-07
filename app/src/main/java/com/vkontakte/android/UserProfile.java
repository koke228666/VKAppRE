package com.vkontakte.android;

import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class UserProfile implements Parcelable, Indexable {
    public static final Parcelable.Creator<UserProfile> CREATOR = new Parcelable.Creator<UserProfile>() { // from class: com.vkontakte.android.UserProfile.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public UserProfile createFromParcel(Parcel in) {
            return new UserProfile(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public UserProfile[] newArray(int size) {
            return new UserProfile[size];
        }
    };
    public static final int OFFLINE = 0;
    public static final int ONLINE_MOBILE_APP = 3;
    public static final int ONLINE_MOBILE_SITE = 2;
    public static final int ONLINE_SITE = 1;
    public String bdate;
    public int city;
    public int country;
    public Bundle extra;
    public boolean f;
    public String firstName;
    public String fullName;
    public boolean isFriend;
    public String lastName;
    public int online;
    public String photo;
    public int uid;
    public String university;

    public UserProfile(Parcel in) {
        this.firstName = "DELETED";
        this.fullName = "DELETED";
        this.lastName = "DELETED";
        this.photo = "http://vkontakte.ru/images/question_c.gif";
        this.online = 0;
        this.university = "";
        this.bdate = null;
        this.uid = in.readInt();
        this.firstName = in.readString();
        this.fullName = in.readString();
        this.photo = in.readString();
        this.online = in.readInt();
        this.f = in.readInt() == 1;
        this.isFriend = in.readInt() == 1;
        this.extra = in.readBundle();
    }

    public UserProfile() {
        this.firstName = "DELETED";
        this.fullName = "DELETED";
        this.lastName = "DELETED";
        this.photo = "http://vkontakte.ru/images/question_c.gif";
        this.online = 0;
        this.university = "";
        this.bdate = null;
    }

    public UserProfile(JSONObject o) throws JSONException {
        int g;
        this.firstName = "DELETED";
        this.fullName = "DELETED";
        this.lastName = "DELETED";
        this.photo = "http://vkontakte.ru/images/question_c.gif";
        this.online = 0;
        this.university = "";
        this.bdate = null;
        this.uid = o.getInt("id");
        this.firstName = o.getString("first_name");
        this.lastName = o.getString("last_name");
        this.fullName = this.firstName + " " + this.lastName;
        this.photo = o.optString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
        this.f = o.optInt("sex") == 1;
        this.online = Global.getUserOnlineStatus(o);
        this.extra = new Bundle();
        if (o.has("first_name_gen") && o.has("last_name_gen")) {
            this.extra.putString("name_gen", o.getString("first_name_gen") + " " + o.getString("last_name_gen"));
        }
        if (o.has("first_name_dat") && o.has("last_name_dat")) {
            this.extra.putString("name_dat", o.getString("first_name_dat") + " " + o.getString("last_name_dat"));
        }
        if (o.has("first_name_acc") && o.has("last_name_acc")) {
            this.extra.putString("name_acc", o.getString("first_name_acc") + " " + o.getString("last_name_acc"));
        }
        if (o.has("first_name_ins") && o.has("last_name_ins")) {
            this.extra.putString("name_ins", o.getString("first_name_ins") + " " + o.getString("last_name_ins"));
        }
        if (o.has("first_name_abl") && o.has("last_name_abl")) {
            this.extra.putString("name_abl", o.getString("first_name_abl") + " " + o.getString("last_name_abl"));
        }
        if (o.has("university_name") && o.getString("university_name").length() > 0) {
            this.university = o.getString("university_name").trim();
            if (o.has("graduation") && (g = o.getInt("graduation")) > 0) {
                this.university += String.format(" '%02d", Integer.valueOf(g % 100));
            }
        } else if (o.has("city")) {
            JSONObject city = o.getJSONObject("city");
            this.university = city.getString("title");
        }
        if (o.has("verified") && o.getInt("verified") == 1) {
            this.extra.putBoolean("verified", true);
        }
        if (o.has("is_friend")) {
            this.isFriend = o.getInt("is_friend") == 1;
        }
    }

    public String getNameInCase(int c) {
        switch (c) {
            case 0:
                return this.fullName;
            case 1:
                return this.extra.getString("name_gen");
            case 2:
                return this.extra.getString("name_dat");
            case 3:
                return this.extra.getString("name_acc");
            case 4:
                return this.extra.getString("name_ins");
            case 5:
                return this.extra.getString("name_abl");
            default:
                return null;
        }
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel p, int arg1) {
        p.writeInt(this.uid);
        p.writeString(this.firstName);
        p.writeString(this.fullName);
        p.writeString(this.photo);
        p.writeInt(this.online);
        p.writeInt(this.f ? 1 : 0);
        p.writeInt(this.isFriend ? 1 : 0);
        p.writeBundle(this.extra);
    }

    public String toString() {
        return this == null ? "<NULL>" : "User {id=" + this.uid + ", name=" + this.fullName + " [" + this.firstName + "/" + this.lastName + "], photo=" + this.photo + ", online=" + this.online + ", extra=" + this.extra + ", gender=" + this.f + "}";
    }

    public int hashCode() {
        return this.uid;
    }

    public boolean equals(Object o) {
        if (!(o instanceof UserProfile)) {
            return false;
        }
        UserProfile p = (UserProfile) o;
        return this.uid == p.uid && this.fullName.equals(p.fullName) && this.photo.equals(p.photo);
    }

    @Override // com.vkontakte.android.Indexable
    public char[] getIndexChars() {
        return new char[]{(this.firstName + " ").toLowerCase().charAt(0), (this.lastName + " ").toLowerCase().charAt(0)};
    }

    @Override // com.vkontakte.android.Indexable
    public boolean matches(String q) {
        return this.fullName.toLowerCase().startsWith(q) || this.firstName.toLowerCase().startsWith(q) || this.lastName.toLowerCase().startsWith(q);
    }
}
