package com.vkontakte.android.data;

import android.content.Context;
import android.content.Intent;
import android.preference.PreferenceManager;
import android.util.LruCache;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.NetworkStateReceiver;
import com.vkontakte.android.SearchIndexer;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.Group;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.friends.FriendsAdd;
import com.vkontakte.android.api.friends.FriendsDelete;
import com.vkontakte.android.api.friends.FriendsGet;
import com.vkontakte.android.api.users.UsersGet;
import com.vkontakte.android.cache.Cache;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Semaphore;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class Friends {
    public static final String ACTION_FRIEND_LIST_CHANGED = "com.vkontakte.android.FRIEND_LIST_CHANGED";
    public static final String ACTION_FRIEND_REQUESTS_CHANGED = "com.vkontakte.android.FRIEND_REQUESTS_CHANGED";
    public static final int CASE_ABL = 5;
    public static final int CASE_ACC = 3;
    public static final int CASE_DAT = 2;
    public static final int CASE_GEN = 1;
    public static final int CASE_INS = 4;
    public static final int CASE_NOM = 0;
    private static final boolean DEBUG = false;
    public static final int IMPORT_SERVICE_CONTACTS = 0;
    public static final int IMPORT_SERVICE_FACEBOOK = 2;
    public static final int IMPORT_SERVICE_GOOGLE = 1;
    public static final int IMPORT_SERVICE_MAIL = 3;
    private static final int SORT_FIRST = 1;
    private static final int SORT_HINTS = 0;
    private static final int SORT_LAST = 2;
    private static ArrayList<UserProfile> friends;
    private static ArrayList<Integer> hints = new ArrayList<>();
    private static ArrayList<Folder> lists = new ArrayList<>();
    private static LruCache<Integer, UserProfile> users = new LruCache<>(100);
    private static SearchIndexer<UserProfile> index = new SearchIndexer<>();
    private static boolean loadedOnlines = false;
    private static Semaphore semaphore = new Semaphore(1, true);
    private static boolean loading = false;
    private static ArrayList<Section> sections = new ArrayList<>();
    private static boolean sorting = false;

    public interface GetImportedContactsCallback {
        void onUsersLoaded(ArrayList<UserProfile> arrayList, ArrayList<UserProfile> arrayList2);
    }

    public interface GetOnlinesCallback {
        void onOnlinesLoaded(HashMap<Integer, Integer> map);
    }

    public interface GetUsersCallback {
        void onUsersLoaded(ArrayList<UserProfile> arrayList);
    }

    public static class Section {
        public List<UserProfile> list;
        public int startPos;
        public String title;
    }

    static {
        friends = Cache.getFriends();
        friends = new ArrayList<>();
    }

    public static void reload(final boolean forceNetwork) {
        if (!loading) {
            new Thread(new Runnable() { // from class: com.vkontakte.android.data.Friends.1
                @Override // java.lang.Runnable
                public void run() {
                    ArrayList<UserProfile> result = new ArrayList<>();
                    if (!forceNetwork) {
                        result = Cache.getFriends();
                        ArrayList unused = Friends.lists = Cache.getFriendLists();
                    }
                    if (forceNetwork || result.size() == 0) {
                        boolean unused2 = Friends.loading = true;
                        new FriendsGet(Global.uid, false).setCallback(new Callback<FriendsGet.Result>() { // from class: com.vkontakte.android.data.Friends.1.1
                            @Override // com.vkontakte.android.api.Callback
                            public void success(FriendsGet.Result result2) {
                                try {
                                    Friends.semaphore.acquire();
                                } catch (Exception e) {
                                }
                                Friends.friends.clear();
                                Friends.friends.addAll(result2.friends);
                                Friends.semaphore.release();
                                Friends.hints.clear();
                                for (UserProfile p : result2.friends) {
                                    Friends.hints.add(Integer.valueOf(p.uid));
                                }
                                Cache.updateFriends(result2.friends, true);
                                Friends.index.bind(Friends.friends);
                                Friends.updateIndex();
                                Friends.updateSorting();
                                Friends.lists.clear();
                                Friends.lists.addAll(result2.lists);
                                Cache.updateFriendLists(Friends.lists, true);
                                VKApplication.context.sendBroadcast(new Intent(Friends.ACTION_FRIEND_LIST_CHANGED));
                                boolean unused3 = Friends.loadedOnlines = true;
                                boolean unused4 = Friends.loading = false;
                            }

                            @Override // com.vkontakte.android.api.Callback
                            public void fail(APIRequest.ErrorResponse error) {
                                ArrayList unused3 = Friends.friends = Cache.getFriends();
                                ArrayList unused4 = Friends.lists = Cache.getFriendLists();
                                Log.w("vk", "reload friends failed, got " + Friends.friends.size() + " from cache");
                                Friends.index.bind(Friends.friends);
                                Friends.updateIndex();
                                Friends.updateSorting();
                                VKApplication.context.sendBroadcast(new Intent(Friends.ACTION_FRIEND_LIST_CHANGED));
                                boolean unused5 = Friends.loadedOnlines = true;
                                boolean unused6 = Friends.loading = false;
                            }
                        }).setBackground(true).exec();
                        return;
                    }
                    try {
                        Friends.semaphore.acquire();
                    } catch (Exception e) {
                    }
                    HashMap<Integer, Integer> onlines = new HashMap<>();
                    for (UserProfile p : Friends.friends) {
                        onlines.put(Integer.valueOf(p.uid), Integer.valueOf(p.online));
                    }
                    ArrayList unused3 = Friends.friends = result;
                    for (UserProfile p2 : Friends.friends) {
                        if (onlines.containsKey(Integer.valueOf(p2.uid))) {
                            p2.online = onlines.get(Integer.valueOf(p2.uid)).intValue();
                        }
                    }
                    Friends.semaphore.release();
                    Friends.index.bind(Friends.friends);
                    Friends.updateIndex();
                    Friends.updateSorting();
                    VKApplication.context.sendBroadcast(new Intent(Friends.ACTION_FRIEND_LIST_CHANGED));
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void updateIndex() {
        index.build();
        UserProfile me = new UserProfile();
        me.uid = Global.uid;
        String[] sp = VKApplication.context.getSharedPreferences(null, 0).getString("username", "").split(" ", 2);
        me.firstName = sp[0];
        me.lastName = sp[1];
        me.fullName = me.firstName + " " + me.lastName;
        me.photo = VKApplication.context.getSharedPreferences(null, 0).getString("userphoto", "");
        index.add(me);
    }

    public static boolean isFriend(int uid) {
        for (UserProfile user : friends) {
            if (user.uid == uid) {
                return true;
            }
        }
        return false;
    }

    public static void getFriends(ArrayList<UserProfile> out) {
        if (!loadedOnlines && NetworkStateReceiver.isConnected()) {
            reload(true);
        }
        out.addAll(friends);
    }

    public static int getOnlineStatus(int uid) {
        try {
            semaphore.acquire();
        } catch (Exception e) {
        }
        for (UserProfile user : friends) {
            if (user.uid == uid) {
                semaphore.release();
                return user.online;
            }
        }
        semaphore.release();
        return 0;
    }

    public static UserProfile get(int uid) {
        try {
            semaphore.acquire();
        } catch (Exception e) {
        }
        for (UserProfile user : friends) {
            if (user.uid == uid) {
                semaphore.release();
                return user;
            }
        }
        semaphore.release();
        return null;
    }

    public static UserProfile getFromAll(int uid) {
        try {
            semaphore.acquire();
        } catch (Exception e) {
        }
        for (UserProfile user : friends) {
            if (user.uid == uid) {
                semaphore.release();
                return user;
            }
        }
        semaphore.release();
        UserProfile p = users.get(Integer.valueOf(uid));
        if (p == null) {
            ArrayList<UserProfile> fromCache = Cache.getUsers(Arrays.asList(Integer.valueOf(uid)), false);
            if (fromCache.size() > 0) {
                UserProfile p2 = fromCache.get(0);
                users.put(Integer.valueOf(p2.uid), p2);
                return p2;
            }
            ArrayList<UserProfile> pp = Cache.getUsers(Arrays.asList(Integer.valueOf(uid)), true);
            if (pp.size() > 0) {
                UserProfile p3 = pp.get(0);
                users.put(Integer.valueOf(p3.uid), p3);
                return p3;
            }
            return null;
        }
        return p;
    }

    public static void add(final UserProfile profile) {
        new FriendsAdd(profile.uid, null).setCallback(new SimpleCallback<Integer>((Context) null) { // from class: com.vkontakte.android.data.Friends.2
            @Override // com.vkontakte.android.api.Callback
            public void success(Integer result) {
                if (result.intValue() == 2) {
                    Friends.addLocally(profile);
                }
                LongPollService.updateCounters();
            }
        }).setBackground(true).persist(null, null).exec();
    }

    public static void delete(int uid) {
        new FriendsDelete(uid).setCallback(new SimpleCallback<Integer>((Context) null) { // from class: com.vkontakte.android.data.Friends.3
            @Override // com.vkontakte.android.api.Callback
            public void success(Integer result) {
                VKApplication.context.sendBroadcast(new Intent(Friends.ACTION_FRIEND_REQUESTS_CHANGED));
                LongPollService.updateCounters();
            }
        }).setBackground(true).persist(null, null).exec();
    }

    public static void addLocally(UserProfile user) {
        try {
            semaphore.acquire();
        } catch (Exception e) {
        }
        friends.add(user);
        semaphore.release();
        ArrayList<UserProfile> al = new ArrayList<>();
        al.add(user);
        hints.add(Math.min(hints.size(), 4), Integer.valueOf(user.uid));
        Cache.updateFriends(al, false);
        index.add(user);
        VKApplication.context.sendBroadcast(new Intent(ACTION_FRIEND_LIST_CHANGED));
    }

    public static void removeLocally(int uid) {
        UserProfile p = get(uid);
        try {
            semaphore.acquire();
        } catch (Exception e) {
        }
        friends.remove(p);
        hints.remove(Integer.valueOf(uid));
        semaphore.release();
        Cache.removeFriend(uid);
        updateIndex();
        VKApplication.context.sendBroadcast(new Intent(ACTION_FRIEND_LIST_CHANGED));
    }

    public static void setOnlines(ArrayList<Integer> onlines, ArrayList<Integer> mobileOnlines) {
        try {
            semaphore.acquire();
        } catch (Exception e) {
        }
        for (UserProfile user : friends) {
            if (onlines.contains(Integer.valueOf(user.uid))) {
                user.online = 1;
            } else if (mobileOnlines.contains(Integer.valueOf(user.uid))) {
                user.online = 3;
            } else {
                user.online = 0;
            }
        }
        semaphore.release();
    }

    public static void setOnlineStatus(int uid, int status) {
        try {
            semaphore.acquire();
        } catch (Exception e) {
        }
        Iterator<UserProfile> it2 = friends.iterator();
        while (true) {
            if (!it2.hasNext()) {
                break;
            }
            UserProfile user = it2.next();
            if (user.uid == uid) {
                user.online = status;
                break;
            }
        }
        semaphore.release();
    }

    public static void intersect(ArrayList<UserProfile> list, ArrayList<UserProfile> result) {
        try {
            semaphore.acquire();
        } catch (Exception e) {
        }
        ArrayList<Integer> uids = new ArrayList<>();
        Iterator<UserProfile> it2 = friends.iterator();
        while (it2.hasNext()) {
            uids.add(Integer.valueOf(it2.next().uid));
        }
        semaphore.release();
        for (UserProfile p : list) {
            if (uids.contains(Integer.valueOf(p.uid))) {
                result.add(p);
            }
        }
    }

    private static UserProfile getGroup(int gid) {
        Group g = Groups.getById(Math.abs(gid));
        if (g == null) {
            return null;
        }
        UserProfile user = new UserProfile();
        user.uid = -g.id;
        user.fullName = g.name;
        user.photo = g.photo;
        return user;
    }

    public static void getUsers(List<Integer> uids, GetUsersCallback callback) {
        getUsers(uids, callback, 0);
    }

    public static void getUsers(List<Integer> uids, final GetUsersCallback callback, final int nameCase) {
        final ArrayList<Integer> ids = new ArrayList<>();
        ids.addAll(uids);
        ids.remove((Object) 0);
        final ArrayList<UserProfile> profiles = new ArrayList<>();
        Iterator<Integer> it2 = uids.iterator();
        while (it2.hasNext()) {
            int uid = it2.next().intValue();
            UserProfile p = (uid > 0 || uid < -2000000000) ? users.get(Integer.valueOf((nameCase << 24) | uid)) : getGroup(uid);
            if (p != null) {
                profiles.add(p);
                ids.remove(Integer.valueOf(p.uid));
            }
        }
        if (nameCase == 0) {
            Iterator<Integer> it3 = uids.iterator();
            while (it3.hasNext()) {
                int uid2 = it3.next().intValue();
                if (uid2 >= 0) {
                    Iterator<UserProfile> it4 = friends.iterator();
                    while (true) {
                        if (it4.hasNext()) {
                            UserProfile p2 = it4.next();
                            if (p2.uid == uid2) {
                                profiles.add(p2);
                                ids.remove(Integer.valueOf(p2.uid));
                                break;
                            }
                        }
                    }
                }
            }
        }
        if (ids.size() == 0) {
            callback.onUsersLoaded(profiles);
        } else {
            new Thread(new Runnable() { // from class: com.vkontakte.android.data.Friends.4
                @Override // java.lang.Runnable
                public void run() {
                    if (ids.size() > 0) {
                        ArrayList<UserProfile> fromCache = Cache.getUsers(ids, false, nameCase);
                        profiles.addAll(fromCache);
                        for (UserProfile p3 : fromCache) {
                            ids.remove(Integer.valueOf(p3.uid));
                            Friends.users.put(Integer.valueOf(p3.uid | (nameCase << 24)), p3);
                        }
                    }
                    if (ids.size() > 0) {
                        new UsersGet(ids, nameCase).setCallback(new Callback<ArrayList<UserProfile>>() { // from class: com.vkontakte.android.data.Friends.4.1
                            @Override // com.vkontakte.android.api.Callback
                            public void success(ArrayList<UserProfile> r) {
                                Cache.updatePeers(r, true, nameCase);
                                for (UserProfile p4 : r) {
                                    Friends.users.put(Integer.valueOf(p4.uid | (nameCase << 24)), p4);
                                }
                                profiles.addAll(r);
                            }

                            @Override // com.vkontakte.android.api.Callback
                            public void fail(APIRequest.ErrorResponse err) {
                                ArrayList<UserProfile> fromCache2 = Cache.getUsers(ids, true, nameCase);
                                profiles.addAll(fromCache2);
                            }
                        }).execSync();
                    }
                    callback.onUsersLoaded(profiles);
                }
            }).start();
        }
    }

    public static ArrayList<UserProfile> getUsersBlocking(List<Integer> uids) {
        return getUsersBlocking(uids, 0);
    }

    public static ArrayList<UserProfile> getUsersBlocking(List<Integer> uids, int nameCase) {
        final ArrayList<UserProfile> result = new ArrayList<>();
        if (uids.size() != 0) {
            final Object lock = new Object();
            final boolean[] done = {false};
            getUsers(uids, new GetUsersCallback() { // from class: com.vkontakte.android.data.Friends.5
                @Override // com.vkontakte.android.data.Friends.GetUsersCallback
                public void onUsersLoaded(ArrayList<UserProfile> users2) {
                    result.addAll(users2);
                    done[0] = true;
                    synchronized (lock) {
                        lock.notify();
                    }
                }
            }, nameCase);
            synchronized (lock) {
                if (!done[0]) {
                    try {
                        lock.wait();
                    } catch (Exception e) {
                    }
                }
            }
        }
        return result;
    }

    public static void getImportedContacts(final int service, final GetImportedContactsCallback callback) {
        new Thread(new Runnable() { // from class: com.vkontakte.android.data.Friends.6
            @Override // java.lang.Runnable
            public void run() {
                ArrayList<UserProfile> users2 = Cache.getImportedContacts(service);
                HashMap<Integer, String> descs = new HashMap<>();
                ArrayList<Integer> reqs = new ArrayList<>();
                ArrayList<Integer> needProfiles = new ArrayList<>();
                for (UserProfile u : users2) {
                    if (u.uid > 0) {
                        needProfiles.add(Integer.valueOf(u.uid));
                        descs.put(Integer.valueOf(u.uid), u.university);
                        if (u.isFriend) {
                            reqs.add(Integer.valueOf(u.uid));
                        }
                    }
                }
                ArrayList<UserProfile> profiles = Cache.getUsers(needProfiles, true);
                for (UserProfile profile : profiles) {
                    profile.university = descs.get(Integer.valueOf(profile.uid));
                }
                Iterator<UserProfile> itr = users2.iterator();
                while (itr.hasNext()) {
                    UserProfile p = itr.next();
                    if (p.uid > 0) {
                        itr.remove();
                    }
                }
                callback.onUsersLoaded(profiles, users2);
            }
        }).start();
    }

    public static void saveImportedContacts(int service, List<UserProfile> users2, List<UserProfile> notOnVk) {
        Cache.updatePeers(users2, false);
        Cache.saveImportedContacts(users2, service, true);
        Cache.saveImportedContacts(notOnVk, service, false);
    }

    public static void reset() {
        try {
            semaphore.acquire();
        } catch (Exception e) {
        }
        friends.clear();
        hints.clear();
        lists.clear();
        users.evictAll();
        semaphore.release();
    }

    public static List<UserProfile> search(String q) {
        return index.search(q);
    }

    public static void getLists(List<Folder> out) {
        out.addAll(lists);
    }

    public static void updateSorting() {
    }

    public static ArrayList<Section> createSections(List<UserProfile> users2) {
        String str = "";
        String pref = PreferenceManager.getDefaultSharedPreferences(VKApplication.context).getString("friendsOrderNew", "firstname");
        int sortPref = 0;
        if ("hints".equals(pref)) {
            sortPref = 0;
        } else if ("firstname".equals(pref)) {
            sortPref = 1;
        } else if ("lastname".equals(pref)) {
            sortPref = 2;
        }
        ArrayList<Section> result = new ArrayList<>();
        if (sortPref != 0) {
            Log.d("vk", Thread.currentThread().getName() + " Create sections thread start, users size=" + users2.size());
            boolean firstName = sortPref == 1;
            Section curSection = null;
            for (UserProfile p : users2) {
                if (firstName) {
                    p.university = p.firstName + " " + p.lastName;
                } else {
                    p.university = p.lastName + " " + p.firstName;
                }
            }
            Collections.sort(users2, new Comparator<UserProfile>() { // from class: com.vkontakte.android.data.Friends.7
                @Override // java.util.Comparator
                public int compare(UserProfile lhs, UserProfile rhs) {
                    if (rhs == null || lhs == null) {
                        return 0;
                    }
                    return lhs.university.compareToIgnoreCase(rhs.university);
                }
            });
            Iterator<UserProfile> it2 = users2.iterator();
            while (it2.hasNext()) {
                it2.next().university = null;
            }
            char fc = 0;
            int offset = 0;
            for (UserProfile user : users2) {
                if (!firstName) {
                    str = user.lastName;
                } else {
                    try {
                        str = user.firstName;
                    } catch (Exception e) {
                        Log.w("vk", e);
                    }
                }
                if (str.charAt(0) != fc) {
                    fc = (firstName ? user.firstName : user.lastName).charAt(0);
                    offset += curSection != null ? curSection.list.size() + 1 : 0;
                    Section curSection2 = new Section();
                    try {
                        curSection2.title = (fc + "").toUpperCase();
                        curSection2.list = new ArrayList();
                        result.add(curSection2);
                        curSection = curSection2;
                    } catch (Exception e2) {
                        curSection = curSection2;
                        Log.w("vk", e2);
                    }
                }
                curSection.list.add(user);
            }
            Log.d("vk", Thread.currentThread().getName() + " Create sections done, " + result.size());
        } else {
            Section s = new Section();
            s.list = users2;
            result.add(s);
        }
        return result;
    }

    public static void getSortedFriends(List<Section> out) {
        for (Section section : sections) {
            Section s = new Section();
            s.title = section.title;
            s.list = new ArrayList();
            s.list.addAll(section.list);
            out.add(s);
        }
    }

    public static void resultFromApi(JSONObject resp, JSONObject data) {
    }

    public static void getNonFriendOnlines(List<Integer> ids, GetOnlinesCallback callback) {
    }

    public static class Folder {
        public int id;
        public String name;

        public String toString() {
            return this.name;
        }
    }
}
