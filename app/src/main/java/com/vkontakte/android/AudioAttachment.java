package com.vkontakte.android;

import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;
import android.view.View;
import com.vkontakte.android.ui.FlowLayout;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class AudioAttachment extends Attachment {
    public static final Parcelable.Creator<AudioAttachment> CREATOR = new Parcelable.Creator<AudioAttachment>() { // from class: com.vkontakte.android.AudioAttachment.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public AudioAttachment createFromParcel(Parcel in) {
            return new AudioAttachment(in.readString(), in.readString(), in.readInt(), in.readInt(), in.readInt());
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public AudioAttachment[] newArray(int size) {
            return new AudioAttachment[size];
        }
    };
    public int aid;
    public String artist;
    public int duration;
    public int oid;
    public transient AudioFile[] playlist;
    public transient int playlistPos;
    public transient String referer = "";
    public String title;
    public String url;

    public AudioAttachment(String _artist, String _title, int _duration, int _oid, int _aid) {
        this.artist = _artist;
        this.title = _title;
        this.duration = _duration;
        this.oid = _oid;
        this.aid = _aid;
    }

    public AudioAttachment(AudioFile af) {
        this.artist = af.artist;
        this.title = af.title;
        this.duration = af.duration;
        this.oid = af.oid;
        this.aid = af.aid;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.artist);
        dest.writeString(this.title);
        dest.writeInt(this.duration);
        dest.writeInt(this.oid);
        dest.writeInt(this.aid);
    }

    @Override // com.vkontakte.android.Attachment
    public View getFullView(Context context) {
        return getViewForList(context, null);
    }

    @Override // com.vkontakte.android.Attachment
    public View getViewForList(Context context, View reuse) {
        AudioAttachView aav = (AudioAttachView) (reuse == null ? Attachment.getReusableView(context, "audio") : reuse);
        aav.referer = this.referer;
        aav.setData(this.artist, this.title, this.oid, this.aid, this.duration);
        if (this.playlist != null) {
            aav.playlist = this.playlist;
            aav.playlistPos = this.playlistPos;
        }
        return aav;
    }

    @Override // com.vkontakte.android.Attachment
    public void serialize(DataOutputStream os) throws IOException {
        os.writeInt(3);
        os.writeUTF(this.artist);
        os.writeUTF(this.title);
        os.writeInt(this.duration);
        os.writeInt(this.oid);
        os.writeInt(this.aid);
    }

    public String toString() {
        return "audio" + this.oid + "_" + this.aid;
    }

    @Override // com.vkontakte.android.Attachment
    public FlowLayout.LayoutParams getViewLayoutParams() {
        FlowLayout.LayoutParams lp = new FlowLayout.LayoutParams();
        lp.width = -1;
        lp.height = Global.scale(54.0f);
        return lp;
    }
}
