package com.vkontakte.android.data;

import android.text.TextUtils;
import android.util.Log;
import com.google.android.gms.ads.identifier.AdvertisingIdClient;
import com.google.android.gms.common.GooglePlayServicesNotAvailableException;
import com.google.android.gms.common.GooglePlayServicesRepairableException;
import com.vkontakte.android.Global;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIController;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.background.WorkerThread;
import com.vkontakte.android.photopicker.view.swipeselection.CancellableRunnable;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class Analytics {
    private static CancellableRunnable postedRunner;
    private static HashSet<JSONObject> events = new HashSet<>();
    private static ConcurrentHashMap<String, JSONObject> collapsedEvents = new ConcurrentHashMap<>();
    private static ConcurrentHashMap<String, HashSet<String>> unique = new ConcurrentHashMap<>();
    private static Vector<String> logWriteQueue = new Vector<>();
    private static Semaphore queueAccess = new Semaphore(1, true);
    private static String googleDeviceID = "-1";
    private static boolean googleDeviceIdLimited = false;
    public static HashSet<String> viewedAds = new HashSet<>();
    private static WorkerThread thread = new WorkerThread("Analytics background");

    static {
        thread.start();
        thread.postRunnable(new Runnable() { // from class: com.vkontakte.android.data.Analytics.1
            @Override // java.lang.Runnable
            public void run() {
                try {
                    File file = new File(VKApplication.context.getFilesDir(), "analytics.log");
                    if (file.exists()) {
                        BufferedReader reader = new BufferedReader(new FileReader(file));
                        while (true) {
                            String line = reader.readLine();
                            if (line == null || line.length() <= 0) {
                                break;
                            }
                            String[] x = line.split(",", 2);
                            if (x.length < 2) {
                                break;
                            }
                            long time = Long.parseLong(x[0]);
                            if (((long) TimeUtils.getCurrentTime()) - time < 86400) {
                                Analytics.events.add(new JSONObject(x[1]));
                            }
                        }
                        reader.close();
                    }
                    File file2 = new File(VKApplication.context.getFilesDir(), "analytics_collapsed.log");
                    if (file2.exists()) {
                        BufferedReader reader2 = new BufferedReader(new FileReader(file2));
                        while (true) {
                            String line2 = reader2.readLine();
                            if (line2 == null || line2.length() <= 0) {
                                break;
                            }
                            String[] x2 = line2.split(",", 2);
                            if (x2.length < 2) {
                                break;
                            }
                            long time2 = Long.parseLong(x2[0]);
                            if (System.currentTimeMillis() - time2 < 86400000) {
                                JSONObject obj = new JSONObject(x2[1]);
                                Analytics.collapsedEvents.put(obj.getString("e"), obj);
                            }
                        }
                        reader2.close();
                    }
                } catch (Exception x3) {
                    Log.w("vk", x3);
                }
            }
        }, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void trackEvent(JSONObject e) {
        boolean needWrite = false;
        try {
            queueAccess.acquire();
        } catch (Exception e2) {
        }
        if (events.add(e)) {
            logWriteQueue.add(TimeUtils.getCurrentTime() + "," + e);
            needWrite = true;
        }
        queueAccess.release();
        if (needWrite) {
            flushFile();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void flushFile() {
        if (postedRunner == null) {
            postedRunner = new StatsBackgroundRunner();
            thread.postRunnable(postedRunner.toRunnable(), 10000);
        }
    }

    public static EventBuilder track(String ev) {
        return new EventBuilder(ev);
    }

    public static void trackExternal(final String url) {
        APIController.runInBg(new Runnable() { // from class: com.vkontakte.android.data.Analytics.2
            private int failCount = 0;

            @Override // java.lang.Runnable
            public void run() {
                if (APIController.API_DEBUG) {
                    Log.v("vk", "Sending external request: " + url);
                }
                byte[] res = Global.getURL(url);
                if (APIController.API_DEBUG) {
                    Log.v("vk", "Request done, got " + (res != null ? res.length : -1) + " bytes");
                }
                if (res == null && this.failCount < 10) {
                    this.failCount++;
                    APIController.runInBgDelayed(this, 60000);
                }
            }
        });
    }

    public static void getEvents(ArrayList<JSONObject> out) {
        try {
            for (JSONObject e : events) {
                out.add(new JSONObject(e.toString()));
            }
            for (String k : collapsedEvents.keySet()) {
                out.add(new JSONObject(collapsedEvents.get(k).toString()));
            }
        } catch (JSONException e2) {
        }
    }

    public static void clear() {
        events.clear();
        collapsedEvents.clear();
        unique.clear();
        try {
            new File(VKApplication.context.getFilesDir(), "analytics.log").delete();
            new File(VKApplication.context.getFilesDir(), "analytics_collapsed.log").delete();
        } catch (Exception e) {
        }
        if (postedRunner != null) {
            postedRunner.cancel();
            postedRunner = null;
        }
    }

    public static void updateDeviceID(final Runnable onDone) {
        new Thread(new Runnable() { // from class: com.vkontakte.android.data.Analytics.3
            @Override // java.lang.Runnable
            public void run() {
                try {
                    AdvertisingIdClient.Info info = AdvertisingIdClient.getAdvertisingIdInfo(VKApplication.context);
                    String unused = Analytics.googleDeviceID = info.getId();
                    boolean unused2 = Analytics.googleDeviceIdLimited = info.isLimitAdTrackingEnabled();
                } catch (GooglePlayServicesNotAvailableException e) {
                    String unused3 = Analytics.googleDeviceID = "-2";
                } catch (GooglePlayServicesRepairableException e2) {
                    String unused4 = Analytics.googleDeviceID = "-1";
                } catch (IOException e3) {
                    String unused5 = Analytics.googleDeviceID = "-1";
                }
                if (onDone != null) {
                    onDone.run();
                }
            }
        }).start();
    }

    public static String getDeviceID() {
        return googleDeviceID;
    }

    public static boolean isLimitAdTrackingEnabled() {
        return googleDeviceIdLimited;
    }

    private static class StatsBackgroundRunner extends CancellableRunnable {
        private StatsBackgroundRunner() {
        }

        @Override // com.vkontakte.android.photopicker.view.swipeselection.CancellableRunnable
        public void run() {
            try {
                File file = new File(VKApplication.context.getFilesDir(), "analytics.log");
                if (!file.exists()) {
                    file.createNewFile();
                }
                FileOutputStream os = new FileOutputStream(file, true);
                Analytics.queueAccess.acquire();
                String data = TextUtils.join("\n", Analytics.logWriteQueue) + "\n";
                Analytics.logWriteQueue.clear();
                Analytics.queueAccess.release();
                os.write(data.getBytes());
                os.close();
            } catch (Exception x) {
                Log.w("vk", x);
            }
            try {
                File file2 = new File(VKApplication.context.getFilesDir(), "analytics_collapsed.log");
                if (!file2.exists()) {
                    file2.createNewFile();
                }
                FileOutputStream os2 = new FileOutputStream(file2);
                ArrayList<String> list = new ArrayList<>();
                for (String k : Analytics.collapsedEvents.keySet()) {
                    list.add(TimeUtils.getCurrentTime() + "," + Analytics.collapsedEvents.get(k));
                }
                String data2 = TextUtils.join("\n", list) + "\n";
                os2.write(data2.getBytes());
                os2.close();
            } catch (Exception x2) {
                Log.w("vk", x2);
            }
            CancellableRunnable unused = Analytics.postedRunner = null;
        }
    }

    public static class EventBuilder {
        boolean collapsed;
        String event;
        JSONObject params;
        boolean unique;

        private EventBuilder(String event) {
            this.event = event;
            this.params = new JSONObject();
            try {
                this.params.put("e", event);
            } catch (Exception e) {
            }
        }

        /* JADX WARN: Removed duplicated region for block: B:19:0x00b1 A[Catch: Exception -> 0x00b9, TRY_LEAVE, TryCatch #0 {Exception -> 0x00b9, blocks: (B:5:0x0006, B:7:0x0012, B:8:0x001d, B:10:0x002f, B:11:0x0037, B:13:0x003b, B:15:0x005e, B:16:0x0083, B:19:0x00b1), top: B:28:0x0006 }] */
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public com.vkontakte.android.data.Analytics.EventBuilder addParam(java.lang.String r5, java.lang.Object r6) {
            /*
                r4 = this;
                boolean r1 = r4.collapsed
                if (r1 == 0) goto Lbb
                if (r6 == 0) goto Lb0
                java.util.concurrent.ConcurrentHashMap r1 = com.vkontakte.android.data.Analytics.access$100()     // Catch: java.lang.Exception -> Lb9
                java.lang.String r2 = r4.event     // Catch: java.lang.Exception -> Lb9
                boolean r1 = r1.containsKey(r2)     // Catch: java.lang.Exception -> Lb9
                if (r1 != 0) goto L1d
                java.util.concurrent.ConcurrentHashMap r1 = com.vkontakte.android.data.Analytics.access$100()     // Catch: java.lang.Exception -> Lb9
                java.lang.String r2 = r4.event     // Catch: java.lang.Exception -> Lb9
                org.json.JSONObject r3 = r4.params     // Catch: java.lang.Exception -> Lb9
                r1.put(r2, r3)     // Catch: java.lang.Exception -> Lb9
            L1d:
                java.util.concurrent.ConcurrentHashMap r1 = com.vkontakte.android.data.Analytics.access$100()     // Catch: java.lang.Exception -> Lb9
                java.lang.String r2 = r4.event     // Catch: java.lang.Exception -> Lb9
                java.lang.Object r0 = r1.get(r2)     // Catch: java.lang.Exception -> Lb9
                org.json.JSONObject r0 = (org.json.JSONObject) r0     // Catch: java.lang.Exception -> Lb9
                boolean r1 = r0.has(r5)     // Catch: java.lang.Exception -> Lb9
                if (r1 != 0) goto L37
                org.json.JSONArray r1 = new org.json.JSONArray     // Catch: java.lang.Exception -> Lb9
                r1.<init>()     // Catch: java.lang.Exception -> Lb9
                r0.put(r5, r1)     // Catch: java.lang.Exception -> Lb9
            L37:
                boolean r1 = r4.unique     // Catch: java.lang.Exception -> Lb9
                if (r1 == 0) goto Lb1
                java.util.concurrent.ConcurrentHashMap r1 = com.vkontakte.android.data.Analytics.access$900()     // Catch: java.lang.Exception -> Lb9
                java.lang.StringBuilder r2 = new java.lang.StringBuilder     // Catch: java.lang.Exception -> Lb9
                r2.<init>()     // Catch: java.lang.Exception -> Lb9
                java.lang.String r3 = r4.event     // Catch: java.lang.Exception -> Lb9
                java.lang.StringBuilder r2 = r2.append(r3)     // Catch: java.lang.Exception -> Lb9
                java.lang.String r3 = "/"
                java.lang.StringBuilder r2 = r2.append(r3)     // Catch: java.lang.Exception -> Lb9
                java.lang.StringBuilder r2 = r2.append(r5)     // Catch: java.lang.Exception -> Lb9
                java.lang.String r2 = r2.toString()     // Catch: java.lang.Exception -> Lb9
                boolean r1 = r1.containsKey(r2)     // Catch: java.lang.Exception -> Lb9
                if (r1 != 0) goto L83
                java.util.concurrent.ConcurrentHashMap r1 = com.vkontakte.android.data.Analytics.access$900()     // Catch: java.lang.Exception -> Lb9
                java.lang.StringBuilder r2 = new java.lang.StringBuilder     // Catch: java.lang.Exception -> Lb9
                r2.<init>()     // Catch: java.lang.Exception -> Lb9
                java.lang.String r3 = r4.event     // Catch: java.lang.Exception -> Lb9
                java.lang.StringBuilder r2 = r2.append(r3)     // Catch: java.lang.Exception -> Lb9
                java.lang.String r3 = "/"
                java.lang.StringBuilder r2 = r2.append(r3)     // Catch: java.lang.Exception -> Lb9
                java.lang.StringBuilder r2 = r2.append(r5)     // Catch: java.lang.Exception -> Lb9
                java.lang.String r2 = r2.toString()     // Catch: java.lang.Exception -> Lb9
                java.util.HashSet r3 = new java.util.HashSet     // Catch: java.lang.Exception -> Lb9
                r3.<init>()     // Catch: java.lang.Exception -> Lb9
                r1.put(r2, r3)     // Catch: java.lang.Exception -> Lb9
            L83:
                java.util.concurrent.ConcurrentHashMap r1 = com.vkontakte.android.data.Analytics.access$900()     // Catch: java.lang.Exception -> Lb9
                java.lang.StringBuilder r2 = new java.lang.StringBuilder     // Catch: java.lang.Exception -> Lb9
                r2.<init>()     // Catch: java.lang.Exception -> Lb9
                java.lang.String r3 = r4.event     // Catch: java.lang.Exception -> Lb9
                java.lang.StringBuilder r2 = r2.append(r3)     // Catch: java.lang.Exception -> Lb9
                java.lang.String r3 = "/"
                java.lang.StringBuilder r2 = r2.append(r3)     // Catch: java.lang.Exception -> Lb9
                java.lang.StringBuilder r2 = r2.append(r5)     // Catch: java.lang.Exception -> Lb9
                java.lang.String r2 = r2.toString()     // Catch: java.lang.Exception -> Lb9
                java.lang.Object r1 = r1.get(r2)     // Catch: java.lang.Exception -> Lb9
                java.util.HashSet r1 = (java.util.HashSet) r1     // Catch: java.lang.Exception -> Lb9
                java.lang.String r2 = r6.toString()     // Catch: java.lang.Exception -> Lb9
                boolean r1 = r1.add(r2)     // Catch: java.lang.Exception -> Lb9
                if (r1 != 0) goto Lb1
            Lb0:
                return r4
            Lb1:
                org.json.JSONArray r1 = r0.getJSONArray(r5)     // Catch: java.lang.Exception -> Lb9
                r1.put(r6)     // Catch: java.lang.Exception -> Lb9
                goto Lb0
            Lb9:
                r1 = move-exception
                goto Lb0
            Lbb:
                if (r6 == 0) goto Lb0
                org.json.JSONObject r1 = r4.params     // Catch: java.lang.Exception -> Lc3
                r1.put(r5, r6)     // Catch: java.lang.Exception -> Lc3
                goto Lb0
            Lc3:
                r1 = move-exception
                goto Lb0
            */
            throw new UnsupportedOperationException("Method not decompiled: com.vkontakte.android.data.Analytics.EventBuilder.addParam(java.lang.String, java.lang.Object):com.vkontakte.android.data.Analytics$EventBuilder");
        }

        public EventBuilder collapse() {
            this.collapsed = true;
            return this;
        }

        public EventBuilder unique() {
            this.unique = true;
            return this;
        }

        public EventBuilder commit() {
            if (this.collapsed) {
                Analytics.flushFile();
            } else {
                Analytics.trackEvent(this.params);
            }
            return this;
        }

        public EventBuilder sendNow() {
            if (this.event.contains("/")) {
                try {
                    String[] ev = this.event.split("/", 2);
                    String type = ev[0];
                    String event = ev[1];
                    if ("ads".equals(type)) {
                        this.params.remove("e");
                        this.params.put("event_type", event);
                        new APIRequest("adsint.registerAdEvents").param("events", "[" + this.params + "]").persist(null, null).setBackground(true).exec();
                    }
                } catch (Exception e) {
                }
            } else {
                new APIRequest("stats.trackEvents").param("events", "[" + this.params + "]").exec();
            }
            return this;
        }
    }
}
