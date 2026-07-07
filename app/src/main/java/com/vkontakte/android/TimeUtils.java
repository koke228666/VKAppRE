package com.vkontakte.android;

import android.content.res.Resources;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import java.util.Calendar;
import java.util.SimpleTimeZone;
import java.util.TimeZone;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class TimeUtils {
    private static TimeZone customTimeZone;
    private static int diff;

    static {
        float tz = VKApplication.context.getSharedPreferences(null, 0).getFloat("custom_timezone", 0.0f);
        int diff2 = VKApplication.context.getSharedPreferences(null, 0).getInt("time_diff", 0);
        setCustomTimeZone(tz, diff2);
    }

    public static void setCustomTimeZone(float offset, int diff2) {
        if (offset == 0.0f) {
            customTimeZone = null;
        } else {
            customTimeZone = new SimpleTimeZone((int) (3600.0f * offset * 1000.0f), String.format("Custom %d:%02d", Integer.valueOf((int) offset), Integer.valueOf((int) ((offset * 60.0f) % 60.0f))));
        }
        diff = diff2;
        VKApplication.context.getSharedPreferences(null, 0).edit().putFloat("custom_timezone", offset).putInt("time_diff", diff2).commit();
    }

    public static Calendar getCalendar() {
        if (customTimeZone == null) {
            return Calendar.getInstance();
        }
        Calendar cal = Calendar.getInstance(customTimeZone);
        cal.setTimeInMillis(((long) getCurrentTime()) * 1000);
        return cal;
    }

    public static String langDate(int _dt) {
        Resources res = VKApplication.context.getResources();
        long dt = ((long) _dt) * 1000;
        Calendar now = getCalendar();
        Calendar ds = getCalendar();
        ds.set(12, 0);
        ds.set(11, 0);
        ds.set(13, 0);
        ds.set(14, 0);
        long daystart = ds.getTimeInMillis();
        Calendar c = getCalendar();
        c.setTimeInMillis(dt);
        if (daystart < dt && 86400000 + daystart >= dt) {
            Object[] objArr = new Object[4];
            objArr[0] = res.getString(R.string.today);
            objArr[1] = res.getString(c.get(11) == 1 ? R.string.date_at_1am : R.string.date_at);
            objArr[2] = Integer.valueOf(c.get(11));
            objArr[3] = Integer.valueOf(c.get(12));
            String r = String.format("%s %s %d:%02d", objArr);
            return r;
        }
        if (86400000 + daystart < dt && 172800000 + daystart > dt) {
            Object[] objArr2 = new Object[4];
            objArr2[0] = res.getString(R.string.tomorrow);
            objArr2[1] = res.getString(c.get(11) == 1 ? R.string.date_at_1am : R.string.date_at);
            objArr2[2] = Integer.valueOf(c.get(11));
            objArr2[3] = Integer.valueOf(c.get(12));
            String r2 = String.format("%s %s %d:%02d", objArr2);
            return r2;
        }
        if (daystart - 86400000 < dt && daystart >= dt) {
            Object[] objArr3 = new Object[4];
            objArr3[0] = res.getString(R.string.yesterday);
            objArr3[1] = res.getString(c.get(11) == 1 ? R.string.date_at_1am : R.string.date_at);
            objArr3[2] = Integer.valueOf(c.get(11));
            objArr3[3] = Integer.valueOf(c.get(12));
            String r3 = String.format("%s %s %d:%02d", objArr3);
            return r3;
        }
        String r4 = c.get(1) != now.get(1) ? "" + res.getString(R.string.date_format_day_month_year, Integer.valueOf(c.get(5)), res.getStringArray(R.array.months_short)[Math.min(c.get(2), 11)], Integer.valueOf(c.get(1))) : "" + res.getString(R.string.date_format_day_month, Integer.valueOf(c.get(5)), res.getStringArray(R.array.months_full)[Math.min(c.get(2), 11)]);
        StringBuilder sbAppend = new StringBuilder().append(r4);
        Object[] objArr4 = new Object[3];
        objArr4[0] = res.getString(c.get(11) == 1 ? R.string.date_at_1am : R.string.date_at);
        objArr4[1] = Integer.valueOf(c.get(11));
        objArr4[2] = Integer.valueOf(c.get(12));
        String r5 = sbAppend.append(String.format(" %s %d:%02d", objArr4)).toString();
        return r5;
    }

    public static String langDateShort(int _dt) {
        Resources res = VKApplication.context.getResources();
        long dt = ((long) _dt) * 1000;
        Calendar now = getCalendar();
        Calendar ds = getCalendar();
        ds.set(12, 0);
        ds.set(11, 0);
        ds.set(13, 0);
        ds.set(14, 0);
        long daystart = ds.getTimeInMillis();
        Calendar c = getCalendar();
        c.setTimeInMillis(dt);
        if (daystart < dt) {
            String r = String.format("%d:%02d", Integer.valueOf(c.get(11)), Integer.valueOf(c.get(12)));
            return r;
        }
        if (daystart - 86400000 < dt && daystart >= dt) {
            String r2 = res.getString(R.string.yesterday);
            return r2;
        }
        if (c.get(1) != now.get(1)) {
            String r3 = res.getString(R.string.date_format_day_month_year, Integer.valueOf(c.get(5)), res.getStringArray(R.array.months_short)[Math.min(c.get(2), 11)], Integer.valueOf(c.get(1)));
            return r3;
        }
        String r4 = res.getString(R.string.date_format_day_month, Integer.valueOf(c.get(5)), res.getStringArray(R.array.months_short)[Math.min(c.get(2), 11)]);
        return r4;
    }

    public static String langDateDay(int _dt) {
        Resources res = VKApplication.context.getResources();
        long dt = ((long) _dt) * 1000;
        Calendar now = getCalendar();
        Calendar ds = getCalendar();
        ds.set(12, 0);
        ds.set(11, 0);
        ds.set(13, 0);
        ds.set(14, 0);
        long daystart = ds.getTimeInMillis();
        Calendar c = getCalendar();
        c.setTimeInMillis(dt);
        if (daystart < dt && 86400000 + daystart >= dt) {
            String r = res.getString(R.string.today);
            return r;
        }
        if (86400000 + daystart < dt && 172800000 + daystart > dt) {
            String r2 = res.getString(R.string.tomorrow);
            return r2;
        }
        if (daystart - 86400000 < dt && daystart >= dt) {
            String r3 = res.getString(R.string.yesterday);
            return r3;
        }
        if (c.get(1) != now.get(1)) {
            String r4 = res.getString(R.string.date_format_day_month_year, Integer.valueOf(c.get(5)), res.getStringArray(R.array.months_short)[Math.min(c.get(2), 11)], Integer.valueOf(c.get(1)));
            return r4;
        }
        String r5 = res.getString(R.string.date_format_day_month, Integer.valueOf(c.get(5)), res.getStringArray(R.array.months_full)[Math.min(c.get(2), 11)]);
        return r5;
    }

    public static String langDateRelative(int dt, Resources r) {
        int now = getCurrentTime();
        int diff2 = now - dt;
        return (diff2 >= 14400 || diff2 < 0) ? langDate(dt) : diff2 >= 10800 ? r.getStringArray(R.array.date_ago_hrs)[2] : diff2 >= 7200 ? r.getStringArray(R.array.date_ago_hrs)[1] : diff2 >= 3600 ? r.getStringArray(R.array.date_ago_hrs)[0] : diff2 >= 60 ? r.getQuantityString(R.plurals.date_ago_mins, diff2 / 60, Integer.valueOf(diff2 / 60)) : diff2 <= 10 ? r.getString(R.string.date_ago_now) : r.getQuantityString(R.plurals.date_ago_secs, diff2, Integer.valueOf(diff2));
    }

    public static String langDateRelativeNoDiff(int dt, Resources r) {
        int now = getCurrentTime();
        int diff2 = now - dt;
        return (diff2 >= 14400 || diff2 < 0) ? langDate(dt) : diff2 >= 10800 ? r.getStringArray(R.array.date_ago_hrs)[2] : diff2 >= 7200 ? r.getStringArray(R.array.date_ago_hrs)[1] : diff2 >= 3600 ? r.getStringArray(R.array.date_ago_hrs)[0] : diff2 >= 60 ? r.getQuantityString(R.plurals.date_ago_mins, diff2 / 60, Integer.valueOf(diff2 / 60)) : diff2 <= 10 ? r.getString(R.string.date_ago_now) : r.getQuantityString(R.plurals.date_ago_secs, diff2, Integer.valueOf(diff2));
    }

    public static String time(int t) {
        Calendar c = getCalendar();
        c.setTimeInMillis(((long) t) * 1000);
        return String.format("%d:%02d", Integer.valueOf(c.get(11)), Integer.valueOf(c.get(12)));
    }

    public static int getCurrentTime() {
        int rawUnixTime = (int) (System.currentTimeMillis() / 1000);
        return customTimeZone == null ? rawUnixTime : rawUnixTime - diff;
    }

    public static int getOffset() {
        return -diff;
    }

    public static void setServerTime(int serverTime) {
        int localTime = (int) (System.currentTimeMillis() / 1000);
        if (Math.abs(serverTime - localTime) > 1800) {
            float diffHours = Math.round((localTime - serverTime) / 3600.0f);
            float localTimeZone = (TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 1000.0f) / 3600.0f;
            float offset = localTimeZone + diffHours;
            setCustomTimeZone(offset, Math.round(diffHours * 3600.0f));
            Log.i("vk", "Using custom timezone with offset " + offset);
            return;
        }
        setCustomTimeZone(0.0f, 0);
    }

    public static void resyncOffset() {
        new APIRequest("getServerTime").setCallback(new Callback<JSONObject>() { // from class: com.vkontakte.android.TimeUtils.1
            @Override // com.vkontakte.android.api.Callback
            public void success(JSONObject resp) {
                try {
                    int time = resp.getInt("response");
                    TimeUtils.setServerTime(time);
                } catch (JSONException e) {
                }
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
            }
        }).exec();
    }

    public static int getAge(int bDay, int bMonth, int bYear) {
        Calendar c = Calendar.getInstance();
        int now = c.get(1);
        Calendar c2 = Calendar.getInstance();
        c2.set(5, bDay);
        c2.set(2, bMonth - 1);
        int years = now - bYear;
        if (c2.after(c)) {
            return years - 1;
        }
        return years;
    }
}
