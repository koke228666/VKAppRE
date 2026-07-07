package com.vkontakte.android.api.pages;

import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class NotesGetById extends APIRequest<NotesGetById.Result> {
    Callback callback;

    public static class Result {
        public String title;
        public String url;
    }

    public NotesGetById(int oid, int nid) {
        super("notes.getById");
        param("owner_id", oid).param("note_id", nid);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            Result res = new Result();
            res.url = o.getJSONObject("response").optString("view_url");
            res.title = o.getJSONObject("response").optString("title");
            return res;
        } catch (Exception e) {
            return null;
        }
    }
}
