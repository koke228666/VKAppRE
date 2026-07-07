package com.vkontakte.android.cache;

import android.app.ActivityManager;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Environment;
import com.facebook.android.Facebook;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.StackBlur;
import com.vkontakte.android.SystemUtils;
import com.vkontakte.android.VKApplication;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

/* JADX INFO: loaded from: classes.dex */
public class AlbumArtRetriever {
    public static final boolean USE_DISCOGS = false;
    private static LruCache<String, CoversHolder> cache = new LruCache<>(3);

    public interface ImageLoadCallback {
        void notAvailable(int i, int i2);

        void onImageLoaded(Bitmap bitmap, int i, int i2);
    }

    public static boolean saveCovers(byte[] data, int oid, int aid) {
        File file = null;
        Bitmap bmp = null;
        try {
            file = new File(Environment.getExternalStorageDirectory(), ".vkontakte/cache/audio/" + oid + "_" + aid + ".covers");
            BitmapFactory.Options opts = new BitmapFactory.Options();
            if (((ActivityManager) VKApplication.context.getSystemService("activity")).getMemoryClass() < 32) {
                opts.inSampleSize = 2;
            }
            bmp = BitmapFactory.decodeByteArray(data, 0, data.length, opts);

            if (bmp == null) {
                file.delete();
                return false;
            }
            FileOutputStream os = new FileOutputStream(file);
            DataOutputStream s = new DataOutputStream(os);
            s.writeInt(data.length);
            s.write(data);
            Bitmap thumb1 = Bitmap.createScaledBitmap(bmp, 170, 170, true);
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            thumb1.compress(Bitmap.CompressFormat.JPEG, 93, buf);
            s.writeInt(buf.size());
            s.write(buf.toByteArray());
            buf.reset();
            Bitmap thumb2 = Bitmap.createScaledBitmap(thumb1, 100, 100, false);
            StackBlur.blurBitmap(thumb2, 4);
            ByteArrayOutputStream buf2 = new ByteArrayOutputStream();
            thumb2.compress(Bitmap.CompressFormat.JPEG, 99, buf2);
            s.writeInt(buf2.size());
            s.write(buf2.toByteArray());
            os.close();
        } catch (Throwable x) {
            Log.w("vk", x);
        }
        return true;
    }

    public static void saveCoversFromFile(int oid, int aid) {
        if (AudioCache.getCoverVersion(oid, aid) < 1) {
            File file = new File(Environment.getExternalStorageDirectory(), ".vkontakte/cache/audio/" + oid + "_" + aid + ".covers");
            if (!file.exists()) {
                try {
                    File file2 = new File(Environment.getExternalStorageDirectory(), ".vkontakte/cache/audio/" + oid + "_" + aid);
                    try {
                        FileInputStream in = new FileInputStream(file2);
                        int tagLen = 0;
                        int tagRead = 0;
                        ByteArrayOutputStream tagBuf = new ByteArrayOutputStream();
                        byte[] buf = new byte[10240];
                        while (true) {
                            int read = in.read(buf);
                            if (read > 0) {
                                if (buf[0] == 73 && buf[1] == 68 && buf[2] == 51) {
                                    int tagLen2 = buf[9] | (buf[8] << 7) | (buf[7] << 14) | (buf[6] << 21);
                                    tagLen = tagLen2 + 20;
                                    Log.i("vk", "Found ID3v2 tag, len=" + tagLen);
                                    if (tagLen < 1024000) {
                                        tagBuf = new ByteArrayOutputStream();
                                    }
                                }
                                if (tagBuf != null && tagRead < tagLen) {
                                    tagBuf.write(buf, 0, Math.min(tagLen - tagRead, read));
                                    tagRead += read;
                                }
                                if (tagBuf != null && tagRead >= tagLen) {
                                    Log.i("vk", "Tag read, len=" + tagBuf.size());
                                    ID3Parser parser = new ID3Parser(tagBuf.toByteArray());
                                    tagBuf = null;
                                    if (parser.getAlbumArt() != null && saveCovers(parser.getAlbumArt(), oid, aid)) {
                                        broadcastCoverAvailable(oid, aid);
                                    } else {
                                        getCoversFromDiscogs(parser.getArtist(), parser.getAlbum(), oid, aid);
                                    }
                                }
                            } else {
                                return;
                            }
                        }
                    } catch (Exception e) {
                        Log.w("vk", "error saving covers", e);
                    }
                } catch (Exception e2) {
                    //x = e2;
                }
            }
        }
    }

    public static void getCoversFromDiscogs(String artist, String _album, int oid, int aid) {
    }

    /* JADX INFO: renamed from: com.vkontakte.android.cache.AlbumArtRetriever$1, reason: invalid class name */
    static class AnonymousClass1 implements Runnable {
        final /* synthetic */ String val$_album;
        final /* synthetic */ int val$aid;
        final /* synthetic */ String val$artist;
        final /* synthetic */ int val$oid;

        AnonymousClass1(String str, String str2, int i, int i2) {
            this.val$_album = str;
            this.val$artist = str2;
            this.val$oid = i;
            this.val$aid = i2;
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                String album = this.val$_album;
                if (album != null) {
                    album = album.replaceAll("\\([^\\)]+\\)", "");
                }
                Locale locale = Locale.US;
                Object[] objArr = new Object[2];
                objArr[0] = album != null ? Uri.encode(album) : "";
                objArr[1] = this.val$artist != null ? Uri.encode(this.val$artist) : "";
                String url = String.format(locale, "http://api.discogs.com/database/search?type=master&release_title=%s&artist=%s", objArr);
                Log.d("vk", "Sending request -> " + url);
                byte[] d = Global.getURL(url);
                String resp = new String(d, "UTF-8");
                Log.d("vk", "Discogs Resp=" + resp);
                JSONObject jo = (JSONObject) new JSONTokener(resp).nextValue();
                JSONArray results = jo.getJSONArray("results");
                boolean acceptBad = false;
                boolean found = false;
                for (int k = 0; k < 2; k++) {
                    int i = 0;
                    while (true) {
                        if (i >= results.length()) {
                            break;
                        }
                        JSONObject result = results.getJSONObject(i);
                        JSONArray format = result.getJSONArray("format");
                        boolean accept = true;
                        for (int j = 0; j < format.length(); j++) {
                            String ff = format.getString(j).toLowerCase();
                            if (!acceptBad && (ff.startsWith("unofficial") || ff.startsWith("vinyl") || ff.startsWith("compilation"))) {
                                accept = false;
                                break;
                            }
                        }
                        if (accept) {
                            String imgUrl = result.getString("thumb").replace("R-90-", "R-");
                            if (imgUrl.startsWith("http://s.pixogs.com")) {
                                continue;
                            } else {
                                Log.d("vk", "Downloading image " + imgUrl);
                                found = true;
                                byte[] imgData = Global.getURL(imgUrl);
                                Log.d("vk", "Download ok, size=" + imgData.length);
                                BitmapFactory.Options opts = new BitmapFactory.Options();
                                opts.inJustDecodeBounds = true;
                                BitmapFactory.decodeByteArray(imgData, 0, imgData.length, opts);
                                if (!SystemUtils.IS_ART_RUNTIME) {
                                    System.gc();
                                }
                                if (Math.abs(opts.outWidth - opts.outHeight) > 100) {
                                    Log.d("vk", "not square");
                                } else if (AlbumArtRetriever.saveCovers(imgData, this.val$oid, this.val$aid)) {
                                    AlbumArtRetriever.broadcastCoverAvailable(this.val$oid, this.val$aid);
                                }
                            }
                        }
                        i++;
                    }
                    if (found) {
                        break;
                    }
                    acceptBad = true;
                }
                if (!found) {
                    AudioCache.setCoverVersion(this.val$oid, this.val$aid, 1);
                }
            } catch (Exception x) {
                Log.w("vk", x);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void broadcastCoverAvailable(int oid, int aid) {
        Intent intent = new Intent(AudioCache.ACTION_ALBUM_ART_AVAILABLE);
        intent.putExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, aid);
        intent.putExtra("oid", oid);
        VKApplication.context.sendBroadcast(intent);
    }

    public static Bitmap getCoverImage(int aid, int oid, int type) {
        CoversHolder cached = cache.get(oid + "_" + aid);
        if (cached != null) {
            switch (type) {
                case 0:
                    return cached.full;
                case 1:
                    return cached.small;
                case 2:
                    return cached.blur;
            }
        }
        return null;
    }

    public static void getCoverImage(int aid, int oid, int type, ImageLoadCallback c) {
        getCoverImage(aid, oid, 0, 0, type, c);
    }

    public static void getCoverImage(final int aid, final int oid, final int oldAid, final int oldOid, final int type, final ImageLoadCallback callback) {
        CoversHolder cached = cache.get(oid + "_" + aid);
        if (cached != null) {
            switch (type) {
                case 0:
                    callback.onImageLoaded(cached.full, oid, aid);
                    break;
                case 1:
                    callback.onImageLoaded(cached.small, oid, aid);
                    break;
                case 2:
                    callback.onImageLoaded(cached.blur, oid, aid);
                    break;
            }
            return;
        }
        CoversHolder cached2 = cache.get(oldOid + "_" + oldAid);
        if (cached2 != null) {
            switch (type) {
                case 0:
                    callback.onImageLoaded(cached2.full, oid, aid);
                    break;
                case 1:
                    callback.onImageLoaded(cached2.small, oid, aid);
                    break;
                case 2:
                    callback.onImageLoaded(cached2.blur, oid, aid);
                    break;
            }
            return;
        }
        new Thread(new Runnable() { // from class: com.vkontakte.android.cache.AlbumArtRetriever.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    File file = new File(Environment.getExternalStorageDirectory(), ".vkontakte/cache/audio/" + oid + "_" + aid + ".covers");
                    File file2 = new File(Environment.getExternalStorageDirectory(), ".vkontakte/cache/audio/" + oldOid + "_" + oldAid + ".covers");
                    if (!file.exists()) {
                        file = file2;
                        if (!file2.exists()) {
                            callback.notAvailable(oid, aid);
                        }
                    }
                    FileInputStream is = new FileInputStream(file);
                    DataInputStream s = new DataInputStream(is);
                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    if (((ActivityManager) VKApplication.context.getSystemService("activity")).getMemoryClass() < 32) {
                        opts.inSampleSize = 2;
                    }
                    CoversHolder ch = new CoversHolder(null);
                    int l = s.readInt();
                    byte[] buf = new byte[l];
                    s.read(buf);
                    ch.full = BitmapFactory.decodeByteArray(buf, 0, buf.length, opts);
                    if (!SystemUtils.IS_ART_RUNTIME) {
                        System.gc();
                    }
                    int l2 = s.readInt();
                    byte[] buf2 = new byte[l2];
                    s.read(buf2);
                    ch.small = BitmapFactory.decodeByteArray(buf2, 0, buf2.length);
                    if (!SystemUtils.IS_ART_RUNTIME) {
                        System.gc();
                    }
                    int l3 = s.readInt();
                    byte[] buf3 = new byte[l3];
                    s.read(buf3);
                    ch.blur = BitmapFactory.decodeByteArray(buf3, 0, buf3.length);
                    if (!SystemUtils.IS_ART_RUNTIME) {
                        System.gc();
                    }
                    is.close();
                    ch.aid = aid;
                    ch.oid = oid;
                    AlbumArtRetriever.cache.put(oid + "_" + aid, ch);
                    switch (type) {
                        case 0:
                            callback.onImageLoaded(ch.full, oid, aid);
                            break;
                        case 1:
                            callback.onImageLoaded(ch.small, oid, aid);
                            break;
                        case 2:
                            callback.onImageLoaded(ch.blur, oid, aid);
                            break;
                    }
                } catch (Throwable x) {
                    Log.w("vk", x);
                }
            }
        }).start();
    }

    private static class CoversHolder {
        int aid;
        Bitmap blur;
        Bitmap full;
        int oid;
        Bitmap small;

        private CoversHolder() {
        }

        /* synthetic */ CoversHolder(AnonymousClass1 x0) {
            this();
        }
    }
}
