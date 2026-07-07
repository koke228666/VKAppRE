package com.vkontakte.android.data;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.R;

/* JADX INFO: loaded from: classes.dex */
public class Games {
    public static final String ACTION_RELOAD_INSTALLED = "com.vkontakte.android.games.RELOAD_INSTALLED";
    public static final String ACTION_RELOAD_REQUESTS = "com.vkontakte.android.games.RELOAD_REQUESTS";

    public static void open(String pkg, Bundle extras, Activity act, int id, String source, String csource) {
        String action;
        if (pkg == null || pkg.length() == 0) {
            Toast.makeText(act, "No platform_id, can't start app!", 0).show();
            return;
        }
        try {
            PackageManager mgr = act.getPackageManager();
            PackageInfo info = null;
            try {
                info = mgr.getPackageInfo(pkg, 128);
            } catch (PackageManager.NameNotFoundException e) {
            }
            if (info != null) {
                Intent launcherIntent = mgr.getLaunchIntentForPackage(pkg);
                if (launcherIntent == null) {
                    Toast.makeText(act, "Package " + pkg + " has no launchable activities", 0).show();
                    return;
                }
                if (extras != null) {
                    launcherIntent.putExtras(extras);
                }
                launcherIntent.putExtra("auth_user_id", Global.uid);
                act.startActivity(launcherIntent);
                action = "game_launch";
            } else {
                String utm = Uri.encode("utm_source=vk&utm_campaign=" + csource);
                try {
                    act.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("market://details?id=" + pkg + "&referrer=" + utm)));
                } catch (ActivityNotFoundException e2) {
                    act.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("http://play.google.com/store/apps/details?id=" + pkg + "&referrer=" + utm)));
                }
                action = "game_install";
            }
            Analytics.track("games_action").addParam("visit_source", source).addParam("action_type", action).addParam("click_source", csource).addParam("game_id", id + "").addParam("request_name", (extras == null || !extras.containsKey("name")) ? null : extras.getString("name")).commit();
        } catch (Exception x) {
            Log.w("vk", x);
            Toast.makeText(act, R.string.error, 0).show();
        }
    }
}
