package com.vkontakte.android.api.gifts;

import android.os.Parcel;
import android.os.Parcelable;
import com.vkontakte.android.Global;
import com.vkontakte.android.api.APIException;
import com.vkontakte.android.api.GiftItem;
import com.vkontakte.android.api.ListAPIRequest;
import com.vkontakte.android.data.VKList;
import java.util.HashMap;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class GiftsGet extends ListAPIRequest<GiftItem> {
    public GiftsGet(int user_id, int offset, int count) {
        super("execute.getGifts", GiftItem.class);
        param("user_id", user_id);
        param("offset", offset);
        param("count", count);
        param("fields", (Global.displayDensity > 1.0f ? "photo_100" : "photo_50") + ",can_see_gifts,first_name_gen,online");
    }

    @Override // com.vkontakte.android.api.ListAPIRequest, com.vkontakte.android.api.APIRequest
    public VKList<GiftItem> parse(JSONObject r) {
        try {
            JSONObject r2 = r.getJSONObject("response");
            if (!r2.optBoolean("gifts", true)) {
                throw new APIException(15, "");
            }
            JSONArray profiles = r2.getJSONArray("profiles");
            HashMap<Integer, UserProfile> users = new HashMap<>(profiles.length());
            for (int i = 0; i < profiles.length(); i++) {
                UserProfile profile = new UserProfile(profiles.getJSONObject(i));
                users.put(Integer.valueOf(profile.uid), profile);
            }
            VKList<GiftItem> gifts = new VKList<>(r2.getJSONObject("gifts"), (Class<GiftItem>) GiftItem.class);
            for (GiftItem item : gifts) {
                item.from = users.get(Integer.valueOf(item.from_id));
            }
            return gifts;
        } catch (JSONException e) {
            throw new APIException(-2, "");
        }
    }

    public static class UserProfile extends com.vkontakte.android.UserProfile implements Parcelable {
        public static final Parcelable.Creator<UserProfile> CREATOR = new Parcelable.Creator<UserProfile>() { // from class: com.vkontakte.android.api.gifts.GiftsGet.UserProfile.1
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
        public boolean can_see_gifts;
        public String first_name_gen;

        public UserProfile(Parcel in) {
            super(in);
            this.can_see_gifts = in.readByte() == 1;
            this.first_name_gen = in.readString();
        }

        public UserProfile(JSONObject o) throws JSONException {
            super(o);
            this.can_see_gifts = o.optInt("can_see_gifts") == 1;
            this.first_name_gen = o.optString("first_name_gen");
        }

        @Override // com.vkontakte.android.UserProfile, android.os.Parcelable
        public void writeToParcel(Parcel p, int arg1) {
            super.writeToParcel(p, arg1);
            p.writeByte((byte) (this.can_see_gifts ? 1 : 0));
            p.writeString(this.first_name_gen);
        }
    }
}
