package com.vkontakte.android.api.messages;

import android.os.Build;
import android.text.TextUtils;
import android.util.Log;
import com.facebook.internal.ServerProtocol;
import com.vkontakte.android.GeoAttachment;
import com.vkontakte.android.Global;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.StickerAttachment;
import com.vkontakte.android.api.APIRequest;
import java.util.ArrayList;
import java.util.Iterator;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class MessagesSend extends APIRequest<Integer> {
    public MessagesSend(int uid, String msg, ArrayList<?> attachments, ArrayList<Integer> fwdMessages, GeoAttachment location, int tmpId) {
        super("messages.send");
        param("device", Build.BRAND + ":" + Build.MANUFACTURER + ":" + Build.MODEL + ":" + Build.PRODUCT);
        if (uid < 2000000000) {
            param("user_id", uid);
        } else {
            param("chat_id", uid - 2000000000);
        }
        if (msg != null && msg.length() > 0) {
            param(LongPollService.EXTRA_MESSAGE, msg);
        }
        if (location != null) {
            param("lat", location.lat + "").param("long", location.lon + "");
        }
        if (attachments != null && attachments.size() > 0) {
            Iterator<?> it2 = attachments.iterator();
            while (true) {
                if (!it2.hasNext()) {
                    break;
                }
                Object att = it2.next();
                if (att instanceof StickerAttachment) {
                    param("sticker_id", ((StickerAttachment) att).id);
                    param(APIRequest.REST_METHOD_BASE, "messages.sendSticker");
                    attachments.remove(att);
                    break;
                }
            }
        }
        if (attachments != null && attachments.size() > 0) {
            param("attachment", TextUtils.join(",", attachments));
        }
        if (fwdMessages != null && fwdMessages.size() > 0) {
            param("forward_messages", TextUtils.join(",", fwdMessages));
        }
        try {
            tmpId ^= ((Global.accessToken.charAt(0) | (Global.accessToken.charAt(1) << '\b')) | (Global.accessToken.charAt(2) << 16)) | (Global.accessToken.charAt(3) << 24);
        } catch (Exception x) {
            Log.w("vk", x);
        }
        param("guid", tmpId);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Integer parse(JSONObject o) {
        try {
            int mid = o.getInt("response");
            return Integer.valueOf(mid);
        } catch (Exception e) {
            return null;
        }
    }
}
