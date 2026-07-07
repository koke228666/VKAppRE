package com.vkontakte.android;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.support.v4.media.session.PlaybackStateCompat;
import android.text.Spannable;
import android.text.style.ImageSpan;
import android.util.DisplayMetrics;
import com.squareup.okhttp.OkHttpClient;
import com.squareup.okhttp.Request;
import com.squareup.okhttp.Response;
import com.squareup.okhttp.internal.Network;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import com.vkontakte.android.ui.XImageSpan;
import java.io.File;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.acra.ErrorReporter;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class Global {
    public static final float FONT_SIZE_MULTIPLIER = 2.0f;
    private static final String[] SUPPORTED_LANGS;
    public static String accessToken;
    public static boolean authOK;
    public static float displayDensity;
    private static final char[] emojiChars;
    private static HashMap<String, String> emojiReplacements;
    private static Pattern entitiesPtn;
    public static OkHttpClient httpclient;
    public static boolean inited;
    public static boolean isTablet;
    public static LongPollService longPoll;
    public static boolean maybeTablet;
    public static String secret;
    public static int uid;

    static {
        try {
            DisplayMetrics metrics = VKApplication.context.getResources().getDisplayMetrics();
            displayDensity = metrics.density;
            SharedPreferences prefs = VKApplication.context.getApplicationContext().getSharedPreferences(null, 0);
            if (prefs.contains("sid")) {
                uid = prefs.getInt(GiftCategoryFragment.Extra.User, 0);
                accessToken = prefs.getString("sid", null);
                secret = prefs.getString("secret", null);
                ErrorReporter.getInstance().putCustomData("vk_uid", uid + "");
            }
            inited = true;
        } catch (Exception e) {
        }
        OkHttpClient hc = new OkHttpClient();
        hc.setWriteTimeout(20L, TimeUnit.SECONDS);
        hc.setReadTimeout(30L, TimeUnit.SECONDS);
        hc.setConnectTimeout(20L, TimeUnit.SECONDS);
        try {
            Field defaultNetworkField = Network.class.getDeclaredField("DEFAULT");
            defaultNetworkField.setAccessible(true);
            defaultNetworkField.set(null, new Network() { // from class: com.vkontakte.android.Global.1
                private final Pattern IPV4_PATTERN = Pattern.compile("^(([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.){3}([01]?\\d\\d?|2[0-4]\\d|25[0-5])$");
                private final ThreadLocal<List<InetAddress>> threadLocalFilteredAddresses = new ThreadLocal<List<InetAddress>>() { // from class: com.vkontakte.android.Global.1.1
                    /* JADX INFO: Access modifiers changed from: protected */
                    @Override // java.lang.ThreadLocal
                    public List<InetAddress> initialValue() {
                        return new LinkedList();
                    }
                };

                private boolean validate(String ip) {
                    Matcher matcher = this.IPV4_PATTERN.matcher(ip);
                    return matcher.matches();
                }

                @Override // com.squareup.okhttp.internal.Network
                public InetAddress[] resolveInetAddresses(String host) throws UnknownHostException {
                    if (host == null) {
                        throw new UnknownHostException("host == null");
                    }
                    InetAddress[] resolvedAddresses = InetAddress.getAllByName(host);
                    List<InetAddress> filteredAddresses = this.threadLocalFilteredAddresses.get();
                    filteredAddresses.clear();
                    for (InetAddress ia : resolvedAddresses) {
                        if (validate(ia.getHostAddress())) {
                            filteredAddresses.add(ia);
                        }
                    }
                    return (InetAddress[]) filteredAddresses.toArray(new InetAddress[0]);
                }
            });
        } catch (Exception e2) {
            Log.w("vk", e2);
        }
        httpclient = hc;
        authOK = true;
        longPoll = null;
        inited = false;
        entitiesPtn = null;
        SUPPORTED_LANGS = new String[]{"ru", "ua", "en", "pt"};
        emojiChars = new char[]{8252, 8265, 8505, 8596, 8597, 8598, 8599, 8600, 8601, 8617, 8618, 8986, 8987, 9193, 9194, 9195, 9196, 9200, 9203, 9410, 9642, 9643, 9654, 9664, 9723, 9724, 9725, 9726, 9728, 9729, 9742, 9745, 9748, 9749, 9757, 9786, 9800, 9801, 9802, 9803, 9804, 9805, 9806, 9807, 9808, 9809, 9810, 9811, 9824, 9827, 9829, 9830, 9832, 9851, 9855, 9875, 9888, 9889, 9898, 9899, 9917, 9918, 9924, 9925, 9934, 9940, 9962, 9970, 9971, 9973, 9978, 9981, 9986, 9989, 9992, 9993, 9994, 9995, 9996, 9999, 10002, 10004, 10006, 10024, 10035, 10036, 10052, 10055, 10060, 10062, 10067, 10068, 10069, 10071, 10084, 10133, 10134, 10135, 10145, 10160, 10175, 10548, 10549, 11013, 11014, 11015, 11035, 11036, 11088, 11093, 12336, 12349, 12951, 12953};
    }

    private static String formatFloat(float f) {
        StringBuilder sb = new StringBuilder();
        if (f == Math.round(f)) {
            f = (int) f;
        }
        return sb.append(f).append("").toString();
    }

    public static String langFileSize(long sz, Resources r) {
        return sz > 1073741824 ? formatFloat(Math.round((sz / 1.0737418E9f) * 100.0f) / 100.0f) + " " + r.getString(R.string.fsize_gb) : sz > 1048576 ? formatFloat(Math.round((sz / 1048576.0f) * 10.0f) / 10.0f) + " " + r.getString(R.string.fsize_mb) : sz > PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID ? Math.round(sz / 1024.0f) + " " + r.getString(R.string.fsize_kb) : sz + " " + r.getString(R.string.fsize_b);
    }

    public static String replaceHTML(String s) {
        String replacement;
        if (s == null) {
            return "";
        }
        String s2 = s.replace("<br>", "\\n");
        StringBuffer buf = new StringBuffer();
        if (entitiesPtn == null) {
            entitiesPtn = Pattern.compile("&([a-zA-Z0-9#]+);");
        }
        Matcher matcher = entitiesPtn.matcher(s2);
        while (matcher.find()) {
            String entity = matcher.group(1);
            if (entity.startsWith("#")) {
                char ch = (char) Integer.parseInt(entity.substring(1));
                if (ch == '\\') {
                    replacement = "\\\\\\\\";
                } else if (ch == '\"') {
                    replacement = "\\\\\"";
                } else {
                    replacement = Character.isISOControl(ch) ? "" : Character.toString(ch);
                }
            } else if ("gt".equalsIgnoreCase(entity)) {
                replacement = ">";
            } else if ("lt".equalsIgnoreCase(entity)) {
                replacement = "<";
            } else if ("amp".equalsIgnoreCase(entity)) {
                replacement = "&";
            } else if ("quot".equalsIgnoreCase(entity)) {
                replacement = "\\\\\"";
            } else {
                replacement = "ndash".equalsIgnoreCase(entity) ? "-" : "?";
            }
            matcher.appendReplacement(buf, replacement);
        }
        matcher.appendTail(buf);
        return buf.toString();
    }

    public static String unwrapMentions(String s) {
        return s == null ? "" : s.replaceAll("\\[id(\\d+)\\|([^\\]]+)\\]", "$2").replaceAll("\\[club(\\d+)\\|([^\\]]+)\\]", "$2");
    }

    public static ArrayList<String> extractLinks(String s) {
        ArrayList<String> ss = new ArrayList<>();
        Pattern ptn = Pattern.compile("((?:(?:http|https)://)?[a-zA-Zа-яА-Я0-9\\.-]+\\.[a-zA-ZрфРФ]{2,4}[0-9a-zA-Z~/?\\.=#!%&_-]*(?<!\\.)(?<!!))");
        Matcher m = ptn.matcher(s);
        while (m.find()) {
            ss.add(m.group());
        }
        return ss;
    }

    public static Bitmap getResBitmap(Resources res, int id) {
        Drawable d = res.getDrawable(id);
        if (d == null || !(d instanceof BitmapDrawable)) {
            return null;
        }
        return ((BitmapDrawable) d).getBitmap();
    }

    public static byte[] getURL(String url) {
        try {
            Request req = new Request.Builder().url(url).build();
            Response resp = httpclient.newCall(req).execute();
            return resp.body().bytes();
        } catch (Exception e) {
            return null;
        }
    }

    public static String getDeviceLang() {
        try {
            String l = Locale.getDefault().getLanguage();
            if ("uk".equals(l)) {
                l = "ua";
            }
            if (l.length() < 2) {
                l = "en";
            }
            for (String lang : SUPPORTED_LANGS) {
                if (l.startsWith(lang)) {
                    return lang;
                }
            }
        } catch (Exception e) {
        }
        return "en";
    }

    public static int scale(float dip) {
        return Math.round(displayDensity * dip);
    }

    public static boolean isAppInstalled(Context context, String pkg) {
        try {
            context.getPackageManager().getPackageInfo(pkg, 1);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static String getStaticMapURL(double lat, double lon) {
        Locale locale = Locale.US;
        Object[] objArr = new Object[4];
        objArr[0] = lat + "";
        objArr[1] = lon + "";
        objArr[2] = Integer.valueOf(displayDensity > 1.0f ? 2 : 1);
        objArr[3] = System.getProperty("user.language");
        return String.format(locale, "http://maps.googleapis.com/maps/api/staticmap?center=%1$s,%2$s&zoom=16&size=300x130&sensor=false&scale=%3$d&language=%4$s", objArr);
    }

    public static String getStaticMapURL(double lat, double lon, int w, int h) {
        Locale locale = Locale.US;
        Object[] objArr = new Object[6];
        objArr[0] = lat + "";
        objArr[1] = lon + "";
        objArr[2] = Integer.valueOf(displayDensity > 1.0f ? 2 : 1);
        objArr[3] = System.getProperty("user.language");
        objArr[4] = Integer.valueOf(w);
        objArr[5] = Integer.valueOf(h);
        return String.format(locale, "http://maps.googleapis.com/maps/api/staticmap?center=%1$s,%2$s&zoom=16&size=%5$dx%6$d&sensor=false&scale=%3$d&language=%4$s", objArr);
    }

    public static String getStaticMapURL(double lat, double lon, int w, int h, int zoom) {
        Locale locale = Locale.US;
        Object[] objArr = new Object[7];
        objArr[0] = lat + "";
        objArr[1] = lon + "";
        objArr[2] = Integer.valueOf(displayDensity > 1.0f ? 2 : 1);
        objArr[3] = System.getProperty("user.language");
        objArr[4] = Integer.valueOf(w);
        objArr[5] = Integer.valueOf(h);
        objArr[6] = Integer.valueOf(zoom);
        return String.format(locale, "http://maps.googleapis.com/maps/api/staticmap?center=%1$s,%2$s&zoom=%7$d&size=%5$dx%6$d&sensor=false&scale=%3$d&language=%4$s", objArr);
    }

    public static int getUserOnlineStatus(JSONObject user) {
        if (user.optInt("online", 0) != 1) {
            return 0;
        }
        if (user.optInt("online_mobile") != 1) {
            return 1;
        }
        if (user.optInt("online_app") > 0) {
            return 3;
        }
        return 2;
    }

    private static boolean inArray(char c, char[] a) {
        for (char cc : a) {
            if (cc == c) {
                return true;
            }
        }
        return false;
    }

    public static CharSequence replaceEmoji(CharSequence cs) {
        Spannable s;
        Drawable d;
        char c2;
        if (cs == null || cs.length() == 0) {
            return cs;
        }
        if (cs instanceof Spannable) {
            s = (Spannable) cs;
        } else {
            s = Spannable.Factory.getInstance().newSpannable(cs);
        }
        long buf = 0;
        for (int i = 0; i < cs.length(); i++) {
            char c = cs.charAt(i);
            if (c == 55356 || c == 55357 || (buf != 0 && ((-4294967296L) & buf) == 0 && c >= 56806 && c <= 56826)) {
                buf = (buf << 16) | ((long) c);
            } else if (buf > 0 && (61440 & c) == 53248) {
                Drawable d2 = Emoji.getEmojiDrawable((buf << 16) | ((long) c));
                if (d2 != null) {
                    ImageSpan span = new XImageSpan(d2, 0);
                    if (c >= 56806 && c <= 56826) {
                        s.setSpan(span, i - 3, i + 1, 0);
                    } else {
                        s.setSpan(span, i - 1, i + 1, 0);
                    }
                }
                buf = 0;
            } else if (c == 8419) {
                if (i > 0 && (((c2 = cs.charAt(i - 1)) >= '0' && c2 <= '9') || c2 == '#')) {
                    long buf2 = c2;
                    Drawable d3 = Emoji.getEmojiDrawable((buf2 << 16) | ((long) c));
                    if (d3 != null) {
                        ImageSpan span2 = new XImageSpan(d3, 0);
                        s.setSpan(span2, i - 1, i + 1, 0);
                    }
                    buf = 0;
                }
            } else if (inArray(c, emojiChars) && (d = Emoji.getEmojiDrawable(c)) != null) {
                ImageSpan span3 = new XImageSpan(d, 0);
                s.setSpan(span3, i, i + 1, 0);
            }
        }
        return s;
    }

    public static boolean isTouchwiz() {
        return new File("/system/app/SecLauncher2.apk").exists();
    }

    public static List<Integer> stringToIntArray(String str) {
        ArrayList<Integer> res = new ArrayList<>();
        String[] s = str.split(",");
        for (String si : s) {
            if (si != null && si.length() != 0) {
                try {
                    res.add(Integer.valueOf(Integer.parseInt(si)));
                } catch (NumberFormatException e) {
                }
            }
        }
        return res;
    }
}
