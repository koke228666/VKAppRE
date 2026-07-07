package com.vkontakte.android.api;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Build;
import android.preference.PreferenceManager;
import com.facebook.internal.ServerProtocol;
import com.google.android.gms.drive.DriveFile;
import com.squareup.okhttp.Call;
import com.squareup.okhttp.FormEncodingBuilder;
import com.squareup.okhttp.Request;
import com.squareup.okhttp.Response;
import com.vkontakte.android.AppStateTracker;
import com.vkontakte.android.CaptchaActivity;
import com.vkontakte.android.ConfirmationActivity;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImageCache;
import com.vkontakte.android.Log;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.ValidationActivity;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.annotations.ForceHTTPS;
import com.vkontakte.android.background.WorkerThread;
import com.vkontakte.android.cache.Cache;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.Semaphore;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

/* JADX INFO: loaded from: classes.dex */
public class APIController {
    public static final boolean API_DEBUG;
    public static final String API_URL;
    private static final long COUNTER_RESET_TIME = 2000;
    private static final long MAX_REQUESTS_PER_COUNT = 10;
    public static final String USER_AGENT;
    private static long counterResetTime;
    private static int requestCounter;
    private static Semaphore validation;
    private static WorkerThread reqThread = new WorkerThread("API Main Thread");
    private static WorkerThread bgThread = new WorkerThread("API Background Thread");
    static WorkerThread cancelerThread = new WorkerThread("API Canceler Thread");

    static {
        API_DEBUG = PreferenceManager.getDefaultSharedPreferences(VKApplication.context).getBoolean("__dbg_api", false) || Global.uid == 25719408;
        API_URL = PreferenceManager.getDefaultSharedPreferences(VKApplication.context).getString("apiHost", "openvk.xyz") + "/method/";
        validation = new Semaphore(1, true);
        requestCounter = 0;
        counterResetTime = System.currentTimeMillis();
        String appver = "";
        int appbuild = 0;
        try {
            PackageInfo pkgInfo = VKApplication.context.getPackageManager().getPackageInfo(VKApplication.context.getPackageName(), 0);
            appver = pkgInfo.versionName;
            appbuild = pkgInfo.versionCode;
        } catch (Exception e) {
        }
        USER_AGENT = String.format(Locale.US, "VKAndroidApp/%s-%d (Android %s; SDK %d; %s; %s %s; %s)", appver, Integer.valueOf(appbuild), Build.VERSION.RELEASE, Integer.valueOf(Build.VERSION.SDK_INT), Build.CPU_ABI, Build.MANUFACTURER, Build.MODEL, System.getProperty("user.language"));
        reqThread.start();
        bgThread.start();
        cancelerThread.start();
    }

    public static void executeRequest(APIRequest req) {
        (req.background ? bgThread : reqThread).postRunnable(new RequestRunner(req), 0);
    }

    public static JSONObject runRequest(APIRequest<?> req) {
        try {
            validation.acquire();
            validation.release();
        } catch (Exception e) {
        }
        while (requestCounter >= MAX_REQUESTS_PER_COUNT) {
            if (System.currentTimeMillis() - counterResetTime > COUNTER_RESET_TIME) {
                requestCounter = 0;
                counterResetTime = System.currentTimeMillis();
            }
            try {
                Thread.sleep(COUNTER_RESET_TIME);
            } catch (Exception e2) {
            }
        }
        requestCounter++;
        long time = System.currentTimeMillis();
        req.initTime = time;
        String url = ((PreferenceManager.getDefaultSharedPreferences(VKApplication.context).getBoolean("useHTTPS", false) || req.forceHTTPS || req.getClass().isAnnotationPresent(ForceHTTPS.class) || Global.accessToken == null) ? "https" : "http") + "://" + API_URL + req.params.get(APIRequest.REST_METHOD_BASE);
        try {
            try {
                if (Global.accessToken != null) {
                    req.params.put("access_token", Global.accessToken);
                } else {
                    req.params.put("api_id", "2274003");
                }
                FormEncodingBuilder formData = new FormEncodingBuilder();
                Set<String> e3 = req.params.keySet();
                Uri.Builder uri = API_DEBUG ? Uri.parse(url).buildUpon() : null;
                if (API_DEBUG) {
                    Log.d("vk", "=====" + req.params.get(APIRequest.REST_METHOD_BASE));
                }
                for (String key : e3) {
                    if (!key.equals(APIRequest.REST_METHOD_BASE)) {
                        if (API_DEBUG) {
                            Log.d("vk", key + "=" + req.params.get(key));
                        }
                        if (API_DEBUG) {
                            uri.appendQueryParameter(key, req.params.get(key));
                        }
                        formData.add(key, req.params.get(key));
                    }
                }
                if (API_DEBUG) {
                    Log.d("vk", "=====");
                    uri.appendQueryParameter("sig", req.getSig());
                    Log.d("vk", uri.build().toString());
                }
                if (Global.accessToken != null && Global.secret != null) {
                    String sig = req.getSig();
                    formData.add("sig", sig);
                }
                Request request = new Request.Builder().url(url).header("User-Agent", USER_AGENT).post(formData.build()).build();
                if (API_DEBUG) {
                    Log.v("vk", "[" + req.params.get(APIRequest.REST_METHOD_BASE) + "] Prepare: " + (System.currentTimeMillis() - time));
                    time = System.currentTimeMillis();
                }
                Call call = Global.httpclient.newCall(request);
                req.httpCall = call;
                Response resp = call.execute();
                if (req.isCanceled()) {
                    return null;
                }
                if (API_DEBUG) {
                    Log.v("vk", "[" + req.params.get(APIRequest.REST_METHOD_BASE) + "] Execute: " + (System.currentTimeMillis() - time));
                    time = System.currentTimeMillis();
                }
                String s = resp.body().string();
                if (API_DEBUG) {
                    Log.v("vk", "[" + req.params.get(APIRequest.REST_METHOD_BASE) + "] Receive: " + (System.currentTimeMillis() - time));
                    time = System.currentTimeMillis();
                }
                if (API_DEBUG) {
                    Log.v("vk", "Resp status=" + resp.message());
                    Log.v("vk", "Response=" + s);
                }
                req.httpCall = null;
                JSONObject obj = (JSONObject) new JSONTokener(s).nextValue();
                JSONObject error = obj.optJSONObject("error");
                if (obj.has("execute_errors")) {
                    JSONArray errs = obj.getJSONArray("execute_errors");
                    for (int i = 0; i < errs.length(); i++) {
                        JSONObject err = errs.getJSONObject(i);
                        int code = err.getInt("error_code");
                        if (code == 14 || code == 17 || code == 104) {
                            error = err;
                            break;
                        }
                    }
                }
                if (error != null) {
                    int code2 = error.getInt("error_code");
                    if (code2 == 5) {
                        if ("account.unregisterDevice".equals(req.params.get(APIRequest.REST_METHOD_BASE))) {
                            throw new APIException(0, "already unregistered");
                        }
                        if (!"account.unregisterDevice".equals(req.params.get(APIRequest.REST_METHOD_BASE))) {
                            LongPollService.onReauthError();
                        }
                        throw new APIException(0, "reauth error");
                    }
                    if (code2 == 7) {
                        return obj;
                    }
                    if (code2 == 14) {
                        if (API_DEBUG) {
                            Log.i("vk", "API captcha");
                        }
                        if (!AppStateTracker.isInBackground()) {
                            try {
                                validation.acquire();
                            } catch (Exception e4) {
                            }
                            Intent intent = new Intent(VKApplication.context, (Class<?>) CaptchaActivity.class);
                            intent.addFlags(DriveFile.MODE_READ_ONLY);
                            intent.putExtra("url", error.getString("captcha_img"));
                            VKApplication.context.startActivity(intent);
                            while (!CaptchaActivity.isReady) {
                                Thread.sleep(100L);
                            }
                            if (API_DEBUG) {
                                Log.i("vk", "Captcha activity returned with " + CaptchaActivity.isReady + ", " + CaptchaActivity.lastKey);
                            }
                            CaptchaActivity.isReady = false;
                            if (CaptchaActivity.lastKey != null) {
                                req.params.put("captcha_sid", error.getString("captcha_sid"));
                                req.params.put("captcha_key", CaptchaActivity.lastKey);
                                if (API_DEBUG) {
                                    Log.d("vk", "Resending request " + req.params.get(APIRequest.REST_METHOD_BASE));
                                }
                                validation.release();
                                return runRequest(req);
                            }
                            validation.release();
                        } else {
                            Log.w("vk", "Skipping captcha because app is in background");
                        }
                        throw new APIException(code2, error.getString("error_msg"));
                    }
                    if (code2 == 16) {
                        if (API_DEBUG) {
                            Log.w("vk", "Force HTTPS");
                        }
                        PreferenceManager.getDefaultSharedPreferences(VKApplication.context).edit().putBoolean("useHTTPS", true).commit();
                        VKApplication.context.getSharedPreferences(null, 0).edit().putBoolean("forceHTTPS", true).commit();
                        return runRequest(req);
                    }
                    if (code2 == 17) {
                        if (API_DEBUG) {
                            Log.w("vk", "Need validation");
                        }
                        if (!AppStateTracker.isInBackground()) {
                            try {
                                validation.acquire();
                            } catch (Exception e5) {
                            }
                            Intent intent2 = new Intent(VKApplication.context, (Class<?>) ValidationActivity.class);
                            intent2.addFlags(DriveFile.MODE_READ_ONLY);
                            intent2.putExtra("url", error.getString(ServerProtocol.DIALOG_PARAM_REDIRECT_URI));
                            ValidationActivity.result = 0;
                            VKApplication.context.startActivity(intent2);
                            while (ValidationActivity.result == 0) {
                                Thread.sleep(100L);
                            }
                            if (ValidationActivity.result == 2) {
                                ValidationActivity.result = 0;
                                if (API_DEBUG) {
                                    Log.i("vk", "Repeating request " + req.params.get(APIRequest.REST_METHOD_BASE));
                                }
                                validation.release();
                                return runRequest(req);
                            }
                            ValidationActivity.result = 0;
                            validation.release();
                        } else {
                            Log.w("vk", "Skipping validation because app is in background");
                        }
                        throw new APIException(code2, error.getString("error_msg"));
                    }
                    if (code2 == 24) {
                        if (API_DEBUG) {
                            Log.w("vk", "Need confirmation");
                        }
                        if (!AppStateTracker.isInBackground()) {
                            try {
                                validation.acquire();
                            } catch (Exception e6) {
                            }
                            Intent intent3 = new Intent(VKApplication.context, (Class<?>) ConfirmationActivity.class);
                            intent3.addFlags(DriveFile.MODE_READ_ONLY);
                            intent3.putExtra("confirm_text", error.getString("confirmation_text"));
                            ConfirmationActivity.ready = false;
                            VKApplication.context.startActivity(intent3);
                            while (!ConfirmationActivity.ready) {
                                Thread.sleep(100L);
                            }
                            if (ConfirmationActivity.result) {
                                req.param("confirm", 1);
                                if (API_DEBUG) {
                                    Log.i("vk", "Repeating request " + req.params.get(APIRequest.REST_METHOD_BASE));
                                }
                                validation.release();
                                return runRequest(req);
                            }
                            validation.release();
                        } else {
                            Log.w("vk", "Skipping confirmation because app is in background");
                        }
                        throw new APIException(code2, error.getString("error_msg"));
                    }
                    if (error.has("error_text")) {
                        throw new APIException(1073741824 | code2, error.getString("error_text"));
                    }
                    throw new APIException(code2, error.getString("error_msg"));
                }
                if (API_DEBUG) {
                    Log.v("vk", "[" + req.params.get(APIRequest.REST_METHOD_BASE) + "] Parse JSON: " + (System.currentTimeMillis() - time));
                    System.currentTimeMillis();
                }
                return obj;
            } catch (APIException e7) {
                return null;
            } catch (Throwable e8) {
                if (e8 instanceof OutOfMemoryError) {
                    ImageCache.clearTopLevel();
                    return runRequest(req);
                }
                Log.w("vk", e8);
                return null;
            }
        } catch (Exception e9) {
            Log.w("vk", e9);
            return null;
        }
    }

    private static class RequestRunner implements Runnable {
        APIRequest<?> r;

        public RequestRunner(APIRequest req) {
            this.r = req;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (!this.r.isCanceled()) {
                try {
                    JSONObject res = this.r.doExec();
                    if (res == null) {
                        res = APIController.runRequest(this.r);
                    }
                    final boolean networkFail = res == null;
                    final Object result = res != null ? this.r.parseResponse(res) : null;
                    if (this.r.isCanceled()) {
                        if (APIController.API_DEBUG) {
                            Log.d("vk", "Request " + this.r.params.get(APIRequest.REST_METHOD_BASE) + " was canceled");
                        }
                    } else {
                        Runnable rs = new Runnable() { // from class: com.vkontakte.android.api.APIController.RequestRunner.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (result != null) {
                                    try {
                                        if ((result instanceof APIRequest.ErrorResponse) && ((APIRequest.ErrorResponse) result).code == 14) {
                                            RequestRunner.this.r.invokeCallback(new APIRequest.ErrorResponse(14, "Flood control"));
                                        } else {
                                            RequestRunner.this.r.invokeCallback(result);
                                        }
                                    } catch (Exception x) {
                                        Log.w("vk", "Callback exception", x);
                                        RequestRunner.this.r.invokeCallback(new APIRequest.ErrorResponse(-3, "Callback invocation failed (parse error?)"));
                                    }
                                } else if (networkFail) {
                                    if (APIController.API_DEBUG) {
                                        Log.w("vk", "Request " + RequestRunner.this.r.params.get(APIRequest.REST_METHOD_BASE) + " failed with network error");
                                    }
                                    RequestRunner.this.r.invokeCallback(new APIRequest.ErrorResponse(-1, "I/O Error"));
                                } else {
                                    if (APIController.API_DEBUG) {
                                        Log.w("vk", "Request " + RequestRunner.this.r.params.get(APIRequest.REST_METHOD_BASE) + " failed with other error (malformed response?)");
                                    }
                                    RequestRunner.this.r.invokeCallback(new APIRequest.ErrorResponse(-2, "Response parse failed"));
                                }
                                if (result == null && RequestRunner.this.r.persistent) {
                                    try {
                                        JSONObject params = new JSONObject();
                                        Set<String> keys = RequestRunner.this.r.params.keySet();
                                        for (String key : keys) {
                                            if (!Arrays.asList(APIRequest.REST_METHOD_BASE, "v", "access_token", "sig").contains(key)) {
                                                params.put(key, RequestRunner.this.r.params.get(key));
                                            }
                                        }
                                        Cache.putApiRequest(RequestRunner.this.r.params.get(APIRequest.REST_METHOD_BASE), params, RequestRunner.this.r.persistentMethod, RequestRunner.this.r.persistentUserData);
                                    } catch (Exception e) {
                                    }
                                }
                                if (RequestRunner.this.r.progressDialog != null && RequestRunner.this.r.progressDialog.isShowing()) {
                                    RequestRunner.this.r.progressDialog.dismiss();
                                }
                            }
                        };
                        if (this.r.uiHandler != null) {
                            this.r.uiHandler.post(rs);
                        } else {
                            rs.run();
                        }
                    }
                } catch (Exception x) {
                    Log.w("vk", x);
                }
            }
        }
    }

    public static void runInBg(Runnable runnable) {
        bgThread.postRunnable(runnable, 0);
    }

    public static void runInBgDelayed(Runnable runnable, int delay) {
        bgThread.postRunnable(runnable, delay);
    }

    public static void runInApi(Runnable runnable) {
        reqThread.postRunnable(runnable, 0);
    }
}
