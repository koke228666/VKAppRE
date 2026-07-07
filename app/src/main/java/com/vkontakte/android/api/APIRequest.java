package com.vkontakte.android.api;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import android.view.View;
import com.facebook.AppEventsConstants;
import com.facebook.internal.ServerProtocol;
import com.squareup.okhttp.Call;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.R;
import com.vkontakte.android.VKApplication;
import java.lang.reflect.Method;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class APIRequest<T> {
    public static final String REST_METHOD_BASE = "method";
    public static final int ERROR_ALBUM_ACCESS = 200;
    public static final int ERROR_ALBUM_FULL = 300;
    public static final int ERROR_APP_DISABLED = 2;
    public static final int ERROR_AUDIO_ACCESS = 201;
    public static final int ERROR_BAD_REQUEST = 8;
    public static final int ERROR_BAD_SIGNATURE = 4;
    public static final int ERROR_CALLBACK_EXCEPTION = -3;
    public static final int ERROR_CAPTCHA_NEEDED = 14;
    public static final int ERROR_CONFIRM_REQUIRED = 24;
    public static final int ERROR_FLAG_LOCALIZED = 1073741824;
    public static final int ERROR_FLOOD = 9;
    public static final int ERROR_GROUP_ACCESS = 203;
    public static final int ERROR_HTTPS_REQUIRED = 16;
    public static final int ERROR_INTERNAL = 10;
    public static final int ERROR_IO = -1;
    public static final int ERROR_MALFORMED_RESPONSE = -2;
    public static final int ERROR_METHOD_DISABLED = 23;
    public static final int ERROR_NEED_VALIDATION = 17;
    public static final int ERROR_NOT_FOUND = 104;
    public static final int ERROR_NOT_STANDALONE = 20;
    public static final int ERROR_NO_ACCESS = 15;
    public static final int ERROR_NO_METHOD = 3;
    public static final int ERROR_NO_PERMISSION = 7;
    public static final int ERROR_PARAM = 100;
    public static final int ERROR_TEST_MODE = 11;
    public static final int ERROR_TOO_MANY_REQS = 6;
    public static final int ERROR_UNKNOWN = 1;
    public static final int ERROR_USER_AUTH = 5;
    public static final int ERROR_VIDEO_ALREADY_ADDED = 800;
    protected Callback<T> callback;
    Call httpCall;
    public long initTime;
    public boolean persistent;
    public Method persistentMethod;
    public JSONObject persistentUserData;
    public Handler uiHandler;
    public HashMap<String, String> params = new HashMap<>();
    boolean forceHTTPS = false;
    private boolean cancel = false;
    ProgressDialog progressDialog = null;
    public boolean background = false;

    public APIRequest(String method) {
        this.params.put(REST_METHOD_BASE, method);
        this.params.put("v", "5.29");
        this.params.put("lang", Global.getDeviceLang());
        if (PreferenceManager.getDefaultSharedPreferences(VKApplication.context).getBoolean("useHTTPS", false)) {
            this.params.put("https", AppEventsConstants.EVENT_PARAM_VALUE_YES);
        }
    }

    private static String convert(byte[] b) {
        String ret = new String();
        for (int i = 0; i < b.length; i++) {
            char[] hex = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};
            ret = (ret + String.valueOf(hex[(b[i] & 240) >> 4])) + String.valueOf(hex[b[i] & 15]);
        }
        return ret;
    }

    public static String md5(String h) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] s = md.digest(h.getBytes("UTF-8"));
            return convert(s);
        } catch (Exception e) {
            return "";
        }
    }

    public String getSig() {
        String src = "/method/" + this.params.get(REST_METHOD_BASE) + "?";
        Set<String> e = this.params.keySet();
        ArrayList<String> parts = new ArrayList<>();
        for (String key : e) {
            if (!key.equals(REST_METHOD_BASE)) {
                parts.add(key + "=" + this.params.get(key));
            }
        }
        return md5((src + TextUtils.join("&", parts)) + Global.secret);
    }

    public APIRequest<T> param(String name, String value) {
        if (value != null) {
            this.params.put(name, value);
        }
        return this;
    }

    public APIRequest<T> param(String name, int value) {
        if (value != 0) {
            this.params.put(name, Integer.toString(value));
        }
        return this;
    }

    public APIRequest<T> params(CharSequence name, String[] values) {
        return param(name.toString(), TextUtils.join(",".intern(), values));
    }

    public APIRequest<T> params(CharSequence name, Object[] values) {
        return param(name.toString(), TextUtils.join(",".intern(), values));
    }

    public APIRequest<T> params(CharSequence name, Iterable values) {
        return param(name.toString(), TextUtils.join(",".intern(), values));
    }

    public APIRequest<T> params(CharSequence name, int[] values) {
        StringBuilder sb = new StringBuilder();
        boolean firstTime = true;
        for (int i : values) {
            if (firstTime) {
                firstTime = false;
            } else {
                sb.append(",".intern());
            }
            sb.append(i);
        }
        return param(name.toString(), sb.toString());
    }

    public APIRequest<T> forceHTTPS(boolean f) {
        this.forceHTTPS = f;
        return this;
    }

    public APIRequest<T> setBackground(boolean bg) {
        this.background = bg;
        return this;
    }

    public APIRequest<T> exec() {
        APIController.executeRequest(this);
        return this;
    }

    public APIRequest<T> exec(View v) {
        if (v != null && v.getContext() != null) {
            this.uiHandler = new Handler(v.getContext().getMainLooper());
            APIController.executeRequest(this);
        }
        return this;
    }

    public APIRequest<T> exec(Activity v) {
        if (v != null) {
            this.uiHandler = new Handler(v.getMainLooper());
            APIController.executeRequest(this);
        }
        return this;
    }

    public APIRequest<T> exec(Looper v) {
        if (v != null) {
            this.uiHandler = new Handler(v);
            APIController.executeRequest(this);
        }
        return this;
    }

    public boolean execSync() {
        JSONObject o = APIController.runRequest(this);
        if (o == null) {
            invokeCallback(new ErrorResponse(-2, "Response parse failed"));
            return false;
        }
        Object result = parseResponse(o);
        try {
            invokeCallback(result);
            if (APIController.API_DEBUG) {
                Log.v("vk", "[" + this.params.get(REST_METHOD_BASE) + "] Request done in " + (System.currentTimeMillis() - this.initTime));
            }
            return (result == null || (result instanceof ErrorResponse)) ? false : true;
        } catch (Exception e) {
            invokeCallback(new ErrorResponse(-3, "Callback invocation failed (parse error?)"));
            return false;
        }
    }

    public Object execSyncWithResult() {
        JSONObject o = APIController.runRequest(this);
        if (o == null) {
            return new ErrorResponse(-2, "Response parse failed");
        }
        Object response = parseResponse(o);
        if (APIController.API_DEBUG) {
            Log.v("vk", "[" + this.params.get(REST_METHOD_BASE) + "] Request done in " + (System.currentTimeMillis() - this.initTime));
            return response;
        }
        return response;
    }

    public APIRequest<T> persist(Method callback, JSONObject userdata) {
        this.persistent = true;
        this.persistentMethod = callback;
        this.persistentUserData = userdata;
        return this;
    }

    public void cancel() {
        this.cancel = true;
        if (APIController.API_DEBUG) {
            Log.i("vk", "Cancel request " + this.params.get(REST_METHOD_BASE));
        }
        if (this.httpCall != null) {
            APIController.cancelerThread.postRunnable(new Runnable() { // from class: com.vkontakte.android.api.APIRequest.1
                @Override // java.lang.Runnable
                public void run() {
                    if (APIRequest.this.httpCall != null) {
                        APIRequest.this.httpCall.cancel();
                        APIRequest.this.httpCall = null;
                    }
                }
            }, 0);
        }
    }

    protected JSONObject doExec() {
        return null;
    }

    /* JADX WARN: Multi-variable type inference failed */
    @SuppressWarnings("unchecked")
    public T parse(JSONObject jSONObject) throws Exception {
        return (T) jSONObject;
    }

    Object parseResponse(JSONObject r) {
        Object errorResponse;
        try {
            if (this.cancel) {
                errorResponse = null;
            } else if (r == null) {
                errorResponse = new ErrorResponse(-1, "I/O error");
            } else if (!r.has("response") && r.has("error")) {
                errorResponse = r.getJSONObject("error").has("error_text") ? new ErrorResponse(r.getJSONObject("error").getInt("error_code") | ERROR_FLAG_LOCALIZED, r.getJSONObject("error").getString("error_text")) : new ErrorResponse(r.getJSONObject("error").getInt("error_code"), r.getJSONObject("error").getString("error_msg"));
            } else {
                long time = System.currentTimeMillis();
                errorResponse = parse(r);
                if (APIController.API_DEBUG) {
                    Log.v("vk", "[" + this.params.get(REST_METHOD_BASE) + "] Parse Data: " + (System.currentTimeMillis() - time));
                    System.currentTimeMillis();
                }
            }
            return errorResponse;
        } catch (Exception x) {
            Log.w("vk", x);
            if (x instanceof APIException) {
                return new ErrorResponse(((APIException) x).code, ((APIException) x).descr);
            }
            return new ErrorResponse(-2, "Parse error");
        }
    }

    public void invokeCallback(Object result) {
        if (this.callback != null) {
            if (result instanceof ErrorResponse) {
                this.callback.fail((ErrorResponse) result);
            } else {
                this.callback.success((T) result);
            }
        }
    }

    public boolean isCanceled() {
        return this.cancel;
    }

    public APIRequest<T> wrapProgress(Context context) {
        return wrapProgress(context, R.string.loading, true, false);
    }

    public APIRequest<T> wrapProgress(Context context, int strRes, boolean cancelable, boolean cancelByClick) {
        this.progressDialog = new ProgressDialog(context);
        this.progressDialog.setMessage(context.getResources().getString(strRes));
        this.progressDialog.setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.api.APIRequest.2
            @Override // android.content.DialogInterface.OnCancelListener
            public void onCancel(DialogInterface dialog) {
                APIRequest.this.cancel();
            }
        });
        this.progressDialog.setCancelable(cancelable);
        this.progressDialog.setCanceledOnTouchOutside(cancelByClick);
        this.progressDialog.show();
        if (Build.VERSION.SDK_INT < 21) {
            this.progressDialog.getWindow().setBackgroundDrawableResource(R.drawable.transparent);
        }
        return this;
    }

    public APIRequest<T> setCallback(Callback<T> callback) {
        this.callback = callback;
        return this;
    }

    public static class ErrorResponse {
        public int code;
        public String message;

        public ErrorResponse(int code, String msg) {
            this.code = code;
            this.message = msg;
        }

        public String toString() {
            return "ErrorResponse{message='" + this.message + "', code=" + this.code + '}';
        }
    }

    public static class Result {
        public String b;
    }
}
