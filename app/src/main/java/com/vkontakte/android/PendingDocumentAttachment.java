package com.vkontakte.android;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes.dex */
public class PendingDocumentAttachment extends DocumentAttachment {
    public static final Parcelable.Creator<PendingDocumentAttachment> CREATOR = new Parcelable.Creator<PendingDocumentAttachment>() { // from class: com.vkontakte.android.PendingDocumentAttachment.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PendingDocumentAttachment createFromParcel(Parcel in) {
            return new PendingDocumentAttachment(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public PendingDocumentAttachment[] newArray(int size) {
            return new PendingDocumentAttachment[size];
        }
    };

    public PendingDocumentAttachment(String _title, String _url, int _size, String _thumb, int _oid, int _did) {
        super(_title, _url, _size, _thumb, _oid, _did);
    }

    public PendingDocumentAttachment(Parcel parcel) {
        super(parcel);
    }

    @Override // com.vkontakte.android.DocumentAttachment, android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // com.vkontakte.android.DocumentAttachment, android.os.Parcelable
    public void writeToParcel(Parcel p, int arg1) {
        super.writeToParcel(p, arg1);
    }
}
