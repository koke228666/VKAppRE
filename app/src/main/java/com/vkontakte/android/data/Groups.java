package com.vkontakte.android.data;

import android.content.Intent;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.SearchIndexer;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIController;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.Group;
import com.vkontakte.android.api.groups.GroupsGet;
import com.vkontakte.android.cache.GroupsCache;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class Groups {
    public static final String ACTION_GROUP_INVITES_CHANGED = "com.vkontakte.android.GROUP_INVITES_CHANGED";
    public static final String ACTION_GROUP_LIST_CHANGED = "com.vkontakte.android.GROUP_LIST_CHANGED";
    private static ArrayList<Group> groups = new ArrayList<>();
    private static SearchIndexer<Group> index = new SearchIndexer<>();

    public static void reload(final boolean forceNetwork) {
        Log.i("vk", "RELOAD GROUPS " + forceNetwork);
        APIController.runInBg(new Runnable() { // from class: com.vkontakte.android.data.Groups.1
            @Override // java.lang.Runnable
            public void run() {
                ArrayList<Group> result = new ArrayList<>();
                if (!forceNetwork) {
                    result.addAll(GroupsCache.get());
                }
                if (!forceNetwork && result.size() != 0) {
                    ArrayList unused = Groups.groups = result;
                } else {
                    new GroupsGet(Global.uid).setCallback(new Callback<ArrayList<Group>>() { // from class: com.vkontakte.android.data.Groups.1.1
                        @Override // com.vkontakte.android.api.Callback
                        public void success(ArrayList<Group> list) {
                            Groups.groups.clear();
                            Groups.groups.addAll(list);
                            GroupsCache.replace(list);
                            Groups.index.bind(Groups.groups);
                            Groups.index.build();
                        }

                        @Override // com.vkontakte.android.api.Callback
                        public void fail(APIRequest.ErrorResponse error) {
                            Groups.groups.clear();
                            Groups.groups.addAll(GroupsCache.get());
                            Groups.index.bind(Groups.groups);
                            Groups.index.build();
                        }
                    }).execSync();
                }
                Groups.index.bind(Groups.groups);
                Groups.index.build();
                VKApplication.context.sendBroadcast(new Intent(Groups.ACTION_GROUP_LIST_CHANGED));
            }
        });
    }

    public static void addGroup(Group group, boolean sendGlobalNotify) {
        groups.add(group);
        GroupsCache.add(group, VKApplication.context);
        index.bind(groups);
        index.build();
        if (sendGlobalNotify) {
            VKApplication.context.sendBroadcast(new Intent(ACTION_GROUP_LIST_CHANGED));
        }
    }

    public static void getGroups(ArrayList<Group> out) {
        out.addAll(groups);
    }

    public static void getAdminedGroups(ArrayList<Group> out) {
        for (Group g : groups) {
            if (g.isAdmin) {
                out.add(g);
            }
        }
    }

    public static boolean isGroupMember(int gid) {
        for (Group g : groups) {
            if (g.id == gid) {
                return true;
            }
        }
        return false;
    }

    public static boolean isGroupAdmin(int gid) {
        for (Group g : groups) {
            if (g.id == gid) {
                Log.i("vk", "is group admin " + gid + " -> " + g.isAdmin);
                return g.isAdmin;
            }
        }
        return false;
    }

    public static Group getById(int gid) {
        for (Group g : groups) {
            if (g.id == gid) {
                return g;
            }
        }
        return null;
    }

    public static int getAdminLevel(int gid) {
        for (Group g : groups) {
            if (g.id == gid) {
                return g.adminLevel;
            }
        }
        return 0;
    }

    public static void reset() {
        groups.clear();
        index = new SearchIndexer<>();
    }

    public static List<Group> search(String q) {
        return index.search(q);
    }

    public static void resultFromApi(JSONObject resp, JSONObject data) {
        try {
            reload(true);
        } catch (Exception e) {
        }
    }
}
