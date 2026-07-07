package com.vkontakte.android;

import android.content.Context;
import android.os.Parcelable;
import android.view.KeyEvent;
import android.support.v4.widget.ExploreByTouchHelper;
import android.view.View;
import android.widget.ImageView;
import com.facebook.android.Facebook;
import com.vkontakte.android.PhotoAttachment;
import com.vkontakte.android.api.Document;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.VideoFile;
import com.vkontakte.android.api.wall.WallGetById;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import com.vkontakte.android.fragments.GiftSendFragment;
import com.vkontakte.android.ui.FlowLayout;
import com.vkontakte.android.ui.PendingPhotoAttachment;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.lang.ref.SoftReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public abstract class Attachment implements Parcelable {
    private static HashMap<String, ArrayList<SoftReference<View>>> reusableViews = new HashMap<>();

    public abstract View getFullView(Context context);

    public abstract View getViewForList(Context context, View view);

    public abstract FlowLayout.LayoutParams getViewLayoutParams();

    public abstract void serialize(DataOutputStream dataOutputStream) throws IOException;

    public static Attachment deserialize(DataInputStream is, int type) throws IOException {
        switch (type) {
            case 1:
                int nImgs = is.readInt();
                PhotoAttachment.Image[] imgs = new PhotoAttachment.Image[nImgs];
                for (int i = 0; i < nImgs; i++) {
                    imgs[i] = new PhotoAttachment.Image(is.readChar(), is.readUTF(), is.readInt(), is.readInt());
                }
                return new PhotoAttachment(imgs, is.readInt(), is.readInt(), is.readInt(), is.readUTF(), is.readInt(), is.readInt(), is.readUTF(), is.readInt(), is.readDouble(), is.readDouble());
            case 2:
                int t = is.readInt();
                VideoAttachment va = t == 0 ? new VideoAttachment(is.readUTF(), is.readUTF(), is.readInt(), is.readInt(), is.readInt(), is.readUTF()) : new VideoAttachment(VideoFile.createFromStream(is));
                va.referer = is.readUTF();
                return va;
            case 3:
                return new AudioAttachment(is.readUTF(), is.readUTF(), is.readInt(), is.readInt(), is.readInt());
            case 4:
                return new PollAttachment(is.readUTF(), is.readInt(), is.readInt());
            case 5:
                return new LinkAttachment(is.readUTF(), is.readUTF(), is.readUTF());
            case 6:
            default:
                return null;
            case 7:
                return new NoteAttachment(is.readUTF(), is.readInt(), is.readInt());
            case 8:
                return new PhotoAttachment(is.readUTF(), (String) null, -1, -1, -1);
            case 9:
                return new DocumentAttachment(is.readUTF(), is.readUTF(), is.readInt(), is.readUTF(), is.readInt(), is.readInt());
            case 10:
                return new GeoAttachment(is.readDouble(), is.readDouble(), is.readUTF(), is.readUTF(), is.readInt(), is.readUTF(), is.readInt());
            case 11:
                return new WikiAttachment(is.readUTF(), is.readUTF(), is.readInt(), is.readInt());
            case 12:
                return new PostAttachment(new NewsEntry(is));
            case 13:
                int nImgs2 = is.readInt();
                PhotoAttachment.Image[] imgs2 = new PhotoAttachment.Image[nImgs2];
                for (int i2 = 0; i2 < nImgs2; i2++) {
                    imgs2[i2] = new PhotoAttachment.Image(is.readChar(), is.readUTF(), is.readInt(), is.readInt());
                }
                return new AlbumAttachment(imgs2, is.readInt(), is.readInt(), is.readInt(), is.readUTF(), is.readInt());
            case 14:
                return new PendingPhotoAttachment(is.readUTF(), is.readInt());
            case 15:
                return new SignatureLinkAttachment(is.readUTF(), is.readUTF());
            case 16:
                StickerAttachment sa = new StickerAttachment();
                sa.id = is.readInt();
                sa.images = new String[is.readInt()];
                for (int i3 = 0; i3 < sa.images.length; i3++) {
                    sa.images[i3] = is.readUTF();
                }
                sa.width = is.readInt();
                sa.height = is.readInt();
                sa.packID = is.readInt();
                return sa;
            case 17:
                return new RepostAttachment(is.readInt(), is.readInt(), is.readInt(), is.readUTF(), is.readUTF(), is.readInt());
            case 18:
                AdAttachment ad = new AdAttachment(is.readUTF(), is.readUTF(), is.readUTF(), is.readFloat(), is.readUTF(), is.readUTF(), is.readUTF(), is.readUTF(), is.readUTF(), is.read());
                int c = is.readInt();
                for (int i4 = 0; i4 < c; i4++) {
                    ad.statImpressionURLs.add(is.readUTF());
                }
                int c2 = is.readInt();
                for (int i5 = 0; i5 < c2; i5++) {
                    ad.statClickURLs.add(is.readUTF());
                }
                return ad;
            case 19:
                GiftAttachment sa2 = new GiftAttachment();
                sa2.id = is.readInt();
                sa2.images = new String[is.readInt()];
                for (int i6 = 0; i6 < sa2.images.length; i6++) {
                    sa2.images[i6] = is.readUTF();
                }
                sa2.packID = is.readInt();
                return sa2;
        }
    }

    public static Attachment parse(JSONObject o) {
        try {
            String type = o.getString("type");
            JSONObject att = o.getJSONObject(type);

            if (type.equals("photo")) {
                if (att.optJSONArray("sizes") != null) {
                    return new PhotoAttachment(new Photo(att));
                }
                return new PhotoAttachment(new PhotoAttachment.Image[]{new PhotoAttachment.Image('m', att.getString("src"), 0, 0), new PhotoAttachment.Image('x', att.getString("src_big"), 0, 0), new PhotoAttachment.Image('y', att.optString("src_xbig", null), 0, 0)}, att.getInt("owner_id"), att.optInt("id", -att.optInt("gid")), att.optInt(Facebook.ATTRIBUTION_ID_COLUMN_NAME, -7), att.optString("text"), att.optInt("user_id", att.getInt("owner_id")), att.optInt("created"), att.optString("access_key", ""), 0, -9000.0d, -9000.0d);
            }
            if (type.equals("graffiti")) {
                PhotoAttachment pa = new PhotoAttachment(att.getString("photo_200"), att.getString("photo_586"), att.getInt("owner_id"), att.getInt("id"), ExploreByTouchHelper.INVALID_ID);
                pa.images.get("m").width = 200;
                pa.images.get("m").height = 100;
                pa.images.get("x").width = 586;
                pa.images.get("x").height = 293;
                return pa;
            }
            if (type.equals("posted_photo")) {
                PhotoAttachment pa2 = new PhotoAttachment(att.getString("photo_130"), att.getString("photo_604"), att.getInt("owner_id"), att.getInt("id"), ExploreByTouchHelper.INVALID_ID);
                pa2.images.get("m").width = KeyEvent.KEYCODE_MEDIA_RECORD;
                pa2.images.get("m").height = 98;
                pa2.images.get("x").width = 604;
                pa2.images.get("x").height = 480;
                return pa2;
            }
            if (type.equals("album")) {
                JSONArray sizes = att.getJSONObject("thumb").optJSONArray("sizes");
                if (sizes != null) {
                    ArrayList<PhotoAttachment.Image> photos = new ArrayList<>();
                    for (int i = 0; i < sizes.length(); i++) {
                        JSONObject so = sizes.getJSONObject(i);
                        photos.add(new PhotoAttachment.Image(so.optString("type", "?").charAt(0), so.getString("src"), so.getInt("width"), so.getInt("height")));
                    }
                    return new AlbumAttachment((PhotoAttachment.Image[]) photos.toArray(new PhotoAttachment.Image[0]), att.getInt("owner_id"), att.optInt("pid", -1), att.optInt("id", -7), att.optString("title"), att.getInt("size"));
                }
                return new AlbumAttachment(new PhotoAttachment.Image[]{new PhotoAttachment.Image('m', att.getJSONObject("thumb").getString("src"), 0, 0), new PhotoAttachment.Image('x', att.getJSONObject("thumb").getString("src_big"), 0, 0), new PhotoAttachment.Image('y', att.getJSONObject("thumb").optString("src_xbig", null), 0, 0)}, att.getInt("owner_id"), att.optInt("pid", -att.optInt("gid")), att.optInt(Facebook.ATTRIBUTION_ID_COLUMN_NAME), att.optString("title"), att.getInt("size"));
            }
            if (type.equals("app")) {
                return new PhotoAttachment(att.getString("src"), (String) null, -1, -1, -1);
            }
            if (type.equals("audio")) {
                return new AudioAttachment(new AudioFile(att));
            }
            if (type.equals("video")) {
                return new VideoAttachment(new VideoFile(att));
            }
            if (type.equals("doc")) {
                return new DocumentAttachment(new Document(att));
            }
            if (type.equals(GiftSendFragment.Extra.Gift)) {
                return new GiftAttachment(att.getInt("id"), new String[]{att.getString("thumb_48"), att.getString("thumb_96"), att.getString("thumb_256")}, att.optInt("stickers_product_id"));
            }
            if (type.equals("link")) {
                return new LinkAttachment(att.getString("url"), att.getString("title"), att.optString("preview_page", ""));
            }
            if (type.equals("poll")) {
                return new PollAttachment(att.getString("question"), att.getInt("owner_id"), att.getInt("id"));
            }
            if (type.equals("note")) {
                return new NoteAttachment(att.getString("title"), att.getInt("owner_id"), att.getInt("id"));
            }
            if (type.equals("page")) {
                return new WikiAttachment(att.getString("title"), att.optString("section"), -att.optInt("group_id"), att.optInt("page_id"));
            }
            if (type.equals("wall")) {
                if (att.has("copy_post_id") || att.has("copy_history")) {
                    final NewsEntry[] post = {null};
                    new WallGetById(new String[]{att.getInt("to_id") + "_" + att.getInt("id")}).setCallback(new SimpleCallback<NewsEntry[]>() { // from class: com.vkontakte.android.Attachment.1
                        @Override // com.vkontakte.android.api.Callback
                        public void success(NewsEntry[] news) {
                            post[0] = news[0];
                        }
                    }).execSync();
                    return new PostAttachment(post[0]);
                }
                HashMap<Integer, String> names = new HashMap<>();
                HashMap<Integer, String> photos2 = new HashMap<>();
                JSONObject users1 = att.optJSONObject("from");
                JSONObject users2 = att.optJSONObject("copy_owner");
                if (users1 != null) {
                    for (int i2 = 0; i2 < users1.length(); i2++) {
                        if (users1.has("id")) {
                            int uid = users1.getInt("id");
                            if (users1.has("first_name")) {
                                names.put(Integer.valueOf(uid), users1.getString("first_name") + " " + users1.getString("last_name"));
                                photos2.put(Integer.valueOf(uid), users1.optString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50", ""));
                            } else {
                                names.put(Integer.valueOf(-uid), users1.getString("name"));
                                photos2.put(Integer.valueOf(-uid), users1.optString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50", ""));
                            }
                        } else if (users1.has(GiftCategoryFragment.Extra.User)) {
                            int uid2 = users1.getInt(GiftCategoryFragment.Extra.User);
                            names.put(Integer.valueOf(uid2), users1.getString("first_name") + " " + users1.getString("last_name"));
                            photos2.put(Integer.valueOf(uid2), users1.optString(Global.displayDensity > 1.0f ? "photo_medium_rec" : "photo_rec", ""));
                        } else {
                            int uid3 = -users1.getInt("gid");
                            names.put(Integer.valueOf(uid3), users1.getString("name"));
                            photos2.put(Integer.valueOf(uid3), users1.optString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50", ""));
                        }
                    }
                }
                if (users2 != null) {
                    for (int i3 = 0; i3 < users2.length(); i3++) {
                        if (users2.has("id")) {
                            int uid4 = users2.getInt("id");
                            String ph = users2.optString(Global.displayDensity > 1.0f ? "photo_medium_rec" : "photo_rec");
                            if (ph == null) {
                                ph = users2.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                            }
                            if (users2.has("first_name")) {
                                names.put(Integer.valueOf(uid4), users2.getString("first_name") + " " + users2.getString("last_name"));
                                photos2.put(Integer.valueOf(uid4), ph);
                            } else {
                                names.put(Integer.valueOf(-uid4), users2.getString("name"));
                                photos2.put(Integer.valueOf(-uid4), ph);
                            }
                        } else {
                            int uid5 = -users2.getInt("gid");
                            names.put(Integer.valueOf(uid5), users2.getString("name"));
                            photos2.put(Integer.valueOf(uid5), users2.getString(Global.displayDensity > 1.0f ? "photo" : "photo_medium"));
                        }
                    }
                }
                return new PostAttachment(new NewsEntry(att, names, photos2));
            }
            if (type.equals("sticker")) {
                String[] imgs = new String[3];
                imgs[0] = att.getString("photo_64");
                imgs[1] = att.getString("photo_128");
                imgs[2] = att.getString("photo_256");
                int id = att.getInt("id");
                File[] packs = new File(VKApplication.context.getFilesDir(), "stickers").listFiles();
                int packID = -1;
                if (packs != null) {
                    int length = packs.length;
                    int i4 = 0;
                    while (true) {
                        if (i4 >= length) {
                            break;
                        }
                        File pack = packs[i4];
                        if (!pack.isDirectory() || pack.getName().startsWith(".") || !new File(pack, id + "_128b.png").exists()) {
                            i4++;
                        } else {
                            try {
                                packID = Integer.parseInt(pack.getName());
                                break;
                            } catch (NumberFormatException e) {
                            }
                        }
                    }
                }
                if (packID != -1) {
                    int[] sizes2 = {64, 128, 256};
                    for (int i5 = 0; i5 < sizes2.length; i5++) {
                        imgs[i5] = "A|file://" + new File(VKApplication.context.getFilesDir(), "stickers/" + packID + "/" + id + "_" + sizes2[i5] + "b.png").getAbsolutePath() + "|" + imgs[i5];
                    }
                }
                return new StickerAttachment(id, imgs, att.getInt("width"), att.getInt("height"), att.optInt("product_id", 0));
            }
            if (type.equals("wall_reply")) {
                final NewsEntry[] post2 = {null};
                new WallGetById(new String[]{att.getInt("owner_id") + "_" + att.getInt("post_id")}).setCallback(new SimpleCallback<NewsEntry[]>() { // from class: com.vkontakte.android.Attachment.2
                    @Override // com.vkontakte.android.api.Callback
                    public void success(NewsEntry[] news) {
                        post2[0] = news[0];
                    }
                }).execSync();
                if (post2[0] != null) {
                    return new PostAttachment(post2[0]);
                }
                return null;
            }
            Log.w("vk", "Unknown attachment " + o);
        } catch (Exception x) {
            Log.w("vk", x);
        }
        return null;
    }

    public static GeoAttachment parseGeo(JSONObject j) throws JSONException {
        String coords = j.getString("coordinates");
        String[] c2 = coords.split(" ");
        double lat = Double.parseDouble(c2[0]);
        double lon = Double.parseDouble(c2[1]);
        if (!j.has("place")) {
            return new GeoAttachment(lat, lon, null, null, -1, null, 0);
        }
        GeoPlace place = new GeoPlace(j.getJSONObject("place"));
        return new GeoAttachment(lat, lon, place.title, place.address, place.id, place.photo, 0);
    }

    public static View getReusableView(Context context, String type) {
        System.currentTimeMillis();
        if (!reusableViews.containsKey(type)) {
            reusableViews.put(type, new ArrayList<>());
        }
        Iterator<SoftReference<View>> it2 = reusableViews.get(type).iterator();
        while (it2.hasNext()) {
            if (it2.next().get() == null) {
                it2.remove();
            }
        }
        if (reusableViews.get(type).size() > 0) {
            return reusableViews.get(type).remove(0).get();
        }
        if ("common".equals(type)) {
            View v = View.inflate(context, R.layout.post_attach_common, null);
            v.setTag(type);
            return v;
        }
        if ("signature".equals(type)) {
            View v2 = View.inflate(context, R.layout.post_attach_signature, null);
            v2.setTag(type);
            return v2;
        }
        if ("audio".equals(type)) {
            View v3 = new AudioAttachView(context);
            v3.setTag(type);
            return v3;
        }
        if ("album".equals(type)) {
            View v4 = View.inflate(context, R.layout.attach_album, null);
            v4.setTag(type);
            return v4;
        }
        if ("video".equals(type)) {
            View v5 = View.inflate(context, R.layout.attach_video, null);
            v5.setTag(type);
            return v5;
        }
        if ("photo".equals(type)) {
            View v6 = new PhotoAttachment.FixedSizeImageView(context);
            v6.setTag(type);
            return v6;
        }
        if ("doc_thumb".equals(type)) {
            View v7 = (DocAttachView) View.inflate(context, R.layout.attach_doc_thumb, null);
            v7.setTag(type);
            return v7;
        }
        if (!"repost".equals(type)) {
            return null;
        }
        View v8 = View.inflate(context, R.layout.wall_retweet, null);
        v8.setTag(type);
        return v8;
    }

    public static void reuseView(View view, String type) {
        if (!reusableViews.containsKey(type)) {
            reusableViews.put(type, new ArrayList<>());
        }
        reusableViews.get(type).add(new SoftReference<>(view));
        if ("photo".equals(type)) {
            ((ImageView) view).setImageBitmap(null);
        }
        if ("doc_thumb".equals(type)) {
            ((DocAttachView) view).reset();
        }
    }

    public static void sort(ArrayList<Attachment> atts) {
        ArrayList<Attachment> photos = new ArrayList<>();
        ArrayList<Attachment> albums = new ArrayList<>();
        ArrayList<Attachment> videos = new ArrayList<>();
        ArrayList<Attachment> audios = new ArrayList<>();
        ArrayList<Attachment> others = new ArrayList<>();
        for (Attachment a : atts) {
            if (a instanceof AlbumAttachment) {
                albums.add(a);
            } else if (a instanceof PhotoAttachment) {
                photos.add(a);
            } else if (a instanceof VideoAttachment) {
                videos.add(a);
            } else if ((a instanceof AudioAttachment) || (a instanceof DocumentAttachment) || (a instanceof PollAttachment)) {
                audios.add(a);
            } else {
                others.add(a);
            }
        }
        atts.clear();
        atts.addAll(photos);
        atts.addAll(albums);
        atts.addAll(videos);
        atts.addAll(audios);
        atts.addAll(others);
    }

    public static String getLocalizedDescription(Attachment att) {
        if (att instanceof PhotoAttachment) {
            return VKApplication.context.getString(R.string.photo);
        }
        if (att instanceof VideoAttachment) {
            return VKApplication.context.getString(R.string.video);
        }
        if (att instanceof AudioAttachment) {
            return VKApplication.context.getString(R.string.audio);
        }
        if (att instanceof DocumentAttachment) {
            return VKApplication.context.getString(R.string.doc);
        }
        if (att instanceof PostAttachment) {
            return VKApplication.context.getString(R.string.attach_wall_post);
        }
        if (att instanceof GeoAttachment) {
            return VKApplication.context.getString(R.string.place);
        }
        if (att instanceof StickerAttachment) {
            return VKApplication.context.getString(R.string.sticker);
        }
        if (att instanceof GiftAttachment) {
            return VKApplication.context.getString(R.string.gift);
        }
        if (att instanceof PollAttachment) {
            return VKApplication.context.getString(R.string.attach_poll);
        }
        if (att instanceof NoteAttachment) {
            return VKApplication.context.getString(R.string.attach_note);
        }
        if (att instanceof WikiAttachment) {
            return VKApplication.context.getString(R.string.attach_wiki);
        }
        if (att instanceof LinkAttachment) {
            return VKApplication.context.getString(R.string.attach_link);
        }
        return VKApplication.context.getString(R.string.attachment);
    }
}
