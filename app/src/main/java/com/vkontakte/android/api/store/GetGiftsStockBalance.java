package com.vkontakte.android.api.store;

import com.google.android.gms.plus.PlusShare;
import com.vkontakte.android.Global;
import com.vkontakte.android.api.APIException;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.data.VKList;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class GetGiftsStockBalance extends APIRequest<GetGiftsStockBalance.Result> {
    public GetGiftsStockBalance() {
        super("execute.getGiftsStockBalance");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject r) {
        try {
            return new Result(r.getJSONObject("response"));
        } catch (JSONException e) {
            throw new APIException(-2, e.getMessage());
        }
    }

    public class Result {
        public int balance;
        public VKList<VotesProduct> products;

        public Result(JSONObject source) throws JSONException {
            JSONObject votes = source.optJSONObject("balance");
            this.balance = votes == null ? 0 : votes.optInt("votes");
            this.products = new VKList<>(source.getJSONObject("products"), VotesProduct.class);
        }
    }

    public static class VotesProduct {
        public String author;
        public boolean can_purchase;
        public String description;
        public boolean free;
        public String merchant_product_id;
        public Product product;

        public VotesProduct(JSONObject source) {
            this.product = new Product(source.optJSONObject("product"));
            this.description = source.optString(PlusShare.KEY_CONTENT_DEEP_LINK_METADATA_DESCRIPTION);
            this.author = source.optString("author");
            this.can_purchase = source.optInt("can_purchase", 0) == 1;
            this.free = source.optInt("free", 0) == 1;
            this.merchant_product_id = source.optString("merchant_product_id");
        }

        public String getDeveloperPlayload() {
            return Global.uid + ",2," + this.product.id + "," + Global.uid;
        }
    }

    public static class Product {
        public int id;
        public String title;
        public String type;
        public int votes;

        public Product(JSONObject source) {
            if (source != null) {
                this.id = source.optInt("id");
                this.type = source.optString("type");
                this.title = source.optString("title");
                this.votes = source.optInt("votes");
            }
        }
    }
}
