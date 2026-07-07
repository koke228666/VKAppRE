package com.vkontakte.android.api.photos;

import com.vkontakte.android.Log;
import com.vkontakte.android.Photo;
import com.vkontakte.android.api.APIRequest;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PhotosSave extends APIRequest<List<Photo>> {
    public PhotosSave(int albumID, int ownerID, String server, String photosList, String hash, String descr) {
        super("photos.save");
        param("album_id", albumID);
        if (ownerID < 0) {
            param("group_id", -ownerID);
        }
        param("server", server).param("photos_list", photosList).param("hash", hash);
        param("caption", descr);
        param("photo_sizes", 1);
    }

    @Override // com.vkontakte.android.api.APIRequest
    public List<Photo> parse(JSONObject o) {
        try {
            ArrayList<Photo> photos = new ArrayList<>();
            JSONArray a = o.getJSONArray("response");
            for (int i = 0; i < a.length(); i++) {
                photos.add(new Photo(a.getJSONObject(i)));
            }
            return photos;
        } catch (Exception x) {
            Log.w("Vk", x);
            return null;
        }
    }
}
