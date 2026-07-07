package com.vkontakte.android.cache;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Environment;
import com.facebook.android.Facebook;
import com.vkontakte.android.AudioFile;
import com.vkontakte.android.AudioPlayerService;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.audio.AudioGetById;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public class AudioCache {
    public static final String ACTION_ALBUM_ART_AVAILABLE = "com.vkontakte.android.ALBUM_ART_AVAILABLE";
    public static final String ACTION_FILE_ADDED = "com.vkontakte.android.AUDIO_FILE_ADDED";
    public static final String ACTION_FILE_DELETED = "com.vkontakte.android.AUDIO_FILE_DELETED";
    private static final int COPY_BUFFER_SIZE = 10240;
    public static final int ID3_MAX_SIZE = 1024000;
    private static final int PROXY_PORT = 48329;
    private static Context context;
    private static Thread dlPartsThread;
    public static Vector<String> cachedIDs = new Vector<>();
    public static Vector<String> cacheReqs = new Vector<>();
    private static boolean filledIDs = false;
    private static ConcurrentHashMap<String, RangesInfo> ranges = new ConcurrentHashMap<>();
    private static Vector<RangesInfo> dlRequests = new Vector<>();
    private static final long[] retryIntervals = {1000, 2000, 5000, 10000, 15000};
    private static boolean deleteCurrent = false;

    private static class CacheOpenHelper extends SQLiteOpenHelper {
        public CacheOpenHelper(Context context) {
            super(context, "audio.db", (SQLiteDatabase.CursorFactory) null, 5);
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onCreate(SQLiteDatabase db) {
            CacheTables.createAudio(db);
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            Log.w("vk", "ON UPGRADE!! " + oldVersion + " -> " + newVersion);
            if (oldVersion < 6) {
                if (oldVersion == 3) {
                    db.execSQL("ALTER TABLE files ADD cover_version int not null default 0");
                    db.execSQL("ALTER TABLE files ADD lyrics text");
                }
                db.execSQL("ALTER TABLE files ADD file_size int not null default -1");
                return;
            }
            onCreate(db);
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onDowngrade(SQLiteDatabase db, int oldv, int newv) {
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public SQLiteDatabase getWritableDatabase() {
            while (true) {
                try {
                    SQLiteDatabase db = super.getWritableDatabase();
                    db.setLockingEnabled(false);
                    return db;
                } catch (Exception e) {
                    try {
                        Thread.sleep(100L);
                    } catch (Exception e2) {
                    }
                }
            }
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public SQLiteDatabase getReadableDatabase() {
            SQLiteDatabase db = super.getReadableDatabase();
            db.setLockingEnabled(false);
            return db;
        }
    }

    public static void refillIDs(Context context2) {
        cachedIDs.clear();
        filledIDs = false;
        fillIDs(context2);
    }

    public static int getFileSize(String url) {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("HEAD");
            conn.connect();
            int len = conn.getContentLength();
            conn.disconnect();
            return len;
        } catch (Exception x) {
            Log.w("vk", x);
            return -1;
        }
    }

    public static void checkFileSize(String url, int oid, int aid) {
        CacheOpenHelper helper = new CacheOpenHelper(context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            Cursor cursor = db.query("files", new String[]{"file_size"}, "oid=" + oid + " AND aid=" + aid, null, null, null, null);
            if (cursor.getCount() > 0) {
                cursor.moveToFirst();
                int fsize = cursor.getInt(0);
                if (fsize == -1) {
                    fsize = getFileSize(url);
                    Log.i("vk", oid + "_" + aid + " size=" + fsize);
                }
                if (fsize != -1) {
                    File file = new File(Environment.getExternalStorageDirectory(), "/.vkontakte/cache/audio/" + oid + "_" + aid);
                    if (file.length() != fsize) {
                        Log.e("vk", "File " + oid + "_" + aid + " has incorrect size - deleting!");
                        file.delete();
                        db.delete("files", "aid=" + aid + " AND oid=" + oid, null);
                        cachedIDs.remove(oid + "_" + aid);
                        cacheReqs.add(oid + "_" + aid);
                        Intent intent = new Intent(AudioPlayerService.ACTION_UPDATE_AUDIO_LISTS);
                        intent.putExtra("reload_cached_list", true);
                        VKApplication.context.sendBroadcast(intent);
                    } else {
                        Log.i("vk", "File " + oid + "_" + aid + " OK");
                        ContentValues values = new ContentValues();
                        values.put("file_size", Integer.valueOf(fsize));
                        db.update("files", values, "aid=" + aid + " AND oid=" + oid, null);
                    }
                }
            }
            cursor.close();
        } catch (Exception x) {
            Log.w("vk", x);
        }
        db.close();
    }

    public static void fillIDs(final Context context2) {
        if (!filledIDs) {
            filledIDs = true;
            new Thread(new Runnable() { // from class: com.vkontakte.android.cache.AudioCache.1
                @Override // java.lang.Runnable
                public void run() {
                    boolean deleted = false;
                    CacheOpenHelper helper = new CacheOpenHelper(context2);
                    SQLiteDatabase db = helper.getWritableDatabase();
                    try {
                        Cursor cursor = db.query("files", new String[]{"oid", Facebook.ATTRIBUTION_ID_COLUMN_NAME, "file_size"}, null, null, null, null, null);
                        cursor.moveToFirst();
                        AudioCache.cachedIDs.clear();
                        db.beginTransaction();
                        if (cursor != null && cursor.getCount() > 0) {
                            do {
                                String fn = cursor.getInt(0) + "_" + cursor.getInt(1);
                                int fsize = cursor.getInt(2);
                                File file = new File(Environment.getExternalStorageDirectory(), "/.vkontakte/cache/audio/" + fn);
                                File dfile = new File(file.getAbsolutePath() + ".deleted");
                                File cfile = new File(file.getAbsolutePath() + ".covers");
                                if (dfile.exists()) {
                                    Log.i("vk", fn + " IS DELETED!");
                                }
                                if (file.exists() && file.length() > 0 && ((fsize == -1 || file.length() == fsize) && !dfile.exists())) {
                                    AudioCache.cachedIDs.add(fn);
                                } else if ("mounted".equals(Environment.getExternalStorageState())) {
                                    if (file.exists()) {
                                        file.delete();
                                    }
                                    if (dfile.exists()) {
                                        dfile.delete();
                                    }
                                    if (cfile.exists()) {
                                        cfile.delete();
                                    }
                                    deleted = true;
                                    Log.i("vk", "Deleting " + fn + " from DB (file on SD not found or is incomplete)");
                                    db.delete("files", "oid=" + cursor.getInt(0) + " AND aid=" + cursor.getInt(1), null);
                                }
                            } while (cursor.moveToNext());
                        }
                        db.setTransactionSuccessful();
                        db.endTransaction();
                        cursor.close();
                        if (deleted) {
                            Intent intent = new Intent(AudioPlayerService.ACTION_UPDATE_AUDIO_LISTS);
                            intent.putExtra("reload_cached_list", true);
                            VKApplication.context.sendBroadcast(intent);
                        }
                        File[] files = new File(Environment.getExternalStorageDirectory(), "/.vkontakte/cache/audio/").listFiles();
                        final Vector<String> idsToGet = new Vector<>();
                        for (File file2 : files) {
                            String name = file2.getName();
                            if (!name.endsWith(".covers") && !name.endsWith(".deleted")) {
                                try {
                                    File dfile2 = new File(file2.getAbsolutePath() + ".deleted");
                                    if (dfile2.exists()) {
                                        file2.delete();
                                        dfile2.delete();
                                        new File(file2.getAbsolutePath() + ".covers").delete();
                                        Log.i("vk", "Deleted " + name + " because it still existed");
                                    } else {
                                        String[] sp = name.split("_");
                                        int oid = Integer.parseInt(sp[0]);
                                        int aid = Integer.parseInt(sp[1]);
                                        Cursor cursor1 = db.query("files", new String[]{"count(*)"}, "`oid`=" + oid + " and `aid`=" + aid, null, null, null, null);
                                        boolean result = cursor1.getCount() > 0 && cursor1.moveToFirst() && cursor1.getInt(0) > 0;
                                        cursor1.close();
                                        if (!result) {
                                            Log.d("vk", "need get " + oid + "_" + aid);
                                            idsToGet.add(oid + "_" + aid);
                                            AudioCache.cachedIDs.add(oid + "_" + aid);
                                        }
                                    }
                                } catch (Exception e) {
                                    file2.delete();
                                    new File(file2.getAbsolutePath() + ".covers").delete();
                                }
                            }
                        }
                        if (idsToGet.size() > 0) {
                            new AudioGetById(idsToGet).setCallback(new Callback<ArrayList<AudioFile>>() { // from class: com.vkontakte.android.cache.AudioCache.1.1
                                @Override // com.vkontakte.android.api.Callback
                                public void success(ArrayList<AudioFile> files2) {
                                    CacheOpenHelper helper2 = new CacheOpenHelper(VKApplication.context);
                                    SQLiteDatabase db2 = helper2.getWritableDatabase();
                                    db2.beginTransaction();
                                    try {
                                        for (AudioFile file3 : files2) {
                                            ContentValues values = new ContentValues();
                                            values.put(Facebook.ATTRIBUTION_ID_COLUMN_NAME, Integer.valueOf(file3.aid));
                                            values.put("oid", Integer.valueOf(file3.oid));
                                            values.put("artist", file3.artist);
                                            values.put("title", file3.title);
                                            values.put("duration", Integer.valueOf(file3.duration));
                                            values.put("lastplay", Integer.valueOf((int) (System.currentTimeMillis() / 1000)));
                                            values.put("user", (Boolean) true);
                                            values.put("lyrics_id", Integer.valueOf(file3.lyricsID));
                                            db2.insert("files", null, values);
                                            idsToGet.remove(file3.oid + "_" + file3.aid);
                                        }
                                        if (idsToGet.size() > 0) {
                                            Log.i("vk", idsToGet.size() + " files not found");
                                            for (String id : idsToGet) {
                                                db2.delete("files", "oid=" + id.split("_")[0] + " AND aid=" + id.split("_")[1], null);
                                                new File(Environment.getExternalStorageDirectory(), "/.vkontakte/cache/audio/" + id).delete();
                                                Log.i("vk", "Deleted " + id + " as it does not exist on server.");
                                            }
                                        }
                                        db2.setTransactionSuccessful();
                                    } catch (Exception e2) {
                                    }
                                    db2.endTransaction();
                                    db2.close();
                                    helper2.close();
                                }

                                @Override // com.vkontakte.android.api.Callback
                                public void fail(APIRequest.ErrorResponse err) {
                                }
                            }).exec();
                        }
                    } catch (Exception e2) {
                    }
                    db.close();
                    helper.close();
                    Intent intent2 = new Intent(AudioPlayerService.ACTION_UPDATE_AUDIO_LISTS);
                    intent2.putExtra("reload_cached_list", true);
                    VKApplication.context.sendBroadcast(intent2);
                }
            }).start();
        }
    }

    public static void endPlayback(int oid, int aid, int oldOid, int oldAid) {
        Log.d("vk", "End playback for " + oid + "_" + aid);
        if (deleteCurrent) {
            deleteCurrent = false;
            deleteTempFile(oid, aid);
            return;
        }
        if (oldOid != 0 && oldAid != 0) {
            Log.d("vk", "Renaming file " + oldOid + "_" + oldAid + " -> " + oid + "_" + aid);
            File f = new File(Environment.getExternalStorageDirectory(), ".vkontakte/cache/audio/" + oldOid + "_" + oldAid);
            if (f.exists()) {
                File to = new File(f.getParentFile(), oid + "_" + aid);
                f.renameTo(to);
            }
            File f2 = new File(Environment.getExternalStorageDirectory(), ".vkontakte/cache/audio/" + oldOid + "_" + oldAid + ".covers");
            if (f2.exists()) {
                f2.renameTo(new File(f2.getParentFile(), oid + "_" + aid + ".covers"));
            }
            setIDs(oldOid, oldAid, oid, aid);
            if (cachedIDs.remove(oldOid + "_" + oldAid)) {
                cachedIDs.add(oid + "_" + aid);
            }
            if (cacheReqs.remove(oldOid + "_" + oldAid)) {
                cacheReqs.add(oid + "_" + aid);
            }
            Intent intent = new Intent(AudioPlayerService.ACTION_UPDATE_AUDIO_LISTS);
            intent.putExtra("reload_cached_list", true);
            VKApplication.context.sendBroadcast(intent);
        }
        if ((oid == Global.uid || cacheReqs.contains(oid + "_" + aid)) && ranges.containsKey(oid + "_" + aid)) {
            RangesInfo rn = ranges.get(oid + "_" + aid);
            if (rn == null) {
                deleteTempFile(oid, aid);
                return;
            }
            ArrayList<FileRange> fr2 = rn.a;
            Collections.sort(fr2, new Comparator<FileRange>() { // from class: com.vkontakte.android.cache.AudioCache.2
                @Override // java.util.Comparator
                public int compare(FileRange lhs, FileRange rhs) {
                    return lhs.startOffset < rhs.startOffset ? -1 : 1;
                }
            });
            int l = rn.l;
            for (FileRange r : fr2) {
                ArrayList<FileRange> al = new ArrayList<>();
                al.add(r);
                dbgRanges(al, l);
            }
            if (fr2.size() == 0) {
                deleteTempFile(oid, aid);
                return;
            }
            for (int i = 0; i < fr2.size(); i++) {
                for (int j = 0; j < fr2.size(); j++) {
                    if (j != i && fr2.get(j) != null && fr2.get(i) != null) {
                        FileRange a = fr2.get(i);
                        FileRange b = fr2.get(j);
                        if (b.startOffset >= a.startOffset && b.endOffset <= a.endOffset) {
                            fr2.set(j, null);
                        }
                    }
                }
            }
            while (fr2.remove((Object) null)) {
            }
            FileRange prev = fr2.get(0);
            for (int i2 = 1; i2 < fr2.size(); i2++) {
                FileRange r2 = fr2.get(i2);
                if (r2 != null) {
                    if (r2.startOffset <= prev.endOffset) {
                        prev.endOffset = r2.endOffset;
                        fr2.set(i2, null);
                    } else {
                        prev = r2;
                    }
                }
            }
            while (fr2.remove((Object) null)) {
            }
            Log.i("vk", "After remove overlapping");
            for (FileRange r3 : fr2) {
                ArrayList<FileRange> al2 = new ArrayList<>();
                al2.add(r3);
                dbgRanges(al2, l);
            }
            if (fr2.size() == 1 && fr2.get(0).startOffset == 0 && fr2.get(0).endOffset == l) {
                Log.i("vk", "We already have full file");
                return;
            }
            if (cacheReqs.contains(oid + "_" + aid)) {
                ArrayList<FileRange> dl = new ArrayList<>();
                FileRange prev2 = fr2.get(0);
                FileRange prev3 = prev2;
                for (int i3 = 1; i3 < fr2.size(); i3++) {
                    FileRange r4 = fr2.get(i3);
                    FileRange d = new FileRange();
                    d.startOffset = prev3.endOffset;
                    d.endOffset = r4.startOffset;
                    dl.add(d);
                    prev3 = r4;
                }
                if (prev3.endOffset < l) {
                    FileRange d2 = new FileRange();
                    d2.startOffset = prev3.endOffset;
                    d2.endOffset = l;
                    dl.add(d2);
                }
                Log.i("vk", "need to download: ");
                dbgRanges(dl, l);
                RangesInfo info = new RangesInfo();
                info.l = l;
                info.url = rn.url;
                info.a = dl;
                info.file = rn.file;
                downloadParts(info);
                return;
            }
            deleteTempFile(oid, aid);
        }
        if (!isCachedByUser(oid, aid)) {
            deleteTempFile(oid, aid);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void deleteTempFile(final int oid, final int aid) {
        new Thread(new Runnable() { // from class: com.vkontakte.android.cache.AudioCache.3
            @Override // java.lang.Runnable
            public void run() {
                Log.i("vk", "Delete temp file " + oid + "_" + aid);
                File file = new File(Environment.getExternalStorageDirectory(), ".vkontakte/cache/audio/" + oid + "_" + aid);
                if (AudioCache.ranges.containsKey(oid + "_" + aid)) {
                    AudioCache.ranges.remove(oid + "_" + aid);
                }
                if (file.exists()) {
                    file.delete();
                    Log.d("vk", "temp file deleted");
                }
                File file2 = new File(file.getAbsolutePath() + ".covers");
                if (file2.exists()) {
                    file2.delete();
                }
                File dir = new File(Environment.getExternalStorageDirectory(), ".vkontakte/cache/audio/");
                File file3 = new File(dir, oid + "_" + aid + ".deleted");
                Log.i("vk", "del " + file3.getAbsolutePath() + " " + file3.exists());
                if (file3.exists()) {
                    file3.delete();
                }
                Log.i("vk", "End playback for " + oid + "_" + aid + " done!");
            }
        }).start();
    }

    private static void downloadParts(final RangesInfo ri) {
        dlRequests.add(ri);
        if (dlPartsThread == null) {
            Thread thread = new Thread(new Runnable() { // from class: com.vkontakte.android.cache.AudioCache.4
                @Override // java.lang.Runnable
                public void run() {
                    int retries = 0;
                    while (AudioCache.dlRequests.size() > 0) {
                        try {
                            RangesInfo info = (RangesInfo) AudioCache.dlRequests.remove(0);
                            try {
                                URL url = new URL(info.url);
                                while (info.a.size() > 0) {
                                    FileRange r = info.a.get(0);
                                    Log.i("vk", "Downloading: " + r.startOffset + " - " + r.endOffset);
                                    File dir = new File(Environment.getExternalStorageDirectory(), ".vkontakte/cache/audio/");
                                    if (!dir.exists()) {
                                        dir.mkdirs();
                                    }
                                    File file = new File(dir, info.oid + "_" + info.aid);
                                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                                    conn.setRequestProperty("Range", "bytes=" + r.startOffset + "-" + r.endOffset);
                                    conn.connect();
                                    InputStream sin = conn.getInputStream();
                                    FileOutputStream os = new FileOutputStream(file, true);
                                    os.getChannel().position(r.startOffset);
                                    byte[] buf = new byte[AudioCache.COPY_BUFFER_SIZE];
                                    int read;
                                    while ((read = sin.read(buf)) != -1) {
                                        os.write(buf, 0, read);
                                        r.startOffset += read;
                                    }
                                    os.close();
                                    sin.close();
                                    conn.disconnect();
                                    info.a.remove(0);
                                    Log.i("vk", "Done!");
                                }
                                AudioCache.saveFile(true, info.file);
                            } catch (IOException e) {
                                Log.w("vk", "IOException, retrying...");
                                Thread.sleep(1000L);
                                retries++;
                                AudioCache.dlRequests.add(info);
                            }
                        } catch (Exception x) {
                            Log.w("vk", "error downloading", x);
                            AudioCache.deleteTempFile(ri.oid, ri.aid);
                        }
                    }
                    Thread unused = AudioCache.dlPartsThread = null;
                }
            });
            dlPartsThread = thread;
            thread.start();
        }
    }

    public static void saveFile(boolean forced, AudioFile file) {
        Log.i("vk", "Save file " + file.oid + "_" + file.aid);
        if (isCached(file.oid, file.aid)) {
            if (forced) {
                CacheOpenHelper helper = new CacheOpenHelper(context);
                SQLiteDatabase db = helper.getWritableDatabase();
                try {
                    ContentValues values = new ContentValues();
                    values.put("user", Boolean.valueOf(forced));
                    values.put("file_size", Integer.valueOf(file.fileSize));
                    Log.d("vk", "Updating: " + values + ", " + file.oid + "_" + file.aid);
                    db.update("files", values, "aid=" + file.aid + " and oid=" + file.oid, null);
                } catch (Exception e) {
                }
                db.close();
                helper.close();
                return;
            }
            return;
        }
        if (!cachedIDs.contains(file.oid + "_" + file.aid)) {
            cachedIDs.add(file.oid + "_" + file.aid);
        }
        Intent intent = new Intent(AudioPlayerService.ACTION_UPDATE_AUDIO_LISTS);
        VKApplication.context.sendBroadcast(intent);
        CacheOpenHelper helper2 = new CacheOpenHelper(context);
        SQLiteDatabase db2 = helper2.getWritableDatabase();
        try {
            ContentValues values2 = new ContentValues();
            values2.put(Facebook.ATTRIBUTION_ID_COLUMN_NAME, Integer.valueOf(file.aid));
            values2.put("oid", Integer.valueOf(file.oid));
            values2.put("artist", file.artist);
            values2.put("title", file.title);
            values2.put("duration", Integer.valueOf(file.duration));
            values2.put("lastplay", Integer.valueOf((int) (System.currentTimeMillis() / 1000)));
            values2.put("user", Boolean.valueOf(forced));
            values2.put("lyrics_id", Integer.valueOf(file.lyricsID));
            values2.put("file_size", Integer.valueOf(file.fileSize));
            Log.i("vk", "Inserting: " + values2);
            db2.insert("files", null, values2);
        } catch (Exception x) {
            Log.w("vk", "Error inserting audio cache file", x);
        }
        db2.close();
        helper2.close();
        File dir = new File(Environment.getExternalStorageDirectory(), ".vkontakte/cache/audio/");
        File f = new File(dir, file.oid + "_" + file.aid + ".deleted");
        Log.i("vk", "del " + f.getAbsolutePath() + " " + f.exists());
        if (f.exists()) {
            f.delete();
        }
    }

    public static void saveCurrent(boolean forced) {
        AudioFile file = AudioPlayerService.sharedInstance.getCurrentFile();
        saveFile(forced, file);
    }

    public static void updatePlayTime(int oid, int aid) {
        CacheOpenHelper helper = new CacheOpenHelper(context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("lastplay", Integer.valueOf((int) (System.currentTimeMillis() / 1000)));
            db.update("files", values, "aid=" + aid + " and oid=" + oid, null);
        } catch (Exception x) {
            Log.w("vk", x);
        }
        db.close();
        helper.close();
    }

    public static int getCoverVersion(int oid, int aid) {
        int result = 0;
        CacheOpenHelper helper = new CacheOpenHelper(context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            Cursor cursor = db.query("files", new String[]{"cover_version"}, "aid=" + aid + " AND oid=" + oid, null, null, null, null);
            cursor.moveToFirst();
            result = cursor.getInt(0);
            cursor.close();
        } catch (Exception x) {
            if (x.getMessage().indexOf("no such column") > -1) {
                db.execSQL("ALTER TABLE files ADD cover_version int not null default 0");
                db.execSQL("ALTER TABLE files ADD lyrics text");
            }
            Log.w("vk", x);
        }
        db.close();
        helper.close();
        return result;
    }

    public static int setCoverVersion(int oid, int aid, int ver) {
        CacheOpenHelper helper = new CacheOpenHelper(context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("cover_version", Integer.valueOf(ver));
            db.update("files", values, "aid=" + aid + " AND oid=" + oid, null);
        } catch (Exception x) {
            Log.w("vk", x);
        }
        db.close();
        helper.close();
        return 0;
    }

    public static void setIDs(int oid, int aid, int newOid, int newAid) {
        CacheOpenHelper helper = new CacheOpenHelper(context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("oid", Integer.valueOf(newOid));
            values.put(Facebook.ATTRIBUTION_ID_COLUMN_NAME, Integer.valueOf(newAid));
            db.update("files", values, "aid=" + aid + " AND oid=" + oid, null);
        } catch (Exception x) {
            Log.w("vk", x);
        }
        db.close();
        helper.close();
    }

    public static String getLyrics(int oid, int aid) {
        String result = null;
        CacheOpenHelper helper = new CacheOpenHelper(context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            Cursor cursor = db.query("files", new String[]{"lyrics"}, "aid=" + aid + " AND oid=" + oid, null, null, null, null);
            cursor.moveToFirst();
            result = cursor.getString(0);
            cursor.close();
        } catch (Exception x) {
            if (x.getMessage().indexOf("no such column") > -1) {
                db.execSQL("ALTER TABLE files ADD cover_version int not null default 0");
                db.execSQL("ALTER TABLE files ADD lyrics text");
            }
            Log.w("vk", x);
        }
        db.close();
        helper.close();
        return result;
    }

    public static int saveLyrics(int oid, int aid, String l) {
        CacheOpenHelper helper = new CacheOpenHelper(context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("lyrics", l);
            db.update("files", values, "aid=" + aid + " AND oid=" + oid, null);
        } catch (Exception x) {
            Log.w("vk", x);
        }
        db.close();
        helper.close();
        return 0;
    }

    public static boolean isCached(int oid, int aid) {
        if (!filledIDs) {
            fillIDs(VKApplication.context);
        }
        File dir = new File(Environment.getExternalStorageDirectory(), ".vkontakte/cache/audio/");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        if (!cachedIDs.contains(oid + "_" + aid) && !cacheReqs.contains(oid + "_" + aid)) {
            boolean result = false;
            CacheOpenHelper helper = new CacheOpenHelper(context);
            SQLiteDatabase db = helper.getWritableDatabase();
            try {
                Cursor cursor = db.query("files", new String[]{"count(*)"}, "`oid`=" + oid + " and `aid`=" + aid, null, null, null, null);
                result = cursor.getCount() > 0 && cursor.moveToFirst() && cursor.getInt(0) > 0;
                cursor.close();
            } catch (Exception e) {
            }
            db.close();
            helper.close();
            return result;
        }
        return true;
    }

    public static boolean isCachedByUser(int oid, int aid) {
        if (cacheReqs.contains(oid + "_" + aid)) {
            return true;
        }
        File dir = new File(Environment.getExternalStorageDirectory(), ".vkontakte/cache/audio/");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        if (oid == Global.uid) {
            return new File(dir, oid + "_" + aid).exists();
        }
        boolean result = false;
        CacheOpenHelper helper = new CacheOpenHelper(context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            Cursor cursor = db.query("files", new String[]{"count(*)"}, "`oid`=" + oid + " and `aid`=" + aid + " and `user`=1", null, null, null, null);
            result = cursor.getCount() > 0 && cursor.moveToFirst() && cursor.getInt(0) > 0;
            cursor.close();
        } catch (Exception e) {
        }
        db.close();
        helper.close();
        return result;
    }

    public static void deleteOld() {
        CacheOpenHelper helper = new CacheOpenHelper(context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            Cursor cursor = db.query("files", null, "user=0", null, null, null, "lastplay asc");
            cursor.moveToFirst();
            if (cursor.getCount() > 10) {
                int nDel = cursor.getCount() - 10;
                String where = "";
                for (int i = 0; i < nDel; i++) {
                    Log.d("vk", "Deleted audio " + cursor.getInt(0) + "_" + cursor.getInt(1));
                    where = where + "or(oid=" + cursor.getInt(0) + " AND aid=" + cursor.getInt(1) + ")";
                    new File(Environment.getExternalStorageDirectory(), ".vkontakte/cache/audio/" + cursor.getInt(0) + "_" + cursor.getInt(1)).delete();
                    cachedIDs.remove(cursor.getInt(0) + "_" + cursor.getInt(1));
                    cursor.moveToNext();
                }
                cursor.close();
                db.delete("files", where.substring(2), null);
                Intent intent = new Intent(AudioPlayerService.ACTION_UPDATE_AUDIO_LISTS);
                intent.putExtra("reload_cached_list", true);
                VKApplication.context.sendBroadcast(intent);
            }
        } catch (Exception x) {
            Log.w("vk", x);
        }
        db.close();
        helper.close();
    }

    public static void clear() {
        CacheOpenHelper helper = new CacheOpenHelper(VKApplication.context);
        SQLiteDatabase db = helper.getWritableDatabase();
        Log.d("vk", "Clear audio cache");
        try {
            db.delete("files", null, null);
            File[] files = new File(Environment.getExternalStorageDirectory(), ".vkontakte/cache/audio/").listFiles();
            for (File f : files) {
                Log.d("vk", "Deleting: " + f.getAbsolutePath());
                f.delete();
            }
            Log.d("vk", "All deleted");
            cachedIDs.clear();
            Intent intent = new Intent(AudioPlayerService.ACTION_UPDATE_AUDIO_LISTS);
            intent.putExtra("reload_cached_list", true);
            VKApplication.context.sendBroadcast(intent);
        } catch (Exception x) {
            Log.w("vk", x);
        }
        db.close();
        helper.close();
    }

    public static void deleteCurrent() {
        AudioFile f = AudioPlayerService.sharedInstance.getCurrentFile();
        if (cachedIDs == null) {
            fillIDs(VKApplication.context);
        }
        cachedIDs.remove(f.oid + "_" + f.aid);
        CacheOpenHelper helper = new CacheOpenHelper(context);
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            db.delete("files", "aid=" + f.aid + " and oid=" + f.oid, null);
        } catch (Exception e) {
        }
        db.close();
        helper.close();
        Intent intent = new Intent(AudioPlayerService.ACTION_UPDATE_AUDIO_LISTS);
        intent.putExtra("reload_cached_list", true);
        VKApplication.context.sendBroadcast(intent);
        File dir = new File(Environment.getExternalStorageDirectory(), ".vkontakte/cache/audio/");
        File file = new File(dir, f.oid + "_" + f.aid + ".deleted");
        try {
            file.createNewFile();
            FileOutputStream os = new FileOutputStream(file);
            os.write(1);
            os.close();
        } catch (Exception e2) {
        }
        deleteCurrent = true;
    }

    public static ArrayList<AudioFile> getCachedList(Context context2) {
        File dir = new File(Environment.getExternalStorageDirectory(), ".vkontakte/cache/audio/");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        CacheOpenHelper helper = new CacheOpenHelper(context2);
        SQLiteDatabase db = helper.getWritableDatabase();
        ArrayList<AudioFile> list = new ArrayList<>();
        Log.i("vk", "DB version = " + db.getVersion());
        try {
            Cursor cursor = db.query("files", null, null, null, null, null, null);
            cursor.moveToFirst();
            int i = 0;
            ContentValues values = new ContentValues();
            do {
                DatabaseUtils.cursorRowToContentValues(cursor, values);
                AudioFile file = new AudioFile();
                file.oid = values.getAsInteger("oid").intValue();
                file.aid = values.getAsInteger(Facebook.ATTRIBUTION_ID_COLUMN_NAME).intValue();
                file.title = values.getAsString("title");
                file.artist = values.getAsString("artist");
                file.duration = values.getAsInteger("duration").intValue();
                file.lyricsID = values.getAsInteger("lyrics_id").intValue();
                file.durationS = String.format("%d:%02d", Integer.valueOf(file.duration / 60), Integer.valueOf(file.duration % 60));
                list.add(file);
                i++;
            } while (cursor.moveToNext());
            cursor.close();
        } catch (Exception x) {
            Log.w("vk", x);
        }
        db.close();
        helper.close();
        context = context2;
        deleteOld();
        return list;
    }

    public static class Proxy {
        private ServerSocket ss;

        public Proxy(Context _context) {
            Context unused = AudioCache.context = _context;
        }

        public void start() {
            new Thread(new Runnable() { // from class: com.vkontakte.android.cache.AudioCache.Proxy.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        Proxy.this.ss = new ServerSocket();
                        InetSocketAddress isa = new InetSocketAddress("127.0.0.1", AudioCache.PROXY_PORT);
                        Proxy.this.ss.bind(isa);
                        while (true) {
                            Socket s = Proxy.this.ss.accept();
                            new ProxyRunner(s);
                            Log.i("vk", "accepted");
                        }
                    } catch (Exception x) {
                        Log.w("vk", x);
                    }
                }
            }).start();
        }

        public void stop() {
            try {
                this.ss.close();
            } catch (Exception e) {
            }
        }
    }

    private static ArrayList<FileRange> intersectRanges(ArrayList<FileRange> a, FileRange b) {
        ArrayList<FileRange> result = new ArrayList<>();
        for (FileRange r : a) {
            if (b.startOffset >= r.startOffset && b.endOffset <= r.endOffset) {
                b.needDownload = false;
                result.add(b);
            } else if (b.startOffset < r.startOffset && b.endOffset > r.startOffset && b.endOffset <= r.endOffset) {
                FileRange r1 = new FileRange();
                r1.startOffset = b.startOffset;
                r1.endOffset = r.endOffset - 1;
                r1.needDownload = true;
                result.add(r1);
                FileRange r2 = new FileRange();
                r2.startOffset = r.startOffset;
                r2.endOffset = b.endOffset;
                r2.needDownload = false;
                result.add(r2);
            } else if (b.startOffset > r.startOffset && b.startOffset < r.endOffset && b.endOffset > r.endOffset) {
                FileRange r12 = new FileRange();
                r12.startOffset = b.startOffset;
                r12.endOffset = r.endOffset;
                r12.needDownload = false;
                result.add(r12);
                FileRange r22 = new FileRange();
                r22.startOffset = r.endOffset + 1;
                r22.endOffset = b.endOffset;
                r22.needDownload = true;
                result.add(r22);
            } else if (b.startOffset < r.startOffset && b.endOffset > r.endOffset) {
                FileRange r13 = new FileRange();
                r13.startOffset = b.startOffset;
                r13.endOffset = r.startOffset - 1;
                r13.needDownload = true;
                result.add(r13);
                FileRange r23 = new FileRange();
                r23.startOffset = r.startOffset;
                r23.endOffset = r.endOffset;
                r23.needDownload = false;
                result.add(r23);
                FileRange r3 = new FileRange();
                r3.startOffset = r.endOffset;
                r3.endOffset = b.endOffset;
                r3.needDownload = true;
                result.add(r3);
            }
        }
        if (result.size() == 0) {
            b.needDownload = true;
            result.add(b);
        }
        return result;
    }

    private static class ProxyRunner implements Runnable {
        InputStream in;
        OutputStream out;
        private int retries;
        Socket sck;

        public ProxyRunner(Socket s) {
            this.sck = s;
            try {
                this.in = s.getInputStream();
                this.out = s.getOutputStream();
            } catch (Exception e) {
            }
            Thread thread = new Thread(this);
            thread.setPriority(1);
            thread.start();
        }

        /* JADX WARN: Removed duplicated region for block: B:109:0x0696 A[Catch: Exception -> 0x06a9, TRY_ENTER, TRY_LEAVE, TryCatch #4 {Exception -> 0x06a9, blocks: (B:77:0x051e, B:81:0x0539, B:83:0x056a, B:85:0x0578, B:109:0x0696, B:86:0x0598), top: B:132:0x051e }] */
        /* JADX WARN: Removed duplicated region for block: B:115:0x073c A[Catch: Exception -> 0x060d, TryCatch #2 {Exception -> 0x060d, blocks: (B:4:0x0005, B:6:0x0017, B:8:0x003d, B:10:0x004c, B:12:0x0068, B:17:0x00c3, B:19:0x0134, B:20:0x0173, B:22:0x0188, B:23:0x018b, B:25:0x01b9, B:26:0x01bc, B:28:0x01ca, B:30:0x01f2, B:32:0x020c, B:33:0x021a, B:34:0x025b, B:36:0x02ae, B:37:0x02b2, B:38:0x02d5, B:41:0x02e3, B:43:0x02ec, B:45:0x0309, B:47:0x031d, B:48:0x0347, B:50:0x0383, B:51:0x0385, B:107:0x0679, B:58:0x0416, B:112:0x06aa, B:113:0x06b7, B:115:0x073c, B:117:0x0744, B:119:0x074c, B:121:0x0758, B:54:0x03bf, B:56:0x03da, B:57:0x03de, B:93:0x05df, B:103:0x0622, B:105:0x0647, B:90:0x05af), top: B:129:0x0005, inners: #7 }] */
        /* JADX WARN: Removed duplicated region for block: B:126:0x076c A[PHI: r35
  0x076c: PHI (r35v2 'tagLen' int) = (r35v1 'tagLen' int), (r35v1 'tagLen' int), (r35v1 'tagLen' int), (r35v1 'tagLen' int), (r35v5 'tagLen' int) binds: [B:63:0x04a4, B:65:0x04b0, B:67:0x04bc, B:69:0x04c8, B:71:0x050b] A[DONT_GENERATE, DONT_INLINE]] */
        @Override // java.lang.Runnable
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public void run() {
            /*
                Method dump skipped, instruction units count: 1904
                To view this dump change 'Code comments level' option to 'DEBUG'
            */
            throw new UnsupportedOperationException("Method not decompiled: com.vkontakte.android.cache.AudioCache.ProxyRunner.run():void");
        }

        private HashMap<String, String> parseHeaders(String req) {
            HashMap<String, String> headers = new HashMap<>();
            Pattern ptn = Pattern.compile("([A-Za-z-]+): ([^\r]+)");
            Matcher matcher = ptn.matcher(req);
            while (matcher.find()) {
                headers.put(matcher.group(1).toLowerCase(), matcher.group(2));
            }
            return headers;
        }
    }

    private static void dbgRanges(ArrayList<FileRange> r, int len) {
        int cs = len / 30;
        String s = "";
        for (int i = 0; i < 30; i++) {
            int l = cs * i;
            boolean f = false;
            Iterator<FileRange> it2 = r.iterator();
            while (true) {
                if (!it2.hasNext()) {
                    break;
                }
                FileRange rn = it2.next();
                if (rn.startOffset <= l && rn.endOffset >= l) {
                    f = true;
                    break;
                }
            }
            s = f ? s + "#" : s + "-";
        }
        Log.d("vk", s + " [" + r.get(0).startOffset + " - " + r.get(r.size() - 1).endOffset + "]");
    }

    private static class RangesInfo {
        ArrayList<FileRange> a;
        int aid;
        AudioFile file;
        int l;
        int oid;
        public String url;

        private RangesInfo() {
            this.a = new ArrayList<>();
        }
    }

    private static class FileRange {
        public int endOffset;
        public boolean needDownload;
        public int startOffset;

        private FileRange() {
        }
    }
}
