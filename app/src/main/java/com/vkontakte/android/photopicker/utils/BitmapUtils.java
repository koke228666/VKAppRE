package com.vkontakte.android.photopicker.utils;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.net.Uri;
import com.vkontakte.android.photopicker.R;
import com.vkontakte.android.photopicker.core.AppContext;
import com.vkontakte.android.photopicker.core.Dp;
import com.vkontakte.android.photopicker.core.Logger;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

/* JADX INFO: loaded from: classes.dex */
public class BitmapUtils {
    private static final String TAG = "BitmapUtils";

    private BitmapUtils() {
    }

    public static Bitmap decodeBitmapFromContentUri(ContentResolver resolver, Uri uri, int MAX_DIM) throws FileNotFoundException {
        InputStream inputStream;
        byte[] byteArr = new byte[0];
        byte[] buffer = new byte[1024];
        int count = 0;
        try {
            if (uri.getScheme().equalsIgnoreCase("file")) {
                inputStream = new FileInputStream(uri.toString().substring(7));
            } else {
                inputStream = resolver.openInputStream(uri);
            }
            while (true) {
                int len = inputStream.read(buffer);
                if (len <= -1) {
                    break;
                }
                if (len != 0) {
                    if (count + len > byteArr.length) {
                        byte[] newbuf = new byte[(count + len) * 2];
                        System.arraycopy(byteArr, 0, newbuf, 0, count);
                        byteArr = newbuf;
                    }
                    System.arraycopy(buffer, 0, byteArr, count, len);
                    count += len;
                }
            }
            inputStream.close();
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(byteArr, 0, count, options);
            int origWidth = options.outWidth;
            int origHeight = options.outHeight;
            if (origWidth > MAX_DIM || origHeight > MAX_DIM) {
                int k = 1;
                int tmpHeight = origHeight;
                int tmpWidth = origWidth;
                while (true) {
                    tmpWidth /= 2;
                    tmpHeight /= 2;
                    k *= 2;
                    if (tmpWidth / 2 < MAX_DIM && tmpHeight / 2 < MAX_DIM) {
                        break;
                    }
                }
                options.inSampleSize = k;
            } else {
                options.inSampleSize = 1;
            }
            options.inPurgeable = true;
            options.inInputShareable = true;
            options.inJustDecodeBounds = false;
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
            return BitmapFactory.decodeByteArray(byteArr, 0, count, options);
        } catch (Throwable e) {
            Logger.e("tmp", "", e);
            return null;
        }
    }

    public static Bitmap rotateBitmap(Bitmap original, int angle) {
        if (original == null) {
            Logger.d(TAG, "Image cannot be rotated, because it's null");
            return null;
        }
        if (angle != 0) {
            Matrix matrix = new Matrix();
            matrix.preRotate(angle);
            try {
                Bitmap result = Bitmap.createBitmap(original, 0, 0, original.getWidth(), original.getHeight(), matrix, false);
                return result;
            } catch (Throwable throwable) {
                Logger.e(TAG, "Cannot rotate bitmap", throwable);
                return original;
            }
        }
        return original;
    }

    public static Bitmap cropBitmap(Bitmap original, RectF cropArea) {
        if (original == null) {
            Logger.d(TAG, "Image cannot be cropped, because it's null");
            return null;
        }
        if (cropArea != null) {
            int x = (int) (original.getWidth() * cropArea.left);
            int y = (int) (original.getHeight() * cropArea.top);
            int width = ((int) (original.getWidth() * cropArea.right)) - x;
            int height = ((int) (original.getHeight() * cropArea.bottom)) - y;
            try {
                int MAX_DIMENSION = (int) ((PhotoPickerUtils.getScreenWidth() * 2.0f) / 3.0f);
                Bitmap notScaledResult = Bitmap.createBitmap(original, x, y, width, height, (Matrix) null, false);
                if (notScaledResult.getWidth() > MAX_DIMENSION && notScaledResult.getHeight() > MAX_DIMENSION) {
                    return notScaledResult;
                }
                Bitmap result = scaleBitmap(notScaledResult, MAX_DIMENSION);
                return result;
            } catch (Throwable throwable) {
                Logger.e(TAG, "Cannot crop bitmap", throwable);
                return original;
            }
        }
        return original;
    }

    public static Bitmap scaleBitmap(Bitmap original, int desiredRes) {
        if (original == null) {
            Logger.d(TAG, "Image cannot be resized, because it's null");
            return null;
        }
        float scaleW = desiredRes / original.getWidth();
        float scaleH = desiredRes / original.getHeight();
        float scale = Math.min(scaleW, scaleH);
        try {
            return Bitmap.createScaledBitmap(original, (int) (original.getWidth() * scale), (int) (original.getHeight() * scale), true);
        } catch (Throwable throwable) {
            Logger.e(TAG, "Cannot rotate bitmap", throwable);
            return original;
        }
    }

    public static class BitmapSize {
        public final int height;
        public final int width;

        public BitmapSize(int width, int height) {
            this.width = width;
            this.height = height;
        }
    }

    public static Bitmap getBitmapFromAsset(String strName, Activity activity) throws IOException {
        AssetManager assetManager = activity.getAssets();
        InputStream istr = assetManager.open(strName);
        Bitmap bitmap = BitmapFactory.decodeStream(istr);
        istr.close();
        return bitmap;
    }

    public static Bitmap getFailedBitmap(int size) {
        boolean split = true;
        int textSize = 24;
        float textOffset = Dp.toPx(7);
        if (size == -1) {
            size = (int) AppContext.getAppContext().getResources().getDimension(R.dimen.gridview_item_width_image);
            split = true;
            textSize = 10;
        }
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565);
        Paint p = new Paint();
        p.setAntiAlias(true);
        p.setColor(-1);
        p.setTextSize(Dp.toPx(textSize));
        Canvas c = new Canvas(bitmap);
        c.drawColor(-15658735);
        Context context = AppContext.getAppContext();
        if (!split) {
            String msg = context.getString(R.string.image_corrupted_1) + " " + context.getString(R.string.image_corrupted_2);
            float msgSize = p.measureText(msg, 0, msg.length());
            c.drawText(msg, (int) ((size / 2.0f) - (msgSize / 2.0f)), (int) ((size / 2.0f) + textOffset), p);
        } else {
            String msg1 = context.getString(R.string.image_corrupted_1);
            String msg2 = context.getString(R.string.image_corrupted_2);
            float msg1Size = p.measureText(msg1, 0, msg1.length());
            float msg2Size = p.measureText(msg2, 0, msg2.length());
            float scaledTextSize = Dp.toPx(textSize);
            int center = (int) (size / 2.0f);
            c.drawText(msg1, (int) (center - (msg1Size / 2.0f)), (int) ((center - (scaledTextSize / 2.0f)) + textOffset), p);
            c.drawText(msg2, (int) (center - (msg2Size / 2.0f)), (int) (center + (scaledTextSize / 2.0f) + textOffset), p);
        }
        return bitmap;
    }
}
