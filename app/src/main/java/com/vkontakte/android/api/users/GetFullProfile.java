package com.vkontakte.android.api.users;

import android.text.TextUtils;
import com.google.android.gms.games.multiplayer.Multiplayer;
import com.google.android.gms.plus.PlusShare;
import com.vkontakte.android.AudioFile;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.Photo;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.APIUtils;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.ExtendedUserProfile;
import com.vkontakte.android.api.GiftItem;
import com.vkontakte.android.data.VKList;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class GetFullProfile extends APIRequest<GetFullProfile.Result> {
    Callback callback;
    int uid;

    public static class Result {
        public ArrayList<Photo> photos;
        public ExtendedUserProfile profile;
    }

    public GetFullProfile(int uid, int photoCount, int giftCount) {
        super(uid > 0 ? "execute.getFullProfileNewWithGifts" : "execute.getFullGroupNew");
        if (uid > 0) {
            param("user_id", uid);
        } else {
            param("group_id", -uid);
        }
        this.uid = uid;
        param("photo_count", photoCount);
        param("gift_count", giftCount);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        JSONArray jphotos;
        try {
            JSONObject o2 = o.optJSONObject("response");
            if (o2 == null) {
                return new Result();
            }
            ExtendedUserProfile ep = new ExtendedUserProfile();
            ep.profile = new UserProfile();
            ep.screenName = o2.optString("screen_name", "id" + this.uid);
            ep.isFavorite = o2.optInt("is_favorite") == 1;
            ep.can_send_friend_request = o2.optInt("can_send_friend_request") == 1;
            if (this.uid > 0) {
                ep.profile.uid = o2.getInt("id");
                ep.profile.firstName = o2.getString("first_name");
                ep.profile.lastName = o2.getString("last_name");
                ep.profile.fullName = ep.profile.firstName + " " + ep.profile.lastName;
                ep.profile.photo = o2.getString(Global.displayDensity > 1.0f ? "photo_medium_rec" : "photo_rec");
                ep.profile.isFriend = o2.getInt("friend_status") == 3;
                ep.bigPhoto = o2.optString("photo_max", o2.getString("photo_medium_rec"));
                ep.activity = Global.replaceEmoji(o2.optString("activity", ""));
                ep.profile.f = o2.getInt("sex") == 1;
                ep.profile.online = Global.getUserOnlineStatus(o2);
                HashMap<Integer, String> cities = new HashMap<>();
                JSONArray jcities = o2.getJSONArray("cities");
                for (int i = 0; i < jcities.length(); i++) {
                    JSONObject city = jcities.getJSONObject(i);
                    cities.put(Integer.valueOf(city.getInt("id")), city.getString("title"));
                }
                HashMap<Integer, String> countries = new HashMap<>();
                JSONArray jcountries = o2.getJSONArray("cities");
                for (int i2 = 0; i2 < jcountries.length(); i2++) {
                    JSONObject country = jcountries.getJSONObject(i2);
                    countries.put(Integer.valueOf(country.getInt("id")), country.getString("title"));
                }
                ep.canWrite = o2.getInt("can_write_private_message") == 1;
                ep.canPost = o2.getInt("can_post") == 1;
                ep.canSeeAllPosts = o2.optInt("can_see_all_posts") == 1;
                ep.showAllPosts = "all".equals(o2.optString("wall_default"));
                ep.canCall = o2.optInt("can_call") == 1;
                ep.blacklisted = o2.optInt("blacklisted_by_me") == 1;
                ep.relation = o2.optInt("relation");
                if (o2.has("relation_partner")) {
                    ep.relationPartner = o2.getJSONObject("relation_partner").getInt("id");
                    ep.relationPartnerName = o2.getJSONObject("relation_partner").getString("first_name") + " " + o2.getJSONObject("relation_partner").getString("last_name");
                }
                if (o2.has("bdate")) {
                    String[] bd = o2.getString("bdate").split("\\.");
                    ep.bDay = Integer.parseInt(bd[0]);
                    ep.bMonth = Integer.parseInt(bd[1]);
                    if (bd.length > 2) {
                        ep.bYear = Integer.parseInt(bd[2]);
                    }
                }
                ep.firstNameDat = o2.optString("first_name_dat", ep.profile.firstName);
                ep.firstNameGen = o2.optString("first_name_gen", ep.profile.firstName);
                ep.firstNameIns = o2.optString("first_name_ins", ep.profile.firstName);
                ep.firstNameAcc = o2.optString("first_name_acc", ep.profile.firstName);
                ep.lastNameDat = o2.optString("last_name_dat", ep.profile.lastName);
                ep.lastNameGen = o2.optString("last_name_gen", ep.profile.lastName);
                ep.lastNameIns = o2.optString("last_name_ins", ep.profile.lastName);
                ep.lastNameAcc = o2.optString("last_name_acc", ep.profile.lastName);
                if (o2.has("city") && o2.has("country")) {
                    ep.city = o2.getJSONObject("city").getString("title");
                    ep.country = o2.getJSONObject("country").getString("title");
                }
                if (o2.has("mobile_phone") && o2.getString("mobile_phone").length() > 0) {
                    ep.mobilePhone = o2.getString("mobile_phone");
                }
                if (o2.has("home_phone") && o2.getString("home_phone").length() > 0) {
                    ep.homePhone = o2.getString("home_phone");
                }
                if (o2.has("skype")) {
                    ep.skype = o2.getString("skype");
                }
                if (o2.has("twitter")) {
                    ep.twitter = o2.getString("twitter");
                }
                if (o2.has("livejournal")) {
                    ep.livejournal = o2.getString("livejournal");
                }
                if (o2.has("facebook") && o2.optLong("facebook", -1L) != -1) {
                    ep.facebookId = o2.getLong("facebook");
                    ep.facebookName = o2.getString("facebook_name");
                }
                if (o2.has("instagram")) {
                    ep.instagram = o2.getString("instagram");
                }
                ep.friendStatus = o2.getInt("friend_status");
                JSONArray schools = o2.optJSONArray("schools");
                ep.schools = new ArrayList<>();
                if (schools != null) {
                    for (int i3 = 0; i3 < schools.length(); i3++) {
                        ExtendedUserProfile.School s = new ExtendedUserProfile.School();
                        JSONObject js = schools.getJSONObject(i3);
                        s.city = cities.get(Integer.valueOf(js.optInt("city")));
                        s.name = js.optString("name", "???");
                        s.from = js.optInt("year_from");
                        s.to = js.optInt("year_to");
                        s.graduation = js.optInt("year_graduated");
                        s.className = js.optString("class", null);
                        s.speciality = js.optString("speciality", null);
                        s.type = js.optString("type_str", VKApplication.context.getResources().getString(R.string.profile_school));
                        ep.schools.add(s);
                    }
                }
                ep.universities = new ArrayList<>();
                JSONArray univers = o2.optJSONArray("universities");
                if (univers != null) {
                    for (int i4 = 0; i4 < univers.length(); i4++) {
                        ExtendedUserProfile.University u = new ExtendedUserProfile.University();
                        JSONObject ju = univers.getJSONObject(i4);
                        u.city = cities.get(Integer.valueOf(ju.getInt("city")));
                        u.name = ju.getString("name").trim();
                        if (ju.has("faculty_name")) {
                            u.faculty = ju.getString("faculty_name").trim();
                        }
                        if (ju.has("chair_name")) {
                            u.chair = ju.getString("chair_name").trim();
                        }
                        u.graduation = ju.optInt("graduation");
                        ep.universities.add(u);
                    }
                }
                if (o2.has("interests") && o2.getString("interests").length() > 0) {
                    ep.interests = o2.getString("interests");
                }
                if (o2.has("movies") && o2.getString("movies").length() > 0) {
                    ep.movies = o2.getString("movies");
                }
                if (o2.has("music") && o2.getString("music").length() > 0) {
                    ep.music = o2.getString("music");
                }
                if (o2.has("tv") && o2.getString("tv").length() > 0) {
                    ep.tv = o2.getString("tv");
                }
                if (o2.has("books") && o2.getString("books").length() > 0) {
                    ep.books = o2.getString("books");
                }
                if (o2.has("games") && o2.getString("games").length() > 0) {
                    ep.games = o2.getString("games");
                }
                if (o2.has("about") && o2.getString("about").length() > 0) {
                    ep.about = o2.getString("about");
                }
                if (o2.has("quotes") && o2.getString("quotes").length() > 0) {
                    ep.quotations = o2.getString("quotes");
                }
                if (o2.has("activities") && o2.getString("activities").length() > 0) {
                    ep.activities = o2.getString("activities");
                }
                if (o2.has("home_town") && o2.getString("home_town").length() > 0) {
                    ep.hometown = o2.getString("home_town");
                }
                if (o2.has("site") && o2.getString("site").length() > 0) {
                    ep.website = o2.getString("site");
                }
                ep.verified = o2.optInt("verified") == 1;
                JSONObject personal = o2.optJSONObject("personal");
                if (personal != null) {
                    JSONArray langs = personal.optJSONArray("langs");
                    if (langs != null) {
                        ArrayList<String> sl = new ArrayList<>();
                        for (int i5 = 0; i5 < langs.length(); i5++) {
                            sl.add(langs.getString(i5));
                        }
                        ep.langs = TextUtils.join(", ", sl);
                    }
                    ep.political = personal.optInt("political");
                    ep.religion = personal.optString("religion");
                    ep.lifeMain = personal.optInt("life_main");
                    ep.peopleMain = personal.optInt("people_main");
                    ep.inspiredBy = personal.optString("inspired_by");
                    ep.smoking = personal.optInt("smoking");
                    ep.alcohol = personal.optInt("alcohol");
                }
                HashMap<Integer, UserProfile> relatives = new HashMap<>();
                JSONArray jrelprofiles = o2.optJSONArray("relatives_profiles");
                if (jrelprofiles != null) {
                    for (int i6 = 0; i6 < jrelprofiles.length(); i6++) {
                        JSONObject jp = jrelprofiles.getJSONObject(i6);
                        UserProfile p = new UserProfile();
                        p.uid = jp.getInt("id");
                        p.firstName = jp.getString("first_name");
                        p.lastName = jp.getString("last_name");
                        p.photo = jp.optString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50", "");
                        p.f = jp.getInt("sex") == 1;
                        relatives.put(Integer.valueOf(p.uid), p);
                    }
                }
                ep.relatives = new ArrayList<>();
                JSONArray rels = o2.optJSONArray("relatives");
                if (rels != null) {
                    for (int i7 = 0; i7 < rels.length(); i7++) {
                        JSONObject jr = rels.getJSONObject(i7);
                        int uid = jr.getInt("id");
                        if (relatives.containsKey(Integer.valueOf(uid))) {
                            String type = jr.getString("type");
                            ExtendedUserProfile.Relative rel = new ExtendedUserProfile.Relative();
                            rel.user = relatives.get(Integer.valueOf(uid));
                            if ("grandchild".equals(type)) {
                                rel.type = 4;
                            } else if ("grandparent".equals(type)) {
                                rel.type = 3;
                            } else if ("child".equals(type)) {
                                rel.type = 2;
                            } else if ("sibling".equals(type)) {
                                rel.type = 1;
                            } else if ("parent".equals(type)) {
                                rel.type = 0;
                            }
                            ep.relatives.add(rel);
                        }
                    }
                }
                if (o2.has("last_seen")) {
                    ep.lastSeen = o2.getJSONObject("last_seen").getInt("time");
                    int platform = o2.getJSONObject("last_seen").optInt("platform");
                    ep.lastSeenMobile = platform == 1 || platform == 2 || platform == 3 || platform == 4 || platform == 5;
                }
                ep.deactivated = ExtendedUserProfile.Deactivated.parse(o2.optString("deactivated"));
                JSONObject gifts = o2.optJSONObject("gifts");
                if (gifts != null) {
                    ep.gifts = new VKList<>(gifts, GiftItem.class);
                }
            } else {
                ep.profile.uid = this.uid;
                ep.profile.fullName = o2.getString("name");
                ep.profile.photo = o2.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                ep.bigPhoto = o2.getString("photo_100");
                ep.infoLine = o2.optString("activity");
                ep.activity = o2.getJSONObject("status").optString("text");
                ep.about = o2.optString(PlusShare.KEY_CONTENT_DEEP_LINK_METADATA_DESCRIPTION);
                ep.eventStartTime = o2.optInt("start_date");
                ep.eventEndTime = o2.optInt("end_date");
                ep.website = o2.optString("site");
                ep.adminLevel = o2.optInt("admin_level");
                ep.verified = o2.optInt("verified") == 1;
                if (!o2.isNull("country_name") && !o2.isNull("city_name")) {
                    ArrayList<String> ss = new ArrayList<>();
                    if (o2.has("country_name")) {
                        ss.add(o2.getString("country_name"));
                    }
                    if (o2.has("city_name")) {
                        ss.add(0, o2.getString("city_name"));
                    }
                    if (o2.has("place")) {
                        JSONObject jp2 = o2.getJSONObject("place");
                        if (jp2.has("address")) {
                            ss.add(0, jp2.getString("address"));
                        }
                        ep.lat = jp2.optDouble("latitude", -9000.0d);
                        ep.lon = jp2.optDouble("longitude", -9000.0d);
                    } else {
                        ep.lon = -9000.0d;
                        ep.lat = -9000.0d;
                    }
                    ep.city = TextUtils.join(", ", ss);
                }
                ep.friendStatus = o2.optInt("is_member");
                ep.groupAccess = o2.getInt("is_closed");
                ep.canSeeAllPosts = o2.optInt("can_see_all_posts") == 1;
                JSONObject membership = o2.optJSONObject("membership");
                if (membership != null) {
                    if (membership.optInt(Multiplayer.EXTRA_INVITATION) > 0) {
                        ep.friendStatus = 2;
                    }
                    if (membership.optInt("request") > 0) {
                        ep.friendStatus = 3;
                    }
                }
                if ("group".equals(o2.getString("type"))) {
                    ep.groupType = 0;
                }
                if ("event".equals(o2.getString("type"))) {
                    ep.groupType = 1;
                }
                if ("page".equals(o2.getString("type"))) {
                    ep.groupType = 2;
                }
                ep.canPost = o2.optInt("can_post") == 1;
                if (o2.has("wiki_page")) {
                    ep.mobilePhone = o2.getString("wiki_page");
                }
                if (o2.has("links")) {
                    JSONArray links = o2.getJSONArray("links");
                    ep.links = new ArrayList<>();
                    for (int i8 = 0; i8 < links.length(); i8++) {
                        JSONObject jl = links.getJSONObject(i8);
                        ExtendedUserProfile.Link l = new ExtendedUserProfile.Link();
                        l.url = jl.getString("url");
                        l.title = jl.getString("name");
                        if (l.title == null || l.title.length() == 0) {
                            l.title = l.url;
                        }
                        l.subtitle = jl.optString("desc", "");
                        l.photo = jl.optString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50", null);
                        if (l.photo == null) {
                            int size = Global.displayDensity > 1.0f ? 100 : 50;
                            l.photo = l.url.contains("//openvk.xyz/") ? "http://openvk.xyz/images/lnkinner" + size + ".gif" : "http://openvk.xyz/images/lnkouter" + size + ".gif";
                        }
                        ep.links.add(l);
                    }
                }
                if (o2.has("contacts")) {
                    ep.contacts = new ArrayList<>();
                    JSONArray users = o2.optJSONArray("contacts_profiles");
                    HashMap<Integer, UserProfile> profiles = new HashMap<>();
                    if (users != null) {
                        for (int i9 = 0; i9 < users.length(); i9++) {
                            UserProfile p2 = new UserProfile(users.getJSONObject(i9));
                            profiles.put(Integer.valueOf(p2.uid), p2);
                        }
                    }
                    JSONArray contacts = o2.getJSONArray("contacts");
                    for (int i10 = 0; i10 < contacts.length(); i10++) {
                        JSONObject jc = contacts.getJSONObject(i10);
                        ExtendedUserProfile.Contact c = new ExtendedUserProfile.Contact();
                        c.title = jc.optString("desc", "");
                        if (jc.has("user_id")) {
                            c.user = profiles.get(Integer.valueOf(jc.getInt("user_id")));
                        }
                        c.email = jc.optString("email", null);
                        if (c.user != null || c.email != null) {
                            ep.contacts.add(c);
                        }
                    }
                }
            }
            ep.counters = new HashMap<>();
            JSONObject counters = o2.optJSONObject("counters");
            if (counters != null) {
                Iterator<String> keys = counters.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    ep.counters.put(k, Integer.valueOf(counters.getInt(k)));
                }
            }
            if (this.uid < 0) {
                ep.counters.put("members", Integer.valueOf(o2.optInt("members_count")));
            }
            ArrayList<Photo> photos = new ArrayList<>();
            if (o2.has("photos") && o2.optJSONObject("photos") != null && (jphotos = APIUtils.unwrapArray(o2, "photos").array) != null) {
                for (int i11 = 0; i11 < jphotos.length(); i11++) {
                    Photo photo = new Photo(jphotos.getJSONObject(i11));
                    photos.add(photo);
                }
            }
            if (o2.getJSONObject("status").has("audio")) {
                JSONObject jf = o2.getJSONObject("status").getJSONObject("audio");
                AudioFile file = new AudioFile(jf);
                ep.audioStatus = file;
                ep.activity = file.artist + " - " + file.title;
            }
            Result res = new Result();
            res.profile = ep;
            res.photos = photos;
            return res;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}