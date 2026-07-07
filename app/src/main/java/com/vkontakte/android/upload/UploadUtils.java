package com.vkontakte.android.upload;

import android.database.Cursor;
import android.net.Uri;
import android.support.v4.os.EnvironmentCompat;
import com.vkontakte.android.VKApplication;
import java.io.File;

/* JADX INFO: loaded from: classes.dex */
public class UploadUtils {
    public static String getRealPathFromURI(Uri contentUri) {
        if ("file".equals(contentUri.getScheme())) {
            return contentUri.getPath();
        }
        try {
            String[] proj = {"_data"};
            Cursor cursor = VKApplication.context.getContentResolver().query(contentUri, proj, null, null, null);
            int column_index = cursor.getColumnIndexOrThrow("_data");
            cursor.moveToFirst();
            String string = cursor.getString(column_index);
            cursor.close();
            return string;
        } catch (Exception e) {
            return EnvironmentCompat.MEDIA_UNKNOWN;
        }
    }

    public static String getRealFileName(Uri uri) {
        String path = getRealPathFromURI(uri);
        return path == null ? EnvironmentCompat.MEDIA_UNKNOWN : new File(path).getName();
    }
}
