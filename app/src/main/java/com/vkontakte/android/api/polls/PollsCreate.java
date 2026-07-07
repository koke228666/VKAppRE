package com.vkontakte.android.api.polls;

import com.vkontakte.android.Log;
import com.vkontakte.android.PollAttachment;
import com.vkontakte.android.api.APIRequest;
import java.util.Collection;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PollsCreate extends APIRequest<PollAttachment> {
    public PollsCreate(String question, List<String> options, int oid, boolean anonym) {
        super("polls.create");
        param("question", question);
        param("is_anonymous", anonym ? 1 : 0);
        param("owner_id", oid);
        param("add_answers", new JSONArray((Collection) options).toString());
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public PollAttachment parse(JSONObject o) {
        try {
            JSONObject r = o.getJSONObject("response");
            return new PollAttachment(r.getString("question"), r.getInt("owner_id"), r.getInt("id"));
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
