package com.vkontakte.android;

import android.os.Parcel;
import android.os.Parcelable;
import com.vkontakte.android.api.VideoFile;

/* JADX INFO: loaded from: classes.dex */
public class PendingVideoAttachment extends VideoAttachment {
    public static final Parcelable.Creator<PendingVideoAttachment> CREATOR = new Parcelable.Creator<PendingVideoAttachment>() { // from class: com.vkontakte.android.PendingVideoAttachment.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PendingVideoAttachment createFromParcel(Parcel in) {
            int t = in.readInt();
            return t == 0 ? new PendingVideoAttachment(in.readString(), in.readString(), in.readInt(), in.readInt(), in.readInt(), in.readString()) : new PendingVideoAttachment(VideoFile.CREATOR.createFromParcel(in));
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PendingVideoAttachment[] newArray(int size) {
            return new PendingVideoAttachment[size];
        }
    };

    public PendingVideoAttachment(String _title, String _image, int _oid, int _vid, int _duration) {
        super(_title, _image, _oid, _vid, _duration);
    }

    public PendingVideoAttachment(String _title, String _image, int _oid, int _vid, int _duration, String _akey) {
        super(_title, _image, _oid, _vid, _duration, _akey);
    }

    public PendingVideoAttachment(VideoFile vf) {
        super(vf);
    }

    @Override // com.vkontakte.android.VideoAttachment, android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // com.vkontakte.android.VideoAttachment, android.os.Parcelable
    public void writeToParcel(Parcel p, int arg1) {
        super.writeToParcel(p, arg1);
    }
}
