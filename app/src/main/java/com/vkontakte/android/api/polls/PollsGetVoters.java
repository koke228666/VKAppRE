package com.vkontakte.android.api.polls;

import com.vkontakte.android.Global;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.ListAPIRequest;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PollsGetVoters extends ListAPIRequest<UserProfile> {
    public PollsGetVoters(int oid, int pollID, int answerID, int offset, int count) {
        super("polls.getVoters", UserProfile.class);
        param("fields", "first_name,last_name,online," + (Global.displayDensity > 1.0f ? "photo_100" : "photo_50"));
        param("owner_id", oid);
        param("poll_id", pollID);
        param("answer_ids", answerID);
        param("offset", offset);
        param("count", count);
    }

    @Override // com.vkontakte.android.api.ListAPIRequest
    protected JSONObject getArrayObject(JSONObject r) throws JSONException {
        return r.getJSONArray("response").getJSONObject(0).getJSONObject("users");
    }
}
