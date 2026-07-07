package com.vkontakte.android;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Parcelable;
import android.text.TextUtils;
import com.google.android.gms.drive.DriveFile;
import com.vkontakte.android.cache.Cache;
import java.util.ArrayList;
import java.util.Date;
import java.util.Random;

/* JADX INFO: loaded from: classes.dex */
public class BirthdayBroadcastReceiver extends BroadcastReceiver {
    private static final int ID_BIRTHDAY_NOTIFICATION = 500;

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        Notification n;
        int lastDate = context.getSharedPreferences(null, 0).getInt("last_birthday_notify", 0);
        if (!intent.getBooleanExtra("force", false)) {
            if (lastDate != getCurrentDate(System.currentTimeMillis())) {
                context.getSharedPreferences(null, 0).edit().putInt("last_birthday_notify", getCurrentDate(System.currentTimeMillis())).commit();
            } else {
                return;
            }
        }
        long time = intent.getLongExtra("date", System.currentTimeMillis());
        ArrayList<UserProfile> bdays = Cache.getBirthdays(time);
        if (bdays.size() > 0) {
            Global.scale(40.0f);
            ArrayList<String> names = new ArrayList<>();
            ArrayList<UserProfile> users = new ArrayList<>();
            Date date = new Date(time);
            String today = date.getDate() + "." + (date.getMonth() + 1) + ".";
            Date date2 = new Date(86400000 + time);
            String yesterday = date2.getDate() + "." + (date2.getMonth() + 1) + ".";
            boolean hasToday = false;
            for (UserProfile p : bdays) {
                if (p.bdate.startsWith(today)) {
                    hasToday = true;
                }
                if (p.bdate.startsWith(today)) {
                    names.add(p.university);
                }
                String[] ss = p.bdate.split("\\.");
                int year = Integer.parseInt(ss[2]);
                if (p.bdate.startsWith(today)) {
                    p.firstName = context.getResources().getString(R.string.today);
                } else if (p.bdate.startsWith(yesterday)) {
                    p.firstName = context.getResources().getString(R.string.tomorrow);
                } else {
                    p.firstName = ss[0] + " " + context.getResources().getStringArray(R.array.months_full)[Integer.parseInt(ss[1]) - 1];
                }
                if (year > 0) {
                    int age = (date.getYear() + 1900) - year;
                    p.firstName += ", " + context.getResources().getQuantityString(R.plurals.birthday_age, age, Integer.valueOf(age));
                }
                users.add(p);
            }
            if (hasToday) {
                String notifyText = context.getResources().getString(R.string.birthday_today_short, TextUtils.join(", ", names));
                Intent nIntent = new Intent(context, (Class<?>) FragmentWrapperActivity.class);
                nIntent.putExtra("class", "BirthdaysFragment");
                nIntent.putExtra("args", (Parcelable) null);
                nIntent.setAction("birthday" + new Random().nextInt());
                PendingIntent cIntent = PendingIntent.getActivity(context, 0, nIntent, DriveFile.MODE_READ_ONLY);
                if (Build.VERSION.SDK_INT < 16) {
                    n = new Notification(R.drawable.ic_stat_notify_birthday, null, 0L);
                    n.setLatestEventInfo(context, context.getResources().getString(R.string.app_name), notifyText, cIntent);
                } else {
                    n = new Notification.BigTextStyle(new Notification.Builder(context).setPriority(-2).setContentTitle(context.getString(R.string.reminder)).setContentText(notifyText).setSmallIcon(R.drawable.ic_stat_notify_birthday).setContentIntent(cIntent)).setBigContentTitle(context.getString(R.string.reminder)).bigText(notifyText).build();
                }
                n.flags |= 16;
                if (Build.VERSION.SDK_INT >= 21) {
                    n.color = context.getResources().getColor(R.color.brand_primary);
                }
                NotificationManager srv = (NotificationManager) context.getSystemService("notification");
                srv.notify(ID_BIRTHDAY_NOTIFICATION, n);
            } else {
                return;
            }
        }
        if (MenuListView.lastInstance != null) {
            MenuListView.lastInstance.updateBirthdays();
        }
    }

    private int getCurrentDate(long t) {
        Date d = new Date(t);
        return d.getDate() + (d.getMonth() * 100) + (d.getYear() * 10000);
    }
}
