package com.vkontakte.android.api.photos;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PhotosGetChatUploadServer extends APIRequest<String> {
    public PhotosGetChatUploadServer(int chatID) {
        super("photos.getChatUploadServer");
        param("chat_id", chatID);
    }

    @Override // com.vkontakte.android.api.APIRequest
    public String parse(JSONObject o) {
        try {
            return o.getJSONObject("response").getString("upload_url");
        } catch (Exception e) {
            return null;
        }
    }
}
