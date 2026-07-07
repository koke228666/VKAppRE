package com.vkontakte.android.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import com.vkontakte.android.Log;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class RecentItemStore {
    private static final int ITERATION_LEN = 5;
    private Context context;
    private boolean countUses;
    private int maxItems;
    private String prefsName;
    private HashMap<Long, Float> useCounts = new HashMap<>();
    private ArrayList<Long> items = new ArrayList<>();

    public RecentItemStore(Context c, String name, int max, boolean count) {
        this.countUses = true;
        this.context = c;
        this.prefsName = name;
        this.maxItems = max;
        this.countUses = count;
    }

    public void add(long c) {
        if (this.countUses) {
            int updateCount = this.context.getSharedPreferences("emoji", 0).getInt("update_count_" + this.prefsName, 0) + 1;
            this.context.getSharedPreferences("emoji", 0).edit().putInt("update_count_" + this.prefsName, updateCount).commit();
            if (updateCount > 0 && updateCount % 5 == 0) {
                Set<Long> keys = this.useCounts.keySet();
                Iterator<Long> it2 = keys.iterator();
                while (it2.hasNext()) {
                    long key = it2.next().longValue();
                    this.useCounts.put(Long.valueOf(key), Float.valueOf(this.useCounts.get(Long.valueOf(key)).floatValue() / 1.3f));
                }
            }
            if (!this.useCounts.containsKey(Long.valueOf(c))) {
                this.useCounts.put(Long.valueOf(c), Float.valueOf(1.0f));
            } else {
                this.useCounts.put(Long.valueOf(c), Float.valueOf(this.useCounts.get(Long.valueOf(c)).floatValue() + 1.0f));
            }
        }
        this.items.remove(Long.valueOf(c));
        this.items.add(0, Long.valueOf(c));
        save();
    }

    public long[] update() {
        long[] data;
        if (this.countUses) {
            ArrayList<RecentItem> r = new ArrayList<>();
            Set<Long> keys = this.useCounts.keySet();
            Iterator<Long> it2 = keys.iterator();
            while (it2.hasNext()) {
                long key = it2.next().longValue();
                RecentItem i = new RecentItem();
                i.code = key;
                i.count = this.useCounts.get(Long.valueOf(key)).floatValue();
                r.add(i);
            }
            Collections.sort(r, new Comparator<RecentItem>() { // from class: com.vkontakte.android.data.RecentItemStore.1
                @Override // java.util.Comparator
                public int compare(RecentItem lhs, RecentItem rhs) {
                    if (lhs.count == rhs.count) {
                        return 0;
                    }
                    return lhs.count > rhs.count ? -1 : 1;
                }
            });
            data = new long[r.size()];
            for (int i2 = 0; i2 < r.size(); i2++) {
                data[i2] = r.get(i2).code;
            }
        } else {
            data = new long[this.items.size()];
            for (int i3 = 0; i3 < data.length; i3++) {
                data[i3] = this.items.get(i3).longValue();
            }
        }
        return data;
    }

    private void save() {
        ArrayList arrayList = new ArrayList<>();
        if (this.countUses) {
            Set<Long> keys = this.useCounts.keySet();
            int i = 0;
            Iterator<Long> it2 = keys.iterator();
            while (it2.hasNext()) {
                long key = it2.next().longValue();
                if (i >= 50) {
                    break;
                }
                arrayList.add(this.useCounts.get(Long.valueOf(key)) + "\t" + key);
                i++;
            }
        }
        SharedPreferences prefs = this.context.getSharedPreferences("emoji", 0);
        SharedPreferences.Editor editorEdit = prefs.edit();
        String str = this.prefsName;
        if (!this.countUses) {
            arrayList = this.items;
        }
        editorEdit.putString(str, TextUtils.join(",", arrayList)).commit();
    }

    public long[] load() {
        String r = this.context.getSharedPreferences("emoji", 0).getString(this.prefsName, "");
        if (r != null && r.length() > 0 && r.contains("\t")) {
            List<String> sp = Arrays.asList(r.split(","));
            Collections.sort(sp);
            Collections.reverse(sp);
            long[] data = new long[sp.size()];
            this.useCounts.clear();
            int i = 0;
            for (String s : sp) {
                String[] ss = s.split("\t");
                long code = Long.parseLong(ss[1]);
                if (ss.length > 1) {
                    float count = Float.parseFloat(ss[0]);
                    this.useCounts.put(Long.valueOf(code), Float.valueOf(count));
                }
                this.items.add(Long.valueOf(code));
                data[i] = code;
                i++;
            }
        }
        if (!this.countUses) {
            try {
                this.items.clear();
                for (String s2 : Arrays.asList(r.split(","))) {
                    this.items.add(Long.valueOf(Long.parseLong(s2)));
                }
                Log.i("vk", "LOADED " + this.items);
            } catch (Exception x) {
                Log.w("vk", x);
            }
        }
        return update();
    }

    private class RecentItem {
        long code;
        float count;

        private RecentItem() {
        }
    }
}
