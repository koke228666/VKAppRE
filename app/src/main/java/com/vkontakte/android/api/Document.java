package com.vkontakte.android.api;

import android.os.Parcel;
import android.os.Parcelable;
import com.vkontakte.android.Log;
import com.vkontakte.android.R;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.fragments.GiftSendFragment;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class Document implements Parcelable {
    public static final Parcelable.Creator<Document> CREATOR = new Parcelable.Creator<Document>() { // from class: com.vkontakte.android.api.Document.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public Document createFromParcel(Parcel in) {
            return new Document(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public Document[] newArray(int size) {
            return new Document[size];
        }
    };
    public int did;
    public String ext;
    public int oid;
    public int size;
    public String thumb;
    public String title;
    public String url;

    public Document() {
    }

    public Document(Parcel s) {
        this.did = s.readInt();
        this.oid = s.readInt();
        this.size = s.readInt();
        this.url = s.readString();
        this.title = s.readString();
        this.ext = s.readString();
        this.thumb = s.readString();
    }

    public Document(JSONObject j) {
        try {
            this.did = j.optInt("id", j.optInt("did"));
            this.oid = j.getInt("owner_id");
            this.title = j.getString("title");
            this.size = j.getInt("size");
            this.ext = j.getString("ext");
            this.url = j.getString("url");
            this.thumb = j.optString("photo_130", j.optString("thumb", ""));
            if (j.has(GiftSendFragment.Extra.Gift)) {
                this.thumb = this.url;
                this.url = null;
                this.title = VKApplication.context.getResources().getString(R.string.gift);
            }
        } catch (Exception x) {
            Log.w("vk", "Error parsing doc", x);
        }
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.did);
        dest.writeInt(this.oid);
        dest.writeInt(this.size);
        dest.writeString(this.url);
        dest.writeString(this.title);
        dest.writeString(this.ext);
        dest.writeString(this.thumb);
    }
}
