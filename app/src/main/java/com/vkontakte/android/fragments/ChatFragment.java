package com.vkontakte.android.fragments;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;
import android.preference.PreferenceManager;
import android.support.v4.view.MotionEventCompat;
import android.support.v4.widget.ExploreByTouchHelper;
import android.text.ClipboardManager;
import android.text.Editable;
import android.text.Html;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.style.ImageSpan;
import android.text.style.StyleSpan;
import android.text.style.URLSpan;
import android.util.Base64;
import android.view.ActionMode;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AlphaAnimation;
import android.view.animation.Interpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.ScaleAnimation;
import android.view.animation.TranslateAnimation;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.gms.common.Scopes;
import com.vkontakte.android.AlbumAttachment;
import com.vkontakte.android.Attachment;
import com.vkontakte.android.AudioAttachment;
import com.vkontakte.android.AudioFile;
import com.vkontakte.android.ChatUser;
import com.vkontakte.android.DocumentAttachment;
import com.vkontakte.android.EmojiPopup;
import com.vkontakte.android.ForwardMessageActivity;
import com.vkontakte.android.FwdMessagesAttachment;
import com.vkontakte.android.GiftAttachment;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImageAttachment;
import com.vkontakte.android.ImageCache;
import com.vkontakte.android.Log;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.MainActivity;
import com.vkontakte.android.Message;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.PendingDocumentAttachment;
import com.vkontakte.android.PendingVideoAttachment;
import com.vkontakte.android.Photo;
import com.vkontakte.android.PhotoAttachment;
import com.vkontakte.android.PostAttachment;
import com.vkontakte.android.R;
import com.vkontakte.android.StickerAttachment;
import com.vkontakte.android.ThumbAttachment;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.VideoAttachment;
import com.vkontakte.android.ViewUtils;
import com.vkontakte.android.ZhukovLayout;
import com.vkontakte.android.api.APIUtils;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.VideoFile;
import com.vkontakte.android.api.messages.MessagesGetLastActivity;
import com.vkontakte.android.api.messages.MessagesSetActivity;
import com.vkontakte.android.cache.Cache;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.data.Messages;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import com.vkontakte.android.ui.ErrorView;
import com.vkontakte.android.ui.FixedScrollListView;
import com.vkontakte.android.ui.FlowLayout;
import com.vkontakte.android.ui.FwdMessageLevelView;
import com.vkontakte.android.ui.PendingPhotoAttachment;
import com.vkontakte.android.ui.SoftInputStateDetector;
import com.vkontakte.android.ui.WriteBar;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper;
import com.vkontakte.android.upload.Upload;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.TimeZone;

/* JADX INFO: loaded from: classes.dex */
public class ChatFragment extends VKFragment implements AdapterView.OnItemClickListener, AdapterView.OnItemLongClickListener, BackListener, HomeListener, StickerAttachment.Callback {
    private static final int FORWARD_RESULT = 200;
    public static ChatFragment activeInstance;
    private ActionMode actionMode;
    private MessagesAdapter adapter;
    private LinearLayout contentView;
    private EmojiPopup emojiPopup;
    private TextView emptyView;
    private ErrorView errorView;
    private ListImageLoaderWrapper imgLoader;
    private View jumpToEndBtn;
    private SoftInputStateDetector keyboardDetector;
    private long lastTypingRequest;
    private ListView list;
    private FrameLayout listWrap;
    private View loadMoreView;
    private View loadMoreViewBtm;
    private View openChatBtn;
    private int peer;
    private ProgressBar progress;
    private LinearLayout typingView;
    private WriteBar writeBar;
    private ArrayList<ListItem> items = new ArrayList<>();
    private ArrayList<Message> messages = new ArrayList<>();
    private ArrayList<Message> preloadedMessages = new ArrayList<>();
    private ArrayList<Message> preloadedMessagesDown = new ArrayList<>();
    private boolean isActive = false;
    private HashMap<Integer, String> userNamesAcc = new HashMap<>();
    private ArrayList<Integer> typingUsers = new ArrayList<>();
    private BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.ChatFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context arg0, Intent intent) {
            int i;
            if (ChatFragment.this.getActivity() != null) {
                if (LongPollService.ACTION_MESSAGE_DELETED.equals(intent.getAction())) {
                    int mid = intent.getIntExtra(LongPollService.EXTRA_MSG_ID, 0);
                    Iterator it2 = ChatFragment.this.messages.iterator();
                    while (true) {
                        if (!it2.hasNext()) {
                            break;
                        }
                        Message msg = (Message) it2.next();
                        if (msg.id == mid) {
                            ChatFragment.this.messages.remove(msg);
                            break;
                        }
                    }
                    ArrayList<ListItem> toRemove = new ArrayList<>();
                    for (ListItem item : ChatFragment.this.items) {
                        if (item.msgId == mid) {
                            toRemove.add(item);
                        }
                    }
                    ChatFragment.this.items.removeAll(toRemove);
                    ChatFragment.this.removeRepeatingDates();
                    ChatFragment.this.updateList();
                    return;
                }
                if (LongPollService.ACTION_MESSAGE_RSTATE_CHANGED.equals(intent.getAction())) {
                    int mid2 = intent.getIntExtra(LongPollService.EXTRA_MSG_ID, 0);
                    boolean state = intent.getBooleanExtra(LongPollService.EXTRA_READ_STATE, false);
                    if (!intent.hasExtra("le")) {
                        for (Message m : ChatFragment.this.messages) {
                            if (m.id == mid2) {
                                m.readState = state;
                            }
                        }
                        int i2 = ChatFragment.this.list.getHeaderViewsCount();
                        for (ListItem item2 : ChatFragment.this.items) {
                            if (item2.msgId == mid2) {
                                item2.readState = state;
                                if (ChatFragment.this.list.getFirstVisiblePosition() <= i2 && ChatFragment.this.list.getLastVisiblePosition() >= i2) {
                                    int childNum = i2 - ChatFragment.this.list.getFirstVisiblePosition();
                                    if (Build.VERSION.SDK_INT < 14 || !(ChatFragment.this.list.getChildAt(childNum).getBackground() instanceof ColorDrawable) || ((ColorDrawable) ChatFragment.this.list.getChildAt(childNum).getBackground()).getAlpha() <= 0) {
                                        ChatFragment.this.list.getChildAt(childNum).setBackgroundColor(state ? 0 : -2694936);
                                    } else {
                                        ColorDrawable cd = new ColorDrawable();
                                        cd.setColor(-2694936);
                                        ChatFragment.this.list.getChildAt(childNum).setBackgroundDrawable(cd);
                                        int[] iArr = new int[1];
                                        iArr[0] = state ? 0 : MotionEventCompat.ACTION_MASK;
                                        ObjectAnimator.ofInt(cd, "alpha", iArr).setDuration(500L).start();
                                    }
                                }
                            }
                            i2++;
                        }
                        return;
                    }
                    boolean in = intent.getBooleanExtra("in", false);
                    int peer = intent.getIntExtra(LongPollService.EXTRA_PEER_ID, 0);
                    if (peer == ChatFragment.this.peer) {
                        for (Message m2 : ChatFragment.this.messages) {
                            if (m2.id <= mid2 && m2.out != in) {
                                m2.readState = state;
                            }
                        }
                        int i3 = ChatFragment.this.list.getHeaderViewsCount();
                        for (ListItem item3 : ChatFragment.this.items) {
                            if (item3.msgId <= mid2 && item3.isOut != in) {
                                if (ChatFragment.this.list.getFirstVisiblePosition() <= i3 && ChatFragment.this.list.getLastVisiblePosition() >= i3) {
                                    int childNum2 = i3 - ChatFragment.this.list.getFirstVisiblePosition();
                                    if (Build.VERSION.SDK_INT < 14 || !(ChatFragment.this.list.getChildAt(childNum2).getBackground() instanceof ColorDrawable) || ((ColorDrawable) ChatFragment.this.list.getChildAt(childNum2).getBackground()).getAlpha() <= 0) {
                                        ChatFragment.this.list.getChildAt(childNum2).setBackgroundColor(state ? 0 : -2694936);
                                    } else {
                                        ColorDrawable cd2 = new ColorDrawable();
                                        cd2.setColor(-2694936);
                                        ChatFragment.this.list.getChildAt(childNum2).setBackgroundDrawable(cd2);
                                        int[] iArr2 = new int[1];
                                        iArr2[0] = state ? 0 : MotionEventCompat.ACTION_MASK;
                                        ObjectAnimator.ofInt(cd2, "alpha", iArr2).setDuration(500L).start();
                                    }
                                }
                                item3.readState = state;
                            }
                            i3++;
                        }
                        return;
                    }
                    return;
                }
                if (LongPollService.ACTION_CHAT_CHANGED.equals(intent.getAction())) {
                    if (intent.getIntExtra("id", 0) + 2000000000 == ChatFragment.this.peer) {
                        ChatFragment.this.updateChatUsers(false);
                        return;
                    }
                    return;
                }
                if (LongPollService.ACTION_NEW_MESSAGE.equals(intent.getAction())) {
                    if ((!ChatFragment.this.dataLoading || ChatFragment.this.messages.size() != 0) && intent.getIntExtra(LongPollService.EXTRA_PEER_ID, 0) == ChatFragment.this.peer) {
                        if (ChatFragment.this.offsetFromBottom > 0) {
                            ChatFragment.access$808(ChatFragment.this);
                            return;
                        }
                        Message m3 = (Message) intent.getParcelableExtra(LongPollService.EXTRA_MESSAGE);
                        if (m3.extras != null && m3.extras.containsKey("action_mid")) {
                            ChatFragment.this.userNamesAcc.put(Integer.valueOf(m3.extras.getInt("action_mid", 0)), intent.getStringExtra("action_user_name_acc"));
                        }
                        for (Message msg2 : ChatFragment.this.messages) {
                            if (msg2.id == m3.id) {
                                return;
                            }
                        }
                        int insertAt = -1;
                        if (ChatFragment.this.messages.size() == 0 || m3.id < 0 || ((Message) ChatFragment.this.messages.get(ChatFragment.this.messages.size() - 1)).time < m3.time) {
                            ChatFragment.this.messages.add(m3);
                        } else {
                            int prevID = Integer.MAX_VALUE;
                            int i4 = ChatFragment.this.messages.size() - 1;
                            while (true) {
                                if (i4 < 0) {
                                    break;
                                }
                                Message lm = (Message) ChatFragment.this.messages.get(i4);
                                if (m3.id >= prevID) {
                                    if ((lm.id > 0 ? lm.id : Integer.MAX_VALUE) <= m3.id) {
                                        int afterID = ((Message) ChatFragment.this.messages.get(Math.min(ChatFragment.this.messages.size() - 1, i4 + 2))).id;
                                        ChatFragment.this.messages.add(Math.min(ChatFragment.this.messages.size() - 1, i4 + 2), m3);
                                        int j = 0;
                                        while (true) {
                                            if (j >= ChatFragment.this.items.size()) {
                                                break;
                                            }
                                            if (((ListItem) ChatFragment.this.items.get(j)).msgId != afterID) {
                                                j++;
                                            } else {
                                                insertAt = j;
                                                break;
                                            }
                                        }
                                    }
                                }
                                prevID = lm.id > 0 ? lm.id : Integer.MAX_VALUE;
                                i4--;
                            }
                        }
                        ArrayList<Message> msgs = new ArrayList<>();
                        msgs.add(m3);
                        ArrayList<Integer> fuids = new ArrayList<>();
                        if (insertAt == -1) {
                            ChatFragment.this.items.addAll(ChatFragment.this.buildItems(msgs, fuids, true, false));
                        } else {
                            ChatFragment.this.items.addAll(insertAt, ChatFragment.this.buildItems(msgs, fuids, true, false));
                            ChatFragment.this.removeRepeatingDates();
                        }
                        ChatFragment.this.updateList();
                        if (ChatFragment.this.isActive) {
                            ChatFragment.this.markAsRead();
                        }
                        ChatFragment.this.loadFwdUsers(fuids);
                        if (ChatFragment.this.list.getLastVisiblePosition() >= (ChatFragment.this.list.getCount() - 1) - ChatFragment.this.list.getFooterViewsCount() && ChatFragment.this.hasSeparator) {
                            ChatFragment.this.removeSeparator();
                            return;
                        }
                        return;
                    }
                    return;
                }
                if (LongPollService.ACTION_TYPING.equals(intent.getAction())) {
                    int uid = intent.getIntExtra(GiftCategoryFragment.Extra.User, 0);
                    if (uid == ChatFragment.this.peer) {
                        if (ChatFragment.this.peer < 2000000000) {
                            ChatFragment.this.updateTyping();
                            ChatFragment.this.showTyping(!intent.getBooleanExtra("stop", false));
                            return;
                        }
                        int uid2 = intent.getIntExtra("user", 0);
                        if (!intent.getBooleanExtra("stop", false)) {
                            if (!ChatFragment.this.typingUsers.contains(Integer.valueOf(uid2))) {
                                ChatFragment.this.typingUsers.add(Integer.valueOf(uid2));
                            }
                        } else {
                            ChatFragment.this.typingUsers.remove(Integer.valueOf(uid2));
                        }
                        if (!ChatFragment.this.chatUsers.containsKey(Integer.valueOf(uid2)) && ChatFragment.this.chatUsers.size() > 0) {
                            ChatFragment.this.updateChatUsers(true);
                        }
                        ChatFragment.this.updateTyping();
                        return;
                    }
                    return;
                }
                if (LongPollService.ACTION_USER_PRESENCE.equals(intent.getAction())) {
                    int uid3 = intent.getIntExtra(GiftCategoryFragment.Extra.User, 0);
                    int online = intent.getIntExtra("online", 0);
                    if (uid3 == ChatFragment.this.peer) {
                        ChatFragment.this.updateOnline(online);
                        return;
                    }
                    return;
                }
                if (Messages.ACTION_MESSAGE_ID_CHANGED.equals(intent.getAction())) {
                    int mid3 = intent.getIntExtra("oldID", 0);
                    int nid = intent.getIntExtra("newID", 0);
                    Iterator it3 = ChatFragment.this.messages.iterator();
                    while (true) {
                        if (!it3.hasNext()) {
                            break;
                        }
                        Message m4 = (Message) it3.next();
                        if (m4.id == mid3) {
                            Log.i("vk", "set msg id " + mid3 + " -> " + nid);
                            m4.id = nid;
                            m4.time = TimeUtils.getCurrentTime();
                            ChatFragment.this.updateList();
                            break;
                        }
                    }
                    ArrayList<ListItem> msgItems = new ArrayList<>();
                    for (ListItem item4 : ChatFragment.this.items) {
                        if (item4.msgId == mid3) {
                            item4.msgId = nid;
                            msgItems.add(item4);
                        }
                    }
                    ChatFragment.this.items.removeAll(msgItems);
                    ChatFragment.this.items.addAll(msgItems);
                    ChatFragment.this.updateList();
                    if (ChatFragment.this.peer == Global.uid) {
                        ChatFragment.this.showTyping(false);
                    }
                    ChatFragment.this.markAsRead();
                    return;
                }
                if (Upload.ACTION_UPLOAD_DONE.equals(intent.getAction())) {
                    int id = intent.getIntExtra("id", 0);
                    Message msg3 = null;
                    for (Message m5 : ChatFragment.this.messages) {
                        int i5 = 0;
                        Iterator<Attachment> it4 = m5.attachments.iterator();
                        while (true) {
                            if (!it4.hasNext()) {
                                break;
                            }
                            Attachment a = it4.next();
                            if ((a instanceof PendingPhotoAttachment) && ((PendingPhotoAttachment) a).id == id) {
                                m5.attachments.set(i5, (PhotoAttachment) intent.getParcelableExtra("result"));
                                int sz = Math.min(ChatFragment.this.contentView.getWidth(), Global.scale(350.0f));
                                ZhukovLayout.processThumbs(sz - Global.scale(100.0f), sz, m5.attachments);
                                msg3 = m5;
                                break;
                            }
                            if ((a instanceof PendingDocumentAttachment) && ((PendingDocumentAttachment) a).did == id) {
                                m5.attachments.set(i5, (DocumentAttachment) intent.getParcelableExtra("result"));
                                int sz2 = Math.min(ChatFragment.this.contentView.getWidth(), Global.scale(350.0f));
                                ZhukovLayout.processThumbs(sz2 - Global.scale(100.0f), sz2, m5.attachments);
                                msg3 = m5;
                                break;
                            }
                            if ((a instanceof PendingVideoAttachment) && ((PendingVideoAttachment) a).vid == id) {
                                m5.attachments.set(i5, new VideoAttachment((VideoFile) intent.getParcelableExtra("result")));
                                int sz3 = Math.min(ChatFragment.this.contentView.getWidth(), Global.scale(350.0f));
                                ZhukovLayout.processThumbs(sz3 - Global.scale(100.0f), sz3, m5.attachments);
                                msg3 = m5;
                                break;
                            }
                            i5++;
                        }
                        if (msg3 != null) {
                            break;
                        }
                    }
                    if (msg3 != null) {
                        for (ListItem item5 : ChatFragment.this.items) {
                            int i6 = 0;
                            Iterator<Attachment> it5 = item5.attachments.iterator();
                            while (true) {
                                if (it5.hasNext()) {
                                    Attachment a2 = it5.next();
                                    if ((a2 instanceof PendingPhotoAttachment) && ((PendingPhotoAttachment) a2).id == id) {
                                        item5.attachments.set(i6, (PhotoAttachment) intent.getParcelableExtra("attachment"));
                                        int sz4 = Math.min(ChatFragment.this.contentView.getWidth(), Global.scale(350.0f));
                                        ZhukovLayout.processThumbs(sz4 - Global.scale(100.0f), sz4, item5.attachments);
                                        break;
                                    } else if ((a2 instanceof PendingDocumentAttachment) && ((PendingDocumentAttachment) a2).did == id) {
                                        item5.attachments.set(i6, (DocumentAttachment) intent.getParcelableExtra("attachment"));
                                        int sz5 = Math.min(ChatFragment.this.contentView.getWidth(), Global.scale(350.0f));
                                        ZhukovLayout.processThumbs(sz5 - Global.scale(100.0f), sz5, item5.attachments);
                                        break;
                                    } else {
                                        if ((a2 instanceof PendingVideoAttachment) && ((PendingVideoAttachment) a2).vid == id) {
                                            item5.attachments.set(i6, (DocumentAttachment) intent.getParcelableExtra("attachment"));
                                            int sz6 = Math.min(ChatFragment.this.contentView.getWidth(), Global.scale(350.0f));
                                            ZhukovLayout.processThumbs(sz6 - Global.scale(100.0f), sz6, item5.attachments);
                                            break;
                                        }
                                        i6++;
                                    }
                                }
                            }
                        }
                        ChatFragment.this.updateList();
                        return;
                    }
                    return;
                }
                if (Messages.ACTION_SEND_FAILED.equals(intent.getAction())) {
                    int id2 = intent.getIntExtra("id", 0);
                    Iterator it6 = ChatFragment.this.messages.iterator();
                    while (true) {
                        if (!it6.hasNext()) {
                            break;
                        }
                        Message m6 = (Message) it6.next();
                        if (m6.id == id2) {
                            m6.sendFailed = true;
                            break;
                        }
                    }
                    int i7 = 0;
                    for (ListItem item6 : ChatFragment.this.items) {
                        if (item6.msgId == id2 && (item6.type == 1 || item6.type == 4)) {
                            if (!intent.getBooleanExtra("privacy", false)) {
                                Toast.makeText(ChatFragment.this.getActivity(), R.string.msg_error, 0).show();
                            } else {
                                new VKAlertDialog.Builder(ChatFragment.this.getActivity()).setTitle(R.string.msg_not_sent_title).setMessage(R.string.msg_not_sent).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
                            }
                            item6.isFailed = true;
                            i = i7 + ChatFragment.this.list.getHeaderViewsCount();
                            if (ChatFragment.this.list.getFirstVisiblePosition() > i && ChatFragment.this.list.getLastVisiblePosition() >= i) {
                                View v = ChatFragment.this.list.getChildAt(i - ChatFragment.this.list.getFirstVisiblePosition());
                                if (v.findViewById(R.id.msg_failed) != null) {
                                    v.findViewById(R.id.msg_time).setVisibility(8);
                                    v.findViewById(R.id.msg_progress).setVisibility(8);
                                    v.findViewById(R.id.msg_failed).setVisibility(0);
                                    if (Build.VERSION.SDK_INT < 11) {
                                        ScaleAnimation sa = new ScaleAnimation(0.01f, 1.0f, 0.01f, 1.0f, 1, 0.5f, 1, 0.5f);
                                        sa.setInterpolator(new OvershootInterpolator());
                                        sa.setDuration(300L);
                                        v.findViewById(R.id.msg_failed).startAnimation(sa);
                                        return;
                                    }
                                    Animator animx = ObjectAnimator.ofFloat(v.findViewById(R.id.msg_failed), "scaleX", 0.01f, 1.0f).setDuration(300L);
                                    Animator animy = ObjectAnimator.ofFloat(v.findViewById(R.id.msg_failed), "scaleY", 0.01f, 1.0f).setDuration(300L);
                                    AnimatorSet set = new AnimatorSet();
                                    set.playTogether(animx, animy);
                                    set.setInterpolator(new OvershootInterpolator());
                                    set.start();
                                    return;
                                }
                                return;
                            }
                            return;
                        }
                        i7++;
                    }
                    i = i7 + ChatFragment.this.list.getHeaderViewsCount();
                    if (ChatFragment.this.list.getFirstVisiblePosition() > i) {
                        return;
                    } else {
                        return;
                    }
                }
                if (LongPollService.ACTION_REFRESH_DIALOGS_LIST.equals(intent.getAction())) {
                    if (ChatFragment.this.peer > 2000000000) {
                        ChatFragment.this.updateChatUsers(false);
                    }
                    if (!intent.hasExtra("no_refresh_chat")) {
                        if (intent.hasExtra("reload_chats")) {
                            ArrayList<Integer> cids = intent.getIntegerArrayListExtra("reload_chats");
                            boolean found = false;
                            Iterator<Integer> it7 = cids.iterator();
                            while (true) {
                                if (!it7.hasNext()) {
                                    break;
                                }
                                int cid = it7.next().intValue();
                                if (cid == ChatFragment.this.peer) {
                                    found = true;
                                    break;
                                }
                            }
                            if (!found) {
                                ArrayList<Integer> markedAsRead = intent.getIntegerArrayListExtra("marked_as_read");
                                ArrayList<Integer> markedAsUnread = intent.getIntegerArrayListExtra("marked_as_unread");
                                ArrayList<Integer> deleted = intent.getIntegerArrayListExtra("deleted");
                                Iterator<Message> itr = ChatFragment.this.messages.iterator();
                                while (itr.hasNext()) {
                                    Message m7 = itr.next();
                                    if (deleted.contains(Integer.valueOf(m7.id))) {
                                        itr.remove();
                                    } else {
                                        if (markedAsRead.contains(Integer.valueOf(m7.id))) {
                                            m7.readState = true;
                                        }
                                        if (markedAsUnread.contains(Integer.valueOf(m7.id))) {
                                            m7.readState = false;
                                        }
                                    }
                                }
                                ChatFragment.this.rebuildItems();
                                ChatFragment.this.updateList();
                                return;
                            }
                        }
                        ChatFragment.this.messages.clear();
                        ChatFragment.this.items.clear();
                        ChatFragment.this.preloadedMessages.clear();
                        ChatFragment.this.preloadedMessagesDown.clear();
                        ChatFragment.this.jumpedToEnd = false;
                        ChatFragment.this.updateList();
                        ChatFragment.this.progress.setVisibility(0);
                        ChatFragment.this.listWrap.setVisibility(8);
                        ChatFragment.this.loadData(true);
                    }
                }
            }
        }
    };
    private HashMap<Integer, UserProfile> chatUsers = new HashMap<>();
    private View.OnClickListener chatUserClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ChatFragment.2
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            int mid = ((Integer) v.getTag()).intValue();
            for (Message msg : ChatFragment.this.messages) {
                if (msg.id == mid) {
                    Bundle args = new Bundle();
                    args.putInt("id", msg.sender);
                    Navigate.to("ProfileFragment", args, ChatFragment.this.getActivity());
                }
            }
        }
    };
    private View.OnLongClickListener chatUserLongClickListener = new View.OnLongClickListener() { // from class: com.vkontakte.android.fragments.ChatFragment.3
        @Override // android.view.View.OnLongClickListener
        public boolean onLongClick(View v) {
            int mid = ((Integer) v.getTag()).intValue();
            for (Message msg : ChatFragment.this.messages) {
                if (msg.id == mid) {
                    int uid = msg.sender;
                    if (ChatFragment.this.chatUsers.containsKey(Integer.valueOf(uid))) {
                        String name = ((UserProfile) ChatFragment.this.chatUsers.get(Integer.valueOf(uid))).fullName;
                        Toast t = Toast.makeText(ChatFragment.this.getActivity(), name, 0);
                        int[] loc = {0, 0};
                        v.getLocationInWindow(loc);
                        Rect rect = new Rect();
                        ChatFragment.this.getActivity().getWindow().getDecorView().getWindowVisibleDisplayFrame(rect);
                        t.setGravity(51, loc[0] - rect.left, (loc[1] + v.getHeight()) - rect.top);
                        t.show();
                    }
                }
            }
            return true;
        }
    };
    private boolean keyboardVisible = false;
    private ArrayList<Message> selectedMessages = new ArrayList<>();
    private ActionMode.Callback actionModeCallback = new ActionMode.Callback() { // from class: com.vkontakte.android.fragments.ChatFragment.4
        @Override // android.view.ActionMode.Callback
        public boolean onCreateActionMode(ActionMode mode, Menu menu) {
            mode.getMenuInflater().inflate(R.menu.chat_action_mode, menu);
            return true;
        }

        @Override // android.view.ActionMode.Callback
        public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
            return true;
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.view.ActionMode.Callback
        public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
            switch (item.getItemId()) {
                case R.id.delete /* 2131231267 */:
                    ArrayList<Message> msgs = new ArrayList<>();
                    msgs.addAll(ChatFragment.this.selectedMessages);
                    ChatFragment.this.confirmAndDelete(msgs);
                    mode.finish();
                    return false;
                case R.id.reply /* 2131231398 */:
                    ChatFragment.this.writeBar.addFwdMessages(ChatFragment.this.selectedMessages);
                    mode.finish();
                    return false;
                case R.id.forward /* 2131231399 */:
                    ArrayList<Message> msgs2 = new ArrayList<>();
                    msgs2.addAll(ChatFragment.this.selectedMessages);
                    ChatFragment.this.forward(msgs2);
                    mode.finish();
                    return false;
                case R.id.copy /* 2131231400 */:
                    ClipboardManager cm = (ClipboardManager) ChatFragment.this.getActivity().getSystemService("clipboard");
                    cm.setText(((Message) ChatFragment.this.selectedMessages.get(0)).text);
                    Toast.makeText(ChatFragment.this.getActivity(), R.string.text_copied, 0).show();
                    mode.finish();
                    return false;
                default:
                    return false;
            }
        }

        @Override // android.view.ActionMode.Callback
        public void onDestroyActionMode(ActionMode mode) {
            ChatFragment.this.actionMode = null;
            ChatFragment.this.selectedMessages.clear();
            ChatFragment.this.adapter.notifyDataSetChanged();
        }
    };
    private ArrayList<Message> messagesToForward = new ArrayList<>();
    private View.OnClickListener fwdProfileClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ChatFragment.5
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            Bundle args = new Bundle();
            args.putInt("id", ((Integer) v.getTag()).intValue());
            Navigate.to("ProfileFragment", args, ChatFragment.this.getActivity());
        }
    };
    private boolean dataLoading = false;
    private boolean moreAvailable = true;
    private boolean preloading = false;
    private boolean preloadOnReady = false;
    private boolean dataLoadingDown = false;
    private boolean moreAvailableDown = true;
    private boolean preloadingDown = false;
    private boolean preloadOnReadyDown = false;
    private int offsetFromBottom = 0;
    private boolean hasSeparator = false;
    private boolean jumpedToEnd = false;
    private boolean relayoutThumbsRequested = false;

    static /* synthetic */ int access$808(ChatFragment x0) {
        int i = x0.offsetFromBottom;
        x0.offsetFromBottom = i + 1;
        return i;
    }

    @Override // android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        this.keyboardDetector = new SoftInputStateDetector(act) { // from class: com.vkontakte.android.fragments.ChatFragment.6
            @Override // com.vkontakte.android.ui.SoftInputStateDetector
            public void onKeyboardStateChanged(boolean open, int height) {
                ChatFragment.this.emojiPopup.onKeyboardStateChanged(open, height);
            }
        };
        setTitle(getArguments().getCharSequence("title"));
        this.peer = getArguments().getInt("id", 0);
        this.contentView = new LinearLayout(act) { // from class: com.vkontakte.android.fragments.ChatFragment.7
            @Override // android.view.View
            public void onSizeChanged(int w, int h, int oldw, int oldh) {
                super.onSizeChanged(w, h, oldw, oldh);
                ChatFragment.this.keyboardDetector.onContentViewResize(w, h, oldw, oldh);
            }
        };
        this.emojiPopup = new EmojiPopup(getActivity(), this.contentView, R.drawable.ic_msg_panel_smiles, true);
        this.emojiPopup.setStickerClickListener(new EmojiPopup.StickerClickListener() { // from class: com.vkontakte.android.fragments.ChatFragment.8
            @Override // com.vkontakte.android.EmojiPopup.StickerClickListener
            public void onStickerSelected(StickerAttachment sticker) {
                ChatFragment.this.sendSticker(sticker);
            }
        });
        this.contentView.setOrientation(1);
        FrameLayout wrap = new FrameLayout(act);
        this.contentView.addView(wrap, new LinearLayout.LayoutParams(-1, -1, 1.0f));
        this.writeBar = new WriteBar(act);
        this.writeBar.isChat = true;
        this.writeBar.giftAllowed = this.peer < 2000000000 && this.peer > 0;
        if (this.writeBar.giftAllowed) {
            this.writeBar.giftUser = Friends.get(this.peer);
            if (this.writeBar.giftUser == null) {
                this.writeBar.giftUser = new UserProfile();
                this.writeBar.giftUser.uid = this.peer;
                this.writeBar.giftUser.fullName = getArguments().getCharSequence("title").toString();
                String[] arr = this.writeBar.giftUser.fullName.split(" ");
                this.writeBar.giftUser.firstName = arr[0];
                this.writeBar.giftUser.lastName = arr.length > 1 ? arr[1] : "";
                this.writeBar.giftUser.photo = getArguments().getCharSequence("photo").toString();
            }
        }
        this.writeBar.setFragment(this);
        ((ImageView) this.writeBar.findViewById(R.id.writebar_attach)).setImageResource(R.drawable.ic_msg_panel_smiles);
        if (!getArguments().containsKey("from_search")) {
            this.contentView.addView(this.writeBar, new LinearLayout.LayoutParams(-1, -2));
        }
        wrap.setBackgroundColor(-1643536);
        this.loadMoreView = View.inflate(act, R.layout.messages_load_more, null);
        this.loadMoreViewBtm = View.inflate(act, R.layout.messages_load_more, null);
        this.typingView = new LinearLayout(act);
        this.typingView.setPadding(Global.scale(5.0f), Global.scale(5.0f), Global.scale(5.0f), Global.scale(5.0f));
        this.typingView.setGravity(16);
        ImageView tiv1 = new ImageView(act);
        tiv1.setImageResource(R.drawable.ic_typing);
        tiv1.setScaleType(ImageView.ScaleType.MATRIX);
        tiv1.setLayoutParams(new LinearLayout.LayoutParams(Global.scale(12.0f), -2));
        this.typingView.addView(tiv1);
        ImageView tiv2 = new ImageView(act);
        tiv2.setImageResource(R.drawable.ic_typing);
        tiv2.setScaleType(ImageView.ScaleType.MATRIX);
        Matrix matrix = new Matrix();
        matrix.setTranslate(Global.scale(-12.0f), 0.0f);
        tiv2.setImageMatrix(matrix);
        tiv2.setLayoutParams(new LinearLayout.LayoutParams(Global.scale(20.0f), -2));
        tiv2.setBackgroundColor(-1643278);
        this.typingView.addView(tiv2);
        TextView ttv = new TextView(act);
        ttv.setTextColor(-7956823);
        ttv.setTextSize(1, 14.0f);
        ttv.setShadowLayer(1.0E-7f, 0.0f, 1.0f, -985865);
        if (this.peer < 2000000000) {
            ttv.setText(getResources().getString(R.string.chat_typing, getArguments().getCharSequence("title").toString().split(" ")[0]));
        }
        ttv.setPadding(Global.scale(5.0f), 0, Global.scale(5.0f), 0);
        ttv.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        this.typingView.addView(ttv);
        this.typingView.setVisibility(8);
        this.list = new FixedScrollListView(act);
        if (Build.VERSION.SDK_INT < 11) {
            this.list.setBackgroundColor(-1643536);
        }
        this.list.setCacheColorHint(-1643536);
        if (!getArguments().containsKey("from_search")) {
            this.list.setStackFromBottom(true);
            this.list.addHeaderView(this.loadMoreView, null, false);
            this.list.addFooterView(this.loadMoreViewBtm, null, false);
            this.list.addFooterView(this.typingView, null, false);
        } else {
            this.openChatBtn = View.inflate(getActivity(), R.layout.ab_done_right, null);
            ((TextView) this.openChatBtn.findViewById(R.id.ab_done_text)).setText(R.string.open_chat);
            ((TextView) this.openChatBtn.findViewById(R.id.ab_done_text)).setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_ab_open_chat, 0, 0, 0);
            this.openChatBtn.findViewById(R.id.view1).setVisibility(4);
            this.openChatBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ChatFragment.9
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    Message m = (Message) ChatFragment.this.getArguments().getParcelable("from_search");
                    Bundle args = (Bundle) ChatFragment.this.getArguments().clone();
                    args.remove("from_search");
                    args.putInt(LongPollService.EXTRA_MSG_ID, m.id);
                    Navigate.to("ChatFragment", args, ChatFragment.this.getActivity());
                }
            });
        }
        ListView listView = this.list;
        MessagesAdapter messagesAdapter = new MessagesAdapter();
        this.adapter = messagesAdapter;
        listView.setAdapter((ListAdapter) messagesAdapter);
        this.list.setDividerHeight(0);
        this.list.setTranscriptMode(1);
        this.list.setSelector(new ColorDrawable(0));
        this.list.setOnItemClickListener(this);
        this.list.setOnItemLongClickListener(this);
        this.emptyView = new TextView(act);
        this.emptyView.setText(R.string.no_messages);
        this.emptyView.setTextSize(18.0f);
        this.emptyView.setTextColor(ExploreByTouchHelper.INVALID_ID);
        this.emptyView.setGravity(17);
        this.list.setEmptyView(this.emptyView);
        this.listWrap = new FrameLayout(act);
        this.listWrap.addView(this.list);
        this.listWrap.addView(this.emptyView);
        this.listWrap.setVisibility(8);
        wrap.addView(this.listWrap);
        this.progress = new ProgressBar(act);
        wrap.addView(this.progress, new FrameLayout.LayoutParams(Global.scale(50.0f), Global.scale(50.0f), 17));
        this.errorView = (ErrorView) View.inflate(getActivity(), R.layout.error, null);
        this.errorView.setVisibility(8);
        wrap.addView(this.errorView);
        if (!getArguments().containsKey("from_search")) {
            View shadow = new View(act);
            shadow.setLayoutParams(new FrameLayout.LayoutParams(-1, Global.scale(4.0f), 80));
            shadow.setBackgroundResource(R.drawable.bottom_shadow);
            wrap.addView(shadow);
            this.jumpToEndBtn = View.inflate(getActivity(), R.layout.messages_jump_btn, null);
            wrap.addView(this.jumpToEndBtn, new FrameLayout.LayoutParams(-1, -2, 80));
            this.jumpToEndBtn.setVisibility(8);
            this.jumpToEndBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ChatFragment.10
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    ChatFragment.this.jumpToEnd();
                }
            });
        }
        this.imgLoader = new ListImageLoaderWrapper(new MessagesImagesAdapter(), this.list, (ListImageLoaderWrapper.Listener) null);
        this.loadMoreView.findViewById(R.id.load_more_btn).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ChatFragment.11
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ChatFragment.this.loadMoreView.findViewById(R.id.load_more_progress).setVisibility(0);
                ChatFragment.this.loadMoreView.findViewById(R.id.load_more_btn).setVisibility(4);
                ChatFragment.this.loadData(true);
            }
        });
        if (!getArguments().containsKey("from_search")) {
            this.imgLoader.setOnScrollListener(new AbsListView.OnScrollListener() { // from class: com.vkontakte.android.fragments.ChatFragment.12
                @Override // android.widget.AbsListView.OnScrollListener
                public void onScrollStateChanged(AbsListView view, int scrollState) {
                }

                @Override // android.widget.AbsListView.OnScrollListener
                public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                    if (firstVisibleItem == 0 && !ChatFragment.this.dataLoading && ChatFragment.this.messages.size() > 0 && ((!ChatFragment.this.dataLoading || ChatFragment.this.preloading) && ChatFragment.this.moreAvailable)) {
                        if (ChatFragment.this.preloading) {
                            ChatFragment.this.preloading = false;
                            ChatFragment.this.preloadOnReady = true;
                        } else if (ChatFragment.this.preloadedMessages.size() > 0) {
                            ChatFragment.this.prependMessages(ChatFragment.this.preloadedMessages);
                            ChatFragment.this.preloadedMessages.clear();
                            ChatFragment.this.preloading = true;
                            ChatFragment.this.loadData(true);
                        } else {
                            ChatFragment.this.loadData(true);
                        }
                        ChatFragment.this.loadMoreView.findViewById(R.id.load_more_progress).setVisibility(0);
                        ChatFragment.this.loadMoreView.findViewById(R.id.load_more_btn).setVisibility(4);
                    }
                    if (firstVisibleItem + visibleItemCount >= totalItemCount - 1 && !ChatFragment.this.dataLoadingDown && ChatFragment.this.messages.size() > 0) {
                        if (!ChatFragment.this.dataLoadingDown || ChatFragment.this.preloadingDown) {
                            if (ChatFragment.this.moreAvailableDown || ChatFragment.this.preloadedMessagesDown.size() > 0) {
                                if (ChatFragment.this.preloadingDown) {
                                    ChatFragment.this.preloadingDown = false;
                                    ChatFragment.this.preloadOnReadyDown = true;
                                    return;
                                }
                                if (ChatFragment.this.preloadedMessagesDown.size() > 0) {
                                    ChatFragment.this.appendMessages(ChatFragment.this.preloadedMessagesDown);
                                    ChatFragment.this.preloadedMessagesDown.clear();
                                    ChatFragment.this.preloadingDown = true;
                                    ChatFragment.this.loadData(false);
                                    ChatFragment.this.loadMoreViewBtm.findViewById(R.id.load_more_progress).setVisibility(0);
                                    ChatFragment.this.loadMoreViewBtm.findViewById(R.id.load_more_btn).setVisibility(4);
                                    return;
                                }
                                if (ChatFragment.this.moreAvailableDown) {
                                    ChatFragment.this.loadData(false);
                                    ChatFragment.this.loadMoreViewBtm.findViewById(R.id.load_more_progress).setVisibility(0);
                                    ChatFragment.this.loadMoreViewBtm.findViewById(R.id.load_more_btn).setVisibility(4);
                                } else {
                                    ChatFragment.this.loadMoreViewBtm.findViewById(R.id.load_more_progress).setVisibility(8);
                                    ChatFragment.this.loadMoreViewBtm.findViewById(R.id.load_more_btn).setVisibility(8);
                                }
                            }
                        }
                    }
                }
            });
        }
        this.writeBar.findViewById(R.id.writebar_send).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ChatFragment.13
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ChatFragment.this.sendMessage();
            }
        });
        this.writeBar.findViewById(R.id.writebar_attach).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ChatFragment.14
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                boolean shown = ChatFragment.this.emojiPopup != null && ChatFragment.this.emojiPopup.isShowing();
                ChatFragment.this.emojiPopup.showEmojiPopup(shown ? false : true);
            }
        });
        setHasOptionsMenu(true);
        this.writeBar.findViewById(R.id.writebar_edit).setOnKeyListener(new View.OnKeyListener() { // from class: com.vkontakte.android.fragments.ChatFragment.15
            @Override // android.view.View.OnKeyListener
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode != 4 || ChatFragment.this.keyboardVisible || ChatFragment.this.emojiPopup == null || !ChatFragment.this.emojiPopup.isShowing()) {
                    return false;
                }
                if (event.getAction() != 1) {
                    return true;
                }
                ChatFragment.this.emojiPopup.showEmojiPopup(false);
                return true;
            }
        });
        ((EditText) this.writeBar.findViewById(R.id.writebar_edit)).addTextChangedListener(new TextWatcher() { // from class: com.vkontakte.android.fragments.ChatFragment.16
            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                ImageSpan[] spans = (ImageSpan[]) s.getSpans(0, s.length(), ImageSpan.class);
                for (ImageSpan sp : spans) {
                    s.removeSpan(sp);
                }
                Global.replaceEmoji(s);
            }

            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s != null && s.length() > 0) {
                    ChatFragment.this.sendTypingIfNeeded();
                }
            }
        });
        ((EditText) this.writeBar.findViewById(R.id.writebar_edit)).setOnKeyListener(new View.OnKeyListener() { // from class: com.vkontakte.android.fragments.ChatFragment.17
            @Override // android.view.View.OnKeyListener
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (event == null || event.getAction() != 0 || event.getKeyCode() != 66) {
                    return false;
                }
                boolean sendByEnter = PreferenceManager.getDefaultSharedPreferences(ChatFragment.this.getActivity()).getBoolean("sendByEnter", false);
                if (!(sendByEnter && event.getMetaState() == 0) && (sendByEnter || (event.getMetaState() & 4096) <= 0)) {
                    return false;
                }
                ChatFragment.this.sendMessage();
                return true;
            }
        });
        if (getArguments().containsKey("fwd")) {
            ArrayList<Message> fwd = getArguments().getParcelableArrayList("fwd");
            this.writeBar.addFwdMessages(fwd);
        }
        if (getArguments().containsKey("post")) {
            NewsEntry p = (NewsEntry) getArguments().getParcelable("post");
            Attachment att = null;
            if (p.type == 0) {
                att = new PostAttachment(p);
            } else if (p.attachments.size() > 0) {
                Attachment att2 = p.attachments.get(0);
                att = att2;
            }
            if (att != null) {
                this.writeBar.addAttachment(att);
            }
        }
        if (getArguments().containsKey("photos")) {
            ArrayList<String> photos = getArguments().getStringArrayList("photos");
            for (String photo : photos) {
                this.writeBar.addAttachment(new PendingPhotoAttachment(photo));
            }
        }
        if (getArguments().containsKey("text")) {
            this.writeBar.setText(getArguments().getString("text"));
        }
        if (getArguments().containsKey("attachments")) {
            Parcelable[] atts = getArguments().getParcelableArray("attachments");
            for (Parcelable att3 : atts) {
                this.writeBar.addAttachment((Attachment) att3);
            }
        }
        this.errorView.setOnRetryListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ChatFragment.18
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ChatFragment.this.errorView.setVisibility(8);
                ChatFragment.this.progress.setVisibility(0);
                ChatFragment.this.loadData(true);
            }
        });
        if (getArguments().containsKey("from_search")) {
            Message m = (Message) getArguments().getParcelable("from_search");
            this.messages.add(m);
            ArrayList<Integer> fuids = new ArrayList<>();
            ArrayList<Message> mm = new ArrayList<>();
            mm.add(m);
            this.items.addAll(0, buildItems(mm, fuids, true, false));
            removeRepeatingDates();
            updateList();
            loadFwdUsers(fuids);
            this.listWrap.setVisibility(0);
            this.progress.setVisibility(8);
            setTitle(R.string.message);
            if (this.peer > 2000000000) {
                updateChatUsers(false);
            }
        } else {
            loadData(true);
            if (this.peer < 2000000000 && this.peer > 0) {
                updateOnline(Friends.getOnlineStatus(this.peer));
            }
            if (this.peer > 2000000000) {
                updateChatUsers(false);
            }
        }
        if (Global.longPoll != null) {
            List<Integer> typings = Global.longPoll.getTypings(this.peer);
            if (typings.size() > 0) {
                if (this.peer < 2000000000) {
                    showTyping(true);
                } else {
                    this.typingUsers.addAll(typings);
                    updateTyping();
                }
            }
        }
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle b) {
        super.onCreate(b);
        if (!getArguments().containsKey("from_search")) {
            IntentFilter filter = new IntentFilter();
            filter.addAction(LongPollService.ACTION_MESSAGE_DELETED);
            filter.addAction(LongPollService.ACTION_MESSAGE_RSTATE_CHANGED);
            filter.addAction(LongPollService.ACTION_NEW_MESSAGE);
            filter.addAction(LongPollService.ACTION_TYPING);
            filter.addAction(LongPollService.ACTION_USER_PRESENCE);
            filter.addAction(LongPollService.ACTION_CHAT_CHANGED);
            filter.addAction(LongPollService.ACTION_REFRESH_DIALOGS_LIST);
            filter.addAction(Messages.ACTION_MESSAGE_ID_CHANGED);
            filter.addAction(Messages.ACTION_SEND_FAILED);
            filter.addAction(Upload.ACTION_UPLOAD_DONE);
            VKApplication.context.registerReceiver(this.receiver, filter, "com.vkontakte.android.permission.ACCESS_DATA", null);
        }
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        if (!getArguments().containsKey("from_search")) {
            try {
                VKApplication.context.unregisterReceiver(this.receiver);
            } catch (Exception e) {
            }
        }
    }

    @Override // android.app.Fragment
    public void onPause() {
        super.onPause();
        this.isActive = false;
        activeInstance = null;
        saveDraft();
        this.imgLoader.deactivate();
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
        this.isActive = true;
        activeInstance = this;
        markAsRead();
        restoreDraft();
        this.emojiPopup.loadRecents();
        this.imgLoader.activate();
    }

    @Override // android.app.Fragment, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration cfg) {
        super.onConfigurationChanged(cfg);
        if (this.emojiPopup != null && this.emojiPopup.isShowing()) {
            this.emojiPopup.showEmojiPopup(false);
            this.emojiPopup.onKeyboardStateChanged(false, -1);
        }
    }

    public void hideEmojiPopup() {
        this.emojiPopup.hide();
    }

    private void saveDraft() {
        ArrayList<Attachment> atts = this.writeBar.getAttachments();
        SharedPreferences prefs = getActivity().getSharedPreferences("drafts", 0);
        if (atts.size() == 0 && this.writeBar.getText().length() == 0) {
            prefs.edit().remove("text" + this.peer).remove("attach" + this.peer).commit();
            return;
        }
        String satts = null;
        if (atts.size() > 0) {
            try {
                ByteArrayOutputStream buf = new ByteArrayOutputStream();
                DataOutputStream os = new DataOutputStream(buf);
                os.writeInt(atts.size());
                for (Attachment att : atts) {
                    att.serialize(os);
                }
                satts = Base64.encodeToString(buf.toByteArray(), 0);
            } catch (Exception e) {
            }
        }
        SharedPreferences.Editor ed = prefs.edit().putString("text" + this.peer, this.writeBar.getText());
        if (satts != null) {
            ed.putString("attach" + this.peer, satts);
        }
        ed.commit();
    }

    private void restoreDraft() {
        ArrayList<Attachment> atts = this.writeBar.getAttachments();
        if (atts.size() <= 0 && this.writeBar.getText().length() <= 0) {
            SharedPreferences prefs = getActivity().getSharedPreferences("drafts", 0);
            if (prefs.contains("text" + this.peer)) {
                this.writeBar.setText(prefs.getString("text" + this.peer, ""));
                if (prefs.contains("attach" + this.peer)) {
                    try {
                        DataInputStream is = new DataInputStream(new ByteArrayInputStream(Base64.decode(prefs.getString("attach" + this.peer, ""), 0)));
                        int count = is.readInt();
                        for (int i = 0; i < count; i++) {
                            this.writeBar.addAttachment(Attachment.deserialize(is, is.readInt()));
                        }
                    } catch (Exception e) {
                    }
                }
                prefs.edit().remove("text" + this.peer).commit();
                prefs.edit().remove("attach" + this.peer).commit();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateOnline(int online) {
        getActivity().getActionBar().setSubtitle(getOnlineString(online));
        if (online == 0) {
            new MessagesGetLastActivity(this.peer).setCallback(new SimpleCallback<MessagesGetLastActivity.Result>() { // from class: com.vkontakte.android.fragments.ChatFragment.19
                @Override // com.vkontakte.android.api.Callback
                public void success(MessagesGetLastActivity.Result res) {
                    if (res.time <= 0 || res.online != 0 || ChatFragment.this.getActivity() == null) {
                        ChatFragment.this.getActivity().getActionBar().setSubtitle(ChatFragment.this.getOnlineString(res.online));
                        return;
                    }
                    CharSequence lastSeen = ChatFragment.this.getString(res.f ? R.string.last_seen_profile_f : R.string.last_seen_profile_m, new Object[]{TimeUtils.langDate(res.time)});
                    if (res.mobile) {
                        SpannableStringBuilder bldr = new SpannableStringBuilder(lastSeen);
                        Spannable sp = Spannable.Factory.getInstance().newSpannable("F");
                        Drawable d = ChatFragment.this.getResources().getDrawable(R.drawable.ic_left_online_mobile);
                        d.setBounds(0, 0, d.getIntrinsicWidth(), d.getIntrinsicHeight());
                        sp.setSpan(new ImageSpan(d, 1), 0, 1, 0);
                        bldr.append(" ");
                        bldr.append((CharSequence) sp);
                        lastSeen = bldr;
                    }
                    ChatFragment.this.getActivity().getActionBar().setSubtitle(lastSeen);
                }
            }).exec(getActivity());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public CharSequence getOnlineString(int online) {
        String base = getString(online > 0 ? R.string.online : R.string.offline);
        if (online == 0 || online == 1) {
            return base;
        }
        SpannableStringBuilder bldr = new SpannableStringBuilder(base);
        Spannable sp = Spannable.Factory.getInstance().newSpannable("F");
        Drawable d = getResources().getDrawable(R.drawable.ic_left_online_mobile);
        d.setBounds(0, 0, d.getIntrinsicWidth(), d.getIntrinsicHeight());
        sp.setSpan(new ImageSpan(d, 1), 0, 1, 0);
        bldr.append(" ");
        bldr.append((CharSequence) sp);
        return bldr;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateChatUsers(boolean forceReload) {
        if (forceReload) {
            Cache.setNeedUpdateChat(this.peer - 2000000000);
        }
        Messages.getChatUsers(this.peer - 2000000000, new AnonymousClass20());
    }

    /* JADX INFO: renamed from: com.vkontakte.android.fragments.ChatFragment$20, reason: invalid class name */
    class AnonymousClass20 implements Messages.GetChatUsersCallback {
        AnonymousClass20() {
        }

        @Override // com.vkontakte.android.data.Messages.GetChatUsersCallback
        public void onUsersLoaded(final ArrayList<ChatUser> users, final String title, String photo) {
            if (ChatFragment.this.getActivity() != null) {
                for (ChatUser user : users) {
                    if (user != null && user.user != null) {
                        ChatFragment.this.chatUsers.put(Integer.valueOf(user.user.uid), user.user);
                    }
                }
                ArrayList<Integer> needUsers = new ArrayList<>();
                for (Message msg : ChatFragment.this.messages) {
                    if (msg.sender != Global.uid && !ChatFragment.this.chatUsers.containsKey(Integer.valueOf(msg.sender)) && !needUsers.contains(Integer.valueOf(msg.sender))) {
                        needUsers.add(Integer.valueOf(msg.sender));
                    }
                }
                if (needUsers.size() > 0) {
                    Friends.getUsers(needUsers, new Friends.GetUsersCallback() { // from class: com.vkontakte.android.fragments.ChatFragment.20.1
                        @Override // com.vkontakte.android.data.Friends.GetUsersCallback
                        public void onUsersLoaded(ArrayList<UserProfile> users2) {
                            for (UserProfile user2 : users2) {
                                ChatFragment.this.chatUsers.put(Integer.valueOf(user2.uid), user2);
                            }
                            if (ChatFragment.this.getActivity() != null) {
                                ChatFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.ChatFragment.20.1.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        ChatFragment.this.updateChatUsersPhotos();
                                    }
                                });
                            }
                        }
                    });
                }
                if (ChatFragment.this.getActivity() != null) {
                    ChatFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.ChatFragment.20.2
                        @Override // java.lang.Runnable
                        public void run() {
                            if (ChatFragment.this.getActivity() != null) {
                                boolean needRebuild = false;
                                Iterator it2 = ChatFragment.this.messages.iterator();
                                while (true) {
                                    if (!it2.hasNext()) {
                                        break;
                                    }
                                    Message msg2 = (Message) it2.next();
                                    if (msg2.isServiceMessage) {
                                        needRebuild = true;
                                        break;
                                    }
                                }
                                if (needRebuild) {
                                    ChatFragment.this.rebuildItems();
                                    ChatFragment.this.updateList();
                                } else {
                                    ChatFragment.this.updateChatUsersPhotos();
                                }
                                if (!ChatFragment.this.getArguments().containsKey("from_search")) {
                                    if (title != null) {
                                        ChatFragment.this.setTitle(title);
                                    }
                                    if (users.size() > 0) {
                                        ChatFragment.this.getActivity().getActionBar().setSubtitle(ChatFragment.this.getResources().getQuantityString(R.plurals.chat_members, users.size(), Integer.valueOf(users.size())));
                                    }
                                    ChatFragment.this.updateTyping();
                                }
                            }
                        }
                    });
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void jumpToEnd() {
        if (this.offsetFromBottom == 0) {
            this.list.setSelection(99999999);
            hideJumpButton();
            return;
        }
        this.jumpToEndBtn.findViewById(R.id.chat_jump_text).setVisibility(8);
        this.jumpToEndBtn.findViewById(R.id.chat_jump_progress).setVisibility(0);
        this.jumpToEndBtn.setEnabled(false);
        loadDataUp(false);
        this.jumpedToEnd = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideJumpButton() {
        if (Build.VERSION.SDK_INT >= 14) {
            AnimatorSet set = new AnimatorSet();
            set.playTogether(ObjectAnimator.ofFloat(this.jumpToEndBtn, "alpha", 0.0f), ObjectAnimator.ofFloat(this.jumpToEndBtn, "translationY", this.jumpToEndBtn.getHeight() / 2));
            set.setDuration(300L);
            set.addListener(new AnimatorListenerAdapter() { // from class: com.vkontakte.android.fragments.ChatFragment.21
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator a) {
                    ChatFragment.this.jumpToEndBtn.setAlpha(1.0f);
                    ChatFragment.this.jumpToEndBtn.setTranslationY(0.0f);
                    ChatFragment.this.jumpToEndBtn.setVisibility(8);
                    ChatFragment.this.jumpToEndBtn.findViewById(R.id.chat_jump_text).setVisibility(0);
                    ChatFragment.this.jumpToEndBtn.findViewById(R.id.chat_jump_progress).setVisibility(8);
                    ChatFragment.this.jumpToEndBtn.setEnabled(true);
                }
            });
            set.start();
            return;
        }
        this.jumpToEndBtn.setVisibility(8);
        this.jumpToEndBtn.findViewById(R.id.chat_jump_text).setVisibility(0);
        this.jumpToEndBtn.findViewById(R.id.chat_jump_progress).setVisibility(8);
        this.jumpToEndBtn.setEnabled(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void animateJump() {
        if (Build.VERSION.SDK_INT >= 14) {
            Bitmap bmp = Bitmap.createBitmap(this.list.getWidth(), this.list.getHeight(), Bitmap.Config.ARGB_8888);
            this.list.draw(new Canvas(bmp));
            final ImageView iv = new ImageView(getActivity());
            iv.setImageBitmap(bmp);
            this.listWrap.addView(iv);
            int offset = Global.scale(100.0f);
            this.list.setAlpha(0.0f);
            this.list.setTranslationY(offset);
            this.list.setLayerType(2, null);
            iv.setLayerType(2, null);
            AnimatorSet set = new AnimatorSet();
            set.playTogether(ObjectAnimator.ofFloat(this.list, "translationY", 0.0f), ObjectAnimator.ofFloat(this.list, "alpha", 1.0f), ObjectAnimator.ofFloat(iv, "translationY", -offset), ObjectAnimator.ofFloat(iv, "alpha", 0.0f));
            set.addListener(new AnimatorListenerAdapter() { // from class: com.vkontakte.android.fragments.ChatFragment.22
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator a) {
                    ChatFragment.this.list.setLayerType(0, null);
                    iv.setLayerType(0, null);
                    ChatFragment.this.listWrap.removeView(iv);
                }
            });
            set.setInterpolator(new AccelerateDecelerateInterpolator());
            set.setDuration(300L);
            set.start();
        }
    }

    public int getPeerID() {
        return this.peer;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showTyping(boolean show) {
        boolean visible = this.typingView.getVisibility() == 0;
        if (visible != show) {
            if (show) {
                this.typingView.setVisibility(0);
                this.typingView.getChildAt(0).setVisibility(0);
                this.typingView.getChildAt(1).setVisibility(0);
                TranslateAnimation ta = new TranslateAnimation(Global.scale(-12.0f), 0.0f, 0.0f, 0.0f);
                ta.setDuration(1500L);
                ta.setRepeatCount(-1);
                ta.setInterpolator(new Interpolator() { // from class: com.vkontakte.android.fragments.ChatFragment.23
                    @Override // android.animation.TimeInterpolator
                    public float getInterpolation(float input) {
                        return Math.min(1.5f * input, 1.0f);
                    }
                });
                this.typingView.getChildAt(1).clearAnimation();
                this.typingView.getChildAt(1).startAnimation(ta);
                AlphaAnimation aa = new AlphaAnimation(0.0f, 1.0f);
                aa.setDuration(300L);
                this.typingView.startAnimation(aa);
                TextView tv = (TextView) this.typingView.getChildAt(2);
                tv.setTextColor(-7956823);
                tv.setGravity(3);
                return;
            }
            AlphaAnimation aa2 = new AlphaAnimation(1.0f, 0.0f);
            aa2.setDuration(300L);
            this.typingView.startAnimation(aa2);
            this.typingView.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.ChatFragment.24
                @Override // java.lang.Runnable
                public void run() {
                    ChatFragment.this.typingView.setVisibility(8);
                }
            }, 300L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateTyping() {
        if (getActivity() != null) {
            if (this.peer < 2000000000) {
                ((TextView) this.typingView.getChildAt(2)).setText(getResources().getString(R.string.chat_typing, getArguments().getCharSequence("title").toString().split(" ")[0]));
                return;
            }
            showTyping(this.typingUsers.size() > 0);
            if (this.typingUsers.size() > 0) {
                TextView tv = (TextView) this.typingView.getChildAt(2);
                if (this.typingUsers.size() == 1) {
                    tv.setText(getResources().getString(R.string.chat_typing, getChatUserName(this.typingUsers.get(0).intValue())));
                } else if (this.typingUsers.size() == 2) {
                    tv.setText(getResources().getString(R.string.chat_typing_multiple, getChatUserName(this.typingUsers.get(0).intValue()) + " " + getResources().getString(R.string.ntf_two_users_c) + " " + getChatUserName(this.typingUsers.get(1).intValue())));
                } else {
                    String str = "";
                    int i = 0;
                    Iterator<Integer> it2 = this.typingUsers.iterator();
                    while (it2.hasNext()) {
                        int uid = it2.next().intValue();
                        str = str + getChatUserName(uid);
                        if (i + 2 == this.typingUsers.size()) {
                            str = str + " " + getResources().getString(R.string.ntf_two_users_c) + " ";
                        } else if (i + 1 != this.typingUsers.size()) {
                            str = str + ", ";
                        }
                        i++;
                    }
                    tv.setText(getResources().getString(R.string.chat_typing_multiple, str));
                }
                if (this.list.getLastVisiblePosition() == this.list.getCount() - 1) {
                    this.list.setSelectionFromTop(this.list.getCount() - 1, -9999);
                }
            }
        }
    }

    private String getChatUserName(int uid) {
        return this.chatUsers.containsKey(Integer.valueOf(uid)) ? this.chatUsers.get(Integer.valueOf(uid)).fullName : "?";
    }

    private UserProfile getChatUser(int uid) {
        if (this.chatUsers.containsKey(Integer.valueOf(uid))) {
            return this.chatUsers.get(Integer.valueOf(uid));
        }
        UserProfile p = new UserProfile();
        p.fullName = "...";
        p.lastName = "...";
        p.firstName = "...";
        Log.w("vk", "getChatUser: unknown user " + uid);
        updateChatUsers(false);
        return p;
    }

    private Message getMessage(int id) {
        for (Message m : this.messages) {
            if (m.id == id) {
                return m;
            }
        }
        return null;
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        if (getArguments().containsKey("from_search")) {
            MenuItem item = menu.add(R.string.send);
            item.setActionView(this.openChatBtn);
            item.setShowAsAction(2);
            return;
        }
        MenuItem attach = menu.add(0, R.id.attach, 0, R.string.attach);
        attach.setShowAsAction(2);
        attach.setIcon(R.drawable.ic_ab_attach);
        if (this.peer < 2000000000) {
            MenuItem item2 = menu.add(0, 0, 0, R.string.profile);
            item2.setShowAsAction(2);
            final ImageView actionView = new ImageView(getActivity()) { // from class: com.vkontakte.android.fragments.ChatFragment.25
                @Override // android.widget.ImageView, android.view.View
                public void onMeasure(int wms, int hms) {
                    int h = View.MeasureSpec.getSize(hms);
                    setMeasuredDimension(h, h);
                }
            };
            String photo = getArguments().getCharSequence("photo").toString();
            boolean wasInTop = ImageCache.isInTopCache(photo);
            if (wasInTop) {
                actionView.setImageBitmap(ImageCache.getFromTop(photo));
            } else {
                actionView.setImageResource(R.drawable.user_placeholder_chat_header);
            }
            item2.setActionView(actionView);
            actionView.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ChatFragment.26
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    if (ChatFragment.this.peer >= -2000000000) {
                        Bundle args = new Bundle();
                        args.putInt("id", ChatFragment.this.peer);
                        Navigate.to("ProfileFragment", args, ChatFragment.this.getActivity());
                    }
                }
            });
            if (!wasInTop) {
                new Thread(new Runnable() { // from class: com.vkontakte.android.fragments.ChatFragment.27
                    @Override // java.lang.Runnable
                    public void run() {
                        final Bitmap bmp = ImageCache.get(ChatFragment.this.getArguments().getCharSequence("photo").toString());
                        if (ChatFragment.this.getActivity() != null) {
                            ChatFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.ChatFragment.27.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    actionView.setImageBitmap(bmp);
                                }
                            });
                        }
                    }
                }).start();
                return;
            }
            return;
        }
        MenuItem members = menu.add(0, R.id.members, 0, R.string.chat_members);
        members.setShowAsAction(2);
        members.setIcon(R.drawable.ic_ab_chat_members);
    }

    @Override // android.app.Fragment, com.vkontakte.android.ui.FABHelper.OnOptionItemSelectedListener
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.attach /* 2131230748 */:
                this.writeBar.openAttachMenu(53, 0, getActivity().getActionBar().getHeight() - Global.scale(12.0f), R.drawable.attach_dropdown);
                break;
            case R.id.members /* 2131230775 */:
                Bundle args = new Bundle();
                args.putInt("id", this.peer - 2000000000);
                args.putInt("admin", Messages.getChatAdmin(this.peer - 2000000000));
                args.putCharSequence("title", getArguments().getCharSequence("title"));
                Navigate.to("ChatMembersFragment", args, getActivity());
                break;
        }
        return true;
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return this.contentView;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadData(boolean up) {
        if (up) {
            loadDataUp(true);
        } else {
            loadDataDown();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadDataUp(final boolean fromUnread) {
        this.dataLoading = true;
        int offset = this.messages.size();
        int startMid = getArguments().getInt(LongPollService.EXTRA_MSG_ID);
        int count = this.preloading ? 30 : 60;
        if (offset == 0 && (fromUnread || startMid > 0)) {
            if (startMid == 0) {
                startMid = -1;
            }
            offset = -20;
        } else if (!fromUnread) {
            offset = 0;
        } else if (this.offsetFromBottom > 0) {
            offset = this.offsetFromBottom + this.messages.size();
        }
        final long startTime = System.currentTimeMillis();
        Messages.getHistory(this.peer, offset, count, startMid, new Messages.GetMessagesCallback() { // from class: com.vkontakte.android.fragments.ChatFragment.28
            @Override // com.vkontakte.android.data.Messages.GetMessagesCallback
            public void onMessagesLoaded(final ArrayList<Message> msgs, int offsetFromBtm) {
                if (ChatFragment.this.getActivity() == null) {
                    ChatFragment.this.dataLoading = false;
                    return;
                }
                if (!fromUnread) {
                    ChatFragment.this.messages.clear();
                    ChatFragment.this.preloadedMessages.clear();
                    ChatFragment.this.preloadedMessagesDown.clear();
                    ChatFragment.this.offsetFromBottom = 0;
                }
                if (ChatFragment.this.messages.size() == 0) {
                    ChatFragment.this.offsetFromBottom = offsetFromBtm;
                }
                HashSet<Integer> needUsersAcc = new HashSet<>();
                for (Message m : msgs) {
                    if (m.isServiceMessage && m.extras != null && m.extras.containsKey("action_mid") && !ChatFragment.this.userNamesAcc.containsKey(Integer.valueOf(m.extras.getInt("action_mid")))) {
                        needUsersAcc.add(Integer.valueOf(m.extras.getInt("action_mid")));
                    }
                }
                if (needUsersAcc.size() > 0) {
                    ArrayList<Integer> uids = new ArrayList<>();
                    uids.addAll(needUsersAcc);
                    List<UserProfile> users = Friends.getUsersBlocking(uids, 3);
                    for (UserProfile p : users) {
                        ChatFragment.this.userNamesAcc.put(Integer.valueOf(p.uid), p.fullName);
                    }
                }
                if (ChatFragment.this.getActivity() != null) {
                    ChatFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.ChatFragment.28.1
                        @Override // java.lang.Runnable
                        public void run() {
                            boolean btnVisible = ChatFragment.this.jumpToEndBtn.getVisibility() == 0;
                            if (!btnVisible && ChatFragment.this.offsetFromBottom > 0) {
                                ChatFragment.this.jumpToEndBtn.setVisibility(0);
                            }
                            if (!fromUnread) {
                                ChatFragment.this.items.clear();
                            }
                            ArrayList<Integer> mids = new ArrayList<>();
                            Iterator it2 = ChatFragment.this.messages.iterator();
                            while (it2.hasNext()) {
                                mids.add(Integer.valueOf(((Message) it2.next()).id));
                            }
                            Iterator it3 = ChatFragment.this.preloadedMessages.iterator();
                            while (it3.hasNext()) {
                                mids.add(Integer.valueOf(((Message) it3.next()).id));
                            }
                            Iterator<Message> imsgs = msgs.iterator();
                            while (imsgs.hasNext()) {
                                Message m2 = imsgs.next();
                                if (mids.contains(Integer.valueOf(m2.id))) {
                                    imsgs.remove();
                                } else {
                                    mids.add(Integer.valueOf(m2.id));
                                }
                            }
                            if (ChatFragment.this.messages.size() == 0) {
                                ChatFragment.this.errorView.setVisibility(8);
                                if (System.currentTimeMillis() - startTime < 100) {
                                    ChatFragment.this.listWrap.setVisibility(0);
                                    ChatFragment.this.progress.setVisibility(8);
                                } else {
                                    ViewUtils.setVisibilityAnimated(ChatFragment.this.listWrap, 0);
                                    ViewUtils.setVisibilityAnimated(ChatFragment.this.progress, 8);
                                }
                            }
                            ChatFragment.this.moreAvailableDown = ChatFragment.this.offsetFromBottom > 0;
                            if (!ChatFragment.this.moreAvailableDown) {
                                ChatFragment.this.loadMoreViewBtm.findViewById(R.id.load_more_btn).setVisibility(8);
                                ChatFragment.this.loadMoreViewBtm.findViewById(R.id.load_more_progress).setVisibility(8);
                            }
                            if (msgs.size() == 0) {
                                ChatFragment.this.loadMoreView.findViewById(R.id.load_more_btn).setVisibility(8);
                                ChatFragment.this.loadMoreView.findViewById(R.id.load_more_progress).setVisibility(8);
                                ChatFragment.this.moreAvailable = false;
                                ChatFragment.this.dataLoading = false;
                                return;
                            }
                            ChatFragment.this.loadMoreView.findViewById(R.id.load_more_btn).setVisibility(0);
                            ChatFragment.this.loadMoreView.findViewById(R.id.load_more_progress).setVisibility(8);
                            ChatFragment.this.moreAvailable = true;
                            if (ChatFragment.this.preloading) {
                                ChatFragment.this.preloadedMessages.addAll(msgs);
                            } else if (msgs.size() > 30) {
                                ChatFragment.this.prependMessages(msgs.subList(msgs.size() - 30, msgs.size()));
                                ChatFragment.this.preloadedMessages.addAll(msgs.subList(0, msgs.size() - 30));
                            } else {
                                ChatFragment.this.prependMessages(msgs);
                            }
                            ChatFragment.this.updateList();
                            if (ChatFragment.this.isActive) {
                                ChatFragment.this.markAsRead();
                            }
                            ChatFragment.this.dataLoading = false;
                            ChatFragment.this.preloading = false;
                            if (ChatFragment.this.preloadOnReady) {
                                ChatFragment.this.preloading = true;
                                ChatFragment.this.preloadOnReady = false;
                                ChatFragment.this.loadDataUp(true);
                            }
                            int startMid2 = ChatFragment.this.getArguments().getInt(LongPollService.EXTRA_MSG_ID);
                            if (startMid2 > 0) {
                                int i = 0;
                                while (true) {
                                    if (i >= ChatFragment.this.items.size()) {
                                        break;
                                    }
                                    if (((ListItem) ChatFragment.this.items.get(i)).msgId == startMid2) {
                                        ChatFragment.this.list.setSelectionFromTop(i, Global.scale(70.0f));
                                        break;
                                    }
                                    i++;
                                }
                                ChatFragment.this.getArguments().remove(LongPollService.EXTRA_MSG_ID);
                            }
                            if (!fromUnread && ChatFragment.this.jumpToEndBtn.getVisibility() == 0) {
                                ChatFragment.this.hideJumpButton();
                                ChatFragment.this.list.setSelection(9999999);
                                ChatFragment.this.animateJump();
                            }
                        }
                    });
                }
            }

            @Override // com.vkontakte.android.data.Messages.GetMessagesCallback
            public void onError(final int code, final String msg) {
                Log.i("vk", "error loading history " + code + " " + msg + " act=" + ChatFragment.this.getActivity());
                if (ChatFragment.this.messages.size() == 0 && fromUnread) {
                    if (ChatFragment.this.getActivity() != null) {
                        ChatFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.ChatFragment.28.2
                            @Override // java.lang.Runnable
                            public void run() {
                                ChatFragment.this.errorView.setErrorInfo(code, msg);
                                ChatFragment.this.list.clearAnimation();
                                ChatFragment.this.listWrap.setVisibility(8);
                                ViewUtils.setVisibilityAnimated(ChatFragment.this.errorView, 0);
                                ViewUtils.setVisibilityAnimated(ChatFragment.this.progress, 8);
                            }
                        });
                    }
                } else if (ChatFragment.this.getActivity() != null) {
                    ChatFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.ChatFragment.28.3
                        @Override // java.lang.Runnable
                        public void run() {
                            APIUtils.showErrorToast(ChatFragment.this.getActivity(), code, msg);
                            ChatFragment.this.loadMoreView.findViewById(R.id.load_more_btn).setVisibility(0);
                            ChatFragment.this.loadMoreView.findViewById(R.id.load_more_progress).setVisibility(8);
                            if (ChatFragment.this.jumpToEndBtn.getVisibility() == 0) {
                                ChatFragment.this.jumpToEndBtn.findViewById(R.id.chat_jump_text).setVisibility(0);
                                ChatFragment.this.jumpToEndBtn.findViewById(R.id.chat_jump_progress).setVisibility(8);
                                ChatFragment.this.jumpToEndBtn.setEnabled(true);
                            }
                        }
                    });
                }
                ChatFragment.this.dataLoading = false;
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadDataDown() {
        this.dataLoadingDown = true;
        int startMid = getArguments().getInt(LongPollService.EXTRA_MSG_ID);
        int count = this.preloadingDown ? 30 : 60;
        int offset = this.offsetFromBottom - count;
        Messages.getHistory(this.peer, offset, count, startMid, new Messages.GetMessagesCallback() { // from class: com.vkontakte.android.fragments.ChatFragment.29
            @Override // com.vkontakte.android.data.Messages.GetMessagesCallback
            public void onMessagesLoaded(final ArrayList<Message> msgs, int offsetFromBtm) {
                if (ChatFragment.this.getActivity() == null) {
                    ChatFragment.this.dataLoadingDown = false;
                    return;
                }
                ChatFragment.this.offsetFromBottom -= msgs.size();
                Log.i("vk", "Offset from bottom=" + offsetFromBtm);
                HashSet<Integer> needUsersAcc = new HashSet<>();
                for (Message m : msgs) {
                    if (m.isServiceMessage && m.extras != null && m.extras.containsKey("action_mid") && !ChatFragment.this.userNamesAcc.containsKey(Integer.valueOf(m.extras.getInt("action_mid")))) {
                        needUsersAcc.add(Integer.valueOf(m.extras.getInt("action_mid")));
                    }
                }
                if (needUsersAcc.size() > 0) {
                    ArrayList<Integer> uids = new ArrayList<>();
                    uids.addAll(needUsersAcc);
                    List<UserProfile> users = Friends.getUsersBlocking(uids, 3);
                    for (UserProfile p : users) {
                        ChatFragment.this.userNamesAcc.put(Integer.valueOf(p.uid), p.fullName);
                    }
                }
                ChatFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.ChatFragment.29.1
                    @Override // java.lang.Runnable
                    public void run() {
                        ArrayList<Integer> mids = new ArrayList<>();
                        Iterator it2 = ChatFragment.this.messages.iterator();
                        while (it2.hasNext()) {
                            mids.add(Integer.valueOf(((Message) it2.next()).id));
                        }
                        Iterator it3 = ChatFragment.this.preloadedMessages.iterator();
                        while (it3.hasNext()) {
                            mids.add(Integer.valueOf(((Message) it3.next()).id));
                        }
                        Iterator<Message> imsgs = msgs.iterator();
                        while (imsgs.hasNext()) {
                            Message m2 = imsgs.next();
                            if (mids.contains(Integer.valueOf(m2.id))) {
                                imsgs.remove();
                            } else {
                                mids.add(Integer.valueOf(m2.id));
                            }
                        }
                        if (msgs.size() == 0) {
                            ChatFragment.this.loadMoreViewBtm.findViewById(R.id.load_more_btn).setVisibility(8);
                            ChatFragment.this.loadMoreViewBtm.findViewById(R.id.load_more_progress).setVisibility(8);
                            ChatFragment.this.moreAvailableDown = false;
                            ChatFragment.this.dataLoadingDown = false;
                            return;
                        }
                        ChatFragment.this.moreAvailableDown = ChatFragment.this.offsetFromBottom > 0;
                        if (ChatFragment.this.moreAvailableDown) {
                            ChatFragment.this.loadMoreViewBtm.findViewById(R.id.load_more_btn).setVisibility(0);
                            ChatFragment.this.loadMoreViewBtm.findViewById(R.id.load_more_progress).setVisibility(8);
                        } else {
                            ChatFragment.this.loadMoreViewBtm.findViewById(R.id.load_more_btn).setVisibility(8);
                            ChatFragment.this.loadMoreViewBtm.findViewById(R.id.load_more_progress).setVisibility(8);
                        }
                        if (ChatFragment.this.preloadingDown) {
                            ChatFragment.this.preloadedMessagesDown.addAll(msgs);
                        } else if (msgs.size() > 30) {
                            ChatFragment.this.appendMessages(msgs.subList(0, msgs.size() - 30));
                            ChatFragment.this.preloadedMessagesDown.addAll(msgs.subList(msgs.size() - 30, msgs.size()));
                        } else {
                            ChatFragment.this.appendMessages(msgs);
                        }
                        boolean btnVisible = ChatFragment.this.jumpToEndBtn.getVisibility() == 0;
                        if (btnVisible && !ChatFragment.this.moreAvailableDown) {
                            ChatFragment.this.hideJumpButton();
                        }
                        ChatFragment.this.updateList();
                        if (ChatFragment.this.isActive) {
                            ChatFragment.this.markAsRead();
                        }
                        ChatFragment.this.dataLoadingDown = false;
                        ChatFragment.this.preloadingDown = false;
                        if (ChatFragment.this.preloadOnReadyDown) {
                            ChatFragment.this.preloadingDown = true;
                            ChatFragment.this.preloadOnReadyDown = false;
                            ChatFragment.this.loadDataDown();
                        }
                    }
                });
            }

            @Override // com.vkontakte.android.data.Messages.GetMessagesCallback
            public void onError(final int code, final String msg) {
                if (ChatFragment.this.getActivity() != null) {
                    ChatFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.ChatFragment.29.2
                        @Override // java.lang.Runnable
                        public void run() {
                            APIUtils.showErrorToast(ChatFragment.this.getActivity(), code, msg);
                            ChatFragment.this.loadMoreViewBtm.findViewById(R.id.load_more_btn).setVisibility(0);
                            ChatFragment.this.loadMoreViewBtm.findViewById(R.id.load_more_progress).setVisibility(8);
                        }
                    });
                }
                ChatFragment.this.dataLoadingDown = false;
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateChatUsersPhotos() {
        HashMap<ListItem, ListItem> replace = new HashMap<>();
        for (ListItem item : this.items) {
            if (item.type == 5 && item.msgId > 0) {
                Message m = getMessage(item.msgId);
                if (m.extras != null && m.extras.containsKey("action")) {
                    replace.put(item, buildItems(Arrays.asList(m), new ArrayList<>(), false, true).get(0));
                }
            }
            if (!item.isOut && (item.type == 4 || item.type == 1)) {
                Iterator<Message> it2 = this.messages.iterator();
                while (true) {
                    if (it2.hasNext()) {
                        Message msg = it2.next();
                        if (msg.id == item.msgId) {
                            Iterator<Image> it3 = item.images.iterator();
                            while (true) {
                                if (!it3.hasNext()) {
                                    break;
                                }
                                Image img = it3.next();
                                if (img.viewId == R.id.msg_sender_photo) {
                                    item.images.remove(img);
                                    break;
                                }
                            }
                            if (this.chatUsers.containsKey(Integer.valueOf(msg.sender))) {
                                Image img2 = new Image();
                                img2.viewId = R.id.msg_sender_photo;
                                img2.url = this.chatUsers.get(Integer.valueOf(msg.sender)).photo;
                                item.images.add(img2);
                            }
                        }
                    }
                }
            }
        }
        if (replace.size() > 0) {
            for (int i = 0; i < this.items.size(); i++) {
                if (this.items.get(i).type == 5 && replace.containsKey(this.items.get(i))) {
                    this.items.set(i, replace.get(this.items.get(i)));
                }
            }
        }
        updateList();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void rebuildItems() {
        this.items.clear();
        ArrayList<Integer> fuids = new ArrayList<>();
        this.items.addAll(buildItems(this.messages, fuids, true, false));
        loadFwdUsers(fuids);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public ArrayList<ListItem> buildItems(List<Message> msgs, ArrayList<Integer> fwdUids, boolean append, boolean noDates) {
        String name;
        String name2;
        ArrayList<ListItem> result = new ArrayList<>();
        if (msgs.size() != 0) {
            int prevDay = 0;
            boolean prevReadState = true;
            boolean needDivider = msgs.get(0).readState && !msgs.get(msgs.size() + (-1)).readState;
            if (append && !noDates) {
                int i = this.items.size() - 1;
                while (true) {
                    if (i < 0) {
                        break;
                    }
                    if (this.items.get(i).type == 5 && this.items.get(i).text == null) {
                        prevDay = this.items.get(i).time / 86400;
                        break;
                    }
                    i--;
                }
            }
            for (Message m : msgs) {
                ListItem item = new ListItem();
                item.text = m.displayableText;
                if (m.isServiceMessage && m.extras.containsKey("action")) {
                    String act = m.extras.getString("action");
                    int[] uids = null;
                    if ("chat_photo_update".equals(act)) {
                        UserProfile p = getChatUser(m.sender);
                        item.text = Html.fromHtml(VKApplication.context.getResources().getString(p.f ? R.string.chat_photo_updated_f : R.string.chat_photo_updated_m, "<b>" + p.fullName.replace("<", "&lt;") + "</b>"));
                        uids = new int[]{p.uid};
                    } else if ("chat_photo_remove".equals(act)) {
                        UserProfile p2 = getChatUser(m.sender);
                        item.text = Html.fromHtml(VKApplication.context.getResources().getString(p2.f ? R.string.chat_photo_removed_f : R.string.chat_photo_removed_m, "<b>" + p2.fullName.replace("<", "&lt;") + "</b>"));
                        uids = new int[]{p2.uid};
                    } else if ("chat_create".equals(act)) {
                        UserProfile p3 = getChatUser(m.sender);
                        item.text = Html.fromHtml(VKApplication.context.getResources().getString(p3.f ? R.string.serv_created_chat_f : R.string.serv_created_chat_m, "<b>" + p3.fullName.replace("<", "&lt;") + "</b>", "<b>" + m.extras.getString("action_text").replace("<", "&lt;") + "</b>"));
                        uids = new int[]{p3.uid};
                    } else if ("chat_title_update".equals(act)) {
                        UserProfile p4 = getChatUser(m.sender);
                        item.text = Html.fromHtml(VKApplication.context.getResources().getString(p4.f ? R.string.serv_renamed_chat_f : R.string.serv_renamed_chat_m, "<b>" + p4.fullName.replace("<", "&lt;") + "</b>", "<b>" + m.extras.getString("action_text").replace("<", "&lt;") + "</b>"));
                        uids = new int[]{p4.uid};
                    } else if ("chat_invite_user".equals(act)) {
                        int uid = m.extras.getInt("action_mid");
                        UserProfile p5 = getChatUser(m.sender);
                        if (uid == m.sender) {
                            item.text = Html.fromHtml(VKApplication.context.getResources().getString(p5.f ? R.string.serv_user_returned_f : R.string.serv_user_returned_m, "<b>" + p5.fullName.replace("<", "&lt;") + "</b>"));
                            uids = new int[]{p5.uid};
                        } else {
                            if (m.extras.containsKey("action_email")) {
                                name2 = m.extras.getString("action_email");
                            } else {
                                name2 = this.userNamesAcc.containsKey(Integer.valueOf(uid)) ? this.userNamesAcc.get(Integer.valueOf(uid)) : "...";
                            }
                            item.text = Html.fromHtml(VKApplication.context.getResources().getString(p5.f ? R.string.serv_user_invited_f : R.string.serv_user_invited_m, "<b>" + p5.fullName.replace("<", "&lt;") + "</b>", "<b>" + name2.replace("<", "&lt;") + "</b>"));
                            uids = new int[]{p5.uid, uid};
                        }
                    } else if ("chat_kick_user".equals(act)) {
                        int uid2 = m.extras.getInt("action_mid");
                        UserProfile p6 = getChatUser(m.sender);
                        if (uid2 == m.sender) {
                            item.text = Html.fromHtml(VKApplication.context.getResources().getString(p6.f ? R.string.serv_user_left_f : R.string.serv_user_left_m, "<b>" + p6.fullName.replace("<", "&lt;") + "</b>"));
                            uids = new int[]{p6.uid};
                        } else {
                            if (m.extras.containsKey("action_email")) {
                                name = m.extras.getString("action_email");
                            } else {
                                name = this.userNamesAcc.containsKey(Integer.valueOf(uid2)) ? this.userNamesAcc.get(Integer.valueOf(uid2)) : "...";
                            }
                            item.text = Html.fromHtml(VKApplication.context.getResources().getString(p6.f ? R.string.serv_user_kicked_f : R.string.serv_user_kicked_m, "<b>" + p6.fullName.replace("<", "&lt;") + "</b>", "<b>" + name.replace("<", "&lt;") + "</b>"));
                            uids = new int[]{p6.uid, uid2};
                        }
                    } else {
                        Log.w("vk", "Unknown message action " + act);
                    }
                    if (uids != null && (item.text instanceof Spannable)) {
                        Object[] spans = ((Spannable) item.text).getSpans(0, item.text.length(), StyleSpan.class);
                        Log.i("vk", "Len = " + spans.length);
                        for (int i2 = 0; i2 < spans.length && i2 < uids.length; i2++) {
                            int start = ((Spannable) item.text).getSpanStart(spans[i2]);
                            int end = ((Spannable) item.text).getSpanEnd(spans[i2]);
                            URLSpan span = new URLSpan("vkontakte://profile/" + uids[i2]) { // from class: com.vkontakte.android.fragments.ChatFragment.30
                                @Override // android.text.style.ClickableSpan, android.text.style.CharacterStyle
                                public void updateDrawState(TextPaint ds) {
                                }
                            };
                            ((Spannable) item.text).setSpan(span, start, end, 0);
                        }
                    }
                    for (Attachment a : m.attachments) {
                        if (a instanceof PhotoAttachment) {
                            ((PhotoAttachment) a).paddingAfter = false;
                        }
                    }
                }
                item.hasLinks = (m.displayableText instanceof Spannable) && ((URLSpan[]) ((Spannable) m.displayableText).getSpans(0, m.displayableText.length() + (-1), URLSpan.class)).length > 0;
                item.attachments = m.attachments;
                int sz = Math.min(this.contentView.getWidth(), Global.scale(350.0f));
                ZhukovLayout.processThumbs(sz - Global.scale(115.0f), sz, item.attachments);
                item.fwdLevel = 0;
                item.isOut = m.out;
                item.images = new ArrayList<>();
                item.msgId = m.id;
                item.readState = m.readState;
                if (needDivider && prevReadState && !item.readState && !item.isOut && !this.jumpedToEnd) {
                    ListItem srv = new ListItem();
                    srv.type = 6;
                    srv.images = new ArrayList<>();
                    srv.attachments = new ArrayList<>();
                    srv.text = "";
                    result.add(srv);
                    this.hasSeparator = true;
                }
                if (!noDates && (m.time + (TimeZone.getDefault().getRawOffset() / 1000)) / 86400 != prevDay) {
                    prevDay = (m.time + (TimeZone.getDefault().getRawOffset() / 1000)) / 86400;
                    ListItem srv2 = new ListItem();
                    srv2.type = 5;
                    srv2.time = ((m.time + (TimeZone.getDefault().getRawOffset() / 1000)) / 86400) * 86400;
                    srv2.images = new ArrayList<>();
                    srv2.attachments = new ArrayList<>();
                    result.add(srv2);
                }
                GiftAttachment gift = null;
                Iterator<Attachment> it2 = m.attachments.iterator();
                while (true) {
                    if (!it2.hasNext()) {
                        break;
                    }
                    Attachment attachment = it2.next();
                    if (attachment instanceof GiftAttachment) {
                        gift = (GiftAttachment) attachment;
                        break;
                    }
                }
                if (gift != null) {
                    item.type = 7;
                    item.attachments = new ArrayList<>();
                    item.attachments.add(gift);
                }
                prevReadState = item.readState;
                if (m.text.length() > 0 || m.attachments.size() > 0 || item.text.length() > 0) {
                    result.add(item);
                }
                if (m.fwdMessages != null && m.fwdMessages.size() > 0) {
                    item.type = 2;
                    ArrayList<ListItem> fwdItems = buildItems(m.fwdMessages, 1, m.out, m.id, m.readState, fwdUids);
                    if (m.text.length() == 0 && m.attachments.size() == 0) {
                        if (fwdItems.size() == 1) {
                            fwdItems.get(0).type = 1;
                        } else if (m.text.length() == 0 && m.attachments.size() == 0) {
                            fwdItems.get(0).type = 2;
                            fwdItems.get(fwdItems.size() - 1).type = 4;
                        }
                    } else {
                        fwdItems.get(fwdItems.size() - 1).type = 4;
                    }
                    result.addAll(fwdItems);
                    item = result.get(result.size() - 1);
                    if (this.peer > 2000000000 && !m.out && this.chatUsers.containsKey(Integer.valueOf(m.sender))) {
                        Image img = new Image();
                        img.viewId = R.id.msg_sender_photo;
                        img.url = this.chatUsers.get(Integer.valueOf(m.sender)).photo;
                        item.images.add(img);
                    }
                } else {
                    if (item.type != 7) {
                        item.type = m.isServiceMessage ? 5 : 1;
                    }
                    if (this.peer > 2000000000 && !m.out && this.chatUsers.containsKey(Integer.valueOf(m.sender)) && this.chatUsers.get(Integer.valueOf(m.sender)) != null) {
                        Image img2 = new Image();
                        img2.viewId = R.id.msg_sender_photo;
                        img2.url = this.chatUsers.get(Integer.valueOf(m.sender)).photo;
                        item.images.add(img2);
                    }
                }
                item.time = m.time;
                item.isFailed = m.sendFailed;
            }
            if (this.contentView.getWidth() == 0 && !this.relayoutThumbsRequested) {
                this.relayoutThumbsRequested = true;
                this.contentView.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.vkontakte.android.fragments.ChatFragment.31
                    @Override // android.view.ViewTreeObserver.OnPreDrawListener
                    public boolean onPreDraw() {
                        ChatFragment.this.contentView.getViewTreeObserver().removeOnPreDrawListener(this);
                        ChatFragment.this.relayoutThumbs();
                        return true;
                    }
                });
            }
        }
        return result;
    }

    private ArrayList<ListItem> buildItems(ArrayList<Message.FwdMessage> msgs, int level, boolean out, int msgId, boolean rstate, ArrayList<Integer> fwdUids) {
        ArrayList<ListItem> result = new ArrayList<>();
        int i = 0;
        for (Message.FwdMessage m : msgs) {
            ListItem item = new ListItem();
            item.text = m.displayableText;
            item.hasLinks = (m.displayableText instanceof Spannable) && ((URLSpan[]) ((Spannable) m.displayableText).getSpans(0, m.displayableText.length() + (-1), URLSpan.class)).length > 0;
            item.attachments = m.attachments;
            int sz = Math.min(this.contentView.getWidth(), Global.scale(350.0f));
            ZhukovLayout.processThumbs((sz - Global.scale(115.0f)) - (Global.scale(6.0f) * level), sz, item.attachments);
            item.fwdLevel = level;
            item.type = 3;
            item.isOut = out;
            item.images = new ArrayList<>();
            item.msgId = msgId;
            item.readState = rstate;
            item.fwdName = m.username;
            if ("DELETED".equals(item.fwdName)) {
                item.fwdName = getString(R.string.loading);
            }
            item.fwdTime = m.time;
            item.fwdUid = m.sender;
            result.add(item);
            if (!fwdUids.contains(Integer.valueOf(m.sender))) {
                fwdUids.add(Integer.valueOf(m.sender));
            }
            if (m.fwdMessages.size() > 0 && level <= 10) {
                result.addAll(buildItems(m.fwdMessages, level + 1, out, msgId, rstate, fwdUids));
            }
            i++;
        }
        return result;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void relayoutThumbs() {
        int sz = Math.min(this.contentView.getWidth(), Global.scale(350.0f));
        for (ListItem item : this.items) {
            ZhukovLayout.processThumbs((sz - Global.scale(115.0f)) - (item.fwdLevel * Global.scale(6.0f)), sz, item.attachments);
        }
        updateList();
        this.relayoutThumbsRequested = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int removeRepeatingDates() {
        ArrayList<ListItem> toRemove = new ArrayList<>();
        int prevDay = 0;
        boolean prevIsDate = false;
        for (ListItem item : this.items) {
            if (item.type == 5 && item.text == null) {
                if (item.time == prevDay || prevIsDate) {
                    toRemove.add(item);
                }
                prevDay = item.time;
                prevIsDate = true;
            } else {
                prevIsDate = false;
            }
        }
        this.items.removeAll(toRemove);
        return toRemove.size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateList() {
        if (getActivity() == null) {
            Log.e("vk", "update list when activity is null!!!");
        } else {
            getActivity().runOnUiThread(new AnonymousClass32());
        }
    }

    /* JADX INFO: renamed from: com.vkontakte.android.fragments.ChatFragment$32, reason: invalid class name */
    class AnonymousClass32 implements Runnable {
        AnonymousClass32() {
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                ChatFragment.this.adapter.notifyDataSetChanged();
                ChatFragment.this.imgLoader.updateImages();
                if (ChatFragment.this.peer > 2000000000 && ChatFragment.this.chatUsers.size() > 0) {
                    ArrayList<Integer> needUsers = new ArrayList<>();
                    for (Message m : ChatFragment.this.messages) {
                        if (!ChatFragment.this.chatUsers.containsKey(Integer.valueOf(m.sender))) {
                            Log.w("vk", "Unknown chat user: " + m.sender);
                            if (!needUsers.contains(Integer.valueOf(m.sender))) {
                                needUsers.add(Integer.valueOf(m.sender));
                            }
                        }
                    }
                    if (needUsers.size() > 0) {
                        Friends.getUsers(needUsers, new Friends.GetUsersCallback() { // from class: com.vkontakte.android.fragments.ChatFragment.32.1
                            @Override // com.vkontakte.android.data.Friends.GetUsersCallback
                            public void onUsersLoaded(ArrayList<UserProfile> users) {
                                Log.i("vk", "Users loaded " + users);
                                for (UserProfile u : users) {
                                    ChatFragment.this.chatUsers.put(Integer.valueOf(u.uid), u);
                                }
                                if (ChatFragment.this.contentView != null) {
                                    ChatFragment.this.contentView.post(new Runnable() { // from class: com.vkontakte.android.fragments.ChatFragment.32.1.1
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            ChatFragment.this.updateChatUsersPhotos();
                                        }
                                    });
                                }
                            }
                        });
                    }
                }
            } catch (Exception e) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeSeparator() {
        Iterator<ListItem> itr = this.items.iterator();
        while (itr.hasNext()) {
            ListItem item = itr.next();
            if (item.type == 6) {
                itr.remove();
                this.hasSeparator = false;
                updateList();
                return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendMessage() {
        if ((!this.dataLoading || this.messages.size() != 0) && this.errorView.getVisibility() != 0) {
            String msg = this.writeBar.getText().trim();
            ArrayList<Attachment> atts = this.writeBar.getAttachments();
            ArrayList<Message> fwd = new ArrayList<>();
            Iterator<Attachment> it2 = atts.iterator();
            while (true) {
                if (!it2.hasNext()) {
                    break;
                }
                Attachment a = it2.next();
                if (a instanceof FwdMessagesAttachment) {
                    atts.remove(a);
                    fwd.addAll(((FwdMessagesAttachment) a).msgs);
                    break;
                }
            }
            if (msg.length() != 0 || atts.size() != 0 || fwd.size() != 0) {
                Message m = Messages.send(this.peer, msg, atts, fwd, 0);
                this.messages.add(m);
                this.writeBar.setText("");
                this.writeBar.clearAttachments();
                this.messagesToForward.clear();
                this.list.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.ChatFragment.33
                    @Override // java.lang.Runnable
                    public void run() {
                        ChatFragment.this.list.setSelection(9999999);
                    }
                }, 100L);
                Log.d("vk", "send msg, offset=" + this.offsetFromBottom);
                if (this.offsetFromBottom != 0) {
                    this.offsetFromBottom = 0;
                    this.moreAvailableDown = false;
                    this.messages.clear();
                    this.items.clear();
                    this.preloadedMessages.clear();
                    this.preloadedMessagesDown.clear();
                    this.loadMoreView.findViewById(R.id.load_more_progress).setVisibility(0);
                    this.loadMoreView.findViewById(R.id.load_more_btn).setVisibility(4);
                    this.loadMoreViewBtm.findViewById(R.id.load_more_progress).setVisibility(8);
                    this.loadMoreViewBtm.findViewById(R.id.load_more_btn).setVisibility(8);
                    hideJumpButton();
                    this.messages.add(m);
                    loadDataUp(true);
                    this.jumpedToEnd = true;
                }
                ArrayList<Message> al = new ArrayList<>();
                al.add(m);
                ArrayList<Integer> fuids = new ArrayList<>();
                this.items.addAll(buildItems(al, fuids, true, false));
                removeRepeatingDates();
                updateList();
                loadFwdUsers(fuids);
                if (this.hasSeparator) {
                    removeSeparator();
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendSticker(StickerAttachment s) {
        if ((!this.dataLoading || this.messages.size() != 0) && this.errorView.getVisibility() != 0) {
            ArrayList<Attachment> atts = new ArrayList<>();
            atts.add(s);
            Message m = Messages.send(this.peer, "", atts, new ArrayList(), 0);
            this.messages.add(m);
            this.list.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.ChatFragment.34
                @Override // java.lang.Runnable
                public void run() {
                    ChatFragment.this.list.setSelection(9999999);
                }
            }, 100L);
            if (this.offsetFromBottom != 0) {
                this.offsetFromBottom = 0;
                this.moreAvailableDown = false;
                this.messages.clear();
                this.items.clear();
                this.preloadedMessages.clear();
                this.preloadedMessagesDown.clear();
                this.loadMoreView.findViewById(R.id.load_more_progress).setVisibility(0);
                this.loadMoreView.findViewById(R.id.load_more_btn).setVisibility(4);
                this.loadMoreViewBtm.findViewById(R.id.load_more_progress).setVisibility(8);
                this.loadMoreViewBtm.findViewById(R.id.load_more_btn).setVisibility(8);
                hideJumpButton();
                this.messages.add(m);
                loadDataUp(true);
                this.jumpedToEnd = true;
            }
            ArrayList<Message> al = new ArrayList<>();
            al.add(m);
            ArrayList<Integer> fuids = new ArrayList<>();
            this.items.addAll(buildItems(al, fuids, true, false));
            removeRepeatingDates();
            updateList();
            loadFwdUsers(fuids);
            if (this.hasSeparator) {
                removeSeparator();
            }
        }
    }

    @Override // android.app.Fragment
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        super.onActivityResult(reqCode, resCode, data);
        if (reqCode > 10000) {
            this.writeBar.onActivityResult(reqCode, resCode, data);
        }
        if (reqCode == 200 && resCode == -1) {
            UserProfile profile = (UserProfile) data.getParcelableExtra(Scopes.PROFILE);
            if (profile.uid == this.peer && !getArguments().containsKey("from_search")) {
                this.writeBar.addFwdMessages(this.messagesToForward);
                return;
            }
            Bundle args = new Bundle();
            args.putInt("id", profile.uid);
            args.putCharSequence("title", profile.fullName);
            if (profile.uid < 2000000000) {
                args.putCharSequence("photo", profile.photo);
            }
            args.putParcelableArrayList("fwd", this.messagesToForward);
            Navigate.to("ChatFragment", args, getActivity());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void markAsRead() {
        ArrayList<Integer> ids = new ArrayList<>();
        for (Message msg : this.messages) {
            if (!msg.out && !msg.readState) {
                ids.add(Integer.valueOf(msg.id));
            }
        }
        if (ids.size() > 0) {
            Messages.markAsRead(ids);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendTypingIfNeeded() {
        if (System.currentTimeMillis() - this.lastTypingRequest >= 5000) {
            this.lastTypingRequest = System.currentTimeMillis();
            new MessagesSetActivity(this.peer).exec();
        }
    }

    @Override // android.widget.AdapterView.OnItemLongClickListener
    public boolean onItemLongClick(AdapterView<?> aview, View view, int pos, long id) {
        if (this.actionMode != null) {
            return false;
        }
        Message msg = null;
        int mid = this.items.get(pos - this.list.getHeaderViewsCount()).msgId;
        Iterator<Message> it2 = this.messages.iterator();
        while (true) {
            if (!it2.hasNext()) {
                break;
            }
            Message m = it2.next();
            if (m.id == mid) {
                msg = m;
                break;
            }
        }
        if (msg != null && !msg.isServiceMessage) {
            this.actionMode = getActivity().startActionMode(this.actionModeCallback);
            this.selectedMessages.add(msg);
            this.actionMode.setTitle(getString(R.string.selected_n, new Object[]{Integer.valueOf(this.selectedMessages.size())}));
            this.adapter.notifyDataSetChanged();
            return true;
        }
        return false;
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> aview, View view, int pos, long id) {
        Message msg = null;
        int mid = this.items.get(pos - this.list.getHeaderViewsCount()).msgId;
        Iterator<Message> it2 = this.messages.iterator();
        while (true) {
            if (!it2.hasNext()) {
                break;
            }
            Message m = it2.next();
            if (m.id == mid) {
                msg = m;
                break;
            }
        }
        if (msg != null) {
            if (this.actionMode != null) {
                if (this.selectedMessages.contains(msg)) {
                    this.selectedMessages.remove(msg);
                } else {
                    this.selectedMessages.add(msg);
                }
                this.actionMode.setTitle(getString(R.string.selected_n, new Object[]{Integer.valueOf(this.selectedMessages.size())}));
                this.adapter.notifyDataSetChanged();
                if (this.selectedMessages.size() == 0) {
                    this.actionMode.finish();
                    return;
                } else {
                    this.actionMode.getMenu().findItem(R.id.copy).setVisible(this.selectedMessages.size() == 1);
                    this.actionMode.getMenu().findItem(R.id.reply).setVisible(this.selectedMessages.size() > 1);
                    return;
                }
            }
            showMessageOptions(msg);
        }
    }

    private void showMessageOptions(final Message msg) {
        ArrayList<String> items = new ArrayList<>();
        final ArrayList<String> actions = new ArrayList<>();
        if (!msg.sendFailed) {
            items.add(getString(R.string.reply_to));
            actions.add("reply");
            items.add(getString(R.string.msg_forward));
            actions.add("forward");
        } else {
            items.add(getString(R.string.retry));
            actions.add("retry");
        }
        items.add(getString(R.string.copy_text));
        actions.add("copy");
        items.add(getString(R.string.delete));
        actions.add("delete");
        new VKAlertDialog.Builder(getActivity()).setTitle(R.string.message).setItems((CharSequence[]) items.toArray(new String[0]), new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.ChatFragment.35
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                switch ((String) actions.get(which)) {
                    case "reply":
                        ChatFragment.this.writeBar.addFwdMessages(Arrays.asList(msg));
                        break;
                    case "forward":
                        ArrayList<Message> msgs = new ArrayList<>();
                        msgs.add(msg);
                        ChatFragment.this.forward(msgs);
                        break;
                    case "retry":
                        try {
                            for (Message m : messages) {
                                if (m.id == msg.id && m.sendFailed) {
                                    retryFailed(msg);
                                    break;
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;

                    case "copy":
                        ClipboardManager cm = (ClipboardManager) ChatFragment.this.getActivity().getSystemService("clipboard");
                        cm.setText(msg.text);
                        Toast.makeText(ChatFragment.this.getActivity(), R.string.text_copied, 0).show();
                        break;
                    case "delete":
                        ArrayList<Message> msgs2 = new ArrayList<>();
                        msgs2.add(msg);
                        ChatFragment.this.confirmAndDelete(msgs2);
                        break;
                }
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmAndDelete(final ArrayList<Message> msgs) {
        new VKAlertDialog.Builder(getActivity()).setTitle(R.string.delete_msgs_title).setMessage(getString(R.string.delete_msgs_confirm, new Object[]{getResources().getQuantityString(R.plurals.qty_msgs, msgs.size(), Integer.valueOf(msgs.size()))})).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.ChatFragment.36
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                ArrayList<Integer> mids = new ArrayList<>();
                for (Message m : msgs) {
                    mids.add(Integer.valueOf(m.id));
                }
                Messages.delete(mids, false);
                ChatFragment.this.messages.removeAll(msgs);
                ArrayList<ListItem> toRemove = new ArrayList<>();
                for (ListItem item : ChatFragment.this.items) {
                    if (mids.contains(Integer.valueOf(item.msgId))) {
                        toRemove.add(item);
                    }
                }
                ChatFragment.this.items.removeAll(toRemove);
                ChatFragment.this.updateList();
            }
        }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void forward(ArrayList<Message> msgs) {
        this.messagesToForward.clear();
        this.messagesToForward.addAll(msgs);
        Collections.sort(this.messagesToForward, new Comparator<Message>() { // from class: com.vkontakte.android.fragments.ChatFragment.37
            @Override // java.util.Comparator
            public int compare(Message lhs, Message rhs) {
                return lhs.time > rhs.time ? 1 : -1;
            }
        });
        Intent intent = new Intent(getActivity(), (Class<?>) ForwardMessageActivity.class);
        startActivityForResult(intent, 200);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadFwdUsers(ArrayList<Integer> uids) {
        Friends.getUsers(uids, new Friends.GetUsersCallback() { // from class: com.vkontakte.android.fragments.ChatFragment.38
            @Override // com.vkontakte.android.data.Friends.GetUsersCallback
            public void onUsersLoaded(final ArrayList<UserProfile> users) {
                ChatFragment.this.list.post(new Runnable() { // from class: com.vkontakte.android.fragments.ChatFragment.38.1
                    @Override // java.lang.Runnable
                    public void run() {
                        HashMap<Integer, UserProfile> p = new HashMap<>();
                        for (UserProfile up : users) {
                            p.put(Integer.valueOf(up.uid), up);
                        }
                        for (ListItem item : ChatFragment.this.items) {
                            if (item.fwdLevel > 0 && p.containsKey(Integer.valueOf(item.fwdUid))) {
                                item.fwdName = p.get(Integer.valueOf(item.fwdUid)).fullName;
                                Image im = new Image();
                                im.viewId = R.id.msg_fwd_photo;
                                im.url = p.get(Integer.valueOf(item.fwdUid)).photo;
                                item.images.add(im);
                            }
                        }
                        ChatFragment.this.updateList();
                    }
                });
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isSelected(int mid) {
        for (Message msg : this.selectedMessages) {
            if (msg.id == mid) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void retryFailed(Message msg) {
        this.messages.remove(msg);
        ArrayList<ListItem> toRemove = new ArrayList<>();
        for (ListItem item : this.items) {
            if (item.msgId == msg.id) {
                toRemove.add(item);
            }
        }
        this.items.removeAll(toRemove);
        ArrayList<Integer> ids = new ArrayList<>();
        ids.add(Integer.valueOf(msg.id));
        Cache.deleteMessages(ids);
        Message m = Messages.send(this.peer, msg.text, msg.attachments, msg.fwdMessages, 0);
        this.messages.add(m);
        ArrayList<Message> al = new ArrayList<>();
        al.add(m);
        ArrayList<Integer> fuids = new ArrayList<>();
        this.items.addAll(buildItems(al, fuids, true, false));
        updateList();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void prependMessages(List<Message> msgs) {
        if (getActivity() != null) {
            int itemOffset = -1;
            int firstVisible = this.list.getFirstVisiblePosition();
            if (firstVisible == 0) {
                if (this.list.getChildCount() > 3) {
                    firstVisible += 2;
                    itemOffset = this.list.getChildAt(3).getTop();
                }
            } else if (firstVisible == 1) {
                if (this.list.getChildCount() > 2) {
                    firstVisible++;
                    itemOffset = this.list.getChildAt(2).getTop();
                }
            } else if (this.list.getChildCount() > 1) {
                itemOffset = this.list.getChildAt(0).getTop();
            }
            int itemsBefore = this.items.size();
            this.messages.addAll(0, msgs);
            ArrayList<Integer> fuids = new ArrayList<>();
            boolean wasDate = this.items.size() > 0 && this.items.get(0).type == 5 && this.items.get(0).text == null;
            ArrayList<ListItem> litems = buildItems(msgs, fuids, false, false);
            this.items.addAll(0, litems);
            int ndates = removeRepeatingDates();
            if (!wasDate || this.items.size() <= 0 || this.items.get(itemsBefore).type != 5 || this.items.get(itemsBefore).text != null) {
            }
            updateList();
            int firstVisible2 = firstVisible - ndates;
            boolean foundSeparator = false;
            int i = 0;
            for (ListItem item : litems) {
                if (item.type == 6) {
                    foundSeparator = true;
                    this.list.setSelectionFromTop(i + 1, Global.scale(80.0f));
                }
                i++;
            }
            if (!foundSeparator) {
                this.list.setSelectionFromTop(litems.size() + firstVisible2 + 1, itemOffset);
            }
            loadFwdUsers(fuids);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void appendMessages(List<Message> msgs) {
        if (getActivity() != null) {
            this.list.setTranscriptMode(0);
            this.messages.addAll(msgs);
            ArrayList<Integer> fuids = new ArrayList<>();
            ArrayList<ListItem> litems = buildItems(msgs, fuids, false, false);
            this.items.addAll(litems);
            removeRepeatingDates();
            updateList();
            loadFwdUsers(fuids);
            this.list.post(new Runnable() { // from class: com.vkontakte.android.fragments.ChatFragment.39
                @Override // java.lang.Runnable
                public void run() {
                    ChatFragment.this.list.setTranscriptMode(1);
                }
            });
            if (this.isActive) {
                markAsRead();
            }
        }
    }

    @Override // com.vkontakte.android.fragments.HomeListener
    public boolean onHomePressed() {
        if (!getActivity().isTaskRoot()) {
            return false;
        }
        Intent intent = new Intent(getActivity(), (Class<?>) MainActivity.class);
        intent.putExtra("class", "DialogsFragment");
        intent.putExtra("args", new Bundle());
        intent.addFlags(67108864);
        getActivity().startActivity(intent);
        getActivity().finish();
        return true;
    }

    @Override // com.vkontakte.android.StickerAttachment.Callback
    public boolean openStickerKeyboard(int pack) {
        this.emojiPopup.showEmojiPopup(true);
        this.emojiPopup.selectStickersTab(pack);
        return true;
    }

    private class MessagesAdapter extends BaseAdapter {
        private MessagesAdapter() {
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean areAllItemsEnabled() {
            return false;
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean isEnabled(int pos) {
            int type = ((ListItem) ChatFragment.this.items.get(pos)).type;
            return (type == 5 || type == 6) ? false : true;
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return ChatFragment.this.items.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return 0L;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getViewTypeCount() {
            return 8;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getItemViewType(int position) {
            ListItem item = (ListItem) ChatFragment.this.items.get(position);
            if (item.type == 5) {
                return 4;
            }
            if (item.type == 6) {
                return 5;
            }
            return item.type == 7 ? !item.isOut ? 7 : 6 : item.fwdLevel > 0 ? item.isOut ? 2 : 3 : ((ListItem) ChatFragment.this.items.get(position)).isOut ? 0 : 1;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            int bgRes;
            int i;
            int i2;
            int i3;
            int i4;
            View view = convertView;
            ListItem item = (ListItem) ChatFragment.this.items.get(position);
            if (view == null) {
                if (item.type == 5) {
                    view = View.inflate(ChatFragment.this.getActivity(), R.layout.message_service, null);
                    ((TextView) view.findViewById(R.id.msg_text)).setMovementMethod(LinkMovementMethod.getInstance());
                } else if (item.type == 6) {
                    view = View.inflate(ChatFragment.this.getActivity(), R.layout.chat_unread_divider, null);
                } else {
                    if (item.type == 7) {
                        view = View.inflate(ChatFragment.this.getActivity(), item.isOut ? R.layout.message_gift_out : R.layout.message_gift_in, null);
                    } else if (item.fwdLevel != 0) {
                        view = View.inflate(ChatFragment.this.getActivity(), item.isOut ? R.layout.message_out_fwd : R.layout.message_in_fwd, null);
                    } else {
                        view = View.inflate(ChatFragment.this.getActivity(), item.isOut ? R.layout.message_out : R.layout.message_in, null);
                    }
                    if (!item.isOut && ChatFragment.this.peer < 2000000000) {
                        view.findViewById(R.id.msg_sender_photo).setVisibility(8);
                    } else if (!item.isOut) {
                        view.findViewById(R.id.msg_sender_photo).setOnClickListener(ChatFragment.this.chatUserClickListener);
                        view.findViewById(R.id.msg_sender_photo).setOnLongClickListener(ChatFragment.this.chatUserLongClickListener);
                    }
                }
            }
            if (item.type != 6) {
                ViewGroup att = (ViewGroup) view.findViewById(R.id.msg_attachments);
                for (int i5 = 0; i5 < att.getChildCount(); i5++) {
                    View av = att.getChildAt(i5);
                    if (av.getTag() != null && (av.getTag() instanceof String)) {
                        Attachment.reuseView(av, av.getTag().toString());
                    }
                }
                boolean hasPhotos = false;
                att.removeAllViews();
                final ArrayList<Photo> photos = new ArrayList<>();
                ArrayList<AudioFile> audios = new ArrayList<>();
                int ph = 0;
                for (Attachment a : item.attachments) {
                    View v = a.getFullView(ChatFragment.this.getActivity());
                    att.addView(v);
                    if (a instanceof ThumbAttachment) {
                        hasPhotos = true;
                    }
                    if ((a instanceof PhotoAttachment) && !(a instanceof AlbumAttachment)) {
                        final int photoIdx = ph;
                        ph++;
                        photos.add(new Photo((PhotoAttachment) a));
                        v.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ChatFragment.MessagesAdapter.1
                            @Override // android.view.View.OnClickListener
                            public void onClick(View v2) {
                                Drawable d = ((ImageView) v2).getDrawable();
                                if (d != null && (d instanceof BitmapDrawable)) {
                                    PhotoViewerFragment.sharedThumb = ((BitmapDrawable) d).getBitmap();
                                }
                                Bundle args = new Bundle();
                                args.putParcelableArrayList("list", photos);
                                args.putInt("orientation", photoIdx);
                                args.putInt("position", photoIdx);
                                Navigate.to("PhotoViewerFragment", args, ChatFragment.this.getActivity(), true, -1, -1);
                            }
                        });
                    }
                    if (a instanceof AudioAttachment) {
                        audios.add(new AudioFile((AudioAttachment) a));
                    }
                    if (a instanceof VideoAttachment) {
                        ((VideoAttachment) a).referer = "messages";
                    }
                }
                if (audios.size() > 0) {
                    int i6 = 0;
                    for (Attachment a2 : item.attachments) {
                        if (a2 instanceof AudioAttachment) {
                            ((AudioAttachment) a2).playlistPos = i6;
                            ((AudioAttachment) a2).playlist = (AudioFile[]) audios.toArray(new AudioFile[0]);
                            ((AudioAttachment) a2).referer = "messages";
                            i6++;
                        }
                    }
                }
                boolean isSticker = false;
                int idx = 0;
                View stickerView = null;
                for (Parcelable parcelable : item.attachments) {
                    if (parcelable instanceof ImageAttachment) {
                        View av2 = ((ViewGroup) view.findViewById(R.id.msg_attachments)).getChildAt(idx);
                        String url = ((ImageAttachment) parcelable).getImageURL();
                        if (ChatFragment.this.imgLoader.isAlreadyLoaded(url)) {
                            ((ImageAttachment) parcelable).setImage(av2, ChatFragment.this.imgLoader.get(url), true);
                        } else {
                            ((ImageAttachment) parcelable).clearImage(av2);
                        }
                        if (parcelable instanceof StickerAttachment) {
                            stickerView = av2;
                            ((StickerAttachment) parcelable).setCallback(ChatFragment.this);
                        }
                        if (parcelable instanceof GiftAttachment) {
                            ((GiftAttachment) parcelable).setCallback(ChatFragment.this);
                        }
                    }
                    idx++;
                }
                if (item.type == 5) {
                    if (item.text != null) {
                        ((TextView) view.findViewById(R.id.msg_text)).setText(item.text);
                    } else {
                        ((TextView) view.findViewById(R.id.msg_text)).setText(TimeUtils.langDateDay(item.time));
                    }
                    att.setVisibility(item.attachments.size() > 0 ? 0 : 8);
                    for (int i7 = 0; i7 < att.getChildCount(); i7++) {
                        FlowLayout.LayoutParams lp = (FlowLayout.LayoutParams) att.getChildAt(i7).getLayoutParams();
                        lp.vertical_spacing = 0;
                        att.getChildAt(i7).setLayoutParams(lp);
                    }
                } else {
                    ((TextView) view.findViewById(R.id.msg_text)).setText(item.text);
                    ((TextView) view.findViewById(R.id.msg_text)).setMovementMethod(item.hasLinks ? LinkMovementMethod.getInstance() : null);
                    view.findViewById(R.id.msg_text).setFocusable(false);
                    ((TextView) view.findViewById(R.id.msg_time)).setText(TimeUtils.time(item.time));
                    if (item.isOut) {
                        if (item.time > 0) {
                            if (item.msgId < 0 && !item.isFailed) {
                                view.findViewById(R.id.msg_time).setVisibility(8);
                                view.findViewById(R.id.msg_failed).setVisibility(8);
                                view.findViewById(R.id.msg_progress).setVisibility(0);
                            } else if (!item.isFailed) {
                                view.findViewById(R.id.msg_time).setVisibility(0);
                                view.findViewById(R.id.msg_failed).setVisibility(8);
                                view.findViewById(R.id.msg_progress).setVisibility(8);
                            } else {
                                view.findViewById(R.id.msg_time).setVisibility(8);
                                view.findViewById(R.id.msg_failed).setVisibility(0);
                                view.findViewById(R.id.msg_progress).setVisibility(8);
                            }
                        } else {
                            view.findViewById(R.id.msg_time).setVisibility(4);
                            view.findViewById(R.id.msg_failed).setVisibility(8);
                            view.findViewById(R.id.msg_progress).setVisibility(8);
                        }
                    } else {
                        view.findViewById(R.id.msg_time).setVisibility((item.time <= 0 || !(item.type == 4 || item.type == 1)) ? 4 : 0);
                    }
                    ViewGroup.MarginLayoutParams ap = (ViewGroup.MarginLayoutParams) att.getLayoutParams();
                    ap.topMargin = (hasPhotos && item.text.length() == 0) ? 0 : Global.scale(3.0f);
                    view.findViewById(R.id.msg_text).setVisibility(item.text.length() > 0 ? 0 : 8);
                    if (!item.isOut) {
                        view.findViewById(R.id.msg_sender_photo).setTag(Integer.valueOf(item.msgId));
                    }
                    for (Image img : item.images) {
                        if (ChatFragment.this.imgLoader.isAlreadyLoaded(img.url)) {
                            ((ImageView) view.findViewById(img.viewId)).setImageBitmap(ChatFragment.this.imgLoader.get(img.url));
                        } else {
                            ((ImageView) view.findViewById(img.viewId)).setImageResource(R.drawable.user_placeholder_chat);
                        }
                    }
                    if (item.attachments.size() == 1 && (item.attachments.get(0) instanceof StickerAttachment)) {
                        isSticker = true;
                    }
                    view.setBackgroundColor(item.readState ? 0 : -2694936);
                    boolean noMessage = TextUtils.isEmpty(item.text);
                    int padTop = Global.scale(4.0f);
                    int padBtm = Global.scale(4.0f);
                    int wrapPadBtm = -1;
                    if (item.isOut) {
                        bgRes = ChatFragment.this.isSelected(item.msgId) ? R.drawable.bg_msg_out_full_active : R.drawable.bg_msg_out_full;
                        switch (item.type) {
                            case 2:
                                bgRes = ChatFragment.this.isSelected(item.msgId) ? R.drawable.bg_msg_out_top_active : R.drawable.bg_msg_out_top;
                                padBtm = 0;
                                wrapPadBtm = item.fwdLevel == 0 ? Global.scale(5.0f) : 0;
                                break;
                            case 3:
                                bgRes = ChatFragment.this.isSelected(item.msgId) ? R.drawable.bg_msg_out_mid_active : R.drawable.bg_msg_out_mid;
                                padBtm = 0;
                                padTop = 0;
                                break;
                            case 4:
                                bgRes = ChatFragment.this.isSelected(item.msgId) ? R.drawable.bg_msg_out_bottom_active : R.drawable.bg_msg_out_bottom;
                                padTop = 0;
                                break;
                            case 7:
                                View viewFindViewById = view.findViewById(R.id.msg_attachments_wrapper);
                                if (!noMessage) {
                                    i3 = ChatFragment.this.isSelected(item.msgId) ? R.drawable.bg_msg_out_top_active : R.drawable.bg_msg_out_top_gift;
                                } else {
                                    i3 = ChatFragment.this.isSelected(item.msgId) ? R.drawable.bg_msg_out_full_active : R.drawable.bg_msg_out_full_gift;
                                }
                                viewFindViewById.setBackgroundResource(i3);
                                View textView = view.findViewById(R.id.msg_text);
                                int left = textView.getPaddingLeft();
                                int top = textView.getPaddingTop();
                                int right = textView.getPaddingRight();
                                int bottom = textView.getPaddingBottom();
                                if (noMessage) {
                                    i4 = 0;
                                } else {
                                    i4 = ChatFragment.this.isSelected(item.msgId) ? R.drawable.bg_msg_out_bottom_active : R.drawable.bg_msg_out_bottom_gift;
                                }
                                textView.setBackgroundResource(i4);
                                textView.setPadding(left, top, right, bottom);
                                bgRes = android.R.color.transparent;
                                break;
                        }
                    } else {
                        bgRes = ChatFragment.this.isSelected(item.msgId) ? R.drawable.bg_msg_in_full_active : R.drawable.bg_msg_in_full;
                        switch (item.type) {
                            case 2:
                                bgRes = ChatFragment.this.isSelected(item.msgId) ? R.drawable.bg_msg_in_top_active : R.drawable.bg_msg_in_top;
                                padBtm = 0;
                                wrapPadBtm = item.fwdLevel == 0 ? Global.scale(5.0f) : 0;
                                break;
                            case 3:
                                bgRes = ChatFragment.this.isSelected(item.msgId) ? R.drawable.bg_msg_in_mid_active : R.drawable.bg_msg_in_mid;
                                padBtm = 0;
                                padTop = 0;
                                break;
                            case 4:
                                bgRes = ChatFragment.this.isSelected(item.msgId) ? R.drawable.bg_msg_in_bottom_active : R.drawable.bg_msg_in_bottom;
                                padTop = 0;
                                break;
                            case 7:
                                View viewFindViewById2 = view.findViewById(R.id.msg_attachments_wrapper);
                                if (!noMessage) {
                                    i = ChatFragment.this.isSelected(item.msgId) ? R.drawable.bg_msg_in_top_active : R.drawable.bg_msg_in_top_gift;
                                } else {
                                    i = ChatFragment.this.isSelected(item.msgId) ? R.drawable.bg_msg_in_full_active : R.drawable.bg_msg_in_full_gift;
                                }
                                viewFindViewById2.setBackgroundResource(i);
                                View textView2 = view.findViewById(R.id.msg_text);
                                int left2 = textView2.getPaddingLeft();
                                int top2 = textView2.getPaddingTop();
                                int right2 = textView2.getPaddingRight();
                                int bottom2 = textView2.getPaddingBottom();
                                if (noMessage) {
                                    i2 = 0;
                                } else {
                                    i2 = ChatFragment.this.isSelected(item.msgId) ? R.drawable.bg_msg_in_bottom_active : R.drawable.bg_msg_in_bottom_gift;
                                }
                                textView2.setBackgroundResource(i2);
                                textView2.setPadding(left2, top2, right2, bottom2);
                                bgRes = android.R.color.transparent;
                                break;
                        }
                    }
                    View wrap = view.findViewById(R.id.msg_wrap);
                    wrap.setBackgroundResource(bgRes);
                    int paddingLeft = wrap.getPaddingLeft();
                    int paddingTop = wrap.getPaddingTop();
                    int paddingRight = wrap.getPaddingRight();
                    if (wrapPadBtm == -1) {
                        wrapPadBtm = wrap.getPaddingBottom();
                    }
                    wrap.setPadding(paddingLeft, paddingTop, paddingRight, wrapPadBtm);
                    view.setPadding(0, padTop, 0, padBtm);
                    LinearLayout.LayoutParams lp2 = (LinearLayout.LayoutParams) view.findViewById(R.id.msg_wrap).getLayoutParams();
                    lp2.weight = (item.type == 1 || item.type == 7) ? 0.0f : 1.0f;
                    view.findViewById(R.id.msg_wrap).setLayoutParams(lp2);
                    if (isSticker && item.fwdLevel == 0) {
                        view.findViewById(R.id.msg_wrap).setBackgroundDrawable(new ColorDrawable(0));
                        if (ChatFragment.this.isSelected(item.msgId)) {
                            ((ImageView) stickerView).setColorFilter(855638016);
                        } else {
                            ((ImageView) stickerView).setColorFilter(0);
                        }
                    }
                    if (item.fwdLevel > 0) {
                        ((TextView) view.findViewById(R.id.msg_fwd_name)).setText(item.fwdName);
                        ((TextView) view.findViewById(R.id.msg_fwd_time)).setText(TimeUtils.langDate(item.fwdTime));
                        ((FwdMessageLevelView) view.findViewById(R.id.msg_fwd_level)).setLevel(item.fwdLevel);
                        view.findViewById(R.id.msg_fwd_wrap).setTag(Integer.valueOf(item.fwdUid));
                        view.findViewById(R.id.msg_fwd_wrap).setOnClickListener(ChatFragment.this.fwdProfileClickListener);
                        RelativeLayout.LayoutParams fp = (RelativeLayout.LayoutParams) view.findViewById(R.id.msg_fwd_level).getLayoutParams();
                        if (item.type == 4) {
                            fp.topMargin = 0;
                            fp.bottomMargin = Global.scale(3.0f);
                        } else if (item.type == 2) {
                            fp.topMargin = Global.scale(3.0f);
                            fp.bottomMargin = 0;
                        } else if (item.type == 1) {
                            fp.topMargin = Global.scale(3.0f);
                            fp.bottomMargin = Global.scale(3.0f);
                        } else if (item.type == 3 && position > 0) {
                            ListItem prevItem = (ListItem) ChatFragment.this.items.get(position - 1);
                            if (prevItem.fwdLevel == 0) {
                                fp.bottomMargin = 0;
                                fp.topMargin = Global.scale(3.0f);
                            } else {
                                fp.topMargin = 0;
                                fp.bottomMargin = 0;
                            }
                        }
                        view.findViewById(R.id.msg_fwd_level).setLayoutParams(fp);
                        RelativeLayout.LayoutParams fp2 = (RelativeLayout.LayoutParams) view.findViewById(R.id.msg_fwd_wrap).getLayoutParams();
                        fp2.topMargin = fp.topMargin;
                        view.findViewById(R.id.msg_fwd_wrap).setLayoutParams(fp2);
                    }
                    if (!item.isOut && ChatFragment.this.peer > 2000000000) {
                        view.findViewById(R.id.msg_sender_photo).setVisibility((item.type == 4 || item.type == 1) ? 0 : 4);
                    }
                    if (view.findViewById(R.id.msg_wrap) != null) {
                        view.findViewById(R.id.msg_wrap).setEnabled(ChatFragment.this.actionMode == null);
                    }
                }
            }
            return view;
        }
    }

    private class MessagesImagesAdapter implements ListImageLoaderAdapter {
        private MessagesImagesAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return ChatFragment.this.items.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            int count = ((ListItem) ChatFragment.this.items.get(item)).images.size();
            for (Attachment att : ((ListItem) ChatFragment.this.items.get(item)).attachments) {
                if (att instanceof ImageAttachment) {
                    count++;
                }
            }
            return count;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            int i = 0;
            for (Image img : ((ListItem) ChatFragment.this.items.get(item)).images) {
                if (i == image) {
                    return img.url;
                }
                i++;
            }
            int image2 = image - ((ListItem) ChatFragment.this.items.get(item)).images.size();
            int imgindex = 0;
            for (Parcelable parcelable : ((ListItem) ChatFragment.this.items.get(item)).attachments) {
                if (parcelable instanceof ImageAttachment) {
                    if (imgindex == image2) {
                        return ((ImageAttachment) parcelable).getImageURL();
                    }
                    imgindex++;
                }
            }
            return null;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int _image, Bitmap bitmap) {
            int _item = item + ChatFragment.this.list.getHeaderViewsCount();
            if (_item >= ChatFragment.this.list.getFirstVisiblePosition() && _item <= ChatFragment.this.list.getLastVisiblePosition()) {
                View view = ChatFragment.this.list.getChildAt(_item - ChatFragment.this.list.getFirstVisiblePosition());
                int i = 0;
                try {
                    for (Image img : ((ListItem) ChatFragment.this.items.get(item)).images) {
                        if (i == _image) {
                            ((ImageView) view.findViewById(img.viewId)).setImageBitmap(bitmap);
                            return;
                        }
                        i++;
                    }
                    int image = _image - ((ListItem) ChatFragment.this.items.get(item)).images.size();
                    int imgindex = 0;
                    int index = 0;
                    for (Parcelable parcelable : ((ListItem) ChatFragment.this.items.get(item)).attachments) {
                        if (parcelable instanceof ImageAttachment) {
                            if (imgindex == image) {
                                View av = ((ViewGroup) view.findViewById(R.id.msg_attachments)).getChildAt(index);
                                ((ImageAttachment) parcelable).setImage(av, bitmap, false);
                            }
                            imgindex++;
                        }
                        index++;
                    }
                } catch (Exception x) {
                    Log.w("vk", x);
                }
            }
        }
    }

    private class ListItem {
        static final int TYPE_BOTTOM = 4;
        static final int TYPE_FULL = 1;
        static final int TYPE_GIFT = 7;
        static final int TYPE_MIDDLE = 3;
        static final int TYPE_SERVICE = 5;
        static final int TYPE_TOP = 2;
        static final int TYPE_UNREAD_SEPARATOR = 6;
        ArrayList<Attachment> attachments;
        int fwdLevel;
        String fwdName;
        int fwdTime;
        int fwdUid;
        boolean hasLinks;
        ArrayList<Image> images;
        boolean isFailed;
        boolean isOut;
        int msgId;
        boolean readState;
        CharSequence text;
        int time;
        int type;

        private ListItem() {
        }
    }

    private class Image {
        String url;
        int viewId;

        private Image() {
        }
    }

    @Override // com.vkontakte.android.fragments.BackListener
    public boolean onBackPressed() {
        if (!this.emojiPopup.isShowing()) {
            return false;
        }
        hideEmojiPopup();
        return true;
    }
}
