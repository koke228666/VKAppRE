package com.vkontakte.android.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.support.v4.view.ViewCompat;
import android.text.BoringLayout;
import android.text.Layout;
import android.text.Spannable;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.View;
import com.vkontakte.android.Attachment;
import com.vkontakte.android.DialogEntry;
import com.vkontakte.android.GiftAttachment;
import com.vkontakte.android.Global;
import com.vkontakte.android.LinkSpan;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.data.Friends;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class DialogEntryView extends View {
    private static final int BACKGROUND_COLOR = 563063239;
    private Drawable mAttachIcon;
    private float mAttachLabelX;
    private float mAttachLabelY;
    private String mAttachText;
    private TextPaint mAttachTextPaint;
    private String mChatContentDescription;
    private Paint mCounterBgPaint;
    private RectF mCounterBounds;
    private float mCounterLabelX;
    private float mCounterLabelY;
    private String mCounterText;
    private TextPaint mCounterTextPaint;
    private DialogEntry mData;
    private boolean mDrawAttachIcon;
    private boolean mDrawAttachLabel;
    private boolean mDrawBackground;
    private boolean mDrawCounter;
    private boolean mDrawMessageText;
    private boolean mDrawOnline;
    private boolean mDrawSecondaryImage;
    private boolean mDrawTyping;
    private boolean mDrawUnreadBackground;
    private Paint mFilterBitmapPaint;
    private boolean mGroupChat;
    private int mMaxMessageHeight;
    private float mMessageLabelX;
    private float mMessageLabelY;
    private Layout mMessageLayout;
    private BoringLayout.Metrics mMessageSingleLineMetrics;
    private TextPaint mMessageTextPaint;
    private Drawable mOnlineDesktopIcon;
    private Drawable mOnlineDrawable;
    private Drawable mOnlineMobileIcon;
    private Bitmap mPlaceholderChat;
    private Bitmap mPlaceholderUser;
    private Bitmap mPrimaryImage;
    private Bitmap mSecondaryImage;
    private Rect mSubtitleBounds;
    private float mTimeLabelX;
    private float mTimeLabelY;
    private String mTimeText;
    private TextPaint mTimeTextPaint;
    private float mTitleLabelX;
    private float mTitleLabelY;
    private String mTitleText;
    private TextPaint mTitleTextPaint;
    private TypingDrawable mTypingDrawable;
    private float mTypingLabelX;
    private float mTypingLabelY;
    private String mTypingText;
    private TextPaint mTypingTextPaint;
    private List<UserProfile> mTypingUsers;
    private Paint mUnreadPaint;
    private boolean mUseShortFormat;
    private static final Rect PRIMARY_IMAGE_BOUNDS = new Rect(Global.scale(8.0f), Global.scale(8.0f), Global.scale(68.0f), Global.scale(68.0f));
    private static final Rect SECONDARY_IMAGE_BOUNDS = new Rect(Global.scale(78.0f), Global.scale(35.0f), Global.scale(78.0f) + Global.scale(33.0f), Global.scale(35.0f) + Global.scale(33.0f));
    private static final Rect TYPING_DRAWABLE_BOUNDS = new Rect(Global.scale(86.5f), Global.scale(44.0f), Global.scale(86.5f) + Global.scale(23.0f), Global.scale(44.0f) + Global.scale(14.5f));
    private static final int TOTAL_HEIGHT = Global.scale(76.0f);
    private static final int TITLE_BASELINE = Global.scale(25.0f);
    private static final int TITLE_HALF_HEIGHT = Global.scale(9.5f) >> 1;
    private static final int TIME_BASELINE = Global.scale(22.5f);
    private static final int PRIMARY_IMAGE_MARGIN = Global.scale(10.0f);
    private static final int TIME_MARGIN_LEFT = Global.scale(5.0f);
    private static final int TIME_MARGIN_RIGHT = Global.scale(10.0f);
    private static final int ONLINE_MARGIN = Global.scale(5.0f);
    private static final int CONTENT_MARGIN_RIGHT = Global.scale(4.5f);
    private static final int COUNTER_BORDER_RADIUS = Global.scale(2.0f);
    private static final int COUNTER_HORIZONTAL_PADDING = Global.scale(6.5f);
    private static final int COUNTER_VERTICAL_PADDING = Global.scale(2.5f);
    private static final int COUNTER_MARGIN_LEFT = Global.scale(7.0f);
    private static final int COUNTER_MARGIN_RIGHT = Global.scale(5.5f);
    private static final int COUNTER_TOP = Global.scale(40.0f);
    private static final int TYPING_MARGIN = Global.scale(9.0f);
    private static final int SECONDARY_IMAGE_MARGIN = Global.scale(5.0f);
    private static final int SHORT_SUBTITLE_BASELINE = Global.scale(57.0f);
    private static final int SHORT_SUBTITLE_UNREAD_MARGIN_LEFT = Global.scale(8.0f);
    private static final int SHORT_SUBTITLE_UNREAD_MARGIN_RIGHT = Global.scale(3.0f);
    private static final int SHORT_SUBTITLE_READ_MARGIN_LEFT = SHORT_SUBTITLE_UNREAD_MARGIN_RIGHT;
    private static final int ATTACH_ICON_MARGIN = Global.scale(6.0f);
    private static final int SUBTITLE_TOP = Global.scale(32.5f);
    private static final int ATTACH_ICON_TOP_EXTRA = Global.scale(1.0f);

    public DialogEntryView(Context context) {
        super(context);
        this.mCounterBounds = new RectF(0.0f, 0.0f, 0.0f, 0.0f);
        this.mSubtitleBounds = new Rect(0, SECONDARY_IMAGE_BOUNDS.top, 0, SECONDARY_IMAGE_BOUNDS.bottom);
        init(context);
    }

    private void init(Context context) {
        this.mTitleTextPaint = new TextPaint(1);
        this.mTitleTextPaint.setTextSize(Global.scale(17.0f));
        this.mTitleTextPaint.setColor(ViewCompat.MEASURED_STATE_MASK);
        this.mTypingTextPaint = new TextPaint(1);
        this.mTypingTextPaint.setTypeface(Typeface.DEFAULT);
        this.mTypingTextPaint.setTextSize(Global.scale(15.0f));
        this.mTypingTextPaint.setColor(-7829368);
        this.mMessageTextPaint = new TextPaint(1);
        this.mMessageTextPaint.setTypeface(Typeface.DEFAULT);
        this.mMessageTextPaint.setTextSize(Global.scale(15.0f));
        this.mMessageTextPaint.setColor(-7829368);
        this.mAttachTextPaint = new TextPaint(1);
        this.mAttachTextPaint.setTypeface(Typeface.DEFAULT);
        this.mAttachTextPaint.setTextSize(Global.scale(15.0f));
        this.mAttachTextPaint.setColor(-11635292);
        this.mTimeTextPaint = new TextPaint(1);
        this.mTimeTextPaint.setColor(1426063360);
        this.mTimeTextPaint.setTextSize(Global.scale(13.0f));
        this.mTimeTextPaint.setTypeface(Typeface.defaultFromStyle(2));
        this.mCounterTextPaint = new TextPaint(1);
        this.mCounterTextPaint.setColor(-1);
        this.mCounterTextPaint.setTextSize(Global.scale(17.0f));
        this.mUnreadPaint = new Paint();
        this.mUnreadPaint.setColor(BACKGROUND_COLOR);
        this.mCounterBgPaint = new Paint(1);
        this.mCounterBgPaint.setColor(-1302432369);
        this.mFilterBitmapPaint = new Paint(2);
        this.mPlaceholderUser = Global.getResBitmap(getResources(), R.drawable.user_placeholder);
        this.mPlaceholderChat = Global.getResBitmap(getResources(), R.drawable.group_placeholder);
        this.mOnlineDesktopIcon = context.getResources().getDrawable(R.drawable.ic_online);
        this.mOnlineMobileIcon = context.getResources().getDrawable(R.drawable.ic_online_mobile);
        this.mMessageSingleLineMetrics = createFontMetrics(this.mMessageTextPaint);
        this.mTypingDrawable = new TypingDrawable(context, R.drawable.ic_typing_list);
        this.mTypingDrawable.setCallback(this);
        if (this.mTypingDrawable.isStateful()) {
            this.mTypingDrawable.setState(getDrawableState());
        }
        this.mTypingDrawable.setVisible(getVisibility() == 0, true);
        this.mTypingDrawable.setBounds(TYPING_DRAWABLE_BOUNDS);
        this.mChatContentDescription = getResources().getString(R.string.notification_in_chat_summary);
        staticLayout();
    }

    /* JADX WARN: Removed duplicated region for block: B:76:0x0126  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void setData(com.vkontakte.android.DialogEntry r5) {
        /*
            Method dump skipped, instruction units count: 299
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vkontakte.android.ui.DialogEntryView.setData(com.vkontakte.android.DialogEntry):void");
    }

    public void setImages(Bitmap bitmap, int which) {
        if (bitmap != null) {
            boolean invalidate = false;
            switch (which) {
                case 0:
                    invalidate = bitmap != this.mPrimaryImage;
                    this.mPrimaryImage = bitmap;
                    break;
                case 1:
                    invalidate = bitmap != this.mSecondaryImage;
                    this.mSecondaryImage = bitmap;
                    break;
            }
            if (invalidate) {
                invalidate();
            }
        }
    }

    @Override // android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(View.MeasureSpec.getSize(widthMeasureSpec), TOTAL_HEIGHT);
    }

    @Override // android.view.View
    protected boolean verifyDrawable(Drawable dr) {
        return this.mTypingDrawable == dr || super.verifyDrawable(dr);
    }

    @Override // android.view.View
    public void jumpDrawablesToCurrentState() {
        super.jumpDrawablesToCurrentState();
        if (this.mTypingDrawable != null) {
            this.mTypingDrawable.jumpToCurrentState();
        }
    }

    @Override // android.view.View, android.graphics.drawable.Drawable.Callback
    public void invalidateDrawable(Drawable dr) {
        if (dr == this.mTypingDrawable) {
            invalidate();
        } else {
            super.invalidateDrawable(dr);
        }
    }

    @Override // android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        if (changed && this.mData != null) {
            layout();
        }
        super.onLayout(changed, left, top, right, bottom);
    }

    private void staticLayout() {
        this.mTimeLabelY = TIME_BASELINE;
        this.mTitleLabelX = PRIMARY_IMAGE_BOUNDS.right + PRIMARY_IMAGE_MARGIN;
        this.mTitleLabelY = TITLE_BASELINE;
        this.mCounterBounds.top = COUNTER_TOP;
        this.mCounterBounds.bottom = this.mCounterBounds.top + getRealTextHeight(this.mCounterTextPaint) + (COUNTER_VERTICAL_PADDING << 1);
        this.mCounterLabelY = (this.mCounterBounds.bottom - COUNTER_VERTICAL_PADDING) - this.mCounterTextPaint.descent();
        this.mTypingLabelX = TYPING_DRAWABLE_BOUNDS.right + TYPING_MARGIN;
        this.mTypingLabelY = SHORT_SUBTITLE_BASELINE;
        this.mMaxMessageHeight = Math.round(getRealTextHeight(this.mMessageTextPaint)) << 1;
    }

    private void layout() {
        CharSequence charSequence;
        int intrinsicWidth;
        CharSequence charSequence2;
        int intrinsicHeight;
        int width = getWidth();
        this.mTimeLabelX = (width - this.mTimeTextPaint.measureText(this.mTimeText)) - TIME_MARGIN_RIGHT;
        int iRound = Math.round((this.mTimeLabelX - this.mTitleLabelX) - TIME_MARGIN_LEFT);
        if (this.mDrawOnline) {
            this.mOnlineDrawable = this.mData.profile.online == 1 ? this.mOnlineDesktopIcon : this.mOnlineMobileIcon;
            iRound -= ONLINE_MARGIN + this.mOnlineDrawable.getIntrinsicWidth();
        }
        this.mTitleText = TextUtils.ellipsize(this.mData.profile.fullName, this.mTitleTextPaint, iRound, TextUtils.TruncateAt.END).toString();
        if (this.mOnlineDrawable != null) {
            int iRound2 = Math.round(this.mTitleLabelX + this.mTitleTextPaint.measureText(this.mTitleText) + ONLINE_MARGIN);
            if (this.mData.profile.online == 1) {
                intrinsicHeight = (TITLE_BASELINE - TITLE_HALF_HEIGHT) - (this.mOnlineDrawable.getIntrinsicHeight() >> 1);
            } else {
                intrinsicHeight = TITLE_BASELINE - this.mOnlineDrawable.getIntrinsicHeight();
            }
            this.mOnlineDrawable.setBounds(iRound2, intrinsicHeight, this.mOnlineDrawable.getIntrinsicWidth() + iRound2, this.mOnlineDrawable.getIntrinsicHeight() + intrinsicHeight);
        }
        this.mSubtitleBounds.left = PRIMARY_IMAGE_BOUNDS.right + PRIMARY_IMAGE_MARGIN;
        this.mSubtitleBounds.right = width - CONTENT_MARGIN_RIGHT;
        if (this.mDrawCounter) {
            this.mCounterText = String.valueOf(this.mData.unreadCount);
            this.mCounterBounds.right = (width - CONTENT_MARGIN_RIGHT) - COUNTER_MARGIN_RIGHT;
            this.mCounterBounds.left = (this.mCounterBounds.right - this.mCounterTextPaint.measureText(this.mCounterText)) - (COUNTER_HORIZONTAL_PADDING << 1);
            this.mCounterLabelX = this.mCounterBounds.left + COUNTER_HORIZONTAL_PADDING;
            this.mSubtitleBounds.right = (int) (this.mSubtitleBounds.right - ((this.mCounterBounds.width() + COUNTER_MARGIN_LEFT) + COUNTER_MARGIN_RIGHT));
        }
        CharSequence charSequence3 = null;
        if (this.mDrawTyping) {
            this.mSubtitleBounds.right = (int) (this.mSubtitleBounds.right - (this.mTypingLabelX - this.mSubtitleBounds.left));
        String string = TextUtils.ellipsize(makeTypingString(this.mTypingUsers), this.mMessageTextPaint, this.mSubtitleBounds.width(), TextUtils.TruncateAt.END).toString();
        this.mTypingText = string;
        this.mTypingDrawable.start();
        charSequence2 = string;
    } else {
        this.mTypingDrawable.stop();
        CharSequence serviceMessageText = this.mData.lastMessage.isServiceMessage ? this.mData.lastMessage.getServiceMessageText(Friends.getFromAll(this.mData.lastMessage.sender), this.mData.lastMessage.extras.getString("action_user_name_acc")) : this.mData.lastMessage.displayableText;
        this.mDrawMessageText = !TextUtils.isEmpty(serviceMessageText);
        if (this.mUseShortFormat) {
            if (this.mDrawSecondaryImage) {
                this.mSubtitleBounds.left += SECONDARY_IMAGE_BOUNDS.width() + SECONDARY_IMAGE_MARGIN;
            }
            this.mDrawAttachLabel = !this.mDrawMessageText;
            int i = this.mSubtitleBounds.left;
            int i2 = this.mSubtitleBounds.right;
            if (this.mDrawUnreadBackground) {
                intrinsicWidth = i + SHORT_SUBTITLE_UNREAD_MARGIN_LEFT;
                i2 -= SHORT_SUBTITLE_UNREAD_MARGIN_RIGHT;
            } else {
                intrinsicWidth = i + SHORT_SUBTITLE_READ_MARGIN_LEFT;
            }
            if (this.mDrawAttachIcon) {
                int i3 = intrinsicWidth;
                int iHeight = (this.mSubtitleBounds.top + (this.mSubtitleBounds.height() >> 1)) - (this.mAttachIcon.getIntrinsicHeight() >> 1);
                this.mAttachIcon.setBounds(i3, iHeight, this.mAttachIcon.getIntrinsicWidth() + i3, this.mAttachIcon.getIntrinsicHeight() + iHeight);
                intrinsicWidth += ATTACH_ICON_MARGIN + this.mAttachIcon.getIntrinsicWidth();
            }
            if (this.mDrawAttachLabel) {
                String string2 = TextUtils.ellipsize(getAttachText(this.mData), this.mAttachTextPaint, i2 - intrinsicWidth, TextUtils.TruncateAt.END).toString();
                this.mAttachText = string2;
                this.mAttachLabelX = intrinsicWidth;
                this.mAttachLabelY = SHORT_SUBTITLE_BASELINE;
                charSequence2 = string2;
            } else {
                CharSequence message = formatMessage(serviceMessageText, this.mMessageTextPaint, i2 - intrinsicWidth);
                this.mMessageLayout = BoringLayout.make(message, this.mMessageTextPaint, i2 - intrinsicWidth, Layout.Alignment.ALIGN_NORMAL, 1.0f, 0.0f, this.mMessageSingleLineMetrics, false);
                this.mMessageLabelX = intrinsicWidth;
                this.mMessageLabelY = (SHORT_SUBTITLE_BASELINE - this.mMessageLayout.getHeight()) + this.mMessageTextPaint.descent();
                charSequence2 = message;
            }
        } else {
            this.mDrawAttachLabel = ((this.mData.lastMessage.attachments == null || this.mData.lastMessage.attachments.isEmpty()) && (this.mData.lastMessage.fwdMessages == null || this.mData.lastMessage.fwdMessages.isEmpty())) ? false : true;
            int height = 0;
            if (this.mDrawMessageText) {
                if (this.mDrawAttachLabel) {
                    CharSequence message2 = formatMessage(serviceMessageText, this.mMessageTextPaint, this.mSubtitleBounds.width());
                    this.mMessageLayout = BoringLayout.make(message2, this.mMessageTextPaint, this.mSubtitleBounds.width(), Layout.Alignment.ALIGN_NORMAL, 1.0f, 0.0f, this.mMessageSingleLineMetrics, false);
                    charSequence = message2;
                } else {
                    CharSequence message3 = formatMessage(serviceMessageText, this.mMessageTextPaint, this.mSubtitleBounds.width() << 1);
                    this.mMessageLayout = new StaticLayout(message3, 0, message3.length(), this.mMessageTextPaint, this.mSubtitleBounds.width(), Layout.Alignment.ALIGN_NORMAL, 1.0f, 0.0f, false, TextUtils.TruncateAt.END, this.mSubtitleBounds.width() << 1);
                    charSequence = message3;
                }
                height = 0 + this.mMessageLayout.getHeight();
                this.mMessageLabelX = this.mSubtitleBounds.left;
                this.mMessageLabelY = SUBTITLE_TOP;
                charSequence3 = charSequence;
            }
            if (this.mDrawAttachIcon) {
                height += ATTACH_ICON_TOP_EXTRA;
                int i4 = this.mSubtitleBounds.left;
                int iRound3 = ((SUBTITLE_TOP + height) + (Math.round(getRealTextHeight(this.mAttachTextPaint)) >> 1)) - (this.mAttachIcon.getIntrinsicHeight() >> 1);
                this.mAttachIcon.setBounds(i4, iRound3, this.mAttachIcon.getIntrinsicWidth() + i4, this.mAttachIcon.getIntrinsicHeight() + iRound3);
                this.mSubtitleBounds.left += ATTACH_ICON_MARGIN + this.mAttachIcon.getIntrinsicWidth();
            }
            charSequence2 = charSequence3;
            if (this.mDrawAttachLabel) {
                this.mAttachLabelX = this.mSubtitleBounds.left;
                this.mAttachLabelY = (SUBTITLE_TOP + height) - Math.round(this.mAttachTextPaint.ascent());
                this.mAttachText = TextUtils.ellipsize(getAttachText(this.mData), this.mAttachTextPaint, this.mSubtitleBounds.width(), TextUtils.TruncateAt.END).toString();
                charSequence2 = charSequence3;
            }
        }
    }
        if (!TextUtils.isEmpty(charSequence2)) {
            setContentDescription((this.mGroupChat ? String.format(this.mChatContentDescription, this.mData.profile.fullName) : this.mData.profile.fullName) + " (" + this.mTimeText + "): " + ((Object) charSequence2));
        } else {
            setContentDescription((this.mGroupChat ? String.format(this.mChatContentDescription, this.mData.profile.fullName) : this.mData.profile.fullName) + " (" + this.mTimeText + ")");
        }
    }

    private String makeTypingString(List<UserProfile> typingUsers) {
        if (typingUsers.size() == 1) {
            return getResources().getString(R.string.chat_typing, typingUsers.get(0).firstName);
        }
        if (typingUsers.size() == 2) {
            return getResources().getString(R.string.chat_typing_multiple, typingUsers.get(0).firstName + " " + getResources().getString(R.string.ntf_two_users_c) + " " + typingUsers.get(1).firstName);
        }
        StringBuilder names = new StringBuilder();
        boolean firstTime = true;
        for (UserProfile profile : typingUsers) {
            if (firstTime) {
                firstTime = false;
            } else {
                names.append(", ".intern());
            }
            names.append(profile.firstName);
        }
        return getResources().getString(R.string.chat_typing_multiple, names);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        if (this.mDrawBackground) {
            canvas.drawColor(BACKGROUND_COLOR);
        }
        canvas.drawBitmap(this.mPrimaryImage, (Rect) null, PRIMARY_IMAGE_BOUNDS, this.mFilterBitmapPaint);
        canvas.drawText(this.mTimeText, this.mTimeLabelX, this.mTimeLabelY, this.mTimeTextPaint);
        canvas.drawText(this.mTitleText, this.mTitleLabelX, this.mTitleLabelY, this.mTitleTextPaint);
        if (this.mDrawOnline) {
            this.mOnlineDrawable.draw(canvas);
        }
        if (this.mDrawCounter) {
            canvas.drawRoundRect(this.mCounterBounds, COUNTER_BORDER_RADIUS, COUNTER_BORDER_RADIUS, this.mCounterBgPaint);
            canvas.drawText(this.mCounterText, this.mCounterLabelX, this.mCounterLabelY, this.mCounterTextPaint);
        }
        if (this.mDrawTyping) {
            this.mTypingDrawable.draw(canvas);
            canvas.drawText(this.mTypingText, this.mTypingLabelX, this.mTypingLabelY, this.mTypingTextPaint);
            return;
        }
        if (this.mDrawUnreadBackground) {
            canvas.drawRect(this.mSubtitleBounds, this.mUnreadPaint);
        }
        if (this.mDrawSecondaryImage) {
            canvas.drawBitmap(this.mSecondaryImage, (Rect) null, SECONDARY_IMAGE_BOUNDS, this.mFilterBitmapPaint);
        }
        if (this.mDrawAttachIcon) {
            this.mAttachIcon.draw(canvas);
        }
        if (this.mDrawAttachLabel) {
            canvas.drawText(this.mAttachText, this.mAttachLabelX, this.mAttachLabelY, this.mAttachTextPaint);
        }
        if (this.mDrawMessageText) {
            canvas.save();
            canvas.translate(this.mMessageLabelX, this.mMessageLabelY);
            canvas.clipRect(0, 0, this.mMessageLayout.getWidth(), this.mMaxMessageHeight);
            this.mMessageLayout.draw(canvas);
            canvas.restore();
        }
    }

    private String getAttachText(DialogEntry data) {
        if (data.lastMessage.attachments == null || data.lastMessage.attachments.isEmpty()) {
            return (this.mData.lastMessage.fwdMessages == null || this.mData.lastMessage.fwdMessages.isEmpty()) ? "".intern() : getResources().getQuantityString(R.plurals.num_attach_fwd_message, this.mData.lastMessage.fwdMessages.size(), Integer.valueOf(this.mData.lastMessage.fwdMessages.size()));
        }
        return Attachment.getLocalizedDescription(data.lastMessage.attachments.get(0));
    }

    private Drawable getAttachIcon(Attachment attachment) {
        if (attachment instanceof GiftAttachment) {
            return getResources().getDrawable(R.drawable.ic_dialog_gift);
        }
        return null;
    }

    private static CharSequence formatMessage(CharSequence text, TextPaint paint, int availableWidth) {
        CharSequence result = TextUtils.ellipsize(text, paint, availableWidth, TextUtils.TruncateAt.END);
        if (result instanceof Spannable) {
            Spannable spannable = (Spannable) result;
            int endOfEllipsize = 0;
            while (true) {
                if (endOfEllipsize == 65279 && endOfEllipsize >= spannable.length()) {
                    break;
                }
                endOfEllipsize++;
            }
            for (LinkSpan span : (LinkSpan[]) spannable.getSpans(0, endOfEllipsize, LinkSpan.class)) {
                spannable.removeSpan(span);
            }
            for (XImageSpan span2 : (XImageSpan[]) spannable.getSpans(endOfEllipsize, spannable.length() - 1, XImageSpan.class)) {
                spannable.removeSpan(span2);
            }
        }
        return result;
    }

    private static BoringLayout.Metrics createFontMetrics(Paint paint) {
        BoringLayout.Metrics metrics = new BoringLayout.Metrics();
        Paint.FontMetrics fontMetrics = paint.getFontMetrics();
        metrics.ascent = Math.round(fontMetrics.ascent);
        metrics.descent = Math.round(fontMetrics.descent);
        metrics.bottom = Math.round(fontMetrics.bottom);
        metrics.leading = Math.round(fontMetrics.leading);
        metrics.top = Math.round(fontMetrics.top);
        return metrics;
    }

    private static float getRealTextHeight(Paint paint) {
        return paint.descent() - paint.ascent();
    }
}
