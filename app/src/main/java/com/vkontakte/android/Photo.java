package com.vkontakte.android;

import android.graphics.Rect;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;
import com.vkontakte.android.PhotoAttachment;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class Photo implements Parcelable {
    public static final Parcelable.Creator<Photo> CREATOR = new Parcelable.Creator<Photo>() { // from class: com.vkontakte.android.Photo.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public Photo createFromParcel(Parcel in) {
            return new Photo(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public Photo[] newArray(int size) {
            return new Photo[size];
        }
    };
    public String accessKey;
    public int albumID;
    public boolean canComment;
    public ArrayList<NewsComment> comments;
    public boolean commentsLoaded;
    public int date;
    public String descr;
    public String fullURL;
    public int id;
    public boolean infoLoaded;
    public boolean isLiked;
    public double lat;
    public ArrayList<String> likePhotos;
    public double lon;
    public int nComments;
    public int nLikes;
    public int nTags;
    public int ownerID;
    public String ownerName;
    public String ownerPhoto;
    public String placeAddress;
    public int postID;
    public ArrayList<Image> sizes;
    public ArrayList<PhotoTag> tags;
    public String thumbURL;
    public UserProfile user;
    public int userID;
    public Rect viewBounds;
    public int viewClipTop;

    public Photo() {
        this.infoLoaded = false;
        this.commentsLoaded = false;
        this.canComment = true;
        this.tags = new ArrayList<>();
        this.sizes = new ArrayList<>();
        this.comments = new ArrayList<>();
        this.lat = -9000.0d;
        this.lon = -9000.0d;
        this.likePhotos = new ArrayList<>();
    }

    public Photo(Parcel p) {
        this.infoLoaded = false;
        this.commentsLoaded = false;
        this.canComment = true;
        this.tags = new ArrayList<>();
        this.sizes = new ArrayList<>();
        this.comments = new ArrayList<>();
        this.lat = -9000.0d;
        this.lon = -9000.0d;
        this.likePhotos = new ArrayList<>();
        this.id = p.readInt();
        this.albumID = p.readInt();
        this.ownerID = p.readInt();
        this.userID = p.readInt();
        this.date = p.readInt();
        this.nLikes = p.readInt();
        this.nComments = p.readInt();
        this.nTags = p.readInt();
        this.infoLoaded = p.readInt() == 1;
        this.isLiked = p.readInt() == 1;
        this.canComment = p.readInt() == 1;
        this.thumbURL = p.readString();
        this.fullURL = p.readString();
        this.descr = p.readString();
        this.lat = p.readDouble();
        this.lon = p.readDouble();
        this.accessKey = p.readString();
        this.viewBounds = (Rect) p.readParcelable(ClassLoader.getSystemClassLoader());
        this.viewClipTop = p.readInt();
        this.postID = p.readInt();
        deserializeImages(p.readString());
    }

    public Photo(PhotoAttachment att) {
        this.infoLoaded = false;
        this.commentsLoaded = false;
        this.canComment = true;
        this.tags = new ArrayList<>();
        this.sizes = new ArrayList<>();
        this.comments = new ArrayList<>();
        this.lat = -9000.0d;
        this.lon = -9000.0d;
        this.likePhotos = new ArrayList<>();
        this.fullURL = att.srcBig;
        this.thumbURL = att.getThumbURL();
        this.albumID = att.aid;
        this.id = att.pid;
        this.ownerID = att.oid;
        this.userID = att.uid;
        this.date = att.date;
        this.descr = att.descr;
        this.accessKey = att.accessKey;
        this.sizes = new ArrayList<>();
        HashMap<String, PhotoAttachment.Image> sizes = att.images;
        Set<String> keys = sizes.keySet();
        for (String k : keys) {
            PhotoAttachment.Image im = sizes.get(k);
            Image p = new Image();
            p.height = im.height;
            p.width = im.width;
            p.type = im.type;
            p.url = im.url;
            this.sizes.add(p);
        }
        this.postID = att.postID;
        this.lat = att.lat;
        this.lon = att.lon;
    }

    public Photo(JSONObject obj) {
        this.infoLoaded = false;
        this.commentsLoaded = false;
        this.canComment = true;
        this.tags = new ArrayList<>();
        this.sizes = new ArrayList<>();
        this.comments = new ArrayList<>();
        this.lat = -9000.0d;
        this.lon = -9000.0d;
        this.likePhotos = new ArrayList<>();
        try {
            this.id = obj.optInt("id", obj.optInt("pid"));
            this.ownerID = obj.getInt("owner_id");
            this.albumID = obj.optInt("album_id");
            this.userID = obj.optInt("user_id", this.ownerID);
            if (this.userID == 100) {
                this.userID = this.ownerID;
            }
            this.descr = obj.optString("text", "");
            this.accessKey = obj.optString("access_key");
            this.date = obj.optInt("date", obj.optInt("created"));
            if (obj.has("comments") && obj.has("tags")) {
                this.infoLoaded = true;
                this.nComments = obj.getJSONObject("comments").getInt("count");
                this.nTags = obj.getJSONObject("tags").getInt("count");
            }
            if (obj.has("likes")) {
                this.nLikes = obj.getJSONObject("likes").getInt("count");
                this.isLiked = obj.getJSONObject("likes").getInt("user_likes") == 1;
            }
            this.canComment = obj.optInt("can_comment", 1) == 1;
            if (obj.has("sizes")) {
                JSONArray sizes = obj.getJSONArray("sizes");
                for (int i = 0; i < sizes.length(); i++) {
                    JSONObject size = sizes.getJSONObject(i);
                    Image img = new Image();
                    img.height = size.optInt("height", 0);
                    img.width = size.optInt("width", 0);
                    img.type = size.getString("type").charAt(0);
                    img.url = size.has("src") ? size.getString("src") : size.optString("url", "");
                    this.sizes.add(img);
                }
                if (this.sizes.size() > 0) {
                    Image largest = this.sizes.get(this.sizes.size() - 1);
                    this.fullURL = largest.url;
                    this.thumbURL = this.sizes.get(0).url;
                }
            } else {
                String[] sizeKeys = {"s", "m", "x", "o", "p", "q", "r", "y", "z"};
                String[] jsonKeys = {"photo_75", "photo_130", "photo_604", "photo_807", "photo_1280", "photo_2560", "photo_75", "photo_130", "photo_604"};
                for (int i = 0; i < sizeKeys.length && i < jsonKeys.length; i++) {
                    if (obj.has(jsonKeys[i])) {
                        String url = obj.optString(jsonKeys[i], "");
                        if (url.length() > 0) {
                            Image img = new Image();
                            img.type = sizeKeys[i].charAt(0);
                            img.url = url;
                            img.width = obj.optInt("width", 0);
                            img.height = obj.optInt("height", 0);
                            this.sizes.add(img);
                        }
                    }
                }
                if (this.sizes.size() > 0) {
                    Image largest = this.sizes.get(this.sizes.size() - 1);
                    this.fullURL = largest.url;
                    this.thumbURL = this.sizes.get(0).url;
                }
            }
            if (obj.has("lat") && obj.has("long")) {
                this.lat = obj.getDouble("lat");
                this.lon = obj.getDouble("long");
            }
            this.accessKey = obj.optString("access_key");
            this.postID = obj.optInt("post_id");
        } catch (Exception x) {
            Log.w("vk", "Error parsing photo!", x);
        }
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel p, int flags) {
        p.writeInt(this.id);
        p.writeInt(this.albumID);
        p.writeInt(this.ownerID);
        p.writeInt(this.userID);
        p.writeInt(this.date);
        p.writeInt(this.nLikes);
        p.writeInt(this.nComments);
        p.writeInt(this.nTags);
        p.writeInt(this.infoLoaded ? 1 : 0);
        p.writeInt(this.isLiked ? 1 : 0);
        p.writeInt(this.canComment ? 1 : 0);
        p.writeString(this.thumbURL);
        p.writeString(this.fullURL);
        p.writeString(this.descr);
        p.writeDouble(this.lat);
        p.writeDouble(this.lon);
        p.writeString(this.accessKey);
        p.writeParcelable(this.viewBounds, 0);
        p.writeInt(this.viewClipTop);
        p.writeInt(this.postID);
        p.writeString(serializeImages());
    }

    public static class Image {
        public int height;
        public char type;
        public String url;
        public int width;

        public String toString() {
            return "{" + this.type + ", " + this.width + "x" + this.height + ", " + this.url + "}";
        }
    }

    public Image getImage(char s) {
        for (Image im : this.sizes) {
            if (im.type == s) {
                return im;
            }
        }
        if (s == 's' || s == 'm' || s == 'x') {
            Image im2 = new Image();
            im2.type = s;
            im2.height = 1;
            im2.width = 1;
            im2.url = "";
            return im2;
        }
        return null;
    }

    public Image getImage(char[] sizes) {
        for (char c : sizes) {
            Image im = getImage(c);
            if (im != null) {
                return im;
            }
        }
        return null;
    }

    public Image getImage(char s, char fallback) {
        Image im = getImage(s);
        return im != null ? im : getImage(fallback);
    }

    public String serializeImages() {
        ArrayList<String> ss = new ArrayList<>();
        for (Image im : this.sizes) {
            ss.add(im.type + "^" + im.url + "^" + im.width + "^" + im.height);
        }
        return TextUtils.join("$", ss);
    }

    public void deserializeImages(String s) {
        try {
            String[] ss = s.split("\\$");
            String srcX = null;
            String srcY = null;
            for (String p : ss) {
                String[] pp = p.split("\\^");
                Image im = new Image();
                im.type = pp[0].charAt(0);
                im.url = pp[1];
                im.width = Integer.parseInt(pp[2]);
                im.height = Integer.parseInt(pp[3]);
                this.sizes.add(im);
                if (im.type == 'm') {
                    this.thumbURL = im.url;
                }
                if (im.type == 'x') {
                    srcX = im.url;
                }
                if (im.type == 'y') {
                    srcY = im.url;
                }
            }
            if (Global.displayDensity > 1.0f || Global.isTablet) {
                if (srcY == null) {
                    srcY = srcX;
                }
                this.fullURL = srcY;
                return;
            }
            this.fullURL = srcX;
        } catch (Exception e) {
        }
    }
}
