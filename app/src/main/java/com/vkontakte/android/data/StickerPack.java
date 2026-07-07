package com.vkontakte.android.data;

import com.google.android.gms.plus.PlusShare;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.StickerAttachment;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class StickerPack {
    public static final int STATE_CONFIRMED = 2;
    public static final int STATE_DOWNLOADED = 4;
    public static final int STATE_INACTIVE = 5;
    public static final int STATE_NOT_OWNED = 0;
    public static final int STATE_OWNED = 3;
    public static final int STATE_PAID = 1;
    public static final int STATE_PROMOTED = 6;
    public static final int STATE_UNAVAILABLE = 7;
    public String author;
    public String background;
    public String baseURL;
    public int count;
    public String description;
    public String downloadLink;
    public int id;
    public List<Integer> ids;
    public boolean isNew;
    public boolean payFromBalance;
    public ArrayList<String> previews;
    public String price;
    public int priceVotes;
    public int state;
    public ArrayList<StickerAttachment> stickers;
    public String stickersBaseURL;
    public String storeID;
    public String[] tabletPreviews;
    public String thumb;
    public String title;

    public StickerPack() {
    }

    public StickerPack(JSONObject o) {
        try {
            this.id = o.getInt("id");
            this.title = o.getString("title");
            this.downloadLink = o.getString("base_url") + "content.zip";
            this.ids = new ArrayList();
            JSONArray jids = o.getJSONObject("stickers").getJSONArray("sticker_ids");
            this.count = jids.length();
            for (int i = 0; i < jids.length(); i++) {
                this.ids.add(Integer.valueOf(jids.getInt(i)));
            }
            boolean purchased = o.getInt("purchased") == 1;
            boolean active = o.getInt("active") == 1;
            boolean promoted = o.optInt("promoted") == 1;
            this.baseURL = o.getString("base_url");
            this.stickersBaseURL = o.getJSONObject("stickers").getString("base_url");
            if (purchased) {
                if (active) {
                    this.state = Stickers.getPackState(this.id);
                    if (this.state != 4) {
                        this.state = 3;
                    }
                } else {
                    this.state = 5;
                }
            } else if (promoted) {
                this.state = 6;
            }
            Log.i("vk", this.title + ", state=" + this.state);
        } catch (Exception x) {
            Log.w("vk", x);
        }
    }

    public void fillExtended(JSONObject jp) {
        try {
            this.description = jp.getString(PlusShare.KEY_CONTENT_DEEP_LINK_METADATA_DESCRIPTION);
            this.background = jp.getString("background");
            boolean purchased = jp.getJSONObject("product").optInt("purchased") == 1;
            boolean free = jp.optInt("free", 1) == 1;
            if (!purchased && !free) {
                this.storeID = jp.optString("merchant_product_id");
            }
            if ("balance".equals(jp.optString("payment_type"))) {
                this.payFromBalance = true;
                this.price = jp.getString("price_str");
                this.priceVotes = jp.getInt("price");
            }
            this.thumb = jp.getString("photo_" + (Global.displayDensity > 1.0f ? 140 : 70));
            this.isNew = jp.optInt("new") == 1;
            this.author = jp.getString("author");
            this.previews = new ArrayList<>();
            JSONArray jpa = jp.getJSONArray("demo_photos_560");
            for (int j = 0; j < jpa.length(); j++) {
                this.previews.add(jpa.getString(j));
            }
            this.tabletPreviews = new String[]{jp.getString("photo_296"), jp.getString("photo_592")};
        } catch (Exception x) {
            Log.w("vk", x);
        }
    }
}
