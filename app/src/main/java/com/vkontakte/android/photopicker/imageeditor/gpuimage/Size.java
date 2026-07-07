package com.vkontakte.android.photopicker.imageeditor.gpuimage;

/* JADX INFO: loaded from: classes.dex */
public class Size {
    public int height;
    public int width;

    public Size(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Size size = (Size) o;
        return this.height == size.height && this.width == size.width;
    }

    public int hashCode() {
        int result = this.width;
        return (result * 31) + this.height;
    }
}
