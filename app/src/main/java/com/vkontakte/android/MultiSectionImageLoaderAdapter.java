package com.vkontakte.android;

import android.graphics.Bitmap;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;

/* JADX INFO: loaded from: classes.dex */
public abstract class MultiSectionImageLoaderAdapter implements ListImageLoaderAdapter {
    public abstract int getImageCountForItem(int i, int i2);

    public abstract String getImageURL(int i, int i2, int i3);

    public abstract int getItemCount(int i);

    public abstract int getSectionCount();

    public abstract boolean isSectionHeaderVisible(int i);

    private int[] resolveIndex(int item) {
        int prevIdx;
        int[] result = new int[2];
        int ns = getSectionCount();
        int idx = 0;
        int i = 0;
        while (true) {
            if (i >= ns) {
                break;
            }
            if (isSectionHeaderVisible(i)) {
                if (idx == item) {
                    result[0] = i;
                    result[1] = -1;
                    break;
                }
                idx++;
                prevIdx = idx;
                idx += getItemCount(i);
                if (item >= prevIdx && item < idx) {
                    result[0] = i;
                    result[1] = item - prevIdx;
                    break;
                }
                i++;
            } else {
                prevIdx = idx;
                idx += getItemCount(i);
                if (item >= idx || prevIdx == idx) {
                    i++;
                } else {
                    result[0] = i;
                    result[1] = item - prevIdx;
                    break;
                }
            }
        }
        return result;
    }

    @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
    public int getCount() {
        int ns = getSectionCount();
        int cnt = 0;
        for (int i = 0; i < ns; i++) {
            if (isSectionHeaderVisible(i)) {
                cnt++;
            }
            cnt += getItemCount(i);
        }
        return cnt;
    }

    @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
    public int getImageCountForItem(int item) {
        int[] s = resolveIndex(item);
        if (s[1] == -1) {
            return 0;
        }
        return getImageCountForItem(s[0], s[1]);
    }

    @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
    public String getImageURL(int item, int image) {
        int[] s = resolveIndex(item);
        return getImageURL(s[0], s[1], image);
    }

    @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
    public void imageLoaded(int item, int image, Bitmap bitmap) {
        int[] s = resolveIndex(item);
        imageLoaded(s[0], s[1], image, bitmap);
    }

    public int getSectionHeadersCount() {
        int c = 0;
        int sc = getSectionCount();
        for (int i = 0; i < sc; i++) {
            if (isSectionHeaderVisible(i)) {
                c++;
            }
        }
        return c;
    }

    public void imageLoaded(int section, int item, int image, Bitmap bitmap) {
    }
}
