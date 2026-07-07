package com.vkontakte.android.api;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import com.vkontakte.android.R;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class APIUtils {
    public static JSONArrayWithCount unwrapArray(JSONObject parent, String name) throws JSONException {
        if (!parent.has(name) || parent.optJSONObject(name) == null) {
            return null;
        }
        JSONArrayWithCount r = new JSONArrayWithCount();
        r.array = parent.getJSONObject(name).optJSONArray("items");
        if (r.array == null) {
            return null;
        }
        r.count = parent.getJSONObject(name).getInt("count");
        return r;
    }

    public static String getLocalizedError(Context context, int code, String msg) {
        if (code <= 0 || (1073741824 & code) <= 0) {
            switch (code) {
                case -2:
                case -1:
                    String msg2 = context.getString(R.string.err_text);
                    return msg2;
                case 10:
                    String msg3 = context.getString(R.string.err_internal);
                    return msg3;
                case 15:
                case 200:
                case APIRequest.ERROR_AUDIO_ACCESS /* 201 */:
                case 203:
                    String msg4 = context.getString(R.string.err_access);
                    return msg4;
                case 300:
                    String msg5 = context.getString(R.string.err_album_full);
                    return msg5;
                case APIRequest.ERROR_VIDEO_ALREADY_ADDED /* 800 */:
                    String msg6 = context.getString(R.string.video_already_added);
                    return msg6;
                default:
                    String msg7 = context.getString(R.string.error);
                    return msg7;
            }
        }
        return msg;
    }

    public static void showErrorToast(final Context context, int code, String msg) {
        if (context != null && code != 17 && code != 14 && code != 24) {
            final String text = getLocalizedError(context, code, msg);
            Runnable runnable = new Runnable() { // from class: com.vkontakte.android.api.APIUtils.1
                @Override // java.lang.Runnable
                public void run() {
                    Toast.makeText(context, text, 0).show();
                }
            };
            if (Looper.getMainLooper() == Looper.myLooper()) {
                runnable.run();
            } else {
                new Handler(Looper.getMainLooper()).post(runnable);
            }
        }
    }
}
