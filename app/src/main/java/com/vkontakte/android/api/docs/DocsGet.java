package com.vkontakte.android.api.docs;

import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Document;
import com.vkontakte.android.data.VKList;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class DocsGet extends APIRequest<DocsGet.Result> {

    public static class Result {
        public boolean canAdd;
        public VKList<Document> docs;
    }

    public DocsGet(int oid, int offset, int count) {
        super("execute.getDocs");
        param("owner_id", oid).param("offset", offset).param("count", count);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            Result result = new Result();
            result.docs = new VKList<>(o.getJSONObject("response"), Document.class);
            result.canAdd = o.getJSONObject("response").optInt("can_add", 1) == 1;
            return result;
        } catch (Exception e) {
            return null;
        }
    }
}
