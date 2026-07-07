package com.vkontakte.android.ui.imageloader;

import android.graphics.Bitmap;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class MergeImageLoaderAdapter implements ListImageLoaderAdapter {
    private ArrayList<ListImageLoaderAdapter> pieces = new ArrayList<>();

    public void addAdapter(ListImageLoaderAdapter adapter) {
        this.pieces.add(adapter);
    }

    @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
    public int getCount() {
        int total = 0;
        for (ListImageLoaderAdapter piece : this.pieces) {
            total += piece.getCount();
        }
        return total;
    }

    @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
    public int getImageCountForItem(int position) {
        for (ListImageLoaderAdapter piece : this.pieces) {
            int size = piece.getCount();
            if (position < size) {
                return piece.getImageCountForItem(position);
            }
            position -= size;
        }
        return 0;
    }

    @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
    public String getImageURL(int position, int image) {
        for (ListImageLoaderAdapter piece : this.pieces) {
            int size = piece.getCount();
            if (position < size) {
                return piece.getImageURL(position, image);
            }
            position -= size;
        }
        return null;
    }

    @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
    public void imageLoaded(int position, int image, Bitmap bitmap) {
        for (ListImageLoaderAdapter piece : this.pieces) {
            int size = piece.getCount();
            if (position < size) {
                piece.imageLoaded(position, image, bitmap);
                return;
            }
            position -= size;
        }
    }
}
