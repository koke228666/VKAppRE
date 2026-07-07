package com.vkontakte.android;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.provider.Settings;
import android.text.Html;
import android.text.Spanned;
import com.facebook.AppEventsConstants;
import com.google.android.gms.drive.DriveFile;
import com.google.android.gms.gcm.GoogleCloudMessaging;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.data.Games;
import com.vkontakte.android.data.Messages;
import com.vkontakte.android.data.Stickers;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import com.vkontakte.android.fragments.GiftSendFragment;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Set;
import org.json.JSONArray;

/* JADX INFO: loaded from: classes.dex */
public class GCMBroadcastReceiver extends BroadcastReceiver {
    public static final int ID_FRIEND_FOUND_NOTIFICATION = 503;
    public static final int ID_FRIEND_NOTIFICATION = 501;
    public static final int ID_GAME_INSTALL_NOTIFICATION = 505;
    public static final int ID_GAME_NOTIFICATION = 504;
    public static final int ID_GIFT_NOTIFICATION = 506;
    public static final int ID_LIKE_NOTIFICATION = 507;
    public static final int ID_OPEN_URL_NOTIFICATION_FIRST = 520;
    public static final int ID_REPLY_NOTIFICATION = 502;
    public static final int ID_SHOW_MESSAGE_NOTIFICATION_FIRST = 580;
    public static final int ID_VALIDATE_ACTION_NOTIFICATION_FIRST = 560;
    public static final int ID_VALIDATE_DEVICE_NOTIFICATION_FIRST = 540;
    private static int openUrlNotificationLast = 0;
    private static int validateDeviceNotificationLast = 0;
    private static int validateActionNotificationLast = 0;
    private static int showMessageNotificationLast = 0;

    static /* synthetic */ int access$008() {
        int i = openUrlNotificationLast;
        openUrlNotificationLast = i + 1;
        return i;
    }

    static /* synthetic */ int access$108() {
        int i = validateDeviceNotificationLast;
        validateDeviceNotificationLast = i + 1;
        return i;
    }

    static /* synthetic */ int access$208() {
        int i = validateActionNotificationLast;
        validateActionNotificationLast = i + 1;
        return i;
    }

    static /* synthetic */ int access$308() {
        int i = showMessageNotificationLast;
        showMessageNotificationLast = i + 1;
        return i;
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(final Context context, final Intent _intent) {
        setResultCode(-1);
        new Thread(new Runnable() { // from class: com.vkontakte.android.GCMBroadcastReceiver.1
            @Override // java.lang.Runnable
            public void run() {
                String text;
                Notification ntf;
                Notification ntf2;
                Notification ntf3;
                Notification ntf4;
                Notification ntf5;
                try {
                    GoogleCloudMessaging gcm = GoogleCloudMessaging.getInstance(context);
                    gcm.getMessageType(_intent);
                    final Bundle extras = _intent.getExtras();
                    SharedPreferences sprefs = VKApplication.context.getSharedPreferences(null, 0);
                    Global.secret = sprefs.getString("secret", null);
                    Global.accessToken = sprefs.getString("sid", null);
                    Global.uid = sprefs.getInt(GiftCategoryFragment.Extra.User, 0);
                    String l = "";
                    if (Global.uid == 1708231 || Global.uid == 25719408 || Global.uid == 178409700 || Global.uid == 4899732) {
                        Log.i("vk", "!!!onmessage!!!");
                        Set<String> keys = extras.keySet();
                        for (String k : keys) {
                            Log.i("vk", k + " = " + extras.getString(k));
                            l = l + k + "=" + extras.getString(k) + ";";
                        }
                        Log.i("vk", "===============");
                    }
                    int pcount = sprefs.getInt("push_counter", 0);
                    sprefs.edit().putInt("push_counter", pcount + 1).commit();
                    final SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
                    final String ckey = extras.getString("collapse_key");
                    if ("update_stickers".equals(ckey)) {
                        Stickers.updateInfo(null);
                        return;
                    }
                    if ("sdk_open".equals(ckey)) {
                        String iconUrl = extras.getString("app_icon");
                        String pkg = extras.getString("platform_id");
                        String id = extras.getString("app_id");
                        String appName = extras.getString("app_name");
                        Bitmap icon = ImageCache.get(iconUrl);
                        Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://app/?pkg=" + pkg + "&id=" + id));
                        intent.setPackage(BuildConfig.APPLICATION_ID);
                        PendingIntent contentIntent = PendingIntent.getActivity(context, 0, intent, DriveFile.MODE_READ_ONLY);
                        Notification ntf6 = new Notification.Builder(context).setSmallIcon(R.drawable.ic_stat_notify_purchase).setContentTitle(appName).setContentText(context.getResources().getString(R.string.game_install_notify)).setTicker(context.getResources().getString(R.string.game_install_notify_ticker, appName)).setLargeIcon(icon).setContentIntent(contentIntent).getNotification();
                        NotificationManager mgr = (NotificationManager) context.getSystemService("notification");
                        ntf6.flags |= 16;
                        ntf6.defaults |= 2;
                        if (Build.VERSION.SDK_INT >= 21) {
                            ntf6.color = context.getResources().getColor(R.color.brand_primary);
                        }
                        mgr.notify(GCMBroadcastReceiver.ID_GAME_INSTALL_NOTIFICATION, ntf6);
                        return;
                    }
                    if ("open_url".equals(ckey)) {
                        String text2 = extras.getString("text");
                        boolean tryInternal = AppEventsConstants.EVENT_PARAM_VALUE_YES.equals(extras.getString("try_internal"));
                        Intent intent2 = new Intent("android.intent.action.VIEW", Uri.parse(tryInternal ? "vklink://internal/?" + extras.getString("url") : extras.getString("url")));
                        if (tryInternal) {
                            intent2.setPackage(BuildConfig.APPLICATION_ID);
                        }
                        PendingIntent contentIntent2 = PendingIntent.getActivity(context, GCMBroadcastReceiver.openUrlNotificationLast, intent2, 134217728);
                        Notification ntf7 = new Notification.Builder(context).setSmallIcon(R.drawable.ic_stat_notify_logo).setContentTitle(extras.containsKey("title") ? extras.getString("title") : context.getString(R.string.app_name)).setContentText(text2).setTicker(text2).setContentIntent(contentIntent2).setAutoCancel(true).setDefaults(2).getNotification();
                        if (Build.VERSION.SDK_INT >= 21) {
                            ntf7.color = context.getResources().getColor(R.color.brand_primary);
                        }
                        NotificationManager mgr2 = (NotificationManager) context.getSystemService("notification");
                        mgr2.notify(GCMBroadcastReceiver.openUrlNotificationLast + GCMBroadcastReceiver.ID_OPEN_URL_NOTIFICATION_FIRST, ntf7);
                        GCMBroadcastReceiver.access$008();
                        GCMBroadcastReceiver.openUrlNotificationLast %= 20;
                    }
                    if ("validate_device".equals(ckey)) {
                        String text3 = extras.getString("text");
                        Intent intent3 = new Intent("android.intent.action.VIEW", Uri.parse("vklink://internal/?" + extras.getString("url")));
                        intent3.setPackage(BuildConfig.APPLICATION_ID);
                        intent3.putExtra("device_token", extras.getString("device_token"));
                        PendingIntent contentIntent3 = PendingIntent.getActivity(context, GCMBroadcastReceiver.validateDeviceNotificationLast, intent3, 134217728);
                        Notification.Builder bldr = new Notification.Builder(context).setSmallIcon(R.drawable.ic_stat_notify_logo).setContentTitle(context.getString(R.string.app_name)).setContentText(text3).setTicker(text3).setContentIntent(contentIntent3).setAutoCancel(true).setDefaults(2);
                        if (Build.VERSION.SDK_INT >= 16) {
                            ntf5 = new Notification.BigTextStyle(bldr.setPriority(2)).bigText(text3).build();
                        } else {
                            ntf5 = bldr.getNotification();
                        }
                        if (Build.VERSION.SDK_INT >= 21) {
                            ntf5.color = context.getResources().getColor(R.color.brand_primary);
                        }
                        NotificationManager mgr3 = (NotificationManager) context.getSystemService("notification");
                        mgr3.notify(GCMBroadcastReceiver.validateDeviceNotificationLast + GCMBroadcastReceiver.ID_VALIDATE_DEVICE_NOTIFICATION_FIRST, ntf5);
                        GCMBroadcastReceiver.access$108();
                        GCMBroadcastReceiver.validateDeviceNotificationLast %= 20;
                    }
                    if ("validate_action".equals(ckey)) {
                        String text4 = extras.getString("text");
                        String longText = extras.getString("confirm");
                        if (longText == null) {
                            longText = text4;
                        }
                        String hash = extras.getString("confirm_hash");
                        Intent intent4 = new Intent(VKApplication.context, (Class<?>) ConfirmActionBroadcastReceiver.class);
                        intent4.putExtra("confirm_text", longText);
                        intent4.putExtra("hash", hash);
                        intent4.putExtra("notification_id", GCMBroadcastReceiver.validateActionNotificationLast + GCMBroadcastReceiver.ID_VALIDATE_ACTION_NOTIFICATION_FIRST);
                        intent4.putExtra("ncode", context.getSharedPreferences(null, 0).getInt("ncode", 0));
                        intent4.setAction(ConfirmActionBroadcastReceiver.ACTION_OPEN_BOX);
                        PendingIntent contentIntent4 = PendingIntent.getBroadcast(context, GCMBroadcastReceiver.validateActionNotificationLast, intent4, 134217728);
                        Notification.Builder bldr2 = new Notification.Builder(context).setSmallIcon(R.drawable.ic_stat_notify_logo).setContentTitle(context.getString(R.string.confirm_action_title)).setContentText(text4).setTicker(text4).setContentIntent(contentIntent4).setAutoCancel(true).setDefaults(2);
                        if (Build.VERSION.SDK_INT >= 16) {
                            Intent confirmIntent = new Intent(VKApplication.context, (Class<?>) ConfirmActionBroadcastReceiver.class);
                            confirmIntent.putExtra("hash", hash);
                            confirmIntent.putExtra("notification_id", GCMBroadcastReceiver.validateActionNotificationLast + GCMBroadcastReceiver.ID_VALIDATE_ACTION_NOTIFICATION_FIRST);
                            confirmIntent.putExtra("ncode", context.getSharedPreferences(null, 0).getInt("ncode", 0));
                            confirmIntent.setAction(ConfirmActionBroadcastReceiver.ACTION_CONFIRM);
                            Intent declineIntent = new Intent(VKApplication.context, (Class<?>) ConfirmActionBroadcastReceiver.class);
                            declineIntent.putExtra("hash", hash);
                            declineIntent.putExtra("notification_id", GCMBroadcastReceiver.validateActionNotificationLast + GCMBroadcastReceiver.ID_VALIDATE_ACTION_NOTIFICATION_FIRST);
                            confirmIntent.putExtra("ncode", context.getSharedPreferences(null, 0).getInt("ncode", 0));
                            declineIntent.setAction(ConfirmActionBroadcastReceiver.ACTION_DECLINE);
                            bldr2.addAction(R.drawable.ic_ab_done, context.getString(R.string.signup_confirm), PendingIntent.getBroadcast(context, GCMBroadcastReceiver.validateActionNotificationLast, confirmIntent, 134217728));
                            bldr2.addAction(R.drawable.ic_ab_cancel, context.getString(R.string.cancel), PendingIntent.getBroadcast(context, GCMBroadcastReceiver.validateActionNotificationLast, declineIntent, 134217728));
                            bldr2.setPriority(2);
                        }
                        if (Build.VERSION.SDK_INT >= 16) {
                            ntf4 = new Notification.BigTextStyle(bldr2).bigText(text4).build();
                        } else {
                            ntf4 = bldr2.getNotification();
                        }
                        if (Build.VERSION.SDK_INT >= 21) {
                            ntf4.color = context.getResources().getColor(R.color.brand_primary);
                        }
                        NotificationManager mgr4 = (NotificationManager) context.getSystemService("notification");
                        mgr4.notify(GCMBroadcastReceiver.validateActionNotificationLast + GCMBroadcastReceiver.ID_VALIDATE_ACTION_NOTIFICATION_FIRST, ntf4);
                        GCMBroadcastReceiver.access$208();
                        GCMBroadcastReceiver.validateActionNotificationLast %= 20;
                    }
                    if ("show_message".equals(ckey)) {
                        String text5 = extras.getString("text");
                        String longText2 = extras.getString(LongPollService.EXTRA_MESSAGE);
                        if (longText2 == null) {
                            longText2 = text5;
                        }
                        Intent intent5 = new Intent(VKApplication.context, (Class<?>) ConfirmActionBroadcastReceiver.class);
                        intent5.putExtra("text", longText2);
                        if (extras.containsKey("button")) {
                            intent5.putExtra("button", extras.getString("button"));
                        }
                        intent5.putExtra("title", extras.containsKey("title") ? extras.getString("title") : context.getString(R.string.app_name));
                        intent5.putExtra("ncode", context.getSharedPreferences(null, 0).getInt("ncode", 0));
                        intent5.setAction(ConfirmActionBroadcastReceiver.ACTION_OPEN_NOTIFICATION);
                        PendingIntent contentIntent5 = PendingIntent.getBroadcast(context, GCMBroadcastReceiver.validateActionNotificationLast, intent5, 134217728);
                        Notification.Builder bldr3 = new Notification.Builder(context).setSmallIcon(R.drawable.ic_stat_notify_logo).setContentTitle(extras.containsKey("title") ? extras.getString("title") : context.getString(R.string.app_name)).setContentText(text5).setTicker(text5).setContentIntent(contentIntent5).setAutoCancel(true).setDefaults(2);
                        if (Build.VERSION.SDK_INT >= 16) {
                            ntf3 = new Notification.BigTextStyle(bldr3).bigText(Html.fromHtml(longText2)).build();
                        } else {
                            ntf3 = bldr3.getNotification();
                        }
                        if (Build.VERSION.SDK_INT >= 21) {
                            ntf3.color = context.getResources().getColor(R.color.brand_primary);
                        }
                        NotificationManager mgr5 = (NotificationManager) context.getSystemService("notification");
                        mgr5.notify(GCMBroadcastReceiver.showMessageNotificationLast + GCMBroadcastReceiver.ID_SHOW_MESSAGE_NOTIFICATION_FIRST, ntf3);
                        GCMBroadcastReceiver.access$308();
                        GCMBroadcastReceiver.showMessageNotificationLast %= 20;
                    }
                    if (!prefs.getBoolean("notifications", true)) {
                        Log.d("vk", "all notifications disabled");
                        return;
                    }
                    if (prefs.getLong("dnd_end", 0L) > System.currentTimeMillis()) {
                        Log.d("vk", "global dnd is active");
                        return;
                    }
                    if ("request".equals(ckey) || "invite".equals(ckey)) {
                        if (!prefs.getBoolean("notificationsGames", true)) {
                            Log.d("vk", "games notifications disabled");
                            return;
                        }
                        int uid = Integer.parseInt(extras.getString("from_id"));
                        ArrayList<UserProfile> users = Friends.getUsersBlocking(Arrays.asList(Integer.valueOf(uid)));
                        if (users.size() != 0) {
                            UserProfile user = users.get(0);
                            String fullName = extras.containsKey("from_name") ? extras.getString("from_name") : user.fullName;
                            Intent intent6 = new Intent(context, (Class<?>) LinkRedirActivity.class);
                            intent6.setAction("fdsafdsafdsafdasfdsafasfdfdsaf");
                            intent6.setData(Uri.parse("vkontakte://openvk.xyz/apps?from_notification=1"));
                            intent6.addFlags(DriveFile.MODE_READ_ONLY);
                            if ("request".equals(ckey)) {
                                if (extras.containsKey("text") && extras.getString("text").trim().length() > 0) {
                                    text = extras.getString("text");
                                } else {
                                    text = context.getResources().getString(user.f ? R.string.games_notify_request_f : R.string.games_notify_request_m, extras.getString("app_name"));
                                }
                            } else {
                                text = context.getResources().getString(R.string.games_notify_invite, extras.getString("app_name"));
                            }
                            Bitmap photo = ImageCache.get(user.photo);
                            Notification.Builder ticker = new Notification.Builder(context).setContentTitle(fullName).setContentText(text).setContentIntent(PendingIntent.getActivity(context, 0, intent6, DriveFile.MODE_READ_ONLY)).setTicker(fullName + " " + text);
                            if (photo == null) {
                                photo = Global.getResBitmap(context.getResources(), R.drawable.user_placeholder);
                            }
                            Notification.Builder bldr4 = ticker.setLargeIcon(Bitmap.createScaledBitmap(photo, Global.scale(64.0f), Global.scale(64.0f), true)).setSmallIcon(R.drawable.ic_stat_notify_game);
                            if (Build.VERSION.SDK_INT >= 16) {
                                ntf = new Notification.BigTextStyle(bldr4).setBigContentTitle(user.fullName).bigText(text).build();
                            } else {
                                ntf = bldr4.getNotification();
                            }
                            String ext = prefs.getBoolean("notifyAdvancedGames", false) ? "Games" : "";
                            ntf.flags |= 16;
                            if (prefs.getString("notifyRingtone" + ext, Settings.System.DEFAULT_NOTIFICATION_URI.toString()).length() > 0) {
                                ntf.sound = Uri.parse(prefs.getString("notifyRingtone" + ext, Settings.System.DEFAULT_NOTIFICATION_URI.toString()));
                            }
                            if (prefs.getBoolean("notifyVibrate" + ext, true)) {
                                ntf.defaults |= 2;
                            }
                            if (prefs.getBoolean("notifyLED" + ext, true)) {
                                ntf.defaults |= 4;
                                ntf.flags |= 1;
                            }
                            if (Build.VERSION.SDK_INT >= 21 && prefs.getBoolean("notifyHeadsUp" + ext, true)) {
                                ntf.priority = 2;
                            }
                            NotificationManager srv = (NotificationManager) context.getSystemService("notification");
                            if (Build.VERSION.SDK_INT >= 21) {
                                ntf.color = context.getResources().getColor(R.color.brand_primary);
                                ntf.category = "social";
                            }
                            srv.notify(GCMBroadcastReceiver.ID_GAME_NOTIFICATION, ntf);
                            LongPollService.updateCounters();
                            context.sendBroadcast(new Intent(Games.ACTION_RELOAD_REQUESTS), "com.vkontakte.android.permission.ACCESS_DATA");
                            return;
                        }
                        return;
                    }
                    if (GiftSendFragment.Extra.Gift.equals(ckey)) {
                        if (!prefs.getBoolean("notificationsPrivateMessages", true)) {
                            Log.d("vk", "messages notifications disabled");
                            return;
                        }
                        int uid2 = Integer.parseInt(extras.getString("from_id"));
                        ArrayList<UserProfile> users2 = Friends.getUsersBlocking(Arrays.asList(Integer.valueOf(uid2)));
                        if (users2.size() != 0) {
                            UserProfile user2 = users2.get(0);
                            Intent intent7 = new Intent(context, (Class<?>) LinkRedirActivity.class);
                            intent7.setAction("gfhdjsklhdfjsk");
                            intent7.setData(Uri.parse("vkontakte://openvk.xyz/feed?section=notifications"));
                            intent7.addFlags(DriveFile.MODE_READ_ONLY);
                            String text6 = context.getResources().getString(user2.f ? R.string.new_gift_notification_f : R.string.new_gift_notification_m);
                            Bitmap photo2 = ImageCache.get(user2.photo);
                            Notification.Builder ticker2 = new Notification.Builder(context).setContentTitle(user2.fullName).setContentText(text6).setContentIntent(PendingIntent.getActivity(context, 0, intent7, DriveFile.MODE_READ_ONLY)).setTicker(user2.fullName + " " + text6);
                            if (photo2 == null) {
                                photo2 = Global.getResBitmap(context.getResources(), R.drawable.user_placeholder);
                            }
                            Notification.Builder bldr5 = ticker2.setLargeIcon(Bitmap.createScaledBitmap(photo2, Global.scale(64.0f), Global.scale(64.0f), true)).setSmallIcon(R.drawable.ic_stat_notify_birthday);
                            if (Build.VERSION.SDK_INT >= 16) {
                                ntf2 = new Notification.BigTextStyle(bldr5).setBigContentTitle(user2.fullName).bigText(text6).build();
                            } else {
                                ntf2 = bldr5.getNotification();
                            }
                            ntf2.flags |= 16;
                            String ext2 = prefs.getBoolean("notifyAdvancedPrivateMessages", false) ? "PrivateMessages" : "";
                            if (prefs.getString("notifyRingtone", Settings.System.DEFAULT_NOTIFICATION_URI.toString()).length() > 0) {
                                ntf2.sound = Uri.parse(prefs.getString("notifyRingtone" + ext2, Settings.System.DEFAULT_NOTIFICATION_URI.toString()));
                            }
                            if (prefs.getBoolean("notifyVibrate" + ext2, true)) {
                                ntf2.defaults |= 2;
                            }
                            if (prefs.getBoolean("notifyLED" + ext2, true)) {
                                ntf2.defaults |= 4;
                                ntf2.flags |= 1;
                            }
                            if (Build.VERSION.SDK_INT >= 21 && prefs.getBoolean("notifyHeadsUp" + ext2, true)) {
                                ntf2.priority = 2;
                            }
                            NotificationManager srv2 = (NotificationManager) context.getSystemService("notification");
                            if (Build.VERSION.SDK_INT >= 21) {
                                ntf2.color = context.getResources().getColor(R.color.brand_primary);
                                ntf2.category = "social";
                            }
                            srv2.notify(GCMBroadcastReceiver.ID_GIFT_NOTIFICATION, ntf2);
                            return;
                        }
                        return;
                    }
                    if ("friend".equals(ckey)) {
                        if (!prefs.getBoolean("notificationsFriendRequests", true)) {
                            Log.d("vk", "friend notifications disabled");
                            return;
                        }
                        String username = extras.getString("first_name") + " " + extras.getString("last_name");
                        final int cnt = Integer.parseInt(extras.getString("badge"));
                        int uid3 = Integer.parseInt(extras.getString(GiftCategoryFragment.Extra.User));
                        final Intent intent8 = new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://profile/" + uid3));
                        if (Build.VERSION.SDK_INT < 14) {
                            Notification ntf8 = new Notification(R.drawable.ic_stat_notify_request, username + " " + context.getResources().getString(R.string.add_friend_notify), System.currentTimeMillis());
                            ntf8.setLatestEventInfo(context, username, context.getResources().getString(R.string.add_friend_notify), PendingIntent.getActivity(context, 0, intent8, 134217728));
                            ntf8.flags |= 16;
                            NotificationManager srv3 = (NotificationManager) context.getSystemService("notification");
                            srv3.notify(GCMBroadcastReceiver.ID_FRIEND_NOTIFICATION, ntf8);
                        } else {
                            ArrayList<Integer> uids = new ArrayList<>();
                            uids.add(Integer.valueOf(uid3));
                            Friends.getUsers(uids, new Friends.GetUsersCallback() { // from class: com.vkontakte.android.GCMBroadcastReceiver.1.1
                                @Override // com.vkontakte.android.data.Friends.GetUsersCallback
                                public void onUsersLoaded(ArrayList<UserProfile> users3) {
                                    if (users3.size() >= 1) {
                                        UserProfile user3 = users3.get(0);
                                        PendingIntent pIntent = PendingIntent.getActivity(context, 0, intent8, 134217728);
                                        Intent intentAccept = new Intent(NotificationButtonsReceiver.ACTION_ACCEPT_FRIEND);
                                        intentAccept.putExtra(GiftCategoryFragment.Extra.User, user3.uid);
                                        PendingIntent pIntentAccept = PendingIntent.getBroadcast(context, 1, intentAccept, 1342177280);
                                        Intent intentDecline = new Intent(NotificationButtonsReceiver.ACTION_DECLINE_FRIEND);
                                        intentDecline.putExtra(GiftCategoryFragment.Extra.User, user3.uid);
                                        PendingIntent pIntentDecline = PendingIntent.getBroadcast(context, 2, intentDecline, 1342177280);
                                        Bitmap photo3 = ImageCache.get(user3.photo);
                                        Notification.Builder contentIntent6 = new Notification.Builder(context).setContentTitle(user3.fullName).setContentText(context.getResources().getString(R.string.add_friend_notify)).setContentIntent(pIntent);
                                        if (photo3 == null) {
                                            photo3 = Global.getResBitmap(context.getResources(), R.drawable.user_placeholder);
                                        }
                                        Notification.Builder ntfb = contentIntent6.setLargeIcon(Bitmap.createScaledBitmap(photo3, Global.scale(64.0f), Global.scale(64.0f), true)).setSmallIcon(R.drawable.ic_stat_notify_request).setNumber(cnt).setTicker(user3.fullName + " " + context.getResources().getString(R.string.add_friend_notify));
                                        if (Build.VERSION.SDK_INT >= 16) {
                                            ntfb.addAction(R.drawable.ic_ab_done, context.getResources().getString(R.string.friends_add), pIntentAccept).addAction(R.drawable.ic_ab_cancel, context.getResources().getString(R.string.friends_decline), pIntentDecline);
                                        }
                                        Notification ntf9 = ntfb.getNotification();
                                        ntf9.flags |= 16;
                                        String ext3 = prefs.getBoolean("notifyAdvancedFriendRequests", false) ? "FriendRequests" : "";
                                        if (prefs.getString("notifyRingtone", Settings.System.DEFAULT_NOTIFICATION_URI.toString()).length() > 0) {
                                            ntf9.sound = Uri.parse(prefs.getString("notifyRingtone" + ext3, Settings.System.DEFAULT_NOTIFICATION_URI.toString()));
                                        }
                                        if (prefs.getBoolean("notifyVibrate" + ext3, true)) {
                                            ntf9.defaults |= 2;
                                        }
                                        if (prefs.getBoolean("notifyLED" + ext3, true)) {
                                            ntf9.defaults |= 4;
                                            ntf9.flags |= 1;
                                        }
                                        if (Build.VERSION.SDK_INT >= 21) {
                                            ntf9.color = context.getResources().getColor(R.color.brand_primary);
                                            ntf9.category = "social";
                                            if (prefs.getBoolean("notifyHeadsUp" + ext3, false)) {
                                                ntf9.priority = 2;
                                            }
                                        }
                                        NotificationManager srv4 = (NotificationManager) context.getSystemService("notification");
                                        srv4.notify(GCMBroadcastReceiver.ID_FRIEND_NOTIFICATION, ntf9);
                                    }
                                }
                            });
                        }
                    }
                    if ("msg".equals(ckey)) {
                        if (LongPollService.longPollRunning) {
                            Log.i("vk", "LongPoll running, push message discarded");
                            return;
                        }
                        int peer = Integer.parseInt(extras.getString(GiftCategoryFragment.Extra.User));
                        if (!prefs.getBoolean(peer > 2000000000 ? "notificationsChatMessages" : "notificationsPrivateMessages", true)) {
                            Log.d("vk", "message notifications disabled");
                            return;
                        }
                        int num = Integer.parseInt(extras.getString("badge"));
                        int mid = Integer.parseInt(extras.getString(LongPollService.EXTRA_MSG_ID));
                        LongPollService.numNewMessages = num;
                        GCMBroadcastReceiver.updateStateAndShowNotification(mid);
                    }
                    if ("friend_found".equals(ckey)) {
                        if (prefs.getBoolean("notificationsFriendRequests", true)) {
                            Log.d("vk", "friend notifications disabled");
                            return;
                        }
                        final int uid4 = Integer.parseInt(extras.getString(GiftCategoryFragment.Extra.User));
                        final String service = extras.getString("service");
                        ArrayList<Integer> uids2 = new ArrayList<>();
                        uids2.add(Integer.valueOf(uid4));
                        Friends.getUsers(uids2, new Friends.GetUsersCallback() { // from class: com.vkontakte.android.GCMBroadcastReceiver.1.2
                            @Override // com.vkontakte.android.data.Friends.GetUsersCallback
                            public void onUsersLoaded(ArrayList<UserProfile> users3) {
                                Notification ntf9;
                                if (users3.size() >= 1) {
                                    Intent intent9 = new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://profile/" + uid4));
                                    UserProfile user3 = users3.get(0);
                                    int serviceStr = 0;
                                    if ("email".equals(service)) {
                                        serviceStr = R.string.friend_search_email;
                                    } else if ("phone".equals(service)) {
                                        serviceStr = R.string.friend_search_phone;
                                    } else if ("twitter".equals(service)) {
                                        serviceStr = R.string.friend_search_twitter;
                                    } else if ("facebook".equals(service)) {
                                        serviceStr = R.string.friend_search_facebook;
                                    } else if ("odnoklassniki".equals(service)) {
                                        serviceStr = R.string.friend_search_odnoklassniki;
                                    } else if ("instagram".equals(service)) {
                                        serviceStr = R.string.friend_search_instagram;
                                    } else if ("google".equals(service)) {
                                        serviceStr = R.string.friend_search_gplus;
                                    }
                                    Context context2 = context;
                                    int i = user3.f ? R.string.notify_friend_found_f : R.string.notify_friend_found_m;
                                    Object[] objArr = new Object[2];
                                    objArr[0] = user3.fullName;
                                    objArr[1] = serviceStr != 0 ? context.getString(serviceStr) : service;
                                    String text7 = context2.getString(i, objArr);
                                    PendingIntent pIntent = PendingIntent.getActivity(context, 0, intent9, 134217728);
                                    Intent intentAccept = new Intent(NotificationButtonsReceiver.ACTION_ACCEPT_FRIEND);
                                    intentAccept.putExtra(GiftCategoryFragment.Extra.User, user3.uid);
                                    intentAccept.putExtra("notifyId", GCMBroadcastReceiver.ID_FRIEND_FOUND_NOTIFICATION);
                                    PendingIntent pIntentAccept = PendingIntent.getBroadcast(context, 1, intentAccept, 1342177280);
                                    Bitmap photo3 = ImageCache.get(user3.photo);
                                    Notification.Builder contentIntent6 = new Notification.Builder(context).setContentTitle(context.getString(user3.f ? R.string.notify_friend_found_title_f : R.string.notify_friend_found_title_m)).setContentText(text7).setContentIntent(pIntent);
                                    if (photo3 == null) {
                                        photo3 = Global.getResBitmap(context.getResources(), R.drawable.user_placeholder);
                                    }
                                    Notification.Builder ntfb = contentIntent6.setLargeIcon(Bitmap.createScaledBitmap(photo3, Global.scale(64.0f), Global.scale(64.0f), true)).setSmallIcon(R.drawable.ic_stat_notify_request).setTicker(text7);
                                    if (Build.VERSION.SDK_INT >= 16) {
                                        ntfb.addAction(R.drawable.ic_ab_add, context.getResources().getString(R.string.profile_add_friend), pIntentAccept);
                                        ntf9 = new Notification.BigTextStyle(ntfb).bigText(text7).build();
                                    } else {
                                        ntf9 = ntfb.getNotification();
                                    }
                                    ntf9.flags |= 16;
                                    String ext3 = prefs.getBoolean("notifyAdvancedFriendRequests", false) ? "FriendRequests" : "";
                                    if (prefs.getString("notifyRingtone" + ext3, Settings.System.DEFAULT_NOTIFICATION_URI.toString()).length() > 0) {
                                        ntf9.sound = Uri.parse(prefs.getString("notifyRingtone", Settings.System.DEFAULT_NOTIFICATION_URI.toString()));
                                    }
                                    if (prefs.getBoolean("notifyVibrate" + ext3, true)) {
                                        ntf9.defaults |= 2;
                                    }
                                    if (prefs.getBoolean("notifyLED" + ext3, true)) {
                                        ntf9.defaults |= 4;
                                        ntf9.flags |= 1;
                                    }
                                    if (Build.VERSION.SDK_INT >= 21) {
                                        ntf9.color = context.getResources().getColor(R.color.brand_primary);
                                        ntf9.category = "social";
                                        if (prefs.getBoolean("notifyHeadsUp" + ext3, false)) {
                                            ntf9.priority = 2;
                                        }
                                    }
                                    NotificationManager srv4 = (NotificationManager) context.getSystemService("notification");
                                    srv4.notify(GCMBroadcastReceiver.ID_FRIEND_FOUND_NOTIFICATION, ntf9);
                                }
                            }
                        });
                    }
                    if ("like".equals(ckey)) {
                        if (!prefs.getBoolean("notificationsLikes", true)) {
                            Log.d("vk", "likes notifications disabled");
                            return;
                        }
                        int uid5 = Integer.parseInt(extras.getString("from_id"));
                        extras.getString("object");
                        Intent intent9 = new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://openvk.xyz/feed?section=notifications"));
                        int count = Integer.parseInt(extras.getString("likes_count"));
                        intent9.addFlags(DriveFile.MODE_READ_ONLY);
                        if (count == 1) {
                            Friends.getUsers(Arrays.asList(Integer.valueOf(uid5)), new Friends.GetUsersCallback() { // from class: com.vkontakte.android.GCMBroadcastReceiver.1.3
                                @Override // com.vkontakte.android.data.Friends.GetUsersCallback
                                public void onUsersLoaded(ArrayList<UserProfile> users3) {
                                    if (users3.size() != 0) {
                                        UserProfile user3 = users3.get(0);
                                        GCMBroadcastReceiver.showLikeNotification(context, extras, user3.firstName + " " + user3.lastName, user3.photo);
                                    }
                                }
                            }, 2);
                        } else {
                            GCMBroadcastReceiver.showLikeNotification(context, extras, context.getResources().getQuantityString(R.plurals.like_notification_multiple, count, Integer.valueOf(count)), null);
                        }
                    }
                    if ("reply".equals(ckey) || "comment".equals(ckey) || "mention".equals(ckey)) {
                        if (!prefs.getBoolean("mention".equals(ckey) ? "notificationsMentions" : "notificationsReplies", true)) {
                            Log.d("vk", "reply/mention notifications disabled");
                            return;
                        }
                        final String text7 = Global.unwrapMentions(extras.getString("text")).replace("<br>", " / ");
                        int uid6 = Integer.parseInt(extras.getString("from_id"));
                        final boolean isReply = "reply".equals(extras.getString("type"));
                        final boolean isMention = "mention".equals(extras.getString("type"));
                        ArrayList<Integer> al = new ArrayList<>();
                        al.add(Integer.valueOf(uid6));
                        final Intent intent10 = new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://openvk.xyz/feed?section=notifications"));
                        intent10.addFlags(DriveFile.MODE_READ_ONLY);
                        final String place = extras.getString("place");
                        final int replyID = extras.containsKey("reply_id") ? Integer.parseInt(extras.getString("reply_id")) : 0;
                        Friends.getUsers(al, new Friends.GetUsersCallback() { // from class: com.vkontakte.android.GCMBroadcastReceiver.1.4
                            @Override // com.vkontakte.android.data.Friends.GetUsersCallback
                            public void onUsersLoaded(ArrayList<UserProfile> users3) {
                                Notification ntf9;
                                if (users3.size() != 0) {
                                    UserProfile user3 = users3.get(0);
                                    PendingIntent pIntent = PendingIntent.getActivity(context, 0, intent10, 134217728);
                                    String shortTitle = context.getResources().getString(R.string.commented_post_s);
                                    String longTitle = context.getResources().getString(user3.f ? R.string.commented_post_f : R.string.commented_post_m, user3.fullName);
                                    if (place.startsWith("photo")) {
                                        shortTitle = context.getResources().getString(R.string.commented_photo_s);
                                        longTitle = context.getResources().getString(user3.f ? R.string.commented_photo_f : R.string.commented_photo_m, user3.fullName);
                                    }
                                    if (place.startsWith("video")) {
                                        shortTitle = context.getResources().getString(R.string.commented_video_s);
                                        longTitle = context.getResources().getString(user3.f ? R.string.commented_video_f : R.string.commented_video_m, user3.fullName);
                                    }
                                    if (isReply) {
                                        longTitle = context.getResources().getString(user3.f ? R.string.replied_f : R.string.replied_m, user3.fullName);
                                        shortTitle = context.getResources().getString(R.string.replied_s);
                                    }
                                    if (isMention) {
                                        if (replyID != 0) {
                                            longTitle = context.getResources().getString(user3.f ? R.string.new_mention_comment_f : R.string.new_mention_comment_m, user3.fullName);
                                            shortTitle = context.getResources().getString(R.string.new_mention_s);
                                        } else {
                                            if (user3.uid < 0) {
                                                longTitle = context.getResources().getString(R.string.new_mention_post_c, user3.fullName);
                                            } else {
                                                longTitle = context.getResources().getString(user3.f ? R.string.new_mention_post_f : R.string.new_mention_post_m, user3.fullName);
                                            }
                                            shortTitle = context.getResources().getString(R.string.new_mention_s);
                                        }
                                    }
                                    Bitmap photo3 = ImageCache.get(user3.photo);
                                    Notification.Builder ticker3 = new Notification.Builder(context).setContentTitle(user3.fullName + " " + shortTitle).setContentText(text7).setContentIntent(pIntent).setTicker(longTitle);
                                    if (photo3 == null) {
                                        photo3 = Global.getResBitmap(context.getResources(), R.drawable.user_placeholder);
                                    }
                                    Notification.Builder bldr6 = ticker3.setLargeIcon(Bitmap.createScaledBitmap(photo3, Global.scale(64.0f), Global.scale(64.0f), true)).setSmallIcon(R.drawable.ic_stat_notify_reply);
                                    if (Build.VERSION.SDK_INT >= 16) {
                                        ntf9 = new Notification.BigTextStyle(bldr6).setBigContentTitle(user3.fullName + " " + shortTitle).bigText(text7).build();
                                    } else {
                                        ntf9 = bldr6.getNotification();
                                    }
                                    ntf9.flags |= 16;
                                    String ext3 = prefs.getBoolean("mention".equals(ckey) ? "notifyAdvancedMentions" : "notifyAdvancedReplies", false) ? "mention".equals(ckey) ? "Mentions" : "Replies" : "";
                                    if (prefs.getString("notifyRingtone" + ext3, Settings.System.DEFAULT_NOTIFICATION_URI.toString()).length() > 0) {
                                        ntf9.sound = Uri.parse(prefs.getString("notifyRingtone", Settings.System.DEFAULT_NOTIFICATION_URI.toString()));
                                    }
                                    if (prefs.getBoolean("notifyVibrate" + ext3, true)) {
                                        ntf9.defaults |= 2;
                                    }
                                    if (prefs.getBoolean("notifyLED" + ext3, true)) {
                                        ntf9.defaults |= 4;
                                        ntf9.flags |= 1;
                                    }
                                    if (Build.VERSION.SDK_INT >= 21) {
                                        ntf9.color = context.getResources().getColor(R.color.brand_primary);
                                        ntf9.category = "social";
                                        if (prefs.getBoolean("notifyHeadsUp" + ext3, false)) {
                                            ntf9.priority = 2;
                                        }
                                    }
                                    NotificationManager srv4 = (NotificationManager) context.getSystemService("notification");
                                    srv4.notify(GCMBroadcastReceiver.ID_REPLY_NOTIFICATION, ntf9);
                                }
                            }
                        });
                    }
                } catch (Exception x) {
                    Log.w("vk", "Error processing GCM message", x);
                }
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void showLikeNotification(Context context, Bundle extras, String userName, String userPhoto) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        SharedPreferences sprefs = VKApplication.context.getSharedPreferences(null, 0);
        Integer.parseInt(extras.getString("from_id"));
        String object = extras.getString("object");
        int count = Integer.parseInt(extras.getString("likes_count"));
        Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://openvk.xyz/feed?section=notifications"));
        intent.addFlags(DriveFile.MODE_READ_ONLY);
        int res = count > 1 ? R.string.like_notification_multi_post : R.string.like_notification_post;
        if (object.matches("photo[0-9-]+_[0-9]+")) {
            res = count > 1 ? R.string.like_notification_multi_photo : R.string.like_notification_photo;
        } else if (object.matches("video[0-9-]+_[0-9]+")) {
            res = count > 1 ? R.string.like_notification_multi_video : R.string.like_notification_video;
        } else if (object.matches("(wall_reply|video_comment|photo_comment)[0-9-]+_[0-9]+")) {
            res = count > 1 ? R.string.like_notification_multi_comment : R.string.like_notification_comment;
        }
        String ntfTextSource = context.getString(res, "<b>" + Global.replaceHTML(userName) + "</b>");
        Spanned ntfText = Html.fromHtml(ntfTextSource);
        PendingIntent pIntent = PendingIntent.getActivity(context, 0, intent, 134217728);
        Notification ntf = null;
        Bitmap photo = null;
        if (userPhoto != null) {
            photo = ImageCache.get(userPhoto);
        }
        Notification.Builder bldr = new Notification.Builder(context).setContentTitle(context.getString(R.string.app_name)).setContentText(ntfText).setContentIntent(pIntent).setTicker(ntfText.toString()).setSmallIcon(R.drawable.ic_stat_notify_like);
        if (userPhoto != null) {
            if (photo == null) {
                photo = Global.getResBitmap(context.getResources(), R.drawable.user_placeholder);
            }
            bldr.setLargeIcon(Bitmap.createScaledBitmap(photo, Global.scale(64.0f), Global.scale(64.0f), true));
        }
        if (Build.VERSION.SDK_INT >= 16) {
            try {
                JSONArray a = new JSONArray(sprefs.getString("like_notifications", "[]"));
                if (a.length() == 0) {
                    ntf = new Notification.BigTextStyle(bldr).setBigContentTitle(context.getString(R.string.app_name)).bigText(ntfText).build();
                } else {
                    bldr.setSmallIcon(R.drawable.ic_stat_notify_likes);
                    bldr.setContentText(context.getResources().getQuantityString(R.plurals.like_notification_stacked, a.length() + 1, Integer.valueOf(a.length() + 1)));
                    bldr.setLargeIcon((Bitmap) null);
                    Notification.InboxStyle inbox = new Notification.InboxStyle(bldr);
                    inbox.addLine(ntfText);
                    boolean more = a.length() > 4;
                    int i = 0;
                    while (true) {
                        if (i >= Math.min(a.length(), more ? 3 : 4)) {
                            break;
                        }
                        inbox.addLine(Html.fromHtml(a.getString(a.length() - (i + 1))));
                        i++;
                    }
                    if (more) {
                        inbox.addLine(context.getString(R.string.like_notification_x_more, Integer.valueOf(a.length() - 4)));
                    }
                    ntf = inbox.build();
                }
                a.put(ntfTextSource);
                sprefs.edit().putString("like_notifications", a.toString()).commit();
            } catch (Exception e) {
            }
        } else {
            ntf = bldr.getNotification();
        }
        ntf.flags |= 16;
        String ext = prefs.getBoolean("notifyAdvancedLikes", false) ? "Likes" : "";
        if (prefs.getString("notifyRingtone" + ext, Settings.System.DEFAULT_NOTIFICATION_URI.toString()).length() > 0) {
            ntf.sound = Uri.parse(prefs.getString("notifyRingtone", Settings.System.DEFAULT_NOTIFICATION_URI.toString()));
        }
        if (prefs.getBoolean("notifyVibrate" + ext, true)) {
            ntf.defaults |= 2;
        }
        if (prefs.getBoolean("notifyLED" + ext, true)) {
            ntf.defaults |= 4;
            ntf.flags |= 1;
        }
        if (Build.VERSION.SDK_INT >= 21) {
            ntf.color = context.getResources().getColor(R.color.brand_primary);
            ntf.category = "social";
            if (prefs.getBoolean("notifyHeadsUp" + ext, false)) {
                ntf.priority = 2;
            }
        }
        NotificationManager srv = (NotificationManager) context.getSystemService("notification");
        srv.cancel(ID_LIKE_NOTIFICATION);
        srv.notify(ID_LIKE_NOTIFICATION, ntf);
    }

    public static void updateStateAndShowNotification(int mid) {
        SharedPreferences sprefs = VKApplication.context.getSharedPreferences(null, 0);
        try {
            LongPollService.syncStateWithServer();
            showMessageNotification(mid);
            sprefs.edit().remove("pending_msg_notification").commit();
        } catch (Exception e) {
            sprefs.edit().putInt("pending_msg_notification", mid).commit();
        }
    }

    public static void showMessageNotification(int mid) {
        final Message msg = Messages.getById(mid);
        if (msg == null) {
            Log.e("vk", "Error getting message " + mid + " :'(");
            return;
        }
        if (msg.peer < 2000000000) {
            msg.title = null;
        }
        if (!msg.readState) {
            ArrayList<Integer> al = new ArrayList<>();
            al.add(Integer.valueOf(msg.sender));
            Friends.getUsers(al, new Friends.GetUsersCallback() { // from class: com.vkontakte.android.GCMBroadcastReceiver.2
                @Override // com.vkontakte.android.data.Friends.GetUsersCallback
                public void onUsersLoaded(ArrayList<UserProfile> users) {
                    UserProfile user = users.get(0);
                    String notifyText = msg.text;
                    if (msg.isServiceMessage && msg.extras.containsKey("action")) {
                        notifyText = msg.getServiceMessageText(user, msg.extras.getString("action_user_name_acc"));
                    }
                    if (notifyText == null || notifyText.length() == 0) {
                        if (msg.attachments.size() > 0) {
                            Attachment att = msg.attachments.get(0);
                            notifyText = Attachment.getLocalizedDescription(att);
                            if (att instanceof GiftAttachment) {
                                notifyText = VKApplication.context.getResources().getString(user.f ? R.string.new_gift_notification_f : R.string.new_gift_notification_m);
                            }
                        } else if (msg.fwdMessages != null && msg.fwdMessages.size() > 0) {
                            notifyText = VKApplication.context.getResources().getQuantityString(R.plurals.num_attach_fwd_message, msg.fwdMessages.size(), Integer.valueOf(msg.fwdMessages.size()));
                        }
                    }
                    LongPollService.updateNotification(notifyText, msg.title, user.fullName, user.photo, true, msg.peer);
                }
            });
        }
    }
}
