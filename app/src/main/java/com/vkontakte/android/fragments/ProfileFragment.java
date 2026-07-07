package com.vkontakte.android.fragments;

import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.view.ViewCompat;
import android.text.ClipboardManager;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.style.ImageSpan;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.RotateAnimation;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.TextView;
import android.widget.Toast;
import com.facebook.AppEventsConstants;
import com.facebook.android.Facebook;
import com.facebook.widget.FacebookDialog;
import com.google.android.gms.analytics.ecommerce.ProductAction;
import com.google.android.gms.appindexing.AppIndex;
import com.google.android.gms.appindexing.AppIndexApi;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.plus.PlusShare;
import com.vkontakte.android.ActivityUtils;
import com.vkontakte.android.AudioFile;
import com.vkontakte.android.AudioPlayerService;
import com.vkontakte.android.Auth;
import com.vkontakte.android.FragmentWrapperActivity;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImagePickerActivity;
import com.vkontakte.android.LinkParser;
import com.vkontakte.android.LinkRedirActivity;
import com.vkontakte.android.Log;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.NewPostActivity;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.Photo;
import com.vkontakte.android.PostPhotoActivity;
import com.vkontakte.android.ProfileEditActivity;
import com.vkontakte.android.ProfileInfoHeaderBgDrawable;
import com.vkontakte.android.ProfileInfoItemBgDrawable;
import com.vkontakte.android.R;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.WikiViewActivity;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.ExtendedUserProfile;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.account.AccountBanUser;
import com.vkontakte.android.api.fave.FaveAddGroup;
import com.vkontakte.android.api.fave.FaveAddUser;
import com.vkontakte.android.api.fave.FaveRemoveGroup;
import com.vkontakte.android.api.fave.FaveRemoveUser;
import com.vkontakte.android.api.friends.FriendsAdd;
import com.vkontakte.android.api.friends.FriendsDelete;
import com.vkontakte.android.api.groups.GroupsInvite;
import com.vkontakte.android.api.groups.GroupsJoin;
import com.vkontakte.android.api.groups.GroupsLeave;
import com.vkontakte.android.api.photos.PhotosDeleteAvatar;
import com.vkontakte.android.api.photos.PhotosGet;
import com.vkontakte.android.api.status.StatusSet;
import com.vkontakte.android.api.users.GetFullProfile;
import com.vkontakte.android.api.wall.WallGet;
import com.vkontakte.android.cache.Cache;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.data.Groups;
import com.vkontakte.android.data.Posts;
import com.vkontakte.android.data.VKList;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import com.vkontakte.android.fragments.GiftSendFragment;
import com.vkontakte.android.ui.Fonts;
import com.vkontakte.android.ui.MergeAdapter;
import com.vkontakte.android.ui.PhotoFeedView;
import com.vkontakte.android.ui.ProfileGiftsView;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import com.vkontakte.android.ui.imageloader.MergeImageLoaderAdapter;
import com.vkontakte.android.upload.ProfilePhotoUploadTask;
import com.vkontakte.android.upload.Upload;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class ProfileFragment extends PostListFragment {
    private static final int AVA_RESULT = 3901;
    private static final int EDIT_RESULT = 3902;
    private static final int INVITE_RESULT = 3903;
    private LinearLayout buttons;
    private LinearLayout buttonsWrap;
    private LinearLayout countersWrap;
    private TextView emptyText;
    private int fixedPostId;
    private GoogleApiClient googleApiClient;
    private View headerView;
    private Uri indexingAppUri;
    private Uri indexingWebUri;
    private ProfileInfoAdapter infoAdapter;
    private MergeAdapter lAdapter;
    private PhotoFeedView photoFeed;
    private View postponedView;
    private ExtendedUserProfile profile;
    private View selector;
    private View suggestsView;
    private int uid;
    private boolean showExtended = false;
    private ArrayList<InfoItem> infoItems = new ArrayList<>();
    private ArrayList<View> relativesViews = new ArrayList<>();
    private ArrayList<View> headerItems = new ArrayList<>();
    private boolean ownerOnly = false;
    private String infoLine = "";
    private ArrayList<Photo> photos = new ArrayList<>();
    private BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.ProfileFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (Posts.ACTION_USER_PHOTO_CHANGED.equals(intent.getAction())) {
                int id = intent.getIntExtra("id", 0);
                if (id == ProfileFragment.this.uid) {
                    ProfileFragment.this.setUserPhoto(intent.getStringExtra("photo"));
                }
            }
            if (Posts.ACTION_RELOAD_PROFILE.equals(intent.getAction())) {
                int id2 = intent.getIntExtra("id", 0);
                if (id2 == ProfileFragment.this.uid) {
                    ProfileFragment.this.refresh();
                }
            }
        }
    };
    private View.OnClickListener infoItemClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.2
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            String act = (String) v.getTag();
            if ("relation".equals(act)) {
                Bundle args = new Bundle();
                args.putInt("id", ProfileFragment.this.profile.relationPartner);
                Navigate.to("ProfileFragment", args, ProfileFragment.this.getActivity());
                return;
            }
            if ("bdate".equals(act)) {
                Intent intent = new Intent("android.intent.action.EDIT");
                intent.setType("vnd.android.cursor.item/event");
                intent.putExtra("title", ProfileFragment.this.getResources().getString(R.string.profile_bdate_event_title, ProfileFragment.this.profile.firstNameGen + " " + ProfileFragment.this.profile.lastNameGen));
                Calendar cal = Calendar.getInstance();
                cal.set(cal.get(1), ProfileFragment.this.profile.bMonth - 1, ProfileFragment.this.profile.bDay);
                if (cal.before(Calendar.getInstance())) {
                    cal.add(1, 1);
                }
                intent.putExtra("beginTime", cal.getTimeInMillis());
                intent.putExtra("allDay", true);
                intent.putExtra("rrule", "FREQ=YEARLY");
                ProfileFragment.this.startActivity(intent);
                return;
            }
            if (act != null && act.startsWith("relative")) {
                Bundle args2 = new Bundle();
                args2.putInt("id", Integer.parseInt(act.replace("relative", "")));
                Navigate.to("ProfileFragment", args2, ProfileFragment.this.getActivity());
                return;
            }
            if (act != null && act.startsWith("contact")) {
                final int id = Integer.parseInt(act.replace("contact", ""));
                ExtendedUserProfile.Contact _contact = null;
                Iterator<ExtendedUserProfile.Contact> it2 = ProfileFragment.this.profile.contacts.iterator();
                while (true) {
                    if (!it2.hasNext()) {
                        break;
                    }
                    ExtendedUserProfile.Contact c = it2.next();
                    if (c.user != null && c.user.uid == id) {
                        _contact = c;
                        break;
                    }
                }
                final ExtendedUserProfile.Contact contact = _contact;
                if (contact != null) {
                    if (contact.email == null) {
                        Bundle args3 = new Bundle();
                        args3.putInt("id", id);
                        Navigate.to("ProfileFragment", args3, ProfileFragment.this.getActivity());
                        return;
                    }
                    new VKAlertDialog.Builder(ProfileFragment.this.getActivity()).setTitle(contact.user.fullName).setItems(new String[]{ProfileFragment.this.getString(R.string.contact_profile_subtitle), contact.email}, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.2.1
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog, int which) {
                            if (which == 0) {
                                Bundle args4 = new Bundle();
                                args4.putInt("id", id);
                                Navigate.to("ProfileFragment", args4, ProfileFragment.this.getActivity());
                            } else if (which == 1) {
                                try {
                                    ProfileFragment.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("mailto:" + contact.email)));
                                } catch (Exception e) {
                                }
                            }
                        }
                    }).show();
                    return;
                }
                return;
            }
            if ("twitter".equals(act)) {
                ProfileFragment.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("http://twitter.com/" + ProfileFragment.this.profile.twitter)));
                return;
            }
            if ("facebook".equals(act)) {
                ProfileFragment.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("http://facebook.com/profile.php?id=" + ProfileFragment.this.profile.facebookId)));
                return;
            }
            if ("livejournal".equals(act)) {
                ProfileFragment.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("http://" + ProfileFragment.this.profile.livejournal + ".livejournal.com/")));
                return;
            }
            if ("instagram".equals(act)) {
                try {
                    Intent intent2 = new Intent("android.intent.action.VIEW", Uri.parse("http://instagram.com/_u/" + ProfileFragment.this.profile.instagram));
                    intent2.setPackage("com.instagram.android");
                    ProfileFragment.this.startActivity(intent2);
                    return;
                } catch (ActivityNotFoundException e) {
                    ProfileFragment.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("http://instagram.com/" + ProfileFragment.this.profile.instagram)));
                    return;
                }
            }
            if ("skype".equals(act)) {
                try {
                    ProfileFragment.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("skype:" + ProfileFragment.this.profile.skype + "?call")));
                    return;
                } catch (Exception e2) {
                    Toast.makeText(ProfileFragment.this.getActivity(), R.string.skype_not_installed, 0).show();
                    return;
                }
            }
            if ("homePhone".equals(act)) {
                ProfileFragment.this.startActivity(new Intent("android.intent.action.DIAL", Uri.parse("tel:" + ProfileFragment.this.profile.homePhone)));
                return;
            }
            if ("mobilePhone".equals(act)) {
                ProfileFragment.this.startActivity(new Intent("android.intent.action.DIAL", Uri.parse("tel:" + ProfileFragment.this.profile.mobilePhone)));
                return;
            }
            if ("website".equals(act)) {
                String site = ProfileFragment.this.profile.website;
                if (!site.startsWith("http://") && !site.startsWith("https://")) {
                    site = "http://" + site;
                }
                ProfileFragment.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(site)));
                return;
            }
            if ("place".equals(act)) {
                ProfileFragment.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("geo:" + ProfileFragment.this.profile.lat + "," + ProfileFragment.this.profile.lon + "?q=" + ProfileFragment.this.profile.lat + "," + ProfileFragment.this.profile.lon)));
                return;
            }
            if ("time".equals(act)) {
                Intent intent3 = new Intent("android.intent.action.EDIT");
                intent3.setType("vnd.android.cursor.item/event");
                intent3.putExtra("title", ProfileFragment.this.profile.profile.fullName);
                intent3.putExtra(PlusShare.KEY_CONTENT_DEEP_LINK_METADATA_DESCRIPTION, ProfileFragment.this.profile.about);
                intent3.putExtra("beginTime", ((long) ProfileFragment.this.profile.eventStartTime) * 1000);
                if (ProfileFragment.this.profile.eventEndTime > 0) {
                    intent3.putExtra("endTime", ((long) ProfileFragment.this.profile.eventEndTime) * 1000);
                }
                ProfileFragment.this.startActivity(intent3);
                return;
            }
            if ("wiki".equals(act)) {
                Intent intent4 = new Intent(ProfileFragment.this.getActivity(), (Class<?>) WikiViewActivity.class);
                intent4.putExtra("oid", ProfileFragment.this.uid);
                intent4.putExtra("title", ProfileFragment.this.profile.mobilePhone);
                ProfileFragment.this.startActivity(intent4);
                return;
            }
            if ("status".equals(act)) {
                if (ProfileFragment.this.profile.audioStatus != null) {
                    ProfileFragment.this.openAudioStatus();
                    return;
                } else {
                    if (ProfileFragment.this.uid == Global.uid || (ProfileFragment.this.uid < 0 && ProfileFragment.this.profile.adminLevel >= 2)) {
                        ProfileFragment.this.showStatusEditDlg(ProfileFragment.this.profile.activity);
                        return;
                    }
                    return;
                }
            }
            if ("groups".equals(act)) {
                Bundle args4 = new Bundle();
                args4.putInt(GiftCategoryFragment.Extra.User, ProfileFragment.this.uid);
                args4.putCharSequence("title", ProfileFragment.this.getResources().getString(R.string.groups_of_user, ProfileFragment.this.profile.firstNameGen));
                Navigate.to("GroupsFragment", args4, ProfileFragment.this.getActivity());
                return;
            }
            if ("subscriptions".equals(act)) {
                Bundle args5 = new Bundle();
                args5.putInt(GiftCategoryFragment.Extra.User, ProfileFragment.this.uid);
                args5.putCharSequence("title", ProfileFragment.this.getResources().getString(R.string.profile_subscriptions));
                Navigate.to("userlist.SubscriptionsUserListFragment", args5, ProfileFragment.this.getActivity());
                return;
            }
            if ("docs".equals(act)) {
                Bundle args6 = new Bundle();
                args6.putInt("oid", ProfileFragment.this.uid);
                Navigate.to("DocumentsFragment", args6, ProfileFragment.this.getActivity());
                return;
            }
            if ("gifts".equals(act)) {
                Bundle args7 = new Bundle();
                args7.putParcelable("user", ProfileFragment.this.profile.profile);
                args7.putCharSequence("title", ProfileFragment.this.getResources().getString(R.string.gifts_of_placeholder, ProfileFragment.this.profile.firstNameGen));
                Navigate.to("ProfileGiftsFragment", args7, ProfileFragment.this.getActivity());
                return;
            }
            if (act != null && act.startsWith("vklink://")) {
                Intent intent5 = new Intent(ProfileFragment.this.getActivity(), (Class<?>) LinkRedirActivity.class);
                intent5.setData(Uri.parse(act));
                ProfileFragment.this.startActivity(intent5);
            } else if (act != null && act.startsWith("mailto:")) {
                try {
                    ProfileFragment.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(act)));
                } catch (Exception e3) {
                }
            }
        }
    };
    private View.OnClickListener counterClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.3
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            String string;
            String string2;
            String act = (String) v.getTag();
            if ("photos".equals(act)) {
                Bundle args = new Bundle();
                args.putInt(GiftCategoryFragment.Extra.User, ProfileFragment.this.uid);
                args.putBoolean("need_system", true);
                args.putString("user_name_ins", ProfileFragment.this.profile.firstNameIns);
                Navigate.to("PhotoAlbumsFragment", args, ProfileFragment.this.getActivity());
                return;
            }
            if ("friends".equals(act)) {
                Bundle args2 = new Bundle();
                args2.putInt(GiftCategoryFragment.Extra.User, ProfileFragment.this.uid);
                args2.putCharSequence("title", ProfileFragment.this.getResources().getString(R.string.friends_of_user, ProfileFragment.this.profile.firstNameGen));
                Navigate.to("FriendsFragment", args2, ProfileFragment.this.getActivity());
                return;
            }
            if ("mutual_friends".equals(act)) {
                Bundle args3 = new Bundle();
                args3.putInt(GiftCategoryFragment.Extra.User, ProfileFragment.this.uid);
                args3.putCharSequence("title", ProfileFragment.this.getResources().getString(R.string.friends_of_user, ProfileFragment.this.profile.firstNameGen));
                args3.putBoolean("mutual", true);
                Navigate.to("FriendsFragment", args3, ProfileFragment.this.getActivity());
                return;
            }
            if ("videos".equals(act)) {
                Bundle args4 = new Bundle();
                args4.putInt(GiftCategoryFragment.Extra.User, ProfileFragment.this.uid);
                if (ProfileFragment.this.profile.profile.uid > 0) {
                    args4.putCharSequence("username_ins", ProfileFragment.this.profile.firstNameIns);
                }
                Resources resources = ProfileFragment.this.getResources();
                Object[] objArr = new Object[1];
                if (ProfileFragment.this.uid > 0) {
                    string2 = ProfileFragment.this.profile.firstNameGen;
                } else {
                    string2 = ProfileFragment.this.getResources().getString(R.string.group_s);
                }
                objArr[0] = string2;
                args4.putCharSequence("title", resources.getString(R.string.videos_by_user, objArr));
                if (ProfileFragment.this.uid < 0) {
                    args4.putString("groupName", ProfileFragment.this.profile.profile.fullName);
                    args4.putString("groupPhoto", ProfileFragment.this.profile.profile.photo);
                }
                Navigate.to("TabbedVideoListFragment", args4, ProfileFragment.this.getActivity());
                return;
            }
            if ("audios".equals(act)) {
                if (Auth.ensureLoggedIn(ProfileFragment.this.getActivity())) {
                    Bundle args5 = new Bundle();
                    args5.putInt(GiftCategoryFragment.Extra.User, ProfileFragment.this.uid);
                    if (ProfileFragment.this.uid > 0) {
                        string = ProfileFragment.this.profile.firstNameGen;
                    } else {
                        string = ProfileFragment.this.getResources().getString(R.string.group_s);
                    }
                    args5.putCharSequence("username", string);
                    Navigate.to("AudioListFragment", args5, ProfileFragment.this.getActivity());
                    return;
                }
                return;
            }
            if ("groups".equals(act)) {
                Bundle args6 = new Bundle();
                args6.putInt(GiftCategoryFragment.Extra.User, ProfileFragment.this.uid);
                args6.putCharSequence("title", ProfileFragment.this.getResources().getString(R.string.groups_of_user, ProfileFragment.this.profile.firstNameGen));
                Navigate.to("GroupsFragment", args6, ProfileFragment.this.getActivity());
                return;
            }
            if ("topics".equals(act)) {
                Bundle args7 = new Bundle();
                args7.putInt("gid", -ProfileFragment.this.uid);
                Navigate.to("BoardTopicsFragment", args7, ProfileFragment.this.getActivity());
                return;
            }
            if ("members".equals(act)) {
                Bundle args8 = new Bundle();
                args8.putInt("gid", -ProfileFragment.this.uid);
                args8.putCharSequence("title", ProfileFragment.this.getResources().getString(R.string.group_members));
                args8.putInt("type", ProfileFragment.this.profile.groupType);
                Navigate.to("GroupMembersFragment", args8, ProfileFragment.this.getActivity());
                return;
            }
            if ("followers".equals(act)) {
                Bundle args9 = new Bundle();
                args9.putInt(GiftCategoryFragment.Extra.User, ProfileFragment.this.uid);
                args9.putCharSequence("title", ProfileFragment.this.getResources().getString(R.string.followers_of, ProfileFragment.this.profile.firstNameGen));
                Navigate.to("userlist.FollowersListFragment", args9, ProfileFragment.this.getActivity());
                return;
            }
            if ("docs".equals(act)) {
                Bundle args10 = new Bundle();
                args10.putInt("oid", ProfileFragment.this.uid);
                Navigate.to("DocumentsFragment", args10, ProfileFragment.this.getActivity());
            }
        }
    };
    private View.OnClickListener btnClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.4
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            String act = (String) v.getTag();
            if (LongPollService.EXTRA_MESSAGE.equals(act)) {
                Bundle args = new Bundle();
                args.putInt("id", ProfileFragment.this.uid);
                args.putCharSequence("title", ProfileFragment.this.profile.profile.firstName + " " + ProfileFragment.this.profile.profile.lastName);
                args.putCharSequence("photo", ProfileFragment.this.profile.profile.photo);
                Navigate.to("ChatFragment", args, ProfileFragment.this.getActivity());
                return;
            }
            if ("post".equals(act)) {
                ProfileFragment.this.showNewPost();
                return;
            }
            if (ProductAction.ACTION_ADD.equals(act)) {
                ProfileFragment.this.addFriend();
                return;
            }
            if ("accept".equals(act)) {
                ProfileFragment.this.doAddFriend("");
                return;
            }
            if (FacebookDialog.COMPLETION_GESTURE_CANCEL.equals(act)) {
                ProfileFragment.this.doRemoveFriend();
                return;
            }
            if ("join".equals(act)) {
                ProfileFragment.this.joinGroup(true);
                return;
            }
            if ("join_unsure".equals(act)) {
                ProfileFragment.this.joinGroup(false);
                return;
            }
            if ("leave".equals(act)) {
                ProfileFragment.this.leaveGroup();
                return;
            }
            if ("photo".equals(act)) {
                Intent intent = new Intent(ProfileFragment.this.getActivity(), (Class<?>) PostPhotoActivity.class);
                intent.putExtra("option", 0);
                ProfileFragment.this.startActivity(intent);
            } else if (GiftSendFragment.Extra.Gift.equals(act)) {
                Bundle args2 = new Bundle();
                args2.putParcelable("user", ProfileFragment.this.profile.profile);
                Navigate.to("GiftsCatalogFragment", args2, ProfileFragment.this.getActivity());
            }
        }
    };

    @Override // com.vkontakte.android.fragments.PostListFragment, android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle state) {
        super.onCreate(state);
    }

    @Override // com.vkontakte.android.fragments.PostListFragment, android.app.Fragment
    public void onDestroy() {
        if (this.googleApiClient != null && this.indexingAppUri != null) {
            AppIndex.AppIndexApi.viewEnd(this.googleApiClient, getActivity(), this.indexingAppUri);
            this.googleApiClient.disconnect();
        }
        super.onDestroy();
    }

    @Override // com.vkontakte.android.fragments.PostListFragment, com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        Activity a = getActivity();
        a.getActionBar().setNavigationMode(0);
        a.getActionBar().setDisplayShowTitleEnabled(true);
        this.uid = getArguments().getInt("id", Global.uid);
        if (this.uid == 0) {
            this.uid = Global.uid;
        }
        ActivityUtils.setBeamLink(act, this.uid > 0 ? "id" + this.uid : "club" + this.uid);
        setHasOptionsMenu(true);
        a.setTitle(this.uid < 0 ? R.string.group : R.string.profile);
        int abId = Resources.getSystem().getIdentifier("action_bar_container", "id", "android");
        View actionBarView = getActivity().findViewById(abId);
        if (actionBarView != null) {
            actionBarView.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.5
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    if (ProfileFragment.this.list != null) {
                        ProfileFragment.this.list.setSelectionFromTop(0, 0);
                    }
                }
            });
        }
        if (this.lAdapter == null) {
            this.lAdapter = new MergeAdapter();
            this.infoAdapter = new ProfileInfoAdapter();
            this.lAdapter.addAdapter(this.infoAdapter);
            this.lAdapter.addAdapter(super.getAdapter());
        }
        super.onAttach(act);
        IntentFilter filter = new IntentFilter();
        filter.addAction(Posts.ACTION_USER_PHOTO_CHANGED);
        filter.addAction(Posts.ACTION_RELOAD_PROFILE);
        VKApplication.context.registerReceiver(this.receiver, filter, "com.vkontakte.android.permission.ACCESS_DATA", null);
    }

    @Override // com.vkontakte.android.fragments.PostListFragment, com.vkontakte.android.fragments.ContainerFragment, android.app.DialogFragment, android.app.Fragment
    public void onDetach() {
        int abId = Resources.getSystem().getIdentifier("action_bar_container", "id", "android");
        View actionBarView = getActivity().findViewById(abId);
        if (actionBarView != null) {
            actionBarView.setOnClickListener(null);
        }
        try {
            VKApplication.context.unregisterReceiver(this.receiver);
        } catch (Exception e) {
        }
        super.onDetach();
    }

    @Override // android.app.Fragment
    public void onPause() {
        super.onPause();
        this.photoFeed.onPause();
    }

    @Override // com.vkontakte.android.fragments.PostListFragment, android.app.Fragment
    public void onResume() {
        super.onResume();
        this.photoFeed.onResume();
    }

    @Override // com.vkontakte.android.fragments.PostListFragment, com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        return this.lAdapter;
    }

    @Override // com.vkontakte.android.fragments.PostListFragment
    protected boolean canAddPost(NewsEntry post) {
        if (post.ownerID != this.uid) {
            return false;
        }
        if (post.flag(2048)) {
            updatePostsButtons(1, 0);
            return false;
        }
        if (!this.profile.canPost && this.profile.adminLevel < 2) {
            Log.d("vk", AppEventsConstants.EVENT_PARAM_VALUE_YES);
            if (post.flag(4096)) {
                updatePostsButtons(0, 1);
                return false;
            }
        }
        return true;
    }

    @Override // com.vkontakte.android.fragments.PostListFragment, com.vkontakte.android.fragments.BaseListFragment
    protected ListImageLoaderAdapter getImageLoaderAdapter() {
        MergeImageLoaderAdapter la = new MergeImageLoaderAdapter();
        la.addAdapter(new ProfileImagesAdapter());
        la.addAdapter(super.getImageLoaderAdapter());
        return la;
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        if (this.profile != null) {
            inflater.inflate(R.menu.profile, menu);
            menu.findItem(R.id.edit_profile).setVisible(this.uid == Global.uid);
            menu.findItem(R.id.suggest_post).setVisible(Global.uid > 0 && this.uid < 0 && this.profile.groupType == 2 && !this.profile.canPost);
            menu.findItem(R.id.favorites_add).setVisible((Global.uid == this.uid || this.profile.isFavorite || this.profile.isDeactivated()) ? false : true);
            menu.findItem(R.id.favorites_remove).setVisible((Global.uid == this.uid || !this.profile.isFavorite || this.profile.isDeactivated()) ? false : true);
            menu.findItem(R.id.search).setVisible(!this.profile.isDeactivated());
            if (this.uid > 0) {
                menu.findItem(R.id.leave_group).setVisible(false);
                menu.findItem(R.id.remove_friend).setVisible(this.profile.friendStatus == 3);
                if (this.uid == Global.uid || Global.uid == 0) {
                    menu.findItem(R.id.block).setVisible(false);
                }
                menu.findItem(R.id.block).setTitle(this.profile.blacklisted ? R.string.unblock_user : R.string.block_user);
                menu.findItem(R.id.edit_group).setVisible(false);
                menu.findItem(R.id.invite).setVisible(false);
                return;
            }
            menu.findItem(R.id.remove_friend).setVisible(false);
            menu.findItem(R.id.leave_group).setVisible(this.profile.friendStatus == 1);
            menu.findItem(R.id.block).setVisible(false);
            if (!this.profile.isDeactivated()) {
                menu.findItem(R.id.edit_group).setVisible(this.profile.adminLevel > 0);
                MenuItem menuItemFindItem = menu.findItem(R.id.invite);
                if (this.profile.groupType == 2 || (this.profile.groupAccess != 0 && this.profile.adminLevel < 1)) {
                    menuItemFindItem.setVisible(false);
                }
                return;
            }
            menu.findItem(R.id.edit_group).setVisible(false);
            menu.findItem(R.id.invite).setVisible(false);
        }
    }

    @Override // android.app.Fragment, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration cfg) {
        super.onConfigurationChanged(cfg);
        updateCounters();
    }

    @Override // android.app.Fragment, com.vkontakte.android.ui.FABHelper.OnOptionItemSelectedListener
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.copy_link /* 2131230751 */:
                copyLink();
                break;
            case R.id.invite /* 2131231415 */:
                inviteToGroup();
                break;
            case R.id.suggest_post /* 2131231416 */:
                showNewPost();
                break;
            case R.id.edit_profile /* 2131231417 */:
                editProfile();
                break;
            case R.id.edit_group /* 2131231418 */:
                editGroup();
                break;
            case R.id.search /* 2131231419 */:
                openWallSearch();
                break;
            case R.id.remove_friend /* 2131231420 */:
                removeFriend();
                break;
            case R.id.leave_group /* 2131231421 */:
                leaveGroup();
                break;
            case R.id.open_in_browser /* 2131231422 */:
                openInBrowser();
                break;
            case R.id.block /* 2131231423 */:
                toggleBlacklist();
                break;
            case R.id.favorites_add /* 2131231424 */:
                addToFavorites();
                break;
            case R.id.favorites_remove /* 2131231425 */:
                removeFromFavorites();
                break;
        }
        return true;
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment, android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = super.onCreateView(inflater, container, savedInstanceState);
        this.headerView = inflater.inflate(R.layout.profile_head, (ViewGroup) null);
        this.list.setDividerHeight(0);
        this.list.setOnItemLongClickListener(null);
        this.headerView.findViewById(R.id.profile_head_highlight).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.6
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ProfileFragment.this.toggleExtendedInfo();
            }
        });
        this.buttons = new LinearLayout(getActivity());
        this.buttons.setOrientation(0);
        this.buttonsWrap = new LinearLayout(getActivity());
        this.buttonsWrap.setOrientation(1);
        this.buttonsWrap.addView(this.buttons);
        this.buttons.setPadding(Global.scale(12.0f), 0, Global.scale(12.0f), 0);
        this.buttonsWrap.setBackgroundColor(-13551805);
        this.countersWrap = new LinearLayout(getActivity());
        this.countersWrap.setBackgroundColor(-13551805);
        this.countersWrap.setPadding(Global.scale(12.0f), Global.scale(12.0f), Global.scale(12.0f), Global.scale(12.0f));
        this.photoFeed = new PhotoFeedView(getActivity());
        this.photoFeed.setBackgroundColor(-13551805);
        this.selector = inflater.inflate(R.layout.profile_wall_selector, (ViewGroup) null);
        this.selector.findViewById(R.id.profile_wall_all_posts).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.7
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ProfileFragment.this.switchOwnerOnly(false);
            }
        });
        this.selector.findViewById(R.id.profile_wall_owner_posts).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.8
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ProfileFragment.this.switchOwnerOnly(true);
            }
        });
        this.selector.findViewById(R.id.profile_wall_post_btn).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.9
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ProfileFragment.this.showNewPost();
            }
        });
        this.selector.findViewById(R.id.profile_wall_all_posts).setSelected(true);
        this.emptyText = new TextView(getActivity());
        this.emptyText.setText(R.string.wall_empty);
        this.emptyText.setGravity(17);
        this.emptyText.setPadding(Global.scale(12.0f), Global.scale(12.0f), Global.scale(12.0f), Global.scale(12.0f));
        this.emptyText.setTextSize(17.0f);
        this.emptyText.setTextColor(-6052957);
        this.postponedView = View.inflate(getActivity(), R.layout.friend_req_show_all, null);
        this.suggestsView = View.inflate(getActivity(), R.layout.friend_req_show_all, null);
        this.postponedView.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.10
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Bundle args = new Bundle();
                args.putInt("owner_id", ProfileFragment.this.uid);
                Navigate.to("PostponedPostListFragment", args, ProfileFragment.this.getActivity());
            }
        });
        this.suggestsView.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.11
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Bundle args = new Bundle();
                args.putInt("owner_id", ProfileFragment.this.uid);
                Navigate.to("SuggestedPostListFragment", args, ProfileFragment.this.getActivity());
            }
        });
        this.contentWrap.removeView(this.emptyView);
        this.headerView.findViewById(R.id.profile_photo_wrap).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.12
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (ProfileFragment.this.uid == Global.uid || (ProfileFragment.this.uid < 0 && Groups.isGroupAdmin(-ProfileFragment.this.uid))) {
                    ProfileFragment.this.showUpdatePhotoDlg(!ProfileFragment.this.profile.bigPhoto.endsWith(".gif"));
                } else {
                    ProfileFragment.this.openProfilePhotos();
                }
            }
        });
        if (this.uid == Global.uid || (this.uid < 0 && Groups.isGroupAdmin(-this.uid))) {
            this.headerView.findViewById(R.id.profile_photo_wrap).setOnLongClickListener(new View.OnLongClickListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.13
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View v) {
                    ProfileFragment.this.openProfilePhotos();
                    return true;
                }
            });
        }
        updateHeaderItems();
        return view;
    }

    @Override // com.vkontakte.android.fragments.PostListFragment
    protected void onPostDeleted(NewsEntry post) {
        if (post.flag(2048)) {
            updatePostsButtons(-1, 0);
        }
        if (post.flag(4096)) {
            updatePostsButtons(0, -1);
        }
    }

    private void openWallSearch() {
        Bundle args = new Bundle();
        args.putInt("owner", this.uid);
        args.putString("owner_name_gen", this.uid < 0 ? getString(R.string.group_s) : this.profile.firstNameGen);
        Navigate.to("NewsSearchFragment", args, getActivity());
    }

    public void showUpdatePhotoDlg(boolean havePhotos) {
        Intent intent = new Intent(getActivity(), (Class<?>) ImagePickerActivity.class);
        intent.putExtra("allow_album", false);
        intent.putExtra("limit", 1);
        ArrayList<String> acts = new ArrayList<>();
        if (havePhotos) {
            acts.add(getString(R.string.open));
            acts.add(getString(R.string.delete));
            intent.putExtra("custom", acts);
        }
        intent.putExtra("no_thumbs", true);
        startActivityForResult(intent, AVA_RESULT);
    }

    public void editProfile() {
        startActivityForResult(new Intent(getActivity(), (Class<?>) ProfileEditActivity.class), EDIT_RESULT);
    }

    public void editGroup() {
        Bundle args = new Bundle();
        args.putInt("level", this.profile.adminLevel);
        args.putString("title", this.profile.profile.fullName);
        args.putInt("id", -this.uid);
        args.putInt("type", this.profile.groupType);
        args.putInt("access", this.profile.groupAccess);
        Navigate.to("groupadmin.GroupAdminFragment", args, getActivity());
    }

    public void inviteToGroup() {
        Bundle args = new Bundle();
        args.putBoolean("select", true);
        Intent intent = new Intent(getActivity(), (Class<?>) FragmentWrapperActivity.class);
        intent.putExtra("class", "FriendsFragment");
        intent.putExtra("args", args);
        startActivityForResult(intent, INVITE_RESULT);
    }

    @Override // android.app.Fragment
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        if (reqCode == AVA_RESULT && resCode == -1) {
            Upload.start(getActivity(), new ProfilePhotoUploadTask(getActivity(), data.getStringExtra("file"), this.uid, true));
        }
        if (reqCode == AVA_RESULT && resCode == 1) {
            int idx = data.getIntExtra("option", 0);
            if (idx == 0) {
                openProfilePhotos();
            }
            if (idx == 1) {
                new VKAlertDialog.Builder(getActivity()).setTitle(R.string.confirm).setMessage(R.string.delete_photo_confirm).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.14
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                        ProfileFragment.this.deletePhoto();
                    }
                }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
            }
        }
        if (reqCode == EDIT_RESULT && resCode == -1) {
            Toast.makeText(getActivity(), R.string.profile_saved, 0).show();
            loadData();
        }
        if (reqCode == INVITE_RESULT && resCode == -1) {
            UserProfile p = (UserProfile) data.getParcelableExtra("user");
            new GroupsInvite(-this.uid, p.uid).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.ProfileFragment.15
                @Override // com.vkontakte.android.api.ResultlessCallback
                public void success() {
                    if (ProfileFragment.this.getActivity() != null) {
                        Toast.makeText(ProfileFragment.this.getActivity(), R.string.invitation_sent, 0).show();
                    }
                }
            }).wrapProgress(getActivity()).exec(getActivity());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deletePhoto() {
        new PhotosDeleteAvatar(this.uid).setCallback(new SimpleCallback<String>(getActivity()) { // from class: com.vkontakte.android.fragments.ProfileFragment.16
            @Override // com.vkontakte.android.api.Callback
            public void success(String newPhoto) {
                ProfileFragment.this.setUserPhoto(newPhoto);
                if (ProfileFragment.this.uid == Global.uid) {
                    Intent intent = new Intent(Posts.ACTION_USER_PHOTO_CHANGED);
                    intent.putExtra("photo", newPhoto);
                    intent.putExtra("id", ProfileFragment.this.uid);
                    ProfileFragment.this.getActivity().sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
                }
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    public void openProfilePhotos() {
        new PhotosGet(this.uid, -6, 0, 500, true).setCallback(new SimpleCallback<VKList<Photo>>(getActivity()) { // from class: com.vkontakte.android.fragments.ProfileFragment.17
            @Override // com.vkontakte.android.api.Callback
            public void success(VKList<Photo> photos) {
                if (photos.size() == 0) {
                    Toast.makeText(ProfileFragment.this.getActivity(), R.string.no_photos, 0).show();
                    return;
                }
                ArrayList<Photo> ph = new ArrayList<>();
                ph.addAll(photos);
                Bundle args = new Bundle();
                if (ph.size() > 400) {
                    args.putBoolean("shared_list", true);
                    PhotoViewerFragment.sharedList = ph;
                } else {
                    args.putParcelableArrayList("list", ph);
                }
                if (photos.total() > photos.size()) {
                    args.putInt(Facebook.ATTRIBUTION_ID_COLUMN_NAME, -6);
                    args.putInt("total", photos.total());
                }
                Navigate.to("PhotoViewerFragment", args, ProfileFragment.this.getActivity(), true, -1, -1);
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    @Override // com.vkontakte.android.fragments.PostListFragment
    protected String getReferer() {
        return this.uid > 0 ? "wall_user" : "wall_group";
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        if (offset == 0) {
            loadInitial(this.refreshing, count);
        } else {
            loadWall(offset, count);
        }
    }

    public void setUserPhoto(String photo) {
        if (this.profile != null) {
            this.profile.profile.photo = photo;
            this.profile.bigPhoto = photo;
            updateList();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateHeaderItems() {
        if (this.contentView != null && this.profile != null) {
            this.headerItems.clear();
            this.headerItems.add(this.buttonsWrap);
            this.headerItems.add(this.countersWrap);
            this.headerItems.add(this.photoFeed);
            this.headerItems.add(this.selector);
            if (this.profile.bigPhoto.endsWith("gif") && this.uid != Global.uid && (this.uid >= 0 || !Groups.isGroupAdmin(-this.uid))) {
                this.headerView.findViewById(R.id.profile_photo_wrap).setEnabled(false);
            }
            this.ownerOnly = !this.profile.showAllPosts && this.uid > 0;
            this.selector.findViewById(R.id.profile_wall_all_posts).setSelected(!this.ownerOnly);
            this.selector.findViewById(R.id.profile_wall_owner_posts).setSelected(this.ownerOnly);
            updateHeaderView();
            buildInfoItems();
            updateButtons();
            updateCounters();
            this.photoFeed.init(this.photos, this.uid, this.profile.counters.containsKey("photos") ? this.profile.counters.get("photos").intValue() : 0);
            if (this.uid > 0) {
                ((TextView) this.selector.findViewById(R.id.profile_wall_owner_posts)).setText(getResources().getString(R.string.wall_owners_posts, this.profile.firstNameGen).toUpperCase());
            } else {
                ((TextView) this.selector.findViewById(R.id.profile_wall_owner_posts)).setText(getResources().getString(R.string.wall_owners_posts, getResources().getString(R.string.group_s)).toUpperCase());
            }
            if (this.photos.size() == 0) {
                this.headerItems.remove(this.photoFeed);
            }
            if (!this.profile.canSeeAllPosts || (this.uid < 0 && this.profile.groupType == 2)) {
                this.selector.findViewById(R.id.profile_wall_all_posts).setVisibility(4);
                this.selector.findViewById(R.id.profile_wall_owner_posts).setVisibility(4);
            }
            this.selector.findViewById(R.id.profile_wall_post_btn).setVisibility(this.profile.canPost ? 0 : 4);
            if ((!this.profile.canPost && !this.profile.canSeeAllPosts) || ((!this.profile.canSeeAllPosts || this.profile.groupType == 2) && this.profile.canPost && this.uid < 0)) {
                this.headerItems.remove(this.selector);
            }
            if (this.uid < 0 && this.profile.groupType == 2) {
                this.headerItems.remove(this.selector);
            }
            if (((!this.profile.canSeeAllPosts || this.profile.groupType == 2) && this.profile.canPost && this.uid < 0) || this.uid == Global.uid) {
                this.headerItems.remove(this.buttonsWrap);
                if (this.uid == Global.uid) {
                    this.headerItems.add(this.headerItems.size() - 1, this.buttonsWrap);
                } else {
                    this.headerItems.add(this.buttonsWrap);
                }
                this.buttonsWrap.setPadding(this.buttonsWrap.getPaddingLeft(), this.buttonsWrap.getPaddingTop(), this.buttonsWrap.getPaddingRight(), this.countersWrap.getPaddingBottom());
                this.countersWrap.setPadding(this.countersWrap.getPaddingLeft(), 0, this.countersWrap.getPaddingRight(), this.countersWrap.getPaddingBottom());
            }
            if (this.infoItems.size() == 0) {
                this.headerView.findViewById(R.id.profile_expand).setVisibility(4);
                this.headerView.findViewById(R.id.profile_head_highlight).setEnabled(false);
            }
            if (this.profile.isDeactivated()) {
                switch (this.profile.deactivated) {
                    case Banned:
                        this.emptyText.setText(R.string.profile_inactive_banned);
                        break;
                    default:
                        this.emptyText.setText(R.string.profile_inactive_deleted);
                        break;
                }
                this.headerItems.add(this.emptyText);
                setRefreshEnabled(false);
                updateList();
            }
        }
    }

    public void loadInitial(boolean refresh, final int count) {
        this.currentRequest = new GetFullProfile(this.uid, 25, 25).setCallback(new SimpleCallback<GetFullProfile.Result>(this) { // from class: com.vkontakte.android.fragments.ProfileFragment.18
            @Override // com.vkontakte.android.api.Callback
            public void success(GetFullProfile.Result res) {
                if (res.profile == null && ProfileFragment.this.getActivity() != null) {
                    new VKAlertDialog.Builder(ProfileFragment.this.getActivity()).setTitle(R.string.error).setMessage(R.string.page_not_found).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.18.2
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog, int which) {
                            ProfileFragment.this.getActivity().onBackPressed();
                        }
                    }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.18.1
                        @Override // android.content.DialogInterface.OnCancelListener
                        public void onCancel(DialogInterface dialog) {
                            ProfileFragment.this.getActivity().onBackPressed();
                        }
                    }).show();
                    return;
                }
                ArrayList<UserProfile> users = new ArrayList<>();
                users.add(res.profile.profile);
                Cache.updatePeers(users, true);
                ProfileFragment.this.profile = res.profile;
                ProfileFragment.this.photos.clear();
                ProfileFragment.this.photos.addAll(res.photos);
                ProfileFragment.this.updateHeaderItems();
                ProfileFragment.this.sendAppIndexing();
                if (ProfileFragment.this.profile.isDeactivated()) {
                    ProfileFragment.this.onDataLoaded(new ArrayList(), false);
                    return;
                }
                ProfileFragment.this.currentRequest = null;
                ProfileFragment.this.loadWall(0, count);
                ProfileFragment.this.updateList();
            }
        }).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateButtons() {
        View secondButton;
        LinearLayout.LayoutParams lp;
        getActivity().invalidateOptionsMenu();
        this.buttons.removeAllViews();
        if (this.profile.friendStatus != -1 && Global.uid != 0) {
            if (this.buttonsWrap.getChildCount() > 1) {
                this.buttonsWrap.removeAllViews();
                this.buttonsWrap.addView(this.buttons);
            }
            if (this.uid > 0) {
                Button firstButton = null;
                String friendStatus = null;
                boolean canSendGift = false;
                if (this.uid == 0 || this.uid == Global.uid) {
                    firstButton = (Button) View.inflate(getActivity(), R.layout.blue_btn, null);
                    firstButton.setText(R.string.profile_add_post);
                    firstButton.setTag("post");
                    ImageView secondButton2 = new ImageView(getActivity());
                    secondButton2.setImageResource(R.drawable.ic_profile_add_photo);
                    secondButton2.setBackgroundResource(R.drawable.btn_blue);
                    secondButton2.setScaleType(ImageView.ScaleType.CENTER);
                    secondButton2.setTag("photo");
                    LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(Global.scale(56.0f), Global.scale(42.0f));
                    if (firstButton != null) {
                        lp2.leftMargin = Global.scale(5.0f);
                    }
                    this.buttons.addView(secondButton2, lp2);
                    secondButton2.setOnClickListener(this.btnClickListener);
                    canSendGift = false;
                } else if (this.profile.friendStatus == 0 && !this.profile.isDeactivated()) {
                    firstButton = (Button) View.inflate(getActivity(), R.layout.blue_btn, null);
                    firstButton.setText(this.profile.can_send_friend_request ? R.string.profile_add_friend : R.string.profile_subscribe);
                    firstButton.setTag(ProductAction.ACTION_ADD);
                    canSendGift = true;
                } else if (this.profile.friendStatus == 1) {
                    firstButton = (Button) View.inflate(getActivity(), R.layout.blue_btn, null);
                    firstButton.setText(this.profile.can_send_friend_request ? R.string.profile_friend_cancel : R.string.profile_unsubscribe);
                    firstButton.setTag(FacebookDialog.COMPLETION_GESTURE_CANCEL);
                    friendStatus = this.profile.can_send_friend_request ? getResources().getString(R.string.friend_status_req_sent, this.profile.firstNameDat) : getResources().getString(R.string.friend_status_following, this.profile.firstNameAcc);
                    canSendGift = true;
                } else if (this.profile.friendStatus == 2) {
                    firstButton = (Button) View.inflate(getActivity(), R.layout.blue_btn, null);
                    firstButton.setText(R.string.profile_friend_accept);
                    firstButton.setTag("accept");
                    friendStatus = getResources().getString(this.profile.profile.f ? R.string.friend_status_req_recv_f : R.string.friend_status_req_recv_m, this.profile.profile.firstName);
                    canSendGift = true;
                } else if (this.profile.friendStatus == 3) {
                    friendStatus = getResources().getString(this.profile.profile.f ? R.string.friend_status_friend_f : R.string.friend_status_friend_m, this.profile.profile.firstName);
                    canSendGift = true;
                }
                boolean canSendGift2 = (!canSendGift || this.profile.isDeactivated() || this.profile.blacklisted) ? false : true;
                if (firstButton != null) {
                    this.buttons.addView(firstButton, 0, new LinearLayout.LayoutParams(-1, Global.scale(42.0f), 1.0f));
                    firstButton.setOnClickListener(this.btnClickListener);
                }
                if (this.profile.canWrite && this.uid != 0 && this.uid != Global.uid) {
                    if (canSendGift2 && firstButton != null) {
                        secondButton = new ImageView(getActivity());
                        ((ImageView) secondButton).setImageResource(R.drawable.ic_profile_send_message);
                        secondButton.setBackgroundResource(R.drawable.btn_blue);
                        ((ImageView) secondButton).setScaleType(ImageView.ScaleType.CENTER);
                        lp = new LinearLayout.LayoutParams(Global.scale(56.0f), Global.scale(42.0f));
                        if (this.buttons.getChildCount() > 0) {
                            lp.leftMargin = Global.scale(5.0f);
                        }
                    } else {
                        secondButton = View.inflate(getActivity(), R.layout.blue_btn, null);
                        ((TextView) secondButton).setText(R.string.profile_write_msg);
                        ((TextView) secondButton).setSingleLine();
                        ((TextView) secondButton).setEllipsize(TextUtils.TruncateAt.END);
                        lp = new LinearLayout.LayoutParams(-1, Global.scale(42.0f), 1.0f);
                        if (this.buttons.getChildCount() > 0) {
                            lp.leftMargin = Global.scale(5.0f);
                        }
                    }
                    secondButton.setTag(LongPollService.EXTRA_MESSAGE);
                    this.buttons.addView(secondButton, lp);
                    secondButton.setOnClickListener(this.btnClickListener);
                }
                if (canSendGift2) {
                    ImageView giftButton = new ImageView(getActivity());
                    giftButton.setImageResource(R.drawable.ic_profile_send_gift);
                    giftButton.setBackgroundResource(R.drawable.btn_blue);
                    giftButton.setScaleType(ImageView.ScaleType.CENTER);
                    giftButton.setTag(GiftSendFragment.Extra.Gift);
                    LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(Global.scale(56.0f), Global.scale(42.0f));
                    if (this.buttons.getChildCount() > 0) {
                        lp3.leftMargin = Global.scale(5.0f);
                    }
                    this.buttons.addView(giftButton, lp3);
                    giftButton.setOnClickListener(this.btnClickListener);
                }
                if (friendStatus != null) {
                    TextView fs = new TextView(getActivity());
                    fs.setText(friendStatus);
                    fs.setTextColor(-4276288);
                    int pad = Global.scale(5.0f);
                    fs.setPadding(pad, pad, pad, 0);
                    fs.setTextSize(15.0f);
                    fs.setGravity(17);
                    this.buttonsWrap.addView(fs, new LinearLayout.LayoutParams(-1, -2));
                }
            }
            if (this.uid < 0) {
                Button writeButton = null;
                if ((!this.profile.canSeeAllPosts || (this.profile.groupType == 2 && this.profile.friendStatus == 1)) && this.profile.canPost) {
                    writeButton = (Button) View.inflate(getActivity(), R.layout.blue_btn, null);
                    writeButton.setText(this.profile.canPost ? R.string.profile_add_post : R.string.profile_suggest_post);
                    writeButton.setTag("post");
                    writeButton.setOnClickListener(this.btnClickListener);
                    this.buttons.addView(writeButton, new LinearLayout.LayoutParams(-1, Global.scale(42.0f), 1.0f));
                }
                if (this.profile.friendStatus == 0 || this.profile.friendStatus == 2) {
                    if (this.profile.groupType == 0 && (this.profile.groupAccess != 2 || this.profile.friendStatus == 2)) {
                        Button firstButton2 = (Button) View.inflate(getActivity(), R.layout.blue_btn, null);
                        firstButton2.setText((this.profile.groupAccess == 0 || this.profile.friendStatus == 2) ? R.string.join_group : R.string.join_group_closed);
                        firstButton2.setTag("join");
                        firstButton2.setOnClickListener(this.btnClickListener);
                        this.buttons.addView(firstButton2, new LinearLayout.LayoutParams(-1, Global.scale(42.0f), 1.0f));
                        return;
                    }
                    if (this.profile.groupType == 1 && (this.profile.groupAccess == 0 || this.profile.friendStatus == 2)) {
                        Button firstButton3 = (Button) View.inflate(getActivity(), R.layout.blue_btn, null);
                        firstButton3.setText(R.string.group_event_join);
                        firstButton3.setTag("join");
                        firstButton3.setOnClickListener(this.btnClickListener);
                        this.buttons.addView(firstButton3, new LinearLayout.LayoutParams(-1, Global.scale(42.0f), 1.0f));
                        Button secondButton3 = (Button) View.inflate(getActivity(), R.layout.blue_btn, null);
                        secondButton3.setText(R.string.group_event_join_unsure);
                        secondButton3.setTag("join_unsure");
                        secondButton3.setOnClickListener(this.btnClickListener);
                        LinearLayout.LayoutParams lp4 = new LinearLayout.LayoutParams(-1, Global.scale(42.0f), 1.0f);
                        if (firstButton3 != null) {
                            lp4.leftMargin = Global.scale(5.0f);
                        }
                        this.buttons.addView(secondButton3, lp4);
                        return;
                    }
                    if (this.profile.groupType == 2) {
                        Button firstButton4 = (Button) View.inflate(getActivity(), R.layout.blue_btn, null);
                        firstButton4.setText(R.string.join_page);
                        firstButton4.setTag("join");
                        firstButton4.setOnClickListener(this.btnClickListener);
                        LinearLayout.LayoutParams lp5 = new LinearLayout.LayoutParams(-1, Global.scale(42.0f), 1.0f);
                        if (writeButton != null) {
                            lp5.leftMargin = Global.scale(5.0f);
                        }
                        this.buttons.addView(firstButton4, lp5);
                        return;
                    }
                    return;
                }
                if (this.profile.friendStatus == 3) {
                    Button firstButton5 = (Button) View.inflate(getActivity(), R.layout.blue_btn, null);
                    firstButton5.setText(R.string.profile_friend_cancel);
                    firstButton5.setTag("leave");
                    firstButton5.setOnClickListener(this.btnClickListener);
                    this.buttons.addView(firstButton5, new LinearLayout.LayoutParams(-1, Global.scale(42.0f), 1.0f));
                }
            }
        }
    }

    private void updateCounters() {
        String[] cntrs;
        int[] titleRes;
        View cntr;
        if (this.countersWrap != null && this.profile != null && this.profile.counters != null) {
            this.countersWrap.removeAllViews();
            if (this.uid == 0 || this.uid == Global.uid) {
                cntrs = new String[]{"friends", "followers", "groups", "photos", "videos", "audios"};
                titleRes = new int[]{R.plurals.profile_friends, R.plurals.profile_followers, R.plurals.profile_groups, R.plurals.profile_photos, R.plurals.profile_videos, R.plurals.profile_audios};
            } else if (this.uid < 0) {
                cntrs = new String[]{"members", "topics", "docs", "photos", "videos", "audios"};
                titleRes = new int[6];
                titleRes[0] = (this.profile == null || this.profile.groupType != 2) ? R.plurals.profile_members : R.plurals.profile_followers;
                titleRes[1] = R.plurals.profile_topics;
                titleRes[2] = R.plurals.profile_docs;
                titleRes[3] = R.plurals.profile_photos;
                titleRes[4] = R.plurals.profile_videos;
                titleRes[5] = R.plurals.profile_audios;
            } else {
                cntrs = new String[]{"friends", "mutual_friends", "followers", "photos", "videos", "audios", "groups"};
                titleRes = new int[]{R.plurals.profile_friends, R.plurals.profile_mutual_friends, R.plurals.profile_followers, R.plurals.profile_photos, R.plurals.profile_videos, R.plurals.profile_audios, R.plurals.profile_groups};
            }
            List<String> countersToHide = Arrays.asList("members");
            int n = 0;
            DisplayMetrics dm = getResources().getDisplayMetrics();
            boolean twoRow = (getResources().getConfiguration().screenLayout & 15) < 3 || dm.widthPixels <= dm.heightPixels;
            LinearLayout curLayout = this.countersWrap;
            if (twoRow) {
                this.countersWrap.setOrientation(1);
                curLayout = new LinearLayout(getActivity());
                curLayout.setOrientation(0);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                lp.bottomMargin = Global.scale(8.0f);
                this.countersWrap.addView(curLayout, lp);
            } else {
                this.countersWrap.setOrientation(0);
            }
            for (int i = 0; n < 6 && i < cntrs.length; i++) {
                if (this.profile.counters.containsKey(cntrs[i]) && (this.profile.counters.get(cntrs[i]).intValue() > 0 || (this.uid < 0 && this.profile.adminLevel >= 2 && !countersToHide.contains(cntrs[i])))) {
                    cntr = View.inflate(getActivity(), R.layout.profile_counter, null);
                    ((TextView) cntr.findViewById(R.id.profile_counter_title)).setTypeface(Fonts.getRobotoLight());
                    int c = this.profile.counters.get(cntrs[i]).intValue();
                    ((TextView) cntr.findViewById(R.id.profile_counter_title)).setText(getResources().getQuantityString(titleRes[i], c > 99999 ? 7 : c));
                    if (c == 0) {
                        ((TextView) cntr.findViewById(R.id.profile_counter_value)).setText("-");
                    } else {
                        ((TextView) cntr.findViewById(R.id.profile_counter_value)).setText(c > 99999 ? (c / 1000) + "K" : c + "");
                    }
                    LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(-1, Global.scale(60.0f), 1.0f);
                    if (n > 0 && (!twoRow || n != 3)) {
                        lp2.leftMargin = Global.scale(8.0f);
                    }
                    if (twoRow && n == 3) {
                        curLayout = new LinearLayout(getActivity());
                        curLayout.setOrientation(0);
                        this.countersWrap.addView(curLayout);
                    }
                    cntr.setTag(cntrs[i]);
                    cntr.setOnClickListener(this.counterClickListener);
                    switch (cntrs[i]) {
                        case "friends":
                            cntr.setId(R.id.profile_friends);
                            break;
                        case "photos":
                            cntr.setId(R.id.profile_photos);
                            break;
                        case "videos":
                            cntr.setId(R.id.profile_videos);
                            break;
                        case "topics":
                            cntr.setId(R.id.profile_topics);
                            break;
                    }
                    curLayout.addView(cntr, lp2);
                    n++;
                }
            }
            if (n % 3 != 0) {
                int nn = 3 - (n % 3);
                for (int i2 = 0; i2 < nn; i2++) {
                    LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(-1, Global.scale(60.0f), 1.0f);
                    if (i2 > 0 && (!twoRow || i2 != 3)) {
                        lp3.leftMargin = Global.scale(8.0f);
                    }
                    curLayout.addView(new View(getActivity()), lp3);
                }
            }
        }
    }

    private void updateHeaderView() {
        if (this.uid > 0) {
            CharSequence name = this.profile.profile.firstName + " " + this.profile.profile.lastName;
            if (this.profile.verified) {
                SpannableStringBuilder bldr = new SpannableStringBuilder(name);
                Spannable sp = Spannable.Factory.getInstance().newSpannable("F");
                Drawable d = getResources().getDrawable(R.drawable.ic_verified);
                d.setBounds(0, 0, d.getIntrinsicWidth(), d.getIntrinsicHeight());
                sp.setSpan(new ImageSpan(d, 1), 0, 1, 0);
                bldr.append(" ");
                bldr.append((CharSequence) sp);
                name = bldr;
            }
            ((TextView) this.headerView.findViewById(R.id.profile_name)).setText(name);
        } else {
            CharSequence name2 = this.profile.profile.fullName;
            if (this.profile.verified) {
                SpannableStringBuilder bldr2 = new SpannableStringBuilder(name2);
                Spannable sp2 = Spannable.Factory.getInstance().newSpannable("F");
                Drawable d2 = getResources().getDrawable(R.drawable.ic_verified);
                d2.setBounds(0, 0, d2.getIntrinsicWidth(), d2.getIntrinsicHeight());
                sp2.setSpan(new ImageSpan(d2, 1), 0, 1, 0);
                bldr2.append(" ");
                bldr2.append((CharSequence) sp2);
                name2 = bldr2;
            }
            TextView textView = (TextView) this.headerView.findViewById(R.id.profile_name);
            textView.setText(name2);
            textView.setSingleLine();
            textView.setEllipsize(TextUtils.TruncateAt.MARQUEE);
            textView.setSelected(true);
            textView.setHorizontalFadingEdgeEnabled(true);
            textView.setFadingEdgeLength(Global.scale(10.0f));
        }
        ((TextView) this.headerView.findViewById(R.id.profile_activity)).setText(this.profile.activity);
        if (this.uid > 0) {
            ArrayList<String> ss = new ArrayList<>();
            if (this.profile.city != null && this.profile.city.length() > 0) {
                ss.add(this.profile.city);
            }
            if (this.profile.bYear > 0) {
                int years = TimeUtils.getAge(this.profile.bDay, this.profile.bMonth, this.profile.bYear);
                ss.add(getResources().getQuantityString(R.plurals.profile_age_years, years, Integer.valueOf(years)));
            }
            this.infoLine = TextUtils.join(", ", ss);
        } else {
            this.infoLine = this.profile.infoLine;
        }
        if (this.profile.activity.length() == 0) {
            ((TextView) this.headerView.findViewById(R.id.profile_activity)).setText(this.infoLine);
        }
        if (this.profile.profile.online > 0) {
            CharSequence online = getString(R.string.online);
            if (this.profile.profile.online != 1) {
                SpannableStringBuilder bldr3 = new SpannableStringBuilder(online);
                Spannable sp3 = Spannable.Factory.getInstance().newSpannable("F");
                Drawable d3 = getResources().getDrawable(R.drawable.ic_left_online_mobile);
                d3.setBounds(0, 0, d3.getIntrinsicWidth(), d3.getIntrinsicHeight());
                sp3.setSpan(new ImageSpan(d3, 1), 0, 1, 0);
                bldr3.append(" ");
                bldr3.append((CharSequence) sp3);
                online = bldr3;
            }
            ((TextView) this.headerView.findViewById(R.id.profile_last_seen)).setText(online);
        } else if (this.profile.lastSeen > 0) {
            CharSequence online2 = getResources().getString(this.profile.profile.f ? R.string.last_seen_profile_f : R.string.last_seen_profile_m, TimeUtils.langDateRelative(this.profile.lastSeen, getResources()));
            if (this.profile.lastSeenMobile) {
                SpannableStringBuilder bldr4 = new SpannableStringBuilder(online2);
                Spannable sp4 = Spannable.Factory.getInstance().newSpannable("F");
                Drawable d4 = getResources().getDrawable(R.drawable.ic_left_online_mobile);
                d4.setBounds(0, 0, d4.getIntrinsicWidth(), d4.getIntrinsicHeight());
                sp4.setSpan(new ImageSpan(d4, 1), 0, 1, 0);
                bldr4.append(" ");
                bldr4.append((CharSequence) sp4);
                online2 = bldr4;
            }
            ((TextView) this.headerView.findViewById(R.id.profile_last_seen)).setText(online2);
        } else {
            ((TextView) this.headerView.findViewById(R.id.profile_last_seen)).setText("");
        }
        ((TextView) this.headerView.findViewById(R.id.profile_last_seen)).setSelected(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void switchOwnerOnly(boolean owner) {
        if (owner != this.ownerOnly && !this.dataLoading) {
            this.ownerOnly = owner;
            this.refreshing = true;
            loadWall(0, this.itemsPerPage * 2);
            this.selector.findViewById(R.id.profile_wall_all_posts).setSelected(owner ? false : true);
            this.selector.findViewById(R.id.profile_wall_owner_posts).setSelected(owner);
            this.selector.findViewById(R.id.profile_wall_post_btn).setVisibility(4);
            this.selector.findViewById(R.id.profile_wall_progress).setVisibility(0);
        }
    }

    private void buildInfoItems() {
        String bd;
        this.infoItems.clear();
        if (this.profile.activity.length() > 0 || this.uid == Global.uid || (this.uid < 0 && this.profile.adminLevel >= 2)) {
            this.infoItems.add(new InfoItem(3, null, this.profile.activity.length() > 0 ? this.profile.activity : getResources().getString(R.string.change_status), null, (this.uid == Global.uid || this.profile.audioStatus != null || (this.uid < 0 && this.profile.adminLevel >= 2 && !this.profile.isDeactivated())) ? "status" : null));
        }
        if (this.uid > 0) {
            if (this.profile.bDay > 0) {
                if (this.profile.bYear > 0) {
                    bd = String.format("%d %s %d", Integer.valueOf(this.profile.bDay), getResources().getStringArray(R.array.months_full)[Math.min(11, this.profile.bMonth - 1)], Integer.valueOf(this.profile.bYear));
                } else {
                    bd = String.format("%d %s", Integer.valueOf(this.profile.bDay), getResources().getStringArray(R.array.months_full)[Math.min(11, this.profile.bMonth - 1)]);
                }
                this.infoItems.add(new InfoItem(0, getResources().getString(R.string.profile_bdate), bd, null, "bdate"));
            }
            if (this.profile.hometown != null) {
                this.infoItems.add(new InfoItem(0, getResources().getString(R.string.profile_hometown), this.profile.hometown, null, null));
            }
            if (this.profile.relation > 0) {
                this.infoItems.add(new InfoItem(0, getResources().getString(R.string.profile_relation), this.profile.relationPartner > 0 ? String.format(getResources().getStringArray(this.profile.profile.f ? R.array.profile_relation_pf : R.array.profile_relation_pm)[this.profile.relation - 1], this.profile.relationPartnerName) : getResources().getStringArray(this.profile.profile.f ? R.array.profile_relation_f : R.array.profile_relation_m)[this.profile.relation - 1], null, this.profile.relationPartner > 0 ? "relation" : null));
            }
            if (this.profile.langs != null) {
                this.infoItems.add(new InfoItem(0, getResources().getString(R.string.personal_langs), this.profile.langs, null, null));
            }
            if (this.profile.relatives.size() > 0) {
                this.infoItems.add(new InfoItem(2, getResources().getString(R.string.profile_info_relatives), null, null, null));
                for (ExtendedUserProfile.Relative rel : this.profile.relatives) {
                    int typeRes = 0;
                    switch (rel.type) {
                        case 0:
                            typeRes = rel.user.f ? R.string.profile_relative_parent_f : R.string.profile_relative_parent_m;
                            break;
                        case 1:
                            typeRes = rel.user.f ? R.string.profile_relative_sibling_f : R.string.profile_relative_sibling_m;
                            break;
                        case 2:
                            typeRes = rel.user.f ? R.string.profile_relative_child_f : R.string.profile_relative_child_m;
                            break;
                        case 3:
                            typeRes = rel.user.f ? R.string.profile_relative_grandparent_f : R.string.profile_relative_grandparent_m;
                            break;
                        case 4:
                            typeRes = rel.user.f ? R.string.profile_relative_grandchild_f : R.string.profile_relative_grandchild_m;
                            break;
                    }
                    this.infoItems.add(new InfoItem(1, getResources().getString(typeRes), rel.user.firstName + " " + rel.user.lastName, rel.user.photo, "relative" + rel.user.uid));
                }
            }
            if (this.profile.city != null || this.profile.mobilePhone != null || this.profile.homePhone != null || this.profile.skype != null || this.profile.instagram != null || this.profile.twitter != null || this.profile.facebookName != null || this.profile.livejournal != null || this.profile.website != null) {
                this.infoItems.add(new InfoItem(2, getResources().getString(R.string.profile_info_contacts), null, null, null));
                if (this.profile.city != null) {
                    this.infoItems.add(new InfoItem(0, getResources().getString(R.string.profile_city), this.profile.city, null, null));
                }
                if (this.profile.mobilePhone != null) {
                    this.infoItems.add(new InfoItem(0, getResources().getString(R.string.profile_mphone), this.profile.mobilePhone, null, "mobilePhone"));
                }
                if (this.profile.homePhone != null) {
                    this.infoItems.add(new InfoItem(0, getResources().getString(R.string.profile_hphone), this.profile.homePhone, null, "homePhone"));
                }
                if (this.profile.skype != null) {
                    this.infoItems.add(new InfoItem(0, getResources().getString(R.string.profile_skype), this.profile.skype, null, "skype"));
                }
                if (this.profile.instagram != null) {
                    this.infoItems.add(new InfoItem(0, getResources().getString(R.string.profile_instagram), this.profile.instagram, null, "instagram"));
                }
                if (this.profile.twitter != null) {
                    this.infoItems.add(new InfoItem(0, getResources().getString(R.string.profile_twitter), this.profile.twitter, null, "twitter"));
                }
                if (this.profile.facebookName != null) {
                    this.infoItems.add(new InfoItem(0, getResources().getString(R.string.profile_facebook), this.profile.facebookName, null, "facebook"));
                }
                if (this.profile.website != null && this.profile.website.length() > 0) {
                    this.infoItems.add(new InfoItem(0, getResources().getString(R.string.group_site), this.profile.website, null, "website"));
                }
                if (this.profile.livejournal != null) {
                    this.infoItems.add(new InfoItem(0, getResources().getString(R.string.profile_livejournal), this.profile.livejournal, null, "livejournal"));
                }
            }
            if (this.profile.schools.size() > 0 || this.profile.universities.size() > 0) {
                this.infoItems.add(new InfoItem(2, getResources().getString(R.string.profile_info_education), null, null, null));
                for (ExtendedUserProfile.School s : this.profile.schools) {
                    if (s != null && s.name != null) {
                        String title = s.name;
                        if (s.graduation > 0) {
                            title = title + " '" + String.format("%02d", Integer.valueOf(s.graduation % 100));
                        }
                        String subtitle = s.city != null ? s.city : "";
                        if ((s.from > 0 || s.to > 0) && subtitle.length() > 0) {
                            subtitle = subtitle + ", ";
                        }
                        if (s.from > 0) {
                            subtitle = subtitle + s.from;
                        }
                        if (s.from > 0 && s.to > 0) {
                            subtitle = subtitle + "-";
                        }
                        if (s.to > 0) {
                            subtitle = subtitle + s.to;
                        }
                        if (s.className != null && s.className.length() > 0) {
                            subtitle = subtitle + " (" + s.className + ")";
                        }
                        if (subtitle != null) {
                            subtitle = subtitle.trim();
                        }
                        if (s.speciality != null) {
                            if (subtitle.length() > 0) {
                                subtitle = subtitle + "\n";
                            }
                            subtitle = subtitle + s.speciality;
                        }
                        this.infoItems.add(new InfoItem(0, s.type, title, subtitle, null));
                    }
                }
                for (ExtendedUserProfile.University u : this.profile.universities) {
                    String title2 = u.name;
                    if (u.graduation > 0) {
                        title2 = title2 + " '" + String.format("%02d", Integer.valueOf(u.graduation % 100));
                    }
                    String subtitle2 = u.faculty != null ? "" + u.faculty : "";
                    if (u.chair != null) {
                        if (subtitle2.length() > 0) {
                            subtitle2 = subtitle2 + "\n";
                        }
                        subtitle2 = subtitle2 + u.chair;
                    }
                    this.infoItems.add(new InfoItem(0, getResources().getString(R.string.profile_university), title2, subtitle2, null));
                }
            }
            if ((this.profile.religion != null && this.profile.religion.length() > 0) || ((this.profile.inspiredBy != null && this.profile.inspiredBy.length() > 0) || this.profile.political > 0 || this.profile.lifeMain > 0 || this.profile.peopleMain > 0 || this.profile.smoking > 0 || this.profile.alcohol > 0)) {
                this.infoItems.add(new InfoItem(2, getResources().getString(R.string.personal), null, null, null));
                if (this.profile.political > 0) {
                    String[] opts = getResources().getStringArray(R.array.personal_politics_options);
                    if (this.profile.political - 1 < opts.length) {
                        this.infoItems.add(new InfoItem(0, getResources().getString(R.string.personal_politics), opts[this.profile.political - 1], null, null));
                    }
                }
                if (this.profile.religion != null && this.profile.religion.length() > 0) {
                    this.infoItems.add(new InfoItem(0, getResources().getString(R.string.personal_religion), this.profile.religion, null, null));
                }
                if (this.profile.lifeMain > 0) {
                    String[] opts2 = getResources().getStringArray(R.array.personal_life_options);
                    if (this.profile.lifeMain - 1 < opts2.length) {
                        this.infoItems.add(new InfoItem(0, getResources().getString(R.string.personal_life), opts2[this.profile.lifeMain - 1], null, null));
                    }
                }
                if (this.profile.peopleMain > 0) {
                    String[] opts3 = getResources().getStringArray(R.array.personal_people_options);
                    if (this.profile.peopleMain - 1 < opts3.length) {
                        this.infoItems.add(new InfoItem(0, getResources().getString(R.string.personal_people), opts3[this.profile.peopleMain - 1], null, null));
                    }
                }
                if (this.profile.smoking > 0) {
                    String[] opts4 = getResources().getStringArray(R.array.personal_views_options);
                    if (this.profile.smoking - 1 < opts4.length) {
                        this.infoItems.add(new InfoItem(0, getResources().getString(R.string.personal_smoking), opts4[this.profile.smoking - 1], null, null));
                    }
                }
                if (this.profile.alcohol > 0) {
                    String[] opts5 = getResources().getStringArray(R.array.personal_views_options);
                    if (this.profile.alcohol - 1 < opts5.length) {
                        this.infoItems.add(new InfoItem(0, getResources().getString(R.string.personal_alcohol), opts5[this.profile.alcohol - 1], null, null));
                    }
                }
                if (this.profile.inspiredBy != null && this.profile.inspiredBy.length() > 0) {
                    this.infoItems.add(new InfoItem(0, getResources().getString(R.string.personal_inspiration), this.profile.inspiredBy, null, null));
                }
            }
            if (this.profile.activities != null || this.profile.interests != null || this.profile.music != null || this.profile.movies != null || this.profile.tv != null || this.profile.books != null || this.profile.games != null || this.profile.quotations != null || this.profile.about != null) {
                this.infoItems.add(new InfoItem(2, getResources().getString(R.string.profile_info_personal), null, null, null));
                if (this.profile.activities != null) {
                    this.infoItems.add(new InfoItem(0, getResources().getString(R.string.profile_occupation), this.profile.activities, null, null));
                }
                if (this.profile.interests != null) {
                    this.infoItems.add(new InfoItem(0, getResources().getString(R.string.profile_interests), this.profile.interests, null, null));
                }
                if (this.profile.music != null) {
                    this.infoItems.add(new InfoItem(0, getResources().getString(R.string.profile_music), this.profile.music, null, null));
                }
                if (this.profile.movies != null) {
                    this.infoItems.add(new InfoItem(0, getResources().getString(R.string.profile_movies), this.profile.movies, null, null));
                }
                if (this.profile.tv != null) {
                    this.infoItems.add(new InfoItem(0, getResources().getString(R.string.profile_tv), this.profile.tv, null, null));
                }
                if (this.profile.books != null) {
                    this.infoItems.add(new InfoItem(0, getResources().getString(R.string.profile_books), this.profile.books, null, null));
                }
                if (this.profile.games != null) {
                    this.infoItems.add(new InfoItem(0, getResources().getString(R.string.profile_games), this.profile.games, null, null));
                }
                if (this.profile.quotations != null) {
                    this.infoItems.add(new InfoItem(0, getResources().getString(R.string.profile_quotations), this.profile.quotations, null, null));
                }
                if (this.profile.about != null) {
                    this.infoItems.add(new InfoItem(0, getResources().getString(R.string.profile_about), this.profile.about, null, null));
                }
            }
            int subscriptions = (this.profile.counters.containsKey("pages") ? this.profile.counters.get("pages").intValue() : 0) + (this.profile.counters.containsKey("subscriptions") ? this.profile.counters.get("subscriptions").intValue() : 0);
            int groups = this.profile.counters.containsKey("groups") ? this.profile.counters.get("groups").intValue() : 0;
            int docs = this.profile.counters.containsKey("docs") ? this.profile.counters.get("docs").intValue() : 0;
            if (subscriptions > 0 || groups > 0 || docs > 0) {
                this.infoItems.add(new InfoItem(2, getResources().getString(R.string.sett_other), null, null, null));
                if (subscriptions > 0) {
                    this.infoItems.add(new InfoItem(4, getResources().getString(R.string.profile_subscriptions), subscriptions + "", null, "subscriptions"));
                }
                if (groups > 0) {
                    this.infoItems.add(new InfoItem(4, getResources().getString(R.string.groups), groups + "", null, "groups"));
                }
                if (docs > 0) {
                    this.infoItems.add(new InfoItem(4, getResources().getString(R.string.docs), docs + "", null, "docs"));
                }
            }
            if (this.profile.gifts != null && !this.profile.gifts.isEmpty()) {
                this.infoItems.add(new InfoItem(2, getResources().getQuantityString(R.plurals.gifts, this.profile.gifts.total(), Integer.valueOf(this.profile.gifts.total())), null, null, null));
                this.infoItems.add(new InfoItem(5, null, null, null, "gifts"));
                return;
            }
            return;
        }
        if (this.profile.about != null && this.profile.about.length() > 0) {
            this.infoItems.add(new InfoItem(0, getResources().getString(R.string.group_descr), LinkParser.parseLinks(this.profile.about, 3), null, null));
        }
        if (this.profile.website != null && this.profile.website.length() > 0) {
            this.infoItems.add(new InfoItem(0, getResources().getString(R.string.group_site), this.profile.website, null, "website"));
        }
        if (this.profile.eventStartTime > 0) {
            this.infoItems.add(new InfoItem(0, getResources().getString(R.string.group_start_date), TimeUtils.langDate(this.profile.eventStartTime), null, "time"));
        }
        if (this.profile.eventEndTime > 0) {
            this.infoItems.add(new InfoItem(0, getResources().getString(R.string.group_end_date), TimeUtils.langDate(this.profile.eventEndTime), null, "time"));
        }
        if (this.profile.city != null && this.profile.city.length() > 0) {
            this.infoItems.add(new InfoItem(0, getResources().getString(this.profile.groupType == 1 ? R.string.group_event_location : R.string.group_place), this.profile.city, null, this.profile.lat != -9000.0d ? "place" : null));
        }
        if (this.profile.links != null && this.profile.links.size() > 0) {
            this.infoItems.add(new InfoItem(2, getResources().getString(R.string.group_links), null, null, null));
            for (ExtendedUserProfile.Link link : this.profile.links) {
                this.infoItems.add(new InfoItem(1, link.subtitle, link.title, link.photo, "vklink://view/?" + link.url));
            }
        }
        if (this.profile.contacts != null && this.profile.contacts.size() > 0) {
            this.infoItems.add(new InfoItem(2, getResources().getString(R.string.group_contacts), null, null, null));
            for (ExtendedUserProfile.Contact contact : this.profile.contacts) {
                if (contact.user != null) {
                    this.infoItems.add(new InfoItem(1, contact.title, contact.user.fullName, contact.user.photo, "contact" + contact.user.uid));
                } else {
                    this.infoItems.add(new InfoItem(1, contact.title, contact.email, "http://openvk.xyz/images/contact_50.gif", "mailto:" + contact.email));
                }
            }
        }
        if (this.profile.mobilePhone != null && this.profile.mobilePhone.length() > 0) {
            this.infoItems.add(new InfoItem(0, null, this.profile.mobilePhone, null, "wiki"));
        }
        int docs2 = this.profile.counters.containsKey("docs") ? this.profile.counters.get("docs").intValue() : 0;
        if (docs2 > 0) {
            this.infoItems.add(new InfoItem(2, getResources().getString(R.string.sett_other), null, null, null));
            if (docs2 > 0) {
                this.infoItems.add(new InfoItem(4, getResources().getString(R.string.docs), docs2 + "", null, "docs"));
            }
        }
    }

    public void updatePostsButtons(int postponed, int suggested) {
        this.profile.postponedCount += postponed;
        this.profile.suggestedCount += suggested;
        updatePostsButtons();
        updateList();
        if (this.uid == Global.uid) {
            getActivity().getSharedPreferences(null, 0).edit().putInt("postponed_count", this.profile.postponedCount).commit();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updatePostsButtons() {
        this.headerItems.remove(this.postponedView);
        this.headerItems.remove(this.suggestsView);
        if (this.profile.postponedCount > 0) {
            ((TextView) this.postponedView.findViewById(R.id.text)).setText(getResources().getQuantityString(R.plurals.postponed_posts, this.profile.postponedCount, Integer.valueOf(this.profile.postponedCount)));
            this.headerItems.add(this.postponedView);
        }
        if (this.profile.suggestedCount > 0) {
            ((TextView) this.suggestsView.findViewById(R.id.text)).setText(getResources().getQuantityString(this.profile.canPost ? R.plurals.suggested_posts : R.plurals.suggested_posts_by_me, this.profile.suggestedCount, Integer.valueOf(this.profile.suggestedCount)));
            this.headerItems.add(this.suggestsView);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toggleExtendedInfo() {
        this.showExtended = !this.showExtended;
        View arrow = this.headerView.findViewById(R.id.profile_expand);
        if (Build.VERSION.SDK_INT >= 11) {
            float[] fArr = new float[2];
            fArr[0] = this.showExtended ? 0.0f : -180.0f;
            fArr[1] = this.showExtended ? -180.0f : 0.0f;
            ObjectAnimator.ofFloat(arrow, "rotation", fArr).setDuration(300L).start();
        } else {
            RotateAnimation anim = new RotateAnimation(this.showExtended ? 0.0f : -180.0f, this.showExtended ? -180.0f : 0.0f, 1, 0.5f, 1, 0.5f);
            anim.setFillAfter(true);
            anim.setDuration(300L);
            arrow.startAnimation(anim);
        }
        this.infoAdapter.notifyDataSetChanged();
        this.imgLoader.updateImages();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showNewPost() {
        if (Auth.ensureLoggedIn(getActivity())) {
            Intent intent = new Intent(getActivity(), (Class<?>) NewPostActivity.class);
            intent.putExtra(GiftCategoryFragment.Extra.User, this.uid);
            if (this.uid < 0) {
                intent.putExtra("group_title", this.profile.profile.fullName);
                intent.putExtra("group_photo", this.profile.profile.photo);
                if (this.profile.groupType == 2 || !this.profile.canSeeAllPosts) {
                    intent.putExtra("public", true);
                }
            }
            if (!this.profile.canPost && this.uid < 0 && this.profile.adminLevel < 2) {
                intent.putExtra("suggest", true);
            }
            startActivity(intent);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openAudioStatus() {
        if (Auth.ensureLoggedIn(getActivity())) {
            Intent intent = new Intent(getActivity(), (Class<?>) AudioPlayerService.class);
            intent.putExtra("action", 2);
            intent.putExtra("act_uid", this.uid);
            intent.putExtra("list", new AudioFile[]{this.profile.audioStatus});
            intent.putExtra("referer", "status");
            getActivity().startService(intent);
            Intent intent2 = new Intent(getActivity(), (Class<?>) AudioPlayerService.class);
            intent2.putExtra("action", 4);
            getActivity().startService(intent2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showStatusEditDlg(CharSequence text) {
        final EditText ed = new EditText(getActivity());
        ed.setLines(4);
        ed.setGravity(51);
        ed.setText(text);
        ed.setSelection(text.length());
        AlertDialog dlg = new VKAlertDialog.Builder(getActivity()).setTitle(R.string.status).setView(ed).setPositiveButton(R.string.save, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.19
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                ProfileFragment.this.setStatus(ed.getText().toString());
            }
        }).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).create();
        dlg.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.20
            @Override // android.content.DialogInterface.OnShowListener
            public void onShow(DialogInterface dialog) {
                InputMethodManager imm = (InputMethodManager) ProfileFragment.this.getActivity().getSystemService("input_method");
                imm.showSoftInput(ed, 1);
            }
        });
        dlg.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setStatus(final String status) {
        new StatusSet(status, this.uid < 0 ? -this.uid : 0).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.ProfileFragment.21
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                ProfileFragment.this.profile.activity = status;
                ((InfoItem) ProfileFragment.this.infoItems.get(0)).data = status.length() > 0 ? status : ProfileFragment.this.getResources().getString(R.string.change_status);
                ((TextView) ProfileFragment.this.headerView.findViewById(R.id.profile_activity)).setText(status.length() > 0 ? ProfileFragment.this.profile.activity : ProfileFragment.this.infoLine);
                ProfileFragment.this.updateList();
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse err) {
                super.fail(err);
                ProfileFragment.this.showStatusEditDlg(status);
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addFriend() {
        if (this.profile.can_send_friend_request) {
            final View alertView = View.inflate(getActivity(), R.layout.add_friend_alert, null);
            ((TextView) alertView.findViewById(R.id.add_friend_text)).setText(getResources().getString(this.profile.profile.f ? R.string.add_friend_explain_f : R.string.add_friend_explain_m, this.profile.profile.firstName + " " + this.profile.profile.lastName));
            new VKAlertDialog.Builder(getActivity()).setTitle(R.string.profile_add_friend).setView(alertView).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.22
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    String msg = ((TextView) alertView.findViewById(R.id.add_friend_msg)).getText().toString();
                    ProfileFragment.this.doAddFriend(msg);
                }
            }).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).show();
            return;
        }
        doAddFriend(null);
    }

    /* JADX INFO: renamed from: com.vkontakte.android.fragments.ProfileFragment$23, reason: invalid class name */
    class AnonymousClass23 implements Callback<Integer> {
        final /* synthetic */ String val$msg;

        AnonymousClass23(String str) {
            this.val$msg = str;
        }

        @Override // com.vkontakte.android.api.Callback
        public void success(Integer result) {
            String msg = null;
            if (result.intValue() == 1) {
                if (ProfileFragment.this.profile.can_send_friend_request) {
                    msg = ProfileFragment.this.getResources().getString(ProfileFragment.this.profile.profile.f ? R.string.add_friend_sent_f : R.string.add_friend_sent_m, ProfileFragment.this.profile.profile.firstName);
                }
                ProfileFragment.this.profile.friendStatus = 1;
            }
            if (result.intValue() == 2) {
                msg = ProfileFragment.this.getResources().getString(R.string.add_friend_accepted);
                ProfileFragment.this.profile.friendStatus = 3;
                Friends.addLocally(ProfileFragment.this.profile.profile);
            }
            if (result.intValue() == 4) {
                msg = ProfileFragment.this.getResources().getString(R.string.add_friend_already_sent);
                ProfileFragment.this.profile.friendStatus = 1;
            }
            if (msg != null) {
                Toast.makeText(ProfileFragment.this.getActivity(), msg, 1).show();
            }
            ProfileFragment.this.updateButtons();
        }

        @Override // com.vkontakte.android.api.Callback
        public void fail(APIRequest.ErrorResponse error) {
            if (error.code == 175) {
                new VKAlertDialog.Builder(ProfileFragment.this.getActivity()).setTitle(R.string.error).setMessage(ProfileFragment.this.getResources().getString(ProfileFragment.this.profile.profile.f ? R.string.add_friend_blacklisted_me_f : R.string.add_friend_blacklisted_me_m, ProfileFragment.this.profile.firstNameDat + " " + ProfileFragment.this.profile.lastNameDat)).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
            } else if (error.code == 176) {
                new VKAlertDialog.Builder(ProfileFragment.this.getActivity()).setTitle(R.string.error).setMessage(ProfileFragment.this.getResources().getString(ProfileFragment.this.profile.profile.f ? R.string.add_friend_blacklisted_f : R.string.add_friend_blacklisted_m, ProfileFragment.this.profile.firstNameAcc + " " + ProfileFragment.this.profile.lastNameAcc)).setPositiveButton(R.string.unblock_and_continue, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.23.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                        new AccountBanUser(ProfileFragment.this.uid, false).setCallback(new ResultlessCallback(ProfileFragment.this) { // from class: com.vkontakte.android.fragments.ProfileFragment.23.1.1
                            @Override // com.vkontakte.android.api.ResultlessCallback
                            public void success() {
                                ProfileFragment.this.profile.blacklisted = false;
                                ProfileFragment.this.getActivity().invalidateOptionsMenu();
                                ProfileFragment.this.doAddFriend(AnonymousClass23.this.val$msg);
                            }
                        }).wrapProgress(ProfileFragment.this.getActivity()).exec(ProfileFragment.this.getActivity());
                    }
                }).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).show();
            } else {
                new VKAlertDialog.Builder(ProfileFragment.this.getActivity()).setTitle(R.string.error).setMessage(R.string.err_text).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doAddFriend(@Nullable String msg) {
        new FriendsAdd(this.uid, msg).setCallback(new AnonymousClass23(msg)).wrapProgress(getActivity()).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void joinGroup(boolean sure) {
        new GroupsJoin(-this.uid, !sure).setCallback(new ResultlessCallback((Activity) null) { // from class: com.vkontakte.android.fragments.ProfileFragment.24
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                ProfileFragment.this.onRefreshStarted(ProfileFragment.this.contentView);
                ProfileFragment.this.updateButtons();
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                new VKAlertDialog.Builder(ProfileFragment.this.getActivity()).setTitle(R.string.error).setMessage(error.code == 15 ? R.string.page_blacklist : R.string.err_text).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    private void removeFriend() {
        new VKAlertDialog.Builder(getActivity()).setTitle(R.string.delete_friend).setMessage(getResources().getString(R.string.delete_friend_confirm, this.profile.firstNameAcc + " " + this.profile.lastNameAcc)).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.25
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                ProfileFragment.this.doRemoveFriend();
            }
        }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doRemoveFriend() {
        new FriendsDelete(this.uid).setCallback(new Callback<Integer>() { // from class: com.vkontakte.android.fragments.ProfileFragment.26
            @Override // com.vkontakte.android.api.Callback
            public void success(Integer result) {
                if (ProfileFragment.this.profile.friendStatus == 3) {
                    ProfileFragment.this.profile.friendStatus = 2;
                    Toast.makeText(ProfileFragment.this.getActivity(), ProfileFragment.this.getResources().getString(ProfileFragment.this.profile.profile.f ? R.string.friend_deleted_f : R.string.friend_deleted_m, ProfileFragment.this.profile.profile.firstName + " " + ProfileFragment.this.profile.profile.lastName), 1).show();
                }
                if (ProfileFragment.this.profile.friendStatus == 1) {
                    ProfileFragment.this.profile.friendStatus = 0;
                    if (ProfileFragment.this.profile.can_send_friend_request) {
                        Toast.makeText(ProfileFragment.this.getActivity(), ProfileFragment.this.getResources().getString(R.string.friend_request_canceled, ProfileFragment.this.profile.profile.firstName + " " + ProfileFragment.this.profile.profile.lastName), 1).show();
                    }
                }
                ProfileFragment.this.updateButtons();
                Friends.removeLocally(ProfileFragment.this.uid);
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                new VKAlertDialog.Builder(ProfileFragment.this.getActivity()).setTitle(R.string.error).setMessage(R.string.err_text).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void leaveGroup() {
        if (this.profile.groupAccess == 0 || this.profile.friendStatus == 3) {
            doLeaveGroup();
        } else {
            new VKAlertDialog.Builder(getActivity()).setTitle(R.string.leave_group).setMessage(R.string.leave_closed_group_confirm).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.27
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    ProfileFragment.this.doLeaveGroup();
                }
            }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doLeaveGroup() {
        new GroupsLeave(-this.uid).setCallback(new ResultlessCallback((Activity) null) { // from class: com.vkontakte.android.fragments.ProfileFragment.28
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                ProfileFragment.this.profile.friendStatus = 0;
                ProfileFragment.this.onRefreshStarted(ProfileFragment.this.contentView);
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                new VKAlertDialog.Builder(ProfileFragment.this.getActivity()).setTitle(R.string.error).setMessage(R.string.err_text).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    private void addToFavorites() {
        (this.uid > 0 ? new FaveAddUser(this.uid) : new FaveAddGroup(Math.abs(this.uid))).setCallback(new SimpleCallback<Boolean>() { // from class: com.vkontakte.android.fragments.ProfileFragment.29
            @Override // com.vkontakte.android.api.Callback
            public void success(Boolean result) {
                ProfileFragment.this.profile.isFavorite = true;
                Activity activity = ProfileFragment.this.getActivity();
                if (activity != null) {
                    ProfileFragment.this.getActivity().invalidateOptionsMenu();
                    Toast.makeText(activity, R.string.favorites_add_success, 0).show();
                }
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    private void removeFromFavorites() {
        (this.uid > 0 ? new FaveRemoveUser(this.uid) : new FaveRemoveGroup(Math.abs(this.uid))).setCallback(new SimpleCallback<Boolean>() { // from class: com.vkontakte.android.fragments.ProfileFragment.30
            @Override // com.vkontakte.android.api.Callback
            public void success(Boolean result) {
                ProfileFragment.this.profile.isFavorite = false;
                Activity activity = ProfileFragment.this.getActivity();
                if (activity != null) {
                    ProfileFragment.this.getActivity().invalidateOptionsMenu();
                    Toast.makeText(activity, R.string.favorites_remove_success, 0).show();
                }
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    private void copyLink() {
        if (this.profile != null) {
            ClipboardManager cm = (ClipboardManager) getActivity().getSystemService("clipboard");
            cm.setText("http://openvk.xyz/" + this.profile.screenName);
            Toast.makeText(getActivity(), R.string.link_copied, 0).show();
        }
    }

    private void openInBrowser() {
        startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://openvk.xyz/" + this.profile.screenName)));
    }

    private void toggleBlacklist() {
        if (!this.profile.blacklisted) {
            new VKAlertDialog.Builder(getActivity()).setMessage(getResources().getString(R.string.confirm_block_user, this.profile.firstNameAcc + " " + this.profile.lastNameAcc)).setTitle(R.string.confirm).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.ProfileFragment.31
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    ProfileFragment.this.doToggleBlacklist();
                }
            }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
        } else {
            doToggleBlacklist();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doToggleBlacklist() {
        new AccountBanUser(this.uid, !this.profile.blacklisted).setCallback(new ResultlessCallback(this) { // from class: com.vkontakte.android.fragments.ProfileFragment.32
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                int i;
                ProfileFragment.this.profile.blacklisted = !ProfileFragment.this.profile.blacklisted;
                ProfileFragment.this.getActivity().invalidateOptionsMenu();
                Activity activity = ProfileFragment.this.getActivity();
                Resources resources = ProfileFragment.this.getResources();
                if (!ProfileFragment.this.profile.blacklisted) {
                    i = ProfileFragment.this.profile.profile.f ? R.string.user_unblocked_f : R.string.user_unblocked_m;
                } else {
                    i = ProfileFragment.this.profile.profile.f ? R.string.user_blocked_f : R.string.user_blocked_m;
                }
                Toast.makeText(activity, resources.getString(i, ProfileFragment.this.profile.profile.fullName), 0).show();
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadWall(int _offset, final int count) {
        if (_offset > 0) {
            _offset = this.offset;
        }
        final int offset = _offset;
        this.currentRequest = new WallGet(this.uid, offset, count, this.ownerOnly, false).setCallback(new SimpleCallback<WallGet.Result>(this) { // from class: com.vkontakte.android.fragments.ProfileFragment.33
            @Override // com.vkontakte.android.api.Callback
            public void success(WallGet.Result res) {
                if (ProfileFragment.this.getActivity() != null) {
                    if (offset == 0) {
                        ProfileFragment.this.profile.postponedCount = res.postponedCount;
                        ProfileFragment.this.profile.suggestedCount = res.suggestedCount;
                        ProfileFragment.this.updatePostsButtons();
                    }
                    if (ProfileFragment.this.refreshing && res.news.size() > 0 && res.news.get(0).flag(1024)) {
                        ProfileFragment.this.fixedPostId = res.news.get(0).postID;
                    }
                    Iterator<NewsEntry> it2 = res.news.iterator();
                    while (true) {
                        if (!it2.hasNext()) {
                            break;
                        }
                        NewsEntry p = it2.next();
                        if (p.postID == ProfileFragment.this.fixedPostId && !p.flag(1024)) {
                            res.news.remove(p);
                            break;
                        }
                    }
                    if (ProfileFragment.this.contentView != null) {
                        if (res.news.total() == 0) {
                            if (!ProfileFragment.this.headerItems.contains(ProfileFragment.this.emptyText)) {
                                ProfileFragment.this.headerItems.add(ProfileFragment.this.emptyText);
                            }
                            ProfileFragment.this.emptyText.setText(ProfileFragment.this.uid == Global.uid ? R.string.wall_empty_my : R.string.wall_empty);
                        } else {
                            ProfileFragment.this.headerItems.remove(ProfileFragment.this.emptyText);
                        }
                    }
                    if (offset == 0 && ProfileFragment.this.selector != null) {
                        ProfileFragment.this.selector.findViewById(R.id.profile_wall_post_btn).setVisibility(ProfileFragment.this.profile.canPost ? 0 : 4);
                        ProfileFragment.this.selector.findViewById(R.id.profile_wall_progress).setVisibility(8);
                    }
                    ProfileFragment.this.offset += count;
                    if ((ProfileFragment.this.uid == 0 || ProfileFragment.this.uid == Global.uid) && ProfileFragment.this.refreshing) {
                        if (ProfileFragment.this.ownerOnly == (!ProfileFragment.this.profile.showAllPosts) && ProfileFragment.this.getActivity() != null) {
                            ProfileFragment.this.getActivity().getSharedPreferences(null, 0).edit().putInt("postponed_count", res.postponedCount).commit();
                        }
                    }
                    if (!ProfileFragment.this.refreshing) {
                        Iterator<NewsEntry> itr = res.news.iterator();
                        while (itr.hasNext()) {
                            NewsEntry e = itr.next();
                            boolean removed = false;
                            Iterator it3 = ProfileFragment.this.data.iterator();
                            while (true) {
                                if (!it3.hasNext()) {
                                    break;
                                }
                                NewsEntry ee = (NewsEntry) it3.next();
                                if (e.postID == ee.postID) {
                                    itr.remove();
                                    removed = true;
                                    break;
                                }
                            }
                            if (!removed) {
                                Iterator it4 = ProfileFragment.this.preloadedData.iterator();
                                while (true) {
                                    if (!it4.hasNext()) {
                                        break;
                                    }
                                    NewsEntry ee2 = (NewsEntry) it4.next();
                                    if (e.postID == ee2.postID) {
                                        itr.remove();
                                        removed = true;
                                        break;
                                    }
                                }
                                if (removed) {
                                }
                            }
                        }
                    }
                    ProfileFragment.this.onDataLoaded(res.news, res.news.size() > 0);
                }
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse err) {
                ProfileFragment.this.currentRequest = null;
                if (err.code == 18 || err.code == 15) {
                    if (ProfileFragment.this.emptyText != null) {
                        if (err.code == 18) {
                            ProfileFragment.this.emptyText.setText(R.string.page_deleted);
                        }
                        if (err.code == 15) {
                            if (err.message.contains("is disabled")) {
                                ProfileFragment.this.emptyText.setText("");
                            } else {
                                ProfileFragment.this.emptyText.setText(R.string.page_blacklist);
                            }
                        }
                        if (!ProfileFragment.this.headerItems.contains(ProfileFragment.this.emptyText)) {
                            ProfileFragment.this.headerItems.add(ProfileFragment.this.emptyText);
                        }
                        ProfileFragment.this.onDataLoaded(new ArrayList(), false);
                        ProfileFragment.this.setRefreshEnabled(ProfileFragment.this.uid < 0);
                        ProfileFragment.this.headerItems.remove(ProfileFragment.this.selector);
                        if (ProfileFragment.this.uid > 0) {
                            ProfileFragment.this.profile.friendStatus = -1;
                        }
                        ProfileFragment.this.updateButtons();
                        ProfileFragment.this.getActivity().invalidateOptionsMenu();
                        return;
                    }
                    return;
                }
                ProfileFragment.this.onError(err);
            }
        }).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendAppIndexing() {
        if (this.uid >= 0 || this.profile.groupAccess == 0) {
            this.googleApiClient = new GoogleApiClient.Builder(getActivity()).addApi(AppIndex.APP_INDEX_API).build();
            this.googleApiClient.connect();
            Uri appBaseUri = Uri.parse("android-app://com.vkontakte.android/vkontakte/openvk.xyz/");
            Uri webBaseUri = Uri.parse("http://openvk.xyz/");
            ArrayList<AppIndexApi.AppIndexingLink> links = new ArrayList<>();
            String title = this.uid < 0 ? this.profile.profile.fullName : this.profile.profile.firstName + " " + this.profile.profile.lastName;
            this.indexingAppUri = appBaseUri.buildUpon().appendPath(this.profile.screenName).build();
            this.indexingWebUri = webBaseUri.buildUpon().appendPath(this.profile.screenName).build();
            AppIndex.AppIndexApi.view(this.googleApiClient, getActivity(), this.indexingAppUri, title, this.indexingWebUri, links);
        }
    }

    @Override // com.vkontakte.android.fragments.PostListFragment
    protected int getPostsOffset() {
        return this.infoAdapter.getCount();
    }

    private class ProfileInfoAdapter extends BaseAdapter {
        private ProfileInfoAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return (ProfileFragment.this.showExtended ? ProfileFragment.this.infoItems.size() : 0) + 1 + (ProfileFragment.this.headerItems != null ? ProfileFragment.this.headerItems.size() : 0);
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return 0L;
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean isEnabled(int item) {
            return false;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getViewTypeCount() {
            return 15;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getItemViewType(int pos) {
            if (pos == 0) {
                return 0;
            }
            int ipos = (pos - (ProfileFragment.this.showExtended ? ProfileFragment.this.infoItems.size() : 0)) - 1;
            if (ipos == 0) {
                return 7;
            }
            if (ipos == 1) {
                return 8;
            }
            if (ipos == 2) {
                return 9;
            }
            if (ipos == 3) {
                return 10;
            }
            if (ipos == 4) {
                return 11;
            }
            if (ipos == 5) {
                return 12;
            }
            if (ipos != 6) {
                if (pos - 1 < ProfileFragment.this.infoItems.size()) {
                    return ((InfoItem) ProfileFragment.this.infoItems.get(pos - 1)).type + 1;
                }
                return 0;
            }
            return 13;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            if (position == 0) {
                if (ProfileFragment.this.profile == null || !ProfileFragment.this.imgLoader.isAlreadyLoaded(ProfileFragment.this.profile.bigPhoto)) {
                    ((ImageView) ProfileFragment.this.headerView.findViewById(R.id.profile_photo)).setImageResource(ProfileFragment.this.uid < 0 ? R.drawable.group_placeholder_profile : R.drawable.user_placeholder_profile);
                } else {
                    ((ImageView) ProfileFragment.this.headerView.findViewById(R.id.profile_photo)).setImageBitmap(ProfileFragment.this.imgLoader.get(ProfileFragment.this.profile.bigPhoto));
                }
                return ProfileFragment.this.headerView;
            }
            int ipos = (position - (ProfileFragment.this.showExtended ? ProfileFragment.this.infoItems.size() : 0)) - 1;
            if (ipos >= 0) {
                return (View) ProfileFragment.this.headerItems.get(ipos);
            }
            if (ProfileFragment.this.showExtended) {
                View view = convertView;
                InfoItem item = (InfoItem) ProfileFragment.this.infoItems.get(position - 1);
                if (view == null) {
                    int r = R.layout.profile_info_item;
                    switch (item.type) {
                        case 0:
                        case 3:
                            r = R.layout.profile_info_item;
                            break;
                        case 1:
                            r = R.layout.profile_info_relative;
                            break;
                        case 2:
                            r = R.layout.profile_info_section_header;
                            break;
                        case 4:
                            r = R.layout.profile_info_counter;
                            break;
                        case 5:
                            r = R.layout.profile_info_gifts;
                            break;
                    }
                    view = View.inflate(ProfileFragment.this.getActivity(), r, null);
                    view.setOnClickListener(ProfileFragment.this.infoItemClickListener);
                }
                view.setTag(item.tag);
                view.setClickable(item.tag != null);
                if (item.type != 2) {
                    if (item.type == 3) {
                        view.setBackgroundDrawable(new ProfileInfoItemBgDrawable(false, true, true));
                        ((TextView) view.findViewById(R.id.profile_info_text)).setTextColor(ProfileFragment.this.profile.activity.length() > 0 ? ViewCompat.MEASURED_STATE_MASK : 1711276032);
                    } else if (position - 1 != 0 && (position - 1 != 1 || ((InfoItem) ProfileFragment.this.infoItems.get(position - 2)).type != 3)) {
                        if (position - 1 == ProfileFragment.this.infoItems.size() - 1) {
                            view.setBackgroundDrawable(new ProfileInfoItemBgDrawable(position + (-2) < 0 || ((InfoItem) ProfileFragment.this.infoItems.get(position + (-2))).type != 2, false, true));
                        } else {
                            view.setBackgroundDrawable(new ProfileInfoItemBgDrawable(position + (-2) < 0 || ((InfoItem) ProfileFragment.this.infoItems.get(position + (-2))).type != 2, false, false));
                        }
                    } else {
                        view.setBackgroundDrawable(new ProfileInfoItemBgDrawable(false, true, position == ProfileFragment.this.infoItems.size()));
                    }
                } else {
                    view.setBackgroundDrawable(new ProfileInfoHeaderBgDrawable(position + (-1) == 0 || (position + (-1) == 1 && ((InfoItem) ProfileFragment.this.infoItems.get(position + (-2))).type == 3)));
                }
                if (item.type == 5) {
                    if (ProfileFragment.this.profile != null && ProfileFragment.this.profile.gifts != null) {
                        ((ProfileGiftsView) view).setGifts(ProfileFragment.this.profile.gifts);
                        return view;
                    }
                    return view;
                }
                if (item.title != null) {
                    ((TextView) view.findViewById(R.id.profile_info_title)).setText(Build.VERSION.SDK_INT >= 14 ? item.title : item.title.toUpperCase());
                }
                view.findViewById(R.id.profile_info_title).setVisibility(item.title != null ? 0 : 8);
                if (item.data != null) {
                    ((TextView) view.findViewById(R.id.profile_info_text)).setText(item.data);
                    ((TextView) view.findViewById(R.id.profile_info_text)).setMovementMethod(item.tag == null ? LinkMovementMethod.getInstance() : null);
                }
                if (item.subData != null && item.type != 1) {
                    ((TextView) view.findViewById(R.id.profile_info_subtext)).setText(item.subData);
                }
                if (item.type == 0 || item.type == 1 || item.type == 3) {
                    view.findViewById(R.id.profile_info_text).setVisibility(item.data != null ? 0 : 8);
                }
                if (item.type == 0 || item.type == 3) {
                    view.findViewById(R.id.profile_info_subtext).setVisibility(item.subData != null ? 0 : 8);
                }
                if (item.type == 0) {
                    ((TextView) view.findViewById(R.id.profile_info_text)).setTextIsSelectable(item.tag == null);
                }
                if (item.type == 1) {
                    if (ProfileFragment.this.imgLoader.isAlreadyLoaded(item.subData)) {
                        ((ImageView) view.findViewById(R.id.profile_info_photo)).setImageBitmap(ProfileFragment.this.imgLoader.get(item.subData));
                    } else {
                        ((ImageView) view.findViewById(R.id.profile_info_photo)).setImageResource(R.drawable.user_placeholder);
                    }
                    if (!ProfileFragment.this.relativesViews.contains(view)) {
                        ProfileFragment.this.relativesViews.add(view);
                        return view;
                    }
                    return view;
                }
                return view;
            }
            return null;
        }
    }

    private class ProfileImagesAdapter implements ListImageLoaderAdapter {
        private ProfileImagesAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return (ProfileFragment.this.showExtended ? ProfileFragment.this.infoItems.size() : 0) + 1 + ProfileFragment.this.headerItems.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            if (item == 0) {
                return 1;
            }
            return (!ProfileFragment.this.showExtended || item <= 0 || item + (-1) >= ProfileFragment.this.infoItems.size() || ((InfoItem) ProfileFragment.this.infoItems.get(item + (-1))).type != 1) ? 0 : 1;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            if (item == 0) {
                return ProfileFragment.this.profile.bigPhoto;
            }
            if (ProfileFragment.this.showExtended && item > 0 && item - 1 < ProfileFragment.this.infoItems.size() && ((InfoItem) ProfileFragment.this.infoItems.get(item - 1)).type == 1) {
                return ((InfoItem) ProfileFragment.this.infoItems.get(item - 1)).subData;
            }
            return null;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            View vv;
            if (item == 0) {
                ((ImageView) ProfileFragment.this.headerView.findViewById(R.id.profile_photo)).setImageBitmap(bitmap);
            }
            if (ProfileFragment.this.showExtended && item > 0 && item - 1 < ProfileFragment.this.infoItems.size() && ((InfoItem) ProfileFragment.this.infoItems.get(item - 1)).type == 1) {
                View rv = null;
                Iterator it2 = ProfileFragment.this.relativesViews.iterator();
                while (true) {
                    if (!it2.hasNext()) {
                        break;
                    }
                    View v = (View) it2.next();
                    if (((InfoItem) ProfileFragment.this.infoItems.get(item - 1)).tag.equals(v.getTag())) {
                        rv = v;
                        break;
                    }
                }
                if (rv != null && (vv = rv.findViewById(R.id.profile_info_photo)) != null) {
                    ((ImageView) vv).setImageBitmap(bitmap);
                }
            }
        }
    }

    private static class InfoItem {
        public static final int TYPE_COUNTER = 4;
        public static final int TYPE_GIFTS = 5;
        public static final int TYPE_HEADER = 2;
        public static final int TYPE_REGULAR = 0;
        public static final int TYPE_RELATIVE = 1;
        public static final int TYPE_STATUS = 3;
        public CharSequence data;
        public String subData;
        public String tag;
        public String title;
        public int type;

        public InfoItem() {
        }

        public InfoItem(int _type, String _title, CharSequence _data, String _subdata, String _tag) {
            this.type = _type;
            this.title = _title;
            this.data = _data;
            this.subData = _subdata;
            this.tag = _tag;
        }
    }
}
