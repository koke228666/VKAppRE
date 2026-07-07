package com.vkontakte.android;

import android.content.Context;
import android.os.Parcel;
import android.view.View;
import com.vkontakte.android.ui.FlowLayout;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class FwdMessagesAttachment extends Attachment {
    public ArrayList<Message> msgs = new ArrayList<>();

    public FwdMessagesAttachment(List<Message> fw) {
        this.msgs.addAll(fw);
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
    }

    @Override // com.vkontakte.android.Attachment
    public View getFullView(Context context) {
        return null;
    }

    @Override // com.vkontakte.android.Attachment
    public View getViewForList(Context context, View reuse) {
        return null;
    }

    @Override // com.vkontakte.android.Attachment
    public void serialize(DataOutputStream os) throws IOException {
    }

    @Override // com.vkontakte.android.Attachment
    public FlowLayout.LayoutParams getViewLayoutParams() {
        return null;
    }
}
