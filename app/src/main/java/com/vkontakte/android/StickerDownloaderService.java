package com.vkontakte.android;

import android.app.IntentService;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.text.TextUtils;
import android.widget.RemoteViews;
import com.vkontakte.android.api.store.StoreSetActive;
import com.vkontakte.android.data.Stickers;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FilenameFilter;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/* JADX INFO: loaded from: classes.dex */
public class StickerDownloaderService extends IntentService {
    private static final boolean DEBUG = false;
    private static final int ID_NOTIFICATION_DONE = 2305;
    private static final int ID_NOTIFICATION_FAILED = 2605;
    private static final int ID_NOTIFICATION_PROGRESS = 2005;
    public static StickerDownloaderService currentInstance;
    private String destPath;
    private Notification.Builder notifyBuilder;
    private int packId;
    private float percent;
    private Notification progress;
    private ArrayList<Integer> queue;
    private boolean silent;
    private String title;
    private RemoteViews uploadView;
    private String url;

    public StickerDownloaderService() {
        super("StickerDownloader");
        this.queue = new ArrayList<>();
        this.silent = false;
    }

    @Override // android.app.IntentService, android.app.Service
    public void onCreate() {
        super.onCreate();
        currentInstance = this;
    }

    @Override // android.app.IntentService, android.app.Service
    public void onDestroy() {
        super.onDestroy();
        currentInstance = null;
    }

    public int getCurrentPackId() {
        return this.packId;
    }

    public float getCurrentProgress() {
        return this.percent;
    }

    @Override // android.app.IntentService, android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent.hasExtra("id")) {
            this.queue.add(Integer.valueOf(intent.getIntExtra("id", 0)));
            Stickers.broadcastUpdate();
        }
        return super.onStartCommand(intent, flags, startId);
    }

    @Override // android.app.IntentService
    public void onHandleIntent(Intent intent) {
        this.url = intent.getStringExtra("url");
        if (intent.hasExtra("id")) {
            this.packId = intent.getIntExtra("id", 0);
            this.title = intent.getStringExtra("title");
            this.silent = intent.getBooleanExtra("silent", false);
            this.destPath = null;
            this.queue.remove(Integer.valueOf(this.packId));
        } else {
            this.destPath = intent.getStringExtra("dest_path");
            this.packId = 0;
            Log.d("vk", "Will download " + this.url + " -> " + this.destPath);
        }
        download();
    }

    public boolean isInQueue(int id) {
        return this.queue.contains(Integer.valueOf(id));
    }

    private void updateProgress(int loaded, int total) {
        if (this.destPath == null && !this.silent) {
            this.percent = loaded / total;
            Intent intent1 = new Intent(Stickers.ACTION_STICKERS_DOWNLOAD_PROGRESS);
            intent1.putExtra("id", this.packId);
            intent1.putExtra("progress", this.percent);
            sendBroadcast(intent1);
            if (this.notifyBuilder == null) {
                this.notifyBuilder = new Notification.Builder(this).setContentTitle(getString(R.string.stickers_progress, new Object[]{this.title})).setOngoing(true).setProgress(total, loaded, false).setSmallIcon(android.R.drawable.stat_sys_download);
            } else {
                this.notifyBuilder.setProgress(total, loaded, false);
            }
            this.progress = this.notifyBuilder.getNotification();
            if (Build.VERSION.SDK_INT >= 21) {
                this.progress.color = getResources().getColor(R.color.brand_primary);
            }
            ((NotificationManager) getSystemService("notification")).notify(this.packId + 2005, this.progress);
        }
    }

    private void showDone() {
        if (this.destPath == null && !this.silent) {
            Notification notification = new Notification.Builder(this).setContentTitle(getString(R.string.app_name)).setTicker(getString(R.string.stickers_ok, new Object[]{this.title})).setContentText(getString(R.string.stickers_ok, new Object[]{this.title})).setSmallIcon(R.drawable.ic_stat_notify_ok).setAutoCancel(true).getNotification();
            if (Build.VERSION.SDK_INT >= 21) {
                notification.color = getResources().getColor(R.color.brand_primary);
            }
            ((NotificationManager) getSystemService("notification")).cancel(this.packId + 2005);
            ((NotificationManager) getSystemService("notification")).notify(this.packId + ID_NOTIFICATION_DONE, notification);
        }
    }

    private void showFailed() {
        Notification notification;
        if (this.destPath == null && !this.silent) {
            Intent intent = new Intent(this, getClass());
            intent.putExtra("id", this.packId);
            intent.putExtra("title", this.title);
            intent.putExtra("url", this.url);
            if (Build.VERSION.SDK_INT < 14) {
                notification = new Notification(17301624, getString(R.string.stickers_fail, new Object[]{this.title}), 0L);
                notification.setLatestEventInfo(this, getString(R.string.app_name), getString(R.string.stickers_fail, new Object[]{this.title}), PendingIntent.getService(this, 0, intent, 0));
                notification.flags |= 16;
            } else {
                notification = new Notification.Builder(this).setContentTitle(getString(R.string.app_name)).setTicker(getString(R.string.stickers_fail, new Object[]{this.title})).setContentText(getString(R.string.stickers_fail, new Object[]{this.title})).setSmallIcon(17301624).setContentIntent(PendingIntent.getService(this, 0, intent, 0)).setAutoCancel(true).getNotification();
            }
            if (Build.VERSION.SDK_INT >= 21) {
                notification.color = getResources().getColor(R.color.brand_primary);
            }
            ((NotificationManager) getSystemService("notification")).cancel(this.packId + 2005);
            ((NotificationManager) getSystemService("notification")).notify(this.packId + ID_NOTIFICATION_FAILED, notification);
        }
    }

    private void download() {
        File file;
        InputStream in;
        int total;
        ((NotificationManager) getSystemService("notification")).cancel(this.packId + ID_NOTIFICATION_FAILED);
        updateProgress(0, 10);
        if (this.packId > 0 && Stickers.getPackState(this.packId) == 5) {
            boolean result = new StoreSetActive(this.packId, true).execSync();
            if (!result) {
                showFailed();
                this.packId = 0;
                Stickers.broadcastUpdate();
                return;
            } else {
                ArrayList<String> order = new ArrayList<>();
                String ordr = getSharedPreferences("stickers", 0).getString("order", "");
                if (ordr.length() > 0) {
                    order.addAll(Arrays.asList(ordr.split(",")));
                }
                order.add(this.packId + "");
                getSharedPreferences("stickers", 0).edit().putString("order", TextUtils.join(",", order)).commit();
            }
        }
        if (this.destPath == null) {
            file = new File(getFilesDir(), this.packId + ".zip");
        } else {
            file = new File(this.destPath);
        }
        try {
            if (Arrays.asList(getAssets().list("stickers")).contains(this.packId + ".zip")) {
                in = getAssets().open("stickers/" + this.packId + ".zip");
                total = 0;
            } else {
                URLConnection conn = new URL(this.url).openConnection();
                conn.connect();
                in = conn.getInputStream();
                total = conn.getContentLength();
            }
            file.createNewFile();
            FileOutputStream out = new FileOutputStream(file);
            byte[] buf = new byte[10240];
            int loaded = 0;
            int prevUpdate = 0;
            while (true) {
                int read = in.read(buf);
                if (read <= 0) {
                    break;
                }
                out.write(buf, 0, read);
                loaded += read;
                if (loaded - prevUpdate > 100000) {
                    updateProgress(loaded, total);
                    prevUpdate = loaded;
                }
            }
            in.close();
            out.close();
            updateProgress(10, 10);
            if (this.packId > 0) {
                File dir = new File(getFilesDir(), "stickers/" + this.packId);
                ZipFile zip = new ZipFile(file);
                Enumeration<? extends ZipEntry> entries = zip.entries();
                dir.mkdirs();
                while (entries.hasMoreElements()) {
                    ZipEntry ze = entries.nextElement();
                    File f = new File(dir, ze.getName());
                    InputStream in2 = zip.getInputStream(ze);
                    FileOutputStream out2 = new FileOutputStream(f);
                    int read2;
                    while ((read2 = in2.read(buf)) > 0) {
                        out2.write(buf, 0, read2);
                    }
                    in2.close();
                    out2.close();
                }
                zip.close();
                file.delete();
                generateSizesFile(dir);
                showDone();
                this.packId = 0;
            } else {
                generateSizesFile(new File(file.getParent()));
            }
            Thread.sleep(200L);
            Stickers.broadcastUpdate();
        } catch (Exception x) {
            Log.w("vk", x);
            file.delete();
            if (this.packId > 0) {
                Stickers.deleteDownloadedPack(this.packId);
            }
            showFailed();
            this.packId = 0;
            Stickers.broadcastUpdate();
        }
    }

    public static void generateSizesFile(File dir) {
        try {
            String[] files = dir.list(new FilenameFilter() { // from class: com.vkontakte.android.StickerDownloaderService.1
                Pattern ptn = Pattern.compile("\\d+_256b\\.png");

                @Override // java.io.FilenameFilter
                public boolean accept(File dir2, String filename) {
                    return this.ptn.matcher(filename).find();
                }
            });
            Arrays.sort(files);
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            File sizes = new File(dir, "sizes");
            if (sizes.exists()) {
                sizes.delete();
            }
            sizes.createNewFile();
            DataOutputStream os = new DataOutputStream(new FileOutputStream(sizes));
            os.writeInt(1);
            os.writeInt(files.length);
            for (String f : files) {
                BitmapFactory.decodeFile(new File(dir, f).getAbsolutePath(), opts);
                os.writeInt(Integer.parseInt(f.split("_")[0]));
                os.writeInt(opts.outWidth);
                os.writeInt(opts.outHeight);
            }
            os.close();
        } catch (Exception x) {
            Log.w("vk", x);
        }
    }
}
