package com.vkontakte.android.api.gifts;

import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;
import android.support.annotation.Nullable;
import com.facebook.AppEventsConstants;
import com.google.android.gms.common.GooglePlayServicesUtil;
import com.vkontakte.android.api.APIException;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.CatalogedGift;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class GiftsGetCatalog extends APIRequest<ArrayList<GiftsGetCatalog.GiftCategory>> {
    public GiftsGetCatalog(Context context, int user_id) {
        super("gifts.getCatalog");
        param("user_id", user_id);
        param("no_inapp", GooglePlayServicesUtil.isGooglePlayServicesAvailable(context) != 0 ? AppEventsConstants.EVENT_PARAM_VALUE_YES : AppEventsConstants.EVENT_PARAM_VALUE_NO);
        param("force_payment", 1);
    }

    @Override // com.vkontakte.android.api.APIRequest
    public ArrayList<GiftCategory> parse(JSONObject r) {
        JSONArray response = r.optJSONArray("response");
        if (response != null) {
            ArrayList<GiftCategory> result = new ArrayList<>(response.length());
            for (int i = 0; i < response.length(); i++) {
                JSONObject item = response.optJSONObject(i);
                if (item != null) {
                    result.add(new GiftCategory(item));
                }
            }
            return result;
        }
        throw new APIException(-2, "Parse error");
    }

    public static class GiftCategory implements Parcelable {
        public static final Parcelable.Creator<GiftCategory> CREATOR = new Parcelable.Creator<GiftCategory>() { // from class: com.vkontakte.android.api.gifts.GiftsGetCatalog.GiftCategory.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public GiftCategory createFromParcel(Parcel source) {
                return new GiftCategory(source);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public GiftCategory[] newArray(int size) {
                return new GiftCategory[size];
            }
        };

        @Nullable
        public Map<Integer, CatalogedGift> cache;

        @Nullable
        public List<CatalogedGift> items;
        public String name;
        private Object tag;
        public String title;

        public Object getTag() {
            return this.tag;
        }

        public void setTag(Object tag) {
            this.tag = tag;
        }

        public GiftCategory(JSONObject source) {
            this.name = source.optString("name");
            this.title = source.optString("title");
            JSONArray items = source.optJSONArray("items");
            if (items != null) {
                this.items = new ArrayList(items.length());
                this.cache = new HashMap(items.length());
                for (int i = 0; i < items.length(); i++) {
                    JSONObject item = items.optJSONObject(i);
                    if (item != null) {
                        CatalogedGift gift = new CatalogedGift(item);
                        this.items.add(gift);
                        this.cache.put(Integer.valueOf(gift.gift.id), gift);
                    }
                }
            }
        }

        @Override // android.os.Parcelable
        public int describeContents() {
            return 0;
        }

        @Override // android.os.Parcelable
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeString(this.name);
            dest.writeString(this.title);
            dest.writeInt(this.items == null ? -1 : this.items.size());
            dest.writeList(this.items);
        }

        private GiftCategory(Parcel in) {
            this.name = in.readString();
            this.title = in.readString();
            int size = in.readInt();
            if (size >= 0) {
                this.items = new ArrayList(size);
                in.readList(this.items, CatalogedGift.class.getClassLoader());
                this.cache = new HashMap(size);
                for (CatalogedGift gift : this.items) {
                    this.cache.put(Integer.valueOf(gift.gift.id), gift);
                }
            }
        }
    }
}
