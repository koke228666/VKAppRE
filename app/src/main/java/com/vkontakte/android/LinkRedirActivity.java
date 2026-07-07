package com.vkontakte.android;

import android.app.Activity;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.support.v4.app.RemoteInput;
import android.widget.Toast;
import com.facebook.AppEventsConstants;
import com.google.android.gms.common.Scopes;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.APIUtils;
import com.vkontakte.android.api.BoardTopic;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.PhotoAlbum;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.VideoFile;
import com.vkontakte.android.api.audio.AudioGetById;
import com.vkontakte.android.api.board.BoardGetTopics;
import com.vkontakte.android.api.gifts.GiftsGet;
import com.vkontakte.android.api.gifts.GiftsResolveLink;
import com.vkontakte.android.api.photos.PhotosGetAlbums;
import com.vkontakte.android.api.video.VideoGetById;
import com.vkontakte.android.api.wall.WallGetById;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.data.Games;
import com.vkontakte.android.data.Messages;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import com.vkontakte.android.fragments.GiftSendFragment;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class LinkRedirActivity extends Activity {
    private static final List<String> NOT_DOMAINS = Arrays.asList("/support", "/settings", "/edit");
    private boolean forceInternal = false;
    private boolean otherApp;

    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        int id;
        int id2;
        super.onCreate(b);
        if (getIntent() == null) {
            finish();
            return;
        }
        Uri data = getIntent().getData();
        if (getIntent().getData() == null) {
            Toast.makeText(this, R.string.error, 0).show();
            finish();
            return;
        }
        String url = data.toString();
        if ("content".equals(data.getScheme())) {
            try {
                Cursor cursor = getContentResolver().query(getIntent().getData(), new String[]{"data1"}, null, null, null);
                cursor.moveToFirst();
                int uid = cursor.getInt(cursor.getColumnIndex("data1"));
                String ctype = getIntent().getType();
                if ("vnd.android.cursor.item/vnd.com.vkontakte.android.profile".equals(ctype)) {
                    Bundle args = new Bundle();
                    args.putInt("id", uid);
                    Navigate.to("ProfileFragment", args, this);
                } else if ("vnd.android.cursor.item/vnd.com.vkontakte.android.sendmsg".equals(ctype)) {
                    openChat(uid);
                }
            } catch (Exception e) {
            }
            finish();
            return;
        }
        if ("vklink".equals(data.getScheme())) {
            url = data.toString().split("\\?", 2)[1];
            this.forceInternal = "internal".equals(data.getHost());
        } else if ("vkontakte".equals(data.getScheme())) {
            if (Scopes.PROFILE.equals(data.getHost())) {
                int uid2 = safeParseInt(data.getPathSegments().get(0));
                Bundle args2 = new Bundle();
                args2.putInt("id", uid2);
                finish();
                Navigate.to("ProfileFragment", args2, this);
                return;
            }
            if ("search".equals(data.getHost())) {
                String dt = data.toString();
                String q = dt.split("/", 4)[3];
                Bundle args3 = new Bundle();
                args3.putString("q", q);
                Navigate.to("NewsSearchFragment", args3, this);
                finish();
                return;
            }
            if ("chat".equals(data.getHost())) {
                String title = data.getQueryParameter("title");
                String photo = data.getQueryParameter("photo");
                int uid3 = safeParseInt(data.getQueryParameter("peer"));
                Bundle args4 = new Bundle();
                args4.putInt("id", uid3);
                args4.putCharSequence("title", title);
                if (photo != null) {
                    args4.putCharSequence("photo", photo);
                }
                Intent intent = new Intent(VKApplication.context, (Class<?>) FragmentWrapperActivity.class);
                intent.putExtra("class", "ChatFragment");
                intent.putExtra("args", args4);
                if (AppStateTracker.getCurrentActivity() != null && !AppStateTracker.isInBackground()) {
                    AppStateTracker.getCurrentActivity().startActivity(intent);
                } else {
                    startActivity(intent);
                }
                finish();
                return;
            }
            if ("reply".equals(data.getHost())) {
                Bundle x = RemoteInput.getResultsFromIntent(getIntent());
                String hash = data.getQueryParameter("hash");
                String rhash = getSharedPreferences(null, 0).getString("msg_reply_hash", "");
                if (rhash.equals(hash)) {
                    int peer = safeParseInt(data.getQueryParameter("peer"));
                    String text = x.get("voice_reply") + "";
                    if (peer != 0) {
                        Messages.send(peer, text, new ArrayList(), null, 0);
                    }
                }
                finish();
                return;
            }
            if ("app".equals(data.getHost())) {
                String pkg = data.getQueryParameter("pkg");
                Games.open(pkg, new Bundle(), this, safeParseInt(data.getQueryParameter("id")), "", "push");
                finish();
                return;
            }
        } else {
            this.otherApp = true;
        }
        if (!url.startsWith("http://") && !url.startsWith("https://") && !url.startsWith("vkontakte://")) {
            url = "http://" + url;
        }
        final Uri uri = Uri.parse(url);
        if (getIntent().getBooleanExtra("force_browser", false)) {
            openBrowser(uri);
            finish();
            return;
        }
        if (uri.getHost().equals("vkontakte.ru") || uri.getHost().equals("openvk.xyz") || uri.getHost().equals("openvk.xyz") || uri.getScheme().equals("vkontakte")) {
            String path = uri.getPath();
            boolean notDomain = false;
            if (uri.getQueryParameter("z") != null) {
                path = "/" + uri.getQueryParameter("z").split("\\/")[0];
                url = uri.getScheme() + "://openvk.xyz" + path;
                notDomain = true;
            } else if (uri.getQueryParameter("w") != null) {
                path = "/" + uri.getQueryParameter("w").split("\\/")[0];
                url = uri.getScheme() + "://openvk.xyz" + path;
                notDomain = true;
            }
            if (path.equals("/away") || path.equals("/away.php")) {
                openBrowser(uri);
                finish();
                return;
            }
            if (path.equals("/apps")) {
                Bundle args5 = new Bundle();
                args5.putBoolean("from_notification", uri.getQueryParameter("from_notification") != null);
                Navigate.to("GamesFragment", args5, this);
                setResult(-1);
                finish();
                return;
            }
            if (path.equals("/friends")) {
                Bundle args6 = new Bundle();
                if (uri.getQueryParameter("id") != null && (id2 = safeParseInt(uri.getQueryParameter("id"))) > 0) {
                    args6.putInt(GiftCategoryFragment.Extra.User, id2);
                }
                Navigate.to("FriendsFragment", args6, this);
                setResult(-1);
                finish();
                return;
            }
            if (path.equals("/groups")) {
                Bundle args7 = new Bundle();
                if (uri.getQueryParameter("id") != null && (id = safeParseInt(uri.getQueryParameter("id"))) > 0) {
                    args7.putInt(GiftCategoryFragment.Extra.User, id);
                }
                Navigate.to("GroupsFragment", args7, this);
                setResult(-1);
                finish();
                return;
            }
            if (path.equals("/search")) {
                if ("communities".equals(data.getQueryParameter("section"))) {
                    Navigate.to("GroupsFragment", new Bundle(), this);
                    setResult(-1);
                    finish();
                    return;
                } else if ("statuses".equals(data.getQueryParameter("section"))) {
                    Navigate.to("NewsSearchFragment", new Bundle(), this);
                    setResult(-1);
                    finish();
                    return;
                }
            }
            if (path.equals("/fave")) {
                Bundle args8 = new Bundle();
                if ("likes_posts".equals(data.getQueryParameter("section"))) {
                    args8.putInt("tab", 3);
                }
                if ("likes_photo".equals(data.getQueryParameter("section"))) {
                    args8.putInt("tab", 1);
                }
                if ("likes_video".equals(data.getQueryParameter("section"))) {
                    args8.putInt("tab", 0);
                }
                if ("links".equals(data.getQueryParameter("section"))) {
                    args8.putInt("tab", 4);
                }
                Navigate.to("FaveFragment", args8, this);
                setResult(-1);
                finish();
                return;
            }
            if (path.equals("/mail") || path.equals("/im")) {
                Navigate.to("DialogsFragment", new Bundle(), this);
                finish();
                return;
            }
            if (path.equals("/feed")) {
                String section = uri.getQueryParameter("section");
                if ("notifications".equals(section)) {
                    Navigate.to("FeedbackFragment", new Bundle(), this);
                } else {
                    Navigate.to("NewsfeedFragment", new Bundle(), this);
                }
                setResult(-1);
                finish();
                return;
            }
            if (path.matches("^/ru/.+$")) {
                Pattern ptn = Pattern.compile("/ru/(.+)");
                Matcher matcher = ptn.matcher(path);
                matcher.find();
                String title2 = matcher.group(1);
                Intent intent2 = new Intent(this, (Class<?>) WikiViewActivity.class);
                intent2.putExtra("title", title2);
                startActivity(intent2);
                setResult(-1);
                finish();
                return;
            }
            if (path.matches("^/[a-zA-Z0-9\\._]+/[^/]+$")) {
                Pattern ptn2 = Pattern.compile("/([a-zA-Z0-9\\._]+)/(.+)");
                Matcher matcher2 = ptn2.matcher(path);
                matcher2.find();
                String domain = matcher2.group(1);
                String query = "#" + Uri.decode(matcher2.group(2));
                if (!"dev".equals(domain)) {
                    Bundle args9 = new Bundle();
                    args9.putString("q", query);
                    args9.putString("domain", domain);
                    Navigate.to("NewsSearchFragment", args9, this);
                    setResult(-1);
                    finish();
                    return;
                }
            }
            if (uri.getQueryParameter("q") != null && path.matches("/wall[-0-9]+")) {
                Pattern ptn3 = Pattern.compile("/wall([-0-9]+)");
                Matcher m = ptn3.matcher(path);
                m.find();
                int uid4 = safeParseInt(m.group(1));
                String query2 = uri.getQueryParameter("q");
                Bundle args10 = new Bundle();
                args10.putString("q", query2);
                args10.putString("domain", (uid4 < 0 ? "club" : "id") + Math.abs(uid4));
                Navigate.to("NewsSearchFragment", args10, this);
                setResult(-1);
                finish();
                return;
            }
            if (path.matches("/tag[0-9]+")) {
                finish();
                Pattern ptn4 = Pattern.compile("/tag([0-9]+)");
                Matcher m2 = ptn4.matcher(url);
                m2.find();
                new PhotosGetAlbums(safeParseInt(m2.group(1)), true).setCallback(new Callback<PhotosGetAlbums.Result>() { // from class: com.vkontakte.android.LinkRedirActivity.1
                    @Override // com.vkontakte.android.api.Callback
                    public void success(PhotosGetAlbums.Result r) {
                        r.albums.addAll(r.system);
                        for (PhotoAlbum a : r.albums) {
                            if (a.id == -9000) {
                                Bundle args11 = new Bundle();
                                args11.putParcelable("album", a);
                                Navigate.to("PhotoListFragment", args11, LinkRedirActivity.this);
                            }
                        }
                        LinkRedirActivity.this.setResult(-1);
                        LinkRedirActivity.this.finish();
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse error) {
                        LinkRedirActivity.this.finish();
                    }
                }).wrapProgress(this).exec(this);
                return;
            }
            if (path.matches("/(photos|albums)[-0-9]+")) {
                setResult(-1);
                finish();
                Pattern ptn5 = Pattern.compile("/(?:photos|albums)([-0-9]+)");
                Matcher m3 = ptn5.matcher(url);
                m3.find();
                int uid5 = safeParseInt(m3.group(1));
                Bundle args11 = new Bundle();
                args11.putInt(GiftCategoryFragment.Extra.User, uid5);
                args11.putCharSequence("title", getResources().getString(R.string.albums));
                Navigate.to("PhotoAlbumsFragment", args11, this);
                return;
            }
            if (path.matches("/(videos)[-0-9]+")) {
                setResult(-1);
                finish();
                Pattern ptn6 = Pattern.compile("/(?:videos)([-0-9]+)");
                Matcher m4 = ptn6.matcher(url);
                m4.find();
                int uid6 = safeParseInt(m4.group(1));
                Bundle args12 = new Bundle();
                args12.putInt(GiftCategoryFragment.Extra.User, uid6);
                Navigate.to("TabbedVideoListFragment", args12, this);
                return;
            }
            if (path.matches("/(id|wall)[-0-9]+")) {
                setResult(-1);
                finish();
                Pattern ptn7 = Pattern.compile("/(?:id|wall)([-0-9]+)");
                Matcher m5 = ptn7.matcher(url);
                m5.find();
                int uid7 = safeParseInt(m5.group(1));
                Bundle args13 = new Bundle();
                args13.putInt("id", uid7);
                Navigate.to("ProfileFragment", args13, this);
                return;
            }
            if (path.matches("/write[-0-9]+")) {
                Pattern ptn8 = Pattern.compile("/write([-0-9]+)");
                Matcher m6 = ptn8.matcher(url);
                m6.find();
                openChat(safeParseInt(m6.group(1)));
                setResult(-1);
                finish();
                return;
            }
            if (path.matches("/docs[-0-9]*")) {
                Pattern ptn9 = Pattern.compile("/docs([-0-9]*)");
                Matcher m7 = ptn9.matcher(url);
                m7.find();
                int uid8 = safeParseInt(m7.group(1));
                Bundle args14 = new Bundle();
                if (uid8 != 0) {
                    args14.putInt("oid", uid8);
                }
                Navigate.to("DocumentsFragment", args14, this);
                setResult(-1);
                finish();
                return;
            }
            if (path.matches("/(club|event|public)[0-9]+")) {
                setResult(-1);
                finish();
                Pattern ptn10 = Pattern.compile("/(?:club|event|public)([0-9]+)");
                Matcher m8 = ptn10.matcher(url);
                m8.find();
                int uid9 = -safeParseInt(m8.group(1));
                Bundle args15 = new Bundle();
                args15.putInt("id", uid9);
                Navigate.to("ProfileFragment", args15, this);
                return;
            }
            if (path.matches("/board[0-9]+")) {
                setResult(-1);
                finish();
                Pattern ptn11 = Pattern.compile("/board([0-9]+)");
                Matcher m9 = ptn11.matcher(url);
                m9.find();
                int uid10 = safeParseInt(m9.group(1));
                Bundle args16 = new Bundle();
                args16.putInt("gid", uid10);
                Navigate.to("BoardTopicsFragment", args16, this);
                return;
            }
            if (path.matches("/album[-0-9]+_[-0-9]+")) {
                overridePendingTransition(0, 0);
                Pattern ptn12 = Pattern.compile("/album([-0-9]+)_([-0-9]+)");
                Matcher m10 = ptn12.matcher(url);
                m10.find();
                int oid = safeParseInt(m10.group(1));
                int _aid = safeParseInt(m10.group(2));
                if (AppEventsConstants.EVENT_PARAM_VALUE_NO.equals(m10.group(2))) {
                    _aid = -6;
                } else if ("00".equals(m10.group(2))) {
                    _aid = -7;
                } else if ("000".equals(m10.group(2))) {
                    _aid = -15;
                }
                final int aid = _aid;
                new APIRequest("execute.getPhotoAlbum").param("owner_id", oid).param("album_id", aid).setCallback(new Callback<JSONObject>() { // from class: com.vkontakte.android.LinkRedirActivity.2
                    @Override // com.vkontakte.android.api.Callback
                    public void success(JSONObject o) {
                        boolean z = false;
                        try {
                            JSONArray ja = APIUtils.unwrapArray(o, "response").array;
                            PhotoAlbum a = null;
                            int i = 0;
                            while (true) {
                                if (i >= ja.length()) {
                                    break;
                                }
                                if (ja.getJSONObject(i).getInt("id") != aid) {
                                    i++;
                                } else {
                                    a = new PhotoAlbum(ja.getJSONObject(i));
                                    break;
                                }
                            }
                            if (a == null) {
                                Toast.makeText(LinkRedirActivity.this, R.string.access_error, 0).show();
                                LinkRedirActivity.this.finish();
                                return;
                            }
                            LinkRedirActivity.this.setResult(-1);
                            LinkRedirActivity.this.finish();
                            Bundle args17 = new Bundle();
                            args17.putParcelable("album", a);
                            LinkRedirActivity linkRedirActivity = LinkRedirActivity.this;
                            if (Build.VERSION.SDK_INT >= 14 && !Build.BRAND.toLowerCase().contains("zte")) {
                                z = true;
                            }
                            Navigate.to("PhotoListFragment", args17, linkRedirActivity, z, -1, -1);
                        } catch (Exception x2) {
                            Log.w("vk", x2);
                            LinkRedirActivity.this.finish();
                            LinkRedirActivity.this.openBrowser(uri);
                        }
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse error) {
                        LinkRedirActivity.this.finish();
                        LinkRedirActivity.this.openBrowser(uri);
                    }
                }).wrapProgress(this).exec(this);
                return;
            }
            if (path.equals("/pages") && uri.getQueryParameter("oid") != null && uri.getQueryParameter("p") != null) {
                int oid2 = safeParseInt(uri.getQueryParameter("oid"));
                String title3 = uri.getQueryParameter("p").replace('_', ' ');
                Intent intent3 = new Intent(this, (Class<?>) WikiViewActivity.class);
                intent3.putExtra("oid", oid2);
                intent3.putExtra("title", title3);
                startActivity(intent3);
                setResult(-1);
                finish();
                return;
            }
            if (path.matches("/video[-0-9]+_[0-9]+")) {
                Pattern ptn13 = Pattern.compile("/video([-0-9]+)_([0-9]+)");
                Matcher m11 = ptn13.matcher(url);
                m11.find();
                int oid3 = safeParseInt(m11.group(1));
                int vid = safeParseInt(m11.group(2));
                new VideoGetById(oid3, vid, null).setCallback(new Callback<VideoFile>() { // from class: com.vkontakte.android.LinkRedirActivity.3
                    @Override // com.vkontakte.android.api.Callback
                    public void success(VideoFile video) {
                        LinkRedirActivity.this.setResult(-1);
                        LinkRedirActivity.this.finish();
                        Intent intent4 = new Intent(LinkRedirActivity.this, (Class<?>) NewVideoPlayerActivity.class);
                        intent4.putExtra("file", video);
                        LinkRedirActivity.this.startActivity(intent4);
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse error) {
                        LinkRedirActivity.this.finish();
                        LinkRedirActivity.this.openBrowser(uri);
                    }
                }).wrapProgress(this).exec();
                return;
            }
            if (path.matches("/topic[-0-9]+_[0-9]+")) {
                overridePendingTransition(0, 0);
                Pattern ptn14 = Pattern.compile("/topic([-0-9]+)_([0-9]+)");
                Matcher m12 = ptn14.matcher(url);
                m12.find();
                final int oid4 = -safeParseInt(m12.group(1));
                final int tid = safeParseInt(m12.group(2));
                new BoardGetTopics(oid4, tid).setCallback(new Callback<BoardGetTopics.Result>() { // from class: com.vkontakte.android.LinkRedirActivity.4
                    @Override // com.vkontakte.android.api.Callback
                    public void success(BoardGetTopics.Result res) {
                        LinkRedirActivity.this.setResult(-1);
                        LinkRedirActivity.this.finish();
                        BoardTopic topic = res.topics.get(0);
                        Bundle args17 = new Bundle();
                        args17.putCharSequence("title", topic.title);
                        args17.putInt("gid", oid4);
                        args17.putInt("tid", tid);
                        if ((topic.flags & 1) > 0) {
                            args17.putInt("is_closed", 1);
                        }
                        Navigate.to("BoardTopicViewFragment", args17, LinkRedirActivity.this);
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse error) {
                        LinkRedirActivity.this.finish();
                        LinkRedirActivity.this.openBrowser(uri);
                    }
                }).wrapProgress(this).exec();
                return;
            }
            if (path.matches("/page[-0-9]+_[0-9]+")) {
                Pattern ptn15 = Pattern.compile("/page([-0-9]+)_([0-9]+)");
                Matcher m13 = ptn15.matcher(url);
                m13.find();
                int oid5 = safeParseInt(m13.group(1));
                int pid = safeParseInt(m13.group(2));
                Intent intent4 = new Intent(this, (Class<?>) WikiViewActivity.class);
                intent4.putExtra("oid", oid5);
                intent4.putExtra("pid", pid);
                startActivity(intent4);
                setResult(-1);
                finish();
                return;
            }
            if (path.matches("/note[-0-9]+_[0-9]+")) {
                Pattern ptn16 = Pattern.compile("/note([-0-9]+)_([0-9]+)");
                Matcher m14 = ptn16.matcher(url);
                m14.find();
                int oid6 = safeParseInt(m14.group(1));
                int pid2 = safeParseInt(m14.group(2));
                Intent intent5 = new Intent(this, (Class<?>) WikiViewActivity.class);
                intent5.putExtra("oid", oid6);
                intent5.putExtra("nid", pid2);
                startActivity(intent5);
                setResult(-1);
                finish();
                return;
            }
            if (path.matches("/photo[-_0-9]+")) {
                try {
                    Activity.class.getMethod("overridePendingTransition", Integer.TYPE, Integer.TYPE).invoke(this, 0, 0);
                } catch (Exception e2) {
                }
                Pattern ptn17 = Pattern.compile("/photo([-_0-9]+)");
                Matcher m15 = ptn17.matcher(url);
                m15.find();
                new APIRequest("photos.getById").param("photos", m15.group(1)).param("extended", 1).param("photo_sizes", 1).setCallback(new Callback<JSONObject>() { // from class: com.vkontakte.android.LinkRedirActivity.5
                    @Override // com.vkontakte.android.api.Callback
                    public void success(JSONObject o) {
                        try {
                            JSONObject jp = o.getJSONArray("response").getJSONObject(0);
                            LinkRedirActivity.this.setResult(-1);
                            LinkRedirActivity.this.finish();
                            Photo photo2 = new Photo(jp);
                            ArrayList<Photo> al = new ArrayList<>();
                            al.add(photo2);
                            Bundle args17 = new Bundle();
                            args17.putParcelableArrayList("list", al);
                            args17.putInt("position", 0);
                            Navigate.to("PhotoViewerFragment", args17, LinkRedirActivity.this, true, 0, 0);
                        } catch (Exception e3) {
                            LinkRedirActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.LinkRedirActivity.5.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    Toast.makeText(LinkRedirActivity.this, R.string.error, 0).show();
                                }
                            });
                        }
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse error) {
                        LinkRedirActivity.this.finish();
                        LinkRedirActivity.this.openBrowser(uri);
                    }
                }).wrapProgress(this).exec();
                return;
            }
            if (path.matches("/wall[-0-9]+_[0-9]+")) {
                overridePendingTransition(0, 0);
                Pattern ptn18 = Pattern.compile("wall([-0-9]+_[0-9]+)");
                Matcher m16 = ptn18.matcher(url);
                m16.find();
                String post = m16.group(1);
                new WallGetById(new String[]{post}).setCallback(new SimpleCallback<NewsEntry[]>(this) { // from class: com.vkontakte.android.LinkRedirActivity.6
                    @Override // com.vkontakte.android.api.Callback
                    public void success(NewsEntry[] news) {
                        LinkRedirActivity.this.setResult(-1);
                        LinkRedirActivity.this.finish();
                        if (news.length == 0) {
                            LinkRedirActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.LinkRedirActivity.6.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    Toast.makeText(LinkRedirActivity.this, R.string.post_not_found, 0).show();
                                }
                            });
                            return;
                        }
                        Bundle args17 = new Bundle();
                        args17.putParcelable("entry", news[0]);
                        if (uri.getQueryParameter("reply") != null) {
                            args17.putInt("comment", LinkRedirActivity.this.safeParseInt(uri.getQueryParameter("reply")));
                        }
                        Navigate.to("PostViewFragment", args17, LinkRedirActivity.this);
                    }

                    @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse err) {
                        LinkRedirActivity.this.finish();
                        if (err.code != -1) {
                            LinkRedirActivity.this.openBrowser(uri);
                        } else {
                            super.fail(err);
                        }
                    }
                }).wrapProgress(this).exec();
                return;
            }
            if (path.matches("/audio[-0-9]+_[0-9]+")) {
                overridePendingTransition(0, 0);
                Pattern ptn19 = Pattern.compile("audio([-0-9]+_[0-9]+)");
                Matcher m17 = ptn19.matcher(url);
                m17.find();
                String post2 = m17.group(1);
                Vector<String> al = new Vector<>();
                al.add(post2);
                new AudioGetById(al).setCallback(new Callback<ArrayList<AudioFile>>() { // from class: com.vkontakte.android.LinkRedirActivity.7
                    @Override // com.vkontakte.android.api.Callback
                    public void success(ArrayList<AudioFile> res) {
                        LinkRedirActivity.this.setResult(-1);
                        LinkRedirActivity.this.finish();
                        if (res.size() == 0) {
                            LinkRedirActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.LinkRedirActivity.7.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    Toast.makeText(LinkRedirActivity.this, R.string.post_not_found, 0).show();
                                }
                            });
                            return;
                        }
                        AudioFile af = res.get(0);
                        Intent intent6 = new Intent(LinkRedirActivity.this, (Class<?>) AudioPlayerService.class);
                        intent6.putExtra("action", 1);
                        intent6.putExtra("file", af);
                        LinkRedirActivity.this.startService(intent6);
                        Intent intent22 = new Intent(LinkRedirActivity.this, (Class<?>) AudioPlayerService.class);
                        intent22.putExtra("action", 4);
                        LinkRedirActivity.this.startService(intent22);
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse err) {
                        LinkRedirActivity.this.finish();
                        LinkRedirActivity.this.openBrowser(uri);
                    }
                }).wrapProgress(this).exec();
                return;
            }
            if (path.matches("/gifts[0-9]+")) {
                overridePendingTransition(0, 0);
                Pattern ptn20 = Pattern.compile("/gifts([0-9]+)");
                Matcher m18 = ptn20.matcher(path);
                if (m18.find()) {
                    new GiftsResolveLink(m18.group(1)).setCallback(new Callback<GiftsGet.UserProfile>() { // from class: com.vkontakte.android.LinkRedirActivity.8
                        @Override // com.vkontakte.android.api.Callback
                        public void success(GiftsGet.UserProfile result) {
                            if (!result.can_see_gifts) {
                                new VKAlertDialog.Builder(LinkRedirActivity.this).setTitle(R.string.error).setMessage(R.string.gifts_privacy_error).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.LinkRedirActivity.8.2
                                    @Override // android.content.DialogInterface.OnCancelListener
                                    public void onCancel(DialogInterface dialog) {
                                        LinkRedirActivity.this.setResult(-1);
                                        LinkRedirActivity.this.finish();
                                    }
                                }).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.LinkRedirActivity.8.1
                                    @Override // android.content.DialogInterface.OnClickListener
                                    public void onClick(DialogInterface dialog, int which) {
                                        dialog.cancel();
                                    }
                                }).show();
                                return;
                            }
                            Bundle args17 = new Bundle();
                            args17.putParcelable("user", result);
                            args17.putCharSequence("title", LinkRedirActivity.this.getResources().getString(R.string.gifts_of_placeholder, result.first_name_gen));
                            Navigate.to("ProfileGiftsFragment", args17, LinkRedirActivity.this);
                            LinkRedirActivity.this.setResult(-1);
                            LinkRedirActivity.this.finish();
                        }

                        @Override // com.vkontakte.android.api.Callback
                        public void fail(APIRequest.ErrorResponse error) {
                            LinkRedirActivity.this.finish();
                            LinkRedirActivity.this.openBrowser(uri);
                        }
                    }).wrapProgress(this).exec();
                    return;
                }
                return;
            }
            if (path.matches("/[A-Za-z0-9\\._]+") && !notDomain && !NOT_DOMAINS.contains(path)) {
                try {
                    Activity.class.getMethod("overridePendingTransition", Integer.TYPE, Integer.TYPE).invoke(this, 0, 0);
                } catch (Exception e3) {
                }
                Pattern ptn21 = Pattern.compile("/([A-Za-z0-9\\._]+)");
                Matcher m19 = ptn21.matcher(path);
                m19.find();
                String scrName = m19.group(1);
                new APIRequest("resolveScreenName").param("screen_name", scrName).setCallback(new Callback<JSONObject>() { // from class: com.vkontakte.android.LinkRedirActivity.9
                    @Override // com.vkontakte.android.api.Callback
                    public void success(JSONObject o) {
                        try {
                            JSONObject r = o.optJSONObject("response");
                            if (r == null || !r.has("type")) {
                                LinkRedirActivity.this.openBrowser(uri);
                                LinkRedirActivity.this.finish();
                            } else {
                                String type = r.getString("type");
                                if ("user".equals(type)) {
                                    Bundle args17 = new Bundle();
                                    args17.putInt("id", r.getInt("object_id"));
                                    Navigate.to("ProfileFragment", args17, LinkRedirActivity.this);
                                    LinkRedirActivity.this.setResult(-1);
                                    LinkRedirActivity.this.finish();
                                } else if (!"group".equals(type)) {
                                    LinkRedirActivity.this.openBrowser(uri);
                                    LinkRedirActivity.this.finish();
                                } else {
                                    Bundle args18 = new Bundle();
                                    args18.putInt("id", -r.getInt("object_id"));
                                    Navigate.to("ProfileFragment", args18, LinkRedirActivity.this);
                                    LinkRedirActivity.this.setResult(-1);
                                    LinkRedirActivity.this.finish();
                                }
                            }
                        } catch (Exception x2) {
                            Log.w("vk", x2);
                        }
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse error) {
                        LinkRedirActivity.this.openBrowser(uri);
                        LinkRedirActivity.this.finish();
                    }
                }).wrapProgress(this).exec();
                return;
            }
        }
        if (!"openvk.xyz".equals(uri.getAuthority()) && !"openvk.xyz".equals(uri.getAuthority()) && !"vkontakte.ru".equals(uri.getAuthority()) && !getIntent().getBooleanExtra("no_browser", false)) {
            startActivity(new Intent("android.intent.action.VIEW", new Uri.Builder().scheme(VKApplication.context.getSharedPreferences(null, 0).getBoolean("forceHTTPS", false) ? "https" : "http").authority("openvk.xyz").path("/away").appendQueryParameter(GiftSendFragment.Extra.To, uri.toString()).appendQueryParameter("utf", AppEventsConstants.EVENT_PARAM_VALUE_YES).build()));
        } else {
            openBrowser(uri);
        }
        if (!getIntent().getBooleanExtra("no_browser", false)) {
            setResult(-1);
        }
        finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openBrowser(Uri uri) {
        Uri uri2;
        if (!getIntent().getBooleanExtra("no_browser", false)) {
            if (this.forceInternal) {
                Intent intent = new Intent(this, (Class<?>) ValidationActivity.class);
                intent.putExtra("url", uri.toString());
                if (getIntent().hasExtra("device_token")) {
                    intent.putExtra("device_token", getIntent().getStringExtra("device_token"));
                }
                startActivity(intent);
                return;
            }
            Log.e("vk", "unrecognized link: " + uri);
            if ("vkontakte".equals(uri.getScheme())) {
                runOnUiThread(new Runnable() { // from class: com.vkontakte.android.LinkRedirActivity.10
                    @Override // java.lang.Runnable
                    public void run() {
                        Toast.makeText(LinkRedirActivity.this, R.string.link_not_supported, 0).show();
                    }
                });
                return;
            }
            if ("openvk.xyz".equals(uri.getAuthority()) || "openvk.xyz".equals(uri.getAuthority()) || "vkontakte.ru".equals(uri.getAuthority())) {
                uri2 = uri.buildUpon().scheme(VKApplication.context.getSharedPreferences(null, 0).getBoolean("forceHTTPS", false) ? "https" : "http").build();
            } else {
                uri2 = new Uri.Builder().scheme(VKApplication.context.getSharedPreferences(null, 0).getBoolean("forceHTTPS", false) ? "https" : "http").authority("openvk.xyz").path("/away").appendQueryParameter(GiftSendFragment.Extra.To, uri.toString()).appendQueryParameter("utf", AppEventsConstants.EVENT_PARAM_VALUE_YES).build();
            }
            boolean unsupportedLink = false;
            if (this.otherApp && ("openvk.xyz".equals(uri.getHost()) || "openvk.xyz".equals(uri.getHost()) || "vkontakte.ru".equals(uri.getHost()))) {
                unsupportedLink = true;
                runOnUiThread(new Runnable() { // from class: com.vkontakte.android.LinkRedirActivity.11
                    @Override // java.lang.Runnable
                    public void run() {
                        Toast.makeText(LinkRedirActivity.this, R.string.link_not_supported, 0).show();
                    }
                });
            }
            List<ResolveInfo> resolveInfo = getPackageManager().queryIntentActivities(new Intent("android.intent.action.VIEW", uri2), 0);
            if (resolveInfo != null && resolveInfo.size() <= 2) {
                boolean foundSelf = false;
                Intent intent2 = new Intent("android.intent.action.VIEW", uri2);
                for (ResolveInfo info : resolveInfo) {
                    if (!BuildConfig.APPLICATION_ID.equals(info.activityInfo.packageName)) {
                        intent2.setClassName(info.activityInfo.packageName, info.activityInfo.name);
                        startActivity(intent2);
                        return;
                    }
                    foundSelf = true;
                }
                if (resolveInfo.size() == 1 && foundSelf) {
                    Toast.makeText(this, R.string.error, 0).show();
                    return;
                }
            }
            Intent intent3 = new Intent("android.intent.action.VIEW", uri2);
            if (unsupportedLink) {
                ResolveInfo info2 = getPackageManager().resolveActivity(new Intent("android.intent.action.VIEW", Uri.parse("http://vk.qwe")), 0);
                intent3.setComponent(new ComponentName(info2.activityInfo.packageName, info2.activityInfo.name));
            }
            startActivity(intent3);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int safeParseInt(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return 0;
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        AppStateTracker.onActivityResumed(this);
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
        AppStateTracker.onActivityPaused();
    }

    private void openChat(final int uid) {
        if (uid < 2000000000) {
            ArrayList<Integer> al = new ArrayList<>();
            al.add(Integer.valueOf(uid));
            Friends.getUsers(al, new Friends.GetUsersCallback() { // from class: com.vkontakte.android.LinkRedirActivity.12
                @Override // com.vkontakte.android.data.Friends.GetUsersCallback
                public void onUsersLoaded(ArrayList<UserProfile> users) {
                    UserProfile p = users.get(0);
                    Bundle args = new Bundle();
                    args.putInt("id", p.uid);
                    args.putCharSequence("title", p.fullName);
                    args.putCharSequence("photo", p.photo);
                    Navigate.to("ChatFragment", args, LinkRedirActivity.this);
                }
            });
            return;
        }
        Messages.getChatUsers(uid - 2000000000, new Messages.GetChatUsersCallback() { // from class: com.vkontakte.android.LinkRedirActivity.13
            @Override // com.vkontakte.android.data.Messages.GetChatUsersCallback
            public void onUsersLoaded(ArrayList<ChatUser> users, String title, String photo) {
                Bundle args = new Bundle();
                args.putInt("id", uid);
                args.putCharSequence("title", title);
                Navigate.to("ChatFragment", args, LinkRedirActivity.this);
            }
        });
    }
}
