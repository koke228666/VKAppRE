package com.vkontakte.android;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.Html;
import android.text.Spannable;
import android.text.TextPaint;
import android.text.style.ForegroundColorSpan;
import android.text.style.URLSpan;
import android.util.DisplayMetrics;
import com.google.android.gms.plus.PlusShare;
import com.vkontakte.android.PhotoAttachment;
import com.vkontakte.android.api.APIUtils;
import com.vkontakte.android.api.JSONArrayWithCount;
import com.vkontakte.android.data.Groups;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class NewsEntry implements Parcelable {
    public static final int A_AD = 18;
    public static final int A_ALBUM = 13;
    public static final int A_APP = 8;
    public static final int A_AUDIO = 3;
    public static final int A_DOCUMENT = 9;
    public static final int A_GEO = 10;
    public static final int A_GIFT = 19;
    public static final int A_GRAFFITI = 6;
    public static final int A_LINK = 5;
    public static final int A_NOTE = 7;
    public static final int A_PENDING_PHOTO = 14;
    public static final int A_PHOTO = 1;
    public static final int A_POLL = 4;
    public static final int A_POST = 12;
    public static final int A_REPOST = 17;
    public static final int A_SIGNATURE = 15;
    public static final int A_STICKER = 16;
    public static final int A_VIDEO = 2;
    public static final int A_WIKI = 11;
    public static final Parcelable.Creator<NewsEntry> CREATOR = new Parcelable.Creator<NewsEntry>() { // from class: com.vkontakte.android.NewsEntry.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public NewsEntry createFromParcel(Parcel in) {
            return new NewsEntry(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public NewsEntry[] newArray(int size) {
            return new NewsEntry[size];
        }
    };
    public static final int FLAG_CAN_COMMENT = 2;
    public static final int FLAG_CAN_DELETE = 64;
    public static final int FLAG_CAN_EDIT = 128;
    public static final int FLAG_CAN_FIX = 65536;
    public static final int FLAG_CAN_RETWEET = 1;
    public static final int FLAG_DELETED_PROFILE = 32768;
    public static final int FLAG_EXPORT_FACEBOOK = 16384;
    public static final int FLAG_EXPORT_TWITTER = 8192;
    public static final int FLAG_FIXED = 1024;
    public static final int FLAG_FRIENDS_ONLY = 512;
    public static final int FLAG_GRAY_FIRST_LINE = 256;
    public static final int FLAG_GRAY_TEXT = 16;
    public static final int FLAG_IS_RETWEET = 32;
    public static final int FLAG_LIKED = 8;
    public static final int FLAG_POSTPONED = 2048;
    public static final int FLAG_RETWEETED = 4;
    public static final int FLAG_SUGGESTED = 4096;
    public static final int PLATFORM_ANDROID = 2;
    public static final int PLATFORM_INSTAGRAM = 8;
    public static final int PLATFORM_IPAD = 4;
    public static final int PLATFORM_IPHONE = 3;
    public static final int PLATFORM_MOBILE_SITE = 1;
    public static final int PLATFORM_OTHER_APP = 7;
    public static final int PLATFORM_SITE = 0;
    public static final int PLATFORM_WINDOWS = 6;
    public static final int PLATFORM_WINPHONE = 5;
    public static final int TYPE_AD = 11;
    public static final int TYPE_ADDED_PHOTO = 6;
    public static final int TYPE_AUDIO = 10;
    public static final int TYPE_BIRTHDAY = 8;
    public static final int TYPE_COMMENT = 5;
    public static final int TYPE_NOTE = 3;
    public static final int TYPE_PHOTO = 1;
    public static final int TYPE_POST = 0;
    public static final int TYPE_TAGGED_PHOTO = 7;
    public static final int TYPE_TOPIC = 4;
    public static final int TYPE_VIDEO = 2;
    public static final int TYPE_WALL_PHOTO = 9;
    public String attachTitle;
    public int attachType;
    public ArrayList<Attachment> attachments;
    public int createdBy;
    public CharSequence displayablePreviewText;
    public CharSequence displayableRetweetText;
    public Bundle extra;
    public boolean f;
    public int flags;
    public String lastComment;
    public int lastCommentTime;
    public String lastCommentUserName;
    public String lastCommentUserPhoto;
    public int numComments;
    public int numLikes;
    public int numRetweets;
    public int ownerID;
    public int platform;
    public int postID;
    public ArrayList<Attachment> repostAttachments;
    public int retweetOrigId;
    public int retweetOrigTime;
    public String retweetText;
    public int retweetType;
    public int retweetUID;
    public String retweetUserName;
    public String retweetUserPhoto;
    public String text;
    public int time;
    public int type;
    public int userID;
    public String userName;
    public String userPhotoURL;

    public NewsEntry() {
        this.userName = "UNKNOWN";
        this.type = 0;
        this.text = "";
        this.retweetText = "";
        this.attachType = 0;
        this.attachments = new ArrayList<>();
        this.repostAttachments = new ArrayList<>();
        this.flags = 0;
        this.numRetweets = 0;
        this.extra = new Bundle();
        this.lastComment = null;
    }

    public NewsEntry(NewsEntry e) {
        this.userName = "UNKNOWN";
        this.type = 0;
        this.text = "";
        this.retweetText = "";
        this.attachType = 0;
        this.attachments = new ArrayList<>();
        this.repostAttachments = new ArrayList<>();
        this.flags = 0;
        this.numRetweets = 0;
        this.extra = new Bundle();
        this.lastComment = null;
        this.userName = e.userName;
        this.userID = e.userID;
        this.ownerID = e.ownerID;
        this.postID = e.postID;
        this.type = e.type;
        this.text = e.text;
        this.displayablePreviewText = e.displayablePreviewText;
        this.time = e.time;
        this.numComments = e.numComments;
        this.retweetUID = e.retweetUID;
        this.retweetUserName = e.retweetUserName;
        this.retweetUserPhoto = e.retweetUserPhoto;
        this.retweetOrigTime = e.retweetOrigTime;
        this.retweetOrigId = e.retweetOrigId;
        this.retweetType = e.retweetType;
        this.numLikes = e.numLikes;
        this.userPhotoURL = e.userPhotoURL;
        this.attachments.addAll(e.attachments);
        this.flags = e.flags;
        this.type = e.type;
        this.retweetText = e.retweetText;
        this.displayableRetweetText = e.displayableRetweetText;
        this.platform = e.platform;
    }

    public NewsEntry(JSONObject item, HashMap<Integer, String> names, HashMap<Integer, String> photos) throws JSONException {
        this(item, names, photos, null);
    }

    public NewsEntry(JSONObject item, HashMap<Integer, String> names, HashMap<Integer, String> photos, HashMap<Integer, Boolean> f) throws JSONException {
        JSONArray atts;
        this.userName = "UNKNOWN";
        this.type = 0;
        this.text = "";
        this.retweetText = "";
        this.attachType = 0;
        this.attachments = new ArrayList<>();
        this.repostAttachments = new ArrayList<>();
        this.flags = 0;
        this.numRetweets = 0;
        this.extra = new Bundle();
        this.lastComment = null;
        try {
            if (item.has("type")) {
                if (item.getString("type").equals("topic")) {
                    this.type = 4;
                }
                if (item.getString("type").equals("photo")) {
                    this.type = 1;
                }
                if (item.getString("type").equals("video")) {
                    this.type = 2;
                }
                if (item.getString("type").equals("note")) {
                    this.type = 3;
                }
                if (item.getString("type").equals("photo") && item.has("photos")) {
                    this.type = 6;
                }
                if (item.getString("type").equals("wall_photo") && item.has("photos")) {
                    this.type = 9;
                }
                if (item.getString("type").equals("photo_tag")) {
                    this.type = 7;
                }
            }
            this.flags |= this.type << 24;
            int posterID = item.optInt(item.has("from_id") ? "from_id" : "owner_id", item.optInt("source_id"));
            this.userName = names.get(Integer.valueOf(posterID));
            this.userPhotoURL = photos.get(Integer.valueOf(posterID));
            this.userID = posterID;
            this.ownerID = item.optInt("owner_id", item.optInt("to_id", item.optInt("source_id", this.userID)));
            if (item.has("text")) {
                if (this.type != 4) {
                    this.text = item.getString("text");
                } else {
                    this.text = item.getString("text");
                }
                if (item.has("copy_comment_id")) {
                    this.text = VKApplication.context.getResources().getString(R.string.wall_comment_repost, Integer.valueOf(item.getInt("copy_owner_id")), Integer.valueOf(item.getInt("copy_post_id"))) + "\n\n" + this.text;
                }
            }
            if (item.has("attachments") && (atts = item.optJSONArray("attachments")) != null && atts.length() > 0) {
                for (int i = 0; i < Math.min(atts.length(), 10); i++) {
                    Attachment att = Attachment.parse(atts.getJSONObject(i));
                    if (att != null) {
                        this.attachments.add(att);
                    }
                    if (att instanceof AlbumAttachment) {
                    }
                }
                Attachment.sort(this.attachments);
            }
            this.postID = item.optInt("id", item.optInt("post_id", -1));
            if (item.has("comments") && !item.getJSONObject("comments").isNull("count")) {
                this.numComments = item.getJSONObject("comments").getInt("count");
            }
            if (item.has("comments") && item.getJSONObject("comments").optInt("can_post", 1) == 1) {
                this.flags |= 2;
            }
            if (!item.has("comments")) {
                this.flags |= 2;
            }
            if (item.has("reposts") && item.getJSONObject("reposts").optInt("user_reposted", 0) == 1 && this.ownerID != Global.uid && this.ownerID == this.userID) {
                this.flags |= 4;
            }
            if (item.has("reposts")) {
                this.numRetweets = item.getJSONObject("reposts").optInt("count");
            }
            if ((item.has("likes") && item.getJSONObject("likes").optInt("can_publish", 0) == 1) || (item.has("reposts") && item.getJSONObject("reposts").optInt("user_reposted") == 1)) {
                this.flags |= 1;
            }
            if (item.has("likes") && !item.getJSONObject("likes").isNull("count")) {
                this.numLikes = item.getJSONObject("likes").getInt("count");
            }
            if (item.has("likes") && item.getJSONObject("likes").optInt("user_likes") == 1) {
                this.flags |= 8;
            }
            if (item.optInt("can_edit", 0) == 1) {
                this.flags |= 128;
            }
            if (item.optInt("can_delete", 0) == 1) {
                this.flags |= 64;
            }
            if (item.optInt("friends_only") == 1) {
                this.flags |= 512;
            }
            if (item.optInt("can_pin") == 1) {
                this.flags |= 65536;
            }
            if (item.optInt("is_pinned") == 1 || item.optInt("fixed") == 1) {
                this.flags |= 1024;
            }
            if (item.has("post_type")) {
                String ptype = item.getString("post_type");
                if ("reply".equals(ptype)) {
                    this.type = 5;
                    if (item.has("post_id")) {
                        this.extra.putInt("parent_post", item.getInt("post_id"));
                    }
                }
            }
            if (this.type == 1) {
                this.attachments.add(new PhotoAttachment(new Photo(item)));
            }
            if (this.type == 2) {
                this.attachments.add(new VideoAttachment(item.getString("text"), item.optString("photo_320", item.optString("photo_130")), this.ownerID, this.postID, item.optInt("duration")));
            }
            if (item.has("geo")) {
                JSONObject geo = item.getJSONObject("geo");
                this.attachments.add(Attachment.parseGeo(geo));
            }
            boolean ff = f != null && f.containsKey(Integer.valueOf(this.ownerID)) && f.get(Integer.valueOf(this.ownerID)).booleanValue();
            if (item.has("post_source")) {
                JSONObject source = item.getJSONObject("post_source");
                setInfoFromPostSource(source, ff);
            }
            if (item.has("photos") || item.has("photo_tags")) {
                this.f = ff;
                JSONArrayWithCount jc = APIUtils.unwrapArray(item, (this.type == 6 || this.type == 9) ? "photos" : "photo_tags");
                JSONArray ph = jc.array;
                if (this.type == 6) {
                    String quantityString = VKApplication.context.getResources().getQuantityString(ff ? R.plurals.news_added_photo_f : R.plurals.news_added_photo_m, jc.count, Integer.valueOf(jc.count));
                    this.text = quantityString;
                    this.displayablePreviewText = quantityString;
                } else {
                    String quantityString2 = VKApplication.context.getResources().getQuantityString(ff ? R.plurals.news_tagged_photo_f : R.plurals.news_tagged_photo_m, jc.count, Integer.valueOf(jc.count));
                    this.text = quantityString2;
                    this.displayablePreviewText = quantityString2;
                }
                this.postID = jc.count;
                for (int i2 = 0; i2 < ph.length(); i2++) {
                    JSONObject photo = ph.getJSONObject(i2);
                    this.attachments.add(new PhotoAttachment(new Photo(photo)));
                }
                this.flags |= 16;
            }
            if (item.has("copy_history") && item.optJSONArray("copy_history") != null && item.getJSONArray("copy_history").length() > 0) {
                JSONObject origPost = item.getJSONArray("copy_history").getJSONObject(0);
                this.retweetText = item.getString("text");
                this.displayableRetweetText = LinkParser.truncatePost(LinkParser.parseLinks(this.retweetText));
                if (this.displayableRetweetText != null && this.displayableRetweetText.length() > 0) {
                    this.displayableRetweetText = Global.replaceEmoji(this.displayableRetweetText);
                }
                this.text = origPost.getString("text");
                this.repostAttachments = this.attachments;
                this.attachments = new ArrayList<>();
                JSONArray jatts = origPost.optJSONArray("attachments");
                if (jatts != null) {
                    for (int i3 = 0; i3 < jatts.length(); i3++) {
                        Attachment att2 = Attachment.parse(jatts.getJSONObject(i3));
                        if (att2 != null) {
                            this.attachments.add(att2);
                        }
                    }
                }
                if (origPost.has("geo")) {
                    JSONObject geo2 = origPost.getJSONObject("geo");
                    this.attachments.add(Attachment.parseGeo(geo2));
                }
                Attachment.sort(this.attachments);
                this.retweetUID = origPost.optInt("owner_id");
                this.flags |= 32;
                this.retweetUserName = names.containsKey(Integer.valueOf(this.retweetUID)) ? names.get(Integer.valueOf(this.retweetUID)) : "DELETED";
                this.retweetUserPhoto = photos.get(Integer.valueOf(this.retweetUID));
                this.retweetOrigId = origPost.optInt("id");
                this.retweetOrigTime = origPost.optInt("date", 0);
                if ("reply".equals(origPost.optString("post_type"))) {
                    this.retweetType = 5;
                    this.retweetOrigId = origPost.getInt("reply_post_id");
                    int commentUid = origPost.getInt("from_id");
                    this.retweetUserName = names.get(Integer.valueOf(commentUid));
                    this.retweetUserPhoto = photos.get(Integer.valueOf(commentUid));
                }
                if ("photo".equals(origPost.optString("post_type"))) {
                    this.retweetType = 1;
                }
                if ("video".equals(origPost.optString("post_type"))) {
                    this.retweetType = 2;
                }
                if (item.getJSONArray("copy_history").length() > 1) {
                    JSONObject repost = item.getJSONArray("copy_history").getJSONObject(1);
                    int oid = repost.getInt("owner_id");
                    if ("reply".equals(repost.optString("post_type"))) {
                        int oid2 = repost.getInt("from_id");
                        this.attachments.add(new RepostAttachment(repost.getInt("owner_id"), repost.getInt("reply_post_id"), repost.getInt("date"), names.containsKey(Integer.valueOf(oid2)) ? names.get(Integer.valueOf(oid2)) : "DELETED", photos.containsKey(Integer.valueOf(oid2)) ? photos.get(Integer.valueOf(oid2)) : "http://openvk.xyz/images/question_a.gif", 5));
                    } else {
                        this.attachments.add(new RepostAttachment(oid, repost.getInt("id"), repost.getInt("date"), names.containsKey(Integer.valueOf(oid)) ? names.get(Integer.valueOf(oid)) : "DELETED", photos.containsKey(Integer.valueOf(oid)) ? photos.get(Integer.valueOf(oid)) : "http://openvk.xyz/images/question_a.gif", 0));
                    }
                }
                if (origPost.has("post_source")) {
                    JSONObject source2 = origPost.getJSONObject("post_source");
                    setInfoFromPostSource(source2, ff);
                }
            }
            if (this.text != null) {
                if (this.type == 4) {
                    this.displayablePreviewText = stripUnderlines((Spannable) Html.fromHtml(VKApplication.context.getResources().getString(R.string.feed_comments_topic) + " <a href='http://openvk.xyz'>" + this.text + "</a>"));
                    this.flags |= 16;
                } else {
                    this.displayablePreviewText = Global.replaceEmoji(LinkParser.truncatePost(LinkParser.parseLinks(this.text)));
                }
            }
            this.time = item.optInt("date");
            if (item.has("comments") && item.getJSONObject("comments").has("list")) {
                JSONArray lca = item.getJSONObject("comments").getJSONArray("list");
                JSONObject lc = lca.getJSONObject(lca.length() - 1);
                this.lastComment = lc.getString("text");
                if (this.type == 4) {
                    this.lastComment = this.lastComment.replaceAll("\\[(id|club)(\\d+):bp-(\\d+)_(\\d+)\\|([^\\]]+)\\]", "$5");
                } else {
                    this.lastComment = this.lastComment.replaceAll("\\[(id|club)(\\d+)\\|([^\\]]+)\\]", "$3");
                }
                this.lastCommentUserName = names.get(Integer.valueOf(lc.getInt("from_id")));
                this.lastCommentUserPhoto = photos.get(Integer.valueOf(lc.getInt("from_id")));
                this.lastCommentTime = lc.getInt("date");
                if (this.lastComment.length() == 0 && lc.has("attachments")) {
                    this.lastComment = VKApplication.context.getString(R.string.attachment);
                }
            }
            layoutThumbs();
            if (item.has("signer_id")) {
                SignatureLinkAttachment la = new SignatureLinkAttachment("http://vkontakte.ru/id" + item.getInt("signer_id"), names.get(Integer.valueOf(item.getInt("signer_id"))));
                this.attachments.add(la);
            }
            if (item.optInt("final_post") == 1) {
                this.flags |= 32768;
            }
            if (item.has("reply_owner_id")) {
                LinkAttachment la2 = new LinkAttachment("http://vkontakte.ru/wall" + item.getInt("reply_owner_id") + "_" + item.getInt("reply_post_id"), VKApplication.context.getResources().getString(R.string.wall_post_reply), "");
                this.attachments.add(la2);
            }
            if (this.ownerID < 0) {
                if ((Groups.getAdminLevel(-this.ownerID) >= 1 && this.userID > 0) || Groups.getAdminLevel(-this.ownerID) >= 2) {
                    this.flags |= 64;
                }
                this.createdBy = item.optInt("created_by");
            }
            if ("postpone".equals(item.optString("post_type"))) {
                this.flags |= 2048;
                if (item.optInt("twitter_export") == 1) {
                    this.flags |= 8192;
                }
                if (item.optInt("facebook_export") == 1) {
                    this.flags |= 16384;
                }
            }
            if ("suggest".equals(item.optString("post_type"))) {
                this.flags |= 4096;
            }
        } catch (Exception x) {
            Log.w("vk", x);
            Log.i("vk", item.toString());
            if (this.text == null) {
                this.text = "";
            }
            this.text += VKApplication.context.getResources().getString(R.string.error) + "\n" + x.getClass().getSimpleName() + ": " + x.getMessage();
            this.displayablePreviewText = this.text;
        }
    }

    private void setInfoFromPostSource(JSONObject source, boolean ff) throws JSONException {
        if (source.has("data") && "profile_photo".equals(source.optString("data"))) {
            if (this.ownerID < 0) {
                this.text = VKApplication.context.getResources().getString(R.string.updated_profile_photo_g);
            } else {
                this.text = VKApplication.context.getResources().getString(ff ? R.string.updated_profile_photo_f : R.string.updated_profile_photo_m);
            }
            this.displayablePreviewText = this.text;
            this.flags |= 16;
        }
        String ptype = source.optString("type");
        if ("api".equals(ptype)) {
            String jplatform = source.optString("platform");
            if ("android".equals(jplatform)) {
                this.platform = 2;
                return;
            }
            if ("iphone".equals(jplatform)) {
                this.platform = 3;
                return;
            }
            if ("ipad".equals(jplatform)) {
                this.platform = 4;
                return;
            }
            if ("wphone".equals(jplatform)) {
                this.platform = 5;
                return;
            }
            if ("windows".equals(jplatform)) {
                this.platform = 6;
                return;
            }
            if ("instagram".equals(jplatform)) {
                this.platform = 8;
                if (source.has("url")) {
                    this.extra.putString("post_source_url", source.getString("url"));
                }
                if (this.attachments.size() > 0 && (this.attachments.get(this.attachments.size() - 1) instanceof GeoAttachment)) {
                    ((GeoAttachment) this.attachments.get(this.attachments.size() - 1)).style = 1;
                    return;
                }
                return;
            }
            this.platform = 7;
        }
    }

    public static NewsEntry parsePhoto(JSONObject photo) throws Exception {
        NewsEntry e = new NewsEntry();
        e.type = 1;
        e.postID = photo.getInt(photo.has("id") ? "id" : "pid");
        e.ownerID = photo.getInt("owner_id");
        e.text = photo.optString("text");
        e.time = photo.getInt("date");
        if (photo.has("likes")) {
            e.numLikes = photo.getJSONObject("likes").getInt("count");
            if (photo.getJSONObject("likes").getInt("user_likes") == 1) {
                e.flags |= 8;
            }
        }
        e.flags |= 2;
        e.attachments.add(new PhotoAttachment(new Photo(photo)));
        return e;
    }

    public static NewsEntry parseVideo(JSONObject video) throws Exception {
        NewsEntry e = new NewsEntry();
        e.type = 2;
        e.postID = video.getInt(video.has("id") ? "id" : "vid");
        int i = video.getInt("owner_id");
        e.userID = i;
        e.ownerID = i;
        e.time = video.getInt("date");
        e.attachments.add(new VideoAttachment(video.getString("title"), video.optString("photo_320", video.optString("image")), video.getInt("owner_id"), video.getInt(video.has("id") ? "id" : "vid"), video.getInt("duration")));
        return e;
    }

    public static NewsEntry parseTopic(JSONObject topic) throws Exception {
        NewsEntry e = new NewsEntry();
        e.type = 4;
        e.text = topic.getString("title");
        e.postID = topic.getInt("id");
        int i = topic.getInt("owner_id");
        e.userID = i;
        e.ownerID = i;
        return e;
    }

    public static NewsEntry parseAd(JSONObject obj) throws Exception {
        AdAttachment ad;
        String url;
        String url2;
        JSONObject o = obj.getJSONArray("ads").getJSONObject(0);
        if (!"app".equals(o.getString("type"))) {
            return null;
        }
        JSONArray stoplist = new JSONArray(VKApplication.context.getSharedPreferences(null, 0).getString("ads_stoplist", "[]"));
        NewsEntry e = new NewsEntry();
        e.type = 11;
        e.postID = obj.getInt("ads_id1");
        e.ownerID = obj.getInt("ads_id2");
        String string = o.getString(PlusShare.KEY_CONTENT_DEEP_LINK_METADATA_DESCRIPTION);
        e.text = string;
        e.displayablePreviewText = string;
        for (int i = 0; i < stoplist.length(); i++) {
            try {
                if (e.text.matches(stoplist.getString(i))) {
                    Log.e("vk", "Skipping bad ad: stoplist entry " + stoplist.getString(i) + " matched");
                    return null;
                }
                continue;
            } catch (Exception e2) {
            }
        }
        e.userPhotoURL = o.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
        e.userName = o.getString("title");
        e.retweetUserName = o.getString("genre");
        e.retweetOrigTime = o.optInt("time_to_live");
        if (e.retweetOrigTime != 0 && e.retweetOrigTime < 2592000) {
            e.retweetOrigTime += TimeUtils.getCurrentTime();
        }
        if (obj.has("ads_debug")) {
            e.extra.putString("ads_debug", obj.getString("ads_debug"));
        }
        HashMap<String, PhotoAttachment.Image> images = new HashMap<>();
        JSONArray sizes = o.getJSONArray("photo_main");
        for (int i2 = 0; i2 < sizes.length(); i2++) {
            JSONObject ji = sizes.getJSONObject(i2);
            PhotoAttachment.Image img = new PhotoAttachment.Image();
            img.width = ji.getInt("width");
            img.height = ji.getInt("height");
            img.type = ji.getString("type").charAt(0);
            img.url = ji.getString("src");
            images.put(img.type + "", img);
        }
        PhotoAttachment ph = new PhotoAttachment(images, 0, 0, 0, "");
        e.attachments.add(ph);
        ad = new AdAttachment();
        ad.buttonText = o.getString("button");
        ad.followers = o.getString("followers");
        ad.link = o.getString("link_url");
        switch (o.optString("link_url_target")) {
            case "internal_hidden":
                ad.linkTarget = 1;
                break;
            case "internal":
                ad.linkTarget = 2;
                break;
            case "external":
            default:
                ad.linkTarget = 0;
                break;
        }
        ad.rating = (float) o.optDouble("rating");
        ad.buttonTextInstalled = o.optString("button_open");
        ad.data = o.getString("ad_data");
        ad.dataImpression = o.getString("ad_data_impression");
        if (o.has("android_app")) {
            ad.appPackage = o.getJSONObject("android_app").getString("app_id");
            ad.deepLink = o.getJSONObject("android_app").optString("open_url");
        }
        if (obj.has("ads_statistics")) {
            JSONArray stats = obj.getJSONArray("ads_statistics");
            for (int i3 = 0; i3 < stats.length(); i3++) {
                JSONObject s = stats.getJSONObject(i3);
                url2 = s.getString("url");
                switch (s.getString("type")) {
                    case "load":
                        ad.statLoadURLs.add(url2);
                        break;
                    case "impression":
                        ad.statImpressionURLs.add(url2);
                        break;
                    case "click":
                        ad.statClickURLs.add(url2);
                        break;
                }
            }
        }
        if (o.has("statistics")) {
            JSONArray stats2 = o.getJSONArray("statistics");
            for (int i4 = 0; i4 < stats2.length(); i4++) {
                JSONObject s2 = stats2.getJSONObject(i4);
                url = s2.getString("url");
                switch (s2.getString("type")) {
                    case "load":
                        ad.statLoadURLs.add(url);
                        break;
                    case "impression":
                        ad.statImpressionURLs.add(url);
                        break;
                    case "click":
                        ad.statClickURLs.add(url);
                        break;
                }
            }
        }
        e.attachments.add(ad);
        e.layoutThumbs();
        return e;
    }

    NewsEntry(Parcel in) {
        this.userName = "UNKNOWN";
        this.type = 0;
        this.text = "";
        this.retweetText = "";
        this.attachType = 0;
        this.attachments = new ArrayList<>();
        this.repostAttachments = new ArrayList<>();
        this.flags = 0;
        this.numRetweets = 0;
        this.extra = new Bundle();
        this.lastComment = null;
        this.userName = in.readString();
        this.userID = in.readInt();
        this.ownerID = in.readInt();
        this.postID = in.readInt();
        this.type = in.readInt();
        this.text = in.readString();
        this.time = in.readInt();
        this.numComments = in.readInt();
        this.flags = in.readInt();
        this.retweetUID = in.readInt();
        this.retweetUserName = in.readString();
        this.numLikes = in.readInt();
        this.attachType = in.readInt();
        this.attachTitle = in.readString();
        this.userPhotoURL = in.readString();
        this.retweetText = in.readString();
        this.retweetUserPhoto = in.readString();
        this.numRetweets = in.readInt();
        this.retweetOrigId = in.readInt();
        this.retweetOrigTime = in.readInt();
        this.retweetType = in.readInt();
        this.createdBy = in.readInt();
        this.platform = in.readInt();
        try {
            int len = in.readInt();
            if (len > 0) {
                byte[] sa = new byte[len];
                in.readByteArray(sa);
                deserializeAttachments(sa);
            }
        } catch (Exception x) {
            Log.w("vk", x);
        }
        this.displayablePreviewText = Global.replaceEmoji(LinkParser.truncatePost(LinkParser.parseLinks(this.text)));
        if (this.retweetText != null) {
            this.displayableRetweetText = Global.replaceEmoji(LinkParser.truncatePost(LinkParser.parseLinks(this.retweetText)));
        }
        this.extra = in.readBundle();
        layoutThumbs();
    }

    public NewsEntry(DataInputStream in) throws IOException {
        this.userName = "UNKNOWN";
        this.type = 0;
        this.text = "";
        this.retweetText = "";
        this.attachType = 0;
        this.attachments = new ArrayList<>();
        this.repostAttachments = new ArrayList<>();
        this.flags = 0;
        this.numRetweets = 0;
        this.extra = new Bundle();
        this.lastComment = null;
        this.userName = in.readUTF();
        this.userID = in.readInt();
        this.ownerID = in.readInt();
        this.postID = in.readInt();
        this.type = in.readInt();
        this.text = in.readUTF();
        this.time = in.readInt();
        this.numComments = in.readInt();
        this.flags = in.readInt();
        this.retweetUID = in.readInt();
        this.retweetUserName = in.readUTF();
        this.numLikes = in.readInt();
        this.attachType = in.readInt();
        this.attachTitle = in.readUTF();
        this.userPhotoURL = in.readUTF();
        this.retweetText = in.readUTF();
        this.retweetUserPhoto = in.readUTF();
        this.numRetweets = in.readInt();
        this.retweetOrigId = in.readInt();
        this.retweetOrigTime = in.readInt();
        this.retweetType = in.readInt();
        this.createdBy = in.readInt();
        this.platform = in.readInt();
        this.displayablePreviewText = Global.replaceEmoji(LinkParser.truncatePost(LinkParser.parseLinks(this.text)));
        if (this.retweetText != null) {
            this.displayableRetweetText = Global.replaceEmoji(LinkParser.truncatePost(LinkParser.parseLinks(this.retweetText)));
        }
        try {
            int len = in.readInt();
            if (len > 0) {
                byte[] atts = new byte[len];
                in.read(atts);
                deserializeAttachments(atts);
            } else {
                this.attachments = new ArrayList<>();
            }
        } catch (Exception x) {
            Log.w("vk", x);
        }
        layoutThumbs();
        deserializeExtras(in.readUTF());
    }

    private void deserializeExtras(String xtra) {
        if (xtra != null && xtra.length() > 0) {
            try {
                JSONObject obj = new JSONObject(xtra);
                Iterator<String> keys = obj.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    Object o = obj.get(k);
                    if (o instanceof Integer) {
                        this.extra.putInt(k, ((Integer) o).intValue());
                    } else if (o instanceof Boolean) {
                        this.extra.putBoolean(k, ((Boolean) o).booleanValue());
                    } else {
                        this.extra.putString(k, (String) o);
                    }
                }
            } catch (JSONException x) {
                Log.w("vk", x);
            }
        }
    }

    private String serializeExtras() {
        if (this.extra == null || this.extra.size() == 0) {
            return "";
        }
        try {
            JSONObject obj = new JSONObject();
            Set<String> keys = this.extra.keySet();
            for (String k : keys) {
                obj.put(k, this.extra.get(k));
            }
            return obj.toString();
        } catch (JSONException x) {
            Log.w("vk", x);
            return "";
        }
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel out, int flags) {
        out.writeString(this.userName);
        out.writeInt(this.userID);
        out.writeInt(this.ownerID);
        out.writeInt(this.postID);
        out.writeInt(this.type);
        out.writeString(this.text);
        out.writeInt(this.time);
        out.writeInt(this.numComments);
        out.writeInt(this.flags);
        out.writeInt(this.retweetUID);
        out.writeString(this.retweetUserName);
        out.writeInt(this.numLikes);
        out.writeInt(this.attachType);
        out.writeString(this.attachTitle);
        out.writeString(this.userPhotoURL);
        out.writeString(this.retweetText);
        out.writeString(this.retweetUserPhoto);
        out.writeInt(this.numRetweets);
        out.writeInt(this.retweetOrigId);
        out.writeInt(this.retweetOrigTime);
        out.writeInt(this.retweetType);
        out.writeInt(this.createdBy);
        out.writeInt(this.platform);
        byte[] sa = serializeAttachments();
        if (sa != null) {
            out.writeInt(sa.length);
            out.writeByteArray(sa);
        } else {
            out.writeInt(0);
        }
        out.writeBundle(this.extra);
    }

    public void writeToStream(DataOutputStream out) throws IOException {
        out.writeUTF(this.userName != null ? this.userName : "");
        out.writeInt(this.userID);
        out.writeInt(this.ownerID);
        out.writeInt(this.postID);
        out.writeInt(this.type);
        out.writeUTF(this.text != null ? this.text : "");
        out.writeInt(this.time);
        out.writeInt(this.numComments);
        out.writeInt(this.flags);
        out.writeInt(this.retweetUID);
        out.writeUTF(this.retweetUserName != null ? this.retweetUserName : "");
        out.writeInt(this.numLikes);
        out.writeInt(this.attachType);
        out.writeUTF(this.attachTitle != null ? this.attachTitle : "");
        out.writeUTF(this.userPhotoURL != null ? this.userPhotoURL : "");
        out.writeUTF(this.retweetText != null ? this.retweetText : "");
        out.writeUTF(this.retweetUserPhoto != null ? this.retweetUserPhoto : "");
        out.writeInt(this.numRetweets);
        out.writeInt(this.retweetOrigId);
        out.writeInt(this.retweetOrigTime);
        out.writeInt(this.retweetType);
        out.writeInt(this.createdBy);
        out.writeInt(this.platform);
        byte[] atts = serializeAttachments();
        if (atts != null) {
            out.writeInt(atts.length);
            out.write(atts);
        } else {
            out.writeInt(0);
        }
        out.writeUTF(serializeExtras());
    }

    public int getPlatformIconResource() {
        switch (this.platform) {
            case 2:
                return R.drawable.ic_post_app_android;
            case 3:
            case 4:
                return R.drawable.ic_post_app_ios;
            case 5:
            case 6:
                return R.drawable.ic_post_app_windows;
            default:
                return R.drawable.ic_post_app_site;
        }
    }

    private byte[] serializeAttachments() {
        if (this.attachments.size() == 0 && this.repostAttachments.size() == 0) {
            return null;
        }
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        DataOutputStream os = new DataOutputStream(buf);
        try {
            os.writeInt(this.attachments.size());
            for (Attachment att : this.attachments) {
                att.serialize(os);
            }
            os.writeInt(this.repostAttachments.size());
            for (Attachment att2 : this.repostAttachments) {
                att2.serialize(os);
            }
            os.flush();
        } catch (Exception e) {
        }
        return buf.toByteArray();
    }

    public void writeToSQLite(SQLiteDatabase db, String table) {
        ContentValues values = new ContentValues();
        values.put("pid", Integer.valueOf(this.postID));
        values.put(GiftCategoryFragment.Extra.User, Integer.valueOf(this.userID));
        values.put("text", this.text);
        values.put("time", Integer.valueOf(this.time));
        values.put("likes", Integer.valueOf(this.numLikes));
        values.put("comments", Integer.valueOf(this.numComments));
        values.put("username", this.userName);
        values.put("userphoto", this.userPhotoURL);
        values.put("retweet_uid", Integer.valueOf(this.retweetUID));
        values.put("retweet_username", this.retweetUserName);
        values.put("attachments", (this.attachments.size() > 0 || this.repostAttachments.size() > 0) ? serializeAttachments() : null);
        values.put("flags", Integer.valueOf(this.flags | (this.type << 24)));
        values.put("retweet_text", this.retweetText);
        values.put("retweets", Integer.valueOf(this.numRetweets));
        values.put("retweet_user_photo", this.retweetUserPhoto);
        values.put("retweet_orig_id", Integer.valueOf(this.retweetOrigId));
        values.put("retweet_orig_time", Integer.valueOf(this.retweetOrigTime));
        values.put("retweet_type", Integer.valueOf(this.retweetType));
        values.put("created_by", Integer.valueOf(this.createdBy));
        values.put("platform", Integer.valueOf(this.platform));
        values.put("extra", serializeExtras());
        if (this.lastComment != null) {
            values.put("last_comment_name", this.lastCommentUserName);
            values.put("last_comment_photo", this.lastCommentUserPhoto);
            values.put("last_comment_text", this.lastComment);
            values.put("last_comment_time", Integer.valueOf(this.lastCommentTime));
        }
        db.insert(table, null, values);
    }

    public void readFromSQLite(Cursor cursor, Context context) {
        ContentValues values = new ContentValues();
        DatabaseUtils.cursorRowToContentValues(cursor, values);
        this.postID = values.getAsInteger("pid").intValue();
        int iIntValue = values.getAsInteger(GiftCategoryFragment.Extra.User).intValue();
        this.ownerID = iIntValue;
        this.userID = iIntValue;
        this.text = values.getAsString("text");
        this.time = values.getAsInteger("time").intValue();
        this.numLikes = values.getAsInteger("likes").intValue();
        this.numRetweets = values.getAsInteger("retweets").intValue();
        this.numComments = values.getAsInteger("comments").intValue();
        this.userName = values.getAsString("username");
        this.userPhotoURL = values.getAsString("userphoto");
        deserializeAttachments(values.getAsByteArray("attachments"));
        this.flags = values.getAsInteger("flags").intValue();
        this.retweetUID = values.getAsInteger("retweet_uid").intValue();
        this.retweetUserName = values.getAsString("retweet_username");
        this.retweetText = values.getAsString("retweet_text");
        this.retweetUserPhoto = values.getAsString("retweet_user_photo");
        this.retweetOrigId = values.getAsInteger("retweet_orig_id").intValue();
        this.retweetOrigTime = values.getAsInteger("retweet_orig_time").intValue();
        this.retweetType = values.getAsInteger("retweet_type").intValue();
        this.type = this.flags >> 24;
        if (values.containsKey("last_comment_name")) {
            this.lastCommentUserName = values.getAsString("last_comment_name");
            this.lastCommentUserPhoto = values.getAsString("last_comment_photo");
            this.lastComment = values.getAsString("last_comment_text");
            this.lastCommentTime = values.getAsInteger("last_comment_time").intValue();
        }
        this.createdBy = values.getAsInteger("created_by").intValue();
        this.platform = values.getAsInteger("platform").intValue();
        deserializeExtras(values.getAsString("extra"));
        layoutThumbs();
        if (this.type == 4) {
            this.displayablePreviewText = stripUnderlines((Spannable) Html.fromHtml(VKApplication.context.getResources().getString(R.string.feed_comments_topic) + " <a href='http://openvk.xyz'>" + this.text + "</a>"));
            this.flags |= 16;
        } else {
            this.displayablePreviewText = Global.replaceEmoji(LinkParser.truncatePost(LinkParser.parseLinks(this.text)));
        }
        if (this.retweetText != null) {
            this.displayableRetweetText = Global.replaceEmoji(LinkParser.truncatePost(LinkParser.parseLinks(this.retweetText)));
        }
    }

    private void deserializeAttachments(byte[] b) {
        if (b != null) {
            ByteArrayInputStream buf = new ByteArrayInputStream(b);
            DataInputStream is = new DataInputStream(buf);
            try {
                int count = is.readInt();
                for (int i = 0; i < count; i++) {
                    int type = is.readInt();
                    this.attachments.add(Attachment.deserialize(is, type));
                }
                int count2 = is.readInt();
                for (int i2 = 0; i2 < count2; i2++) {
                    int type2 = is.readInt();
                    this.repostAttachments.add(Attachment.deserialize(is, type2));
                }
            } catch (Exception x) {
                Log.w("vk", x);
            }
        }
    }

    public int getImageCount() {
        int cnt = 0;
        for (Attachment att : this.repostAttachments) {
            if (att instanceof ImageAttachment) {
                cnt++;
            }
        }
        for (Attachment att2 : this.attachments) {
            if (att2 instanceof ImageAttachment) {
                cnt++;
            }
        }
        return cnt;
    }

    public ImageAttachment getImageAttachment(int idx) {
        int cnt = 0;
        for (Parcelable parcelable : this.repostAttachments) {
            if (parcelable instanceof ImageAttachment) {
                if (cnt == idx) {
                    return (ImageAttachment) parcelable;
                }
                cnt++;
            }
        }
        for (Parcelable parcelable2 : this.attachments) {
            if (parcelable2 instanceof ImageAttachment) {
                if (cnt == idx) {
                    return (ImageAttachment) parcelable2;
                }
                cnt++;
            }
        }
        return null;
    }

    public boolean flag(int f) {
        return (this.flags & f) > 0;
    }

    public void flag(int f, boolean v) {
        if (!v) {
            this.flags &= f ^ (-1);
        } else {
            this.flags |= f;
        }
    }

    public boolean equals(NewsEntry e) {
        return e != null && e.ownerID == this.ownerID && e.postID == this.postID && e.userID == this.userID && e.type == this.type;
    }

    public void updateRetweetText() {
        if (this.retweetText != null) {
            this.displayableRetweetText = Global.replaceEmoji(LinkParser.truncatePost(LinkParser.parseLinks(this.retweetText)));
        }
    }

    public static Spannable stripUnderlines(Spannable s) {
        URLSpan[] spans = (URLSpan[]) s.getSpans(0, s.length(), URLSpan.class);
        for (URLSpan span : spans) {
            int start = s.getSpanStart(span);
            int end = s.getSpanEnd(span);
            s.removeSpan(span);
            s.setSpan(new URLSpanNoUnderline(span.getURL()), start, end, 0);
        }
        ForegroundColorSpan[] aspans = (ForegroundColorSpan[]) s.getSpans(0, s.length(), ForegroundColorSpan.class);
        for (ForegroundColorSpan span2 : aspans) {
            int start2 = s.getSpanStart(span2);
            int end2 = s.getSpanEnd(span2);
            s.removeSpan(span2);
            XColorSpan as = new XColorSpan(span2.getForegroundColor());
            s.setSpan(as, start2, end2, 0);
        }
        return s;
    }

    private static class URLSpanNoUnderline extends URLSpan {
        public URLSpanNoUnderline(String url) {
            super(url);
        }

        @Override // android.text.style.ClickableSpan, android.text.style.CharacterStyle
        public void updateDrawState(TextPaint ds) {
            super.updateDrawState(ds);
            ds.setUnderlineText(false);
            if (ds.drawableState != null) {
                for (int i = 0; i < ds.drawableState.length; i++) {
                    if (ds.drawableState[i] == 16842919 || ds.drawableState[i] == 16842913) {
                    }
                }
                ds.setColor(-13936518);
            }
        }
    }

    private static class XColorSpan extends ForegroundColorSpan {
        public XColorSpan(int color) {
            super(color);
        }

        @Override // android.text.style.ForegroundColorSpan, android.text.style.CharacterStyle
        public void updateDrawState(TextPaint ds) {
            super.updateDrawState(ds);
            ds.setUnderlineText(false);
            if (ds.drawableState != null) {
                boolean isPressed = false;
                for (int i = 0; i < ds.drawableState.length; i++) {
                    if (ds.drawableState[i] == 16842919 || ds.drawableState[i] == 16842913) {
                        isPressed = true;
                    }
                }
                if (isPressed) {
                    ds.setColor(-1);
                } else {
                    ds.setColor(getForegroundColor());
                }
            }
        }
    }

    public void layoutThumbs() {
        DisplayMetrics metrics = VKApplication.context.getResources().getDisplayMetrics();
        int tSize = Math.min(metrics.widthPixels, metrics.heightPixels) - Math.round((Global.scale(9.0f) * 2) + (Global.scale(5.0f) * 2));
        ZhukovLayout.processThumbs(tSize, tSize, this.attachments);
        ZhukovLayout.processThumbs(tSize, tSize, this.repostAttachments);
    }

    private static String ell(String s, int lim) {
        return s.length() > lim ? s.substring(0, lim) + "..." : s;
    }

    public String toString() {
        return "NewsEntry {id=" + this.ownerID + "_" + this.postID + ", text=" + ell(this.text, 200) + ", repostText=" + ell(this.retweetText, 200) + ", flags=" + this.flags + ", type=" + this.type + ", attachments=" + this.attachments + ", repostAttachments=" + this.repostAttachments + "}";
    }
}
