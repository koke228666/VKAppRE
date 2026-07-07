package com.vkontakte.android.cache;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import android.util.Pair;
import android.util.SparseArray;
import com.facebook.AppEventsConstants;
import com.facebook.internal.ServerProtocol;
import com.google.android.gms.plus.PlusShare;
import com.vkontakte.android.Attachment;
import com.vkontakte.android.ChatUser;
import com.vkontakte.android.DialogEntry;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.Message;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.data.PersistentAPIRequest;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Semaphore;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class Cache {
    private static final boolean DEBUG = false;
    private static Semaphore lockSemaphore = new Semaphore(1, false);

    private static class OpenHelper extends SQLiteOpenHelper {
        public OpenHelper(Context context) {
            super(context, "vk.db", (SQLiteDatabase.CursorFactory) null, 45);
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onCreate(SQLiteDatabase db) {
            CacheTables.createCache(db);
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            onCreate(db);
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public SQLiteDatabase getWritableDatabase() {
            SQLiteDatabase db = null;
            while (true) {
                try {
                    db = super.getWritableDatabase();
                    db.setLockingEnabled(false);
                } catch (Exception e) {
                    try {
                        Thread.sleep(100L);
                    } catch (Exception e2) {
                    }
                }
                if (db.isDbLockedByOtherThreads()) {
                    db.close();
                } else {
                    return db;
                }
            }
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public SQLiteDatabase getReadableDatabase() {
            SQLiteDatabase db = null;
            while (true) {
                try {
                    db = super.getReadableDatabase();
                    db.setLockingEnabled(false);
                } catch (Exception e) {
                    try {
                        Thread.sleep(100L);
                    } catch (Exception e2) {
                    }
                }
                if (db.isDbLockedByOtherThreads()) {
                    db.close();
                } else {
                    return db;
                }
            }
        }
    }

    public static ArrayList<UserProfile> getBirthdays(long date) {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getReadableDatabase();
        ArrayList<UserProfile> result = new ArrayList<>();
        try {
            Date d = new Date(date);
            Date d2 = new Date(86400000 + date);
            Cursor cursor = db.rawQuery("SELECT * FROM birthdays JOIN users ON users.uid=birthdays.uid WHERE " + String.format(Locale.US, "(bday=%d AND bmonth=%d) OR (bday=%d AND bmonth=%d)", Integer.valueOf(d.getDate()), Integer.valueOf(d.getMonth() + 1), Integer.valueOf(d2.getDate()), Integer.valueOf(d2.getMonth() + 1)) + " ORDER BY bmonth,bday", null);
            if (cursor != null && cursor.getCount() > 0) {
                int i = 0;
                ContentValues values = new ContentValues();
                cursor.moveToFirst();
                do {
                    DatabaseUtils.cursorRowToContentValues(cursor, values);
                    UserProfile profile = new UserProfile();
                    profile.uid = values.getAsInteger(GiftCategoryFragment.Extra.User).intValue();
                    profile.firstName = values.getAsString("firstname");
                    profile.lastName = values.getAsString("lastname");
                    profile.fullName = profile.firstName + " " + profile.lastName;
                    profile.photo = values.getAsString("photo_small");
                    profile.bdate = values.getAsInteger("bday") + "." + values.getAsInteger("bmonth") + (values.getAsInteger("byear") != null ? "." + values.getAsInteger("byear") : "");
                    profile.university = values.getAsString("name_r");
                    result.add(profile);
                    i++;
                } while (cursor.moveToNext());
            }
            cursor.close();
        } catch (Exception x) {
            Log.e("vk", "Error reading friends cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        return result;
    }

    @Nullable
    public static SparseArray<List<BirthdayEntry>> getAllBirthdays() {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getReadableDatabase();
        try {
            Cursor cursor = db.rawQuery("SELECT * FROM birthdays JOIN users ON users.uid=birthdays.uid ORDER BY bmonth,bday", null);
            if (cursor == null) {
                return null;
            }
            SparseArray<List<BirthdayEntry>> result = new SparseArray<>();
            if (cursor.getCount() > 0) {
                ContentValues values = new ContentValues();
                cursor.moveToFirst();
                while (!cursor.isAfterLast()) {
                    DatabaseUtils.cursorRowToContentValues(cursor, values);
                    BirthdayEntry profile = new BirthdayEntry();
                    profile.uid = values.getAsInteger(GiftCategoryFragment.Extra.User).intValue();
                    profile.firstName = values.getAsString("firstname");
                    profile.lastName = values.getAsString("lastname");
                    profile.fullName = profile.firstName + " " + profile.lastName;
                    profile.photo = values.getAsString("photo_small");
                    profile.bDay = values.getAsInteger("bday").intValue();
                    profile.bMonth = values.getAsInteger("bmonth").intValue();
                    profile.bYear = values.getAsInteger("byear") != null ? values.getAsInteger("byear").intValue() : -1;
                    profile.bdate = profile.bDay + "." + profile.bMonth + (profile.bYear > 0 ? "." + values.getAsInteger("byear") : "");
                    profile.university = values.getAsString("name_r");
                    List<BirthdayEntry> entry = result.get(profile.bMonth);
                    if (entry == null) {
                        entry = new ArrayList<>();
                        result.put(profile.bMonth, entry);
                    }
                    entry.add(profile);
                    cursor.moveToNext();
                }
            }
            cursor.close();
            return result;
        } catch (Exception x) {
            Log.e("vk", "Error reading friends cache DB!", x);
            return null;
        } finally {
            db.close();
            helper.close();
        }
        //db.close();
        //helper.close();
    }

    @Nullable
    public static List<BirthdayEntry> getUpcomingBirthdays() {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getReadableDatabase();
        try {
            Calendar calendar = Calendar.getInstance();
            int startDay = calendar.get(5);
            final int startMonth = calendar.get(2);
            calendar.set(2, startMonth + 1);
            int endDay = calendar.get(5);
            final int endMonth = calendar.get(2);
            Cursor cursor = db.rawQuery("SELECT * FROM birthdays JOIN users ON users.uid=birthdays.uid WHERE " + String.format(Locale.US, "(bday>%d AND bmonth=%d) OR (bday<%d AND bmonth=%d)", Integer.valueOf(startDay), Integer.valueOf(startMonth + 1), Integer.valueOf(endDay), Integer.valueOf(endMonth + 1)) + " ORDER BY bmonth,bday", null);
            if (cursor != null) {
                List<BirthdayEntry> result = new ArrayList<>(cursor.getCount());
                if (cursor.getCount() > 0) {
                    ContentValues values = new ContentValues();
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        DatabaseUtils.cursorRowToContentValues(cursor, values);
                        BirthdayEntry profile = new BirthdayEntry();
                        profile.uid = values.getAsInteger(GiftCategoryFragment.Extra.User).intValue();
                        profile.firstName = values.getAsString("firstname");
                        profile.lastName = values.getAsString("lastname");
                        profile.fullName = profile.firstName + " " + profile.lastName;
                        profile.photo = values.getAsString("photo_small");
                        profile.bDay = values.getAsInteger("bday").intValue();
                        profile.bMonth = values.getAsInteger("bmonth").intValue();
                        profile.bYear = values.getAsInteger("byear") != null ? values.getAsInteger("byear").intValue() : -1;
                        profile.bdate = profile.bDay + "." + profile.bMonth + (profile.bYear > 0 ? "." + values.getAsInteger("byear") : "");
                        profile.university = values.getAsString("name_r");
                        result.add(profile);
                        cursor.moveToNext();
                    }
                }
                cursor.close();
                Collections.sort(result, new Comparator<BirthdayEntry>() { // from class: com.vkontakte.android.cache.Cache.1
                    @Override // java.util.Comparator
                    public int compare(BirthdayEntry lhs, BirthdayEntry rhs) {
                        if (lhs.bMonth == rhs.bMonth) {
                            if (lhs.bDay < rhs.bDay) {
                                return -1;
                            }
                            return lhs.bDay == rhs.bDay ? 0 : 1;
                        }
                        if (lhs.bMonth == startMonth + 1 && rhs.bMonth == endMonth + 1) {
                            return -1;
                        }
                        return (!(rhs.bMonth == startMonth + 1 && lhs.bMonth == endMonth + 1) && lhs.bMonth < rhs.bMonth) ? -1 : 1;
                    }
                });
                return result;
            }
            return null;
        } finally {
            db.close();
            helper.close();
        }
    }

    @Nullable
    public static List<BirthdayEntry> getTodayBirthdays() {
        List<BirthdayEntry> result = null;
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getReadableDatabase();
        try {
            Calendar calendar = Calendar.getInstance();
            int startDay = calendar.get(5);
            int startMonth = calendar.get(2);
            Cursor cursor = db.rawQuery("SELECT * FROM birthdays JOIN users ON users.uid=birthdays.uid WHERE " + String.format(Locale.US, "(bday=%d AND bmonth=%d)", Integer.valueOf(startDay), Integer.valueOf(startMonth + 1)) + " ORDER BY bmonth,bday", null);
            if (cursor != null) {
                result = new ArrayList<>(cursor.getCount());
                if (cursor.getCount() > 0) {
                    ContentValues values = new ContentValues();
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        DatabaseUtils.cursorRowToContentValues(cursor, values);
                        BirthdayEntry profile = new BirthdayEntry();
                        profile.uid = values.getAsInteger(GiftCategoryFragment.Extra.User).intValue();
                        profile.firstName = values.getAsString("firstname");
                        profile.lastName = values.getAsString("lastname");
                        profile.fullName = profile.firstName + " " + profile.lastName;
                        profile.photo = values.getAsString("photo_small");
                        profile.bDay = values.getAsInteger("bday").intValue();
                        profile.bMonth = values.getAsInteger("bmonth").intValue();
                        profile.bYear = values.getAsInteger("byear") != null ? values.getAsInteger("byear").intValue() : -1;
                        profile.bdate = profile.bDay + "." + profile.bMonth + (profile.bYear > 0 ? "." + values.getAsInteger("byear") : "");
                        profile.university = values.getAsString("name_r");
                        result.add(profile);
                        cursor.moveToNext();
                    }
                }
                cursor.close();
            }
            return result;
        } finally {
            db.close();
            helper.close();
        }
    }

    public static ArrayList<UserProfile> getFriends() {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getReadableDatabase();
        ArrayList<UserProfile> result = new ArrayList<>();
        try {
            Cursor cursor = db.rawQuery("SELECT users.* FROM users LEFT JOIN friends_hints_order ON users.uid=friends_hints_order.uid WHERE is_friend=1 ORDER BY friends_hints_order.list_order ASC", null);
            if (cursor != null && cursor.getCount() > 0) {
                int i = 0;
                ContentValues values = new ContentValues();
                cursor.moveToFirst();
                do {
                    DatabaseUtils.cursorRowToContentValues(cursor, values);
                    UserProfile profile = new UserProfile();
                    profile.uid = values.getAsInteger(GiftCategoryFragment.Extra.User).intValue();
                    profile.firstName = values.getAsString("firstname");
                    profile.lastName = values.getAsString("lastname");
                    profile.fullName = profile.firstName + " " + profile.lastName;
                    profile.photo = values.getAsString("photo_small");
                    profile.f = values.getAsInteger("f").intValue() == 1;
                    profile.isFriend = true;
                    result.add(profile);
                    i++;
                } while (cursor.moveToNext());
            }
            cursor.close();
        } catch (Exception x) {
            Log.e("vk", "Error reading friends cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        return result;
    }

    public static ArrayList<UserProfile> getUsers(List<Integer> ids, boolean forceOld) {
        return getUsers(ids, forceOld, 0);
    }

    public static ArrayList<UserProfile> getUsers(List<Integer> ids, boolean forceOld, int nameCase) {
        Cursor cursor;
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getReadableDatabase();
        ArrayList<UserProfile> result = new ArrayList<>();
        try {
            if (nameCase == 0) {
                cursor = db.query("users", null, "uid in (" + TextUtils.join(",", ids) + ")", null, null, null, null);
            } else {
                cursor = db.rawQuery("SELECT users.uid, users_name_cases.firstname, users_name_cases.lastname, users.photo_small, users.f, users.is_friend, users.last_updated FROM users_name_cases JOIN users ON users_name_cases.uid=users.uid WHERE users_name_cases.uid IN (" + TextUtils.join(",", ids) + ") and name_case=" + nameCase, null);
            }
            if (cursor != null && cursor.getCount() > 0) {
                int i = 0;
                ContentValues values = new ContentValues();
                cursor.moveToFirst();
                do {
                    DatabaseUtils.cursorRowToContentValues(cursor, values);
                    UserProfile profile = new UserProfile();
                    profile.uid = values.getAsInteger(GiftCategoryFragment.Extra.User).intValue();
                    profile.firstName = values.getAsString("firstname");
                    profile.lastName = values.getAsString("lastname");
                    profile.fullName = profile.firstName + " " + profile.lastName;
                    profile.photo = values.getAsString("photo_small");
                    profile.f = values.getAsInteger("f").intValue() == 1;
                    profile.isFriend = values.getAsInteger("is_friend").intValue() == 1;
                    if (forceOld || values.getAsInteger("last_updated").intValue() > (System.currentTimeMillis() / 1000) - 86400) {
                        result.add(profile);
                    }
                    i++;
                } while (cursor.moveToNext());
            }
            cursor.close();
        } catch (Exception x) {
            Log.e("vk", "Error reading friends cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        return result;
    }

    public static ArrayList<UserProfile> getImportedContacts(int service) {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getReadableDatabase();
        ArrayList<UserProfile> result = new ArrayList<>();
        try {
            Cursor cursor = db.query("imported_contacts", null, "service=" + service, null, null, null, null);
            if (cursor != null && cursor.getCount() > 0) {
                int i = 0;
                ContentValues values = new ContentValues();
                cursor.moveToFirst();
                do {
                    DatabaseUtils.cursorRowToContentValues(cursor, values);
                    UserProfile profile = new UserProfile();
                    profile.uid = values.getAsInteger("vk_id").intValue();
                    profile.extra = new Bundle();
                    profile.extra.putString("external_id", values.getAsString("external_id"));
                    profile.fullName = values.getAsString("external_name");
                    profile.photo = values.getAsString("external_photo");
                    profile.university = values.getAsString(PlusShare.KEY_CONTENT_DEEP_LINK_METADATA_DESCRIPTION);
                    profile.isFriend = values.getAsBoolean("req_sent").booleanValue();
                    result.add(profile);
                    i++;
                } while (cursor.moveToNext());
            }
            cursor.close();
        } catch (Exception x) {
            Log.e("vk", "Error reading friends cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        return result;
    }

    public static void saveImportedContacts(List<UserProfile> users, int service, boolean deleteOld) {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            lockSemaphore.acquire();
            db.beginTransaction();
            if (deleteOld) {
                db.delete("imported_contacts", "service=" + service, null);
            }
            ContentValues values = new ContentValues();
            for (UserProfile u : users) {
                values.clear();
                values.put("vk_id", Integer.valueOf(u.uid));
                values.put("external_id", u.extra.getString("external_id"));
                if (u.uid == 0) {
                    values.put("external_name", u.fullName);
                    values.put("external_photo", u.photo);
                }
                values.put("service", Integer.valueOf(service));
                values.put(PlusShare.KEY_CONTENT_DEEP_LINK_METADATA_DESCRIPTION, u.university);
                values.put("req_sent", Boolean.valueOf(u.isFriend));
                db.insertWithOnConflict("imported_contacts", null, values, 5);
            }
            db.setTransactionSuccessful();
        } catch (Exception x) {
            Log.e("vk", "Error writing messages cache DB!", x);
        }
        try {
            db.endTransaction();
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        lockSemaphore.release();
    }

    public static void updateFriendLists(List<Friends.Folder> lists, boolean replace) {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            lockSemaphore.acquire();
            db.beginTransaction();
            if (replace) {
                db.delete("friendlists", null, null);
            }
            ContentValues values = new ContentValues();
            for (Friends.Folder list : lists) {
                values.clear();
                values.put("lid", Integer.valueOf(list.id));
                values.put("name", list.name);
                db.insertWithOnConflict("friendlists", null, values, 5);
            }
            db.setTransactionSuccessful();
        } catch (Exception x) {
            Log.e("vk", "Error writing friends cache DB!", x);
        }
        try {
            db.endTransaction();
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        lockSemaphore.release();
    }

    public static ArrayList<Friends.Folder> getFriendLists() {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getReadableDatabase();
        ArrayList<Friends.Folder> result = new ArrayList<>();
        try {
            Cursor cursor = db.query("friendlists", null, null, null, null, null, null);
            if (cursor != null && cursor.getCount() > 0) {
                int i = 0;
                ContentValues values = new ContentValues();
                cursor.moveToFirst();
                do {
                    DatabaseUtils.cursorRowToContentValues(cursor, values);
                    Friends.Folder list = new Friends.Folder();
                    list.id = values.getAsInteger("lid").intValue();
                    list.name = values.getAsString("name");
                    result.add(list);
                    i++;
                } while (cursor.moveToNext());
            }
            cursor.close();
        } catch (Exception x) {
            Log.e("vk", "Error reading friends cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        return result;
    }

    public static void updateFriends(List<UserProfile> users, boolean replace) {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            lockSemaphore.acquire();
            ContentValues values = new ContentValues();
            db.beginTransaction();
            if (replace) {
                values.put("is_friend", (Boolean) false);
                db.update("users", values, null, null);
                db.delete("friends_hints_order", null, null);
            }
            int i = 0;
            for (UserProfile user : users) {
                values.clear();
                values.put(GiftCategoryFragment.Extra.User, Integer.valueOf(user.uid));
                values.put("firstname", user.firstName);
                values.put("lastname", user.lastName);
                values.put("photo_small", user.photo);
                values.put("is_friend", (Boolean) true);
                values.put("f", Boolean.valueOf(user.f));
                values.put("last_updated", Integer.valueOf(((int) System.currentTimeMillis()) / 1000));
                values.put("lists", Integer.valueOf(user.country));
                db.insertWithOnConflict("users", null, values, 5);
                if (user.bdate != null && user.bdate.length() > 0) {
                    values.clear();
                    values.put(GiftCategoryFragment.Extra.User, Integer.valueOf(user.uid));
                    values.put("name_r", user.university);
                    String[] bd = user.bdate.split("\\.");
                    if (bd.length > 1) {
                        values.put("bday", Integer.valueOf(Integer.parseInt(bd[0])));
                        values.put("bmonth", Integer.valueOf(Integer.parseInt(bd[1])));
                        if (bd.length > 2) {
                            values.put("byear", Integer.valueOf(Integer.parseInt(bd[2])));
                        } else {
                            values.put("byear", (Integer) 0);
                        }
                    }
                    db.insertWithOnConflict("birthdays", null, values, 5);
                }
                values.clear();
                values.put(GiftCategoryFragment.Extra.User, Integer.valueOf(user.uid));
                values.put("list_order", Integer.valueOf(replace ? i : 99999999));
                db.insert("friends_hints_order", null, values);
                i++;
            }
            db.setTransactionSuccessful();
        } catch (Exception x) {
            Log.e("vk", "Error writing friends cache DB!", x);
        }
        try {
            db.endTransaction();
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        lockSemaphore.release();
    }

    public static void removeFriend(int uid) {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("is_friend", (Boolean) false);
            db.update("users", values, "uid=" + uid, null);
        } catch (Exception x) {
            Log.e("vk", "Error writing friends cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
    }

    public static int getNumUnreadMessages(int peer) {
        int result = -1;
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            Cursor crsr = db.query("messages_unread_counters", new String[]{"unread_count"}, "peer=" + peer, null, null, null, null);
            if (crsr.moveToFirst()) {
                result = crsr.getInt(0);
            }
            crsr.close();
        } catch (Exception x) {
            Log.e("vk", "Error writing messages cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        return result;
    }

    public static void addMessages(List<Message> msgs) {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            for (Message m : msgs) {
                new AddMessageAction(m).apply(db);
            }
        } catch (Exception x) {
            Log.e("vk", "Error writing messages cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
    }

    public static void updateMessagesUnreadCount(List<Pair<Integer, Integer>> counts) {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            for (Pair<Integer, Integer> dlg : counts) {
                Log.i("vk", "update unread for " + dlg);
                values.put("peer", (Integer) dlg.first);
                values.put("unread_count", (Integer) dlg.second);
                db.insertWithOnConflict("messages_unread_counters", null, values, 5);
            }
        } catch (Exception x) {
            Log.e("vk", "Error writing messages cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
    }

    public static ArrayList<DialogEntry> getDialogs(int offset, int count) {
        ArrayList<DialogEntry> result = new ArrayList<>();
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            Cursor cursor = db.query("dialogs", null, null, null, null, null, "msg_time desc", offset + "," + count);
            ContentValues values = new ContentValues();
            Log.i("vk", "count=" + cursor.getCount());
            if (cursor.getCount() > 0) {
                cursor.moveToFirst();
                do {
                    DatabaseUtils.cursorRowToContentValues(cursor, values);
                    Message msg = new Message(values);
                    UserProfile user = new UserProfile();
                    user.uid = msg.peer;
                    if (msg.peer < 2000000000) {
                        user.firstName = values.getAsString("firstname");
                        user.lastName = values.getAsString("lastname");
                        user.fullName = user.firstName + " " + user.lastName;
                        user.photo = values.getAsString("photo_small");
                        user.online = Friends.getOnlineStatus(user.uid);
                    } else {
                        user.fullName = values.getAsString("title");
                        if (values.get("admin") != null) {
                            user.online = values.getAsInteger("admin").intValue();
                        }
                        user.photo = values.getAsString("photo");
                    }
                    DialogEntry e = new DialogEntry();
                    e.lastMessage = msg;
                    e.profile = user;
                    if (values.get("unread_count") != null) {
                        e.unreadCount = values.getAsInteger("unread_count").intValue();
                    }
                    result.add(e);
                } while (cursor.moveToNext());
            }
            cursor.close();
        } catch (Exception x) {
            Log.e("vk", "Error reading messages cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e2) {
        }
        return result;
    }

    public static int getDialogsCount() {
        int result = 0;
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            Cursor cursor = db.rawQuery("SELECT count(*) FROM dialogs", null);
            cursor.moveToFirst();
            result = cursor.getInt(0);
            cursor.close();
        } catch (Exception x) {
            Log.e("vk", "Error reading messages cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        return result;
    }

    public static void setMessageReadState(int mid, boolean state) {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            new ModifyMessageFlagsAction(mid, 1, state ? 1 : 0).apply(db);
        } catch (Exception x) {
            Log.e("vk", "Error writing messages cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
    }

    public static void setMessageReadStateUpto(int mid, int peer, boolean state, boolean in) {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            new ModifyMessageFlagsAction(mid, 1, state ? 1 : 0, in, peer).apply(db);
        } catch (Exception x) {
            Log.e("vk", "Error writing messages cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
    }

    public static void setMessageID(int mid, int peerID, int newID) {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("mid", Integer.valueOf(newID));
            db.update("messages", values, "mid=" + mid, null);
            values.clear();
            values.put(LongPollService.EXTRA_MSG_ID, Integer.valueOf(newID));
            db.update("messages_top_ids", values, "peer=" + peerID, null);
        } catch (Exception x) {
            Log.e("vk", "Error writing messages cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
    }

    public static boolean containsMessage(int mid) {
        boolean result = false;
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            Cursor cursor = db.query("messages", new String[]{"mid"}, "mid=" + mid, null, null, null, null);
            result = cursor.getCount() > 0;
            cursor.close();
        } catch (Exception x) {
            Log.e("vk", "Error writing messages cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        return result;
    }

    public static void deleteDialog(int peer) {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            db.delete("messages", "peer=" + peer, null);
            db.delete("messages_top_ids", "peer=" + peer, null);
        } catch (Exception x) {
            Log.e("vk", "Error writing messages cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
    }

    public static void updatePeers(List<UserProfile> users, boolean replace) {
        updatePeers(users, replace, 0);
    }

    public static void updatePeers(List<UserProfile> users, boolean replace, int nameCase) {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            lockSemaphore.acquire();
            ContentValues values = new ContentValues();
            db.beginTransaction();
            for (UserProfile user : users) {
                if (user.uid >= 0 || user.uid <= -2000000000) {
                    values.clear();
                    if (user.uid < 2000000000) {
                        values.put(GiftCategoryFragment.Extra.User, Integer.valueOf(user.uid));
                        values.put("firstname", user.firstName);
                        values.put("lastname", user.lastName);
                        if (nameCase == 0) {
                            values.put("photo_small", user.photo);
                            values.put("is_friend", Boolean.valueOf(user.isFriend));
                            values.put("f", Boolean.valueOf(user.f));
                            values.put("last_updated", Integer.valueOf((int) (System.currentTimeMillis() / 1000)));
                            db.insertWithOnConflict("users", null, values, replace ? 5 : 4);
                        } else {
                            if (replace) {
                                db.delete("users_name_cases", "uid=" + user.uid + " AND name_case=" + nameCase, null);
                            }
                            values.put("name_case", Integer.valueOf(nameCase));
                            db.insert("users_name_cases", null, values);
                        }
                    } else {
                        values.put("cid", Integer.valueOf(user.uid - 2000000000));
                        values.put("title", user.fullName);
                        values.put("admin", Integer.valueOf(user.online));
                        values.put("photo", user.photo);
                        values.put("need_update_users", (Integer) 0);
                        db.insertWithOnConflict("chats", null, values, 5);
                        if (user.extra != null) {
                            Bundle x = user.extra;
                            SharedPreferences nprefs = VKApplication.context.getSharedPreferences("notify", 0);
                            nprefs.edit().putBoolean("mute" + user.uid, x.getBoolean("mute")).putInt("dnd" + user.uid, x.getInt("dnd")).commit();
                        }
                    }
                }
            }
            db.setTransactionSuccessful();
        } catch (Exception x2) {
            Log.e("vk", "Error writing users cache DB!", x2);
        }
        try {
            db.endTransaction();
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        lockSemaphore.release();
    }

    public static ArrayList<Message> getUnread(int limit) {
        ArrayList<Message> result = new ArrayList<>();
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            Cursor cursor = db.query("messages", null, "(flags & 1) = 1 AND sender<>" + Global.uid, null, null, null, "time desc", limit + "");
            if (cursor.getCount() > 0) {
                cursor.moveToFirst();
                ContentValues values = new ContentValues();
                do {
                    DatabaseUtils.cursorRowToContentValues(cursor, values);
                    Message msg = new Message();
                    msg.id = values.getAsInteger("mid").intValue();
                    msg.peer = values.getAsInteger("peer").intValue();
                    msg.sender = values.getAsInteger("sender").intValue();
                    msg.setText(values.getAsString("text"));
                    msg.time = values.getAsInteger("time").intValue();
                    msg.readState = values.getAsInteger("flags").intValue() == 0;
                    byte[] att = values.getAsByteArray("attachments");
                    if (att != null) {
                        msg.attachments = new ArrayList<>();
                        DataInputStream is = new DataInputStream(new ByteArrayInputStream(att));
                        int num = is.read();
                        for (int i = 0; i < num; i++) {
                            msg.attachments.add(Attachment.deserialize(is, is.readInt()));
                        }
                    }
                    result.add(msg);
                } while (cursor.moveToLast());
            }
        } catch (Exception x) {
            Log.e("vk", "Error writing users cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        return result;
    }

    public static Message getMessageByID(int mid) {
        Message result = null;
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            Cursor cursor = db.query("messages", null, "mid=" + mid, null, null, null, null);
            if (cursor.getCount() > 0) {
                cursor.moveToFirst();
                ContentValues values = new ContentValues();
                DatabaseUtils.cursorRowToContentValues(cursor, values);
                result = new Message(values);
            }
            cursor.close();
            if (result != null && result.peer > 2000000000) {
                Cursor cursor2 = db.query("chats", new String[]{"title"}, "cid=" + (result.peer - 2000000000), null, null, null, null);
                if (cursor2.getCount() > 0) {
                    cursor2.moveToFirst();
                    result.title = cursor2.getString(0);
                }
                cursor2.close();
            }
        } catch (Exception x) {
            Log.e("vk", "Error writing users cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        return result;
    }

    public static int getMaxMsgId() {
        int result = 0;
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            Cursor cursor = db.rawQuery("SELECT max(mid) FROM messages", null);
            cursor.moveToFirst();
            result = cursor.getInt(0);
            cursor.close();
        } catch (Exception x) {
            Log.e("vk", "Error reading messages cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        return result;
    }

    public static int applyMessagesActions(ArrayList<MessagesAction> acts) {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        System.currentTimeMillis();
        try {
            lockSemaphore.acquire();
            db.beginTransaction();
            for (MessagesAction act : acts) {
                System.currentTimeMillis();
                act.apply(db);
            }
            db.setTransactionSuccessful();
        } catch (Exception x) {
            Log.e("vk", "Error writing messages cache DB!", x);
        }
        try {
            db.endTransaction();
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        lockSemaphore.release();
        return 0;
    }

    public static int getMessagesHistoryCount(int peer) {
        int result = 0;
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            Cursor cursor = db.rawQuery("SELECT count(*) FROM messages WHERE peer=" + peer, null);
            cursor.moveToFirst();
            result = cursor.getInt(0);
            cursor.close();
        } catch (Exception x) {
            Log.e("vk", "Error reading messages cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        return result;
    }

    public static String[] getChatInfo(int id) {
        String[] result = {"?", null};
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            Cursor cursor = db.rawQuery("SELECT title, photo FROM chats WHERE cid=" + id, null);
            cursor.moveToFirst();
            result[0] = cursor.getString(0);
            result[1] = cursor.getString(1);
            cursor.close();
        } catch (Exception x) {
            Log.e("vk", "Error reading messages cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        return result;
    }

    public static int getChatAdmin(int id) {
        int result = 0;
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            Cursor cursor = db.rawQuery("SELECT admin FROM chats WHERE cid=" + id, null);
            cursor.moveToFirst();
            result = cursor.getInt(0);
            cursor.close();
        } catch (Exception x) {
            Log.e("vk", "Error reading messages cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        return result;
    }

    public static ArrayList<ChatUser> getChatUsers(int id) {
        ArrayList<ChatUser> result = new ArrayList<>();
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        ArrayList<Integer> needGet = new ArrayList<>();
        try {
            Cursor cursor = db.query("chats_users", null, "cid=" + id, null, null, null, null);
            cursor.moveToFirst();
            ContentValues values = new ContentValues();
            if (cursor.getCount() > 0) {
                do {
                    DatabaseUtils.cursorRowToContentValues(cursor, values);
                    ChatUser cu = new ChatUser();
                    cu.user = new UserProfile();
                    cu.inviter = new UserProfile();
                    cu.user.uid = values.getAsInteger(GiftCategoryFragment.Extra.User).intValue();
                    cu.inviter.uid = values.getAsInteger("inviter").intValue();
                    if (!needGet.contains(Integer.valueOf(cu.user.uid))) {
                        needGet.add(Integer.valueOf(cu.user.uid));
                    }
                    if (!needGet.contains(Integer.valueOf(cu.inviter.uid))) {
                        needGet.add(Integer.valueOf(cu.inviter.uid));
                    }
                    result.add(cu);
                } while (cursor.moveToNext());
            }
            cursor.close();
        } catch (Exception x) {
            Log.e("vk", "Error reading messages cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        ArrayList<UserProfile> pp = Friends.getUsersBlocking(needGet);
        HashMap<Integer, UserProfile> profiles = new HashMap<>();
        for (UserProfile p : pp) {
            profiles.put(Integer.valueOf(p.uid), p);
        }
        for (ChatUser user : result) {
            user.user = profiles.get(Integer.valueOf(user.user.uid));
            user.inviter = profiles.get(Integer.valueOf(user.inviter.uid));
        }
        return result;
    }

    public static boolean needUpdateChat(int id) {
        boolean result = true;
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            Cursor cursor = db.rawQuery("SELECT need_update_users FROM chats WHERE cid=" + id, null);
            if (cursor.moveToFirst()) {
                result = cursor.getInt(0) == 1;
            }
            cursor.close();
        } catch (Exception x) {
            Log.e("vk", "Error reading messages cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        return result;
    }

    public static void setNeedUpdateChat(int id) {
        Log.i("vk", "SET NEED UPDATE CHAT " + id);
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("need_update_users", (Integer) 1);
            db.update("chats", values, "cid=" + id, null);
        } catch (Exception x) {
            Log.e("vk", "Error writing messages cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
    }

    public static void deleteMessages(List<Integer> ids) {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            db.delete("messages", "mid in (" + TextUtils.join(",", ids) + ")", null);
        } catch (Exception x) {
            Log.e("vk", "Error reading messages cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
    }

    public static void deleteAllMessages() {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            db.delete("messages", null, null);
            db.delete("chats", null, null);
            db.delete("chats_users", null, null);
        } catch (Exception x) {
            Log.e("vk", "Error reading messages cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
    }

    public static ArrayList<Message> getMessagesHistory(int peer, int offset, int count) {
        ArrayList<Message> result = new ArrayList<>();
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            Cursor cursor = db.query("messages", null, "peer=" + peer + " AND mid<0", null, null, null, "time desc", offset + "," + count);
            if (cursor.getCount() > 0) {
                cursor.moveToFirst();
                ContentValues values = new ContentValues();
                do {
                    DatabaseUtils.cursorRowToContentValues(cursor, values);
                    result.add(0, new Message(values));
                } while (cursor.moveToNext());
            }
            cursor.close();
            Cursor cursor2 = db.query("messages", null, "peer=" + peer + " AND mid>0", null, null, null, "mid desc", offset + "," + (count - result.size()));
            if (cursor2.getCount() > 0) {
                cursor2.moveToFirst();
                ContentValues values2 = new ContentValues();
                do {
                    DatabaseUtils.cursorRowToContentValues(cursor2, values2);
                    result.add(0, new Message(values2));
                } while (cursor2.moveToNext());
            }
            cursor2.close();
        } catch (Exception x) {
            Log.e("vk", "Error reading messages cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        return result;
    }

    public static ArrayList<Message> getResendableMessages() {
        ArrayList<Message> result = new ArrayList<>();
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            Cursor cursor = db.query("messages", null, "mid<0 AND time>" + (TimeUtils.getCurrentTime() - 300), null, null, null, "time desc");
            if (cursor.getCount() > 0) {
                cursor.moveToFirst();
                ContentValues values = new ContentValues();
                do {
                    DatabaseUtils.cursorRowToContentValues(cursor, values);
                    result.add(0, new Message(values));
                } while (cursor.moveToNext());
            }
            cursor.close();
        } catch (Exception x) {
            Log.e("vk", "Error reading messages cache DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        return result;
    }

    public static void updateChat(int id, String title, ArrayList<ChatUser> users, String photo) {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        ArrayList<UserProfile> profiles = new ArrayList<>();
        try {
            ContentValues values = new ContentValues();
            if (title != null) {
                values.put("title", title);
                values.put("need_update_users", (Integer) 0);
                db.update("chats", values, "cid=" + id, null);
            }
            if (photo != null) {
                values.put("photo", photo);
                db.update("chats", values, "cid=" + id, null);
            }
            if (users != null) {
                values.put("need_update_users", (Integer) 0);
                db.update("chats", values, "cid=" + id, null);
                db.delete("chats_users", "cid=" + id, null);
                for (ChatUser user : users) {
                    values.clear();
                    values.put("cid", Integer.valueOf(id));
                    values.put(GiftCategoryFragment.Extra.User, Integer.valueOf(user.user.uid));
                    values.put("inviter", Integer.valueOf(user.inviter.uid));
                    values.put("invited", (Integer) 0);
                    db.insert("chats_users", null, values);
                    if (!profiles.contains(user.user)) {
                        profiles.add(user.user);
                    }
                    if (!profiles.contains(user.inviter)) {
                        profiles.add(user.inviter);
                    }
                }
            }
        } catch (Exception x) {
            Log.e("vk", "Error writing messages DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        updatePeers(profiles, false);
    }

    public static void putApiRequest(String method, JSONObject params, Method callback, JSONObject userdata) {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put(APIRequest.REST_METHOD_BASE, method);
            values.put("args", params.toString());
            if (callback != null) {
                Class<?> cls = callback.getDeclaringClass();
                String name = callback.getName();
                values.put("success_callback", cls.getName() + "/" + name);
            }
            if (userdata != null) {
                values.put("user_data", userdata.toString());
            }
            db.insert("api_queue", null, values);
            Log.d("vk", "Insert api request " + method + " (" + params + ") ok");
        } catch (Exception x) {
            Log.e("vk", "Error writing api queue DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
    }

    public static void deleteApiRequest(int id) {
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            db.delete("api_queue", "id=" + id, null);
        } catch (Exception x) {
            Log.e("vk", "Error writing api queue DB!", x);
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e) {
        }
    }

    public static PersistentAPIRequest getApiRequest() {
        PersistentAPIRequest res = null;
        OpenHelper helper = new OpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            Cursor cursor = db.query("api_queue", null, null, null, null, null, null, AppEventsConstants.EVENT_PARAM_VALUE_YES);
            if (cursor.getCount() > 0) {
                cursor.moveToFirst();
                DatabaseUtils.cursorRowToContentValues(cursor, values);
                PersistentAPIRequest res2 = new PersistentAPIRequest();
                try {
                    res2.id = values.getAsInteger("id").intValue();
                    res2.args = values.get("args") != null ? new JSONObject(values.getAsString("args")) : null;
                    res2.userdata = values.get("user_data") != null ? new JSONObject(values.getAsString("user_data")) : null;
                    if (values.get("success_callback") != null) {
                        try {
                            String[] m = values.getAsString("success_callback").split("/");
                            Class<?> cl = Class.forName(m[0]);
                            res2.callback = cl.getMethod(m[1], JSONObject.class, JSONObject.class);
                        } catch (Exception x) {
                            Log.w("vk", x);
                        }
                    }
                    res2.method = values.getAsString(APIRequest.REST_METHOD_BASE);
                    res = res2;
                } catch (Exception e) {
                    res = res2;
                    Log.e("vk", "Error reading api queue DB!", e);
                }
            }
            cursor.close();
        } catch (Exception e2) {
            //x = e2;
        }
        try {
            db.close();
            helper.close();
        } catch (Exception e3) {
        }
        return res;
    }

    public static class BirthdayEntry extends UserProfile implements Parcelable {
        public static final Parcelable.Creator<BirthdayEntry> CREATOR = new Parcelable.Creator<BirthdayEntry>() { // from class: com.vkontakte.android.cache.Cache.BirthdayEntry.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public BirthdayEntry createFromParcel(Parcel in) {
                return new BirthdayEntry(in);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public BirthdayEntry[] newArray(int size) {
                return new BirthdayEntry[size];
            }
        };
        public int bDay;
        public int bMonth;
        public int bYear;
        private Object mTag;

        @Override // com.vkontakte.android.UserProfile, android.os.Parcelable
        public void writeToParcel(Parcel p, int arg1) {
            super.writeToParcel(p, arg1);
            p.writeInt(this.bDay);
            p.writeInt(this.bMonth);
            p.writeInt(this.bYear);
        }

        public BirthdayEntry() {
        }

        protected BirthdayEntry(Parcel in) {
            super(in);
            this.bDay = in.readInt();
            this.bMonth = in.readInt();
            this.bDay = in.readInt();
        }

        public Object getTag() {
            return this.mTag;
        }

        public void setTag(Object mTag) {
            this.mTag = mTag;
        }
    }
}
