package com.vkontakte.android.fragments;

import android.app.ActionBar;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.text.ClipboardManager;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.facebook.android.Facebook;
import com.vkontakte.android.ActivityUtils;
import com.vkontakte.android.Auth;
import com.vkontakte.android.FragmentWrapperActivity;
import com.vkontakte.android.GeoAttachment;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImageCache;
import com.vkontakte.android.Log;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.NetworkStateReceiver;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.Photo;
import com.vkontakte.android.PhotoAttachment;
import com.vkontakte.android.PhotoTag;
import com.vkontakte.android.PhotoViewerActivity;
import com.vkontakte.android.R;
import com.vkontakte.android.ReportContentActivity;
import com.vkontakte.android.RepostActivity;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.ViewUtils;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.PhotoAlbum;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.fave.FaveGetPhotos;
import com.vkontakte.android.api.photos.GetFullPhotoList;
import com.vkontakte.android.api.photos.PhotosCopy;
import com.vkontakte.android.api.photos.PhotosDelete;
import com.vkontakte.android.api.photos.PhotosEdit;
import com.vkontakte.android.api.photos.PhotosGet;
import com.vkontakte.android.api.photos.PhotosGetAll;
import com.vkontakte.android.api.photos.PhotosGetInfo;
import com.vkontakte.android.api.photos.PhotosGetTags;
import com.vkontakte.android.api.photos.PhotosGetUserPhotos;
import com.vkontakte.android.api.photos.PhotosMakeCover;
import com.vkontakte.android.api.photos.PhotosMove;
import com.vkontakte.android.api.wall.WallLike;
import com.vkontakte.android.cache.NewsfeedCache;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.data.Groups;
import com.vkontakte.android.data.Posts;
import com.vkontakte.android.data.VKList;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import com.vkontakte.android.ui.ActionBarHacks;
import com.vkontakte.android.ui.PhotoView;
import com.vkontakte.android.ui.SimpleInsetDrawable;
import com.vkontakte.android.upload.Upload;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/* JADX INFO: loaded from: classes.dex */
public class PhotoViewerFragment extends VKFragment implements PhotoView.NavigationListener, PhotoView.DismissListener, PhotoView.ZoomListener {
    public static final String ACTION_UPDATE_ALBUM_COVER = "com.vkontakte.android.UPDATE_ALBUM_COVER";
    public static final String ACTION_UPDATE_PHOTO = "com.vkontakte.android.UPDATE_PHOTO";
    private static final int SELECT_ALBUM_RESULT = 1023;
    public static ArrayList<Photo> sharedList;
    public static Bitmap sharedThumb = null;
    private View buttonBar;
    private FrameLayout contentView;
    private Photo curPhoto;
    private boolean dismissed;
    private String docTitle;
    private String docUrl;
    private boolean isAdmin;
    private boolean liking;
    private int maxLikePhotos;
    private int maxLikeVisible;
    private View navBarBG;
    private View navBarLightBG;
    private Rect paddings;
    private APIRequest photoInfoReq;
    private boolean photoLoaded;
    private PhotoView photoView;
    private View statusBarBG;
    private View statusBarLightBG;
    private String title;
    boolean useBig;
    boolean useSmall;
    private ArrayList<Photo> photos = new ArrayList<>();
    private int total = 0;
    private int allUid = 0;
    private int aid = 0;
    private int aoid = 0;
    private boolean dataLoading = false;
    private boolean loaded = false;
    private boolean descrVisible = true;

    public PhotoViewerFragment() {
        boolean z = true;
        this.useSmall = ((ActivityManager) VKApplication.context.getSystemService("activity")).getMemoryClass() < 20;
        if (((ActivityManager) VKApplication.context.getSystemService("activity")).getMemoryClass() < 100 || (Global.displayDensity <= 2.0f && (VKApplication.context.getResources().getConfiguration().screenLayout & 15) != 3 && (VKApplication.context.getResources().getConfiguration().screenLayout & 15) != 4)) {
            z = false;
        }
        this.useBig = z;
        this.dismissed = false;
        this.photoLoaded = false;
        this.paddings = new Rect();
    }

    @Override // android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        if (Build.VERSION.SDK_INT < 14) {
            act.getWindow().addFlags(1024);
        }
        if (getArguments().containsKey("title")) {
            this.title = getArguments().getCharSequence("title").toString();
            setTitle(this.title);
        }
        if (getArguments().containsKey("all_uid")) {
            this.allUid = getArguments().getInt("all_uid");
            this.total = getArguments().getInt("total");
        }
        if (getArguments().containsKey(Facebook.ATTRIBUTION_ID_COLUMN_NAME)) {
            this.aid = getArguments().getInt(Facebook.ATTRIBUTION_ID_COLUMN_NAME);
            this.aoid = getArguments().getInt("oid");
            this.total = getArguments().getInt("total");
            if (this.aid == 0) {
                this.allUid = this.aoid;
            }
        }
        if (getArguments().containsKey("list") && !getArguments().containsKey("feed_entry")) {
            this.photos = getArguments().getParcelableArrayList("list");
            this.curPhoto = this.photos.get(getArguments().getInt("position", 0));
            this.loaded = true;
        } else if (getArguments().containsKey("shared_list")) {
            this.photos.addAll(sharedList);
            this.curPhoto = this.photos.get(getArguments().getInt("position", 0));
            this.loaded = true;
        } else if (getArguments().containsKey("doc_url")) {
            this.docUrl = getArguments().getString("doc_url");
            this.docTitle = getArguments().getString("doc_title");
            setTitle(this.docTitle);
            this.curPhoto = new Photo();
            this.loaded = true;
        } else {
            this.photos = getArguments().getParcelableArrayList("list");
            this.curPhoto = this.photos.get(getArguments().getInt("position", 0));
            NewsEntry e = (NewsEntry) getArguments().getParcelable("feed_entry");
            new GetFullPhotoList(e).setCallback(new SimpleCallback<VKList<Photo>>() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.1
                @Override // com.vkontakte.android.api.Callback
                public void success(VKList<Photo> photos) {
                    ArrayList<Photo> oldPhotos = PhotoViewerFragment.this.photos;
                    for (Photo op : oldPhotos) {
                        Iterator<Photo> it2 = photos.iterator();
                        while (true) {
                            if (it2.hasNext()) {
                                Photo p = it2.next();
                                if (p.id == op.id && p.ownerID == op.ownerID) {
                                    photos.remove(p);
                                    break;
                                }
                            }
                        }
                    }
                    photos.addAll(0, oldPhotos);
                    int pos = PhotoViewerFragment.this.getArguments().getInt("position", 0);
                    PhotoViewerFragment.sharedThumb = null;
                    PhotoViewerFragment.this.photos = photos;
                    PhotoViewerFragment.this.onPositionChanged(pos);
                    PhotoViewerFragment.this.showControls(true, true);
                    PhotoViewerFragment.this.loadUsers();
                    PhotoViewerFragment.this.loaded = true;
                    PhotoViewerFragment.this.photoView.setEnabled(true);
                }

                @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse err) {
                    if (PhotoViewerFragment.this.getActivity() != null) {
                        super.fail(err);
                        ((PhotoViewerActivity) PhotoViewerFragment.this.getActivity()).forceFinish();
                    }
                }
            }).exec(act);
        }
        this.isAdmin = this.curPhoto.ownerID == Global.uid || (this.curPhoto.ownerID < 0 && (this.curPhoto.userID == Global.uid || Groups.isGroupAdmin(-this.curPhoto.ownerID)));
        this.buttonBar = View.inflate(act, R.layout.photo_viewer_bottom, null);
        this.contentView = new FrameLayout(act);
        this.photoView = new PhotoView(act);
        this.contentView.addView(this.photoView);
        this.contentView.addView(this.photoView.getOverlayView(), new FrameLayout.LayoutParams(-1, -1));
        this.contentView.addView(this.buttonBar, new FrameLayout.LayoutParams(-1, -2, 80));
        this.photoView.setNavigationListener(this);
        this.photoView.setDismissListener(this);
        this.photoView.setZoomListener(this);
        if (this.photos.size() > 0) {
            Photo photo = this.photos.get(getArguments().getInt("position", 0));
            this.photoView.setThumb(sharedThumb, !ImageCache.isInCache(this.useSmall ? photo.getImage('x').url : photo.getImage('y', 'x').url));
        } else {
            this.photoView.setThumb(sharedThumb, true);
        }
        if (this.curPhoto != null && this.curPhoto.viewBounds != null && Build.VERSION.SDK_INT >= 14) {
            getActivity().overridePendingTransition(0, 0);
            this.photoView.animateIn(this.curPhoto.viewBounds, this.curPhoto.viewClipTop);
        }
        this.photoView.setAdapter(new PhotoAdapter());
        this.statusBarBG = new View(getActivity());
        this.contentView.addView(this.statusBarBG, new FrameLayout.LayoutParams(-1, 0, 48));
        this.navBarBG = new View(getActivity());
        this.contentView.addView(this.navBarBG, new FrameLayout.LayoutParams(-1, 0, 80));
        this.statusBarLightBG = new View(getActivity());
        this.statusBarLightBG.setBackgroundResource(R.drawable.bg_actionbar_gradient);
        this.statusBarLightBG.setVisibility(8);
        this.contentView.addView(this.statusBarLightBG, new FrameLayout.LayoutParams(-1, 0, 48));
        this.navBarLightBG = new View(getActivity());
        this.navBarLightBG.setBackgroundResource(R.drawable.bg_toolbar_gradient);
        this.navBarLightBG.setVisibility(8);
        this.contentView.addView(this.navBarLightBG, new FrameLayout.LayoutParams(-1, 0, 80));
        if (((getArguments().containsKey("list") || getArguments().containsKey("shared_list")) && !getArguments().containsKey("feed_entry")) || this.docUrl != null) {
            this.photoView.setPosition(getArguments().getInt("position", 0));
            onPositionChanged(getArguments().getInt("position", 0));
            sharedThumb = null;
            showControls(false, false);
            this.photoView.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.2
                @Override // java.lang.Runnable
                public void run() {
                    PhotoViewerFragment.this.showControls(true, true);
                }
            }, 200L);
        } else {
            showControls(false, false);
            this.photoView.setEnabled(false);
            this.photoView.setPosition(getArguments().getInt("position", 0));
        }
        loadUsers();
        this.buttonBar.findViewById(R.id.photo_viewer_comments).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (PhotoViewerFragment.this.curPhoto.albumID != Integer.MIN_VALUE) {
                    NewsEntry e2 = new NewsEntry();
                    e2.type = 1;
                    e2.postID = PhotoViewerFragment.this.curPhoto.id;
                    e2.ownerID = PhotoViewerFragment.this.curPhoto.ownerID;
                    e2.userID = PhotoViewerFragment.this.curPhoto.userID;
                    e2.attachments.add(new PhotoAttachment(PhotoViewerFragment.this.curPhoto));
                    e2.text = PhotoViewerFragment.this.curPhoto.descr;
                    e2.time = PhotoViewerFragment.this.curPhoto.date;
                    e2.numLikes = PhotoViewerFragment.this.curPhoto.nLikes;
                    e2.numComments = PhotoViewerFragment.this.curPhoto.nComments;
                    if (PhotoViewerFragment.this.curPhoto.user != null) {
                        e2.userName = PhotoViewerFragment.this.curPhoto.user.fullName;
                        e2.userPhotoURL = PhotoViewerFragment.this.curPhoto.user.photo;
                    }
                    if (PhotoViewerFragment.this.curPhoto.lat != -9000.0d && PhotoViewerFragment.this.curPhoto.lon != -9000.0d) {
                        GeoAttachment geo = new GeoAttachment(PhotoViewerFragment.this.curPhoto.lat, PhotoViewerFragment.this.curPhoto.lon, "", null, -9000, null, 0);
                        e2.attachments.add(geo);
                    }
                    e2.flag(8, PhotoViewerFragment.this.curPhoto.isLiked);
                    e2.flag(2, PhotoViewerFragment.this.curPhoto.canComment);
                    Bundle args = new Bundle();
                    args.putParcelable("entry", e2);
                    args.putBoolean("photo_viewer", true);
                    Navigate.to("PostViewFragment", args, PhotoViewerFragment.this.getActivity());
                }
            }
        });
        this.buttonBar.findViewById(R.id.photo_viewer_likes).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (PhotoViewerFragment.this.curPhoto.albumID != Integer.MIN_VALUE) {
                    PhotoViewerFragment.this.like(!PhotoViewerFragment.this.curPhoto.isLiked);
                }
            }
        });
        this.buttonBar.findViewById(R.id.photo_viewer_tags).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (PhotoViewerFragment.this.curPhoto.albumID != Integer.MIN_VALUE) {
                    PhotoViewerFragment.this.showTags();
                }
            }
        });
        if (this.curPhoto.id == 0) {
            this.buttonBar.setVisibility(8);
        }
        this.contentView.setFocusable(true);
        this.contentView.setFocusableInTouchMode(true);
        this.contentView.requestFocus();
        this.photoView.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.6
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (PhotoViewerFragment.this.getActivity() != null) {
                    PhotoViewerFragment.this.showControls(PhotoViewerFragment.this.buttonBar.getVisibility() != 0, true);
                }
            }
        });
        this.photoView.setBgColor(getArguments().getInt("bg_color", -1));
        setHasOptionsMenu(true);
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.photo_viewer, menu);
        menu.findItem(R.id.edit).setVisible(this.curPhoto != null && Global.uid > 0 && this.isAdmin && (this.curPhoto.albumID > 0 || this.curPhoto.albumID == -7 || this.curPhoto.albumID == -15));
        menu.findItem(R.id.delete).setVisible(this.curPhoto != null && Global.uid > 0 && this.isAdmin);
        menu.findItem(R.id.save_to_album).setVisible((this.curPhoto == null || this.curPhoto.ownerID == Global.uid || this.curPhoto.id == 0 || Global.uid <= 0) ? false : true);
        menu.findItem(R.id.copy_link).setVisible(this.curPhoto.id != 0);
        menu.findItem(R.id.send_to_friend).setVisible(this.curPhoto.id != 0 && Global.uid > 0);
        menu.findItem(R.id.go_to_album).setVisible(this.curPhoto.albumID > 0 || this.curPhoto.albumID == -6 || this.curPhoto.albumID == -7 || this.curPhoto.albumID == -15);
        menu.findItem(R.id.report).setVisible((this.curPhoto.ownerID == Global.uid || this.curPhoto.id == 0 || Global.uid <= 0) ? false : true);
        if (this.docUrl != null) {
            menu.findItem(R.id.save).setEnabled(this.photoLoaded);
        }
    }

    @Override // android.app.Fragment, com.vkontakte.android.ui.FABHelper.OnOptionItemSelectedListener
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.edit) {
            if (this.curPhoto.albumID == -7) {
                editDescription();
            } else {
                showEditDialog();
            }
        }
        if (item.getItemId() == R.id.save) {
            savePhoto();
        }
        if (item.getItemId() == R.id.delete) {
            new VKAlertDialog.Builder(getActivity()).setTitle(R.string.confirm).setMessage(R.string.delete_photo_confirm).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.7
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    PhotoViewerFragment.this.deletePhoto();
                }
            }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
        }
        if (item.getItemId() == R.id.copy_link) {
            String ln = "http://openvk.xyz/photo" + this.curPhoto.ownerID + "_" + this.curPhoto.id;
            ClipboardManager cm = (ClipboardManager) getActivity().getSystemService("clipboard");
            cm.setText(ln);
            Toast.makeText(getActivity(), R.string.link_copied, 0).show();
        }
        if (item.getItemId() == R.id.send_to_friend) {
            NewsEntry e = new NewsEntry();
            e.attachments = new ArrayList<>();
            e.attachments.add(new PhotoAttachment(this.curPhoto));
            e.type = 1;
            Intent intent = new Intent(getActivity(), (Class<?>) RepostActivity.class);
            intent.putExtra("post", e);
            intent.putExtra("msg", true);
            startActivity(intent);
        }
        if (item.getItemId() == R.id.save_to_album) {
            new PhotosCopy(this.curPhoto.ownerID, this.curPhoto.id, this.curPhoto.accessKey).setCallback(new SimpleCallback<Integer>(getActivity()) { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.8
                @Override // com.vkontakte.android.api.Callback
                public void success(Integer id) {
                    Toast.makeText(PhotoViewerFragment.this.getActivity(), R.string.saved_to_album, 0).show();
                }
            }).wrapProgress(getActivity()).exec(this.contentView);
        }
        if (item.getItemId() == R.id.go_to_album) {
            if (getArguments().getInt("from_album", 0) == this.curPhoto.albumID && getArguments().getInt("from_album_oid", 0) == this.curPhoto.ownerID) {
                getActivity().finish();
            } else {
                startActivity(new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://openvk.xyz/album" + this.curPhoto.ownerID + "_" + this.curPhoto.albumID)));
            }
        }
        if (item.getItemId() == R.id.report) {
            Intent intent2 = new Intent(getActivity(), (Class<?>) ReportContentActivity.class);
            intent2.putExtra("itemID", this.curPhoto.id);
            intent2.putExtra("ownerID", this.curPhoto.ownerID);
            intent2.putExtra("type", "photo");
            startActivity(intent2);
        }
        return true;
    }

    private void showEditDialog() {
        new VKAlertDialog.Builder(getActivity()).setTitle(R.string.edit_photo).setItems(new String[]{getString(R.string.edit_photo_description), getString(R.string.move_to_album), getString(R.string.make_cover)}, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.9
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                switch (which) {
                    case 0:
                        PhotoViewerFragment.this.editDescription();
                        break;
                    case 1:
                        PhotoViewerFragment.this.movePhoto();
                        break;
                    case 2:
                        PhotoViewerFragment.this.makeCover();
                        break;
                }
            }
        }).show();
    }

    public void setPaddings(int top, int bottom, int actionBarHeight) {
        this.paddings.top = top;
        this.paddings.bottom = bottom;
        updatePaddings(actionBarHeight);
    }

    private void updatePaddings(final int actionBarHeight) {
        if (this.contentView != null) {
            this.contentView.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.10
                @Override // android.view.ViewTreeObserver.OnPreDrawListener
                public boolean onPreDraw() {
                    PhotoViewerFragment.this.contentView.getViewTreeObserver().removeOnPreDrawListener(this);
                    PhotoViewerFragment.this.photoView.setPadding(0, PhotoViewerFragment.this.paddings.top, 0, PhotoViewerFragment.this.paddings.bottom);
                    FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) PhotoViewerFragment.this.buttonBar.getLayoutParams();
                    lp.bottomMargin = PhotoViewerFragment.this.paddings.bottom;
                    PhotoViewerFragment.this.buttonBar.setLayoutParams(lp);
                    FrameLayout.LayoutParams lp2 = (FrameLayout.LayoutParams) PhotoViewerFragment.this.statusBarBG.getLayoutParams();
                    lp2.height = PhotoViewerFragment.this.paddings.top;
                    PhotoViewerFragment.this.statusBarBG.setLayoutParams(lp2);
                    PhotoViewerFragment.this.statusBarLightBG.setLayoutParams(lp2);
                    FrameLayout.LayoutParams lp3 = (FrameLayout.LayoutParams) PhotoViewerFragment.this.navBarBG.getLayoutParams();
                    lp3.height = PhotoViewerFragment.this.paddings.bottom;
                    PhotoViewerFragment.this.navBarBG.setLayoutParams(lp3);
                    PhotoViewerFragment.this.navBarLightBG.setLayoutParams(lp3);
                    PhotoViewerFragment.this.photoView.getOverlayView().setPadding(0, PhotoViewerFragment.this.paddings.top, 0, PhotoViewerFragment.this.paddings.bottom);
                    PhotoViewerFragment.this.getActivity().getActionBar().setBackgroundDrawable(new SimpleInsetDrawable(PhotoViewerFragment.this.getResources().getDrawable(R.drawable.bg_actionbar_gradient), 0, -PhotoViewerFragment.this.paddings.top, 0, 0));
                    PhotoViewerFragment.this.statusBarBG.setBackgroundDrawable(new SimpleInsetDrawable(PhotoViewerFragment.this.getResources().getDrawable(R.drawable.bg_actionbar_gradient), 0, 0, 0, -(actionBarHeight > 0 ? actionBarHeight : PhotoViewerFragment.this.getActivity().getActionBar().getHeight())));
                    PhotoViewerFragment.this.buttonBar.findViewById(R.id.photo_viewer_bottom_panel).setBackgroundDrawable(new SimpleInsetDrawable(PhotoViewerFragment.this.getResources().getDrawable(R.drawable.bg_toolbar_gradient), 0, 0, 0, -PhotoViewerFragment.this.paddings.bottom));
                    PhotoViewerFragment.this.navBarBG.setBackgroundDrawable(new SimpleInsetDrawable(PhotoViewerFragment.this.getResources().getDrawable(R.drawable.bg_toolbar_gradient), 0, Global.scale(-47.0f), 0, 0));
                    return true;
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void editDescription() {
        final EditText ed = new EditText(getActivity());
        ed.setLines(4);
        ed.setGravity(51);
        ed.setText(this.curPhoto.descr);
        ed.setSelection(ed.getText().length());
        ed.setHint(R.string.photo_descr);
        AlertDialog dlg = new VKAlertDialog.Builder(getActivity()).setTitle(R.string.edit_photo_description).setView(ed).setPositiveButton(R.string.save, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.11
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                final String text = ed.getText().toString();
                new PhotosEdit(PhotoViewerFragment.this.curPhoto.ownerID, PhotoViewerFragment.this.curPhoto.id, text).setCallback(new ResultlessCallback(PhotoViewerFragment.this.getActivity()) { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.11.1
                    @Override // com.vkontakte.android.api.ResultlessCallback
                    public void success() {
                        PhotoViewerFragment.this.curPhoto.descr = text;
                        PhotoViewerFragment.this.updateBottomBar();
                        Intent intent = new Intent(PhotoViewerFragment.ACTION_UPDATE_PHOTO);
                        intent.putExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, PhotoViewerFragment.this.curPhoto.albumID);
                        intent.putExtra("photo", PhotoViewerFragment.this.curPhoto);
                        PhotoViewerFragment.this.getActivity().sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
                    }
                }).wrapProgress(PhotoViewerFragment.this.getActivity()).exec(PhotoViewerFragment.this.getActivity());
            }
        }).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).create();
        dlg.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.12
            @Override // android.content.DialogInterface.OnShowListener
            public void onShow(DialogInterface dialog) {
                InputMethodManager imm = (InputMethodManager) PhotoViewerFragment.this.getActivity().getSystemService("input_method");
                imm.showSoftInput(ed, 1);
            }
        });
        dlg.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void movePhoto() {
        Bundle args = new Bundle();
        args.putBoolean("select_album", true);
        args.putString("title", getString(R.string.move_to_album_title));
        args.putInt(GiftCategoryFragment.Extra.User, this.curPhoto.ownerID);
        args.putBoolean("only_upload", true);
        Intent intent = new Intent(getActivity(), (Class<?>) FragmentWrapperActivity.class);
        intent.putExtra("class", "PhotoAlbumsFragment");
        intent.putExtra("args", args);
        startActivityForResult(intent, SELECT_ALBUM_RESULT);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void makeCover() {
        new PhotosMakeCover(this.curPhoto.ownerID, this.curPhoto.id, this.curPhoto.albumID).setCallback(new ResultlessCallback(this) { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.13
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                char needSize = 'p';
                if (Global.displayDensity >= 1.5f) {
                    needSize = 'q';
                }
                if (Global.displayDensity >= 2.0f) {
                    needSize = 'r';
                }
                Photo photo = PhotoViewerFragment.this.curPhoto;
                char[] cArr = new char[3];
                cArr[0] = needSize;
                cArr[1] = (Global.displayDensity < 2.0f || !NetworkStateReceiver.isHighSpeed()) ? 'm' : 'x';
                cArr[2] = 'm';
                String cover = photo.getImage(cArr).url;
                Toast.makeText(PhotoViewerFragment.this.getActivity(), R.string.album_cover_changed, 0).show();
                Intent intent = new Intent(PhotoViewerFragment.ACTION_UPDATE_ALBUM_COVER);
                intent.putExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, PhotoViewerFragment.this.curPhoto.albumID);
                intent.putExtra("new_cover_url", cover);
                PhotoViewerFragment.this.getActivity().sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deletePhoto() {
        new PhotosDelete(this.curPhoto.ownerID, this.curPhoto.id).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.14
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                Intent intent = new Intent(Upload.ACTION_PHOTO_REMOVED);
                intent.putExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, PhotoViewerFragment.this.curPhoto.albumID);
                intent.putExtra("pid", PhotoViewerFragment.this.curPhoto.id);
                PhotoViewerFragment.this.getActivity().sendBroadcast(intent);
                PhotoViewerFragment.this.getActivity().finish();
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    private void savePhoto() {
        String url;
        if (this.docUrl != null) {
            File file = new File(Environment.getExternalStorageDirectory(), ".vkontakte/temp_doc");
            if (file.exists()) {
                File path = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), this.docTitle);
                file.renameTo(path);
                Toast.makeText(getActivity(), getString(R.string.file_saved, new Object[]{path.getAbsoluteFile()}), 0).show();
                return;
            }
            return;
        }
        File dir = new File(Environment.getExternalStorageDirectory(), "VK");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        if (this.curPhoto.getImage('w') != null) {
            url = this.curPhoto.getImage('w').url;
        } else if (this.curPhoto.getImage('z') != null) {
            url = this.curPhoto.getImage('z').url;
        } else if (this.curPhoto.getImage('y') != null) {
            url = this.curPhoto.getImage('y').url;
        } else {
            url = this.curPhoto.getImage('x').url;
        }
        if (url != null) {
            Uri uri = Uri.parse(url);
            DownloadManager.Request req = new DownloadManager.Request(uri);
            req.setDestinationUri(Uri.fromFile(new File(dir, uri.getLastPathSegment())));
            if (Build.VERSION.SDK_INT >= 14) {
                req.setNotificationVisibility(1);
                req.allowScanningByMediaScanner();
            }
            DownloadManager mgr = (DownloadManager) getActivity().getSystemService("download");
            mgr.enqueue(req);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showTags() {
        if (this.curPhoto.nTags > 0 && this.curPhoto.tags.size() == 0) {
            new PhotosGetTags(this.curPhoto.ownerID, this.curPhoto.id, this.curPhoto.accessKey).setCallback(new SimpleCallback<ArrayList<PhotoTag>>(this) { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.15
                @Override // com.vkontakte.android.api.Callback
                public void success(ArrayList<PhotoTag> tags) {
                    PhotoViewerFragment.this.curPhoto.tags = tags;
                    PhotoViewerFragment.this.doShowTags();
                }
            }).wrapProgress(getActivity()).exec(getActivity());
        } else if (this.curPhoto.tags.size() > 0) {
            doShowTags();
        } else {
            Toast.makeText(getActivity(), R.string.photo_no_tags, 0).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doShowTags() {
        String[] items = new String[this.curPhoto.tags.size()];
        for (int i = 0; i < this.curPhoto.tags.size(); i++) {
            items[i] = this.curPhoto.tags.get(i).userName;
        }
        new VKAlertDialog.Builder(getActivity()).setTitle(R.string.tags).setItems(items, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.16
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                PhotoTag tag = PhotoViewerFragment.this.curPhoto.tags.get(which);
                if (tag.userID > 0) {
                    Bundle args = new Bundle();
                    args.putInt("id", tag.userID);
                    Navigate.to("ProfileFragment", args, PhotoViewerFragment.this.getActivity());
                }
            }
        }).show();
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        updatePaddings(0);
        return this.contentView;
    }

    @Override // android.app.Fragment, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration cfg) {
        super.onConfigurationChanged(cfg);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadUsers() {
        ArrayList<Integer> ids = new ArrayList<>();
        for (Photo p : this.photos) {
            if (p.user == null && !ids.contains(Integer.valueOf(p.userID))) {
                ids.add(Integer.valueOf(p.userID));
            }
        }
        Log.i("vk", "LOAD USERS");
        Friends.getUsers(ids, new Friends.GetUsersCallback() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.17
            @Override // com.vkontakte.android.data.Friends.GetUsersCallback
            public void onUsersLoaded(ArrayList<UserProfile> users) {
                HashMap<Integer, UserProfile> h = new HashMap<>();
                for (UserProfile p2 : users) {
                    h.put(Integer.valueOf(p2.uid), p2);
                }
                for (Photo p3 : PhotoViewerFragment.this.photos) {
                    if (p3.user == null) {
                        p3.user = h.get(Integer.valueOf(p3.userID));
                    }
                }
            }
        });
    }

    private void loadPhotoInfo() {
        if (!this.curPhoto.infoLoaded) {
            if (this.photoInfoReq != null) {
                this.photoInfoReq.cancel();
            }
            final Photo p = this.curPhoto;
            this.photoInfoReq = new PhotosGetInfo(p.ownerID, p.id, p.accessKey).setCallback(new Callback<PhotosGetInfo.Result>() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.18
                @Override // com.vkontakte.android.api.Callback
                public void success(PhotosGetInfo.Result r) {
                    PhotoViewerFragment.this.photoInfoReq = null;
                    p.nLikes = r.likes;
                    p.nComments = r.comments;
                    p.nTags = r.tags;
                    p.isLiked = r.liked;
                    p.canComment = r.canComment;
                    p.infoLoaded = true;
                    PhotoViewerFragment.this.updateBottomBar();
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                    PhotoViewerFragment.this.photoInfoReq = null;
                }
            }).exec(getActivity());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void like(final boolean liked) {
        if (Auth.ensureLoggedIn(getActivity())) {
            this.curPhoto.isLiked = liked;
            if (liked) {
                this.curPhoto.nLikes++;
            } else {
                Photo photo = this.curPhoto;
                photo.nLikes--;
            }
            if (!this.liking) {
                this.liking = true;
                new WallLike(liked, this.curPhoto.ownerID, this.curPhoto.id, false, 1, 0, this.curPhoto.accessKey).setCallback(new Callback<WallLike.Result>() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.19
                    @Override // com.vkontakte.android.api.Callback
                    public void success(WallLike.Result res) {
                        PhotoViewerFragment.this.curPhoto.nLikes = res.likes;
                        if (PhotoViewerFragment.this.curPhoto.postID != 0) {
                            PhotoViewerFragment.this.broadcastUpdate();
                        }
                        PhotoViewerFragment.this.liking = false;
                        if (PhotoViewerFragment.this.curPhoto.isLiked != liked) {
                            PhotoViewerFragment.this.contentView.post(new Runnable() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.19.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    PhotoViewerFragment.this.like(PhotoViewerFragment.this.curPhoto.isLiked);
                                }
                            });
                            return;
                        }
                        PhotoViewerFragment.this.contentView.post(new Runnable() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.19.2
                            @Override // java.lang.Runnable
                            public void run() {
                                PhotoViewerFragment.this.updateBottomBar();
                            }
                        });
                        Intent intent = new Intent(PhotoViewerFragment.ACTION_UPDATE_PHOTO);
                        intent.putExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, PhotoViewerFragment.this.curPhoto.albumID);
                        intent.putExtra("photo", PhotoViewerFragment.this.curPhoto);
                        PhotoViewerFragment.this.getActivity().sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse error) {
                        PhotoViewerFragment.this.curPhoto.isLiked = !liked;
                        if (liked) {
                            Photo photo2 = PhotoViewerFragment.this.curPhoto;
                            photo2.nLikes--;
                        } else {
                            PhotoViewerFragment.this.curPhoto.nLikes++;
                        }
                        PhotoViewerFragment.this.liking = false;
                        PhotoViewerFragment.this.contentView.post(new Runnable() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.19.3
                            @Override // java.lang.Runnable
                            public void run() {
                                Toast.makeText(PhotoViewerFragment.this.getActivity(), R.string.error, 0).show();
                                PhotoViewerFragment.this.updateBottomBar();
                            }
                        });
                    }
                }).exec();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void broadcastUpdate() {
        Intent intent = new Intent(Posts.ACTION_POST_UPDATED_BROADCAST);
        intent.putExtra("post_id", this.curPhoto.postID);
        intent.putExtra("owner_id", this.curPhoto.ownerID);
        intent.putExtra("likes", this.curPhoto.nLikes);
        intent.putExtra("liked", this.curPhoto.isLiked);
        getActivity().sendBroadcast(intent);
        NewsfeedCache.update(VKApplication.context, this.curPhoto.ownerID, this.curPhoto.postID, this.curPhoto.nLikes, -1, -1, this.curPhoto.isLiked, false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showControls(boolean show, boolean anim) {
        if (getActivity() != null) {
            ActionBarHacks.setShowHideAnimationsEnabled(getActivity().getActionBar(), false);
            if (anim) {
                if (show) {
                    getActivity().getActionBar().show();
                }
                ViewUtils.setVisibilityAnimated((View) ActionBarHacks.getActionBar(getActivity()).getParent(), show ? 0 : 4);
            } else if (show) {
                getActivity().getActionBar().show();
            } else {
                getActivity().getActionBar().hide();
            }
            if (this.curPhoto.id != 0) {
                if (anim) {
                    ViewUtils.setVisibilityAnimated(this.buttonBar, show ? 0 : 4);
                    ViewUtils.setVisibilityAnimated(this.statusBarBG, show ? 0 : 8);
                    ViewUtils.setVisibilityAnimated(this.navBarBG, show ? 0 : 8);
                    ViewUtils.setVisibilityAnimated(this.statusBarLightBG, !show ? 0 : 8);
                    ViewUtils.setVisibilityAnimated(this.navBarLightBG, show ? 8 : 0);
                } else {
                    this.buttonBar.setVisibility(show ? 0 : 4);
                    this.statusBarBG.setVisibility(show ? 0 : 8);
                    this.navBarBG.setVisibility(show ? 0 : 8);
                    this.statusBarLightBG.setVisibility(!show ? 0 : 8);
                    this.navBarLightBG.setVisibility(show ? 8 : 0);
                }
                if (Build.VERSION.SDK_INT >= 14) {
                    this.photoView.setSystemUiVisibility(show ? 0 : 1);
                }
            }
        }
    }

    @Override // android.app.Fragment
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        if (reqCode == SELECT_ALBUM_RESULT && resCode == -1) {
            final PhotoAlbum album = (PhotoAlbum) data.getParcelableExtra("album");
            new PhotosMove(this.curPhoto.ownerID, this.curPhoto.id, album.id).setCallback(new ResultlessCallback(this) { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.20
                @Override // com.vkontakte.android.api.ResultlessCallback
                public void success() {
                    Intent intent = new Intent(Upload.ACTION_PHOTO_REMOVED);
                    intent.putExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, PhotoViewerFragment.this.curPhoto.albumID);
                    intent.putExtra("pid", PhotoViewerFragment.this.curPhoto.id);
                    PhotoViewerFragment.this.getActivity().sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
                    PhotoViewerFragment.this.curPhoto.albumID = album.id;
                    Intent intent2 = new Intent(Upload.ACTION_PHOTO_ADDED);
                    intent2.putExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, PhotoViewerFragment.this.curPhoto.albumID);
                    intent2.putExtra("photo", PhotoViewerFragment.this.curPhoto);
                    PhotoViewerFragment.this.getActivity().sendBroadcast(intent2, "com.vkontakte.android.permission.ACCESS_DATA");
                    PhotoViewerFragment.this.getActivity().finish();
                    Toast.makeText(PhotoViewerFragment.this.getActivity(), R.string.photo_moved, 0).show();
                }
            }).wrapProgress(getActivity()).exec(getActivity());
        }
    }

    private class PhotoAdapter implements PhotoView.PhotoViewerAdapter {
        private PhotoAdapter() {
        }

        @Override // com.vkontakte.android.ui.PhotoView.PhotoViewerAdapter
        public int getCount() {
            if (PhotoViewerFragment.this.docUrl != null) {
                return 1;
            }
            return PhotoViewerFragment.this.photos.size();
        }

        @Override // com.vkontakte.android.ui.PhotoView.PhotoViewerAdapter
        public boolean isPhotoLoaded(int num) {
            return false;
        }

        @Override // com.vkontakte.android.ui.PhotoView.PhotoViewerAdapter
        public PhotoView.RunnableFuture<Bitmap> getPhoto(int num) {
            if (PhotoViewerFragment.this.docUrl == null) {
                return PhotoViewerFragment.this.new PhotoLoader((Photo) PhotoViewerFragment.this.photos.get(num));
            }
            return PhotoViewerFragment.this.new DocPhotoLoader();
        }

        @Override // com.vkontakte.android.ui.PhotoView.PhotoViewerAdapter
        public void requestPhotoDownload(int num) {
        }

        @Override // com.vkontakte.android.ui.PhotoView.PhotoViewerAdapter
        public float getPhotoLoadProgress(int num) {
            return 0.0f;
        }

        @Override // com.vkontakte.android.ui.PhotoView.PhotoViewerAdapter
        public boolean shouldPreload() {
            return !NetworkStateReceiver.isMobile();
        }

        @Override // com.vkontakte.android.ui.PhotoView.PhotoViewerAdapter
        public boolean allowZoom(int num) {
            return true;
        }

        @Override // com.vkontakte.android.ui.PhotoView.PhotoViewerAdapter
        public Bitmap getThumb(int num) {
            if (!PhotoViewerFragment.this.loaded) {
                return PhotoViewerFragment.sharedThumb;
            }
            if (PhotoViewerFragment.this.docUrl != null || num < 0 || num >= getCount()) {
                return null;
            }
            Photo ph = (Photo) PhotoViewerFragment.this.photos.get(num);
            for (Photo.Image im : ph.sizes) {
                if (ImageCache.isInCache(im.url)) {
                    return ImageCache.get(im.url);
                }
            }
            return null;
        }

        @Override // com.vkontakte.android.ui.PhotoView.PhotoViewerAdapter
        public boolean isCached(int num) {
            if (PhotoViewerFragment.this.docUrl != null || num < 0 || num >= PhotoViewerFragment.this.photos.size()) {
                return false;
            }
            Photo photo = (Photo) PhotoViewerFragment.this.photos.get(num);
            String url = PhotoViewerFragment.this.useSmall ? photo.getImage('x').url : photo.getImage('y', 'x').url;
            return ImageCache.isInCache(url);
        }
    }

    private class PhotoLoader implements PhotoView.RunnableFuture<Bitmap> {
        private Bitmap bmp;
        private Photo photo;
        private ImageCache.ProgressCallback progr;
        private ImageCache.RequestWrapper wrapper = new ImageCache.RequestWrapper();
        private boolean canceled = false;

        public PhotoLoader(Photo p) {
            this.photo = p;
        }

        @Override // java.lang.Runnable
        public void run() {
            String url;
            this.canceled = false;
            if (PhotoViewerFragment.this.useSmall) {
                url = this.photo.getImage('x').url;
            } else {
                url = PhotoViewerFragment.this.useBig ? this.photo.getImage(new char[]{'z', 'y', 'x'}).url : this.photo.getImage('y', 'x').url;
            }
            this.bmp = ImageCache.get(url, this.wrapper, this.progr, true);
        }

        @Override // java.util.concurrent.Future
        public boolean cancel(boolean mayInterruptIfRunning) {
            if (this.wrapper != null) {
                this.wrapper.cancel();
                this.canceled = true;
            }
            return true;
        }

        @Override // java.util.concurrent.Future
        public Bitmap get() throws ExecutionException, InterruptedException {
            return this.bmp;
        }

        @Override // java.util.concurrent.Future
        public Bitmap get(long timeout, TimeUnit unit) throws ExecutionException, InterruptedException, TimeoutException {
            return null;
        }

        @Override // java.util.concurrent.Future
        public boolean isCancelled() {
            return this.canceled;
        }

        @Override // java.util.concurrent.Future
        public boolean isDone() {
            return this.bmp != null;
        }

        @Override // com.vkontakte.android.ui.PhotoView.RunnableFuture
        public void setProgressCallback(ImageCache.ProgressCallback c) {
            this.progr = c;
        }
    }

    private class DocPhotoLoader implements PhotoView.RunnableFuture<Bitmap> {
        private Bitmap bmp;
        private boolean canceled = false;
        InputStream in = null;
        private Photo photo;
        private ImageCache.ProgressCallback progr;

        public DocPhotoLoader() {
        }

        /* JADX WARN: Removed duplicated region for block: B:124:? A[SYNTHETIC] */
        /* JADX WARN: Removed duplicated region for block: B:70:0x027d A[Catch: Exception -> 0x0291, TRY_LEAVE, TryCatch #6 {Exception -> 0x0291, blocks: (B:68:0x0275, B:70:0x027d), top: B:100:0x0275 }] */
        /* JADX WARN: Removed duplicated region for block: B:90:0x0272 A[EXC_TOP_SPLITTER, SYNTHETIC] */
        @Override // java.lang.Runnable
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public void run() {
            /*
                Method dump skipped, instruction units count: 671
                To view this dump change 'Code comments level' option to 'DEBUG'
            */
            throw new UnsupportedOperationException("Method not decompiled: com.vkontakte.android.fragments.PhotoViewerFragment.DocPhotoLoader.run():void");
        }

        @Override // java.util.concurrent.Future
        public boolean cancel(boolean mayInterruptIfRunning) {
            this.canceled = true;
            if (this.in != null) {
                try {
                    this.in.close();
                } catch (Exception e) {
                }
            }
            return true;
        }

        @Override // java.util.concurrent.Future
        public Bitmap get() throws ExecutionException, InterruptedException {
            return this.bmp;
        }

        @Override // java.util.concurrent.Future
        public Bitmap get(long timeout, TimeUnit unit) throws ExecutionException, InterruptedException, TimeoutException {
            return null;
        }

        @Override // java.util.concurrent.Future
        public boolean isCancelled() {
            return this.canceled;
        }

        @Override // java.util.concurrent.Future
        public boolean isDone() {
            return this.bmp != null;
        }

        @Override // com.vkontakte.android.ui.PhotoView.RunnableFuture
        public void setProgressCallback(ImageCache.ProgressCallback c) {
            this.progr = c;
        }
    }

    @Override // com.vkontakte.android.ui.PhotoView.NavigationListener
    public void onPositionChanged(int pos) {
        if (getActivity() != null && this.docUrl == null) {
            if (pos >= this.photos.size()) {
                pos = this.photos.size() - 1;
            }
            this.curPhoto = this.photos.get(pos);
            getActivity().invalidateOptionsMenu();
            if (this.title != null) {
                ActionBar actionBar = getActivity().getActionBar();
                Object[] objArr = new Object[2];
                objArr[0] = Integer.valueOf(pos + 1);
                objArr[1] = Integer.valueOf(this.total != 0 ? this.total : this.photos.size());
                actionBar.setSubtitle(getString(R.string.player_num, objArr));
            } else {
                Object[] objArr2 = new Object[2];
                objArr2[0] = Integer.valueOf(pos + 1);
                objArr2[1] = Integer.valueOf(this.total != 0 ? this.total : this.photos.size());
                setTitle(getString(R.string.player_num, objArr2));
            }
            if (!this.curPhoto.infoLoaded) {
                loadPhotoInfo();
            }
            updateBottomBar();
            if ((this.allUid != 0 || this.aid != 0) && this.photos.size() < this.total && pos >= this.photos.size() - 2) {
                Log.e("vk", "LOAD MORE!");
                loadMore();
            }
        }
    }

    private void loadMore() {
        if (!this.dataLoading) {
            this.dataLoading = true;
            if (this.allUid != 0) {
                new PhotosGetAll(this.allUid, this.photos.size(), 100).setCallback(new Callback<VKList<Photo>>() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.21
                    @Override // com.vkontakte.android.api.Callback
                    public void success(VKList<Photo> photos) {
                        PhotoViewerFragment.this.photos.addAll(photos);
                        PhotoViewerFragment.this.loadUsers();
                        PhotoViewerFragment.this.dataLoading = false;
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse error) {
                        PhotoViewerFragment.this.dataLoading = false;
                    }
                }).exec(getActivity());
                return;
            }
            if (this.aid > -9000) {
                new PhotosGet(this.aoid, this.aid, this.photos.size(), 500).setCallback(new Callback<VKList<Photo>>() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.22
                    @Override // com.vkontakte.android.api.Callback
                    public void success(VKList<Photo> photos) {
                        PhotoViewerFragment.this.photos.addAll(photos);
                        PhotoViewerFragment.this.loadUsers();
                        PhotoViewerFragment.this.dataLoading = false;
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse err) {
                        PhotoViewerFragment.this.dataLoading = false;
                    }
                }).exec(getActivity());
                return;
            }
            if (this.aid == -9000) {
                this.dataLoading = true;
                new PhotosGetUserPhotos(this.aoid, this.photos.size(), 500).setCallback(new Callback<VKList<Photo>>() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.23
                    @Override // com.vkontakte.android.api.Callback
                    public void success(VKList<Photo> photos) {
                        PhotoViewerFragment.this.photos.addAll(photos);
                        PhotoViewerFragment.this.loadUsers();
                        PhotoViewerFragment.this.dataLoading = false;
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse error) {
                        PhotoViewerFragment.this.dataLoading = false;
                    }
                }).exec(getActivity());
            } else if (this.aid == -9001) {
                new FaveGetPhotos(this.photos.size(), 500).setCallback(new Callback<VKList<Photo>>() { // from class: com.vkontakte.android.fragments.PhotoViewerFragment.24
                    @Override // com.vkontakte.android.api.Callback
                    public void success(VKList<Photo> photos) {
                        if (PhotoViewerFragment.this.photos.size() == 0) {
                        }
                        PhotoViewerFragment.this.photos.addAll(photos);
                        PhotoViewerFragment.this.loadUsers();
                        PhotoViewerFragment.this.dataLoading = false;
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse error) {
                        PhotoViewerFragment.this.dataLoading = false;
                    }
                }).exec(getActivity());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateBottomBar() {
        if (this.curPhoto != null) {
            ActivityUtils.setBeamLink(getActivity(), "photo" + this.curPhoto.ownerID + "_" + this.curPhoto.id);
            if (this.curPhoto.infoLoaded) {
                setBottomBarData(this.curPhoto.nLikes, this.curPhoto.nComments, this.curPhoto.nTags, this.curPhoto.isLiked, this.curPhoto.descr);
            } else {
                setBottomBarData(0, 0, 0, false, "");
            }
        }
    }

    public void animateOut(Runnable afterDone) {
        if (this.curPhoto.viewBounds != null && getResources().getConfiguration().orientation == getArguments().getInt("orientation", 0) && Build.VERSION.SDK_INT >= 14) {
            if (this.buttonBar.getVisibility() != 8) {
                showControls(false, false);
            }
            this.photoView.animateOut(this.curPhoto.viewBounds, this.curPhoto.viewClipTop, afterDone);
        } else {
            afterDone.run();
            getActivity().overridePendingTransition(0, R.anim.fade_out_fast);
        }
    }

    private void setBottomBarData(int likes, int comments, int tags, boolean liked, String descr) {
        this.descrVisible = true;
        this.buttonBar.findViewById(R.id.photo_viewer_descr).setVisibility(0);
        ((TextView) this.buttonBar.findViewById(R.id.photo_viewer_descr)).setText(Global.replaceEmoji(Global.unwrapMentions(descr)));
        ((TextView) this.buttonBar.findViewById(R.id.photo_viewer_likes_t)).setCompoundDrawablesWithIntrinsicBounds(liked ? R.drawable.ic_photoview_liked : R.drawable.ic_photoview_like, 0, 0, 0);
        ((TextView) this.buttonBar.findViewById(R.id.photo_viewer_likes_t)).setCompoundDrawablePadding(Global.scale(5.0f));
        ((TextView) this.buttonBar.findViewById(R.id.photo_viewer_likes_t)).setText(likes > 0 ? likes + "" : "");
        ((TextView) this.buttonBar.findViewById(R.id.photo_viewer_comments_t)).setText(comments > 0 ? comments + "" : "");
        ((TextView) this.buttonBar.findViewById(R.id.photo_viewer_tags_t)).setText(tags > 0 ? tags + "" : "");
    }

    @Override // com.vkontakte.android.ui.PhotoView.DismissListener
    public void onDismiss() {
        if (!this.dismissed) {
            this.dismissed = true;
            getActivity().finish();
        }
    }

    @Override // com.vkontakte.android.ui.PhotoView.DismissListener
    public void onPrepareDismiss() {
        if (this.curPhoto.viewBounds != null) {
            Rect r = new Rect(this.curPhoto.viewBounds);
            r.top += this.curPhoto.viewClipTop;
            this.photoView.setThumbBounds(r);
        } else {
            this.photoView.setThumbBounds(null);
        }
        showControls(false, false);
    }

    @Override // com.vkontakte.android.ui.PhotoView.ZoomListener
    public void onZoomChanged(float factor, float max, float min) {
        boolean show = factor <= min;
        if (show != this.descrVisible) {
            this.descrVisible = show;
            ViewUtils.setVisibilityAnimated(this.buttonBar.findViewById(R.id.photo_viewer_descr), show ? 0 : 8);
        }
    }
}
