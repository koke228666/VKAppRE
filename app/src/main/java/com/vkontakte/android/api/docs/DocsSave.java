package com.vkontakte.android.api.docs;

import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Document;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class DocsSave extends APIRequest<Document> {
    public DocsSave(String file) {
        super("docs.save");
        param("file", file);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Document parse(JSONObject o) {
        try {
            JSONArray a = o.getJSONArray("response");
            return new Document(a.getJSONObject(0));
        } catch (Exception x) {
            Log.w("Vk", x);
            return null;
        }
    }
}
