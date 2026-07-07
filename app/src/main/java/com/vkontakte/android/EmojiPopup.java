package com.vkontakte.android;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupWindow;
import com.vkontakte.android.EmojiView;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.data.Stickers;
import com.vkontakte.android.ui.ActionBarHacks;

/* JADX INFO: loaded from: classes.dex */
public class EmojiPopup {
    public static final String ACTION_HIDE_POPUP = "com.vkontakte.andoroid.HIDE_EMOJI_POPUP";
    private int btnRes;
    private View contentView;
    private Context context;
    private PopupWindow emojiPopup;
    private EmojiView emojiView;
    private boolean isTablet;
    private int keyboardHeight;
    private boolean keyboardVisible;
    private BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.EmojiPopup.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (EmojiPopup.ACTION_HIDE_POPUP.equals(intent.getAction())) {
                EmojiPopup.this.hide();
            }
            if (Stickers.ACTION_STICKERS_UPDATED.equals(intent.getAction()) && EmojiPopup.this.showStickers && EmojiPopup.this.emojiView != null) {
                EmojiPopup.this.emojiView.tempFailedPacks.clear();
                EmojiPopup.this.emojiView.updateStickers();
            }
        }
    };
    private boolean showStickers;
    private StickerClickListener stickerListener;

    public interface StickerClickListener {
        void onStickerSelected(StickerAttachment stickerAttachment);
    }

    public EmojiPopup(Context c, View content, int icon, boolean stickers) {
        this.context = c;
        this.contentView = content;
        this.btnRes = icon;
        this.showStickers = stickers;
        this.isTablet = (this.context.getResources().getConfiguration().screenLayout & 15) >= 3;
        content.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.vkontakte.android.EmojiPopup.2
            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public boolean onPreDraw() {
                EditText edit = (EditText) EmojiPopup.this.contentView.findViewById(R.id.writebar_edit);
                if (edit != null) {
                    edit.setImeOptions(edit.getImeOptions() | 33554432);
                    return true;
                }
                return true;
            }
        });
    }

    public void onKeyboardStateChanged(boolean visible, int h) {
        if (!this.isTablet) {
            this.keyboardVisible = visible;
            this.keyboardHeight = h;
            if (visible && this.contentView.getPaddingBottom() == 0 && this.emojiPopup != null && this.emojiPopup.isShowing()) {
                this.emojiPopup.setHeight(h);
                this.emojiPopup.dismiss();
                this.emojiPopup.showAtLocation(((Activity) this.context).getWindow().getDecorView(), 83, 0, 0);
            }
            if (visible && this.contentView.getPaddingBottom() > 0) {
                showEmojiPopup(false);
            }
            if (!visible && this.emojiPopup != null && this.emojiPopup.isShowing()) {
                showEmojiPopup(false);
            }
            DisplayMetrics dm = this.contentView.getResources().getDisplayMetrics();
            if (dm.widthPixels > dm.heightPixels) {
                if (visible) {
                    if (Build.VERSION.SDK_INT >= 21) {
                        ActionBarHacks.setShowHideAnimationsEnabled(((Activity) this.context).getActionBar(), false);
                    }
                    ((Activity) this.context).getActionBar().hide();
                    if (Build.VERSION.SDK_INT >= 21) {
                        ActionBarHacks.setShowHideAnimationsEnabled(((Activity) this.context).getActionBar(), true);
                    }
                    if (Build.VERSION.SDK_INT >= 21) {
                        ((Activity) this.context).getWindow().setStatusBarColor(1342177280);
                        ((Activity) this.context).getWindow().getDecorView().setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { // from class: com.vkontakte.android.EmojiPopup.3
                            @Override // android.view.View.OnApplyWindowInsetsListener
                            public WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
                                return windowInsets.replaceSystemWindowInsets(0, 0, 0, windowInsets.getSystemWindowInsetBottom());
                            }
                        });
                        return;
                    }
                    return;
                }
                ((Activity) this.context).getActionBar().show();
                if (Build.VERSION.SDK_INT >= 21) {
                    ((Activity) this.context).getWindow().setStatusBarColor(this.context.getResources().getColor(R.color.status_bar_bg));
                    ((Activity) this.context).getWindow().getDecorView().setOnApplyWindowInsetsListener(null);
                    return;
                }
                return;
            }
            ((Activity) this.context).getActionBar().show();
            if (Build.VERSION.SDK_INT >= 21) {
                ((Activity) this.context).getWindow().setStatusBarColor(this.context.getResources().getColor(R.color.status_bar_bg));
                ((Activity) this.context).getWindow().getDecorView().setOnApplyWindowInsetsListener(null);
            }
        }
    }

    public void showEmojiPopup(boolean show) {
        View focus;
        if (show != isShowing()) {
            InputMethodManager imm = (InputMethodManager) this.context.getSystemService("input_method");
            if (!this.isTablet) {
                if (show) {
                    IntentFilter filter = new IntentFilter();
                    filter.addAction(ACTION_HIDE_POPUP);
                    if (this.showStickers) {
                        filter.addAction(Stickers.ACTION_STICKERS_UPDATED);
                    }
                    VKApplication.context.registerReceiver(this.receiver, filter, "com.vkontakte.android.permission.ACCESS_DATA", null);
                    if (this.emojiPopup == null) {
                        createEmojiPopup();
                    }
                    if (this.keyboardHeight <= Global.scale(100.0f)) {
                        this.keyboardHeight = this.context.getSharedPreferences("emoji", 0).getInt("kbd_height" + this.context.getResources().getDisplayMetrics().widthPixels + "_" + this.context.getResources().getDisplayMetrics().heightPixels, Global.scale(200.0f));
                    }
                    if (this.keyboardHeight < Global.scale(200.0f)) {
                        this.keyboardHeight = Global.scale(200.0f);
                    }
                    if (!this.keyboardVisible && this.keyboardHeight > (this.contentView.getHeight() / 3) * 2) {
                        this.keyboardHeight = (this.contentView.getHeight() / 3) * 2;
                    }
                    this.emojiPopup.setHeight(View.MeasureSpec.makeMeasureSpec(this.keyboardHeight, APIRequest.ERROR_FLAG_LOCALIZED));
                    this.emojiPopup.setWidth(View.MeasureSpec.makeMeasureSpec(this.context.getResources().getDisplayMetrics().widthPixels, APIRequest.ERROR_FLAG_LOCALIZED));
                    int bottom = 0;
                    if (Build.VERSION.SDK_INT >= 20 && this.contentView.getHeight() > this.contentView.getWidth()) {
                        bottom = ViewUtils.getNavigationBarHeight(this.context);
                    }
                    this.emojiPopup.showAtLocation(((Activity) this.context).getWindow().getDecorView(), 83, 0, bottom);
                    if (!this.keyboardVisible) {
                        this.contentView.setPadding(0, 0, 0, this.keyboardHeight);
                        ((ImageView) this.contentView.findViewById(R.id.writebar_attach)).setImageResource(R.drawable.ic_msg_panel_hide);
                    } else {
                        ((ImageView) this.contentView.findViewById(R.id.writebar_attach)).setImageResource(R.drawable.ic_msg_panel_kb);
                    }
                    this.emojiPopup.setOnDismissListener(new PopupWindow.OnDismissListener() { // from class: com.vkontakte.android.EmojiPopup.4
                        @Override // android.widget.PopupWindow.OnDismissListener
                        public void onDismiss() {
                            try {
                                VKApplication.context.unregisterReceiver(EmojiPopup.this.receiver);
                            } catch (Exception e) {
                            }
                        }
                    });
                } else {
                    ((ImageView) this.contentView.findViewById(R.id.writebar_attach)).setImageResource(this.btnRes);
                    this.emojiPopup.dismiss();
                    this.contentView.post(new Runnable() { // from class: com.vkontakte.android.EmojiPopup.5
                        @Override // java.lang.Runnable
                        public void run() {
                            EmojiPopup.this.contentView.setPadding(0, 0, 0, 0);
                        }
                    });
                }
            } else if (show) {
                if (this.emojiPopup == null) {
                    createEmojiPopup();
                }
                IntentFilter filter2 = new IntentFilter();
                filter2.addAction(ACTION_HIDE_POPUP);
                if (this.showStickers) {
                    filter2.addAction(Stickers.ACTION_STICKERS_UPDATED);
                }
                VKApplication.context.registerReceiver(this.receiver, filter2, "com.vkontakte.android.permission.ACCESS_DATA", null);
                this.emojiPopup.setWidth(Global.scale(350.0f));
                this.emojiPopup.setHeight(Global.scale(260.0f));
                final BackgroundDrawable bd = new BackgroundDrawable(this.showStickers ? -1 : -1315086);
                this.emojiPopup.setBackgroundDrawable(bd);
                this.emojiPopup.setOutsideTouchable(true);
                final View anchor = this.contentView.findViewById(R.id.writebar_attach);
                this.emojiPopup.showAsDropDown(anchor, -((this.emojiPopup.getWidth() / 2) - (anchor.getWidth() / 2)), 0);
                final int[] eloc = {0, 0};
                final int[] aloc = {0, 0};
                anchor.getLocationOnScreen(aloc);
                Rect frame = new Rect();
                ((Activity) this.context).getWindow().getDecorView().getWindowVisibleDisplayFrame(frame);
                if (this.emojiPopup.getHeight() > frame.height() && (focus = ((Activity) this.context).getCurrentFocus()) != null) {
                    imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
                }
                this.emojiView.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.vkontakte.android.EmojiPopup.6
                    @Override // android.view.ViewTreeObserver.OnPreDrawListener
                    public boolean onPreDraw() {
                        EmojiPopup.this.emojiView.getViewTreeObserver().removeOnPreDrawListener(this);
                        EmojiPopup.this.emojiView.getLocationOnScreen(eloc);
                        bd.setArrowX((aloc[0] - eloc[0]) + (anchor.getWidth() / 2));
                        return true;
                    }
                });
                this.emojiPopup.setOnDismissListener(new PopupWindow.OnDismissListener() { // from class: com.vkontakte.android.EmojiPopup.7
                    @Override // android.widget.PopupWindow.OnDismissListener
                    public void onDismiss() {
                        try {
                            VKApplication.context.unregisterReceiver(EmojiPopup.this.receiver);
                        } catch (Exception e) {
                        }
                    }
                });
            } else {
                this.emojiPopup.dismiss();
            }
            if (show && this.showStickers) {
                this.emojiView.updateStickers();
            }
        }
    }

    public void hide() {
        if (this.emojiPopup != null && this.emojiPopup.isShowing()) {
            try {
                showEmojiPopup(false);
            } catch (Exception e) {
                try {
                    VKApplication.context.unregisterReceiver(this.receiver);
                } catch (Exception e2) {
                }
            }
        }
    }

    public boolean isShowing() {
        return this.emojiPopup != null && this.emojiPopup.isShowing();
    }

    public void loadRecents() {
        if (this.emojiView != null) {
            this.emojiView.loadRecents();
        }
    }

    private void createEmojiPopup() {
        this.emojiView = new EmojiView(this.context, this.showStickers);
        this.emojiView.setListener(new EmojiView.StickerListener() { // from class: com.vkontakte.android.EmojiPopup.8
            @Override // com.vkontakte.android.EmojiView.Listener
            public void onEmojiSelected(String s) {
                EditText edit = (EditText) EmojiPopup.this.contentView.findViewById(R.id.writebar_edit);
                int pos = edit.getSelectionEnd();
                CharSequence em = Global.replaceEmoji(s);
                edit.setText(edit.getText().insert(pos, em));
                int pos2 = pos + em.length();
                edit.setSelection(pos2, pos2);
            }

            @Override // com.vkontakte.android.EmojiView.Listener
            public void onBackspace() {
                ((EditText) EmojiPopup.this.contentView.findViewById(R.id.writebar_edit)).dispatchKeyEvent(new KeyEvent(0, 67));
            }

            @Override // com.vkontakte.android.EmojiView.StickerListener
            public void onStickerSelected(StickerAttachment sticker) {
                if (EmojiPopup.this.stickerListener != null) {
                    EmojiPopup.this.stickerListener.onStickerSelected(sticker);
                }
            }
        });
        this.emojiPopup = new PopupWindow(this.emojiView);
    }

    public void setStickerClickListener(StickerClickListener l) {
        this.stickerListener = l;
    }

    public void selectStickersTab(int pack) {
        if (!this.showStickers) {
            throw new RuntimeException("Can't select tab when stickers disabled!");
        }
        this.emojiView.selectPackTab(pack);
    }

    private static class BackgroundDrawable extends Drawable {
        private static final int PADDING = Global.scale(5.0f);
        private static final int ARROW_SIZE = Global.scale(7.0f);
        private Bitmap bitmap = null;
        private int arrowX = 200;
        private Paint paint = new Paint();

        public BackgroundDrawable(int color) {
            this.paint.setColor(color);
            this.paint.setShadowLayer(Global.scale(4.0f), 0.0f, Global.scale(1.0f), 1426063360);
            this.paint.setAntiAlias(true);
        }

        @Override // android.graphics.drawable.Drawable
        public void draw(Canvas canvas) {
            Rect rect = copyBounds();
            if (this.bitmap == null || rect.width() != this.bitmap.getWidth() || rect.height() != this.bitmap.getHeight()) {
                this.bitmap = Bitmap.createBitmap(rect.width(), rect.height(), Bitmap.Config.ARGB_8888);
                Canvas c = new Canvas(this.bitmap);
                Rect r = new Rect(rect);
                r.offsetTo(0, 0);
                r.inset(PADDING, PADDING);
                r.bottom -= ARROW_SIZE;
                Path path = new Path();
                path.addRect(new RectF(r), Path.Direction.CW);
                path.moveTo(this.arrowX - ARROW_SIZE, r.bottom);
                path.lineTo(this.arrowX, r.bottom + ARROW_SIZE);
                path.lineTo(this.arrowX + ARROW_SIZE, r.bottom);
                path.close();
                c.drawPath(path, this.paint);
            }
            canvas.drawBitmap(this.bitmap, new Rect(0, 0, rect.width(), PADDING), new Rect(rect.left, rect.top, rect.right, rect.top + PADDING), this.paint);
            canvas.drawBitmap(this.bitmap, new Rect(0, (rect.height() - PADDING) - ARROW_SIZE, rect.width(), rect.height()), new Rect(rect.left, (rect.bottom - PADDING) - ARROW_SIZE, rect.right, rect.bottom), this.paint);
            canvas.drawBitmap(this.bitmap, new Rect(0, PADDING, PADDING, (rect.bottom - PADDING) - ARROW_SIZE), new Rect(rect.left, rect.top + PADDING, rect.left + PADDING, (rect.bottom - PADDING) - ARROW_SIZE), this.paint);
            canvas.drawBitmap(this.bitmap, new Rect(rect.width() - PADDING, PADDING, rect.width(), (rect.bottom - PADDING) - ARROW_SIZE), new Rect(rect.right - PADDING, rect.top + PADDING, rect.right, (rect.bottom - PADDING) - ARROW_SIZE), this.paint);
        }

        public void setArrowX(int x) {
            this.arrowX = Global.scale(5.0f) + x;
            this.bitmap = null;
        }

        @Override // android.graphics.drawable.Drawable
        public int getOpacity() {
            return -3;
        }

        @Override // android.graphics.drawable.Drawable
        public void setAlpha(int alpha) {
        }

        @Override // android.graphics.drawable.Drawable
        public void setColorFilter(ColorFilter cf) {
        }

        @Override // android.graphics.drawable.Drawable
        public boolean getPadding(Rect out) {
            out.set(PADDING, PADDING, PADDING, PADDING + ARROW_SIZE);
            return true;
        }
    }
}
