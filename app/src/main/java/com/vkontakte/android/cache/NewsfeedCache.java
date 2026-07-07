package com.vkontakte.android.cache;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.vkontakte.android.Log;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.NewsfeedList;
import com.vkontakte.android.VKApplication;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

/* JADX INFO: loaded from: classes.dex */
public class NewsfeedCache {
    private static Semaphore semaphore = new Semaphore(1);

    private static class CacheOpenHelper extends SQLiteOpenHelper {
        public CacheOpenHelper(Context context) {
            super(context, "posts.db", (SQLiteDatabase.CursorFactory) null, 17);
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onCreate(SQLiteDatabase db) {
            CacheTables.createPosts(db);
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            onCreate(db);
        }
    }

    public static ArrayList<NewsEntry> get(Context context) {
        try {
            semaphore.acquire();
            CacheOpenHelper helper = new CacheOpenHelper(context);
            SQLiteDatabase db = helper.getReadableDatabase();
            ArrayList<NewsEntry> result = new ArrayList<>();
            try {
                Cursor cursor = db.query("news", null, null, null, null, null, "`time` desc");
                if (cursor != null && cursor.getCount() > 0) {
                    int i = 0;
                    cursor.moveToFirst();
                    do {
                        NewsEntry entry = new NewsEntry();
                        entry.readFromSQLite(cursor, context);
                        result.add(entry);
                        i++;
                    } while (cursor.moveToNext());
                }
            } catch (Exception x) {
                Log.e("vk", "Error reading news cache DB!", x);
            }
            db.close();
            helper.close();
            semaphore.release();
            return result;
        } catch (Exception e) {
            semaphore.release();
            return null;
        }
    }

    public static NewsEntry[] getPostsOnly(Context context) {
        try {
            CacheOpenHelper helper = new CacheOpenHelper(context);
            SQLiteDatabase db = helper.getReadableDatabase();
            NewsEntry[] result = new NewsEntry[0];
            try {
                Cursor cursor = db.query("news", null, "`flags`<16777216", null, null, null, "`time` desc");
                if (cursor != null && cursor.getCount() > 0) {
                    result = new NewsEntry[cursor.getCount()];
                    int i = 0;
                    cursor.moveToFirst();
                    do {
                        NewsEntry entry = new NewsEntry();
                        entry.readFromSQLite(cursor, context);
                        result[i] = entry;
                        i++;
                    } while (cursor.moveToNext());
                }
            } catch (Exception x) {
                Log.e("vk", "Error reading news cache DB!", x);
            }
            db.close();
            helper.close();
            return result;
        } catch (Exception e) {
            return null;
        }
    }

    public static void replace(final List<NewsEntry> items, final Context context) {
        new Thread(new Runnable() { // from class: com.vkontakte.android.cache.NewsfeedCache.1
            @Override // java.lang.Runnable
            public void run() {
                try {
                    NewsfeedCache.semaphore.acquire();
                    CacheOpenHelper helper = new CacheOpenHelper(context);
                    SQLiteDatabase db = helper.getWritableDatabase();
                    db.beginTransaction();
                    try {
                        db.delete("news", null, null);
                        for (NewsEntry entry : items) {
                            entry.writeToSQLite(db, "news");
                        }
                        db.setTransactionSuccessful();
                    } catch (Exception x) {
                        Log.e("vk", "Error writing news cache DB!", x);
                    }
                    db.endTransaction();
                    db.close();
                    helper.close();
                    NewsfeedCache.setUpdateTime(context, (int) (System.currentTimeMillis() / 1000));
                } catch (Exception x2) {
                    Log.w("vk", "Error writing post to cache", x2);
                }
                NewsfeedCache.semaphore.release();
            }
        }).start();
    }

    public static void add(NewsEntry entry, Context context) {
        try {
            CacheOpenHelper helper = new CacheOpenHelper(context);
            SQLiteDatabase db = helper.getWritableDatabase();
            try {
                entry.writeToSQLite(db, "news");
            } catch (Exception x) {
                Log.e("vk", "Error writing news cache DB!", x);
            }
            db.close();
            helper.close();
        } catch (Exception x2) {
            Log.w("vk", "Error writing post to cache", x2);
        }
    }

    public static void remove(int oid, int pid, Context context) {
        try {
            semaphore.acquire();
            CacheOpenHelper helper = new CacheOpenHelper(context);
            SQLiteDatabase db = helper.getWritableDatabase();
            try {
                db.delete("news", "`pid`=" + pid + " AND `uid`=" + oid, null);
            } catch (Exception x) {
                Log.e("vk", "Error writing news cache DB!", x);
            }
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        semaphore.release();
    }

    public static void update(Context context, int oid, int pid, int likes, int comments, int retweets, boolean liked, boolean retweeted) {
        Cursor cursor = null;
        try {
            CacheOpenHelper helper = new CacheOpenHelper(context);
            SQLiteDatabase db = helper.getWritableDatabase();
            int flags = 0;
            try {
                cursor = db.query("news", new String[]{"flags"}, "`pid`=" + pid + " AND `uid`=" + oid, null, null, null, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    flags = cursor.getInt(0);
                    cursor.close();
                } else {
                    cursor.close();
                    cursor = db.query("news_comments", new String[]{"flags"}, "`pid`=" + pid + " AND `uid`=" + oid, null, null, null, null);
                }
                if (flags == 0 && cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    flags = cursor.getInt(0);
                    cursor.close();
                } else {
                    cursor.close();
                    cursor = db.query("wall", new String[]{"flags"}, "`pid`=" + pid + " AND `uid`=" + oid, null, null, null, null);
                }
            } catch (Exception x) {
                Log.e("vk", "Error writing news cache DB!", x);
            }
            if (flags == 0 && cursor != null && cursor.getCount() > 0) {
                cursor.moveToFirst();
                int flags2 = cursor.getInt(0);
                cursor.close();
                ContentValues values = new ContentValues();
                values.put("likes", Integer.valueOf(likes));
                if (comments != -1) {
                    values.put("comments", Integer.valueOf(comments));
                }
                int flags3 = liked ? flags2 | 8 : flags2 & (-9);
                if (comments != -1) {
                    flags3 = retweeted ? flags3 | 4 : flags3 & (-5);
                }
                values.put("flags", Integer.valueOf(flags3));
                db.update("news", values, "`pid`=" + pid + " AND `uid`=" + oid, null);
                db.update("news_comments", values, "`pid`=" + pid + " AND `uid`=" + oid, null);
                db.update("wall", values, "`pid`=" + pid + " AND `uid`=" + oid, null);
                db.close();
                helper.close();
                return;
            }
            cursor.close();
            db.close();
            helper.close();
        } catch (Exception e) {
        }
    }

    public static ArrayList<NewsfeedList> getLists() {
        ArrayList<NewsfeedList> result = new ArrayList<>();
        try {
            CacheOpenHelper helper = new CacheOpenHelper(VKApplication.context);
            SQLiteDatabase db = helper.getWritableDatabase();
            try {
                Cursor cursor = db.query("feed_lists", null, null, null, null, null, null);
                ContentValues values = new ContentValues();
                if (cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    do {
                        DatabaseUtils.cursorRowToContentValues(cursor, values);
                        result.add(new NewsfeedList(values.getAsInteger("lid").intValue(), values.getAsString("title")));
                    } while (cursor.moveToNext());
                }
                cursor.close();
            } catch (Exception x) {
                Log.e("vk", "Error reading news cache DB!", x);
            }
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        return result;
    }

    public static void setLists(ArrayList<NewsfeedList> lists) {
        try {
            CacheOpenHelper helper = new CacheOpenHelper(VKApplication.context);
            SQLiteDatabase db = helper.getWritableDatabase();
            try {
                db.beginTransaction();
                db.delete("feed_lists", null, null);
                ContentValues values = new ContentValues();
                for (NewsfeedList list : lists) {
                    values.put("lid", Integer.valueOf(list.id));
                    values.put("title", list.title);
                    db.insert("feed_lists", null, values);
                }
                db.setTransactionSuccessful();
            } catch (Exception x) {
                Log.e("vk", "Error reading news cache DB!", x);
            }
            db.endTransaction();
            db.close();
            helper.close();
        } catch (Exception e) {
        }
    }

    public static boolean hasEntries(Context context) {
        try {
            CacheOpenHelper helper = new CacheOpenHelper(context);
            SQLiteDatabase db = helper.getReadableDatabase();
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM `news`", null);
            cursor.moveToFirst();
            boolean result = cursor.getInt(0) > 0;
            cursor.close();
            db.close();
            helper.close();
            return result;
        } catch (Exception x) {
            Log.e("vk", "Error reading news cache DB!", x);
            return false;
        }
    }

    public static int getUpdateTime(Context context) {
        try {
            File f = new File(context.getFilesDir(), "newsfeed_last_update");
            DataInputStream in = new DataInputStream(new FileInputStream(f));
            int t = in.readInt();
            in.close();
            return t;
        } catch (Exception e) {
            int t2 = (int) (System.currentTimeMillis() / 1000);
            return t2;
        }
    }

    public static void setUpdateTime(Context context, int time) {
        try {
            File f = new File(context.getFilesDir(), "newsfeed_last_update");
            f.createNewFile();
            DataOutputStream out = new DataOutputStream(new FileOutputStream(f));
            out.writeInt(time);
            out.close();
        } catch (Exception e) {
        }
    }
}
