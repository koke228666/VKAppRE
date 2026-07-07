package com.vkontakte.android;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.preference.PreferenceManager;
import com.facebook.AppEventsConstants;
import com.facebook.internal.ServerProtocol;
import com.google.android.gms.drive.DriveFile;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.api.APIController;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.execute.GetWallInfo;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

/* JADX INFO: loaded from: classes.dex */
public class Auth {
    public static final String ACCOUNT_TYPE = "com.vkontakte.account";
    public static final int API_ID = 2274003;
    public static final String API_SECRET = "hHbZxrka2uZ6jB1inYsH";
    private static String captchaSid;
    public static int REAUTH_PROCESSING = 6;
    public static int REAUTH_NEED_CHECK = 5;
    public static int REAUTH_OPEN_BROWSER = 4;
    public static int REAUTH_CANCELED = 3;
    public static int REAUTH_ERROR_INCORRECT_PASSWORD = 2;
    public static int REAUTH_ERROR_NETWORK = 1;
    public static int REAUTH_SUCCESS = 0;
    public static String lastError = "";
    private static final String OAUTH_URL = "https://" + PreferenceManager.getDefaultSharedPreferences(VKApplication.context).getString("oauthHost", "oauth.vk.com") + "/token";

    public interface AuthResultReceiver {
        void authDone(int i, HashMap<String, String> map);
    }

    public static void authorizeAsync(String login, String pass, AuthResultReceiver act, HashMap<String, String> xargs) {
        authorizeAsync(login, pass, act, xargs, "password", true);
    }

    public static void authorizeAsync(final String login, final String pass, final AuthResultReceiver act, final HashMap<String, String> xargs, final String grantType, final boolean persist) {
        new Thread(new Runnable() { // from class: com.vkontakte.android.Auth.1
            @Override // java.lang.Runnable
            public void run() {
                HashMap<String, String> args = new HashMap<>();
                if (login != null && pass != null) {
                    args.put("username", login);
                    args.put("password", pass);
                    args.put("2fa_supported", AppEventsConstants.EVENT_PARAM_VALUE_YES);
                }
                if (xargs != null) {
                    args.putAll(xargs);
                }
                HashMap<String, String> out = new HashMap<>();
                int r = Auth.doAuth(grantType, args, persist, out);
                if (act != null) {
                    act.authDone(r, out);
                }
            }
        }).start();
    }

    public static void authorizeRestoreAsync(final String sid, final String code, final AuthResultReceiver act) {
        new Thread(new Runnable() { // from class: com.vkontakte.android.Auth.2
            @Override // java.lang.Runnable
            public void run() {
                HashMap<String, String> args = new HashMap<>();
                args.put("sid", sid);
                args.put("code", code);
                HashMap<String, String> out = new HashMap<>();
                int r = Auth.doAuth("restore_code", args, false, out);
                if (act != null) {
                    act.authDone(r, out);
                }
            }
        }).start();
    }

    public static boolean doReauth() {
        if (doAuth("password", null, true, null) == REAUTH_ERROR_INCORRECT_PASSWORD) {
            LongPollService.onReauthError();
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int doAuth(String grantType, HashMap<String, String> args, boolean persist, HashMap<String, String> out) {
        if (args != null) {
            try {
                if (!args.containsKey("login") || args.get("login") != null) {
                    Uri.Builder bldr = Uri.parse(OAUTH_URL).buildUpon().appendQueryParameter("grant_type", grantType).appendQueryParameter("scope", "nohttps,all").appendQueryParameter("client_id", "2274003").appendQueryParameter("client_secret", API_SECRET);
                    if (captchaSid != null) {
                        bldr.appendQueryParameter("captcha_sid", captchaSid).appendQueryParameter("captcha_key", CaptchaActivity.lastKey);
                        captchaSid = null;
                    }
                    Set<String> ks = args.keySet();
                    for (String k : ks) {
                        bldr.appendQueryParameter(k, args.get(k));
                    }
                    String url = bldr.build().toString();
                    if (APIController.API_DEBUG) {
                        Log.d("vk", "Oauth URL = " + url);
                    }
                    byte[] r = Global.getURL(url);
                    String s = new String(r, "UTF-8");
                    if (APIController.API_DEBUG) {
                        Log.d("vk", "Auth Result = " + s);
                    }
                    JSONObject jo = (JSONObject) new JSONTokener(s).nextValue();
                    if (jo != null && out != null) {
                        Iterator<String> keys = jo.keys();
                        while (keys.hasNext()) {
                            String k2 = keys.next();
                            out.put(k2, jo.getString(k2));
                        }
                    }
                    if (jo.has("error")) {
                        Log.e("vk", "Auth Error: " + jo.getString("error"));
                        lastError = jo.getString("error") + " / " + jo.optString("error_description");
                        if ("need_captcha".equals(jo.optString("error"))) {
                            captchaSid = jo.getString("captcha_sid");
                            Intent intent = new Intent(VKApplication.context, (Class<?>) CaptchaActivity.class);
                            intent.addFlags(DriveFile.MODE_READ_ONLY);
                            intent.putExtra("url", jo.getString("captcha_img"));
                            VKApplication.context.startActivity(intent);
                            while (!CaptchaActivity.isReady) {
                                Thread.sleep(100L);
                            }
                            CaptchaActivity.isReady = false;
                            if (CaptchaActivity.lastKey == null || CaptchaActivity.lastKey.length() == 0) {
                                return REAUTH_CANCELED;
                            }
                            return doAuth(grantType, args, persist, out);
                        }
                        if ("need_validation".equals(jo.optString("error"))) {
                            if (jo.has(ServerProtocol.DIALOG_PARAM_REDIRECT_URI)) {
                                out.put("url", jo.getString(ServerProtocol.DIALOG_PARAM_REDIRECT_URI));
                            }
                            if (jo.has("validation_type")) {
                                out.put("type", jo.getString("validation_type"));
                            }
                            if (jo.has("validation_sid")) {
                                out.put("sid", jo.getString("validation_sid"));
                            }
                            if (jo.has("user_info")) {
                                JSONObject info = jo.getJSONObject("user_info");
                                out.put("ext_user_name", info.getString("first_name") + " " + info.getString("last_name"));
                                out.put("ext_user_photo", info.getString("photo"));
                            }
                            if (jo.has("phone_mask")) {
                                out.put("phone", jo.getString("phone_mask"));
                            }
                            return REAUTH_OPEN_BROWSER;
                        }
                        if ("need_authcheck".equals(jo.optString("error"))) {
                            out.put("phone", jo.optString("phone_hidden"));
                            if (jo.optInt("auth_by_app") == 1) {
                                out.put("auth_by_app", AppEventsConstants.EVENT_PARAM_VALUE_YES);
                            }
                            return REAUTH_NEED_CHECK;
                        }
                        return REAUTH_ERROR_INCORRECT_PASSWORD;
                    }
                    if (jo.has("processing")) {
                        return REAUTH_PROCESSING;
                    }
                    if (jo.has("access_token")) {
                        if (jo.has("trusted_hash")) {
                            VKApplication.context.getSharedPreferences("2fa", 0).edit().putString("trusted_hash", jo.getString("trusted_hash")).commit();
                        }
                        if (setData(jo.getString("access_token"), jo.getString("secret"), jo.getInt("user_id"), persist)) {
                            return REAUTH_SUCCESS;
                        }
                    }
                }
            } catch (Exception x) {
                Log.w("vk", x);
            }
                return REAUTH_ERROR_NETWORK;
            }
        VKApplication.context.getSharedPreferences(null, 0);
        Log.i("vk", "Login/pass not available, starting AuthActivity");
        if (!AuthActivity.active) {
            Intent intent2 = new Intent(VKApplication.context, (Class<?>) AuthActivity.class);
            intent2.addFlags(DriveFile.MODE_READ_WRITE);
            VKApplication.context.startActivity(intent2);
        }
        return REAUTH_ERROR_INCORRECT_PASSWORD;
    }

    public static boolean setData(String accessToken, String secret, int userID, boolean persist) {
        boolean needCreateAccount;
        SharedPreferences prefs = VKApplication.context.getSharedPreferences(null, 0);
        boolean isReauth = false;
        if (persist && prefs.contains("reauth_uid")) {
            int ru = prefs.getInt("reauth_uid", 0);
            if (ru != userID) {
                Log.e("vk", "UserID should be " + ru + " but is " + userID + ", forcing full reauth");
                LongPollService.logOut(true, true);
                prefs.edit().remove("reauth_uid").commit();
            } else {
                isReauth = true;
            }
        }
        Global.uid = userID;
        Global.accessToken = accessToken;
        Global.secret = secret;
        Global.authOK = true;
        if (!persist) {
            return true;
        }
        if (isReauth) {
            needCreateAccount = false;
        } else {
            try {
                AccountManager am = AccountManager.get(VKApplication.context);
                Account[] acc = am.getAccountsByType(ACCOUNT_TYPE);
                if (acc.length > 0) {
                    am.removeAccount(acc[0], null, null);
                }
                needCreateAccount = true;
            } catch (Exception e) {
                needCreateAccount = false;
            }
        }
        PreferenceManager.getDefaultSharedPreferences(VKApplication.context);
        C2DM.start();
        final boolean[] result = {true};
        if (needCreateAccount) {
            new GetWallInfo(Global.uid).setCallback(new Callback<GetWallInfo.Result>() { // from class: com.vkontakte.android.Auth.3
                @Override // com.vkontakte.android.api.Callback
                public void success(GetWallInfo.Result r) {
                    SharedPreferences prefs2 = VKApplication.context.getSharedPreferences(null, 0);
                    prefs2.edit().putString("username", r.name).putString("userphoto", r.photo).putInt("usercountry", r.country).putBoolean("usersex", r.f).putInt("intro", r.intro).putBoolean("export_twitter_avail", r.exportTwi).putBoolean("export_facebook_avail", r.exportFb).putString("ads_stoplist", new JSONArray((Collection) r.adsFilter).toString()).putBoolean("allow_buy_votes", r.allowBuyVotes).putString("support_url", r.supportUrl).putBoolean("use_vigo", r.useVigo).putInt("vigo_connect_timeout", r.vigoConnectTimeout).putInt("vigo_read_timeout", r.vigoReadTimeout).commit();
                    VKApplication.context.getSharedPreferences("stickers", 0).edit().putInt("num_new", r.numNewStickers).commit();
                    try {
                        Account account = new Account(r.name, Auth.ACCOUNT_TYPE);
                        AccountManager am2 = AccountManager.get(VKApplication.context);
                        am2.addAccountExplicitly(account, null, null);
                        ContentResolver.setIsSyncable(account, "com.android.contacts", 1);
                    } catch (Exception x) {
                        Log.w("vk", x);
                    }
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse err) {
                    Log.w("vk", "Get user info FAILED!");
                    result[0] = false;
                }
            }).execSync();
        }
        if (result[0]) {
            VKApplication.context.getSharedPreferences(null, 0).edit().putInt(GiftCategoryFragment.Extra.User, Global.uid).putString("sid", Global.accessToken).putString("secret", Global.secret).putBoolean("new_auth", true).commit();
        } else {
            Global.accessToken = null;
            Global.uid = 0;
            Global.secret = null;
            Global.authOK = false;
        }
        return result[0];
    }

    public static int getCurrentSyncOption(Context context) {
        try {
            AccountManager am = AccountManager.get(VKApplication.context);
            Account[] accounts = am.getAccountsByType(ACCOUNT_TYPE);
            if (accounts.length == 0) {
                Account account = new Account(VKApplication.context.getSharedPreferences(null, 0).getString("username", ""), ACCOUNT_TYPE);
                am.addAccountExplicitly(account, null, null);
                accounts = new Account[]{account};
            }
            boolean syncEnabled = Boolean.valueOf(ContentResolver.getSyncAutomatically(accounts[0], "com.android.contacts")).booleanValue();
            SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(null, 0);
            boolean syncAll = prefs.getBoolean("sync_all", false);
            if (syncEnabled) {
                return syncAll ? 0 : 1;
            }
            return 2;
        } catch (Exception x) {
            Log.w("vk", x);
            return -1;
        }
    }

    public static boolean ensureLoggedIn(final Activity act) {
        if (Global.uid > 0) {
            return true;
        }
        new VKAlertDialog.Builder(act).setTitle(R.string.auth_required_title).setMessage(R.string.auth_required).setPositiveButton(R.string.reg_continue, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.Auth.4
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                act.startActivity(new Intent(act, (Class<?>) AuthActivity.class));
            }
        }).setNegativeButton(R.string.close, (DialogInterface.OnClickListener) null).show();
        return false;
    }
}
