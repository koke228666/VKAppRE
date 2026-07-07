package com.vkontakte.android.api.store;

import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.data.StickerPack;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class StoreGetCatalog extends APIRequest<StoreGetCatalog.Result> {

    public static class Banner {
        public String[] images;
        public StickerPack pack;
        public String sectionName;
    }

    public static class Result {
        public List<Banner> banners;
        public List<Section> sections;
    }

    public static class Section {
        public String name;
        public String title;
    }

    public StoreGetCatalog() {
        super("store.getCatalog");
        param("type", "stickers");
        param("merchant", "google");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject r) throws Exception {
        Result res = new Result();
        res.sections = new ArrayList();
        res.banners = new ArrayList();
        JSONArray jbanners = r.getJSONObject("response").getJSONArray("banners");
        for (int i = 0; i < jbanners.length(); i++) {
            JSONObject jb = jbanners.getJSONObject(i);
            Banner b = new Banner();
            b.images = new String[]{jb.getString("photo_480"), jb.getString("photo_960"), jb.getString("photo_640"), jb.getString("photo_1280")};
            if ("section".equals(jb.getString("type"))) {
                b.sectionName = jb.getString("section");
            } else if ("stock_item".equals(jb.getString("type"))) {
                b.pack = new StickerPack(jb.getJSONObject("stock_item").getJSONObject("product"));
                b.pack.fillExtended(jb.getJSONObject("stock_item"));
            }
            res.banners.add(b);
        }
        JSONArray jsections = r.getJSONObject("response").getJSONArray("sections");
        for (int i2 = 0; i2 < jsections.length(); i2++) {
            JSONObject js = jsections.getJSONObject(i2);
            Section s = new Section();
            s.name = js.getString("name");
            s.title = js.getString("title");
            res.sections.add(s);
        }
        return res;
    }
}
