package com.vkontakte.android.data;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Looper;
import android.support.v4.view.ViewCompat;
import android.text.TextUtils;
import android.util.LruCache;
import android.util.Pair;
import com.google.android.gms.drive.DriveFile;
import com.vkontakte.android.Attachment;
import com.vkontakte.android.ChatUser;
import com.vkontakte.android.DialogEntry;
import com.vkontakte.android.GeoAttachment;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImageCache;
import com.vkontakte.android.Log;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.Message;
import com.vkontakte.android.PendingDocumentAttachment;
import com.vkontakte.android.PendingVideoAttachment;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIController;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.APIUtils;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.messages.MessagesDelete;
import com.vkontakte.android.api.messages.MessagesGetChat;
import com.vkontakte.android.api.messages.MessagesGetDialogs;
import com.vkontakte.android.api.messages.MessagesGetHistory;
import com.vkontakte.android.api.messages.MessagesGetUnreadCount;
import com.vkontakte.android.api.messages.MessagesMarkAsRead;
import com.vkontakte.android.api.messages.MessagesSearch;
import com.vkontakte.android.api.messages.MessagesSend;
import com.vkontakte.android.background.CountingLock;
import com.vkontakte.android.cache.Cache;
import com.vkontakte.android.cache.MessagesAction;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.ui.PendingPhotoAttachment;
import com.vkontakte.android.upload.DocumentUploadTask;
import com.vkontakte.android.upload.MessagesPhotoUploadTask;
import com.vkontakte.android.upload.Upload;
import com.vkontakte.android.upload.UploaderIntentService;
import com.vkontakte.android.upload.VideoUploadTask;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Semaphore;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class Messages {
    public static final String ACTION_MESSAGE_ID_CHANGED = "com.vkontakte.android.MESSAGE_ID_CHANGED";
    public static final String ACTION_SEND_FAILED = "com.vkontakte.android.MESSAGE_SEND_FAILED";
    private static final boolean DEBUG = true;
    private static APIRequest loadDlgsReq;
    private static LruCache<Integer, ArrayList<Message>> histories = new LruCache<>(20);
    private static ArrayList<DialogEntry> dialogs = new ArrayList<>();
    private static ArrayList<Message> pendingUploads = new ArrayList<>();
    private static long lastUpdated = -1;
    public static Semaphore updateLock = new Semaphore(1, true);
    public static Semaphore counterLock = new Semaphore(1, true);
    public static CountingLock sendLock = new CountingLock();

    public interface GetChatUsersCallback {
        void onUsersLoaded(ArrayList<ChatUser> arrayList, String str, String str2);
    }

    public interface GetDialogsCallback {
        void onDialogsLoaded(ArrayList<DialogEntry> arrayList);

        void onError(int i, String str);
    }

    public interface GetMessagesCallback {
        void onError(int i, String str);

        void onMessagesLoaded(ArrayList<Message> arrayList, int i);
    }

    public interface GetUnreadCountCallback {
        void onUnreadCountLoaded(int i, int i2);
    }

    public interface SearchCallback {
        void onDialogsLoaded(ArrayList<DialogEntry> arrayList, int i);

        void onError(int i, String str);
    }

    public static void add(final Message msg, UserProfile peerProfile, final String senderPhoto) {
        if (senderPhoto == null) {
            Log.e("vk", "sender photo is null!");
        }
        Log.i("vk", "Add message " + msg.id + " START");
        if (!msg.out) {
            try {
                counterLock.acquire();
            } catch (Exception e) {
            }
        }
        lastUpdated = System.currentTimeMillis();
        VKApplication.context.getSharedPreferences("msg", 0).edit().putLong("updated", lastUpdated).commit();
        if (histories.get(Integer.valueOf(msg.peer)) == null) {
            histories.put(Integer.valueOf(msg.peer), new ArrayList<>());
        }
        ArrayList<Message> list = histories.get(Integer.valueOf(msg.peer));
        boolean appended = true;
        if (list.size() == 0) {
            list.add(msg);
        } else if (list.get(0).time < msg.time) {
            list.add(0, msg);
        } else {
            int prevTime = Integer.MAX_VALUE;
            int i = 0;
            while (true) {
                if (i >= list.size()) {
                    break;
                }
                if (msg.time >= prevTime && list.get(i).time <= msg.time) {
                    list.add(i, msg);
                    break;
                } else {
                    prevTime = list.get(i).time;
                    i++;
                }
            }
            appended = false;
        }
        if (!msg.out) {
            counterLock.release();
        }
        Runnable rr = new Runnable() { // from class: com.vkontakte.android.data.Messages.1
            @Override // java.lang.Runnable
            public void run() {
                try {
                    Messages.updateLock.acquire();
                } catch (Exception e2) {
                }
                ArrayList<Message> al = new ArrayList<>();
                al.add(msg);
                Cache.addMessages(al);
                Messages.updateLock.release();
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            APIController.runInBg(rr);
        } else {
            rr.run();
        }
        if (!appended) {
            if (!msg.out && !msg.readState) {
                for (DialogEntry e2 : dialogs) {
                    if (e2.profile.uid == msg.peer) {
                        e2.unreadCount++;
                    }
                }
                return;
            }
            return;
        }
        try {
            updateLock.acquire();
        } catch (Exception e3) {
        }
        boolean found = false;
        Iterator<DialogEntry> it2 = dialogs.iterator();
        while (true) {
            if (!it2.hasNext()) {
                break;
            }
            DialogEntry e4 = it2.next();
            if (e4.profile.uid == msg.peer) {
                e4.lastMessage = msg;
                e4.lastMessagePhoto = senderPhoto;
                if (!msg.out && !msg.readState) {
                    e4.unreadCount++;
                }
                dialogs.remove(e4);
                int prevTime2 = Integer.MAX_VALUE;
                int i2 = 0;
                while (true) {
                    if (i2 >= dialogs.size()) {
                        break;
                    }
                    if (e4.lastMessage.time >= prevTime2 && dialogs.get(i2).lastMessage.time <= e4.lastMessage.time) {
                        dialogs.add(Math.max(i2 - 1, 0), e4);
                        break;
                    } else {
                        prevTime2 = dialogs.get(i2).lastMessage.time;
                        i2++;
                    }
                }
                found = true;
            }
        }
        updateLock.release();
        if (!found) {
            Log.d("vk", "didn't find dialog for " + msg.peer);
            int _unreadCount = 0;
            if (!msg.out && !msg.readState) {
                Log.d("vk", "getting unread count from cache");
                _unreadCount = Cache.getNumUnreadMessages(msg.peer);
                Log.d("vk", "result=" + _unreadCount);
                if (_unreadCount == -1) {
                    final int[] res = {0};
                    new MessagesGetUnreadCount(msg.peer).setCallback(new Callback<Integer>() { // from class: com.vkontakte.android.data.Messages.2
                        @Override // com.vkontakte.android.api.Callback
                        public void success(Integer count) {
                            res[0] = count.intValue();
                        }

                        @Override // com.vkontakte.android.api.Callback
                        public void fail(APIRequest.ErrorResponse err) {
                            Log.e("vk", "Error getting unread count");
                        }
                    }).execSync();
                    _unreadCount = res[0];
                }
            }
            final int unreadCount = _unreadCount;
            Log.d("vk", "Final unread count value " + unreadCount);
            if (peerProfile != null) {
                DialogEntry e5 = new DialogEntry();
                e5.lastMessage = msg;
                e5.lastMessagePhoto = senderPhoto;
                e5.profile = peerProfile;
                e5.unreadCount = unreadCount;
                try {
                    updateLock.acquire();
                } catch (Exception e6) {
                }
                dialogs.add(0, e5);
                updateLock.release();
            } else {
                ArrayList<Integer> ids = new ArrayList<>();
                ids.add(Integer.valueOf(msg.peer));
                if (msg.peer < 2000000000) {
                    Friends.getUsers(ids, new Friends.GetUsersCallback() { // from class: com.vkontakte.android.data.Messages.3
                        @Override // com.vkontakte.android.data.Friends.GetUsersCallback
                        public void onUsersLoaded(ArrayList<UserProfile> users) {
                            DialogEntry e7 = new DialogEntry();
                            e7.lastMessage = msg;
                            e7.lastMessagePhoto = senderPhoto;
                            e7.unreadCount = unreadCount;
                            if (users == null || users.size() == 0) {
                                e7.profile = new UserProfile();
                                UserProfile userProfile = e7.profile;
                                UserProfile userProfile2 = e7.profile;
                                UserProfile userProfile3 = e7.profile;
                                e7.profile.photo = "";
                                userProfile3.fullName = "";
                                userProfile2.lastName = "";
                                userProfile.firstName = "";
                                try {
                                    JSONObject args = new JSONObject();
                                    args.put("user_ids", msg.peer);
                                    args.put("fields", "photo_50,photo_100,is_friend,sex");
                                    JSONObject data = new JSONObject();
                                    Cache.putApiRequest("users.get", args, getClass().getMethod("getProfileResult", new Class[0]), data);
                                } catch (Exception e8) {
                                }
                            } else {
                                e7.profile = users.get(0);
                            }
                            try {
                                Messages.updateLock.acquire();
                            } catch (Exception e9) {
                            }
                            Messages.dialogs.add(0, e7);
                            Messages.updateLock.release();
                        }
                    });
                } else {
                    getChatUsers(msg.peer - 2000000000, new GetChatUsersCallback() { // from class: com.vkontakte.android.data.Messages.4
                        @Override // com.vkontakte.android.data.Messages.GetChatUsersCallback
                        public void onUsersLoaded(ArrayList<ChatUser> users, String title, String photo) {
                            UserProfile p = new UserProfile();
                            p.fullName = title;
                            if (title == null) {
                                p.fullName = msg.title;
                            }
                            p.uid = msg.peer;
                            if (photo != null) {
                                p.photo = photo;
                            } else if (users != null && users.size() > 0) {
                                p.photo = Messages.createChatPhoto(users);
                            }
                            DialogEntry e7 = new DialogEntry();
                            e7.lastMessage = msg;
                            e7.lastMessagePhoto = senderPhoto;
                            e7.profile = p;
                            e7.unreadCount = unreadCount;
                            try {
                                Messages.updateLock.acquire();
                            } catch (Exception e8) {
                            }
                            Messages.dialogs.add(0, e7);
                            Messages.updateLock.release();
                            if (title == null) {
                                try {
                                    JSONObject args = new JSONObject();
                                    args.put("chat_id", msg.peer - 2000000000);
                                    args.put("fields", "photo_rec,photo_medium_rec,sex");
                                    JSONObject data = new JSONObject();
                                    data.put("id", msg.peer - 2000000000);
                                    Cache.putApiRequest("messages.getChat", args, getClass().getMethod("getChatUsersResult", new Class[0]), data);
                                } catch (Exception e9) {
                                }
                            }
                        }
                    });
                }
            }
        }
        Log.i("vk", "Add message " + msg.id + " END");
    }

    public static void getChatUsersResult(JSONObject res, final JSONObject data) {
        APIRequest<MessagesGetChat.Result> callback = new MessagesGetChat(0).setCallback(new SimpleCallback<MessagesGetChat.Result>() { // from class: com.vkontakte.android.data.Messages.5
            @Override // com.vkontakte.android.api.Callback
            public void success(MessagesGetChat.Result r) {
                try {
                    int chatID = data.getInt("id");
                    UserProfile p = new UserProfile();
                    p.uid = 2000000000 + chatID;
                    p.fullName = r.title;
                    p.photo = r.photo;
                    p.online = r.adminID;
                    Bundle x = new Bundle();
                    x.putInt("dnd", r.dnd);
                    x.putBoolean("mute", r.mute);
                    p.extra = x;
                    ArrayList<UserProfile> al = new ArrayList<>();
                    al.add(p);
                    Cache.updatePeers(al, false);
                    Cache.updateChat(chatID, r.title, r.users, r.photo);
                    Messages.updateLock.acquire();
                    Messages.dialogs.clear();
                    Messages.updateLock.release();
                    Intent intent = new Intent(LongPollService.ACTION_REFRESH_DIALOGS_LIST);
                    VKApplication.context.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
                } catch (Exception e) {
                }
            }
        });
        try {
            callback.invokeCallback(callback.parse(res));
        } catch (Exception e) {
        }
    }

    public static void getProfileResult(JSONObject res, JSONObject data) {
        try {
            JSONObject jp = res.getJSONArray("response").getJSONObject(0);
            UserProfile p = new UserProfile();
            p.uid = jp.getInt("id");
            p.firstName = jp.getString("first_name");
            p.lastName = jp.getString("last_name");
            p.fullName = p.firstName + " " + p.lastName;
            p.photo = jp.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
            p.f = jp.optInt("sex") == 1;
            p.isFriend = jp.optInt("is_friend") == 1;
            Cache.updatePeers(Arrays.asList(p), true);
            updateLock.acquire();
            dialogs.clear();
            updateLock.release();
            Intent intent = new Intent(LongPollService.ACTION_REFRESH_DIALOGS_LIST);
            VKApplication.context.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
        } catch (Exception x) {
            Log.w("vk", x);
        }
    }

    public static void getAllLoadedDialogs(ArrayList<DialogEntry> out) {
        out.addAll(dialogs);
    }

    public static Message getById(int id) {
        Message m = Cache.getMessageByID(id);
        if (m == null) {
            final Message[] res = {null};
            new APIRequest("messages.getById").param("message_ids", id).setCallback(new Callback<JSONObject>() { // from class: com.vkontakte.android.data.Messages.6
                @Override // com.vkontakte.android.api.Callback
                public void success(JSONObject o) {
                    try {
                        res[0] = new Message(APIUtils.unwrapArray(o, "response").array.getJSONObject(0));
                    } catch (Exception x) {
                        Log.w("vk", x);
                    }
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                }
            }).execSync();
            return res[0];
        }
        return m;
    }

    public static void getDialogs(int offset, int count, GetDialogsCallback callback) {
        Log.i("vk", "getDialogs " + offset + ", " + count + " [size=" + dialogs.size() + "]");
        if (dialogs.size() >= offset + count && updateLock.tryAcquire()) {
            ArrayList<DialogEntry> result = new ArrayList<>();
            for (DialogEntry e : dialogs.subList(offset, offset + count)) {
                Log.d("vk", "added " + e);
                UserProfile p = Friends.get(e.profile.uid);
                if (p != null) {
                    e.profile = p;
                }
                result.add(new DialogEntry(e));
            }
            updateLock.release();
            Log.d("vk", "Returned dialogs from ram " + result.size());
            callback.onDialogsLoaded(result);
            return;
        }
        new Thread(new AnonymousClass7(offset, count, callback)).start();
    }

    /* JADX INFO: renamed from: com.vkontakte.android.data.Messages$7, reason: invalid class name */
    static class AnonymousClass7 implements Runnable {
        final /* synthetic */ GetDialogsCallback val$callback;
        final /* synthetic */ int val$count;
        final /* synthetic */ int val$offset;

        AnonymousClass7(int i, int i2, GetDialogsCallback getDialogsCallback) {
            this.val$offset = i;
            this.val$count = i2;
            this.val$callback = getDialogsCallback;
        }

        @Override // java.lang.Runnable
        public void run() {
            int cacheCount = Cache.getDialogsCount();
            Log.i("vk", "cache count " + cacheCount);
            if (Messages.dialogs.size() >= cacheCount || cacheCount < this.val$offset + this.val$count) {
                APIRequest unused = Messages.loadDlgsReq = new MessagesGetDialogs(this.val$offset, this.val$count * 2).setCallback(new Callback<VKList<DialogEntry>>() { // from class: com.vkontakte.android.data.Messages.7.2
                    @Override // com.vkontakte.android.api.Callback
                    public void success(final VKList<DialogEntry> results) {
                        long unused2 = Messages.lastUpdated = System.currentTimeMillis();
                        VKApplication.context.getSharedPreferences("msg", 0).edit().putLong("updated", Messages.lastUpdated).commit();
                        ArrayList<Integer> uids = new ArrayList<>();
                        for (DialogEntry e : results) {
                            if (e.profile.uid > 2000000000 && !e.lastMessage.out && !uids.contains(Integer.valueOf(e.lastMessage.sender))) {
                                uids.add(Integer.valueOf(e.lastMessage.sender));
                            }
                        }
                        ArrayList<Message> msgs = new ArrayList<>();
                        ArrayList<UserProfile> usrs = new ArrayList<>();
                        ArrayList<Pair<Integer, Integer>> unreadCounts = new ArrayList<>();
                        for (DialogEntry dlg : results) {
                            msgs.add(dlg.lastMessage);
                            usrs.add(dlg.profile);
                            unreadCounts.add(new Pair<>(Integer.valueOf(dlg.lastMessage.peer), Integer.valueOf(dlg.unreadCount)));
                        }
                        Cache.addMessages(msgs);
                        Cache.updatePeers(usrs, false);
                        Cache.updateMessagesUnreadCount(unreadCounts);
                        Friends.getUsers(uids, new Friends.GetUsersCallback() { // from class: com.vkontakte.android.data.Messages.7.2.1
                            @Override // com.vkontakte.android.data.Friends.GetUsersCallback
                            public void onUsersLoaded(ArrayList<UserProfile> users) {
                                HashMap<Integer, UserProfile> u = new HashMap<>();
                                for (UserProfile p : users) {
                                    u.put(Integer.valueOf(p.uid), p);
                                }
                                for (DialogEntry e2 : results) {
                                    if (e2.profile.uid > 2000000000 && !e2.lastMessage.out && u.containsKey(Integer.valueOf(e2.lastMessage.sender))) {
                                        e2.lastMessagePhoto = u.get(Integer.valueOf(e2.lastMessage.sender)).photo;
                                    }
                                }
                                try {
                                    Messages.updateLock.acquire();
                                } catch (Exception e3) {
                                }
                                Messages.dialogs.addAll(results);
                                Messages.updateLock.release();
                                if (AnonymousClass7.this.val$callback != null) {
                                    ArrayList<DialogEntry> res = new ArrayList<>();
                                    Iterator it2 = results.subList(0, Math.min(results.size(), AnonymousClass7.this.val$count)).iterator();
                                    while (it2.hasNext()) {
                                        res.add(new DialogEntry((DialogEntry) it2.next()));
                                    }
                                    AnonymousClass7.this.val$callback.onDialogsLoaded(res);
                                }
                            }
                        });
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse error) {
                        Log.w("vk", "Error loading dialogs " + error);
                        if (AnonymousClass7.this.val$callback != null) {
                            AnonymousClass7.this.val$callback.onError(error.code, error.message);
                        }
                    }
                });
                Messages.loadDlgsReq.execSync();
                APIRequest unused2 = Messages.loadDlgsReq = null;
                return;
            }
            try {
                Messages.updateLock.acquire();
            } catch (Exception e) {
            }
            final ArrayList<DialogEntry> cached = Cache.getDialogs(Messages.dialogs.size(), Math.min(cacheCount - Messages.dialogs.size(), this.val$count));
            Messages.dialogs.addAll(cached);
            ArrayList<Integer> uids = new ArrayList<>();
            for (DialogEntry e2 : cached) {
                if (e2.profile.uid > 2000000000 && !e2.lastMessage.out && !uids.contains(Integer.valueOf(e2.lastMessage.sender))) {
                    uids.add(Integer.valueOf(e2.lastMessage.sender));
                }
                if (e2.profile.uid < 2000000000 && e2.profile.photo == null && !uids.contains(Integer.valueOf(e2.profile.uid))) {
                    uids.add(Integer.valueOf(e2.profile.uid));
                }
            }
            Friends.getUsers(uids, new Friends.GetUsersCallback() { // from class: com.vkontakte.android.data.Messages.7.1
                @Override // com.vkontakte.android.data.Friends.GetUsersCallback
                public void onUsersLoaded(ArrayList<UserProfile> users) {
                    Log.i("vk", "On users loaded " + users);
                    HashMap<Integer, UserProfile> u = new HashMap<>();
                    for (UserProfile p : users) {
                        u.put(Integer.valueOf(p.uid), p);
                    }
                    Log.d("vk", "U=" + u);
                    for (DialogEntry e3 : cached) {
                        if (e3.profile.uid > 2000000000 && !e3.lastMessage.out) {
                            if (u.containsKey(Integer.valueOf(e3.lastMessage.sender))) {
                                e3.lastMessagePhoto = u.get(Integer.valueOf(e3.lastMessage.sender)).photo;
                            } else {
                                Log.e("vk", "Can't find photo for " + e3.lastMessage.sender);
                            }
                        }
                        if (e3.profile.uid < 2000000000 && e3.profile.photo == null) {
                            if (u.containsKey(Integer.valueOf(e3.profile.uid))) {
                                e3.profile = u.get(Integer.valueOf(e3.profile.uid));
                            } else {
                                Log.e("vk", "Can't find profile for " + e3.profile.uid);
                            }
                        }
                    }
                    if (Messages.dialogs.size() >= AnonymousClass7.this.val$offset + AnonymousClass7.this.val$count) {
                        ArrayList<DialogEntry> result = new ArrayList<>();
                        Iterator it2 = Messages.dialogs.subList(AnonymousClass7.this.val$offset, AnonymousClass7.this.val$offset + AnonymousClass7.this.val$count).iterator();
                        while (it2.hasNext()) {
                            result.add(new DialogEntry((DialogEntry) it2.next()));
                        }
                        if (AnonymousClass7.this.val$callback != null) {
                            AnonymousClass7.this.val$callback.onDialogsLoaded(result);
                        }
                    }
                }
            });
            Messages.updateLock.release();
        }
    }

    public static void setReadState(final int mid, final boolean state) {
        APIController.runInBg(new Runnable() { // from class: com.vkontakte.android.data.Messages.8
            @Override // java.lang.Runnable
            public void run() {
                try {
                    Messages.updateLock.acquire();
                } catch (Exception e) {
                }
                Cache.setMessageReadState(mid, state);
                Iterator it2 = Messages.dialogs.iterator();
                while (true) {
                    if (!it2.hasNext()) {
                        break;
                    }
                    DialogEntry e2 = (DialogEntry) it2.next();
                    if (e2.lastMessage.id == mid) {
                        e2.lastMessage.readState = state;
                        break;
                    }
                }
                Set<Integer> keys = Messages.histories.snapshot().keySet();
                Iterator<Integer> it3 = keys.iterator();
                while (it3.hasNext()) {
                    int k = it3.next().intValue();
                    ArrayList<Message> msgs = (ArrayList) Messages.histories.get(Integer.valueOf(k));
                    if (msgs != null) {
                        for (Message msg : msgs) {
                            if (msg.id == mid) {
                                msg.readState = state;
                                Messages.updateLock.release();
                                return;
                            }
                        }
                    }
                }
                Messages.updateLock.release();
            }
        });
    }

    public static void setReadStateUpto(int peer, int mid, boolean in) {
        if (!in) {
            sendLock.await();
        }
        try {
            updateLock.acquire();
        } catch (Exception e) {
        }
        Cache.setMessageReadStateUpto(mid, peer, true, in);
        Iterator<DialogEntry> it2 = dialogs.iterator();
        while (true) {
            if (!it2.hasNext()) {
                break;
            }
            DialogEntry e2 = it2.next();
            if (e2.lastMessage.peer == peer && e2.lastMessage.id <= mid && e2.lastMessage.out != in) {
                e2.lastMessage.readState = true;
                e2.unreadCount = 0;
                break;
            }
        }
        ArrayList<Message> msgs = histories.get(Integer.valueOf(peer));
        if (msgs != null) {
            for (Message msg : msgs) {
                if (msg.id <= mid && msg.out != in) {
                    msg.readState = true;
                }
            }
        }
        updateLock.release();
    }

    public static int getUnreadCountFast(int peer) {
        int result = -1;
        if (!updateLock.tryAcquire() || !counterLock.tryAcquire()) {
            return -1;
        }
        for (DialogEntry e : dialogs) {
            if (e.lastMessage.peer == peer) {
                result = e.unreadCount;
            }
        }
        counterLock.release();
        updateLock.release();
        return result;
    }

    public static int getUnreadCount(int peer) {
        int cache;
        try {
            updateLock.acquire();
        } catch (Exception e) {
        }
        try {
            counterLock.acquire();
        } catch (Exception e2) {
        }
        Log.i("vk", "Get unread count " + peer + " START");
        try {
            Iterator<DialogEntry> it2 = dialogs.iterator();
            while (true) {
                if (it2.hasNext()) {
                    DialogEntry e3 = it2.next();
                    if (e3.lastMessage.peer == peer) {
                        updateLock.release();
                        cache = e3.unreadCount;
                        break;
                    }
                } else {
                    updateLock.release();
                    cache = Cache.getNumUnreadMessages(peer);
                    if (cache == -1) {
                        final int[] res = {0};
                        new MessagesGetUnreadCount(peer).setCallback(new SimpleCallback<Integer>() { // from class: com.vkontakte.android.data.Messages.9
                            @Override // com.vkontakte.android.api.Callback
                            public void success(Integer count) {
                                res[0] = count.intValue();
                            }
                        }).execSync();
                        Cache.updateMessagesUnreadCount(Arrays.asList(new Pair(Integer.valueOf(peer), Integer.valueOf(res[0]))));
                        cache = res[0];
                    }
                }
            }
            return cache;
        } finally {
            Log.i("vk", "Get unread count " + peer + " END");
            counterLock.release();
        }
    }

    public static void getUnreadCount(final int peer, final GetUnreadCountCallback callback) {
        APIController.runInBg(new Runnable() { // from class: com.vkontakte.android.data.Messages.10
            @Override // java.lang.Runnable
            public void run() {
                callback.onUnreadCountLoaded(peer, Messages.getUnreadCount(peer));
            }
        });
    }

    public static void getHistory(final int peer, final int offset, final int count, final int startMsgID, final GetMessagesCallback callback) {
        getUnreadCountFast(peer);
        new Thread(new Runnable() { // from class: com.vkontakte.android.data.Messages.11
            @Override // java.lang.Runnable
            public void run() {
                Thread.currentThread().setName("GetHistory " + peer);
                Log.i("vk", "Messages.getHistory(" + peer + ", " + offset + ", " + count + ", " + startMsgID + ", " + callback + ")");
                int numUnread = 0;
                if (startMsgID == -1) {
                    numUnread = Messages.getUnreadCount(peer);
                }
                try {
                    LongPollService.addMessage.acquire();
                } catch (Exception e) {
                }
                final ArrayList<Message> result = new ArrayList<>();
                final int ccnt = Cache.getMessagesHistoryCount(peer);
                if (startMsgID == 0 || startMsgID == -1) {
                    Log.i("vk", "get history " + peer + ", offset=" + (offset + numUnread) + ", count=" + count + ", cached=" + ccnt);
                    if (ccnt >= Math.max(offset + numUnread, 0) + count) {
                        result.addAll(Cache.getMessagesHistory(peer, Math.max(offset + numUnread, 0), count));
                        callback.onMessagesLoaded(result, (startMsgID == 0 || offset + numUnread <= 0) ? 0 : offset + numUnread);
                        if (Messages.histories.get(Integer.valueOf(peer)) == null) {
                            Messages.histories.put(Integer.valueOf(peer), new ArrayList());
                        }
                        ArrayList<Message> ramCache = (ArrayList) Messages.histories.get(Integer.valueOf(peer));
                        if (ramCache.size() > Math.max(offset + numUnread, 0)) {
                            ramCache.subList(Math.max(offset + numUnread, 0), ramCache.size()).clear();
                        }
                        if (ramCache.size() == Math.max(offset + numUnread, 0)) {
                            int len = ramCache.size();
                            ramCache.addAll(result);
                            Collections.reverse(ramCache.subList(len, result.size() + len));
                        }
                        Log.i("vk", "Returinig peer " + peer + " history from cache");
                        LongPollService.addMessage.release();
                        return;
                    }
                }
                final int _numUnread = numUnread;
                new MessagesGetHistory(peer, startMsgID > 0 ? offset : Math.max(0, offset + numUnread), count, startMsgID).setCallback(new Callback<MessagesGetHistory.Result>() { // from class: com.vkontakte.android.data.Messages.11.1
                    @Override // com.vkontakte.android.api.Callback
                    public void success(MessagesGetHistory.Result r) {
                        int i;
                        result.addAll(r.msgs);
                        GetMessagesCallback getMessagesCallback = callback;
                        ArrayList<Message> arrayList = result;
                        if (startMsgID == 0 || offset + _numUnread <= 0) {
                            i = _numUnread > 0 ? 0 : r.offset;
                        } else {
                            i = offset + _numUnread;
                        }
                        getMessagesCallback.onMessagesLoaded(arrayList, i);
                        if ((startMsgID == 0 || ((startMsgID == -1 && _numUnread == 0) || offset + _numUnread <= 0)) && ccnt >= Math.max(0, offset + _numUnread)) {
                            Cache.addMessages(r.msgs);
                        }
                        if (startMsgID == 0 || startMsgID == -1) {
                            if (Messages.histories.get(Integer.valueOf(peer)) == null) {
                                Messages.histories.put(Integer.valueOf(peer), new ArrayList());
                            }
                            ArrayList<Message> ramCache2 = (ArrayList) Messages.histories.get(Integer.valueOf(peer));
                            if (ramCache2.size() > Math.max(offset + _numUnread, 0)) {
                                ramCache2.subList(Math.max(offset + _numUnread, 0), ramCache2.size()).clear();
                            }
                            if (ramCache2.size() == Math.max(offset + _numUnread, 0)) {
                                int len2 = ramCache2.size();
                                ramCache2.addAll(result);
                                Collections.reverse(ramCache2.subList(len2, result.size() + len2));
                            }
                        }
                        Cache.updateMessagesUnreadCount(Arrays.asList(new Pair(Integer.valueOf(peer), Integer.valueOf(r.unread))));
                        Log.i("vk", "Returinig peer " + peer + " history from network");
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse error) {
                        Log.i("vk", "FAIL " + error);
                        callback.onError(error.code, error.message);
                    }
                }).execSync();
                LongPollService.addMessage.release();
            }
        }).start();
    }

    public static Message send(int peer, String text, ArrayList<Attachment> attachments, ArrayList<?> fwd, int _id) {
        final Message m = new Message();
        final int id = _id == 0 ? VKApplication.context.getSharedPreferences("longpoll", 0).getInt("tmp_msg_id", -1) : _id;
        if (_id == 0) {
            VKApplication.context.getSharedPreferences("longpoll", 0).edit().putInt("tmp_msg_id", id - 1).commit();
        }
        m.id = id;
        m.peer = peer;
        m.out = peer != Global.uid;
        m.sender = Global.uid;
        m.time = TimeUtils.getCurrentTime();
        m.setText(text);
        m.attachments = new ArrayList<>();
        m.attachments.addAll(attachments);
        m.fwdMessages = new ArrayList<>();
        ArrayList<Integer> fwdIds = new ArrayList<>();
        if (fwd != null) {
            for (Object fm : fwd) {
                if (fm instanceof Message) {
                    fwdIds.add(Integer.valueOf(((Message) fm).id));
                    m.fwdMessages.add(((Message) fm).forward());
                }
                if (fm instanceof Message.FwdMessage) {
                    fwdIds.add(Integer.valueOf(((Message.FwdMessage) fm).id));
                    m.fwdMessages.add((Message.FwdMessage) fm);
                }
            }
        }
        GeoAttachment geo = null;
        Iterator<Attachment> it2 = attachments.iterator();
        while (true) {
            if (!it2.hasNext()) {
                break;
            }
            Attachment att = it2.next();
            if (att instanceof GeoAttachment) {
                attachments.remove(att);
                geo = (GeoAttachment) att;
                break;
            }
        }
        int uploadId = -1;
        for (Attachment att2 : attachments) {
            if (att2 instanceof PendingPhotoAttachment) {
                uploadId = ((PendingPhotoAttachment) att2).id;
            }
            if (att2 instanceof PendingDocumentAttachment) {
                uploadId = ((PendingDocumentAttachment) att2).did;
            }
            if (att2 instanceof PendingVideoAttachment) {
                uploadId = ((PendingVideoAttachment) att2).vid;
            }
        }
        if (uploadId == -1) {
            LongPollService.sendingMessages.add(m);
            sendLock.increment();
            new MessagesSend(peer, text, attachments, fwdIds, geo, id).setCallback(new Callback<Integer>() { // from class: com.vkontakte.android.data.Messages.12
                @Override // com.vkontakte.android.api.Callback
                public void success(Integer mid) {
                    Cache.setMessageID(m.id, m.peer, mid.intValue());
                    Intent intent = new Intent(Messages.ACTION_MESSAGE_ID_CHANGED);
                    intent.putExtra("oldID", m.id);
                    intent.putExtra("newID", mid);
                    VKApplication.context.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
                    m.id = mid.intValue();
                    m.time = TimeUtils.getCurrentTime();
                    Messages.removeFromSending(m);
                    Messages.broadcastNewMessage(m);
                    Messages.sendLock.decrement();
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                    Log.w("vk", "msg " + id + " failed to send with error " + error);
                    Messages.removeFromSending(m);
                    m.sendFailed = true;
                    Messages.add(m, null, VKApplication.context.getSharedPreferences(null, 0).getString("userphoto", ""));
                    Intent intent = new Intent(Messages.ACTION_SEND_FAILED);
                    intent.putExtra("id", m.id);
                    if (error.code == 7) {
                        intent.putExtra("privacy", true);
                    }
                    VKApplication.context.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
                    Messages.sendLock.decrement();
                }
            }).exec();
        } else {
            for (Attachment att3 : m.attachments) {
                if (att3 instanceof PendingPhotoAttachment) {
                    PendingPhotoAttachment pa = (PendingPhotoAttachment) att3;
                    if (!UploaderIntentService.hasTaskWithID(pa.id)) {
                        MessagesPhotoUploadTask task = new MessagesPhotoUploadTask(VKApplication.context, pa.fileUri);
                        task.setID(pa.id);
                        Upload.start(VKApplication.context, task);
                    }
                }
                if (att3 instanceof PendingDocumentAttachment) {
                    PendingDocumentAttachment pa2 = (PendingDocumentAttachment) att3;
                    if (!UploaderIntentService.hasTaskWithID(pa2.did)) {
                        DocumentUploadTask task2 = new DocumentUploadTask(VKApplication.context, pa2.url, Global.uid, true);
                        task2.setID(pa2.did);
                        Upload.start(VKApplication.context, task2);
                    }
                }
                if (att3 instanceof PendingVideoAttachment) {
                    PendingVideoAttachment pa3 = (PendingVideoAttachment) att3;
                    if (!UploaderIntentService.hasTaskWithID(pa3.vid)) {
                        VideoUploadTask task3 = new VideoUploadTask(VKApplication.context, pa3.vfile.urlExternal, pa3.vfile.title, "", true, Global.uid, false);
                        task3.setID(pa3.vid);
                        Upload.start(VKApplication.context, task3);
                    }
                }
            }
            pendingUploads.add(new Message(m));
        }
        add(m, null, VKApplication.context.getSharedPreferences(null, 0).getString("userphoto", ""));
        return m;
    }

    public static void uploadDone(int id, Attachment result) {
        Message msg = null;
        for (Message m : pendingUploads) {
            int i = 0;
            Iterator<Attachment> it2 = m.attachments.iterator();
            while (true) {
                if (!it2.hasNext()) {
                    break;
                }
                Attachment a = it2.next();
                if ((a instanceof PendingPhotoAttachment) && ((PendingPhotoAttachment) a).id == id) {
                    m.attachments.set(i, result);
                    add(m, null, VKApplication.context.getSharedPreferences(null, 0).getString("userphoto", ""));
                    msg = m;
                    break;
                } else if ((a instanceof PendingDocumentAttachment) && ((PendingDocumentAttachment) a).did == id) {
                    m.attachments.set(i, result);
                    add(m, null, VKApplication.context.getSharedPreferences(null, 0).getString("userphoto", ""));
                    msg = m;
                    break;
                } else {
                    if ((a instanceof PendingVideoAttachment) && ((PendingVideoAttachment) a).vid == id) {
                        m.attachments.set(i, result);
                        add(m, null, VKApplication.context.getSharedPreferences(null, 0).getString("userphoto", ""));
                        msg = m;
                        break;
                    }
                    i++;
                }
            }
            if (msg != null) {
                break;
            }
        }
        if (msg != null) {
            for (Attachment att : msg.attachments) {
                if ((att instanceof PendingPhotoAttachment) || (att instanceof PendingDocumentAttachment) || (att instanceof PendingVideoAttachment)) {
                    return;
                }
            }
            pendingUploads.remove(msg);
            GeoAttachment geo = null;
            ArrayList<Attachment> attachments = new ArrayList<>();
            attachments.addAll(msg.attachments);
            Iterator<Attachment> it3 = attachments.iterator();
            while (true) {
                if (!it3.hasNext()) {
                    break;
                }
                Attachment att2 = it3.next();
                if (att2 instanceof GeoAttachment) {
                    attachments.remove(att2);
                    geo = (GeoAttachment) att2;
                    break;
                }
            }
            ArrayList<Integer> fwdIds = new ArrayList<>();
            for (Message.FwdMessage fm : msg.fwdMessages) {
                fwdIds.add(Integer.valueOf(fm.id));
            }
            final Message m2 = msg;
            sendLock.increment();
            LongPollService.sendingMessages.add(m2);
            new MessagesSend(msg.peer, msg.text, attachments, fwdIds, geo, msg.id).setCallback(new Callback<Integer>() { // from class: com.vkontakte.android.data.Messages.13
                @Override // com.vkontakte.android.api.Callback
                public void success(Integer mid) {
                    Cache.setMessageID(m2.id, m2.peer, mid.intValue());
                    Intent intent = new Intent(Messages.ACTION_MESSAGE_ID_CHANGED);
                    intent.putExtra("oldID", m2.id);
                    intent.putExtra("newID", mid);
                    VKApplication.context.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
                    m2.id = mid.intValue();
                    Messages.removeFromSending(m2);
                    Messages.broadcastNewMessage(m2);
                    Messages.sendLock.decrement();
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                    Messages.removeFromSending(m2);
                    m2.sendFailed = true;
                    Messages.add(m2, null, VKApplication.context.getSharedPreferences(null, 0).getString("userphoto", ""));
                    Intent intent = new Intent(Messages.ACTION_SEND_FAILED);
                    intent.putExtra("id", m2.id);
                    if (error.code == 7) {
                        intent.putExtra("privacy", true);
                    }
                    VKApplication.context.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
                    Messages.sendLock.decrement();
                }
            }).exec();
        }
    }

    public static void uploadFailed(int id) {
        Message msg = null;
        for (Message m : pendingUploads) {
            Iterator<Attachment> it2 = m.attachments.iterator();
            while (true) {
                if (!it2.hasNext()) {
                    break;
                }
                Attachment a = it2.next();
                if ((a instanceof PendingPhotoAttachment) && ((PendingPhotoAttachment) a).id == id) {
                    msg = m;
                    break;
                }
            }
            if (msg != null) {
                break;
            }
        }
        if (msg != null) {
            pendingUploads.remove(msg);
            removeFromSending(msg);
            msg.sendFailed = true;
            add(msg, null, VKApplication.context.getSharedPreferences(null, 0).getString("userphoto", ""));
            Intent intent = new Intent(ACTION_SEND_FAILED);
            intent.putExtra("id", msg.id);
            VKApplication.context.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void removeFromSending(Message m) {
        Log.d("vk", "remove from sending: " + m.id);
        LongPollService.sendingMessages.remove(m);
        if (LongPollService.sendingMessages.size() == 0 && LongPollService.pendingReceivedMessages.size() > 0) {
            Iterator<Message> it2 = LongPollService.pendingReceivedMessages.iterator();
            while (true) {
                if (!it2.hasNext()) {
                    break;
                }
                Message msg = it2.next();
                if (msg.id == m.id) {
                    LongPollService.pendingReceivedMessages.remove(msg);
                    break;
                }
            }
            ArrayList<Message> toRemove = new ArrayList<>();
            for (Message msg2 : LongPollService.pendingReceivedMessages) {
                if (Cache.containsMessage(msg2.id)) {
                    toRemove.add(msg2);
                }
            }
            LongPollService.pendingReceivedMessages.removeAll(toRemove);
            if (LongPollService.pendingReceivedMessages.size() != 0) {
                Cache.addMessages(LongPollService.pendingReceivedMessages);
                Iterator<Message> it3 = LongPollService.pendingReceivedMessages.iterator();
                while (it3.hasNext()) {
                    broadcastNewMessage(it3.next());
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void broadcastNewMessage(final Message m) {
        ArrayList<Integer> ids = new ArrayList<>();
        ids.add(Integer.valueOf(m.peer));
        if (m.peer < 2000000000) {
            Friends.getUsers(ids, new Friends.GetUsersCallback() { // from class: com.vkontakte.android.data.Messages.14
                @Override // com.vkontakte.android.data.Friends.GetUsersCallback
                public void onUsersLoaded(ArrayList<UserProfile> users) {
                    Intent intent = new Intent(LongPollService.ACTION_NEW_MESSAGE);
                    intent.putExtra(LongPollService.EXTRA_MESSAGE, m);
                    intent.putExtra(LongPollService.EXTRA_PEER_ID, m.peer);
                    intent.putExtra("peer_profile", users.get(0));
                    intent.putExtra("sender_photo", VKApplication.context.getSharedPreferences(null, 0).getString("userphoto", ""));
                    VKApplication.context.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
                }
            });
        } else {
            getChatUsers(m.peer - 2000000000, new GetChatUsersCallback() { // from class: com.vkontakte.android.data.Messages.15
                @Override // com.vkontakte.android.data.Messages.GetChatUsersCallback
                public void onUsersLoaded(ArrayList<ChatUser> users, String title, String photo) {
                    UserProfile p = new UserProfile();
                    p.fullName = title;
                    p.uid = m.peer;
                    if (photo != null) {
                        p.photo = photo;
                    } else {
                        p.photo = Messages.createChatPhoto(users);
                    }
                    Intent intent = new Intent(LongPollService.ACTION_NEW_MESSAGE);
                    intent.putExtra(LongPollService.EXTRA_MESSAGE, m);
                    intent.putExtra(LongPollService.EXTRA_PEER_ID, m.peer);
                    intent.putExtra("peer_profile", p);
                    intent.putExtra("sender_photo", VKApplication.context.getSharedPreferences(null, 0).getString("userphoto", ""));
                    VKApplication.context.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
                }
            });
        }
    }

    public static void getChatUsers(final int chatID, final GetChatUsersCallback getChatUsersCallback) {
        if (Cache.needUpdateChat(chatID)) {
            Log.w("vk", "need update chat " + chatID);
            getChatUsersFromApi(chatID, getChatUsersCallback);
        } else {
            new Thread(new Runnable() { // from class: com.vkontakte.android.data.Messages.16
                @Override // java.lang.Runnable
                public void run() {
                    ArrayList<ChatUser> users = Cache.getChatUsers(chatID);
                    Log.d("vk", "get users from cache, size=" + users.size());
                    if (users.size() == 0) {
                        Log.d("vk", "cache returned empty list, fallback to api");
                        Messages.getChatUsersFromApi(chatID, getChatUsersCallback);
                    } else {
                        String[] info = Cache.getChatInfo(chatID);
                        getChatUsersCallback.onUsersLoaded(users, info[0], info[1]);
                    }
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void getChatUsersFromApi(final int chatID, final GetChatUsersCallback getChatUsersCallback) {
        new MessagesGetChat(chatID).setCallback(new Callback<MessagesGetChat.Result>() { // from class: com.vkontakte.android.data.Messages.17
            @Override // com.vkontakte.android.api.Callback
            public void success(MessagesGetChat.Result r) {
                Log.i("vk", "chat users loaded");
                UserProfile p = new UserProfile();
                p.uid = chatID + 2000000000;
                p.fullName = r.title;
                p.photo = r.photo;
                p.online = r.adminID;
                Bundle x = new Bundle();
                x.putInt("dnd", r.dnd);
                x.putBoolean("mute", r.mute);
                p.extra = x;
                ArrayList<UserProfile> al = new ArrayList<>();
                al.add(p);
                Cache.updatePeers(al, false);
                Cache.updateChat(chatID, r.title, r.users, r.photo);
                getChatUsersCallback.onUsersLoaded(r.users, r.title, r.photo);
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                ArrayList<ChatUser> users = new ArrayList<>();
                if (error.code == 100) {
                    Cache.updateChat(chatID, null, users, null);
                }
                getChatUsersCallback.onUsersLoaded(users, null, null);
            }
        }).exec();
    }

    public static void markAsRead(final ArrayList<Integer> ids) {
        new MessagesMarkAsRead(ids).setCallback(new ResultlessCallback() { // from class: com.vkontakte.android.data.Messages.18
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                Iterator it2 = ids.iterator();
                while (it2.hasNext()) {
                    int id = ((Integer) it2.next()).intValue();
                    Intent intent = new Intent(LongPollService.ACTION_MESSAGE_RSTATE_CHANGED);
                    intent.putExtra(LongPollService.EXTRA_MSG_ID, id);
                    intent.putExtra(LongPollService.EXTRA_READ_STATE, true);
                    VKApplication.context.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
                }
            }
        }).exec();
    }

    public static void deleteMessageLocally(int mid) {
        Cache.deleteMessages(Arrays.asList(Integer.valueOf(mid)));
        for (final DialogEntry d : dialogs) {
            if (d.lastMessage.id == mid) {
                dialogs.remove(d);
                getHistory(d.profile.uid, 0, 1, 0, new GetMessagesCallback() { // from class: com.vkontakte.android.data.Messages.19
                    @Override // com.vkontakte.android.data.Messages.GetMessagesCallback
                    public void onMessagesLoaded(ArrayList<Message> msgs, int offsetFromEnd) {
                        if (msgs.size() > 0) {
                            d.lastMessage = msgs.get(0);
                            if (d.profile.uid > 2000000000) {
                                d.lastMessagePhoto = Friends.getUsersBlocking(Arrays.asList(Integer.valueOf(d.lastMessage.sender))).get(0).photo;
                            }
                            int prevTime = Integer.MAX_VALUE;
                            int i = 0;
                            while (true) {
                                if (i < Messages.dialogs.size()) {
                                    if (d.lastMessage.time < prevTime || ((DialogEntry) Messages.dialogs.get(i)).lastMessage.time > d.lastMessage.time) {
                                        prevTime = ((DialogEntry) Messages.dialogs.get(i)).lastMessage.time;
                                        i++;
                                    } else {
                                        Messages.dialogs.add(Math.max(i - 1, 0), d);
                                        break;
                                    }
                                } else {
                                    break;
                                }
                            }
                        }
                        Intent intent = new Intent(LongPollService.ACTION_REFRESH_DIALOGS_LIST);
                        intent.putExtra("no_refresh_chat", true);
                        VKApplication.context.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
                    }

                    @Override // com.vkontakte.android.data.Messages.GetMessagesCallback
                    public void onError(int code, String msg) {
                    }
                });
                return;
            }
        }
    }

    public static void delete(List<Integer> _ids, boolean onlyLocal) {
        try {
            updateLock.acquire();
        } catch (Exception e) {
        }
        Map<Integer, ArrayList<Message>> histories2 = histories.snapshot();
        Set<Integer> cachedChats = histories2.keySet();
        Iterator<Integer> it2 = cachedChats.iterator();
        while (it2.hasNext()) {
            int peer = it2.next().intValue();
            Iterator<Message> history = histories2.get(Integer.valueOf(peer)).iterator();
            while (history.hasNext()) {
                Message msg = history.next();
                if (_ids.contains(Integer.valueOf(msg.id))) {
                    history.remove();
                }
            }
        }
        updateLock.release();
        ArrayList<Integer> failed = new ArrayList<>();
        final ArrayList<Integer> ids = new ArrayList<>();
        ids.addAll(_ids);
        Iterator<Integer> it3 = ids.iterator();
        while (it3.hasNext()) {
            int id = it3.next().intValue();
            if (id < 0) {
                failed.add(Integer.valueOf(id));
            }
        }
        Cache.deleteMessages(failed);
        Iterator<Integer> it4 = failed.iterator();
        while (it4.hasNext()) {
            int id2 = it4.next().intValue();
            Intent intent = new Intent(LongPollService.ACTION_MESSAGE_DELETED);
            intent.putExtra(LongPollService.EXTRA_MSG_ID, id2);
            VKApplication.context.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
        }
        ids.removeAll(failed);
        if (ids.size() > 0 && !onlyLocal) {
            new MessagesDelete(ids).setCallback(new ResultlessCallback((Context) null) { // from class: com.vkontakte.android.data.Messages.20
                @Override // com.vkontakte.android.api.ResultlessCallback
                public void success() {
                    Cache.deleteMessages(ids);
                }
            }).exec();
        }
    }

    public static int getChatAdmin(int chatID) {
        return Cache.getChatAdmin(chatID);
    }

    public static void applyActions(ArrayList<MessagesAction> actions) {
        Cache.applyMessagesActions(actions);
        histories.evictAll();
        try {
            updateLock.acquire();
        } catch (Exception e) {
        }
        dialogs.clear();
        dialogs.addAll(Cache.getDialogs(0, 20));
        ArrayList<Integer> uids = new ArrayList<>();
        for (DialogEntry e2 : dialogs) {
            if (e2.profile.uid > 2000000000 && !e2.lastMessage.out && !uids.contains(Integer.valueOf(e2.lastMessage.sender))) {
                uids.add(Integer.valueOf(e2.lastMessage.sender));
            }
            if (e2.profile.uid < 2000000000 && e2.profile.photo == null && !uids.contains(Integer.valueOf(e2.profile.uid))) {
                uids.add(Integer.valueOf(e2.profile.uid));
            }
        }
        updateLock.release();
        Friends.getUsers(uids, new Friends.GetUsersCallback() { // from class: com.vkontakte.android.data.Messages.21
            @Override // com.vkontakte.android.data.Friends.GetUsersCallback
            public void onUsersLoaded(ArrayList<UserProfile> users) {
                Log.i("vk", "On users loaded " + users);
                HashMap<Integer, UserProfile> u = new HashMap<>();
                for (UserProfile p : users) {
                    u.put(Integer.valueOf(p.uid), p);
                }
                Log.d("vk", "U=" + u);
                try {
                    Messages.updateLock.acquire();
                } catch (Exception e3) {
                }
                for (DialogEntry e4 : Messages.dialogs) {
                    if (e4.profile.uid > 2000000000 && !e4.lastMessage.out) {
                        if (u.containsKey(Integer.valueOf(e4.lastMessage.sender))) {
                            e4.lastMessagePhoto = u.get(Integer.valueOf(e4.lastMessage.sender)).photo;
                        } else {
                            Log.e("vk", "Can't find photo for " + e4.lastMessage.sender);
                        }
                    }
                    if (e4.profile.uid < 2000000000 && e4.profile.photo == null) {
                        if (u.containsKey(Integer.valueOf(e4.profile.uid))) {
                            e4.profile = u.get(Integer.valueOf(e4.profile.uid));
                        } else {
                            Log.e("vk", "Can't find profile for " + e4.profile.uid);
                        }
                    }
                }
                Messages.updateLock.release();
            }
        });
    }

    public static void reset() {
        VKApplication.context.getSharedPreferences("longpoll", 0).edit().putInt("pts", 0).commit();
        try {
            updateLock.acquire();
        } catch (Exception e) {
        }
        dialogs.clear();
        updateLock.release();
        histories.evictAll();
        pendingUploads.clear();
    }

    public static void removeDialog(int peer) {
        Cache.deleteDialog(peer);
        histories.remove(Integer.valueOf(peer));
        try {
            updateLock.acquire();
        } catch (Exception e) {
        }
        Iterator<DialogEntry> itr = dialogs.iterator();
        while (true) {
            if (!itr.hasNext()) {
                break;
            }
            DialogEntry e2 = itr.next();
            if (e2.profile.uid == peer) {
                itr.remove();
                break;
            }
        }
        updateLock.release();
    }

    public static void resetCache() {
        Cache.deleteAllMessages();
        if (loadDlgsReq != null) {
            loadDlgsReq.cancel();
            loadDlgsReq = null;
        }
    }

    public static long getLastUpdated() {
        if (lastUpdated == -1) {
            lastUpdated = VKApplication.context.getSharedPreferences("msg", 0).getLong("updated", lastUpdated);
        }
        return lastUpdated;
    }

    public static void search(String q, int offset, int count, final SearchCallback callback) {
        new MessagesSearch(q, offset, count).setCallback(new Callback<MessagesSearch.Result>() { // from class: com.vkontakte.android.data.Messages.22
            @Override // com.vkontakte.android.api.Callback
            public void success(final MessagesSearch.Result r) {
                ArrayList<Integer> uids = new ArrayList<>();
                for (Message m : r.msgs) {
                    if (!uids.contains(Integer.valueOf(m.peer)) && m.peer < 2000000000) {
                        uids.add(Integer.valueOf(m.peer));
                    }
                    if (!uids.contains(Integer.valueOf(m.sender))) {
                        uids.add(Integer.valueOf(m.sender));
                    }
                }
                for (UserProfile c : r.chats) {
                    if (c.photo.startsWith("M")) {
                        String[] ids = c.photo.split(",");
                        for (int i = 1; i < ids.length; i++) {
                            try {
                                int uid = Integer.parseInt(ids[i]);
                                if (!uids.contains(Integer.valueOf(uid))) {
                                    uids.add(Integer.valueOf(uid));
                                }
                            } catch (Exception e) {
                            }
                        }
                    }
                }
                Friends.getUsers(uids, new Friends.GetUsersCallback() { // from class: com.vkontakte.android.data.Messages.22.1
                    @Override // com.vkontakte.android.data.Friends.GetUsersCallback
                    public void onUsersLoaded(ArrayList<UserProfile> users) {
                        HashMap<Integer, UserProfile> u = new HashMap<>();
                        for (UserProfile p : users) {
                            u.put(Integer.valueOf(p.uid), p);
                        }
                        for (UserProfile c2 : r.chats) {
                            if (c2.photo.startsWith("M")) {
                                String[] ids2 = c2.photo.split(",");
                                ArrayList<String> ph = new ArrayList<>();
                                ph.add("M");
                                for (int i2 = 1; i2 < ids2.length; i2++) {
                                    try {
                                        int uid2 = Integer.parseInt(ids2[i2]);
                                        ph.add(u.get(Integer.valueOf(uid2)).photo);
                                    } catch (Exception e2) {
                                    }
                                }
                                c2.photo = TextUtils.join("|", ph);
                            }
                            u.put(Integer.valueOf(c2.uid), c2);
                        }
                        ArrayList<DialogEntry> result = new ArrayList<>();
                        for (Message m2 : r.msgs) {
                            DialogEntry e3 = new DialogEntry();
                            e3.lastMessage = m2;
                            e3.lastMessagePhoto = u.get(Integer.valueOf(m2.sender)).photo;
                            e3.profile = u.get(Integer.valueOf(m2.peer));
                            result.add(e3);
                        }
                        if (callback != null) {
                            callback.onDialogsLoaded(result, r.msgs.total());
                        }
                    }
                });
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                if (callback != null) {
                    callback.onError(error.code, error.message);
                }
            }
        }).exec();
    }

    private static Bitmap createShortcutIcon(String url) {
        ActivityManager am = (ActivityManager) VKApplication.context.getSystemService("activity");
        int iconSize = Build.VERSION.SDK_INT < 11 ? Global.scale(48.0f) : am.getLauncherLargeIconSize();
        Bitmap photo = ImageCache.get(url);
        Bitmap icon = Bitmap.createBitmap(iconSize, iconSize, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(icon);
        Paint paint = new Paint();
        paint.setColor(ViewCompat.MEASURED_STATE_MASK);
        paint.setAntiAlias(true);
        paint.setFilterBitmap(true);
        c.drawColor(ViewCompat.MEASURED_STATE_MASK, PorterDuff.Mode.CLEAR);
        c.drawRoundRect(new RectF(0.0f, 0.0f, c.getWidth(), c.getHeight()), c.getWidth() / 15, c.getWidth() / 15, paint);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        c.drawBitmap(photo, (Rect) null, new Rect(0, 0, c.getWidth(), c.getHeight()), paint);
        return icon;
    }

    public static Intent getShortcutIntent(UserProfile profile) {
        Bitmap icon = createShortcutIcon(profile.photo);
        Intent sIntent = new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://openvk.xyz/write" + profile.uid));
        sIntent.addFlags(DriveFile.MODE_READ_ONLY);
        Intent intent = new Intent("com.android.launcher.action.INSTALL_SHORTCUT");
        intent.putExtra("android.intent.extra.shortcut.INTENT", sIntent);
        intent.putExtra("android.intent.extra.shortcut.NAME", profile.fullName);
        intent.putExtra("android.intent.extra.shortcut.ICON", icon);
        return intent;
    }

    public static String createChatPhoto(ArrayList<ChatUser> users) {
        ArrayList<String> pp = new ArrayList<>();
        pp.add("M");
        for (int i = 0; i < users.size(); i++) {
            ChatUser cu = users.get(i);
            if (cu.user.uid != Global.uid && !pp.contains(cu.user.photo)) {
                pp.add(cu.user.photo);
                if (pp.size() == 5) {
                    break;
                }
            }
        }
        String ph = TextUtils.join("|", pp);
        return ph;
    }

    public static void setDnd(int peer, int time, boolean mute) {
    }
}
