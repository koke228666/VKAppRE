package com.vkontakte.android.api;

import android.os.Parcel;
import android.os.Parcelable;
import android.support.annotation.Nullable;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.api.gifts.GiftsGet;
import com.vkontakte.android.fragments.GiftSendFragment;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class GiftItem implements Parcelable {
    public static final Parcelable.Creator<GiftItem> CREATOR = new Parcelable.Creator<GiftItem>() { // from class: com.vkontakte.android.api.GiftItem.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public GiftItem createFromParcel(Parcel source) {
            return new GiftItem(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public GiftItem[] newArray(int size) {
            return new GiftItem[size];
        }
    };
    public long date;

    @Nullable
    public GiftsGet.UserProfile from;
    public int from_id;

    @Nullable
    public Gift gift;
    public String giftHash;
    public int id;

    @Nullable
    public String message;
    private int privacy;

    public GiftItem(JSONObject source) {
        this.id = source.optInt("id");
        this.from_id = source.optInt("from_id");
        this.message = source.optString(LongPollService.EXTRA_MESSAGE);
        this.date = source.optLong("date");
        JSONObject gift = source.optJSONObject(GiftSendFragment.Extra.Gift);
        if (gift != null) {
            this.gift = new Gift(gift);
        }
        this.privacy = source.optInt("privacy");
        this.giftHash = source.optString("gift_hash");
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.id);
        dest.writeInt(this.from_id);
        dest.writeParcelable(this.from, 0);
        dest.writeString(this.message);
        dest.writeLong(this.date);
        dest.writeParcelable(this.gift, 0);
        dest.writeInt(this.privacy);
        dest.writeString(this.giftHash);
    }

    public boolean isPrivate() {
        return this.privacy != 0;
    }

    private GiftItem(Parcel in) {
        this.id = in.readInt();
        this.from_id = in.readInt();
        this.from = (GiftsGet.UserProfile) in.readParcelable(GiftsGet.UserProfile.class.getClassLoader());
        this.message = in.readString();
        this.date = in.readLong();
        this.gift = (Gift) in.readParcelable(Gift.class.getClassLoader());
        this.privacy = in.readInt();
        this.giftHash = in.readString();
    }
}
