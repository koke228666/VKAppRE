package com.vkontakte.android.ui;

import android.graphics.Typeface;
import android.os.Build;
import com.vkontakte.android.VKApplication;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class Fonts {
    private static HashMap<Integer, Typeface> condensed = new HashMap<>();
    private static Typeface lightItalicTypeface;
    private static Typeface lightTypeface;

    public static Typeface getRobotoLight() {
        if (lightTypeface != null) {
            return lightTypeface;
        }
        if (Build.VERSION.SDK_INT >= 16) {
            lightTypeface = Typeface.create("sans-serif-light", 0);
        } else {
            lightTypeface = Typeface.createFromAsset(VKApplication.context.getAssets(), "fonts/Roboto-Light.ttf");
        }
        return lightTypeface;
    }

    public static Typeface getRobotoLightItalic() {
        if (lightItalicTypeface != null) {
            return lightItalicTypeface;
        }
        if (Build.VERSION.SDK_INT >= 16) {
            lightItalicTypeface = Typeface.create("sans-serif-light", 2);
        } else {
            lightItalicTypeface = Typeface.createFromAsset(VKApplication.context.getAssets(), "fonts/Roboto-LightItalic.ttf");
        }
        return lightItalicTypeface;
    }

    public static Typeface getRobotoCondensed(int style) {
        String file;
        Typeface result;
        if (condensed.containsKey(Integer.valueOf(style))) {
            return condensed.get(Integer.valueOf(style));
        }
        if (Build.VERSION.SDK_INT >= 16) {
            result = Typeface.create("sans-serif-condensed", style);
        } else {
            switch (style) {
                case 1:
                    file = "fonts/RobotoCondensed-Bold.ttf";
                    break;
                case 2:
                    file = "fonts/RobotoCondensed-Italic.ttf";
                    break;
                case 3:
                    file = "fonts/RobotoCondensed-BoldItalic.ttf";
                    break;
                default:
                    file = "fonts/RobotoCondensed-Regular.ttf";
                    break;
            }
            result = Typeface.createFromAsset(VKApplication.context.getAssets(), file);
        }
        condensed.put(Integer.valueOf(style), result);
        return result;
    }
}
