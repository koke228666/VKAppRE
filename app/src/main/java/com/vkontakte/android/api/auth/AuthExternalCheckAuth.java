package com.vkontakte.android.api.auth;

import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.annotations.ForceHTTPS;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
@ForceHTTPS
public class AuthExternalCheckAuth extends APIRequest {
    Callback callback;

    public interface Callback {
        void fail(int i, String str);

        void success(String str, String str2, String str3, String str4, String str5, boolean z);

        void tryLater();
    }

    public AuthExternalCheckAuth(String sid) {
        super("auth.externalCheckAuth");
        param("sid", sid);
    }

    @Override // com.vkontakte.android.api.APIRequest
    public Object parse(JSONObject o) {
        try {
            JSONObject r = o.optJSONObject("response");
            if (r == null) {
                return "";
            }
            Object[] objArr = new Object[6];
            objArr[0] = r.getString("first_name");
            objArr[1] = r.getString("last_name");
            objArr[2] = r.getString("email");
            objArr[3] = r.getString("fb_id");
            objArr[4] = r.getString("photo");
            objArr[5] = Boolean.valueOf(r.optInt("need_validate") == 1);
            return objArr;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }

    public APIRequest setCallback(Callback cb) {
        this.callback = cb;
        return this;
    }

    @Override // com.vkontakte.android.api.APIRequest
    public void invokeCallback(Object result) {
        if (this.callback != null) {
            if (result instanceof APIRequest.ErrorResponse) {
                APIRequest.ErrorResponse er = (APIRequest.ErrorResponse) result;
                this.callback.fail(er.code, er.message);
            } else if (result instanceof String) {
                this.callback.tryLater();
            } else {
                Object[] r = (Object[]) result;
                this.callback.success((String) r[0], (String) r[1], (String) r[2], (String) r[3], (String) r[4], ((Boolean) r[5]).booleanValue());
            }
        }
    }
}
