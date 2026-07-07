package com.vkontakte.android.api.pages;

import android.os.Bundle;
import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIException;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import java.util.Locale;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PagesGetHTML extends APIRequest<PagesGetHTML.Result> {
    Callback callback;
    private boolean needMeta;

    public static class Result {
        public Bundle meta;
        public String title;
        public String url;
    }

    public PagesGetHTML(int oid, int pid, boolean isSite) {
        super("execute");
        this.needMeta = false;
        this.needMeta = isSite;
        Locale locale = Locale.US;
        Object[] objArr = new Object[3];
        objArr[0] = Integer.valueOf(oid);
        objArr[1] = Integer.valueOf(pid);
        objArr[2] = Integer.valueOf(isSite ? 1 : 0);
        param("code", String.format(locale, "var p=API.pages.get({owner_id:%1$d,page_id:%2$d,need_html:1,site_preview:%3$d}); p=p+{source: \"\"}; if(%3$d==1){if(p.group_id>0){var g=API.groups.getById({group_id: p.group_id})[0]; p=p+{group_photo: g.photo_100, group_name: g.name};}if(p.group_id<0){var g=API.users.get({user_ids: -p.group_id, fields:\"photo_100,photo_50,first_name_gen,last_name_gen\"})[0]; p=p+{group_photo: g.photo_100, group_name: g.first_name+\" \"+g.last_name, name_gen: g.first_name_gen+\" \"+g.last_name_gen};}} return p;", objArr));
    }

    public PagesGetHTML(String title) {
        super("execute");
        this.needMeta = false;
        param("code", "var p=API.pages.get({title:Args.title,global:1,need_html:1}); p=p+{source: \"\"}; return p;");
        param("title", title);
    }

    public PagesGetHTML(int oid, String title) {
        super("execute");
        this.needMeta = false;
        param("code", "var p=API.pages.get({title:Args.title,owner_id:Args.oid,need_html:1}); p=p+{source: \"\"}; return p;");
        param("title", title);
        param("oid", oid);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            if (o.has("execute_errors")) {
                JSONObject je = o.getJSONArray("execute_errors").getJSONObject(0);
                throw new APIException(je.getInt("error_code"), je.getString("error_msg"));
            }
            Bundle meta = new Bundle();
            JSONObject r = o.getJSONObject("response");
            if (this.needMeta) {
                meta.putString("title", r.getString("title"));
                meta.putString("url", r.getString("url"));
                meta.putInt("date", r.getInt("created"));
                meta.putInt("views", r.getInt("views"));
                meta.putInt("group_id", r.getInt("group_id"));
                meta.putString("group_name", r.optString("group_name", ""));
                meta.putString("group_photo", r.optString("group_photo", ""));
                if (r.has("name_gen")) {
                    meta.putString("name_gen", r.getString("name_gen"));
                }
            }
            Result res = new Result();
            res.url = r.getString("view_url");
            res.title = r.getString("title");
            res.meta = meta;
            return res;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
