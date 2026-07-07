package com.vkontakte.android.api.polls;

import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.PollOption;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PollsGetById extends APIRequest {
    Callback callback;

    public interface Callback {
        void fail(int i, String str);

        void success(String str, int i, PollOption[] pollOptionArr, boolean z);
    }

    public interface ExCallback extends Callback {
        void canceled();
    }

    public PollsGetById(int ownerID, int pollID) {
        super("polls.getById");
        param("owner_id", ownerID).param("poll_id", pollID);
    }

    @Override // com.vkontakte.android.api.APIRequest
    public Object parse(JSONObject o) {
        try {
            String q = o.getJSONObject("response").getString("question");
            int ua = o.getJSONObject("response").getInt("answer_id");
            JSONArray op = o.getJSONObject("response").getJSONArray("answers");
            PollOption[] opts = new PollOption[op.length()];
            for (int i = 0; i < op.length(); i++) {
                PollOption po = new PollOption();
                po.id = op.getJSONObject(i).getInt("id");
                po.title = op.getJSONObject(i).getString("text");
                po.numVotes = op.getJSONObject(i).getInt("votes");
                po.percent = (float) op.getJSONObject(i).getDouble("rate");
                opts[i] = po;
            }
            Object[] objArr = new Object[4];
            objArr[0] = q;
            objArr[1] = Integer.valueOf(ua);
            objArr[2] = opts;
            objArr[3] = Boolean.valueOf(o.getJSONObject("response").getInt("anonymous") == 0);
            return objArr;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }

    @Override // com.vkontakte.android.api.APIRequest
    public void invokeCallback(Object result) {
        if (this.callback != null) {
            if (result instanceof APIRequest.ErrorResponse) {
                APIRequest.ErrorResponse er = (APIRequest.ErrorResponse) result;
                this.callback.fail(er.code, er.message);
            } else {
                Object[] r = (Object[]) result;
                this.callback.success((String) r[0], ((Integer) r[1]).intValue(), (PollOption[]) r[2], ((Boolean) r[3]).booleanValue());
            }
        }
    }

    @Override // com.vkontakte.android.api.APIRequest
    public void cancel() {
        super.cancel();
        if (this.callback == null || !(this.callback instanceof ExCallback)) {
            return;
        }
        ((ExCallback) this.callback).canceled();
    }

    public APIRequest setCallback(Callback cb) {
        this.callback = cb;
        return this;
    }
}
