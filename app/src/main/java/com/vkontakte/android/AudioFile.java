package com.vkontakte.android;

import android.os.Parcel;
import android.os.Parcelable;
import com.facebook.android.Facebook;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class AudioFile implements Parcelable {
    public static final Parcelable.Creator<AudioFile> CREATOR = new Parcelable.Creator<AudioFile>() { // from class: com.vkontakte.android.AudioFile.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public AudioFile createFromParcel(Parcel in) {
            return new AudioFile(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public AudioFile[] newArray(int size) {
            return new AudioFile[size];
        }
    };
    public int aid;
    public String artist;
    public int duration;
    public String durationS;
    public int fileSize;
    public boolean fromAttachment;
    public int lyricsID;
    public int oid;
    public int oldAid;
    public int oldOid;
    public int playlistID;
    public boolean retried;
    public String title;
    public String url;

    public AudioFile() {
    }

    public AudioFile(int aid, int oid, String artist, String title, int duration, String url) {
        this.aid = aid;
        this.oid = oid;
        this.artist = artist;
        this.title = title;
        this.duration = duration;
        this.url = url;
        this.durationS = String.format("%d:%02d", Integer.valueOf(duration / 60), Integer.valueOf(duration % 60));
    }

    public AudioFile(JSONObject o) {
        try {
            this.aid = o.optInt("id", o.optInt(Facebook.ATTRIBUTION_ID_COLUMN_NAME));
            this.oid = o.getInt("owner_id");
            this.artist = o.getString("artist");
            this.title = o.getString("title");
            this.duration = o.getInt("duration");
            this.url = o.getString("url");
            this.lyricsID = o.optInt("lyrics_id");
            this.playlistID = o.optInt("album_id");
        } catch (Exception x) {
            Log.w("vk", "Error parsing audio " + o, x);
        }
    }

    public AudioFile(AudioAttachment att) {
        this(att.aid, att.oid, att.artist, att.title, att.duration, null);
    }

    private AudioFile(Parcel p) {
        try {
            this.artist = p.readString();
            this.title = p.readString();
            this.duration = p.readInt();
            this.durationS = p.readString();
            this.url = p.readString();
            this.aid = p.readInt();
            this.oid = p.readInt();
            this.lyricsID = p.readInt();
            this.fromAttachment = p.readInt() == 1;
        } catch (Exception e) {
        }
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel out, int flags) {
        out.writeString(this.artist);
        out.writeString(this.title);
        out.writeInt(this.duration);
        out.writeString(this.durationS);
        out.writeString(this.url);
        out.writeInt(this.aid);
        out.writeInt(this.oid);
        out.writeInt(this.lyricsID);
        out.writeInt(this.fromAttachment ? 1 : 0);
    }

    public boolean equals(AudioFile f) {
        return f != null && f.oid == this.oid && f.aid == this.aid;
    }

    public boolean equalsAdded(AudioFile f) {
        if (f == null) {
            return false;
        }
        return (f.oid == this.oldOid && f.aid == this.oldAid) || (f.oldOid == this.oid && f.oldAid == this.aid);
    }

    public String toString() {
        return "AudioFile {" + this.oid + "_" + this.aid + ", " + this.duration + ", " + this.artist + ", " + this.title + "}";
    }
}
