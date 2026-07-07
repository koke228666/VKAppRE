package com.vkontakte.android.fragments;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.support.v4.view.ViewCompat;
import android.support.v4.widget.ExploreByTouchHelper;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.animation.DecelerateInterpolator;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.facebook.android.Facebook;
import com.vkontakte.android.ActivityUtils;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImageCache;
import com.vkontakte.android.ImagePickerActivity;
import com.vkontakte.android.Log;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.Photo;
import com.vkontakte.android.R;
import com.vkontakte.android.SendSinglePhotoActivity;
import com.vkontakte.android.StackBlur;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.ViewUtils;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.PhotoAlbum;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.fave.FaveGetPhotos;
import com.vkontakte.android.api.photos.PhotosGet;
import com.vkontakte.android.api.photos.PhotosGetUserPhotos;
import com.vkontakte.android.data.VKList;
import com.vkontakte.android.ui.ActionBarHacks;
import com.vkontakte.android.ui.ErrorView;
import com.vkontakte.android.ui.Fonts;
import com.vkontakte.android.ui.LoadMoreFooterView;
import com.vkontakte.android.ui.OverlayImageView;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper;
import com.vkontakte.android.upload.AlbumPhotoUploadTask;
import com.vkontakte.android.upload.BatchUploadTask;
import com.vkontakte.android.upload.Upload;
import com.vkontakte.android.upload.UploadTask;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class PhotoListFragment extends VKFragment implements View.OnClickListener {
    private static final int UPLOAD_RESULT = 3890;
    private LayerDrawable actionBarBg;
    private PhotosAdapter adapter;
    private PhotoAlbum album;
    private FrameLayout contentView;
    private FrameLayout contentWrap;
    private APIRequest currentReq;
    private boolean dataLoading;
    private TextView emptyView;
    private ErrorView error;
    private LoadMoreFooterView footerView;
    private View headerView;
    private ListImageLoaderWrapper imgLoader;
    private ListView list;
    private boolean moreAvailable;
    private ProgressBar progress;
    private BroadcastReceiver receiver;
    private View statusBarBG;
    private boolean useFadingActionBar;
    private ArrayList<Photo> photos = new ArrayList<>();
    private ArrayList<ArrayList<PhotoLayout>> layout = new ArrayList<>();
    private ArrayList<ImageView> reusableImageViews = new ArrayList<>();

    public PhotoListFragment() {
        this.useFadingActionBar = Build.VERSION.SDK_INT >= 14 && !Build.BRAND.toLowerCase().contains("zte");
        this.receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.PhotoListFragment.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context arg0, Intent intent) {
                if (Upload.ACTION_PHOTO_ADDED.equals(intent.getAction())) {
                    int aid = intent.getIntExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, 0);
                    if (aid == PhotoListFragment.this.album.id) {
                        PhotoListFragment.this.photos.add((Photo) intent.getParcelableExtra("photo"));
                        PhotoListFragment.this.layoutPhotos();
                        PhotoListFragment.this.album.numPhotos++;
                        PhotoListFragment.this.updateCount();
                    }
                }
                if (Upload.ACTION_PHOTO_REMOVED.equals(intent.getAction())) {
                    int aid2 = intent.getIntExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, 0);
                    if (aid2 == PhotoListFragment.this.album.id) {
                        int pid = intent.getIntExtra("pid", 0);
                        Iterator it2 = PhotoListFragment.this.photos.iterator();
                        while (true) {
                            if (!it2.hasNext()) {
                                break;
                            }
                            Photo photo = (Photo) it2.next();
                            if (photo.id == pid) {
                                PhotoListFragment.this.photos.remove(photo);
                                PhotoAlbum photoAlbum = PhotoListFragment.this.album;
                                photoAlbum.numPhotos--;
                                PhotoListFragment.this.updateCount();
                                break;
                            }
                        }
                        PhotoListFragment.this.layoutPhotos();
                    }
                }
                if (PhotoViewerFragment.ACTION_UPDATE_PHOTO.equals(intent.getAction())) {
                    int aid3 = intent.getIntExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, 0);
                    if (aid3 == PhotoListFragment.this.album.id) {
                        Photo photo2 = (Photo) intent.getParcelableExtra("photo");
                        int i = 0;
                        while (true) {
                            if (i >= PhotoListFragment.this.photos.size()) {
                                break;
                            }
                            if (((Photo) PhotoListFragment.this.photos.get(i)).id == photo2.id) {
                                ((Photo) PhotoListFragment.this.photos.get(i)).descr = photo2.descr;
                                ((Photo) PhotoListFragment.this.photos.get(i)).nLikes = photo2.nLikes;
                                ((Photo) PhotoListFragment.this.photos.get(i)).isLiked = photo2.isLiked;
                                break;
                            }
                            i++;
                        }
                    }
                }
                if (PhotoViewerFragment.ACTION_UPDATE_ALBUM_COVER.equals(intent.getAction())) {
                    int aid4 = intent.getIntExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, 0);
                    if (aid4 == PhotoListFragment.this.album.id) {
                        PhotoListFragment.this.album.thumbURL = intent.getStringExtra("new_cover_url");
                        PhotoListFragment.this.updateCover();
                    }
                }
            }
        };
    }

    @Override // android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        this.actionBarBg = new LayerDrawable(new Drawable[]{act.getResources().getDrawable(R.drawable.action_bar_transparent_gradient), act.getResources().getDrawable(R.drawable.bg_actionbar_black).mutate()});
        if (!getArguments().getBoolean("nohead")) {
            if (this.useFadingActionBar) {
                this.actionBarBg.getDrawable(1).setAlpha(0);
                View overlay = ActionBarHacks.getActionBarOverlay(getActivity());
                if (overlay != null) {
                    ((ViewGroup) overlay).setWillNotDraw(true);
                }
            }
            getActivity().getActionBar().setBackgroundDrawable(this.actionBarBg);
            if (Build.VERSION.SDK_INT >= 21) {
                getActivity().getWindow().addFlags(ExploreByTouchHelper.INVALID_ID);
                getActivity().getWindow().setStatusBarColor(0);
            } else if (Build.VERSION.SDK_INT >= 19) {
                getActivity().getWindow().addFlags(67108864);
            }
        }
        this.album = (PhotoAlbum) getArguments().getParcelable("album");
        this.headerView = View.inflate(act, R.layout.photo_list_header, null);
        this.headerView.setLayoutParams(new AbsListView.LayoutParams(-1, Global.scale(((Build.VERSION.SDK_INT < 19 || getArguments().getBoolean("nohead")) ? 0 : ViewUtils.getStatusBarHeight()) + 230)));
        this.contentView = new FrameLayout(act);
        this.contentWrap = new FrameLayout(act);
        this.list = new ListView(act);
        if (Build.VERSION.SDK_INT >= 21 && !getArguments().getBoolean("nohead")) {
            getActivity().getWindow().getDecorView().setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { // from class: com.vkontakte.android.fragments.PhotoListFragment.2
                @Override // android.view.View.OnApplyWindowInsetsListener
                @TargetApi(21)
                public WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
                    FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(-1, -1);
                    flp.topMargin = -windowInsets.getSystemWindowInsetTop();
                    if (PhotoListFragment.this.getActivity() != null) {
                        PhotoListFragment.this.getActivity().findViewById(R.id.fragment_wrapper).setLayoutParams(flp);
                        PhotoListFragment.this.getActivity().getWindow().getDecorView().setPadding(0, windowInsets.getSystemWindowInsetTop(), 0, 0);
                        ((ViewGroup) ((ViewGroup) PhotoListFragment.this.getActivity().getWindow().getDecorView()).getChildAt(0)).setClipToPadding(false);
                        ((ViewGroup) ((ViewGroup) PhotoListFragment.this.getActivity().getWindow().getDecorView()).getChildAt(0)).setClipChildren(false);
                        ((ViewGroup) PhotoListFragment.this.getActivity().getWindow().getDecorView()).setClipToPadding(false);
                        ((ViewGroup) PhotoListFragment.this.getActivity().getWindow().getDecorView()).setClipChildren(false);
                        return windowInsets.replaceSystemWindowInsets(0, 0, 0, windowInsets.getSystemWindowInsetBottom());
                    }
                    return windowInsets;
                }
            });
        }
        this.contentView.setBackgroundColor(-15198184);
        this.list.setDivider(new ColorDrawable(0));
        this.list.setDividerHeight(Global.scale(2.0f));
        this.list.setScrollBarStyle(33554432);
        if (this.album.id != -9001) {
            this.list.addHeaderView(this.headerView, null, false);
        } else {
            this.emptyView = new TextView(act);
            this.emptyView.setTextAppearance(act, R.style.EmptyTextView);
            this.emptyView.setGravity(17);
            this.emptyView.setText(R.string.no_photos);
            this.emptyView.setTextColor(-2130706433);
            this.list.setEmptyView(this.emptyView);
        }
        if (this.album.id <= -9000 || this.album.numPhotos > 200) {
            this.footerView = new LoadMoreFooterView(act);
            this.list.addFooterView(this.footerView, null, false);
            this.moreAvailable = true;
            if (Build.VERSION.SDK_INT < 21) {
                this.footerView.getProgressBar().setIndeterminateDrawable(getResources().getDrawable(R.drawable.progress_light));
            } else {
                this.footerView.getProgressBar().setIndeterminateTintList(ColorStateList.valueOf(-1));
                this.footerView.getProgressBar().setIndeterminateTintMode(PorterDuff.Mode.SRC_IN);
            }
        }
        ActivityUtils.setBeamLink(getActivity(), "album" + this.album.oid + "_" + this.album.id);
        ListView listView = this.list;
        PhotosAdapter photosAdapter = new PhotosAdapter();
        this.adapter = photosAdapter;
        listView.setAdapter((ListAdapter) photosAdapter);
        this.contentWrap.addView(this.list);
        if (this.emptyView != null) {
            this.contentWrap.addView(this.emptyView);
        }
        this.contentView.addView(this.contentWrap);
        this.progress = new ProgressBar(act);
        if (Build.VERSION.SDK_INT < 21) {
            this.progress.setIndeterminateDrawable(getResources().getDrawable(R.drawable.progress_light));
        } else {
            this.progress.setIndeterminateTintList(ColorStateList.valueOf(-1));
            this.progress.setIndeterminateTintMode(PorterDuff.Mode.SRC_IN);
        }
        this.contentView.addView(this.progress, new FrameLayout.LayoutParams(Global.scale(45.0f), Global.scale(45.0f), 17));
        this.contentWrap.setVisibility(4);
        if (!getArguments().getBoolean("nohead")) {
            setTitle(this.album.title);
            if (Build.VERSION.SDK_INT >= 19) {
                this.statusBarBG = new View(act);
                this.statusBarBG.setBackgroundColor(ViewCompat.MEASURED_STATE_MASK);
                this.statusBarBG.setAlpha(0.0f);
                this.contentWrap.addView(this.statusBarBG, new FrameLayout.LayoutParams(-1, ViewUtils.getStatusBarHeight(), 48));
            }
        }
        this.imgLoader = new ListImageLoaderWrapper(new PhotoImagesAdapter(), this.list, new ListImageLoaderWrapper.ExtendedListener() { // from class: com.vkontakte.android.fragments.PhotoListFragment.3
            @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
            public void onScrolledToLastItem() {
                if (PhotoListFragment.this.moreAvailable && !PhotoListFragment.this.dataLoading) {
                    PhotoListFragment.this.loadData();
                }
            }

            @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
            public void onScrollStopped() {
            }

            @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
            public void onScrollStarted() {
            }

            @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.ExtendedListener
            public void onScroll(int firstItem, int visibleCount, int total) {
                if (Build.VERSION.SDK_INT >= 14) {
                    PhotoListFragment.this.headerView.findViewById(R.id.album_thumb).setTranslationY((-PhotoListFragment.this.headerView.getTop()) / 2);
                    if (PhotoListFragment.this.useFadingActionBar) {
                        int alpha = Math.round(Math.min((-PhotoListFragment.this.headerView.getTop()) / (PhotoListFragment.this.headerView.getHeight() / 2), 1.0f) * 255.0f);
                        PhotoListFragment.this.actionBarBg.getDrawable(1).setAlpha(alpha);
                        if (PhotoListFragment.this.statusBarBG != null) {
                            PhotoListFragment.this.statusBarBG.setAlpha(((alpha / 255.0f) * (1.0f - 0.27f)) + 0.27f);
                        }
                    }
                }
            }
        });
        ((TextView) this.headerView.findViewById(R.id.album_title)).setTypeface(Fonts.getRobotoLight());
        ((TextView) this.headerView.findViewById(R.id.album_qty)).setTypeface(Fonts.getRobotoLight());
        ((TextView) this.headerView.findViewById(R.id.album_desc)).setTypeface(Fonts.getRobotoLight());
        ((TextView) this.headerView.findViewById(R.id.album_title)).setText(this.album.title);
        updateCount();
        ((TextView) this.headerView.findViewById(R.id.album_desc)).setText(this.album.descr);
        if (this.album.descr == null || this.album.descr.length() == 0) {
            this.headerView.findViewById(R.id.album_desc).setVisibility(8);
        }
        this.error = (ErrorView) View.inflate(getActivity(), R.layout.error, null);
        this.error.setOnRetryListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PhotoListFragment.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                PhotoListFragment.this.error.setVisibility(8);
                PhotoListFragment.this.progress.setVisibility(0);
                PhotoListFragment.this.loadData();
            }
        });
        this.error.setVisibility(8);
        this.contentView.addView(this.error);
        updateCover();
        loadData();
        if (this.album.id > 0) {
            setHasOptionsMenu(true);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCover() {
        new Thread(new Runnable() { // from class: com.vkontakte.android.fragments.PhotoListFragment.5
            @Override // java.lang.Runnable
            public void run() {
                int tw;
                int th;
                float scale;
                int cropX;
                int cropY;
                int cropW;
                int cropH;
                try {
                    Bitmap bmp = ImageCache.get(PhotoListFragment.this.album.thumbURL);
                    if (bmp.getWidth() < 200 || bmp.getHeight() < 130) {
                        if (bmp.getWidth() > bmp.getHeight()) {
                            th = KeyEvent.KEYCODE_MEDIA_RECORD;
                            tw = Math.round((bmp.getWidth() / bmp.getHeight()) * 130.0f);
                        } else {
                            tw = 200;
                            th = Math.round((bmp.getHeight() / bmp.getWidth()) * 200.0f);
                        }
                        bmp = Bitmap.createScaledBitmap(bmp, tw, th, false);
                    }
                    if (bmp != null) {
                        float bRatio = bmp.getWidth() / bmp.getHeight();
                        if (bRatio >= 1.5384616f) {
                            scale = 130.0f / bmp.getHeight();
                            cropX = Math.round(((bmp.getWidth() / 2) * scale) - 100.0f);
                            cropY = 0;
                            cropW = Math.round(200.0f / scale);
                            cropH = bmp.getHeight();
                        } else {
                            scale = 200.0f / bmp.getWidth();
                            cropX = 0;
                            cropY = Math.round(((bmp.getHeight() / 2) * scale) - 65.0f);
                            cropW = bmp.getWidth();
                            cropH = Math.round(130.0f / scale);
                        }
                        Log.i("vk", "cropping: " + bmp.getWidth() + "x" + bmp.getHeight() + " -> " + cropX + "," + cropY + ", " + cropW + "x" + cropH + ", s=" + scale);
                        Matrix m = new Matrix();
                        m.postScale(scale, scale);
                        final Bitmap bmp2 = Bitmap.createBitmap(bmp, cropX, cropY, cropW, cropH, m, false);
                        StackBlur.blurBitmap(bmp2, 5);
                        if (PhotoListFragment.this.getActivity() != null) {
                            PhotoListFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.PhotoListFragment.5.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    ((ImageView) PhotoListFragment.this.headerView.findViewById(R.id.album_thumb)).setImageBitmap(bmp2);
                                }
                            });
                        }
                    }
                } catch (Exception x) {
                    Log.w("vk", x);
                }
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCount() {
        if (this.album.numPhotos > 0) {
            ((TextView) this.headerView.findViewById(R.id.album_qty)).setText(getResources().getQuantityString(R.plurals.album_numphotos, this.album.numPhotos, Integer.valueOf(this.album.numPhotos)));
        } else {
            ((TextView) this.headerView.findViewById(R.id.album_qty)).setText(R.string.no_photos);
        }
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle s) {
        super.onCreate(s);
        IntentFilter filter = new IntentFilter();
        filter.addAction(Upload.ACTION_PHOTO_ADDED);
        filter.addAction(Upload.ACTION_PHOTO_REMOVED);
        filter.addAction(PhotoViewerFragment.ACTION_UPDATE_PHOTO);
        filter.addAction(PhotoViewerFragment.ACTION_UPDATE_ALBUM_COVER);
        VKApplication.context.registerReceiver(this.receiver, filter, "com.vkontakte.android.permission.ACCESS_DATA", null);
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onDetach() {
        View overlay;
        if (Build.VERSION.SDK_INT >= 14 && !getArguments().getBoolean("nohead") && (overlay = ActionBarHacks.getActionBarOverlay(getActivity())) != null) {
            ((ViewGroup) overlay).setWillNotDraw(true);
        }
        super.onDetach();
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        VKApplication.context.unregisterReceiver(this.receiver);
        if (this.currentReq != null) {
            this.currentReq.cancel();
        }
    }

    @Override // android.app.Fragment
    public void onPause() {
        super.onPause();
        this.imgLoader.deactivate();
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
        this.imgLoader.activate();
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.photoalbums, menu);
        menu.findItem(R.id.create).setVisible((this.album.oid == Global.uid || this.album.canUpload) && !getArguments().getBoolean("select"));
        menu.findItem(R.id.create).setTitle(R.string.add);
    }

    @Override // android.app.Fragment, com.vkontakte.android.ui.FABHelper.OnOptionItemSelectedListener
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.create) {
            Intent intent = new Intent(getActivity(), (Class<?>) ImagePickerActivity.class);
            intent.putExtra("allow_album", false);
            startActivityForResult(intent, UPLOAD_RESULT);
            return true;
        }
        return true;
    }

    @Override // android.app.Fragment, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration cfg) {
        this.list.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.PhotoListFragment.6
            @Override // java.lang.Runnable
            public void run() {
                PhotoListFragment.this.layoutPhotos();
            }
        }, 200L);
    }

    @Override // android.app.Fragment
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        if (reqCode == UPLOAD_RESULT && resCode == -1) {
            if (data.hasExtra("files")) {
                ArrayList<String> files = data.getStringArrayListExtra("files");
                ArrayList<UploadTask> tasks = new ArrayList<>();
                for (String file : files) {
                    tasks.add(new AlbumPhotoUploadTask(getActivity(), file, this.album.id, this.album.oid, "", false));
                }
                PendingIntent pIntent = PendingIntent.getActivity(getActivity(), 0, getActivity().getIntent(), 0);
                Upload.start(getActivity(), new BatchUploadTask(getActivity(), tasks, getString(R.string.uploading_photo), getString(R.string.photos_upload_ok), getString(R.string.photos_upload_ok_long), pIntent));
                return;
            }
            Intent intent = new Intent(getActivity(), (Class<?>) SendSinglePhotoActivity.class);
            intent.putExtra("file", data.getStringExtra("file"));
            HashMap<String, String> params = new HashMap<>();
            params.put(Facebook.ATTRIBUTION_ID_COLUMN_NAME, this.album.id + "");
            if (this.album.oid < 0) {
                params.put("gid", (-this.album.oid) + "");
            }
            intent.putExtra("req_params", params);
            intent.putExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, this.album.id);
            intent.putExtra("oid", this.album.oid);
            startActivity(intent);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadData() {
        this.dataLoading = true;
        if (this.album.id > -9000) {
            this.currentReq = new PhotosGet(this.album.oid, this.album.id, this.photos.size(), 200).setCallback(new SimpleCallback<VKList<Photo>>(getActivity()) { // from class: com.vkontakte.android.fragments.PhotoListFragment.7
                @Override // com.vkontakte.android.api.Callback
                public void success(VKList<Photo> photos) {
                    PhotoListFragment.this.currentReq = null;
                    PhotoListFragment.this.photos.addAll(photos);
                    PhotoListFragment.this.layoutPhotos();
                    if (PhotoListFragment.this.progress.getVisibility() != 8) {
                        ViewUtils.setVisibilityAnimated(PhotoListFragment.this.progress, 8);
                        PhotoListFragment.this.contentWrap.post(new Runnable() { // from class: com.vkontakte.android.fragments.PhotoListFragment.7.1
                            @Override // java.lang.Runnable
                            public void run() {
                                PhotoListFragment.this.contentWrap.setVisibility(0);
                                PhotoListFragment.this.animate();
                            }
                        });
                    }
                    PhotoListFragment.this.moreAvailable = PhotoListFragment.this.photos.size() < photos.total();
                    PhotoListFragment.this.dataLoading = false;
                    if (PhotoListFragment.this.footerView != null) {
                        PhotoListFragment.this.footerView.setVisible(PhotoListFragment.this.moreAvailable);
                    }
                }

                @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse err) {
                    PhotoListFragment.this.dataLoading = false;
                    PhotoListFragment.this.currentReq = null;
                    if (PhotoListFragment.this.photos.size() == 0) {
                        PhotoListFragment.this.error.setErrorInfo(err);
                        ViewUtils.setVisibilityAnimated(PhotoListFragment.this.error, 0);
                        ViewUtils.setVisibilityAnimated(PhotoListFragment.this.progress, 8);
                        return;
                    }
                    super.fail(err);
                }
            }).exec(getActivity());
            return;
        }
        if (this.album.id == -9000) {
            this.dataLoading = true;
            this.currentReq = new PhotosGetUserPhotos(this.album.oid, this.photos.size(), 200).setCallback(new SimpleCallback<VKList<Photo>>(getActivity()) { // from class: com.vkontakte.android.fragments.PhotoListFragment.8
                @Override // com.vkontakte.android.api.Callback
                public void success(VKList<Photo> photos) {
                    PhotoListFragment.this.currentReq = null;
                    boolean needAnim = PhotoListFragment.this.photos.size() == 0;
                    PhotoListFragment.this.photos.addAll(photos);
                    PhotoListFragment.this.layoutPhotos();
                    if (needAnim) {
                        ViewUtils.setVisibilityAnimated(PhotoListFragment.this.progress, 8);
                        PhotoListFragment.this.contentWrap.post(new Runnable() { // from class: com.vkontakte.android.fragments.PhotoListFragment.8.1
                            @Override // java.lang.Runnable
                            public void run() {
                                PhotoListFragment.this.contentWrap.setVisibility(0);
                                PhotoListFragment.this.animate();
                            }
                        });
                    }
                    PhotoListFragment.this.moreAvailable = PhotoListFragment.this.photos.size() < photos.total();
                    PhotoListFragment.this.dataLoading = false;
                    PhotoListFragment.this.footerView.setVisible(PhotoListFragment.this.moreAvailable);
                }

                @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse err) {
                    PhotoListFragment.this.dataLoading = false;
                    PhotoListFragment.this.currentReq = null;
                    if (PhotoListFragment.this.photos.size() == 0) {
                        PhotoListFragment.this.error.setErrorInfo(err);
                        ViewUtils.setVisibilityAnimated(PhotoListFragment.this.error, 0);
                        ViewUtils.setVisibilityAnimated(PhotoListFragment.this.progress, 8);
                        return;
                    }
                    super.fail(err);
                }
            }).exec(getActivity());
        } else if (this.album.id == -9001) {
            this.currentReq = new FaveGetPhotos(this.photos.size(), 200).setCallback(new SimpleCallback<VKList<Photo>>(this) { // from class: com.vkontakte.android.fragments.PhotoListFragment.9
                @Override // com.vkontakte.android.api.Callback
                public void success(VKList<Photo> photos) {
                    PhotoListFragment.this.currentReq = null;
                    PhotoListFragment.this.album.numPhotos = photos.total();
                    boolean needAnim = PhotoListFragment.this.photos.size() == 0;
                    PhotoListFragment.this.photos.addAll(photos);
                    PhotoListFragment.this.layoutPhotos();
                    if (needAnim) {
                        ViewUtils.setVisibilityAnimated(PhotoListFragment.this.progress, 8);
                        PhotoListFragment.this.contentWrap.post(new Runnable() { // from class: com.vkontakte.android.fragments.PhotoListFragment.9.1
                            @Override // java.lang.Runnable
                            public void run() {
                                PhotoListFragment.this.contentWrap.setVisibility(0);
                                PhotoListFragment.this.animate();
                            }
                        });
                    }
                    PhotoListFragment.this.moreAvailable = PhotoListFragment.this.photos.size() < photos.total();
                    PhotoListFragment.this.dataLoading = false;
                    PhotoListFragment.this.footerView.setVisible(PhotoListFragment.this.moreAvailable);
                }

                @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse err) {
                    PhotoListFragment.this.dataLoading = false;
                    PhotoListFragment.this.currentReq = null;
                    if (PhotoListFragment.this.photos.size() == 0) {
                        PhotoListFragment.this.error.setErrorInfo(err);
                        ViewUtils.setVisibilityAnimated(PhotoListFragment.this.error, 0);
                        ViewUtils.setVisibilityAnimated(PhotoListFragment.this.progress, 8);
                        return;
                    }
                    super.fail(err);
                }
            }).exec(getActivity());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void layoutPhotos() {
        if (getActivity() != null) {
            this.imgLoader.deactivate();
            this.layout.clear();
            int viewWidth = this.list.getWidth() + Global.scale(2.0f);
            int scrSize = getResources().getConfiguration().screenLayout & 15;
            float scaleFactor = 1.0f;
            if (scrSize == 3) {
                scaleFactor = 1.25f;
            }
            if (scrSize == 4) {
                scaleFactor = 1.5f;
            }
            int viewWidth2 = (int) (viewWidth / scaleFactor);
            Log.d("vk", "ViewWidth=" + viewWidth2);
            if (viewWidth2 <= Global.scale(5.0f)) {
                View v = getActivity().getWindow().getDecorView();
                Rect rect = new Rect();
                v.getGlobalVisibleRect(rect);
                viewWidth2 = rect.width();
                Log.d("vk", "NEW ViewWidth=" + viewWidth2);
            }
            float fScale = viewWidth2 / Global.scale(80.0f);
            int photosToProcess = this.photos.size();
            int curPhoto = 0;
            while (photosToProcess > 0) {
                ArrayList<Float> ratios = new ArrayList<>();
                ArrayList<Float> ratiosCropped = new ArrayList<>();
                ArrayList<PhotoLayout> page = new ArrayList<>();
                for (int i = curPhoto; i < this.photos.size(); i++) {
                    Photo p = this.photos.get(i);
                    Photo.Image im = p.getImage('x');
                    if (im == null) {
                        Log.e("vk", "x image is null");
                        return;
                    }
                    if (im.width > 0 && im.height > 0) {
                        ratios.add(Float.valueOf(im.width / im.height));
                    } else {
                        ratios.add(Float.valueOf(1.2f));
                    }
                }
                if (ratios.size() != 0) {
                    Iterator<Float> it2 = ratios.iterator();
                    while (it2.hasNext()) {
                        float ratio = it2.next().floatValue();
                        ratiosCropped.add(Float.valueOf(Math.min(1.0f, ratio)));
                    }
                    float max_w = viewWidth2;
                    float margin_w = Global.scale(2.0f);
                    float nphotos = viewWidth2 / Global.scale(80.0f);
                    for (int i2 = 0; i2 < Math.min(nphotos, ratios.size()); i2++) {
                        float r = ratios.get(i2).floatValue();
                        if (r < 0.9d) {
                            nphotos = (float) (((double) nphotos) + 0.3d);
                        }
                        if (r <= 1.1d && r >= 0.9d) {
                            nphotos = (float) (((double) nphotos) + 0.2d);
                        }
                    }
                    float line_height_real = calculateMultiThumbsHeight(ratiosCropped.subList(0, Math.min(ratiosCropped.size(), Math.round(nphotos))), max_w, margin_w / scaleFactor);
                    float line_height = Math.min(line_height_real, Global.scale(80.0f));
                    int maxphotos = Math.min(Math.round(nphotos), photosToProcess);
                    if (Math.round(nphotos) > photosToProcess) {
                        float max_w2 = Math.round(Global.scale(80.0f) * maxphotos);
                        line_height_real = calculateMultiThumbsHeight(ratiosCropped.subList(0, Math.min(ratiosCropped.size(), Math.round(nphotos))), max_w2, margin_w);
                    }
                    for (int i3 = 0; i3 < maxphotos; i3++) {
                        float thumb_ratio = ratiosCropped.remove(0).floatValue();
                        int width = (int) (thumb_ratio * line_height_real);
                        PhotoLayout layout = new PhotoLayout();
                        layout.width = Math.round(width * scaleFactor);
                        layout.height = (int) (line_height * scaleFactor);
                        layout.photo = this.photos.get(curPhoto);
                        layout.index = curPhoto;
                        curPhoto++;
                        photosToProcess--;
                        page.add(layout);
                    }
                    this.layout.add(page);
                } else {
                    return;
                }
            }
            this.adapter.notifyDataSetChanged();
            this.list.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.PhotoListFragment.10
                @Override // java.lang.Runnable
                public void run() {
                    PhotoListFragment.this.imgLoader.updateImages();
                }
            }, 100L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void animate() {
        Animator headerAnim = ObjectAnimator.ofFloat(this.headerView, "alpha", 0.0f, 1.0f).setDuration(200L);
        AnimatorSet set = new AnimatorSet();
        set.play(headerAnim);
        ArrayList<Animator> anims = new ArrayList<>();
        int count = 0;
        for (int i = this.list.getHeaderViewsCount(); i < this.list.getChildCount(); i++) {
            View ch = this.list.getChildAt(i);
            if (ch instanceof ViewGroup) {
                count++;
            }
        }
        float photoDelay = Math.min(400 / count, 60.0f);
        for (int i2 = this.list.getHeaderViewsCount(); i2 < this.list.getChildCount(); i2++) {
            View ch2 = this.list.getChildAt(i2);
            ch2.setTranslationY(ch2.getHeight() / 3);
            ch2.setAlpha(0.0f);
            int delay = (int) (i2 * photoDelay);
            ObjectAnimator anim = ObjectAnimator.ofFloat(ch2, "translationY", 0.0f);
            anim.setDuration(300);
            anim.setStartDelay(delay);
            anims.add(anim);
            ObjectAnimator anim2 = ObjectAnimator.ofFloat(ch2, "alpha", 1.0f);
            anim2.setDuration(300);
            anim2.setStartDelay(delay);
            anims.add(anim2);
        }
        set.playTogether(anims);
        set.setInterpolator(new DecelerateInterpolator());
        set.start();
    }

    private float calculateMultiThumbsHeight(List<Float> ratios, float width, float margin) {
        return (width - ((ratios.size() - 1) * margin)) / sum(ratios);
    }

    private float sum(List<Float> a) {
        float sum = 0.0f;
        Iterator<Float> it2 = a.iterator();
        while (it2.hasNext()) {
            float f = it2.next().floatValue();
            sum += f;
        }
        return sum;
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return this.contentView;
    }

    private class PhotoLayout {
        public int height;
        public int index;
        public Photo photo;
        public int width;

        private PhotoLayout() {
        }
    }

    private class PhotosAdapter extends BaseAdapter {
        private PhotosAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return PhotoListFragment.this.layout.size();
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
        public boolean areAllItemsEnabled() {
            return false;
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean isEnabled(int item) {
            return false;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            LinearLayout l;
            ImageView iv;
            if (convertView != null) {
                l = (LinearLayout) convertView;
                for (int i = 0; i < l.getChildCount(); i++) {
                    PhotoListFragment.this.reusableImageViews.add((ImageView) l.getChildAt(i));
                }
                l.removeAllViews();
            } else {
                l = new LinearLayout(PhotoListFragment.this.getActivity());
                l.setOrientation(0);
            }
            ArrayList<PhotoLayout> pl = (ArrayList) PhotoListFragment.this.layout.get(position);
            int image = 0;
            int wsum = 0;
            for (PhotoLayout p : pl) {
                if (PhotoListFragment.this.reusableImageViews.size() > 0) {
                    iv = (ImageView) PhotoListFragment.this.reusableImageViews.remove(0);
                } else {
                    iv = new OverlayImageView(PhotoListFragment.this.getActivity());
                    ((OverlayImageView) iv).setOverlay(R.drawable.highlight_photo);
                    iv.setBackgroundColor(-14145496);
                    iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    iv.setOnClickListener(PhotoListFragment.this);
                }
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams((image != pl.size() + (-1) || Math.abs((p.width + wsum) - PhotoListFragment.this.list.getWidth()) >= Global.scale(10.0f)) ? p.width : -1, p.height);
                wsum += p.width;
                if (image != 0) {
                    lp.leftMargin = Global.scale(2.0f);
                }
                l.addView(iv, lp);
                String url = ((PhotoLayout) ((ArrayList) PhotoListFragment.this.layout.get(position)).get(image)).photo.getImage(Global.displayDensity > 1.5f ? 'p' : 'm', 'm').url;
                if (PhotoListFragment.this.imgLoader.isAlreadyLoaded(url)) {
                    iv.setImageBitmap(PhotoListFragment.this.imgLoader.get(url));
                } else {
                    iv.setImageBitmap(null);
                }
                iv.setTag(Integer.valueOf(p.index));
                image++;
            }
            return l;
        }
    }

    private class PhotoImagesAdapter implements ListImageLoaderAdapter {
        private PhotoImagesAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return PhotoListFragment.this.layout.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return ((ArrayList) PhotoListFragment.this.layout.get(item)).size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            return ((PhotoLayout) ((ArrayList) PhotoListFragment.this.layout.get(item)).get(image)).photo.getImage(Global.displayDensity > 1.5f ? 'p' : 'm', 'm').url;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            View v;
            View vv;
            int item2 = item + PhotoListFragment.this.list.getHeaderViewsCount();
            if (item2 >= PhotoListFragment.this.list.getFirstVisiblePosition() && item2 <= PhotoListFragment.this.list.getLastVisiblePosition() && (v = PhotoListFragment.this.list.getChildAt(item2 - PhotoListFragment.this.list.getFirstVisiblePosition())) != null && (vv = ((ViewGroup) v).getChildAt(image)) != null && (vv instanceof ImageView)) {
                ((ImageView) vv).setImageBitmap(bitmap);
            }
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        int pos = ((Integer) v.getTag()).intValue();
        if (getArguments().getBoolean("select")) {
            Intent intent = new Intent();
            intent.putExtra("photo", this.photos.get(pos));
            getActivity().setResult(-1, intent);
            getActivity().finish();
            return;
        }
        for (Photo p : this.photos) {
            p.viewBounds = null;
        }
        for (int i = this.list.getFirstVisiblePosition(); i <= this.list.getLastVisiblePosition(); i++) {
            if (i >= this.list.getHeaderViewsCount() && i < this.list.getHeaderViewsCount() + this.layout.size()) {
                ArrayList<PhotoLayout> l = this.layout.get(i - this.list.getHeaderViewsCount());
                ViewGroup item = (ViewGroup) this.list.getChildAt(i - this.list.getFirstVisiblePosition());
                int actionBarHeight = getActivity().getActionBar().getHeight();
                for (int j = 0; j < l.size(); j++) {
                    PhotoLayout lt = l.get(j);
                    int[] vpos = {0, 0};
                    item.getChildAt(j).getLocationOnScreen(vpos);
                    vpos[0] = vpos[0] + item.getChildAt(j).getPaddingLeft();
                    vpos[1] = vpos[1] + item.getChildAt(j).getPaddingTop();
                    lt.photo.viewBounds = new Rect(vpos[0], vpos[1], (vpos[0] + item.getChildAt(j).getWidth()) - item.getChildAt(j).getPaddingRight(), (vpos[1] + item.getChildAt(j).getHeight()) - item.getChildAt(j).getPaddingBottom());
                    int top = ViewUtils.getViewOffset(item.getChildAt(j), this.list).y - actionBarHeight;
                    lt.photo.viewClipTop = top < 0 ? -top : 0;
                }
            }
        }
        Bundle args = new Bundle();
        if (this.photos.size() <= 300) {
            args.putParcelableArrayList("list", this.photos);
        } else {
            args.putBoolean("shared_list", true);
            PhotoViewerFragment.sharedList = this.photos;
        }
        args.putInt("orientation", getResources().getConfiguration().orientation);
        args.putInt("position", pos);
        args.putInt("bg_color", -15198184);
        args.putCharSequence("title", this.album.title);
        Drawable d = ((ImageView) v).getDrawable();
        if (d != null && (d instanceof BitmapDrawable)) {
            PhotoViewerFragment.sharedThumb = ((BitmapDrawable) d).getBitmap();
        }
        if (this.photos.size() < this.album.numPhotos) {
            args.putInt("total", this.album.numPhotos);
            args.putInt(Facebook.ATTRIBUTION_ID_COLUMN_NAME, this.album.id);
            args.putInt("oid", this.album.oid);
        }
        args.putInt("from_album", this.album.id);
        args.putInt("from_album_oid", this.album.oid);
        Navigate.to("PhotoViewerFragment", args, getActivity(), true, -1, -1);
    }
}
