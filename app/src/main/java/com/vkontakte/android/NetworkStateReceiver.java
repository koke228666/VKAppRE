package com.vkontakte.android;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.preference.PreferenceManager;
import android.util.DisplayMetrics;
import com.facebook.AppEventsConstants;
import com.facebook.internal.ServerProtocol;
//import com.google.android.gcm.GCMRegistrar;
import com.google.android.gms.drive.DriveFile;
import com.google.android.gms.games.GamesStatusCodes;
import com.vkontakte.android.api.APIController;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.account.C2DMRegisterDevice;
import com.vkontakte.android.api.execute.GetWallInfo;
import com.vkontakte.android.cache.Cache;
import com.vkontakte.android.data.Analytics;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.data.Groups;
import com.vkontakte.android.data.Messages;
import com.vkontakte.android.data.PersistentAPIRequest;
import com.vkontakte.android.data.Stickers;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import org.acra.ErrorReporter;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class NetworkStateReceiver extends BroadcastReceiver {
    public static final String ACTION_GROUPS_UPDATED = "com.vkontakte.android.GROUPS_UPDATED";
    private static final int TYPE_UPDATE_PERIOD = 10000;
    public static boolean isConnected = false;
    public static boolean userInfoUpdated = false;
    private static int tries = 5;
    private static final int[] sl = {1500, 3000, GamesStatusCodes.STATUS_MULTIPLAYER_ERROR_CREATION_NOT_ALLOWED, 12000, 24000};
    public static boolean disableBigImages = false;
    private static long lastUpdatedType = 0;
    private static String currentNetworkType = null;
    private static final String[] highSpeedTypes = {"3g", "lte", "wifi", "ethernet"};
    private static final List<String> FORCED_SYSTEM_APPS = Arrays.asList(BuildConfig.APPLICATION_ID, "com.instagram.android", "com.facebook.katana", "com.facebook.orca");

    static /* synthetic */ int access$410() {
        int i = tries;
        tries = i - 1;
        return i;
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if ("android.intent.action.TIME_SET".equals(intent.getAction())) {
            updateUserInfo(context);
            return;
        }
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        Intent bdIntent = new Intent(context, (Class<?>) BirthdayBroadcastReceiver.class);
        PendingIntent pbIntent = PendingIntent.getBroadcast(context, 0, bdIntent, 134217728);
        AlarmManager as = (AlarmManager) context.getSystemService("alarm");
        if (prefs.getBoolean("notifyBDays", true)) {
            Calendar c = Calendar.getInstance();
            c.set(5, c.get(5) + 1);
            c.set(11, 4);
            c.set(12, 0);
            c.set(13, 0);
            c.set(14, 0);
            as.setRepeating(1, c.getTimeInMillis(), 86400000L, pbIntent);
        } else {
            as.cancel(pbIntent);
        }
        if ("android.net.conn.CONNECTIVITY_CHANGE".equals(intent.getAction())) {
            boolean _isConnected = !intent.getBooleanExtra("noConnectivity", false) && isConnected();
            currentNetworkType = getNetworkType();
            if (APIController.API_DEBUG) {
                Log.i("vk", "!!!!!!!!!! NETWORK CHANGED to " + currentNetworkType);
            }
            LongPollService.doBroadcastStateChanged();
            if (isConnected != _isConnected) {
                isConnected = _isConnected;
                if (isConnected) {
                    context.sendBroadcast(new Intent(Stickers.ACTION_STICKERS_UPDATED));
                    if (Global.longPoll == null && AppStateTracker.getCurrentActivity() != null) {
                        Intent lintent = new Intent(VKApplication.context, (Class<?>) LongPollService.class);
                        VKApplication.context.startService(lintent);
                    }
                    if (context.getSharedPreferences(null, 0).contains("need_update_gcm")) {
                        new C2DMRegisterDevice(context.getSharedPreferences(null, 0).getString("need_update_gcm", null)).setCallback(new ResultlessCallback((Context) null) { // from class: com.vkontakte.android.NetworkStateReceiver.1
                            @Override // com.vkontakte.android.api.ResultlessCallback
                            public void success() {
                                VKApplication.context.getSharedPreferences(null, 0).edit().remove("need_update_gcm").commit();
                            }
                        }).exec();
                    }
                    Log.i("vk", "Before update info");
                    updateInfo(context);
                    ArrayList<Message> resend = Cache.getResendableMessages();
                    Log.i("vk", "Before resend " + resend);
                    for (Message m : resend) {
                        Message msg = Messages.send(m.peer, m.text, m.attachments, m.fwdMessages, m.id);
                        Messages.add(msg, null, null);
                        Intent b = new Intent(LongPollService.ACTION_MESSAGE_DELETED);
                        b.putExtra(LongPollService.EXTRA_MSG_ID, m.id);
                        context.sendBroadcast(b, "com.vkontakte.android.permission.ACCESS_DATA");
                        Intent b2 = new Intent(LongPollService.ACTION_NEW_MESSAGE);
                        b2.putExtra(LongPollService.EXTRA_PEER_ID, msg.peer);
                        b2.putExtra(LongPollService.EXTRA_MESSAGE, msg);
                        context.sendBroadcast(b2, "com.vkontakte.android.permission.ACCESS_DATA");
                    }
                    if (context.getSharedPreferences(null, 0).contains("pending_msg_notification")) {
                        GCMBroadcastReceiver.updateStateAndShowNotification(context.getSharedPreferences(null, 0).getInt("pending_msg_notification", 0));
                    }
                    new Thread(new Runnable() { // from class: com.vkontakte.android.NetworkStateReceiver.2
                        @Override // java.lang.Runnable
                        public void run() {
                            while (true) {
                                try {
                                    final PersistentAPIRequest preq = Cache.getApiRequest();
                                    Log.d("vk", "Got api req: " + preq);
                                    if (preq != null) {
                                        final APIRequest<JSONObject> req = new APIRequest<>(preq.method);
                                        if (preq.args != null) {
                                            Iterator<String> ks = preq.args.keys();
                                            while (ks.hasNext()) {
                                                String k = ks.next();
                                                req.params.put(k, preq.args.getString(k));
                                            }
                                        }
                                        req.setCallback(new Callback<JSONObject>() { // from class: com.vkontakte.android.NetworkStateReceiver.2.1
                                            @Override // com.vkontakte.android.api.Callback
                                            public void success(JSONObject r) {
                                                String m2 = req.params.get(APIRequest.REST_METHOD_BASE);
                                                if ("friends.add".equals(m2)) {
                                                    int uid = Integer.parseInt(req.params.get("user_id"));
                                                    ArrayList<Integer> uids = new ArrayList<>();
                                                    uids.add(Integer.valueOf(uid));
                                                    ArrayList<UserProfile> p = Friends.getUsersBlocking(uids);
                                                    Friends.addLocally(p.get(0));
                                                }
                                                Cache.deleteApiRequest(preq.id);
                                                if (preq.callback != null) {
                                                    try {
                                                        preq.callback.invoke(null, r, preq.userdata);
                                                    } catch (Exception x) {
                                                        Log.w("vk", x);
                                                    }
                                                }
                                            }

                                            @Override // com.vkontakte.android.api.Callback
                                            public void fail(APIRequest.ErrorResponse error) {
                                                if (error.code != 1 && error.code != 6 && error.code != 10 && error.code > 0) {
                                                    Cache.deleteApiRequest(preq.id);
                                                }
                                            }
                                        });
                                        req.execSync();
                                    } else {
                                        return;
                                    }
                                } catch (Exception x) {
                                    Log.w("vk", x);
                                    return;
                                }
                            }
                        }
                    }).start();
                    return;
                }
                return;
            }
            return;
        }
        if ("android.intent.action.TIME_SET".equals(intent.getAction()) || "android.intent.action.TIMEZONE_CHANGED".equals(intent.getAction())) {
            TimeUtils.resyncOffset();
        }
    }

    public static void updateInfo(final Context context) {
        if (!userInfoUpdated) {
            Log.v("vk", "about to update user info...");
            if (!VKApplication.context.getSharedPreferences(null, 0).contains(GiftCategoryFragment.Extra.User)) {
                Log.v("vk", "not logged in.");
                return;
            }
            if (!Global.inited) {
                DisplayMetrics metrics = context.getResources().getDisplayMetrics();
                Global.displayDensity = metrics.density;
                SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(null, 0);
                if (prefs.contains("sid")) {
                    Global.uid = prefs.getInt(GiftCategoryFragment.Extra.User, 0);
                    Global.accessToken = prefs.getString("sid", null);
                    Global.secret = prefs.getString("secret", null);
                    ErrorReporter.getInstance().putCustomData("vk_uid", Global.uid + "");
                }
                Global.inited = true;
            }
            if (!VKApplication.context.getSharedPreferences(null, 0).contains("new_auth")) {
                new Thread(new Runnable() { // from class: com.vkontakte.android.NetworkStateReceiver.3
                    @Override // java.lang.Runnable
                    public void run() {
                        Log.i("vk", "do reauth");
                        Auth.doReauth();
                        Log.i("vk", "done");
                        NetworkStateReceiver.updateUserInfo(context);
                    }
                }).start();
            } else {
                updateUserInfo(context);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void updateUserInfo(final Context context) {
        if (Global.uid > 0) {
            //new C2DMRegisterDevice(GCMRegistrar.getRegistrationId(VKApplication.context)).exec();
            new GetWallInfo(Global.uid).setCallback(new Callback<GetWallInfo.Result>() { // from class: com.vkontakte.android.NetworkStateReceiver.4
                @Override // com.vkontakte.android.api.Callback
                public void success(GetWallInfo.Result r) {
                    NetworkStateReceiver.userInfoUpdated = true;
                    SharedPreferences prefs = context.getSharedPreferences(null, 0);
                    TimeUtils.setServerTime(r.time);
                    prefs.edit().putInt("usercountry", r.country).putString("username", r.name).putString("userphoto", r.photo).putInt("time_diff", 0).putBoolean("export_twitter_avail", r.exportTwi).putBoolean("export_facebook_avail", r.exportFb).putBoolean("usersex", r.f).putInt("intro", r.intro).putString("ads_stoplist", new JSONArray((Collection) r.adsFilter).toString()).putBoolean("allow_buy_votes", r.allowBuyVotes).putString("support_url", r.supportUrl).putBoolean("use_vigo", r.useVigo).putInt("vigo_connect_timeout", r.vigoConnectTimeout).putInt("vigo_read_timeout", r.vigoReadTimeout).commit();
                    context.getSharedPreferences("stickers", 0).edit().putInt("num_new", r.numNewStickers).commit();
                    NetworkStateReceiver.updateFriendlist(context);
                    if (System.currentTimeMillis() - context.getSharedPreferences(null, 0).getLong("last_sent_apps", 0L) > 604800000) {
                        try {
                            List<PackageInfo> apps = context.getPackageManager().getInstalledPackages(0);
                            JSONArray japps = new JSONArray();
                            for (PackageInfo pkg : apps) {
                                if (pkg.applicationInfo.enabled && ((pkg.applicationInfo.flags & 1) == 0 || NetworkStateReceiver.FORCED_SYSTEM_APPS.contains(pkg.packageName))) {
                                    JSONObject ja = new JSONObject();
                                    ja.put("package", pkg.packageName);
                                    ja.put("installed", (int) (pkg.firstInstallTime / 1000));
                                    ja.put("updated", (int) (pkg.lastUpdateTime / 1000));
                                    if ((pkg.applicationInfo.flags & 1) > 0) {
                                        ja.put("system", 1);
                                    }
                                    ja.put("version", pkg.versionName);
                                    japps.put(ja);
                                }
                            }
                            new APIRequest<Boolean>("stats.trackInstalledApps") { // from class: com.vkontakte.android.NetworkStateReceiver.4.2
                                /* JADX WARN: Can't rename method to resolve collision */
                                @Override // com.vkontakte.android.api.APIRequest
                                public Boolean parse(JSONObject r2) throws Exception {
                                    return true;
                                }
                            }.param("apps", japps.toString()).setCallback(new ResultlessCallback() { // from class: com.vkontakte.android.NetworkStateReceiver.4.1
                                @Override // com.vkontakte.android.api.ResultlessCallback
                                public void success() {
                                    context.getSharedPreferences(null, 0).edit().putLong("last_sent_apps", System.currentTimeMillis()).commit();
                                }
                            }).exec();
                        } catch (Exception e) {
                        }
                    }
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse err) {
                    try {
                        Thread.sleep(NetworkStateReceiver.sl[5 - NetworkStateReceiver.tries]);
                    } catch (Exception e) {
                    }
                    NetworkStateReceiver.access$410();
                    if (NetworkStateReceiver.tries > 0) {
                        NetworkStateReceiver.updateUserInfo(context);
                    } else {
                        int unused = NetworkStateReceiver.tries = 5;
                    }
                }
            }).exec();
        }
    }

    public static void getNotifications(final Context context) {
        int last = context.getSharedPreferences(null, 0).getInt("last_get_notify", 0);
        if ((System.currentTimeMillis() / 1000) - ((long) last) >= 3600 && Global.accessToken != null) {
            try {
                boolean isSystemApp = (context.getPackageManager().getPackageInfo(context.getPackageName(), 0).applicationInfo.flags & 1) == 1;
                new APIRequest("internal.getNotifications").param("device", Build.MODEL).param("vendor", Build.MANUFACTURER).param("system", isSystemApp ? AppEventsConstants.EVENT_PARAM_VALUE_YES : AppEventsConstants.EVENT_PARAM_VALUE_NO).param("os", Build.VERSION.SDK_INT + "," + Build.VERSION.RELEASE).param("app_version", context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionCode).param("locale", System.getProperty("user.language")).param("ads_device_id", Analytics.getDeviceID()).setCallback(new Callback<JSONObject>() { // from class: com.vkontakte.android.NetworkStateReceiver.5
                    @Override // com.vkontakte.android.api.Callback
                    public void success(JSONObject o) {
                        context.getSharedPreferences(null, 0).edit().putInt("last_get_notify", (int) (System.currentTimeMillis() / 1000)).commit();
                        try {
                            JSONArray a = o.getJSONArray("response");
                            if (a.length() > 0) {
                                JSONObject nt = a.getJSONObject(a.length() - 1);
                                APIRequest.md5(nt.getString(LongPollService.EXTRA_MESSAGE));
                                Intent intent = new Intent(context, (Class<?>) NotificationActivity.class);
                                Iterator<String> keys = nt.keys();
                                while (keys.hasNext()) {
                                    String key = keys.next();
                                    intent.putExtra(key, nt.getString(key));
                                }
                                intent.addFlags(DriveFile.MODE_READ_ONLY);
                                context.startActivity(intent);
                            }
                        } catch (Exception x) {
                            Log.w("vk", x);
                        }
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse error) {
                    }
                }).exec();
            } catch (Exception e) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void updateFriendlist(Context context) {
        if (Global.uid > 0 && Global.accessToken != null) {
            Friends.reload(true);
            Groups.reload(true);
            Stickers.updateInfo(null);
        }
    }

    public static boolean isConnected() {
        ConnectivityManager cm = (ConnectivityManager) VKApplication.context.getSystemService("connectivity");
        NetworkInfo info = cm.getActiveNetworkInfo();
        return info != null && info.isConnected();
    }

    public static boolean isHighSpeed() {
        if (!PreferenceManager.getDefaultSharedPreferences(VKApplication.context).getBoolean("bigImagesMobile", true) && isMobile()) {
            return false;
        }
        if (currentNetworkType == null || System.currentTimeMillis() - lastUpdatedType > 10000) {
            currentNetworkType = getNetworkType();
        }
        for (String s : highSpeedTypes) {
            if (s.equals(currentNetworkType)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isMobile() {
        ConnectivityManager cm = (ConnectivityManager) VKApplication.context.getSystemService("connectivity");
        NetworkInfo info = cm.getActiveNetworkInfo();
        return info != null && info.getType() == 0;
    }

    public static String getNetworkType() {
        ConnectivityManager cm = (ConnectivityManager) VKApplication.context.getSystemService("connectivity");
        NetworkInfo info = cm.getActiveNetworkInfo();
        return info == null ? "none" : info.getType() == 0 ? ("GPRS".equals(info.getSubtypeName()) || "EDGE".equals(info.getSubtypeName())) ? "edge" : "LTE".equals(info.getSubtypeName()) ? "lte" : "3g" : info.getType() == 1 ? "wifi" : info.getType() == 9 ? "ethernet" : "other";
    }
}
