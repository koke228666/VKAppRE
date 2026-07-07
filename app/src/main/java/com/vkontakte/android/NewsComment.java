package com.vkontakte.android;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class NewsComment implements Parcelable {
    public static final Parcelable.Creator<NewsComment> CREATOR = new Parcelable.Creator<NewsComment>() { // from class: com.vkontakte.android.NewsComment.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public NewsComment createFromParcel(Parcel in) {
            return new NewsComment(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public NewsComment[] newArray(int size) {
            return new NewsComment[size];
        }
    };
    public boolean canDelete;
    public boolean canEdit;
    public int cid;
    public int cnum;
    public CharSequence displayableText;
    public boolean isBanned;
    public boolean isDeleted;
    public boolean isLiked;
    public boolean isReported;
    public Vector<String> linkTitles;
    public Vector<String> links;
    public int numLikes;
    public String respToName;
    public int resp_to;
    public String text;
    public int time;
    public int uid;
    public String userName;
    public String userPhoto;
    public String userRName;
    public String userWName;
    private Pattern ptn1 = Pattern.compile("((?:(?:http|https)://)?[a-zA-Zа-яА-Я0-9-]+\\.[a-zA-Zа-яА-Я]{2,4}[a-zA-Z/?\\.=#%&-_]+)");
    private Pattern ptn2 = Pattern.compile("\\[id(\\d+)\\|([^\\]]+)\\]");
    private Pattern ptn3 = Pattern.compile("\\[club(\\d+)\\|([^\\]]+)\\]");
    public ArrayList<Attachment> attachments = new ArrayList<>();

    public NewsComment() {
    }

    public NewsComment(Parcel p) {
    }

    public NewsComment(JSONObject jc, HashMap<Integer, String> names, HashMap<Integer, String> photos, HashMap<Integer, String> names_dat) throws JSONException {
        this.cid = jc.getInt("id");
        this.uid = jc.getInt("from_id");
        String txt = jc.getString("text");
        this.text = txt;
        this.userPhoto = photos.get(Integer.valueOf(this.uid));
        this.userName = names.get(Integer.valueOf(this.uid));
        this.userRName = names_dat.get(Integer.valueOf(this.uid));
        if (jc.has("reply_to_user")) {
            this.respToName = names_dat.get(Integer.valueOf(jc.getInt("reply_to_user")));
        }
        this.time = jc.getInt("date");
        this.links = new Vector<>();
        this.linkTitles = new Vector<>();
        this.canEdit = jc.optInt("can_edit") == 1;
        Matcher matcher = this.ptn2.matcher(txt);
        while (matcher.find()) {
            this.links.add("vkontakte://profile/" + matcher.group(1));
            this.linkTitles.add(matcher.group(2));
        }
        Matcher matcher2 = this.ptn3.matcher(txt);
        while (matcher2.find()) {
            this.links.add("vkontakte://profile/-" + matcher2.group(1));
            this.linkTitles.add(matcher2.group(2));
        }
        Matcher matcher3 = this.ptn1.matcher(txt);
        while (matcher3.find()) {
            this.links.add("vklink://view/?" + matcher3.group());
            this.linkTitles.add(matcher3.group());
        }
        if (jc.has("likes")) {
            this.numLikes = jc.getJSONObject("likes").getInt("count");
            this.isLiked = jc.getJSONObject("likes").optInt("user_likes") == 1;
        }
        if (jc.has("attachments")) {
            JSONArray atts = jc.getJSONArray("attachments");
            for (int i = 0; i < atts.length(); i++) {
                this.attachments.add(Attachment.parse(atts.getJSONObject(i)));
            }
            Attachment.sort(this.attachments);
        }
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel p, int flags) {
        p.writeString(this.text);
        p.writeString(this.userName);
        p.writeString(this.userRName);
        p.writeString(this.userWName);
        p.writeInt(this.time);
        p.writeString(this.respToName);
        p.writeString(this.userPhoto);
        p.writeInt(this.cid);
        p.writeInt(this.uid);
        p.writeInt(this.cnum);
        p.writeInt(this.resp_to);
        p.writeInt(this.canDelete ? 1 : 0);
        p.writeStringList(this.links);
        p.writeStringList(this.linkTitles);
        p.writeInt(this.numLikes);
        p.writeInt(this.isLiked ? 1 : 0);
        p.writeInt(this.isDeleted ? 1 : 0);
        this.displayableText = Global.replaceEmoji(this.text);
    }

    public void setText(String t) {
        this.text = t;
        this.displayableText = Global.replaceEmoji(this.text.replaceAll("\\[(id|club)(\\d+)\\|([^\\]]+)\\]", "$3"));
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }
}
