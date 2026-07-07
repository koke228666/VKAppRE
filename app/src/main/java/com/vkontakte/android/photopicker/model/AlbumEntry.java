package com.vkontakte.android.photopicker.model;

import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class AlbumEntry {
    private final int bucketId;
    private final String bucketName;
    private ImageEntry bucketPreview;
    private final ArrayList<ImageEntry> bucketImages = new ArrayList<>();
    private boolean isCameraBucket = false;

    public AlbumEntry(int id, String name, ImageEntry preview) {
        this.bucketId = id;
        this.bucketName = name;
        this.bucketPreview = preview;
    }

    public int getId() {
        return this.bucketId;
    }

    public String getName() {
        return this.bucketName;
    }

    public ImageEntry getPreview() {
        return this.bucketPreview;
    }

    public int getImagesCount() {
        if (this.bucketImages == null) {
            return 0;
        }
        return this.bucketImages.size();
    }

    public boolean isCameraBucket() {
        return this.isCameraBucket;
    }

    public void setCameraBucket(boolean isCameraBucket) {
        this.isCameraBucket = isCameraBucket;
    }

    public void setBucketPreview(ImageEntry bucketPreview) {
        this.bucketPreview = bucketPreview;
    }

    public ArrayList<ImageEntry> getBucketImages() {
        return this.bucketImages;
    }

    public void addImage(ImageEntry imageEntry) {
        this.bucketImages.add(imageEntry);
    }

    public void addImageToBeginning(ImageEntry imageEntry) {
        this.bucketImages.add(0, imageEntry);
    }

    public String toString() {
        return "AlbumEntry{bucketId=" + this.bucketId + ", bucketName='" + this.bucketName + "', bucketPreview=" + this.bucketPreview + ", isCameraBucket=" + this.isCameraBucket + ", bucketImages=" + this.bucketImages + '}';
    }
}
