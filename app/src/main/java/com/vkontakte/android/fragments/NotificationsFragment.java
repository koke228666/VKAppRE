package com.vkontakte.android.fragments;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Looper;
import android.os.Parcelable;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.TextView;
import com.facebook.AppEventsConstants;
import com.vkontakte.android.Attachment;
import com.vkontakte.android.ImageAttachment;
import com.vkontakte.android.Log;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.NotificationEntry;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.notifications.NotificationsGet;
import com.vkontakte.android.ui.PhotoStripView;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class NotificationsFragment extends PreloadingListFragment<NotificationEntry> {
    private static final int ID_REPLY_OVERLAY_ICON = 500;
    private NotificationsAdapter adapter;
    private View.OnClickListener entryClickListener;
    private String from;
    private String[][][] langInfo;
    private int offset;
    private PhotoStripView.OnPhotoClickListener photoStripClickListener;
    private View.OnClickListener profileClickListener;

    public NotificationsFragment() {
        super(20);
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        this.langInfo = new String[][][]{new String[][]{getResources().getStringArray(R.array.ntf_like_m), getResources().getStringArray(R.array.ntf_like_f), getResources().getStringArray(R.array.ntf_like_x)}, new String[][]{getResources().getStringArray(R.array.ntf_rt_m), getResources().getStringArray(R.array.ntf_rt_f), getResources().getStringArray(R.array.ntf_rt_x)}, new String[][]{getResources().getStringArray(R.array.ntf_follow_m), getResources().getStringArray(R.array.ntf_follow_f), getResources().getStringArray(R.array.ntf_follow_x)}, new String[][]{getResources().getStringArray(R.array.ntf_accepted_m), getResources().getStringArray(R.array.ntf_accepted_f), getResources().getStringArray(R.array.ntf_accepted_x)}};
        this.profileClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.NotificationsFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Object tag = v.getTag();
                if (tag != null && (tag instanceof Integer)) {
                    Bundle args = new Bundle();
                    args.putInt("id", ((Integer) tag).intValue());
                    Navigate.to("ProfileFragment", args, NotificationsFragment.this.getActivity());
                }
            }
        };
        this.entryClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.NotificationsFragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Object tag = v.getTag();
                if (tag != null && (tag instanceof Integer)) {
                    NewsEntry e = ((NotificationEntry) NotificationsFragment.this.data.get(((Integer) tag).intValue())).parent;
                    if (e.type == 5 && ((NotificationEntry) NotificationsFragment.this.data.get(((Integer) tag).intValue())).ppost != null) {
                        e = ((NotificationEntry) NotificationsFragment.this.data.get(((Integer) tag).intValue())).ppost;
                    }
                    Log.i("vk", "Entry = " + e);
                    if (e != null) {
                        if (e.type == 4) {
                            Bundle args = new Bundle();
                            args.putCharSequence("title", e.text);
                            args.putInt("gid", -e.ownerID);
                            args.putInt("tid", e.postID);
                            args.putInt("offset", e.numComments - (e.numComments % 20));
                            Navigate.to("BoardTopicViewFragment", args, NotificationsFragment.this.getActivity());
                            return;
                        }
                        Bundle args2 = new Bundle();
                        args2.putParcelable("entry", e);
                        Navigate.to("PostViewFragment", args2, NotificationsFragment.this.getActivity());
                    }
                }
            }
        };
        this.photoStripClickListener = new PhotoStripView.OnPhotoClickListener() { // from class: com.vkontakte.android.fragments.NotificationsFragment.3
            @Override // com.vkontakte.android.ui.PhotoStripView.OnPhotoClickListener
            public void onPhotoClick(PhotoStripView view, int index) {
                List<UserProfile> list = (List) view.getTag();
                Bundle args = new Bundle();
                args.putInt("id", list.get(index).uid);
                Navigate.to("ProfileFragment", args, NotificationsFragment.this.getActivity());
            }
        };
        super.onAttach(act);
        setHasOptionsMenu(true);
        act.getSharedPreferences(null, 0).edit().remove("like_notifications").commit();
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        final boolean fromCache = this.data.size() == 0 && LongPollService.numNotifications == 0 && !this.refreshing;
        this.currentRequest = new NotificationsGet(offset == 0 ? "" : this.from, count, fromCache).setCallback(new SimpleCallback<NotificationsGet.Result>(this) { // from class: com.vkontakte.android.fragments.NotificationsFragment.4
            @Override // com.vkontakte.android.api.Callback
            public void success(NotificationsGet.Result r) {
                boolean more = (r.newFrom == null || r.newFrom.length() <= 0 || AppEventsConstants.EVENT_PARAM_VALUE_NO.equals(r.newFrom)) ? false : true;
                NotificationsFragment.this.from = r.newFrom;
                NotificationsFragment.this.onDataLoaded(r.n, more);
                LongPollService.numNotifications = 0;
                VKApplication.context.sendBroadcast(new Intent(LongPollService.ACTION_COUNTERS_UPDATED));
                if (NotificationsFragment.this.getActivity() != null) {
                    NotificationsFragment.this.getActivity().invalidateOptionsMenu();
                }
                if (fromCache) {
                    NotificationsFragment.this.refresh();
                }
            }
        }).exec(Looper.getMainLooper());
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.replies, menu);
    }

    @Override // android.app.Fragment, com.vkontakte.android.ui.FABHelper.OnOptionItemSelectedListener
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() != R.id.filter) {
            return false;
        }
        showFilter();
        return true;
    }

    private void showFilter() {
        String[] opts = {getString(R.string.wall), getString(R.string.mentions), getString(R.string.comments), getString(R.string.likes), getString(R.string.reposts), getString(R.string.followers)};
        String[] _setting = getActivity().getSharedPreferences(null, 0).getString("notifications_filter", "wall,mentions,comments,likes,reposts,followers|friends").split(",");
        ArrayList<String> setting = new ArrayList<>();
        for (String s : _setting) {
            setting.add(s);
        }
        final String[] optsVals = {"wall", "mentions", "comments", "likes", "reposts", "followers|friends"};
        final boolean[] vals = new boolean[optsVals.length];
        for (int i = 0; i < vals.length; i++) {
            vals[i] = setting.contains(optsVals[i]);
        }
        new VKAlertDialog.Builder(getActivity()).setTitle(R.string.filter).setMultiChoiceItems(opts, vals, new DialogInterface.OnMultiChoiceClickListener() { // from class: com.vkontakte.android.fragments.NotificationsFragment.6
            @Override // android.content.DialogInterface.OnMultiChoiceClickListener
            public void onClick(DialogInterface dialog, int which, boolean isChecked) {
                vals[which] = isChecked;
            }
        }).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.NotificationsFragment.5
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                ArrayList<String> sett = new ArrayList<>();
                for (int i2 = 0; i2 < vals.length; i2++) {
                    if (vals[i2]) {
                        sett.add(optsVals[i2]);
                    }
                }
                NotificationsFragment.this.getActivity().getSharedPreferences(null, 0).edit().putString("notifications_filter", TextUtils.join(",", sett)).commit();
                NotificationsFragment.this.reload();
            }
        }).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).show();
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment, android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle state) {
        View view = super.onCreateView(inflater, parent, state);
        view.setBackgroundColor(getResources().getColor(R.color.cards_bg));
        this.list.setDividerHeight(0);
        this.list.setSelector(new ColorDrawable(0));
        return view;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        if (this.adapter == null) {
            this.adapter = new NotificationsAdapter();
        }
        return this.adapter;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListImageLoaderAdapter getImageLoaderAdapter() {
        return new NotificationsImagesAdapter();
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected String getEmptyText() {
        return getString(R.string.no_replies);
    }

    /* JADX WARN: Type inference incomplete: some casts might be missing */
    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
        int headerViewsCount = i - this.list.getHeaderViewsCount();
        if (headerViewsCount >= 0 && headerViewsCount < this.data.size()) {
            NotificationEntry notificationEntry = (NotificationEntry) this.data.get(headerViewsCount);
            if (notificationEntry.feedbackType == 6) {
                ArrayList arrayList = (ArrayList) notificationEntry.extra;
                this.data.remove(notificationEntry);
                this.data.addAll(headerViewsCount, arrayList);
                updateList();
                return;
            }
            NewsEntry newsEntry = (notificationEntry.parentType == 1 || notificationEntry.ppost == null) ? notificationEntry.parent : notificationEntry.ppost;
            if (newsEntry == null) {
                Bundle bundle = new Bundle();
                bundle.putInt("id", notificationEntry.users.get(0).uid);
                Navigate.to("ProfileFragment", bundle, getActivity());
                return;
            }
            if (newsEntry.type == 4) {
                Bundle bundle2 = new Bundle();
                bundle2.putCharSequence("title", newsEntry.text);
                bundle2.putInt("gid", -newsEntry.ownerID);
                bundle2.putInt("tid", newsEntry.postID);
                bundle2.putInt("offset", newsEntry.numComments - (newsEntry.numComments % 20));
                Navigate.to("BoardTopicViewFragment", bundle2, getActivity());
                return;
            }
            Bundle bundle3 = new Bundle();
            bundle3.putParcelable("entry", newsEntry);
            if (notificationEntry.parentType == 4) {
                bundle3.putInt("comment", notificationEntry.parent.postID);
            }
            if (notificationEntry.feedbackType == 3) {
                bundle3.putInt("comment", notificationEntry.commentID);
            }
            Navigate.to("PostViewFragment", bundle3, getActivity());
        }
    }

    private class NotificationsAdapter extends BaseAdapter {
        private NotificationsAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return NotificationsFragment.this.data.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return position;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getViewTypeCount() {
            return 10;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getItemViewType(int pos) {
            switch (((NotificationEntry) NotificationsFragment.this.data.get(pos)).feedbackType) {
                case 1:
                case 4:
                    return 1;
                case 2:
                    return 2;
                case 3:
                    return 0;
                case 5:
                    return 3;
                case 6:
                    return 4;
                default:
                    return 5;
            }
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean isEnabled(int pos) {
            return (((NotificationEntry) NotificationsFragment.this.data.get(pos)).feedbackType == 5 || ((NotificationEntry) NotificationsFragment.this.data.get(pos)).action == 3) ? false : true;
        }

        /* JADX WARN: Removed duplicated region for block: B:141:0x070d A[Catch: Exception -> 0x0096, TryCatch #1 {Exception -> 0x0096, blocks: (B:3:0x0002, B:8:0x0029, B:13:0x00a3, B:16:0x00b1, B:17:0x00b9, B:19:0x00f7, B:20:0x0165, B:21:0x017a, B:24:0x0189, B:25:0x01e9, B:27:0x0227, B:28:0x0248, B:29:0x025d, B:34:0x026f, B:35:0x0281, B:36:0x0287, B:37:0x028a, B:39:0x0296, B:42:0x02a4, B:44:0x02aa, B:47:0x02b2, B:49:0x02bf, B:52:0x02c7, B:53:0x02ce, B:54:0x02de, B:56:0x02e4, B:58:0x02f0, B:60:0x02f8, B:61:0x0301, B:63:0x0307, B:65:0x0323, B:67:0x0330, B:69:0x0336, B:70:0x033f, B:72:0x034b, B:73:0x035a, B:75:0x0360, B:85:0x03f2, B:88:0x0416, B:90:0x042e, B:277:0x0d30, B:281:0x0d4a, B:280:0x0d3e, B:276:0x0d24, B:95:0x0456, B:98:0x0464, B:77:0x0366, B:79:0x0374, B:80:0x03d7, B:83:0x03e0, B:270:0x0d05, B:249:0x0c58, B:251:0x0c77, B:252:0x0c94, B:234:0x0b36, B:235:0x0b60, B:237:0x0b6e, B:239:0x0b9c, B:240:0x0bc6, B:242:0x0be2, B:243:0x0c0c, B:245:0x0c1a, B:246:0x0c44, B:253:0x0ca0, B:255:0x0cac, B:257:0x0cb2, B:259:0x0cbe, B:261:0x0cc4, B:262:0x0ccd, B:264:0x0cd3, B:265:0x0cdc, B:267:0x0ce2, B:269:0x0cfa, B:99:0x0470, B:100:0x047c, B:102:0x0488, B:178:0x08c7, B:180:0x08d3, B:186:0x08e9, B:188:0x08f1, B:189:0x0916, B:191:0x0952, B:192:0x097c, B:194:0x0988, B:196:0x09a4, B:211:0x0a61, B:214:0x0a7d, B:197:0x09ce, B:198:0x09ea, B:200:0x09f0, B:202:0x09fc, B:204:0x0a16, B:216:0x0a86, B:205:0x0a39, B:217:0x0a90, B:218:0x0aac, B:220:0x0ab2, B:222:0x0abe, B:224:0x0ad8, B:226:0x0afe, B:225:0x0afb, B:206:0x0a3c, B:209:0x0a58, B:182:0x08d9, B:229:0x0b0e, B:105:0x0496, B:106:0x04d7, B:108:0x0526, B:109:0x05bb, B:110:0x05c2, B:111:0x05c5, B:112:0x05c9, B:115:0x05d4, B:118:0x05e9, B:120:0x0621, B:125:0x0661, B:128:0x0690, B:129:0x069f, B:131:0x06a5, B:133:0x06ad, B:135:0x06c5, B:136:0x06e2, B:137:0x06f3, B:173:0x0875, B:174:0x0881, B:176:0x0899, B:177:0x08ba, B:139:0x06fd, B:141:0x070d, B:143:0x0728, B:144:0x0731, B:146:0x0760, B:147:0x0796, B:122:0x062d, B:124:0x0639, B:158:0x07e9, B:161:0x07f9, B:163:0x0805, B:165:0x0815, B:166:0x0829, B:168:0x0835, B:170:0x0845, B:171:0x0859, B:148:0x07a3, B:149:0x07b0, B:150:0x07bd, B:151:0x07ca), top: B:287:0x0002 }] */
        /* JADX WARN: Removed duplicated region for block: B:143:0x0728 A[Catch: Exception -> 0x0096, TryCatch #1 {Exception -> 0x0096, blocks: (B:3:0x0002, B:8:0x0029, B:13:0x00a3, B:16:0x00b1, B:17:0x00b9, B:19:0x00f7, B:20:0x0165, B:21:0x017a, B:24:0x0189, B:25:0x01e9, B:27:0x0227, B:28:0x0248, B:29:0x025d, B:34:0x026f, B:35:0x0281, B:36:0x0287, B:37:0x028a, B:39:0x0296, B:42:0x02a4, B:44:0x02aa, B:47:0x02b2, B:49:0x02bf, B:52:0x02c7, B:53:0x02ce, B:54:0x02de, B:56:0x02e4, B:58:0x02f0, B:60:0x02f8, B:61:0x0301, B:63:0x0307, B:65:0x0323, B:67:0x0330, B:69:0x0336, B:70:0x033f, B:72:0x034b, B:73:0x035a, B:75:0x0360, B:85:0x03f2, B:88:0x0416, B:90:0x042e, B:277:0x0d30, B:281:0x0d4a, B:280:0x0d3e, B:276:0x0d24, B:95:0x0456, B:98:0x0464, B:77:0x0366, B:79:0x0374, B:80:0x03d7, B:83:0x03e0, B:270:0x0d05, B:249:0x0c58, B:251:0x0c77, B:252:0x0c94, B:234:0x0b36, B:235:0x0b60, B:237:0x0b6e, B:239:0x0b9c, B:240:0x0bc6, B:242:0x0be2, B:243:0x0c0c, B:245:0x0c1a, B:246:0x0c44, B:253:0x0ca0, B:255:0x0cac, B:257:0x0cb2, B:259:0x0cbe, B:261:0x0cc4, B:262:0x0ccd, B:264:0x0cd3, B:265:0x0cdc, B:267:0x0ce2, B:269:0x0cfa, B:99:0x0470, B:100:0x047c, B:102:0x0488, B:178:0x08c7, B:180:0x08d3, B:186:0x08e9, B:188:0x08f1, B:189:0x0916, B:191:0x0952, B:192:0x097c, B:194:0x0988, B:196:0x09a4, B:211:0x0a61, B:214:0x0a7d, B:197:0x09ce, B:198:0x09ea, B:200:0x09f0, B:202:0x09fc, B:204:0x0a16, B:216:0x0a86, B:205:0x0a39, B:217:0x0a90, B:218:0x0aac, B:220:0x0ab2, B:222:0x0abe, B:224:0x0ad8, B:226:0x0afe, B:225:0x0afb, B:206:0x0a3c, B:209:0x0a58, B:182:0x08d9, B:229:0x0b0e, B:105:0x0496, B:106:0x04d7, B:108:0x0526, B:109:0x05bb, B:110:0x05c2, B:111:0x05c5, B:112:0x05c9, B:115:0x05d4, B:118:0x05e9, B:120:0x0621, B:125:0x0661, B:128:0x0690, B:129:0x069f, B:131:0x06a5, B:133:0x06ad, B:135:0x06c5, B:136:0x06e2, B:137:0x06f3, B:173:0x0875, B:174:0x0881, B:176:0x0899, B:177:0x08ba, B:139:0x06fd, B:141:0x070d, B:143:0x0728, B:144:0x0731, B:146:0x0760, B:147:0x0796, B:122:0x062d, B:124:0x0639, B:158:0x07e9, B:161:0x07f9, B:163:0x0805, B:165:0x0815, B:166:0x0829, B:168:0x0835, B:170:0x0845, B:171:0x0859, B:148:0x07a3, B:149:0x07b0, B:150:0x07bd, B:151:0x07ca), top: B:287:0x0002 }] */
        /* JADX WARN: Removed duplicated region for block: B:146:0x0760 A[Catch: Exception -> 0x0096, TryCatch #1 {Exception -> 0x0096, blocks: (B:3:0x0002, B:8:0x0029, B:13:0x00a3, B:16:0x00b1, B:17:0x00b9, B:19:0x00f7, B:20:0x0165, B:21:0x017a, B:24:0x0189, B:25:0x01e9, B:27:0x0227, B:28:0x0248, B:29:0x025d, B:34:0x026f, B:35:0x0281, B:36:0x0287, B:37:0x028a, B:39:0x0296, B:42:0x02a4, B:44:0x02aa, B:47:0x02b2, B:49:0x02bf, B:52:0x02c7, B:53:0x02ce, B:54:0x02de, B:56:0x02e4, B:58:0x02f0, B:60:0x02f8, B:61:0x0301, B:63:0x0307, B:65:0x0323, B:67:0x0330, B:69:0x0336, B:70:0x033f, B:72:0x034b, B:73:0x035a, B:75:0x0360, B:85:0x03f2, B:88:0x0416, B:90:0x042e, B:277:0x0d30, B:281:0x0d4a, B:280:0x0d3e, B:276:0x0d24, B:95:0x0456, B:98:0x0464, B:77:0x0366, B:79:0x0374, B:80:0x03d7, B:83:0x03e0, B:270:0x0d05, B:249:0x0c58, B:251:0x0c77, B:252:0x0c94, B:234:0x0b36, B:235:0x0b60, B:237:0x0b6e, B:239:0x0b9c, B:240:0x0bc6, B:242:0x0be2, B:243:0x0c0c, B:245:0x0c1a, B:246:0x0c44, B:253:0x0ca0, B:255:0x0cac, B:257:0x0cb2, B:259:0x0cbe, B:261:0x0cc4, B:262:0x0ccd, B:264:0x0cd3, B:265:0x0cdc, B:267:0x0ce2, B:269:0x0cfa, B:99:0x0470, B:100:0x047c, B:102:0x0488, B:178:0x08c7, B:180:0x08d3, B:186:0x08e9, B:188:0x08f1, B:189:0x0916, B:191:0x0952, B:192:0x097c, B:194:0x0988, B:196:0x09a4, B:211:0x0a61, B:214:0x0a7d, B:197:0x09ce, B:198:0x09ea, B:200:0x09f0, B:202:0x09fc, B:204:0x0a16, B:216:0x0a86, B:205:0x0a39, B:217:0x0a90, B:218:0x0aac, B:220:0x0ab2, B:222:0x0abe, B:224:0x0ad8, B:226:0x0afe, B:225:0x0afb, B:206:0x0a3c, B:209:0x0a58, B:182:0x08d9, B:229:0x0b0e, B:105:0x0496, B:106:0x04d7, B:108:0x0526, B:109:0x05bb, B:110:0x05c2, B:111:0x05c5, B:112:0x05c9, B:115:0x05d4, B:118:0x05e9, B:120:0x0621, B:125:0x0661, B:128:0x0690, B:129:0x069f, B:131:0x06a5, B:133:0x06ad, B:135:0x06c5, B:136:0x06e2, B:137:0x06f3, B:173:0x0875, B:174:0x0881, B:176:0x0899, B:177:0x08ba, B:139:0x06fd, B:141:0x070d, B:143:0x0728, B:144:0x0731, B:146:0x0760, B:147:0x0796, B:122:0x062d, B:124:0x0639, B:158:0x07e9, B:161:0x07f9, B:163:0x0805, B:165:0x0815, B:166:0x0829, B:168:0x0835, B:170:0x0845, B:171:0x0859, B:148:0x07a3, B:149:0x07b0, B:150:0x07bd, B:151:0x07ca), top: B:287:0x0002 }] */
        @Override // android.widget.Adapter
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public android.view.View getView(int r44, android.view.View r45, android.view.ViewGroup r46) {
            /*
                Method dump skipped, instruction units count: 3462
                To view this dump change 'Code comments level' option to 'DEBUG'
            */
            throw new UnsupportedOperationException("Method not decompiled: com.vkontakte.android.fragments.NotificationsFragment.NotificationsAdapter.getView(int, android.view.View, android.view.ViewGroup):android.view.View");
        }
    }

    private static class ViewHolder {
        ImageView actionIcon;
        TextView info;
        TextView link;
        TextView name;
        PhotoStripView photoStrip;
        ImageView postPhoto;
        TextView text;
        ImageView userPhoto;

        public ViewHolder(View v) {
            this.userPhoto = (ImageView) v.findViewById(R.id.nc_user_photo);
            this.postPhoto = (ImageView) v.findViewById(R.id.nc_post_photo);
            this.actionIcon = (ImageView) v.findViewById(R.id.nc_action_icon);
            this.name = (TextView) v.findViewById(R.id.nc_user_name);
            this.text = (TextView) v.findViewById(R.id.nc_comment_text);
            this.info = (TextView) v.findViewById(R.id.nc_info);
            this.link = (TextView) v.findViewById(R.id.nc_link);
            this.photoStrip = (PhotoStripView) v.findViewById(R.id.nc_user_image1);
        }
    }

    private class NotificationsImagesAdapter implements ListImageLoaderAdapter {
        private NotificationsImagesAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return NotificationsFragment.this.data.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            NotificationEntry e = (NotificationEntry) NotificationsFragment.this.data.get(item);
            if (e.feedbackType == 5) {
                return 0;
            }
            if (e.feedbackType != 2) {
                String postphoto = null;
                if (e.parent != null) {
                    Iterator<Attachment> it2 = e.parent.attachments.iterator();
                    while (true) {
                        if (!it2.hasNext()) {
                            break;
                        }
                        Parcelable parcelable = (Attachment) it2.next();
                        if (parcelable instanceof ImageAttachment) {
                            postphoto = ((ImageAttachment) parcelable).getImageURL();
                            break;
                        }
                    }
                }
                if (e.feedbackType == 3) {
                    return (postphoto != null ? 1 : 0) + 1;
                }
                if (e.feedbackType != 1 && e.feedbackType != 4) {
                    return 0;
                }
                return (postphoto != null ? 1 : 0) + Math.min(e.users.size(), 6);
            }
            int count = 1;
            for (Attachment att : e.parent.attachments) {
                if (att instanceof ImageAttachment) {
                    count++;
                }
            }
            for (Attachment att2 : e.parent.repostAttachments) {
                if (att2 instanceof ImageAttachment) {
                    count++;
                }
            }
            if (e.parent.flag(32)) {
                count++;
            }
            return count;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            NotificationEntry e = (NotificationEntry) NotificationsFragment.this.data.get(item);
            if (e.feedbackType == 3) {
                if (image == 0) {
                    return e.commentUser.photo;
                }
                if (image == 1) {
                    if (e.parent == null) {
                        return null;
                    }
                    for (Parcelable parcelable : e.parent.attachments) {
                        if (parcelable instanceof ImageAttachment) {
                            String postphoto = ((ImageAttachment) parcelable).getImageURL();
                            return postphoto;
                        }
                    }
                    return null;
                }
            }
            if (e.feedbackType == 1 || e.feedbackType == 4) {
                if (image == Math.min(e.users.size(), 6)) {
                    if (e.parent == null) {
                        return null;
                    }
                    for (Parcelable parcelable2 : e.parent.attachments) {
                        if (parcelable2 instanceof ImageAttachment) {
                            String postphoto2 = ((ImageAttachment) parcelable2).getImageURL();
                            return postphoto2;
                        }
                    }
                    return null;
                }
                return e.users.get(image).photo;
            }
            if (e.feedbackType == 2) {
                switch (image) {
                    case 0:
                        return e.parent.userPhotoURL;
                    case 1:
                        if (e.parent.flag(32)) {
                            return e.parent.retweetUserPhoto;
                        }
                    default:
                        if (e.parent.flag(32)) {
                            image--;
                        }
                        int image2 = image - 1;
                        int i = 0;
                        for (Parcelable parcelable3 : e.parent.repostAttachments) {
                            if (parcelable3 instanceof ImageAttachment) {
                                if (i == image2) {
                                    return ((ImageAttachment) parcelable3).getImageURL();
                                }
                                i++;
                            }
                        }
                        for (Parcelable parcelable4 : e.parent.attachments) {
                            if (parcelable4 instanceof ImageAttachment) {
                                if (i == image2) {
                                    return ((ImageAttachment) parcelable4).getImageURL();
                                }
                                i++;
                            }
                        }
                        break;
                }
            }
            return null;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int _item, int _image, Bitmap bitmap) {
            View v;
            View v2;
            if (NotificationsFragment.this.getActivity() != null && NotificationsFragment.this.list.getHeaderViewsCount() + _item >= NotificationsFragment.this.list.getFirstVisiblePosition() && NotificationsFragment.this.list.getHeaderViewsCount() + _item <= NotificationsFragment.this.list.getLastVisiblePosition()) {
                View view = NotificationsFragment.this.list.getChildAt((NotificationsFragment.this.list.getHeaderViewsCount() + _item) - NotificationsFragment.this.list.getFirstVisiblePosition());
                try {
                    NotificationEntry e = (NotificationEntry) NotificationsFragment.this.data.get(_item);
                    if (e.feedbackType == 3 && view != null) {
                        if (_image == 0 && (v2 = view.findViewById(R.id.nc_user_photo)) != null) {
                            ((ImageView) v2).setImageBitmap(bitmap);
                        }
                        if (_image == 1 && (v = view.findViewById(R.id.nc_post_photo)) != null) {
                            ((ImageView) v).setImageBitmap(bitmap);
                        }
                    }
                    if ((e.feedbackType == 1 || e.feedbackType == 4) && view != null) {
                        if (_image < Math.min(e.users.size(), 6)) {
                            if (_image == 0) {
                                ImageView v3 = (ImageView) view.findViewById(R.id.nc_user_photo);
                                if (v3 != null) {
                                    v3.setImageBitmap(bitmap);
                                }
                            } else {
                                PhotoStripView strip = (PhotoStripView) view.findViewById(R.id.nc_user_image1);
                                strip.setBitmap(_image - 1, bitmap);
                            }
                        } else {
                            View v4 = view.findViewById(R.id.nc_post_photo);
                            if (v4 != null) {
                                ((ImageView) v4).setImageBitmap(bitmap);
                            }
                        }
                    }
                    if (e.feedbackType == 2) {
                        int image = _image;
                        try {
                            if (image == 0) {
                                ((ImageView) view.findViewById(R.id.user_photo)).setImageBitmap(bitmap);
                                return;
                            }
                            if (image == 1 && e.parent.flag(32)) {
                                ((ImageView) view.findViewById(R.id.post_retweet_photo)).setImageBitmap(bitmap);
                                return;
                            }
                            if (e.parent.flag(32)) {
                                image--;
                            }
                            int image2 = image - 1;
                            int imgindex = 0;
                            int index = 0;
                            for (Parcelable parcelable : e.parent.repostAttachments) {
                                if (parcelable instanceof ImageAttachment) {
                                    if (imgindex == image2) {
                                        ((ImageAttachment) parcelable).setImage(((ViewGroup) view.findViewById(R.id.post_repost_attach_container)).getChildAt(index), bitmap, false);
                                    }
                                    imgindex++;
                                }
                                index++;
                            }
                            int index2 = 0;
                            for (Parcelable parcelable2 : e.parent.attachments) {
                                if (parcelable2 instanceof ImageAttachment) {
                                    if (imgindex == image2) {
                                        ((ImageAttachment) parcelable2).setImage(((ViewGroup) view.findViewById(R.id.post_attach_container)).getChildAt(index2), bitmap, false);
                                    }
                                    imgindex++;
                                }
                                index2++;
                            }
                        } catch (Exception e2) {
                        }
                    }
                } catch (Exception e3) {
                }
            }
        }
    }
}
