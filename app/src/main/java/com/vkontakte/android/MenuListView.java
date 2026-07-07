package com.vkontakte.android;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.view.MotionEventCompat;
import android.support.v4.widget.DrawerLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.StateSet;
import android.view.View;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.vkontakte.android.AudioPlayerService;
import com.vkontakte.android.api.Group;
import com.vkontakte.android.cache.Cache;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.data.Groups;
import com.vkontakte.android.data.Posts;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import com.vkontakte.android.ui.FragmentHelper;
import com.vkontakte.android.ui.MultiSectionAdapter;
import com.vkontakte.android.ui.NavigationDrawerDelegate;
import com.vkontakte.android.ui.PaddingColorDrawable;
import com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class MenuListView extends FrameLayout {
    public static MenuListView lastInstance;
    private MenuAdapter adapter;
    private AudioPlayerService.AttachViewCallback audioCallback;
    private ArrayList<UserProfile> friends;
    private ArrayList<Group> groups;
    private int[] iconsRes;
    private ListImageLoaderWrapper imgLoader;
    private boolean isTopLevel;
    public int itemPadding;
    private ArrayList<MenuItem> items;
    private long lastClick;
    public ListView list;
    private Listener listener;

    @Nullable
    private NavigationDrawerDelegate navDelegate;
    private Drawable playerShadow;
    private View playerView;
    private BroadcastReceiver receiver;
    private View searchBox;
    private boolean touchInPlayer;
    private String userName;
    private String userPhoto;
    public static HashMap<String, Integer> counters = new HashMap<>();
    private static String reminderText = null;
    public static Bundle reminderInfo = new Bundle();
    private static Drawable[] icons = null;

    public interface Listener {
        void onCommunitySelected(int i, boolean z);

        void onMenuItemSelected(int i, boolean z);

        void onUserSelected(int i, boolean z);
    }

    public MenuListView(Context context, NavigationDrawerDelegate navDelegate, boolean topLevel) {
        super(context);
        this.items = new ArrayList<>();
        this.groups = new ArrayList<>();
        this.friends = new ArrayList<>();
        this.touchInPlayer = false;
        this.lastClick = 0L;
        this.iconsRes = new int[]{0, R.drawable.ic_left_news, R.drawable.ic_left_feedback, R.drawable.ic_left_messages, R.drawable.ic_left_friends, R.drawable.ic_left_groups, R.drawable.ic_left_photos, R.drawable.ic_left_videos, R.drawable.ic_left_music, R.drawable.ic_left_games, R.drawable.ic_left_fave, R.drawable.ic_left_search, R.drawable.ic_left_settings, R.drawable.ic_left_help};
        this.receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.MenuListView.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                if (Friends.ACTION_FRIEND_LIST_CHANGED.equals(intent.getAction())) {
                    MenuListView.this.friends.clear();
                    Friends.getFriends(MenuListView.this.friends);
                    if (MenuListView.this.friends.size() > 5) {
                        MenuListView.this.friends.subList(5, MenuListView.this.friends.size()).clear();
                    }
                    MenuListView.this.updateList();
                }
                if (Groups.ACTION_GROUP_LIST_CHANGED.equals(intent.getAction())) {
                    MenuListView.this.groups.clear();
                    Groups.getGroups(MenuListView.this.groups);
                    if (MenuListView.this.groups.size() > 5) {
                        MenuListView.this.groups.subList(5, MenuListView.this.groups.size()).clear();
                    }
                    MenuListView.this.updateList();
                }
                if (LongPollService.ACTION_USER_PRESENCE.equals(intent.getAction())) {
                    int uid = intent.getIntExtra(GiftCategoryFragment.Extra.User, 0);
                    for (UserProfile p : MenuListView.this.friends) {
                        if (p.uid == uid) {
                            p.online = intent.getIntExtra("online", 0);
                            MenuListView.this.updateList();
                        }
                    }
                }
                if (NetworkStateReceiver.ACTION_GROUPS_UPDATED.equals(intent.getAction())) {
                    MenuListView.this.groups.clear();
                    Groups.getGroups(MenuListView.this.groups);
                    if (MenuListView.this.groups.size() > 5) {
                        MenuListView.this.groups.subList(5, MenuListView.this.groups.size()).clear();
                    }
                    MenuListView.this.updateList();
                }
                if (Posts.ACTION_USER_PHOTO_CHANGED.equals(intent.getAction()) && intent.getIntExtra("id", 0) == Global.uid) {
                    MenuListView.this.userPhoto = intent.getStringExtra("photo");
                    MenuListView.this.updateList();
                    MenuListView.this.imgLoader.updateImages();
                }
                if (Posts.ACTION_USER_NAME_CHANGED.equals(intent.getAction())) {
                    MenuListView.this.userName = intent.getStringExtra("name");
                    MenuListView.this.updateList();
                    MenuListView.this.imgLoader.updateImages();
                }
                if (LongPollService.ACTION_COUNTERS_UPDATED.equals(intent.getAction())) {
                    MenuListView.counters.put("friends", Integer.valueOf(LongPollService.numFriendRequests));
                    MenuListView.counters.put("messages", Integer.valueOf(LongPollService.numNewMessages));
                    MenuListView.counters.put("groups", Integer.valueOf(LongPollService.numGroupInvitations));
                    MenuListView.counters.put("notifications", Integer.valueOf(LongPollService.numNotifications));
                    MenuListView.this.updateList();
                }
                if (AudioPlayerService.ACTION_SERVICE_STOPPING.equals(intent.getAction())) {
                    MenuListView.this.playerView.setVisibility(8);
                    MenuListView.this.updateList();
                }
            }
        };
        this.audioCallback = new AudioPlayerService.AttachViewCallback() { // from class: com.vkontakte.android.MenuListView.2
            @Override // com.vkontakte.android.AudioPlayerService.AttachViewCallback
            public void onPlayStateChanged(int oid, int aid, final int state) {
                ((Activity) MenuListView.this.getContext()).runOnUiThread(new Runnable() { // from class: com.vkontakte.android.MenuListView.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (MenuListView.this.playerView.getVisibility() != 0) {
                            MenuListView.this.playerView.setVisibility(0);
                            MenuListView.this.updateList();
                        }
                        if (AudioPlayerService.sharedInstance != null) {
                            AudioFile af = AudioPlayerService.sharedInstance.getCurrentFile();
                            if (af != null) {
                                ((TextView) MenuListView.this.playerView.findViewById(R.id.player_view_artist)).setText(af.artist);
                                ((TextView) MenuListView.this.playerView.findViewById(R.id.player_view_title)).setText(af.title);
                            }
                            ((ImageView) MenuListView.this.playerView.findViewById(R.id.player_view_button)).setImageResource(state == 1 ? R.drawable.ic_audio_panel_pause : R.drawable.ic_audio_panel_play);
                            MenuListView.this.postInvalidate();
                        }
                    }
                });
            }
        };
        this.navDelegate = navDelegate;
        this.isTopLevel = topLevel;
        init();
    }

    public MenuListView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.items = new ArrayList<>();
        this.groups = new ArrayList<>();
        this.friends = new ArrayList<>();
        this.touchInPlayer = false;
        this.lastClick = 0L;
        this.iconsRes = new int[]{0, R.drawable.ic_left_news, R.drawable.ic_left_feedback, R.drawable.ic_left_messages, R.drawable.ic_left_friends, R.drawable.ic_left_groups, R.drawable.ic_left_photos, R.drawable.ic_left_videos, R.drawable.ic_left_music, R.drawable.ic_left_games, R.drawable.ic_left_fave, R.drawable.ic_left_search, R.drawable.ic_left_settings, R.drawable.ic_left_help};
        this.receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.MenuListView.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                if (Friends.ACTION_FRIEND_LIST_CHANGED.equals(intent.getAction())) {
                    MenuListView.this.friends.clear();
                    Friends.getFriends(MenuListView.this.friends);
                    if (MenuListView.this.friends.size() > 5) {
                        MenuListView.this.friends.subList(5, MenuListView.this.friends.size()).clear();
                    }
                    MenuListView.this.updateList();
                }
                if (Groups.ACTION_GROUP_LIST_CHANGED.equals(intent.getAction())) {
                    MenuListView.this.groups.clear();
                    Groups.getGroups(MenuListView.this.groups);
                    if (MenuListView.this.groups.size() > 5) {
                        MenuListView.this.groups.subList(5, MenuListView.this.groups.size()).clear();
                    }
                    MenuListView.this.updateList();
                }
                if (LongPollService.ACTION_USER_PRESENCE.equals(intent.getAction())) {
                    int uid = intent.getIntExtra(GiftCategoryFragment.Extra.User, 0);
                    for (UserProfile p : MenuListView.this.friends) {
                        if (p.uid == uid) {
                            p.online = intent.getIntExtra("online", 0);
                            MenuListView.this.updateList();
                        }
                    }
                }
                if (NetworkStateReceiver.ACTION_GROUPS_UPDATED.equals(intent.getAction())) {
                    MenuListView.this.groups.clear();
                    Groups.getGroups(MenuListView.this.groups);
                    if (MenuListView.this.groups.size() > 5) {
                        MenuListView.this.groups.subList(5, MenuListView.this.groups.size()).clear();
                    }
                    MenuListView.this.updateList();
                }
                if (Posts.ACTION_USER_PHOTO_CHANGED.equals(intent.getAction()) && intent.getIntExtra("id", 0) == Global.uid) {
                    MenuListView.this.userPhoto = intent.getStringExtra("photo");
                    MenuListView.this.updateList();
                    MenuListView.this.imgLoader.updateImages();
                }
                if (Posts.ACTION_USER_NAME_CHANGED.equals(intent.getAction())) {
                    MenuListView.this.userName = intent.getStringExtra("name");
                    MenuListView.this.updateList();
                    MenuListView.this.imgLoader.updateImages();
                }
                if (LongPollService.ACTION_COUNTERS_UPDATED.equals(intent.getAction())) {
                    MenuListView.counters.put("friends", Integer.valueOf(LongPollService.numFriendRequests));
                    MenuListView.counters.put("messages", Integer.valueOf(LongPollService.numNewMessages));
                    MenuListView.counters.put("groups", Integer.valueOf(LongPollService.numGroupInvitations));
                    MenuListView.counters.put("notifications", Integer.valueOf(LongPollService.numNotifications));
                    MenuListView.this.updateList();
                }
                if (AudioPlayerService.ACTION_SERVICE_STOPPING.equals(intent.getAction())) {
                    MenuListView.this.playerView.setVisibility(8);
                    MenuListView.this.updateList();
                }
            }
        };
        this.audioCallback = new AudioPlayerService.AttachViewCallback() { // from class: com.vkontakte.android.MenuListView.2
            @Override // com.vkontakte.android.AudioPlayerService.AttachViewCallback
            public void onPlayStateChanged(int oid, int aid, final int state) {
                ((Activity) MenuListView.this.getContext()).runOnUiThread(new Runnable() { // from class: com.vkontakte.android.MenuListView.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (MenuListView.this.playerView.getVisibility() != 0) {
                            MenuListView.this.playerView.setVisibility(0);
                            MenuListView.this.updateList();
                        }
                        if (AudioPlayerService.sharedInstance != null) {
                            AudioFile af = AudioPlayerService.sharedInstance.getCurrentFile();
                            if (af != null) {
                                ((TextView) MenuListView.this.playerView.findViewById(R.id.player_view_artist)).setText(af.artist);
                                ((TextView) MenuListView.this.playerView.findViewById(R.id.player_view_title)).setText(af.title);
                            }
                            ((ImageView) MenuListView.this.playerView.findViewById(R.id.player_view_button)).setImageResource(state == 1 ? R.drawable.ic_audio_panel_pause : R.drawable.ic_audio_panel_play);
                            MenuListView.this.postInvalidate();
                        }
                    }
                });
            }
        };
        init();
    }

    public MenuListView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.items = new ArrayList<>();
        this.groups = new ArrayList<>();
        this.friends = new ArrayList<>();
        this.touchInPlayer = false;
        this.lastClick = 0L;
        this.iconsRes = new int[]{0, R.drawable.ic_left_news, R.drawable.ic_left_feedback, R.drawable.ic_left_messages, R.drawable.ic_left_friends, R.drawable.ic_left_groups, R.drawable.ic_left_photos, R.drawable.ic_left_videos, R.drawable.ic_left_music, R.drawable.ic_left_games, R.drawable.ic_left_fave, R.drawable.ic_left_search, R.drawable.ic_left_settings, R.drawable.ic_left_help};
        this.receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.MenuListView.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                if (Friends.ACTION_FRIEND_LIST_CHANGED.equals(intent.getAction())) {
                    MenuListView.this.friends.clear();
                    Friends.getFriends(MenuListView.this.friends);
                    if (MenuListView.this.friends.size() > 5) {
                        MenuListView.this.friends.subList(5, MenuListView.this.friends.size()).clear();
                    }
                    MenuListView.this.updateList();
                }
                if (Groups.ACTION_GROUP_LIST_CHANGED.equals(intent.getAction())) {
                    MenuListView.this.groups.clear();
                    Groups.getGroups(MenuListView.this.groups);
                    if (MenuListView.this.groups.size() > 5) {
                        MenuListView.this.groups.subList(5, MenuListView.this.groups.size()).clear();
                    }
                    MenuListView.this.updateList();
                }
                if (LongPollService.ACTION_USER_PRESENCE.equals(intent.getAction())) {
                    int uid = intent.getIntExtra(GiftCategoryFragment.Extra.User, 0);
                    for (UserProfile p : MenuListView.this.friends) {
                        if (p.uid == uid) {
                            p.online = intent.getIntExtra("online", 0);
                            MenuListView.this.updateList();
                        }
                    }
                }
                if (NetworkStateReceiver.ACTION_GROUPS_UPDATED.equals(intent.getAction())) {
                    MenuListView.this.groups.clear();
                    Groups.getGroups(MenuListView.this.groups);
                    if (MenuListView.this.groups.size() > 5) {
                        MenuListView.this.groups.subList(5, MenuListView.this.groups.size()).clear();
                    }
                    MenuListView.this.updateList();
                }
                if (Posts.ACTION_USER_PHOTO_CHANGED.equals(intent.getAction()) && intent.getIntExtra("id", 0) == Global.uid) {
                    MenuListView.this.userPhoto = intent.getStringExtra("photo");
                    MenuListView.this.updateList();
                    MenuListView.this.imgLoader.updateImages();
                }
                if (Posts.ACTION_USER_NAME_CHANGED.equals(intent.getAction())) {
                    MenuListView.this.userName = intent.getStringExtra("name");
                    MenuListView.this.updateList();
                    MenuListView.this.imgLoader.updateImages();
                }
                if (LongPollService.ACTION_COUNTERS_UPDATED.equals(intent.getAction())) {
                    MenuListView.counters.put("friends", Integer.valueOf(LongPollService.numFriendRequests));
                    MenuListView.counters.put("messages", Integer.valueOf(LongPollService.numNewMessages));
                    MenuListView.counters.put("groups", Integer.valueOf(LongPollService.numGroupInvitations));
                    MenuListView.counters.put("notifications", Integer.valueOf(LongPollService.numNotifications));
                    MenuListView.this.updateList();
                }
                if (AudioPlayerService.ACTION_SERVICE_STOPPING.equals(intent.getAction())) {
                    MenuListView.this.playerView.setVisibility(8);
                    MenuListView.this.updateList();
                }
            }
        };
        this.audioCallback = new AudioPlayerService.AttachViewCallback() { // from class: com.vkontakte.android.MenuListView.2
            @Override // com.vkontakte.android.AudioPlayerService.AttachViewCallback
            public void onPlayStateChanged(int oid, int aid, final int state) {
                ((Activity) MenuListView.this.getContext()).runOnUiThread(new Runnable() { // from class: com.vkontakte.android.MenuListView.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (MenuListView.this.playerView.getVisibility() != 0) {
                            MenuListView.this.playerView.setVisibility(0);
                            MenuListView.this.updateList();
                        }
                        if (AudioPlayerService.sharedInstance != null) {
                            AudioFile af = AudioPlayerService.sharedInstance.getCurrentFile();
                            if (af != null) {
                                ((TextView) MenuListView.this.playerView.findViewById(R.id.player_view_artist)).setText(af.artist);
                                ((TextView) MenuListView.this.playerView.findViewById(R.id.player_view_title)).setText(af.title);
                            }
                            ((ImageView) MenuListView.this.playerView.findViewById(R.id.player_view_button)).setImageResource(state == 1 ? R.drawable.ic_audio_panel_pause : R.drawable.ic_audio_panel_play);
                            MenuListView.this.postInvalidate();
                        }
                    }
                });
            }
        };
        init();
    }

    private void init() {
        String[] titles = getResources().getStringArray(R.array.leftmenu);
        for (int i = 0; i < titles.length; i++) {
            this.items.add(new MenuItem(this.iconsRes[i], i, titles[i]));
        }
        this.playerView = inflate(getContext(), R.layout.menu_audio_player, null);
        this.searchBox = View.inflate(getContext(), R.layout.left_search, null);
        this.list = new ListView(getContext());
        this.searchBox.findViewById(R.id.left_quick_search_btn).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.MenuListView.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MenuListView.this.getContext().startActivity(new Intent(MenuListView.this.getContext(), (Class<?>) QuickSearchActivity.class));
            }
        });
        this.list.addHeaderView(this.searchBox, null, false);
        ListView listView = this.list;
        MenuAdapter menuAdapter = new MenuAdapter();
        this.adapter = menuAdapter;
        listView.setAdapter((ListAdapter) menuAdapter);
        this.list.setBackgroundColor(-13551807);
        this.list.setDivider(new PaddingColorDrawable(-12564398, Global.scale(15.0f)));
        this.list.setDividerHeight(Global.scale(1.0f));
        this.list.setVerticalFadingEdgeEnabled(false);
        this.list.setSelector(getResources().getDrawable(R.drawable.highlight_left_menu_first));
        this.list.setHeaderDividersEnabled(false);
        this.list.setVerticalScrollBarEnabled(false);
        this.list.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.vkontakte.android.MenuListView.4
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> view, View itemview, int item, long id) {
                Log.i("vk", "Item click " + (System.currentTimeMillis() - MenuListView.this.lastClick));
                if (System.currentTimeMillis() - MenuListView.this.lastClick >= 300) {
                    MenuListView.this.lastClick = System.currentTimeMillis();
                    if (id > 0) {
                        if (MenuListView.this.listener != null) {
                            MenuListView.this.listener.onUserSelected((int) id, false);
                        }
                    } else {
                        if (id >= 0 || id <= -2000000000) {
                            if (MenuListView.this.listener != null) {
                                int item2 = item - MenuListView.this.list.getHeaderViewsCount();
                                if (item2 > MenuListView.this.adapter.getItemCount(0)) {
                                    if (MenuListView.this.playerView.getVisibility() == 0) {
                                        item2++;
                                    }
                                    item2 -= MenuListView.this.adapter.getCount();
                                }
                                MenuListView.this.listener.onMenuItemSelected(id == 0 ? ((MenuItem) MenuListView.this.items.get(item2)).index : (int) id, false);
                                return;
                            }
                            return;
                        }
                        if (MenuListView.this.listener != null) {
                            MenuListView.this.listener.onCommunitySelected((int) (-id), false);
                        }
                    }
                }
            }
        });
        this.list.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() { // from class: com.vkontakte.android.MenuListView.5
            @Override // android.widget.AdapterView.OnItemLongClickListener
            public boolean onItemLongClick(AdapterView<?> view, View itemview, int item, long id) {
                if (id > 0) {
                    if (MenuListView.this.listener != null) {
                        MenuListView.this.listener.onUserSelected((int) id, true);
                    }
                } else if (id >= 0 || id <= -2000000000) {
                    if (MenuListView.this.listener != null) {
                        int item2 = item - MenuListView.this.list.getHeaderViewsCount();
                        if (item2 > MenuListView.this.adapter.getItemCount(0)) {
                            if (MenuListView.this.playerView.getVisibility() == 0) {
                                item2++;
                            }
                            item2 -= MenuListView.this.adapter.getCount();
                        }
                        MenuListView.this.listener.onMenuItemSelected(id == 0 ? ((MenuItem) MenuListView.this.items.get(item2)).index : (int) id, true);
                    }
                } else if (MenuListView.this.listener != null) {
                    MenuListView.this.listener.onCommunitySelected((int) (-id), true);
                }
                return true;
            }
        });
        this.imgLoader = new ListImageLoaderWrapper(new MenuImagesAdapter(), this.list, (ListImageLoaderWrapper.Listener) null);
        this.userName = getContext().getSharedPreferences(null, 0).getString("username", "DELETED");
        this.userPhoto = getContext().getSharedPreferences(null, 0).getString("userphoto", "");
        updateBirthdays();
        this.playerView.setVisibility(8);
        this.playerView.findViewById(R.id.player_view_button).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.MenuListView.6
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Intent intent = new Intent(MenuListView.this.getContext(), (Class<?>) AudioPlayerService.class);
                intent.putExtra("action", 3);
                MenuListView.this.getContext().startService(intent);
            }
        });
        this.playerView.findViewById(R.id.player_view_content).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.MenuListView.7
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MenuListView.this.getContext().startActivity(new Intent(MenuListView.this.getContext(), (Class<?>) AudioPlayerActivity.class));
                ((Activity) MenuListView.this.getContext()).overridePendingTransition(R.anim.slide_in, R.anim.noop);
                if (MenuListView.this.listener != null) {
                    MenuListView.this.listener.onMenuItemSelected(-20, false);
                }
            }
        });
        this.list.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        this.playerView.setLayoutParams(new FrameLayout.LayoutParams(-1, Global.scale(58.0f), 80));
        addView(this.list);
        addView(this.playerView);
        this.playerShadow = getResources().getDrawable(R.drawable.mini_player_shadow);
        this.playerShadow.setAlpha(100);
        setListener(new Listener() { // from class: com.vkontakte.android.MenuListView.8
            @Override // com.vkontakte.android.MenuListView.Listener
            public void onUserSelected(int id, boolean allowBack) {
                Bundle args = new Bundle();
                args.putInt("id", id);
                MenuListView.this.openFromMenu("ProfileFragment", args, allowBack);
            }

            @Override // com.vkontakte.android.MenuListView.Listener
            public void onMenuItemSelected(int item, boolean allowBack) {
                String fragment = "";
                Bundle args = new Bundle();
                switch (item) {
                    case -2000000000:
                        try {
                            fragment = MenuListView.reminderInfo.getCharSequence("_class").toString();
                            args = (Bundle) MenuListView.reminderInfo.clone();
                        } catch (Exception x) {
                            Log.w("vk", x);
                        }
                        break;
                    case 0:
                        fragment = "ProfileFragment";
                        args.putInt("id", Global.uid);
                        break;
                    case 1:
                        fragment = "NewsFragment";
                        break;
                    case 2:
                        fragment = "FeedbackFragment";
                        break;
                    case 3:
                        fragment = "DialogsFragment";
                        break;
                    case 4:
                        fragment = "FriendsFragment";
                        break;
                    case 5:
                        fragment = "GroupsFragment";
                        break;
                    case 6:
                        fragment = "PhotosFragment";
                        break;
                    case 7:
                        fragment = "TabbedVideoListFragment";
                        break;
                    case 8:
                        fragment = "AudioListFragment";
                        break;
                    case 9:
                        fragment = "GamesFragment";
                        break;
                    case 10:
                        fragment = "FaveFragment";
                        break;
                    case 11:
                        fragment = "BrowseUsersFragment";
                        break;
                    case 12:
                        fragment = "SettingsFragment";
                        break;
                    case 13:
                        fragment = "WebViewFragment";
                        args.putString("url", MenuListView.this.getContext().getSharedPreferences(null, 0).getString("support_url", "about:blank"));
                        break;
                }
                if (fragment != null && fragment.length() > 0) {
                    MenuListView.this.openFromMenu(fragment, args, allowBack);
                }
            }

            @Override // com.vkontakte.android.MenuListView.Listener
            public void onCommunitySelected(int id, boolean allowBack) {
                Bundle args = new Bundle();
                args.putInt("id", -id);
                MenuListView.this.openFromMenu("ProfileFragment", args, allowBack);
            }
        });
        if (icons == null) {
            icons = new Drawable[this.iconsRes.length];
            for (int i2 = 0; i2 < this.iconsRes.length; i2++) {
                if (this.iconsRes[i2] != 0) {
                    StateListDrawable sld = new StateListDrawable();
                    Drawable icon = getResources().getDrawable(this.iconsRes[i2]);
                    Bitmap normal = Bitmap.createBitmap(icon.getIntrinsicWidth(), icon.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
                    Canvas canvas = new Canvas(normal);
                    icon.setBounds(0, 0, icon.getIntrinsicWidth(), icon.getIntrinsicHeight());
                    icon.setAlpha(227);
                    icon.draw(canvas);
                    icon.setAlpha(MotionEventCompat.ACTION_MASK);
                    sld.addState(new int[]{android.R.attr.state_pressed}, icon);
                    sld.addState(StateSet.WILD_CARD, new BitmapDrawable(getResources(), normal));
                    icons[i2] = sld;
                }
            }
        }
        String installer = getContext().getPackageManager().getInstallerPackageName(getContext().getPackageName());
        if (installer != null && installer.contains("amazon")) {
            Iterator<MenuItem> it2 = this.items.iterator();
            while (true) {
                if (!it2.hasNext()) {
                    break;
                }
                MenuItem item = it2.next();
                if (item.index == 9) {
                    this.items.remove(item);
                    break;
                }
            }
        }
        String supportUrl = getContext().getSharedPreferences(null, 0).getString("support_url", null);
        if (supportUrl != null) {
            MenuItem helpItem = new MenuItem(R.drawable.ic_left_help, 13, getContext().getString(R.string.help));
            this.items.add(helpItem);
        }
    }

    public static int getRecommendedWidth(Context context) {
        return Math.min(Global.scale(300.0f), context.getResources().getDisplayMetrics().widthPixels - Global.scale(40.0f));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openFromMenu(String fclass, Bundle args, boolean back) {
        if (back) {
            ((DrawerLayout) getParent()).closeDrawers();
            Navigate.to(fclass, args, (Activity) getContext());
            return;
        }
        if (this.isTopLevel) {
            DrawerLayout drawer = (DrawerLayout) getParent();
            drawer.closeDrawers();
            if (args != null) {
                args.putBoolean("_from_menu", true);
            }
            FragmentHelper.replace((Activity) getContext(), fclass, args, this.navDelegate);
            return;
        }
        Intent intent = new Intent(getContext(), (Class<?>) MainActivity.class);
        intent.putExtra("class", fclass);
        intent.putExtra("args", args);
        intent.addFlags(67108864);
        getContext().startActivity(intent);
    }

    public void setQuickSearchVisible(boolean visible) {
        this.searchBox.findViewById(R.id.left_quick_search_btn).setVisibility(visible ? 0 : 8);
    }

    @Override // android.view.ViewGroup, android.view.View
    public void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (this.playerView.getVisibility() == 0) {
            this.playerShadow.setBounds(0, (getHeight() - this.playerView.getHeight()) - (this.playerShadow.getIntrinsicHeight() / 2), getWidth(), getHeight() - this.playerView.getHeight());
            this.playerShadow.draw(canvas);
        }
    }

    public void updateUserInfo() {
        this.userName = getContext().getSharedPreferences(null, 0).getString("username", "DELETED");
        this.userPhoto = getContext().getSharedPreferences(null, 0).getString("userphoto", "");
        updateList();
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        if (Build.VERSION.SDK_INT >= 21 && (getResources().getConfiguration().screenLayout & 15) < 3) {
            post(new Runnable() { // from class: com.vkontakte.android.MenuListView.9
                @Override // java.lang.Runnable
                public void run() {
                    Rect rect = new Rect();
                    MenuListView.this.getRootView().getWindowVisibleDisplayFrame(rect);
                    MenuListView.this.setPadding(0, rect.top, 0, MenuListView.this.getRootView().getHeight() - rect.bottom);
                }
            });
        }
        super.onLayout(changed, left, top, right, bottom);
    }

    public void updateBirthdays() {
        new Thread(new Runnable() { // from class: com.vkontakte.android.MenuListView.10
            @Override // java.lang.Runnable
            public void run() {
                Thread.currentThread().setName("Update birthdays");
                String _rtext = null;
                ArrayList<UserProfile> bdays = Cache.getBirthdays(System.currentTimeMillis());
                Bundle _info = null;
                if (bdays.size() > 0) {
                    Global.scale(40.0f);
                    ArrayList<String> names = new ArrayList<>();
                    ArrayList<UserProfile> users = new ArrayList<>();
                    Date date = new Date(System.currentTimeMillis());
                    String today = date.getDate() + "." + (date.getMonth() + 1) + ".";
                    Date date2 = new Date(System.currentTimeMillis() + 86400000);
                    String yesterday = date2.getDate() + "." + (date2.getMonth() + 1) + ".";
                    boolean hasToday = false;
                    for (UserProfile p : bdays) {
                        if (p.bdate.startsWith(today)) {
                            hasToday = true;
                        }
                        if ((hasToday && p.bdate.startsWith(today)) || !hasToday) {
                            names.add(p.university);
                        }
                        String[] ss = p.bdate.split("\\.");
                        int year = ss.length > 2 ? Integer.parseInt(ss[2]) : 0;
                        if (p.bdate.startsWith(today)) {
                            p.firstName = MenuListView.this.getContext().getResources().getString(R.string.today);
                        } else if (p.bdate.startsWith(yesterday)) {
                            p.firstName = MenuListView.this.getContext().getResources().getString(R.string.tomorrow);
                        } else {
                            p.firstName = ss[0] + " " + MenuListView.this.getContext().getResources().getStringArray(R.array.months_full)[Integer.parseInt(ss[1]) - 1];
                        }
                        if (year > 0) {
                            int age = (date.getYear() + 1900) - year;
                            p.firstName += ", " + MenuListView.this.getResources().getQuantityString(R.plurals.birthday_age, age, Integer.valueOf(age));
                        }
                        users.add(p);
                    }
                    _rtext = MenuListView.this.getContext().getResources().getString(hasToday ? R.string.birthday_today : R.string.birthday_tomorrow, TextUtils.join(", ", names));
                    _info = new Bundle();
                    _info.putString("_class", "BirthdaysFragment");
                }
                final Bundle info = _info;
                final String rtext = _rtext;
                ((Activity) MenuListView.this.getContext()).runOnUiThread(new Runnable() { // from class: com.vkontakte.android.MenuListView.10.1
                    @Override // java.lang.Runnable
                    public void run() {
                        MenuListView.reminderInfo = info;
                        String unused = MenuListView.reminderText = rtext;
                        MenuListView.this.updateList();
                    }
                });
            }
        }).start();
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        new Thread(new Runnable() { // from class: com.vkontakte.android.MenuListView.11
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ArrayList<UserProfile> friends = new ArrayList<>();
                    Friends.getFriends(friends);
                    if (friends.size() > 5) {
                        friends.subList(5, friends.size()).clear();
                    }
                    ArrayList<Group> groups = new ArrayList<>();
                    Groups.getGroups(groups);
                    if (groups.size() > 5) {
                        groups.subList(5, groups.size()).clear();
                    }
                    MenuListView.this.update(friends, groups);
                } catch (Exception e) {
                }
            }
        }).start();
        lastInstance = this;
        IntentFilter filter = new IntentFilter();
        filter.addAction(Friends.ACTION_FRIEND_LIST_CHANGED);
        filter.addAction(Groups.ACTION_GROUP_LIST_CHANGED);
        filter.addAction(LongPollService.ACTION_USER_PRESENCE);
        filter.addAction(NetworkStateReceiver.ACTION_GROUPS_UPDATED);
        filter.addAction(LongPollService.ACTION_COUNTERS_UPDATED);
        filter.addAction(Posts.ACTION_USER_PHOTO_CHANGED);
        filter.addAction(Posts.ACTION_USER_NAME_CHANGED);
        filter.addAction(AudioPlayerService.ACTION_SERVICE_STOPPING);
        getContext().registerReceiver(this.receiver, filter);
        AudioPlayerService.addAttachViewCallback(this.audioCallback);
        if (AudioPlayerService.sharedInstance != null && AudioPlayerService.sharedInstance.getCurrentFile() != null) {
            this.audioCallback.onPlayStateChanged(AudioPlayerService.sharedInstance.getOid(), AudioPlayerService.sharedInstance.getAid(), AudioPlayerService.sharedInstance.isPlaying() ? 1 : 2);
        }
        this.imgLoader.activate();
        this.imgLoader.updateImages();
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        Log.i("vk", "on detached");
        lastInstance = null;
        try {
            getContext().unregisterReceiver(this.receiver);
        } catch (Exception e) {
        }
        AudioPlayerService.removeAttachViewCallback(this.audioCallback);
    }

    public void update(final List<UserProfile> _friends, final List<Group> _groups) {
        ((Activity) getContext()).runOnUiThread(new Runnable() { // from class: com.vkontakte.android.MenuListView.12
            @Override // java.lang.Runnable
            public void run() {
                MenuListView.this.userName = MenuListView.this.getContext().getSharedPreferences(null, 0).getString("username", "DELETED");
                MenuListView.this.userPhoto = MenuListView.this.getContext().getSharedPreferences(null, 0).getString("userphoto", "");
                MenuListView.this.friends.clear();
                MenuListView.this.friends.addAll(_friends);
                MenuListView.this.groups.clear();
                MenuListView.this.groups.addAll(_groups);
                MenuListView.this.adapter.notifyDataSetChanged();
            }
        });
    }

    public void updateList() {
        ((Activity) getContext()).runOnUiThread(new Runnable() { // from class: com.vkontakte.android.MenuListView.13
            @Override // java.lang.Runnable
            public void run() {
                MenuListView.this.adapter.notifyDataSetChanged();
                MenuListView.this.imgLoader.updateImages();
            }
        });
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    private class MenuAdapter extends MultiSectionAdapter {
        private MenuAdapter() {
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public View getView(int section, int item, View view) {
            if (section == 0) {
                if (item == 0) {
                    if (view == null) {
                        view = View.inflate(MenuListView.this.getContext(), R.layout.left_menu_item_me, null);
                        view.setLayoutParams(new AbsListView.LayoutParams(-1, Global.scale(55.0f)));
                        ((ImageView) view.findViewById(R.id.flist_item_online)).setImageResource(R.drawable.ic_left_post_photo);
                        view.findViewById(R.id.flist_item_online).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.MenuListView.MenuAdapter.1
                            @Override // android.view.View.OnClickListener
                            public void onClick(View v) {
                                Intent intent = new Intent(MenuListView.this.getContext(), (Class<?>) PostPhotoActivity.class);
                                MenuListView.this.getContext().startActivity(intent);
                            }
                        });
                    }
                    TextPaint tp = new TextPaint();
                    tp.setTypeface(Typeface.DEFAULT);
                    tp.setTextSize(Global.scale(17.0f));
                    Rect bnds = new Rect();
                    tp.getTextBounds(MenuListView.this.userName, 0, MenuListView.this.userName.length(), bnds);
                    if (bnds.width() <= MenuListView.this.list.getWidth() - Global.scale(135.0f)) {
                        ((TextView) view.findViewById(R.id.flist_item_text)).setText(MenuListView.this.userName);
                    } else {
                        ((TextView) view.findViewById(R.id.flist_item_text)).setText(MenuListView.this.userName.split(" ")[0]);
                    }
                    if (MenuListView.this.imgLoader.isAlreadyLoaded(MenuListView.this.userPhoto)) {
                        ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageBitmap(MenuListView.this.imgLoader.get(MenuListView.this.userPhoto));
                    } else {
                        ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageResource(R.drawable.user_placeholder_dark);
                    }
                } else {
                    if (view == null) {
                        view = View.inflate(MenuListView.this.getContext(), R.layout.left_menu_item, null);
                        view.setLayoutParams(new AbsListView.LayoutParams(-1, Global.scale(55.0f)));
                    }
                    MenuItem mi = (MenuItem) MenuListView.this.items.get(item);
                    ((TextView) view.findViewById(R.id.leftmenu_text)).setText(mi.title);
                    int counter = 0;
                    String key = null;
                    switch (mi.index) {
                        case 2:
                            key = "notifications";
                            break;
                        case 3:
                            key = "messages";
                            break;
                        case 4:
                            key = "friends";
                            break;
                        case 5:
                            key = "groups";
                            break;
                        case 9:
                            key = "sdk";
                            break;
                    }
                    if (key != null) {
                        try {
                            if (MenuListView.counters.containsKey(key)) {
                                counter = MenuListView.counters.get(key).intValue();
                            }
                        } catch (Exception x) {
                            Log.w("vk", x);
                        }
                    }
                    try {
                        if (counter == 0) {
                            view.findViewById(R.id.leftmenu_counter).setVisibility(8);
                        } else {
                            view.findViewById(R.id.leftmenu_counter).setVisibility(0);
                            if (counter > 1000) {
                                ((TextView) view.findViewById(R.id.leftmenu_counter)).setText((counter / 1000) + "K");
                            } else {
                                ((TextView) view.findViewById(R.id.leftmenu_counter)).setText(counter + "");
                            }
                        }
                    } catch (Exception x2) {
                        Log.w("vk", x2);
                    }
                    if (item != 0) {
                        ((ImageView) view.findViewById(R.id.leftmenu_icon)).setImageDrawable(MenuListView.icons[mi.index]);
                    }
                }
                return view;
            }
            if (section == 1) {
                if (view == null) {
                    view = new TextView(MenuListView.this.getContext()) { // from class: com.vkontakte.android.MenuListView.MenuAdapter.2
                        @Override // android.view.View
                        public int getSuggestedMinimumHeight() {
                            return 1;
                        }
                    };
                    view.setLayoutParams(new AbsListView.LayoutParams(-1, -2));
                }
                TextView v = (TextView) view;
                v.setGravity(1);
                v.setTextColor(-1);
                v.setPadding(Global.scale(20.0f), Global.scale(12.0f), Global.scale(20.0f), Global.scale(12.0f));
                v.setText(MenuListView.reminderText);
                return v;
            }
            if (section == 2) {
                if (view == null) {
                    view = View.inflate(MenuListView.this.getContext(), R.layout.left_menu_item2, null);
                    view.setLayoutParams(new AbsListView.LayoutParams(-1, Global.scale(55.0f)));
                }
                UserProfile p = (UserProfile) MenuListView.this.friends.get(item);
                ((TextView) view.findViewById(R.id.flist_item_text)).setText(p.fullName);
                view.findViewById(R.id.flist_item_online).setVisibility(p.online > 0 ? 0 : 8);
                ((ImageView) view.findViewById(R.id.flist_item_online)).setImageResource(p.online == 1 ? R.drawable.ic_left_online : R.drawable.ic_left_online_mobile);
                if (MenuListView.this.imgLoader.isAlreadyLoaded(p.photo)) {
                    ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageBitmap(MenuListView.this.imgLoader.get(p.photo));
                } else {
                    ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageResource(R.drawable.user_placeholder_dark);
                }
                return view;
            }
            if (section == 3) {
                if (view == null) {
                    view = View.inflate(MenuListView.this.getContext(), R.layout.left_menu_item2, null);
                    view.setLayoutParams(new AbsListView.LayoutParams(-1, Global.scale(55.0f)));
                }
                Group g = (Group) MenuListView.this.groups.get(item);
                ((TextView) view.findViewById(R.id.flist_item_text)).setText(g.name);
                view.findViewById(R.id.flist_item_online).setVisibility(8);
                if (MenuListView.this.imgLoader.isAlreadyLoaded(g.photo)) {
                    ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageBitmap(MenuListView.this.imgLoader.get(g.photo));
                } else {
                    ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageResource(R.drawable.group_placeholder_dark);
                }
                return view;
            }
            if (section == 4) {
                if (view == null) {
                    view = new View(MenuListView.this.getContext());
                    view.setLayoutParams(new AbsListView.LayoutParams(-1, Global.scale(57.0f)));
                }
                return view;
            }
            return null;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public String getSectionTitle(int section) {
            switch (section) {
                case 0:
                    return "";
                case 1:
                    return MenuListView.this.getResources().getString(R.string.reminder);
                case 2:
                    return MenuListView.this.getResources().getString(R.string.friends);
                case 3:
                    return MenuListView.this.getResources().getString(R.string.groups);
                default:
                    return "";
            }
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getSectionCount() {
            return 5;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemCount(int section) {
            switch (section) {
                case 0:
                    return MenuListView.this.items.size();
                case 1:
                    return MenuListView.reminderText == null ? 0 : 1;
                case 2:
                    return Math.min(5, MenuListView.this.friends.size());
                case 3:
                    return Math.min(5, MenuListView.this.groups.size());
                case 4:
                    return MenuListView.this.playerView.getVisibility() != 0 ? 0 : 1;
                default:
                    return 0;
            }
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public long getItemId(int section, int item) {
            long j;
            switch (section) {
                case 1:
                    return -2000000000L;
                case 2:
                    j = ((UserProfile) MenuListView.this.friends.get(item)).uid;
                    break;
                case 3:
                    j = -((Group) MenuListView.this.groups.get(item)).id;
                    break;
                default:
                    return 0L;
            }
            return j;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public boolean isSectionHeaderVisible(int section) {
            switch (section) {
                case 0:
                    return false;
                case 1:
                    return MenuListView.reminderText != null;
                case 2:
                    return MenuListView.this.friends.size() > 0;
                case 3:
                    return MenuListView.this.groups.size() > 0;
                case 4:
                    return false;
                default:
                    return section != 0;
            }
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getExtraViewTypeCount() {
            return 5;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemViewType(int section, int item) {
            if (section == 0) {
                return item == 0 ? 2 : 0;
            }
            if (section == 4) {
                return 4;
            }
            if (section == 1) {
                return 5;
            }
            return section == 5 ? 6 : 3;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getHeaderLayoutResource() {
            return R.layout.list_menu_section_header;
        }
    }

    private class MenuImagesAdapter extends MultiSectionImageLoaderAdapter {
        private MenuImagesAdapter() {
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getSectionCount() {
            return MenuListView.this.adapter.getSectionCount();
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getItemCount(int section) {
            return MenuListView.this.adapter.getItemCount(section);
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public boolean isSectionHeaderVisible(int section) {
            return MenuListView.this.adapter.isSectionHeaderVisible(section);
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getImageCountForItem(int section, int item) {
            if (section == 2 || section == 3) {
                return 1;
            }
            return (section == 0 && item == 0) ? 1 : 0;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public String getImageURL(int section, int item, int image) {
            switch (section) {
                case 0:
                    return MenuListView.this.userPhoto;
                case 1:
                default:
                    return null;
                case 2:
                    return ((UserProfile) MenuListView.this.friends.get(item)).photo;
                case 3:
                    return ((Group) MenuListView.this.groups.get(item)).photo;
            }
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter, com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int _item, int image, Bitmap bitmap) {
            View vv;
            if (_item >= 0) {
                View v = MenuListView.this.list.getChildAt((_item + MenuListView.this.list.getHeaderViewsCount()) - MenuListView.this.list.getFirstVisiblePosition());
                if (v != null && (vv = v.findViewById(R.id.flist_item_photo)) != null) {
                    ((ImageView) vv).setImageBitmap(bitmap);
                }
            }
        }
    }

    private static class MenuItem {
        public int icon;
        public int index;
        public String title;

        public MenuItem(int _icon, int _index, String _title) {
            this.icon = _icon;
            this.index = _index;
            this.title = _title;
        }
    }
}
