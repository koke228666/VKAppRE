package com.vkontakte.android;

import android.accounts.AccountManager;
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.preference.PreferenceManager;
import android.provider.Settings;
import android.support.v4.app.NotificationCompat;
import android.support.v4.app.RemoteInput;
import android.support.v4.view.MotionEventCompat;
import android.text.TextUtils;
import com.facebook.AppEventsConstants;
import com.google.android.gms.drive.DriveFile;
import com.google.android.gms.gcm.GoogleCloudMessaging;
import com.squareup.okhttp.Interceptor;
import com.squareup.okhttp.OkHttpClient;
import com.squareup.okhttp.Request;
import com.squareup.okhttp.Response;
import com.vkontakte.android.api.APIController;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.APIUtils;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.account.C2DMUnregisterDevice;
import com.vkontakte.android.background.WorkerThread;
import com.vkontakte.android.cache.AddMessageAction;
import com.vkontakte.android.cache.Cache;
import com.vkontakte.android.cache.DeleteMessageAction;
import com.vkontakte.android.cache.MessagesAction;
import com.vkontakte.android.cache.ModifyMessageFlagsAction;
import com.vkontakte.android.data.Analytics;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.data.Groups;
import com.vkontakte.android.data.Messages;
import com.vkontakte.android.data.Posts;
import com.vkontakte.android.fragments.ChatFragment;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import org.acra.ACRAConstants;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

/* JADX INFO: loaded from: classes.dex */
public class LongPollService extends Service implements Runnable {
    public static final String ACTION_CHAT_CHANGED = "com.vkontakte.android.CHAT_CHANGED";
    public static final String ACTION_COUNTERS_UPDATED = "com.vkontakte.android.COUNTERS_UPDATED";
    public static final String ACTION_MESSAGE_DELETED = "com.vkontakte.android.MESSAGE_DELETED";
    public static final String ACTION_MESSAGE_RSTATE_CHANGED = "com.vkontakte.android.MESSAGE_RSTATE_CHANGED";
    public static final String ACTION_NEW_MESSAGE = "com.vkontakte.android.NEW_MESSAGE";
    public static final String ACTION_REFRESH_DIALOGS_LIST = "com.vkontakte.android.REFRESH_DIALOGS";
    public static final String ACTION_STATE_CHANGED = "com.vkontakte.android.STATE_CHANGED";
    public static final String ACTION_TYPING = "com.vkontakte.android.TYPING";
    public static final String ACTION_USER_PRESENCE = "com.vkontakte.android.USER_PRESENCE";
    public static final String ACTION_VOIP_HANGUP = "com.vkontakte.android.VOIP_HANGUP";
    private static final int EVENT_CHAT_CHANGED = 51;
    private static final int EVENT_CHAT_TYPING = 62;
    private static final int EVENT_FRIEND_OFFLINE = 9;
    private static final int EVENT_FRIEND_ONLINE = 8;
    private static final int EVENT_MSG_ADD = 4;
    private static final int EVENT_MSG_ADD_EXTENDED = 101;
    private static final int EVENT_MSG_DELETE = 0;
    private static final int EVENT_MSG_FLAG_ADD = 2;
    private static final int EVENT_MSG_FLAG_CLEAR = 3;
    private static final int EVENT_MSG_FLAG_REPLACE = 1;
    private static final int EVENT_MSG_IN_READ_UPTO = 6;
    private static final int EVENT_MSG_OUT_READ_UPTO = 7;
    private static final int EVENT_NOTIFY_SETTINGS = 114;
    private static final int EVENT_UPDATE_COUNTER = 80;
    private static final int EVENT_USER_TYPING = 61;
    private static final int EVENT_VOIP_HANGUP = 112;
    private static final int EVENT_VOIP_INCOMING = 110;
    private static final int EVENT_VOIP_REPLIED = 111;
    public static final String EXTRA_MESSAGE = "message";
    public static final String EXTRA_MSG_ID = "msg_id";
    public static final String EXTRA_PEER_ID = "peer_id";
    public static final String EXTRA_READ_STATE = "read_state";
    public static final int INTRO_IMPORT_FRIENDS = 1;
    public static final int INTRO_SUGGEST_GROUPS = 2;
    public static final int MSG_CHAT = 16;
    public static final int MSG_DELETED = 128;
    public static final int MSG_FIXED = 256;
    public static final int MSG_FRIENDS = 32;
    public static final int MSG_IMPORTANT = 8;
    public static final int MSG_MEDIA = 512;
    public static final int MSG_OUTBOX = 2;
    public static final int MSG_REPLIED = 4;
    public static final int MSG_SPAM = 64;
    public static final int MSG_UNREAD = 1;
    public static final int NOTIFY_ID_MESSAGE = 10;
    public static final int ONLINE_TYPE_ANDROID = 4;
    public static final int ONLINE_TYPE_DEFAULT = 7;
    public static final int ONLINE_TYPE_IPAD = 3;
    public static final int ONLINE_TYPE_IPHONE = 2;
    public static final int ONLINE_TYPE_MOBILE = 1;
    public static final int ONLINE_TYPE_WINDOWS8 = 6;
    public static final int ONLINE_TYPE_WINPHONE = 5;
    public static final String PERMISSION = "com.vkontakte.android.permission.ACCESS_DATA";
    public static final int STATE_CONNECTED = 3;
    public static final int STATE_CONNECTING = 2;
    public static final int STATE_UPDATING = 1;
    public static final int STATE_WAITING = 0;
    private static Timer broadcastStateTimer;
    private static OkHttpClient httpClient;
    private boolean currentIsHttps;
    private String key;
    Thread lpThread;
    Timer onlineTimer;
    private String server;
    Timer stopDelayTimer;
    private int ts;
    public static final boolean DEBUG = PreferenceManager.getDefaultSharedPreferences(VKApplication.context).getBoolean("__dbg_longpoll", false);
    public static final int[] MOBILE_ONLINE_TYPES = {1, 2, 3, 4, 5};
    public static boolean longPollRunning = false;
    public static boolean needReloadDialogs = false;
    public static boolean longPollActive = false;
    public static boolean updating = false;
    public static boolean connected = false;
    public static int numNewMessages = 0;
    public static int prevNumNewMessages = 0;
    public static int numFriendRequests = 0;
    public static int numNotifications = 0;
    public static int numGroupInvitations = 0;
    static Notification notification1 = null;
    public static Semaphore addOwnMessage = new Semaphore(1, true);
    public static Semaphore addMessage = new Semaphore(1, true);
    public static UserProfile lastMessageProfile = null;
    public static UserProfile realLastProfile = null;
    public static ArrayList<Message> sendingMessages = new ArrayList<>();
    public static ArrayList<Message> pendingReceivedMessages = new ArrayList<>();
    private boolean started = false;
    private boolean needResendOnline = false;
    private boolean newSystem = false;
    private boolean needStop = false;
    private HashMap<Long, Long> typings = new HashMap<>();
    private WorkerThread typingCancelThread = new WorkerThread("Typing");
    private Semaphore typingLock = new Semaphore(1, true);

    public static int getState() {
        if (Global.longPoll == null) {
            return 0;
        }
        if (connected) {
            return 3;
        }
        if (updating) {
            return 1;
        }
        return NetworkStateReceiver.isConnected() ? 2 : 0;
    }

    private boolean updateServerInfo() {
        try {
            if (!Global.inited) {
                Global.inited = true;
                VKApplication.context = getApplicationContext();
                SharedPreferences prefs = getSharedPreferences(null, 0);
                if (prefs.contains("sid")) {
                    Global.uid = prefs.getInt(GiftCategoryFragment.Extra.User, 0);
                    Global.accessToken = prefs.getString("sid", null);
                    Global.secret = prefs.getString("secret", null);
                }
            }
            this.server = null;
            new APIRequest("execute").param("code", "return {c:API.getCounters(),s:API.messages.getLongPollServer({use_ssl:" + (PreferenceManager.getDefaultSharedPreferences(VKApplication.context).getBoolean("useHTTPS", false) ? 1 : 0) + "}),fo:API.friends.getOnline({online_mobile:1})};").setCallback(new Callback<JSONObject>() { // from class: com.vkontakte.android.LongPollService.1
                @Override // com.vkontakte.android.api.Callback
                public void success(JSONObject r) {
                    try {
                        JSONObject o = r.getJSONObject("response").getJSONObject("s");
                        LongPollService.this.ts = o.getInt("ts");
                        LongPollService.this.key = o.getString("key");
                        LongPollService.this.server = o.getString("server");
                        LongPollService.this.currentIsHttps = PreferenceManager.getDefaultSharedPreferences(VKApplication.context).getBoolean("useHTTPS", false);
                        JSONObject o1 = r.getJSONObject("response").optJSONObject("c");
                        MenuListView.counters.clear();
                        if (o1 != null) {
                            LongPollService.this.setNumUnread(o1.optInt("messages", 0));
                            LongPollService.numFriendRequests = o1.optInt("friends");
                            LongPollService.numNotifications = o1.optInt("notifications");
                            LongPollService.numGroupInvitations = o1.optInt("groups");
                            Iterator<String> keys = o1.keys();
                            while (keys.hasNext()) {
                                String k = keys.next();
                                MenuListView.counters.put(k, Integer.valueOf(o1.optInt(k)));
                            }
                        } else {
                            LongPollService.this.setNumUnread(0);
                            LongPollService.numFriendRequests = 0;
                            LongPollService.numNotifications = 0;
                            LongPollService.numGroupInvitations = 0;
                        }
                        if (MenuListView.lastInstance != null) {
                            MenuListView.lastInstance.updateList();
                        }
                        LongPollService.this.sendBroadcast(new Intent(LongPollService.ACTION_COUNTERS_UPDATED), "com.vkontakte.android.permission.ACCESS_DATA");
                        Intent intent = new Intent(Friends.ACTION_FRIEND_REQUESTS_CHANGED);
                        LongPollService.this.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
                        JSONObject fo = r.getJSONObject("response").getJSONObject("fo");
                        JSONArray fdo = fo.getJSONArray("online");
                        JSONArray fmo = fo.getJSONArray("online_mobile");
                        ArrayList<Integer> onlines = new ArrayList<>();
                        ArrayList<Integer> mobileOnlines = new ArrayList<>();
                        for (int i = 0; i < fdo.length(); i++) {
                            onlines.add(Integer.valueOf(fdo.getInt(i)));
                        }
                        for (int i2 = 0; i2 < fmo.length(); i2++) {
                            mobileOnlines.add(Integer.valueOf(fmo.getInt(i2)));
                        }
                        Friends.setOnlines(onlines, mobileOnlines);
                    } catch (Exception x) {
                        Log.w("vk", x);
                    }
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                }
            }).execSync();
            syncStateWithServer();
            return true;
        } catch (Exception x) {
            if (DEBUG) {
                Log.w("vk", "error updating longpoll server", x);
            }
            return false;
        }
    }

    public static void syncStateWithServer() {
        if (updating) {
            if (DEBUG) {
                Log.d("vk", "already updating");
                return;
            }
            return;
        }
        int pts = VKApplication.context.getSharedPreferences("longpoll", 0).getInt("pts", 0);
        if (!NetworkStateReceiver.isConnected()) {
            Log.w("vk", "No network, won't update");
            return;
        }
        updating = true;
        try {
            broadcastStateChanged();
            Log.i("vk_longpoll", "Before get long poll history, pts=" + pts);
            if (pts <= 0) {
                Messages.reset();
                Messages.resetCache();
            } else {
                final int[] maxMid = new int[1];
                boolean r = new APIRequest("execute.getMaxMsgIdNew").setCallback(new Callback<JSONObject>() { // from class: com.vkontakte.android.LongPollService.2
                    @Override // com.vkontakte.android.api.Callback
                    public void success(JSONObject o) {
                        try {
                            maxMid[0] = o.getInt("response");
                        } catch (Exception e) {
                        }
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse error) {
                    }
                }).execSync();
                if (!r) {
                    throw new RuntimeException("Error getting max msg id");
                }
                int localMaxMid = Cache.getMaxMsgId();
                int diff = maxMid[0] - localMaxMid;
                Log.d("vk_longpoll", "Msg diff=" + diff + " [server=" + maxMid[0] + ", client=" + localMaxMid + "]");
                if (diff >= 1000 && Global.uid != 1708231) {
                    Log.d("vk_longpoll", "Too many new messages, resetting cache");
                    Messages.reset();
                    Messages.resetCache();
                    VKApplication.context.sendBroadcast(new Intent(ACTION_REFRESH_DIALOGS_LIST));
                    return;
                }
                final boolean[] sendNextRequest = {false};
                do {
                    int pts2 = VKApplication.context.getSharedPreferences("longpoll", 0).getInt("pts", 0);
                    Log.i("vk_longpoll", "Get long poll history, old ts=" + pts2);
                    new APIRequest("messages.getLongPollHistory").param("pts", pts2).param("photo_sizes", 1).param("fields", "first_name,last_name,photo_100,photo_50").param("msgs_limit", 250).param("events_limit", ACRAConstants.DEFAULT_SOCKET_TIMEOUT).setCallback(new Callback<JSONObject>() { // from class: com.vkontakte.android.LongPollService.3
                        @Override // com.vkontakte.android.api.Callback
                        public void success(JSONObject o) {
                            int uid;
                            try {
                                ArrayList<Integer> updatedIds = new ArrayList<>();
                                ArrayList<Integer> markedAsRead = new ArrayList<>();
                                ArrayList<Integer> markedAsUnread = new ArrayList<>();
                                ArrayList<Integer> deleted = new ArrayList<>();
                                JSONObject o2 = o.getJSONObject("response");
                                HashMap<Integer, String> names = new HashMap<>();
                                HashMap<Integer, String> photos = new HashMap<>();
                                JSONArray profiles = o2.getJSONArray("profiles");
                                ArrayList<UserProfile> users = new ArrayList<>();
                                for (int i = 0; i < profiles.length(); i++) {
                                    JSONObject jp = profiles.getJSONObject(i);
                                    names.put(Integer.valueOf(jp.getInt("id")), jp.getString("first_name") + " " + jp.getString("last_name"));
                                    photos.put(Integer.valueOf(jp.getInt("id")), jp.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50"));
                                    UserProfile p = new UserProfile();
                                    p.uid = jp.getInt("id");
                                    p.firstName = jp.getString("first_name");
                                    p.lastName = jp.getString("last_name");
                                    p.fullName = p.firstName + " " + p.lastName;
                                    p.photo = jp.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                                    users.add(p);
                                }
                                JSONArray jchats = o2.optJSONArray("chats");
                                if (jchats != null) {
                                    for (int i2 = 0; i2 < jchats.length(); i2++) {
                                        JSONObject jc = jchats.getJSONObject(i2);
                                        UserProfile c = new UserProfile();
                                        c.uid = 2000000000 + jc.getInt("id");
                                        c.fullName = jc.getString("title");
                                        c.online = jc.getInt("admin_id");
                                        if (jc.has("photo_50")) {
                                            c.photo = jc.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                                        } else {
                                            ArrayList<String> ph = new ArrayList<>();
                                            ph.add("M");
                                            JSONArray act = jc.getJSONArray("users");
                                            ArrayList<Integer> needUsers = new ArrayList<>();
                                            for (int j = 0; j < Math.min(act.length(), 5); j++) {
                                                needUsers.add(Integer.valueOf(act.getInt(j)));
                                            }
                                            ArrayList<UserProfile> u = Friends.getUsersBlocking(needUsers);
                                            for (UserProfile p2 : u) {
                                                if (p2.uid != Global.uid && !ph.contains(p2.photo)) {
                                                    ph.add(p2.photo);
                                                    if (ph.size() == 5) {
                                                        break;
                                                    }
                                                }
                                            }
                                            c.photo = TextUtils.join("|", ph);
                                        }
                                        names.put(Integer.valueOf(c.uid), c.fullName);
                                        photos.put(Integer.valueOf(c.uid), c.photo);
                                        if (LongPollService.DEBUG) {
                                            Log.d("vk", "Will update chat " + c);
                                        }
                                        users.add(c);
                                    }
                                }
                                Cache.updatePeers(users, false);
                                JSONArray jmsgs = APIUtils.unwrapArray(o2, "messages").array;
                                HashMap<Integer, Message> msgs = new HashMap<>();
                                for (int i3 = 0; i3 < jmsgs.length(); i3++) {
                                    JSONObject jm = jmsgs.getJSONObject(i3);
                                    Message msg = new Message(jm, names, photos);
                                    if (!names.containsKey(Integer.valueOf(msg.peer))) {
                                        throw new RuntimeException("Inconsistent response: peer " + msg.peer + " not found");
                                    }
                                    if (jm.has("push_settings")) {
                                        JSONObject jps = jm.getJSONObject("push_settings");
                                        int dnd = jps.getInt("disabled_until");
                                        if (dnd == -1) {
                                            dnd = Integer.MAX_VALUE;
                                        }
                                        boolean mute = jps.getInt("sound") != 1;
                                        Messages.setDnd(msg.peer, dnd, mute);
                                    }
                                    msgs.put(Integer.valueOf(msg.id), msg);
                                    if (msg.isServiceMessage && msg.extras.containsKey("action")) {
                                        Cache.setNeedUpdateChat(msg.peer - 2000000000);
                                        Intent intent = new Intent(LongPollService.ACTION_CHAT_CHANGED);
                                        intent.putExtra("id", msg.peer - 2000000000);
                                        VKApplication.context.sendBroadcast(intent);
                                        if (msg.extras.containsKey("action_mid") && (uid = msg.extras.getInt("action_mid")) != msg.sender) {
                                            String userNameAcc = Friends.getUsersBlocking(Arrays.asList(Integer.valueOf(uid)), 3).get(0).fullName;
                                            msg.extras.putString("action_user_name_acc", userNameAcc);
                                        }
                                    }
                                }
                                JSONArray events = o2.getJSONArray("history");
                                ArrayList<MessagesAction> actions = new ArrayList<>();
                                for (int i4 = 0; i4 < events.length(); i4++) {
                                    JSONArray event = events.getJSONArray(i4);
                                    int ev = event.getInt(0);
                                    switch (ev) {
                                        case 2:
                                            int flag = event.getInt(2);
                                            int mid = event.getInt(1);
                                            if ((flag & 1) > 0) {
                                                actions.add(new ModifyMessageFlagsAction(mid, 1, 0));
                                                if (markedAsRead.contains(Integer.valueOf(mid))) {
                                                    markedAsRead.remove(Integer.valueOf(mid));
                                                }
                                                markedAsUnread.add(Integer.valueOf(mid));
                                            } else if ((flag & 128) > 0 || (flag & 64) > 0) {
                                                actions.add(new DeleteMessageAction(mid));
                                                deleted.add(Integer.valueOf(mid));
                                            }
                                            break;
                                        case 3:
                                            int flag2 = event.getInt(2);
                                            int mid2 = event.getInt(1);
                                            if ((flag2 & 1) > 0) {
                                                actions.add(new ModifyMessageFlagsAction(mid2, 1, 1));
                                                if (markedAsUnread.contains(Integer.valueOf(mid2))) {
                                                    markedAsUnread.remove(Integer.valueOf(mid2));
                                                }
                                                markedAsRead.add(Integer.valueOf(mid2));
                                            }
                                            break;
                                        case 4:
                                            if ((event.getInt(2) & 128) == 0 && (event.getInt(2) & 64) == 0) {
                                                Message msg2 = msgs.get(Integer.valueOf(event.getInt(1)));
                                                actions.add(new AddMessageAction(msg2));
                                                if (!updatedIds.contains(Integer.valueOf(msg2.peer))) {
                                                    updatedIds.add(Integer.valueOf(msg2.peer));
                                                }
                                            }
                                            break;
                                        case 6:
                                        case 7:
                                            actions.add(new ModifyMessageFlagsAction(event.getInt(2), 1, 1, ev == 6, event.getInt(1)));
                                            break;
                                    }
                                }
                                if (actions.size() > 0) {
                                    Messages.applyActions(actions);
                                }
                                int pts3 = o2.getInt("new_pts");
                                if (VKApplication.context.getSharedPreferences("longpoll", 0).getInt("pts", 0) == 0) {
                                    sendNextRequest[0] = false;
                                    return;
                                }
                                if (pts3 > 0) {
                                    VKApplication.context.getSharedPreferences("longpoll", 0).edit().putInt("pts", pts3).commit();
                                }
                                sendNextRequest[0] = o2.optInt("more") == 1;
                                Log.d("vk_longpoll", "More=" + sendNextRequest[0]);
                                Intent intent2 = new Intent(LongPollService.ACTION_REFRESH_DIALOGS_LIST);
                                intent2.putExtra("reload_chats", updatedIds);
                                intent2.putExtra("marked_as_read", markedAsRead);
                                intent2.putExtra("marked_as_unread", markedAsUnread);
                                intent2.putExtra("deleted", deleted);
                                VKApplication.context.sendBroadcast(intent2);
                            } catch (Exception x) {
                                Log.w("vk_longpoll", "get long poll history failed!", x);
                                throw new RuntimeException("Error getting longpoll history", x);
                            }
                        }

                        @Override // com.vkontakte.android.api.Callback
                        public void fail(APIRequest.ErrorResponse error) {
                            if (error.code == 6) {
                                try {
                                    Thread.sleep(2000L);
                                } catch (Exception e) {
                                }
                                sendNextRequest[0] = true;
                            }
                            if (error.code == -1) {
                                return;
                            }
                            Log.e("vk_longpoll", "GET LONG POLL HISTORY FAILED " + error);
                            throw new RuntimeException("Error getting longpoll history " + error);
                        }
                    }).execSync();
                } while (sendNextRequest[0]);
                Log.i("vk_longpoll", "Get long poll hisrory done.");
            }
            updating = false;
            broadcastStateChanged();
        } finally {
            updating = false;
        }
    }

    public static synchronized void broadcastStateChanged() {
        if (broadcastStateTimer != null) {
            try {
                broadcastStateTimer.cancel();
            } catch (Exception e) {
            }
            broadcastStateTimer = null;
        }
        broadcastStateTimer = new Timer();
        broadcastStateTimer.schedule(new TimerTask() { // from class: com.vkontakte.android.LongPollService.4
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                LongPollService.doBroadcastStateChanged();
                Timer unused = LongPollService.broadcastStateTimer = null;
            }
        }, 200L);
    }

    public static void doBroadcastStateChanged() {
        int state = getState();
        if (DEBUG) {
            Log.i("vk_longpoll", "STATE " + state);
        }
        Intent intent = new Intent(ACTION_STATE_CHANGED);
        intent.putExtra("state", state);
        VKApplication.context.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
    }

    public void setNumUnread(int n) {
        numNewMessages = n;
        updateTabBadge();
        if (numNewMessages == 0) {
            NotificationManager mgr = (NotificationManager) getSystemService("notification");
            mgr.cancel(10);
        }
    }

    private void start() {
        Log.d("vk_longpoll", "started = " + this.started);
        if (!this.started) {
            Thread thread = new Thread(this);
            this.lpThread = thread;
            thread.start();
            this.started = true;
            broadcastStateChanged();
        }
    }

    private void stop() {
        this.needStop = true;
        if (this.onlineTimer != null) {
            this.onlineTimer.cancel();
        }
        stopSelf();
        Global.longPoll = null;
    }

    public static void updateCounters() {
        if (VKApplication.context.getSharedPreferences(null, 0).contains(GiftCategoryFragment.Extra.User)) {
            new APIRequest("execute.getCountersAndInfo").setCallback(new Callback<JSONObject>() { // from class: com.vkontakte.android.LongPollService.5
                @Override // com.vkontakte.android.api.Callback
                public void success(JSONObject o) {
                    try {
                        JSONObject r = o.optJSONObject("response");
                        if (r == null) {
                            r = new JSONObject();
                        }
                        int numReqs = r.optInt("friends", 0);
                        if (numReqs != LongPollService.numFriendRequests) {
                            LongPollService.numFriendRequests = numReqs;
                            Intent intent = new Intent(Friends.ACTION_FRIEND_REQUESTS_CHANGED);
                            VKApplication.context.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
                        }
                        LongPollService.numNotifications = r.optInt("notifications", 0);
                        LongPollService.numGroupInvitations = r.optInt("groups", 0);
                        int numMsgs = r.optInt("messages", 0);
                        if (numMsgs != LongPollService.numNewMessages) {
                            LongPollService.needReloadDialogs = true;
                            VKApplication.context.sendBroadcast(new Intent(LongPollService.ACTION_REFRESH_DIALOGS_LIST), "com.vkontakte.android.permission.ACCESS_DATA");
                            LongPollService.numNewMessages = numMsgs;
                        }
                        MenuListView.counters.clear();
                        Iterator<String> keys = r.keys();
                        while (keys.hasNext()) {
                            String k = keys.next();
                            MenuListView.counters.put(k, Integer.valueOf(r.optInt(k)));
                        }
                        if (MenuListView.lastInstance != null) {
                            MenuListView.lastInstance.updateList();
                        }
                        VKApplication.context.getSharedPreferences(null, 0).edit().putBoolean("forceHTTPS", r.optInt("https_required") == 1).commit();
                        if (r.optInt("https_required") == 1) {
                            PreferenceManager.getDefaultSharedPreferences(VKApplication.context).edit().putBoolean("useHTTPS", true).commit();
                        }
                        VKApplication.context.getSharedPreferences(null, 0).edit().putInt("intro", r.getInt("intro")).commit();
                        VKApplication.context.sendBroadcast(new Intent(LongPollService.ACTION_COUNTERS_UPDATED), "com.vkontakte.android.permission.ACCESS_DATA");
                    } catch (Exception x) {
                        Log.w("vk", x);
                    }
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                }
            }).exec();
        }
    }

    private void processClearFlags(int mid, int uid, int mask) {
        if ((mask & 1) > 0 && !this.newSystem) {
            Intent intent = new Intent(ACTION_MESSAGE_RSTATE_CHANGED);
            intent.putExtra(EXTRA_MSG_ID, mid);
            intent.putExtra(EXTRA_READ_STATE, true);
            sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
            Messages.setReadState(mid, true);
            if (0 == 0 && uid != Global.uid && !this.newSystem) {
                numNewMessages--;
                if (numNewMessages < 0) {
                    numNewMessages = 0;
                }
                if (numNewMessages == 0) {
                    NotificationManager mgr = (NotificationManager) getSystemService("notification");
                    mgr.cancel(10);
                    sendBroadcast(new Intent(ACTION_COUNTERS_UPDATED), "com.vkontakte.android.permission.ACCESS_DATA");
                }
            }
        }
        if ((mask & 128) > 0 || (mask & 64) > 0) {
            APIRequest getMsg = new APIRequest("messages.getById");
            getMsg.param("message_ids", mid).param("photo_sizes", 1).param("fields", "first_name,last_name,photo_100,photo_50");
            JSONObject res = APIController.runRequest(getMsg);
            if (res != null && res.has("response")) {
                try {
                    JSONObject jmsg = APIUtils.unwrapArray(res, "response").array.getJSONObject(0);
                    Message msg = new Message(jmsg);
                    Intent intent2 = new Intent(ACTION_NEW_MESSAGE);
                    if (msg.extras != null && msg.extras.containsKey("action_mid")) {
                        int actMid = msg.extras.getInt("action_mid", 0);
                        ArrayList<UserProfile> users = Friends.getUsersBlocking(Arrays.asList(Integer.valueOf(actMid)), 3);
                        intent2.putExtra("action_user_name_acc", users.get(0).fullName);
                        msg.extras.putString("action_user_name_acc", users.get(0).fullName);
                    }
                    ArrayList<Integer> needUsers = new ArrayList<>();
                    needUsers.add(Integer.valueOf(msg.sender));
                    UserProfile senderProfile = Friends.getUsersBlocking(needUsers).get(0);
                    intent2.putExtra("sender_profile", senderProfile);
                    intent2.putExtra(EXTRA_PEER_ID, msg.peer);
                    intent2.putExtra(EXTRA_MESSAGE, msg);
                    intent2.putExtra("is_out", msg.out);
                    intent2.putExtra("sender_photo", senderProfile.photo);
                    UserProfile peerProfile = null;
                    if (msg.peer < 2000000000) {
                        ArrayList<UserProfile> pp = Friends.getUsersBlocking(Arrays.asList(Integer.valueOf(msg.peer)));
                        UserProfile peerProfile2 = pp.get(0);
                        peerProfile = peerProfile2;
                        intent2.putExtra("peer_profile", peerProfile);
                    }
                    Messages.add(msg, peerProfile, senderProfile.photo);
                    sendBroadcast(intent2, "com.vkontakte.android.permission.ACCESS_DATA");
                    return;
                } catch (Exception x) {
                    Log.w("vk", x);
                    return;
                }
            }
            Log.w("vk_longpoll", "Error getting full message");
        }
    }

    private void processAddFlags(int mid, int uid, int mask) {
        if ((mask & 1) > 0 && !this.newSystem) {
            Intent intent = new Intent(ACTION_MESSAGE_RSTATE_CHANGED);
            intent.putExtra(EXTRA_MSG_ID, mid);
            intent.putExtra(EXTRA_READ_STATE, false);
            sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
            Messages.setReadState(mid, false);
            if (uid != Global.uid && !this.newSystem) {
                numNewMessages++;
                sendBroadcast(new Intent(ACTION_COUNTERS_UPDATED), "com.vkontakte.android.permission.ACCESS_DATA");
            }
        }
        if ((mask & 128) > 0 || (mask & 64) > 0) {
            Intent intent2 = new Intent(ACTION_MESSAGE_DELETED);
            intent2.putExtra(EXTRA_MSG_ID, mid);
            sendBroadcast(intent2, "com.vkontakte.android.permission.ACCESS_DATA");
            Messages.deleteMessageLocally(mid);
        }
    }

    private void updateTabBadge() {
        MenuListView.counters.put("messages", Integer.valueOf(numNewMessages));
        sendBroadcast(new Intent(ACTION_COUNTERS_UPDATED), "com.vkontakte.android.permission.ACCESS_DATA");
    }

    private void processOnlineChange(int uid, int online) {
        Friends.setOnlineStatus(uid, online);
        Intent intent = new Intent(ACTION_USER_PRESENCE);
        intent.putExtra(GiftCategoryFragment.Extra.User, uid);
        intent.putExtra("online", online);
        sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
    }

    private void processTyping(int peerID, int userID) {
        long id = peerID;
        if (peerID > 2000000000) {
            id |= ((long) userID) << 32;
        }
        try {
            this.typingLock.acquire();
        } catch (Exception e) {
        }
        this.typings.put(Long.valueOf(id), Long.valueOf(System.currentTimeMillis()));
        this.typingLock.release();
        this.typingCancelThread.postRunnable(new Runnable() { // from class: com.vkontakte.android.LongPollService.6
            @Override // java.lang.Runnable
            public void run() {
                try {
                    LongPollService.this.typingLock.acquire();
                } catch (Exception e2) {
                }
                Iterator<Long> keys = LongPollService.this.typings.keySet().iterator();
                while (keys.hasNext()) {
                    long k = keys.next().longValue();
                    long time = ((Long) LongPollService.this.typings.get(Long.valueOf(k))).longValue();
                    if (System.currentTimeMillis() - time > 7000) {
                        int peerID2 = (int) k;
                        int userID2 = (int) (k >> 32);
                        Intent intent = new Intent(LongPollService.ACTION_TYPING);
                        intent.putExtra(GiftCategoryFragment.Extra.User, peerID2);
                        intent.putExtra("user", userID2);
                        intent.putExtra("stop", true);
                        LongPollService.this.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
                        keys.remove();
                    }
                }
                LongPollService.this.typingLock.release();
            }
        }, 7100);
        Intent intent = new Intent(ACTION_TYPING);
        intent.putExtra(GiftCategoryFragment.Extra.User, peerID);
        intent.putExtra("user", userID);
        sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
    }

    public List<Integer> getTypings(int peer) {
        if (peer < 2000000000) {
            return (this.typings == null || !this.typings.containsKey(Long.valueOf((long) peer)) || this.typings.get(Long.valueOf((long) peer)) == null || System.currentTimeMillis() - this.typings.get(Long.valueOf((long) peer)).longValue() >= 7000) ? new ArrayList() : Arrays.asList(Integer.valueOf(peer));
        }
        try {
            this.typingLock.acquire();
        } catch (Exception e) {
        }
        Set<Long> keys = this.typings.keySet();
        ArrayList<Integer> result = new ArrayList<>();
        Iterator<Long> it2 = keys.iterator();
        while (it2.hasNext()) {
            long k = it2.next().longValue();
            long time = this.typings.get(Long.valueOf(k)).longValue();
            int peerID = (int) k;
            int userID = (int) (k >> 32);
            if (peerID == peer && System.currentTimeMillis() - time < 7000) {
                result.add(Integer.valueOf(userID));
            }
        }
        this.typingLock.release();
        return result;
    }

    @Override // java.lang.Runnable
    public void run() {
        Thread.currentThread().setName("LongPoll");
        if (!this.needStop) {
            longPollRunning = true;
            runLongPoll();
            longPollRunning = false;
            longPollActive = false;
        }
        this.lpThread = null;
        this.started = false;
    }

    private byte[] getURL(String url) {
        if (httpClient == null) {
            httpClient = new OkHttpClient();
            httpClient.setConnectTimeout(15L, TimeUnit.SECONDS);
            httpClient.setReadTimeout(40L, TimeUnit.SECONDS);
            httpClient.networkInterceptors().add(new Interceptor() { // from class: com.vkontakte.android.LongPollService.7
                @Override // com.squareup.okhttp.Interceptor
                public Response intercept(Interceptor.Chain chain) throws IOException {
                    if (!LongPollService.connected) {
                        LongPollService.connected = true;
                        LongPollService.broadcastStateChanged();
                    }
                    Request req = chain.request();
                    Response resp = chain.proceed(req);
                    return resp;
                }
            });
        }
        Request req = new Request.Builder().url(url).header("User-Agent", APIController.USER_AGENT).build();
        try {
            return httpClient.newCall(req).execute().body().bytes();
        } catch (Throwable th) {
            return null;
        }
    }

    private void processChatChanged(int chatID) {
        Cache.setNeedUpdateChat(chatID);
        Intent intent = new Intent(ACTION_CHAT_CHANGED);
        intent.putExtra("id", chatID);
        sendBroadcast(intent);
    }

    public static void processFailedMessageCallback(JSONObject res, JSONObject data) {
        if (res != null) {
            try {
                if (res.has("response")) {
                    JSONObject jmsg = APIUtils.unwrapArray(res, "response").array.getJSONObject(0);
                    Message msg = new Message(jmsg);
                    if (msg.extras.containsKey("action")) {
                        msg.isServiceMessage = true;
                    }
                    if (msg.out && !msg.isServiceMessage && sendingMessages.size() > 0) {
                        pendingReceivedMessages.add(msg);
                        return;
                    }
                    Intent intent = new Intent(ACTION_NEW_MESSAGE);
                    if (msg.extras != null && msg.extras.containsKey("action_mid")) {
                        int actMid = msg.extras.getInt("action_mid", 0);
                        ArrayList<UserProfile> users = Friends.getUsersBlocking(Arrays.asList(Integer.valueOf(actMid)), 3);
                        intent.putExtra("action_user_name_acc", users.get(0).fullName);
                        msg.extras.putString("action_user_name_acc", users.get(0).fullName);
                    }
                    if (DEBUG) {
                        Log.i("vk_longpoll", "Message: " + msg);
                    }
                    ArrayList<Integer> needUsers = new ArrayList<>();
                    needUsers.add(Integer.valueOf(msg.sender));
                    UserProfile senderProfile = Friends.getUsersBlocking(needUsers).get(0);
                    intent.putExtra("sender_profile", senderProfile);
                    intent.putExtra(EXTRA_PEER_ID, msg.peer);
                    intent.putExtra(EXTRA_MESSAGE, msg);
                    intent.putExtra("is_out", msg.out);
                    intent.putExtra("sender_photo", senderProfile.photo);
                    UserProfile peerProfile = null;
                    if (msg.peer < 2000000000) {
                        ArrayList<UserProfile> pp = Friends.getUsersBlocking(Arrays.asList(Integer.valueOf(msg.peer)));
                        UserProfile peerProfile2 = pp.get(0);
                        peerProfile = peerProfile2;
                        intent.putExtra("peer_profile", peerProfile);
                    }
                    if (msg.out && Cache.containsMessage(msg.id)) {
                        Messages.add(msg, peerProfile, senderProfile.photo);
                        return;
                    }
                    Messages.add(msg, peerProfile, senderProfile.photo);
                    VKApplication.context.sendBroadcast(intent);
                    if (msg.extras != null && msg.extras.containsKey("action")) {
                        Cache.setNeedUpdateChat(msg.peer - 2000000000);
                        Intent intent1 = new Intent(ACTION_CHAT_CHANGED);
                        intent1.putExtra("id", msg.peer - 2000000000);
                        VKApplication.context.sendBroadcast(intent1);
                        if ("chat_title_update".equals(msg.extras.getString("action"))) {
                            Cache.updateChat(msg.peer - 2000000000, msg.extras.getString("action_text"), null, null);
                        }
                    }
                }
            } catch (JSONException e) {
            }
        }
    }

    private void processMessage(int mid, int peer, int flags, int time, String text, String subject, JSONObject extra) {
        int sender;
        Message msg;
        if (DEBUG) {
            Log.i("vk_longpoll", "processMessage: id=" + mid + ", flags=" + flags + ", peer=" + peer + ", time=" + time + ", subject='" + subject + "', text='" + text + "', extra=" + extra);
        }
        boolean isOut = (flags & 2) > 0;
        if (isOut) {
            try {
                addOwnMessage.acquire();
                addOwnMessage.release();
            } catch (Exception e) {
            }
        }
        try {
            addMessage.acquire();
            addMessage.release();
        } catch (Exception e2) {
        }
        try {
            if (peer < 2000000000) {
                sender = isOut ? Global.uid : peer;
            } else {
                sender = extra.getInt("from");
            }
            long typingKey = peer > 2000000000 ? (((long) sender) << 32) | ((long) peer) : sender;
            try {
                this.typingLock.acquire();
            } catch (Exception e3) {
            }
            if (this.typings.containsKey(Long.valueOf(typingKey))) {
                this.typings.remove(Long.valueOf(typingKey));
                Intent intent = new Intent(ACTION_TYPING);
                intent.putExtra(GiftCategoryFragment.Extra.User, peer);
                intent.putExtra("user", sender);
                intent.putExtra("stop", true);
                sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
            }
            this.typingLock.release();
            if (extra != null && (extra.has("attach1_type") || extra.has("fwd") || extra.has("geo"))) {
                if (DEBUG) {
                    Log.i("vk_longpoll", "will get message " + mid + " from api");
                }
                APIRequest getMsg = new APIRequest("messages.getById");
                getMsg.param("message_ids", mid).param("photo_sizes", 1).param("fields", "first_name,last_name,photo_100,photo_50");
                try {
                    getMsg.persist(LongPollService.class.getMethod("processFailedMessageCallback", JSONObject.class, JSONObject.class), null);
                } catch (Exception e4) {
                }
                JSONObject res = APIController.runRequest(getMsg);
                if (res != null && res.has("response")) {
                    JSONObject jmsg = APIUtils.unwrapArray(res, "response").array.getJSONObject(0);
                    msg = new Message(jmsg);
                } else {
                    Log.w("vk_longpoll", "Error getting full message");
                    return;
                }
            } else {
                msg = new Message();
                msg.peer = peer;
                msg.sender = sender;
                msg.setText(text);
                msg.time = time;
                msg.id = mid;
                msg.out = isOut;
                msg.readState = false;
                if (peer > 2000000000) {
                    msg.title = subject;
                }
                if (extra != null && extra.has("source_act")) {
                    String act = extra.getString("source_act");
                    msg.extras.putString("action", act);
                    if ("chat_invite_user".equals(act) || "chat_kick_user".equals(act)) {
                        int uid = extra.getInt("source_mid");
                        msg.extras.putInt("action_mid", uid);
                    }
                    if (extra.has("source_text")) {
                        msg.extras.putString("action_text", extra.getString("source_text"));
                    }
                    if (extra.has("source_email")) {
                        msg.extras.putString("action_email", extra.getString("source_email"));
                    }
                }
            }
            if (msg.extras.containsKey("action")) {
                msg.isServiceMessage = true;
            }
            if (msg.out && !msg.isServiceMessage && sendingMessages.size() > 0) {
                pendingReceivedMessages.add(msg);
                return;
            }
            Intent intent2 = new Intent(ACTION_NEW_MESSAGE);
            if (msg.extras != null && msg.extras.containsKey("action_mid")) {
                int actMid = msg.extras.getInt("action_mid", 0);
                ArrayList<UserProfile> users = Friends.getUsersBlocking(Arrays.asList(Integer.valueOf(actMid)), 3);
                intent2.putExtra("action_user_name_acc", users.get(0).fullName);
                msg.extras.putString("action_user_name_acc", users.get(0).fullName);
            }
            if (DEBUG) {
                Log.i("vk_longpoll", "Message: " + msg);
            }
            ArrayList<Integer> needUsers = new ArrayList<>();
            needUsers.add(Integer.valueOf(sender));
            UserProfile senderProfile = Friends.getUsersBlocking(needUsers).get(0);
            if (senderProfile == null) {
                senderProfile = new UserProfile();
                senderProfile.uid = sender;
                String string = VKApplication.context.getString(R.string.loading);
                senderProfile.fullName = string;
                senderProfile.firstName = string;
                senderProfile.lastName = "";
                senderProfile.photo = "http://openvk.xyz/images/camera_100.gif";
            }
            intent2.putExtra("sender_profile", senderProfile);
            intent2.putExtra(EXTRA_PEER_ID, peer);
            intent2.putExtra(EXTRA_MESSAGE, msg);
            intent2.putExtra("is_out", isOut);
            intent2.putExtra("sender_photo", senderProfile.photo);
            UserProfile peerProfile = null;
            if (peer < 2000000000) {
                ArrayList<UserProfile> pp = Friends.getUsersBlocking(Arrays.asList(Integer.valueOf(peer)));
                UserProfile peerProfile2 = pp.get(0);
                peerProfile = peerProfile2;
                intent2.putExtra("peer_profile", peerProfile);
            }
            if (isOut && Cache.containsMessage(msg.id)) {
                Messages.add(msg, peerProfile, senderProfile.photo);
                return;
            }
            Messages.add(msg, peerProfile, senderProfile.photo);
            sendBroadcast(intent2);
            if (msg.extras != null && msg.extras.containsKey("action")) {
                Cache.setNeedUpdateChat(peer - 2000000000);
                Intent intent1 = new Intent(ACTION_CHAT_CHANGED);
                intent1.putExtra("id", msg.peer - 2000000000);
                sendBroadcast(intent1);
                if ("chat_title_update".equals(msg.extras.getString("action"))) {
                    Cache.updateChat(peer - 2000000000, msg.extras.getString("action_text"), null, null);
                }
            }
            if (!isOut) {
                if (!this.newSystem) {
                    numNewMessages++;
                    sendBroadcast(new Intent(ACTION_COUNTERS_UPDATED), "com.vkontakte.android.permission.ACCESS_DATA");
                }
                Intent intent3 = new Intent(ACTION_TYPING);
                intent3.putExtra(GiftCategoryFragment.Extra.User, peer);
                if (peer > 2000000000) {
                    intent3.putExtra("user", sender);
                }
                intent3.putExtra("stop", true);
                sendBroadcast(intent3, "com.vkontakte.android.permission.ACCESS_DATA");
                realLastProfile = senderProfile;
                String notifyText = msg.text;
                if (msg.isServiceMessage && msg.extras.containsKey("action")) {
                    notifyText = msg.getServiceMessageText(senderProfile, msg.extras.getString("action_user_name_acc"));
                }
                if (notifyText == null || notifyText.length() == 0) {
                    if (msg.attachments.size() > 0) {
                        Attachment att = msg.attachments.get(0);
                        notifyText = Attachment.getLocalizedDescription(att);
                        if (att instanceof GiftAttachment) {
                            notifyText = getResources().getString(senderProfile.f ? R.string.new_gift_notification_f : R.string.new_gift_notification_m);
                        }
                    } else if (msg.fwdMessages != null && msg.fwdMessages.size() > 0) {
                        notifyText = getResources().getQuantityString(R.plurals.num_attach_fwd_message, msg.fwdMessages.size(), Integer.valueOf(msg.fwdMessages.size()));
                    }
                }
                updateNotification(notifyText, msg.peer > 2000000000 ? subject : null, senderProfile.fullName, senderProfile.photo, true, msg.peer);
            }
        } catch (Exception x) {
            Log.w("vk_longpoll", "Error processing message", x);
        }
    }

    private void processReadUpto(int peerID, int msgID, boolean in) {
        if (!in) {
            try {
                addOwnMessage.acquire();
                addOwnMessage.release();
            } catch (Exception e) {
            }
        }
        Messages.setReadStateUpto(peerID, msgID, in);
        Intent intent = new Intent(ACTION_MESSAGE_RSTATE_CHANGED);
        intent.putExtra(EXTRA_MSG_ID, msgID);
        intent.putExtra(EXTRA_READ_STATE, true);
        intent.putExtra(EXTRA_PEER_ID, peerID);
        intent.putExtra("in", in);
        intent.putExtra("le", true);
        sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
    }

    private void processUpdateCounter(int counter) {
        if (!this.newSystem) {
            this.newSystem = true;
            getSharedPreferences("longpoll", 0).edit().putBoolean("new_system", true).commit();
        }
        setNumUnread(counter);
    }

    private void processNotifySettings(JSONObject settings) {
        try {
            int peer = settings.getInt(EXTRA_PEER_ID);
            boolean mute = settings.getInt("sound") != 1;
            int dnd = settings.getInt("disabled_until");
            SharedPreferences prefs = getSharedPreferences("notify", 0);
            if (dnd == -1) {
                dnd = Integer.MAX_VALUE;
            }
            prefs.edit().putBoolean("mute" + peer, mute).putInt("dnd" + peer, dnd).commit();
            if (peer > 2000000000) {
                Intent intent = new Intent(ACTION_CHAT_CHANGED);
                intent.putExtra("id", peer - 2000000000);
                VKApplication.context.sendBroadcast(intent);
            }
        } catch (Exception x) {
            Log.w("vk", x);
        }
    }

    private void runLongPoll() {
        Log.d("vk_longpoll", "LongPoll starting");
        if (this.onlineTimer == null) {
            startSendingOnline();
        }
        if (Global.accessToken == null || !getSharedPreferences(null, 0).contains("sid")) {
            Log.d("vk_longpoll", "No user, stopping");
            stopSelf();
            return;
        }
        int nAttempts = 0;
        int updateRetries = 0;
        boolean serverUpdateSuccess = false;
        while (!this.needStop) {
            if (this.server == null || this.key == null || !serverUpdateSuccess) {
                connected = false;
                broadcastStateChanged();
                Log.d("vk_longpoll", "no server info, force updating");
                serverUpdateSuccess = updateServerInfo();
                updateRetries++;
                if (!serverUpdateSuccess && (!NetworkStateReceiver.isConnected() || updateRetries >= 2)) {
                    stopSelf();
                    return;
                }
            } else {
                String url = (PreferenceManager.getDefaultSharedPreferences(VKApplication.context).getBoolean("useHTTPS", false) ? "https" : "http") + "://" + this.server + "?act=a_check&key=" + this.key + "&ts=" + this.ts + "&wait=25&mode=106";
                if (this.needStop) {
                    Log.d("vk_longpoll", "LongPoll STOPPED");
                    return;
                }
                byte[] rdata = getURL(url);
                if (this.needStop) {
                    Log.d("vk_longpoll", "LongPoll STOPPED");
                    return;
                }
                if (this.currentIsHttps != PreferenceManager.getDefaultSharedPreferences(VKApplication.context).getBoolean("useHTTPS", false)) {
                    Log.i("vk_longpoll", "HTTPS setting changed, updating server");
                    updateRetries = !updateServerInfo() ? updateRetries + 1 : 0;
                    if (!NetworkStateReceiver.isConnected() || updateRetries >= 2) {
                        Log.i("vk_longpoll", "No network connection, stopping longpoll");
                        stopSelf();
                        return;
                    }
                } else if (rdata == null) {
                    if (connected) {
                        connected = false;
                        broadcastStateChanged();
                    }
                    if (nAttempts >= 6) {
                        if (!NetworkStateReceiver.isConnected()) {
                            Log.i("vk_longpoll", "No network connection, stopping longpoll");
                            stopSelf();
                            return;
                        } else {
                            serverUpdateSuccess = updateServerInfo();
                            nAttempts = 0;
                            Log.w("vk_longpoll", "6 errors, reloading server info");
                        }
                    } else {
                        Log.w("vk_longpoll", "Connection error. Retry in 5 sec");
                        try {
                            Thread.sleep(5000L);
                        } catch (Exception e) {
                        }
                        nAttempts++;
                    }
                } else {
                    longPollActive = true;
                    try {
                        String resp = Global.replaceHTML(new String(rdata, "UTF-8"));
                        if (DEBUG) {
                            Log.d("vk_longpoll", "Response: " + resp);
                        }
                        JSONObject r = (JSONObject) new JSONTokener(resp).nextValue();
                        if (r.has("failed")) {
                            Log.w("vk_longpoll", "Got 'failed', reloading server info");
                            serverUpdateSuccess = updateServerInfo();
                            if (connected) {
                                connected = false;
                                broadcastStateChanged();
                            }
                        } else {
                            if (this.needResendOnline) {
                                sendOnline();
                            }
                            this.ts = r.getInt("ts");
                            int pts = r.getInt("pts");
                            if (pts > 0) {
                                getSharedPreferences("longpoll", 0).edit().putInt("pts", pts).commit();
                            }
                            JSONArray u = r.getJSONArray("updates");
                            for (int i = 0; i < u.length(); i++) {
                                JSONArray ev = u.getJSONArray(i);
                                int evtype = ev.getInt(0);
                                switch (evtype) {
                                    case EVENT_UPDATE_COUNTER /* 80 */:
                                        processUpdateCounter(ev.getInt(1));
                                        break;
                                }
                            }
                            for (int i2 = 0; i2 < u.length(); i2++) {
                                JSONArray ev2 = u.getJSONArray(i2);
                                int evtype2 = ev2.getInt(0);
                                switch (evtype2) {
                                    case 2:
                                        processAddFlags(ev2.getInt(1), ev2.getInt(3), ev2.getInt(2));
                                        break;
                                    case 3:
                                        processClearFlags(ev2.getInt(1), ev2.getInt(3), ev2.getInt(2));
                                        break;
                                    case 4:
                                        processMessage(ev2.getInt(1), ev2.getInt(3), ev2.getInt(2), ev2.getInt(4), ev2.getString(6), ev2.getString(5), ev2.optJSONObject(7));
                                        break;
                                    case 6:
                                        processReadUpto(ev2.getInt(1), ev2.getInt(2), true);
                                        break;
                                    case 7:
                                        processReadUpto(ev2.getInt(1), ev2.getInt(2), false);
                                        break;
                                    case 8:
                                        int onl = 1;
                                        int lpo = ev2.getInt(2) & MotionEventCompat.ACTION_MASK;
                                        if (lpo == 1) {
                                            onl = 2;
                                        }
                                        if (lpo == 4 || lpo == 2 || lpo == 3 || lpo == 5) {
                                            onl = 3;
                                        }
                                        processOnlineChange(-ev2.getInt(1), onl);
                                        break;
                                    case 9:
                                        processOnlineChange(-ev2.getInt(1), 0);
                                        break;
                                    case EVENT_USER_TYPING /* 61 */:
                                        processTyping(ev2.getInt(1), ev2.getInt(1));
                                        break;
                                    case EVENT_CHAT_TYPING /* 62 */:
                                        processTyping(2000000000 + ev2.getInt(2), ev2.getInt(1));
                                        break;
                                    case EVENT_UPDATE_COUNTER /* 80 */:
                                        break;
                                    case EVENT_NOTIFY_SETTINGS /* 114 */:
                                        processNotifySettings(ev2.getJSONObject(1));
                                        break;
                                    default:
                                        Log.w("vk_longpoll", "Unknown event " + ev2.toString());
                                        break;
                                }
                            }
                        }
                    } catch (Exception x) {
                        Log.e("vk_longpoll", "Exception while parsing", x);
                    }
                }
            }
        }
        Log.d("vk_longpoll", "LongPoll exiting");
        Thread thread = new Thread(this);
        this.lpThread = thread;
        thread.start();
    }

    public static void updateNotification(int peer) {
        NotificationManager mNotificationManager = (NotificationManager) VKApplication.context.getSystemService("notification");
        notification1 = new Notification();
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(VKApplication.context);
        String ext = "";
        if (prefs.getBoolean("notifyAdvanced" + (peer < 2000000000 ? "PrivateMessages" : "ChatMessages"), false)) {
            ext = peer < 2000000000 ? "PrivateMessages" : "ChatMessages";
        }
        if (prefs.getString("notifyRingtone" + ext, Settings.System.DEFAULT_NOTIFICATION_URI.toString()).length() > 0) {
            notification1.sound = Uri.parse(prefs.getString("notifyRingtone" + ext, Settings.System.DEFAULT_NOTIFICATION_URI.toString()));
        }
        if (prefs.getBoolean("notifyVibrate" + ext, true)) {
            notification1.defaults |= 2;
        }
        mNotificationManager.notify(10, notification1);
    }

    public static void updateNotification(CharSequence text, String chatTitle, String userName, String userPhoto, boolean forceSound, int userId) {
        SharedPreferences nprefs = VKApplication.context.getSharedPreferences("notify", 0);
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(VKApplication.context);
        if (nprefs.getInt("dnd" + userId, 0) > ((int) (System.currentTimeMillis() / 1000))) {
            Log.d("vk", "dnd for peer " + userId + " is active, is " + nprefs.getInt("dnd" + userId, 0));
            return;
        }
        if (prefs.getLong("dnd_end", 0L) > System.currentTimeMillis()) {
            Log.d("vk", "global dnd is active");
            return;
        }
        if (!prefs.getBoolean(userId < 2000000000 ? "notificationsPrivateMessages" : "notificationsChatMessages", true)) {
            Log.d("vk", "message notifications disabled");
            return;
        }
        if (!prefs.getBoolean("notifications", true)) {
            Log.d("vk", "all notifications disabled");
            return;
        }
        if (ChatFragment.activeInstance != null && ChatFragment.activeInstance.getPeerID() == userId) {
            if (!nprefs.getBoolean("mute" + userId, false)) {
                updateNotification(userId);
                return;
            }
            return;
        }
        try {
            NotificationManager mNotificationManager = (NotificationManager) VKApplication.context.getSystemService("notification");
            MenuListView.counters.put("messages", Integer.valueOf(numNewMessages));
            if (MenuListView.lastInstance != null) {
                MenuListView.lastInstance.updateList();
            }
            if (numNewMessages == 0) {
                prevNumNewMessages = 0;
                mNotificationManager.cancel(10);
                return;
            }
            Uri.Builder bldr = new Uri.Builder().scheme("vkontakte").authority("chat").appendQueryParameter("peer", userId + "").appendQueryParameter("title", chatTitle != null ? chatTitle : userName);
            if (userPhoto != null) {
                bldr.appendQueryParameter("photo", userPhoto);
            }
            Intent notificationIntent = new Intent(VKApplication.context, (Class<?>) LinkRedirActivity.class);
            notificationIntent.setData(bldr.build());
            notificationIntent.addFlags(DriveFile.MODE_READ_ONLY);
            PendingIntent contentIntent = PendingIntent.getActivity(VKApplication.context, 0, notificationIntent, 134217728);
            Intent cancelIntent = new Intent(VKApplication.context, (Class<?>) LongPollService.class);
            cancelIntent.setAction("com.vkontakte.android.CANCEL_NOTIFICATION");
            PendingIntent pendingCancel = PendingIntent.getService(VKApplication.context, 0, cancelIntent, 134217728);
            String ticker = (chatTitle != null ? userName + " " + VKApplication.context.getResources().getString(R.string.notification_in_chat) : userName) + ": " + ((Object) text);
            notification1 = createNotification(text, chatTitle != null ? userName + " " + VKApplication.context.getResources().getString(R.string.notification_in_chat) : userName, userName, chatTitle != null ? VKApplication.context.getResources().getString(R.string.notification_in_chat_summary, chatTitle) : " ", userPhoto, contentIntent, ticker, userId);
            notification1.flags |= 16;
            Log.i("vk_longpoll", prevNumNewMessages + "->" + numNewMessages);
            String ext = "";
            if (prefs.getBoolean("notifyAdvanced" + (userId < 2000000000 ? "PrivateMessages" : "ChatMessages"), false)) {
                ext = userId < 2000000000 ? "PrivateMessages" : "ChatMessages";
            }
            if (!nprefs.getBoolean("mute" + userId, false) && (forceSound || prevNumNewMessages < numNewMessages)) {
                if (prefs.getString("notifyRingtone" + ext, Settings.System.DEFAULT_NOTIFICATION_URI.toString()).length() > 0) {
                    notification1.sound = Uri.parse(prefs.getString("notifyRingtone" + ext, Settings.System.DEFAULT_NOTIFICATION_URI.toString()));
                }
                if (prefs.getBoolean("notifyVibrate" + ext, true)) {
                    notification1.defaults |= 2;
                }
                if (prefs.getBoolean("notifyLED" + ext, true)) {
                    notification1.defaults |= 4;
                    notification1.flags |= 1;
                }
                if (Build.VERSION.SDK_INT >= 21 && prefs.getBoolean("notifyHeadsUp" + ext, false)) {
                    notification1.priority = 2;
                }
            }
            prevNumNewMessages = numNewMessages;
            notification1.number = numNewMessages;
            notification1.deleteIntent = pendingCancel;
            mNotificationManager.cancel(10);
            mNotificationManager.notify(10, notification1);
        } catch (Exception x) {
            Log.w("vk", x);
        }
    }

    private static Notification createNotification(CharSequence text, String title, String expandedTitle, String summary, String photoUrl, PendingIntent contentIntent, String tickerText, int peerID) {
        Bitmap photo;
        String ticker = tickerText.length() > 50 ? tickerText.substring(0, 50) + "..." : tickerText;
        if (photoUrl != null) {
            photo = ImageCache.get(photoUrl);
        } else {
            photo = Global.getResBitmap(VKApplication.context.getResources(), R.drawable.user_placeholder);
        }
        RemoteInput remoteInput = new RemoteInput.Builder("voice_reply").setLabel(VKApplication.context.getString(R.string.reply_to)).build();
        String replyHash = APIRequest.md5(new Random().nextInt() + "");
        VKApplication.context.getSharedPreferences(null, 0).edit().putString("msg_reply_hash", replyHash).commit();
        Intent voiceReplyIntent = new Intent(VKApplication.context, (Class<?>) LinkRedirActivity.class);
        voiceReplyIntent.setData(Uri.parse("vkontakte://reply/?peer=" + peerID + "&hash=" + replyHash));
        voiceReplyIntent.addFlags(DriveFile.MODE_READ_ONLY);
        PendingIntent voiceReply = PendingIntent.getActivity(VKApplication.context, 0, voiceReplyIntent, 134217728);
        NotificationCompat.Action action = new NotificationCompat.Action.Builder(R.drawable.ic_wear_reply, VKApplication.context.getResources().getString(R.string.reply_to), voiceReply).addRemoteInput(remoteInput).build();
        NotificationCompat.WearableExtender extender = new NotificationCompat.WearableExtender().addAction(action);
        if (peerID > 2000000000) {
            extender.addPage(new Notification.Builder(VKApplication.context).setContentText(summary).getNotification());
        }
        NotificationCompat.Builder builder = new NotificationCompat.Builder(VKApplication.context).setSmallIcon(R.drawable.ic_stat_notify).setContentTitle(title).setContentText(text).setNumber(numNewMessages).setLargeIcon(Bitmap.createScaledBitmap(photo, Global.scale(64.0f), Global.scale(64.0f), true)).setContentIntent(contentIntent).setTicker(ticker).extend(extender);
        builder.setCategory("msg");
        if (Build.VERSION.SDK_INT >= 16) {
            new NotificationCompat.BigTextStyle(builder).bigText(text).setBigContentTitle(expandedTitle).setSummaryText(summary).build();
        }
        Notification n = builder.getNotification();
        if (Build.VERSION.SDK_INT >= 21) {
            n.color = VKApplication.context.getResources().getColor(R.color.brand_primary);
        }
        return n;
    }

    public static void playNotification() {
        Notification n = new Notification();
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(VKApplication.context);
        if (prefs.getLong("dnd_end", 0L) < System.currentTimeMillis()) {
            if (prefs.getBoolean("notifySound", true)) {
                n.sound = Uri.parse(PreferenceManager.getDefaultSharedPreferences(VKApplication.context).getString("notifyRingtone", Settings.System.DEFAULT_NOTIFICATION_URI.toString()));
            }
            if (prefs.getBoolean("notifyVibrate", true)) {
                n.defaults |= 2;
            }
        }
        NotificationManager mNotificationManager = (NotificationManager) VKApplication.context.getSystemService("notification");
        mNotificationManager.notify(11, n);
    }

    public void startSendingOnline() {
        TimerTask tt = new TimerTask() { // from class: com.vkontakte.android.LongPollService.8
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                LongPollService.this.sendOnline();
            }
        };
        if (this.onlineTimer != null) {
            try {
                this.onlineTimer.cancel();
            } catch (Exception e) {
            }
        }
        this.onlineTimer = new Timer();
        this.onlineTimer.schedule(tt, 10000L, 120000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendOnline() {
        if (longPollRunning && AppStateTracker.getCurrentActivity() != null && !PreferenceManager.getDefaultSharedPreferences(VKApplication.context).getBoolean("invis", false)) {
            Log.i("vk", "Sending online.");
            ArrayList<JSONObject> events = new ArrayList<>();
            Analytics.getEvents(events);
            ArrayList<JSONObject> adEvents = new ArrayList<>();
            try {
                Iterator<JSONObject> itr = events.iterator();
                while (itr.hasNext()) {
                    JSONObject o = itr.next();
                    if (o.getString("e").startsWith("ads/")) {
                        String e = ((String) o.remove("e")).split("/")[1];
                        o.put("event_type", e);
                        itr.remove();
                        adEvents.add(o);
                    }
                }
            } catch (Exception e2) {
            }
            APIRequest aPIRequest = new APIRequest("execute");
            Object[] objArr = new Object[3];
            objArr[0] = Integer.valueOf(VKApplication.context.getSharedPreferences(null, 0).getInt("push_counter", 0));
            objArr[1] = TextUtils.join(",", events).replace("\"", "\\\"");
            objArr[2] = adEvents.size() > 0 ? "API.adsint.registerAdEvents({events: \"[" + TextUtils.join(",", adEvents).replace("\"", "\\\"") + "]\"});" : "";
            aPIRequest.param("code", String.format("API.account.setOnline({push_count: %d});API.stats.trackEvents({events:\"[%s]\"});%s", objArr)).setCallback(new Callback<JSONObject>() { // from class: com.vkontakte.android.LongPollService.9
                @Override // com.vkontakte.android.api.Callback
                public void success(JSONObject j) {
                    LongPollService.this.needResendOnline = false;
                    VKApplication.context.getSharedPreferences(null, 0).edit().remove("push_counter").commit();
                    Analytics.clear();
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                    LongPollService.this.needResendOnline = true;
                }
            }).execSync();
        }
    }

    private void sendOffline() {
        if (Global.uid > 0) {
            Log.i("vk", "Sending offline.");
            ArrayList<JSONObject> events = new ArrayList<>();
            Analytics.getEvents(events);
            ArrayList<JSONObject> adEvents = new ArrayList<>();
            try {
                Iterator<JSONObject> itr = events.iterator();
                while (itr.hasNext()) {
                    JSONObject o = itr.next();
                    if (o.getString("e").startsWith("ads/")) {
                        String e = ((String) o.remove("e")).split("/")[1];
                        o.put("event_type", e);
                        itr.remove();
                        adEvents.add(o);
                    }
                }
            } catch (Exception e2) {
            }
            APIRequest aPIRequest = new APIRequest("execute");
            Object[] objArr = new Object[2];
            objArr[0] = TextUtils.join(",", events).replace("\"", "\\\"");
            objArr[1] = adEvents.size() > 0 ? "API.adsint.registerAdEvents({events: \"[" + TextUtils.join(",", adEvents).replace("\"", "\\\"") + "]\"});" : "";
            aPIRequest.param("code", String.format("API.account.setOffline();API.stats.trackEvents({events:\"[%s]\"});%s", objArr)).setCallback(new Callback<JSONObject>() { // from class: com.vkontakte.android.LongPollService.10
                @Override // com.vkontakte.android.api.Callback
                public void success(JSONObject j) {
                    Analytics.clear();
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                }
            }).exec();
        }
    }

    @Override // android.app.Service
    public IBinder onBind(Intent arg0) {
        return null;
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.i("LocalService", "Received start id " + startId + ": " + intent);
        if ("com.vkontakte.android.CANCEL_NOTIFICATION".equals(intent.getAction())) {
            notification1 = null;
            return 2;
        }
        return 2;
    }

    public static void onNotificationOpened() {
        notification1 = null;
    }

    @Override // android.app.Service
    public void onCreate() {
        Log.i("vk_longpoll", "Starting LongPoll service.");
        Global.longPoll = this;
        this.typingCancelThread.start();
        this.newSystem = getSharedPreferences("longpoll", 0).getBoolean("new_system", false);
        start();
    }

    @Override // android.app.Service
    public void onDestroy() {
        Log.i("vk_longpoll", "Stopping LongPoll service.");
        sendOffline();
        stop();
    }

    public static void logOut(boolean full, boolean force) {
        Log.i("vk", "========== LOGOUT! " + full);
        if (Global.longPoll != null) {
            Global.longPoll.sendOffline();
            Global.longPoll.setNumUnread(0);
            Global.longPoll.stop();
        }
        if (!force && (Global.uid == 0 || Global.accessToken == null)) {
            Log.w("vk", "Already logged out");
            return;
        }
        try {
            Messages.updateLock.acquire();
        } catch (Exception e) {
        }
        Messages.updateLock.release();
        String oldToken = VKApplication.context.getSharedPreferences(GoogleCloudMessaging.MESSAGE_TYPE_MESSAGE, 0).getString("reg", null);
        if (oldToken != null) {
            VKApplication.context.getSharedPreferences(GoogleCloudMessaging.MESSAGE_TYPE_MESSAGE, 0).edit().remove("reg").commit();
            new C2DMUnregisterDevice(oldToken).setBackground(true).exec();
        }
        C2DM.stop();
        SharedPreferences prefs = VKApplication.context.getSharedPreferences(null, 0);
        VKApplication.context.stopService(new Intent(VKApplication.context, (Class<?>) AudioPlayerService.class));
        if (!full) {
            if (Global.uid > 0) {
                prefs.edit().putInt("reauth_uid", Global.uid).commit();
            }
            prefs.edit().remove(GiftCategoryFragment.Extra.User).remove("sid").remove("secret").commit();
            Global.accessToken = null;
            Global.uid = 0;
            Global.longPoll = null;
            return;
        }
        Global.accessToken = null;
        Global.uid = 0;
        Global.longPoll = null;
        NotificationManager nm = (NotificationManager) VKApplication.context.getSystemService("notification");
        nm.cancelAll();
        prefs.edit().clear().commit();
        VKApplication.context.getSharedPreferences("drafts", 0).edit().clear().commit();
        VKApplication.context.getSharedPreferences("news", 0).edit().clear().commit();
        VKApplication.context.getSharedPreferences("longpoll", 0).edit().clear().commit();
        VKApplication.context.getSharedPreferences("stickers", 0).edit().clear().commit();
        VKApplication.context.getSharedPreferences("pending_installs", 0).edit().clear().commit();
        VKApplication.context.deleteDatabase("posts.db");
        VKApplication.context.deleteDatabase("friends.db");
        VKApplication.context.deleteDatabase("dialogs.db");
        VKApplication.context.deleteDatabase("chats.db");
        VKApplication.context.deleteDatabase("groups.db");
        VKApplication.context.deleteDatabase("vk.db");
        Friends.reset();
        Messages.reset();
        Groups.reset();
        Global.inited = false;
        numNewMessages = 0;
        numFriendRequests = 0;
        numGroupInvitations = 0;
        Posts.feed.clear();
        Posts.feedFrom = AppEventsConstants.EVENT_PARAM_VALUE_NO;
        Posts.feedItem = 0;
        Posts.feedOffset = 0;
        Posts.feedItemOffset = 0;
        Posts.preloadedFeed.clear();
        new File(VKApplication.context.getCacheDir(), "replies").delete();
        if (full) {
            try {
                AccountManager am = AccountManager.get(VKApplication.context);
                am.removeAccount(am.getAccountsByType(Auth.ACCOUNT_TYPE)[0], null, null);
            } catch (Exception x) {
                Log.w("vk", x);
            }
        }
    }

    public static void onReauthError() {
        if (Global.uid != 0 && Global.accessToken != null) {
            logOut(false, false);
            try {
                Activity act = AppStateTracker.getCurrentActivity();
                if (act != null) {
                    Intent intent = new Intent(act, (Class<?>) MainActivity.class);
                    intent.addFlags(67108864);
                    act.startActivity(intent);
                }
            } catch (Exception e) {
            }
        }
    }

    public void stopDelayed() {
        if (this.stopDelayTimer == null && !this.needStop) {
            try {
                this.stopDelayTimer = new Timer();
                this.stopDelayTimer.schedule(new TimerTask() { // from class: com.vkontakte.android.LongPollService.11
                    @Override // java.util.TimerTask, java.lang.Runnable
                    public void run() {
                        LongPollService.this.stopDelayTimer = null;
                        LongPollService.this.stopSelf();
                    }
                }, 180000L);
            } catch (Exception e) {
            }
        }
    }

    public void cancelDelayedStop() {
        if (this.stopDelayTimer != null) {
            this.stopDelayTimer.cancel();
            this.stopDelayTimer = null;
            return;
        }
        this.needStop = false;
        if (this.lpThread == null || !this.started) {
            start();
        }
    }
}
