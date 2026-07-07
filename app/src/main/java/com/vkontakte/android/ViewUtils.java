package com.vkontakte.android;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Point;
import android.os.Build;
import android.support.v4.widget.ExploreByTouchHelper;
import android.util.DisplayMetrics;
import android.view.KeyCharacterMap;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class ViewUtils {
    private static HashMap<View, ObjectAnimator> visibilityAnims = new HashMap<>();

    public static View findViewByType(View container, Class<? extends View> type) {
        if (!type.isInstance(container)) {
            if (container instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) container;
                for (int i = 0; i < g.getChildCount(); i++) {
                    View result = findViewByType(g.getChildAt(i), type);
                    if (result != null) {
                        return result;
                    }
                }
            }
            return null;
        }
        return container;
    }

    public static Point getViewOffset(View v1, View v2) {
        int[] p1 = {0, 0};
        int[] p2 = {0, 0};
        v1.getLocationOnScreen(p1);
        v2.getLocationOnScreen(p2);
        return new Point(p1[0] - p2[0], p1[1] - p2[1]);
    }

    public static View.OnClickListener getViewOnClickListener(View view) {
        try {
            Method getListenerInfo = View.class.getDeclaredMethod("getListenerInfo", new Class[0]);
            getListenerInfo.setAccessible(true);
            Object listenerInfo = getListenerInfo.invoke(view, new Object[0]);
            Field listenerField = listenerInfo.getClass().getDeclaredField("mOnClickListener");
            listenerField.setAccessible(true);
            return (View.OnClickListener) listenerField.get(listenerInfo);
        } catch (Exception e) {
            return null;
        }
    }

    public static void setNoClipRecursive(View view) {
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            vg.setClipChildren(false);
            vg.setClipToPadding(false);
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (vg.getChildAt(i) instanceof ViewGroup) {
                    setNoClipRecursive(vg.getChildAt(i));
                }
            }
        }
    }

    public static void setNoFitRecursive(View view) {
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            vg.setClipChildren(false);
            vg.setClipToPadding(false);
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (vg.getChildAt(i) instanceof ViewGroup) {
                    setNoFitRecursive(vg.getChildAt(i));
                }
                vg.getChildAt(i).setFitsSystemWindows(false);
            }
        }
    }

    public static int getScreenOrientation(Activity act) {
        int rotation = act.getWindowManager().getDefaultDisplay().getRotation();
        DisplayMetrics dm = new DisplayMetrics();
        act.getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width = dm.widthPixels;
        int height = dm.heightPixels;
        if (((rotation == 0 || rotation == 2) && height > width) || ((rotation == 1 || rotation == 3) && width > height)) {
            switch (rotation) {
                case 0:
                    return 1;
                case 1:
                    return 0;
                case 2:
                    return 9;
                case 3:
                    return 8;
                default:
                    Log.e("vk", "Unknown screen orientation " + rotation + ". Defaulting to portrait.");
                    return 1;
            }
        }
        switch (rotation) {
            case 0:
                return 0;
            case 1:
                return 9;
            case 2:
                return 8;
            case 3:
                return 1;
            default:
                Log.e("vk", "Unknown screen orientation " + rotation + ". Defaulting to landscape.");
                return 0;
        }
    }

    public static void setVisibilityAnimated(final View view, final int visibility) {
        boolean vis = visibility == 0;
        boolean viewVis = view.getVisibility() == 0 && view.getTag(R.id.tag_visibility_anim) == null;
        if (vis != viewVis) {
            if (visibilityAnims.containsKey(view)) {
                visibilityAnims.get(view).cancel();
                visibilityAnims.remove(view);
            }
            if (vis) {
                float[] fArr = new float[2];
                fArr[0] = view.getAlpha() < 1.0f ? view.getAlpha() : 0.0f;
                fArr[1] = 1.0f;
                ObjectAnimator anim = ObjectAnimator.ofFloat(view, "alpha", fArr);
                anim.addListener(new AnimatorListenerAdapter() { // from class: com.vkontakte.android.ViewUtils.1
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationStart(Animator anim2) {
                        view.setVisibility(visibility);
                    }

                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator anim2) {
                        view.setVisibility(visibility);
                        ViewUtils.visibilityAnims.remove(view);
                    }

                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationCancel(Animator anim2) {
                        view.setVisibility(visibility);
                    }
                });
                anim.setDuration(300L);
                visibilityAnims.put(view, anim);
                anim.start();
                return;
            }
            ObjectAnimator anim2 = ObjectAnimator.ofFloat(view, "alpha", 0.0f);
            anim2.addListener(new AnimatorListenerAdapter() { // from class: com.vkontakte.android.ViewUtils.2
                boolean canceled = false;

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator anim3) {
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator anim3) {
                    view.setTag(R.id.tag_visibility_anim, null);
                    ViewUtils.visibilityAnims.remove(view);
                    if (!this.canceled) {
                        view.setVisibility(visibility);
                        view.setAlpha(1.0f);
                    }
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationCancel(Animator anim3) {
                    this.canceled = true;
                }
            });
            view.setTag(R.id.tag_visibility_anim, true);
            anim2.setDuration(300L);
            visibilityAnims.put(view, anim2);
            anim2.start();
        }
    }

    public static void cancelVisibilityAnimation(View view) {
        if (visibilityAnims.containsKey(view)) {
            visibilityAnims.get(view).cancel();
            view.setAlpha(1.0f);
        }
    }

    public static int getStatusBarHeight() {
        int resourceId = VKApplication.context.getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId <= 0) {
            return 0;
        }
        int result = VKApplication.context.getResources().getDimensionPixelSize(resourceId);
        return result;
    }

    public static void dumpViewHierarchy(View v, int depth) {
        String logstr = "";
        for (int i = 0; i < depth; i++) {
            logstr = logstr + "-";
        }
        String logstr2 = logstr + " " + v.toString();
        if (v instanceof TextView) {
            logstr2 = logstr2 + " ['" + ((Object) ((TextView) v).getText()) + "']";
        }
        String logstr3 = logstr2 + " (" + v.getWidth() + "x" + v.getHeight() + ")";
        switch (v.getVisibility()) {
            case 0:
                logstr3 = logstr3 + " VISIBLE";
                break;
            case 4:
                logstr3 = logstr3 + " INVISIBLE";
                break;
            case 8:
                logstr3 = logstr3 + " GONE";
                break;
        }
        String logstr4 = logstr3 + " BG=" + v.getBackground();
        if (v instanceof FrameLayout) {
            logstr4 = logstr4 + " FG=" + ((FrameLayout) v).getForeground();
        }
        String logstr5 = logstr4 + " pad=" + v.getPaddingLeft() + ";" + v.getPaddingTop() + ";" + v.getPaddingRight() + ";" + v.getPaddingBottom();
        if (v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams pp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            logstr5 = logstr5 + " margins=" + pp.leftMargin + ";" + pp.topMargin + ";" + pp.rightMargin + ";" + pp.bottomMargin;
        }
        Log.i("vk", logstr5);
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i2 = 0; i2 < vg.getChildCount(); i2++) {
                dumpViewHierarchy(vg.getChildAt(i2), depth + 1);
            }
        }
    }

    public static void setStatusBarColor(Window window, int color) {
        if (Build.VERSION.SDK_INT >= 21) {
            try {
                window.addFlags(ExploreByTouchHelper.INVALID_ID);
                window.setStatusBarColor(color);
            } catch (Exception e) {
            }
        }
    }

    public static void setNavigationBarColor(Window window, int color) {
        if (Build.VERSION.SDK_INT >= 21) {
            try {
                window.addFlags(ExploreByTouchHelper.INVALID_ID);
                window.getClass().getMethod("setNavigationBarColor", Integer.TYPE).invoke(window, Integer.valueOf(color));
            } catch (Exception e) {
            }
        }
    }

    public static int getNavigationBarHeight(Context context) {
        Resources resources;
        int resourceId;
        if (KeyCharacterMap.deviceHasKey(3) || KeyCharacterMap.deviceHasKey(4) || (resourceId = (resources = context.getResources()).getIdentifier("navigation_bar_height", "dimen", "android")) <= 0) {
            return 0;
        }
        return resources.getDimensionPixelOffset(resourceId);
    }
}
