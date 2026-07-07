package com.vkontakte.android.cache;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.vkontakte.android.Log;
import com.vkontakte.android.NewsEntry;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.concurrent.Semaphore;

/* JADX INFO: loaded from: classes.dex */
public class NewsfeedCommentsCache {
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
                Cursor cursor = db.query("news_comments", null, null, null, null, null, "`last_comment_time` desc");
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
                Log.e("vk", "Error reading news_comments cache DB!", x);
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

    public static void replace(final ArrayList<NewsEntry> items, final Context context) {
        new Thread(new Runnable() { // from class: com.vkontakte.android.cache.NewsfeedCommentsCache.1
            @Override // java.lang.Runnable
            public void run() {
                try {
                    NewsfeedCommentsCache.semaphore.acquire();
                    CacheOpenHelper helper = new CacheOpenHelper(context);
                    SQLiteDatabase db = helper.getWritableDatabase();
                    db.beginTransaction();
                    try {
                        db.delete("news_comments", null, null);
                        for (NewsEntry entry : items) {
                            entry.writeToSQLite(db, "news_comments");
                        }
                        db.setTransactionSuccessful();
                    } catch (Exception x) {
                        Log.e("vk", "Error writing news_comments cache DB!", x);
                    }
                    db.endTransaction();
                    db.close();
                    helper.close();
                    NewsfeedCommentsCache.setUpdateTime(context, (int) (System.currentTimeMillis() / 1000));
                    Log.i("vk", "Updated news comments cache");
                } catch (Exception x2) {
                    Log.w("vk", "Error updating comments cache", x2);
                }
                NewsfeedCommentsCache.semaphore.release();
            }
        }).start();
    }

    public static void remove(int oid, int pid, Context context) {
        try {
            semaphore.acquire();
            CacheOpenHelper helper = new CacheOpenHelper(context);
            SQLiteDatabase db = helper.getWritableDatabase();
            try {
                db.delete("news_comments", "`pid`=" + pid + " AND `uid`=" + oid, null);
            } catch (Exception x) {
                Log.e("vk", "Error writing news_comments cache DB!", x);
            }
            db.close();
            helper.close();
        } catch (Exception e) {
        }
        semaphore.release();
    }

    public static void update(Context context, int oid, int pid, int likes, int comments, boolean liked, boolean retweeted) {
        try {
            CacheOpenHelper helper = new CacheOpenHelper(context);
            SQLiteDatabase db = helper.getWritableDatabase();
            try {
                Cursor cursor = db.query("news_comments", new String[]{"flags"}, "`pid`=" + pid + " AND `uid`=" + oid, null, null, null, null);
                if (cursor != null && cursor.getCount() != 0) {
                    cursor.moveToFirst();
                    ContentValues values = new ContentValues();
                    values.put("likes", Integer.valueOf(likes));
                    values.put("comments", Integer.valueOf(comments));
                    int flags = cursor.getInt(0);
                    int flags2 = liked ? flags | 8 : flags & (-9);
                    values.put("flags", Integer.valueOf(retweeted ? flags2 | 4 : flags2 & (-5)));
                    db.update("news_comments", values, "`pid`=" + pid + " AND `uid`=" + oid, null);
                } else {
                    return;
                }
            } catch (Exception x) {
                Log.e("vk", "Error writing news_comments cache DB!", x);
            }
            db.close();
            helper.close();
        } catch (Exception e) {
        }
    }

    public static boolean hasEntries(Context context) {
        try {
            semaphore.acquire();
            CacheOpenHelper helper = new CacheOpenHelper(context);
            SQLiteDatabase db = helper.getReadableDatabase();
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM `news_comments`", null);
            cursor.moveToFirst();
            boolean result = cursor.getInt(0) > 0;
            cursor.close();
            db.close();
            helper.close();
            semaphore.release();
            return result;
        } catch (Exception e) {
            semaphore.release();
            return false;
        }
    }

    public static int getUpdateTime(Context context) {
        try {
            File f = new File(context.getFilesDir(), "newsfeed_comments_last_update");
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
            File f = new File(context.getFilesDir(), "newsfeed_comments_last_update");
            f.createNewFile();
            DataOutputStream out = new DataOutputStream(new FileOutputStream(f));
            out.writeInt(time);
            out.close();
        } catch (Exception e) {
        }
    }
}
