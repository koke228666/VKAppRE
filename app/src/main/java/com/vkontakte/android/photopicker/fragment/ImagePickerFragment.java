package com.vkontakte.android.photopicker.fragment;

import android.app.Activity;
import android.app.Fragment;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.SurfaceTexture;
import android.hardware.Camera;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.ListAdapter;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.vkontakte.android.photopicker.R;
import com.vkontakte.android.photopicker.adapter.ImagePickAdapter;
import com.vkontakte.android.photopicker.controller.MainController;
import com.vkontakte.android.photopicker.controller.SelectionContext;
import com.vkontakte.android.photopicker.core.Logger;
import com.vkontakte.android.photopicker.core.MergeAdapter;
import com.vkontakte.android.photopicker.events.NotificationCenter;
import com.vkontakte.android.photopicker.events.NotificationListener;
import com.vkontakte.android.photopicker.model.AlbumEntry;
import com.vkontakte.android.photopicker.model.ImageEntry;
import com.vkontakte.android.photopicker.utils.CameraUtils;
import com.vkontakte.android.photopicker.utils.ImageLoader;
import com.vkontakte.android.photopicker.utils.MediaStoreUtils;
import com.vkontakte.android.photopicker.utils.OrientationLocker;
import com.vkontakte.android.photopicker.utils.PhotoPickerUtils;
import com.vkontakte.android.photopicker.view.AlbumsView;
import com.vkontakte.android.photopicker.view.ImageViewer;
import com.vkontakte.android.photopicker.view.TextureViewCameraPreview;
import com.vkontakte.android.photopicker.view.ThumbnailImageView;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class ImagePickerFragment extends Fragment implements ImageViewer.PhotoViewerProvider {
    private static final String INTENT_BUCKET_ID = "bucket_id";
    private static final String INTENT_SHOW_ALBUMS = "show_albums";
    private static final String INTENT_SHOW_CAMERA = "show_camera";
    private static final String TAG = "ImagePickFragment";
    private static final Handler handler = new Handler(Looper.getMainLooper());
    private AlbumEntry albumEntry;
    private AlbumsView albumsPickView;
    private int bucketId;
    private Camera camera;
    private TextureViewCameraPreview cameraPreview;
    private Camera.Size cameraPreviewSize;
    private GridView gridView;
    private ImagePickAdapter imagePickAdapter;
    private MergeAdapter mergeAdapter;
    private TextView noImages;
    private Runnable onAlbumsClickRunnable;
    private Runnable onDoneClickCallback;
    private OrientationLocker orientationLocker;
    private ProgressBar progressBar;
    private boolean showAlbums;
    private boolean showCamera;
    private final NotificationListener photoSelectNotificationListener = new NotificationListener() { // from class: com.vkontakte.android.photopicker.fragment.ImagePickerFragment.10
        @Override // com.vkontakte.android.photopicker.events.NotificationListener
        public void onNotification(int eventType, int eventId, Object[] eventArgs) {
            try {
                if (ImagePickerFragment.this.imagePickAdapter != null) {
                    ImagePickerFragment.this.imagePickAdapter.updateViews();
                }
            } catch (Exception e) {
            }
        }
    };
    private final NotificationListener photoDeselectNotificationListener = new NotificationListener() { // from class: com.vkontakte.android.photopicker.fragment.ImagePickerFragment.11
        @Override // com.vkontakte.android.photopicker.events.NotificationListener
        public void onNotification(int eventType, int eventId, Object[] eventArgs) {
            try {
                if (ImagePickerFragment.this.imagePickAdapter != null) {
                    ImagePickerFragment.this.imagePickAdapter.updateViews();
                }
            } catch (Exception e) {
            }
        }
    };
    private final NotificationListener photoEditNotificationListener = new NotificationListener() { // from class: com.vkontakte.android.photopicker.fragment.ImagePickerFragment.12
        @Override // com.vkontakte.android.photopicker.events.NotificationListener
        public void onNotification(int eventType, int eventId, Object[] eventArgs) {
            try {
                if (ImagePickerFragment.this.imagePickAdapter != null) {
                    ImagePickerFragment.this.imagePickAdapter.updateViews();
                }
            } catch (Exception e) {
            }
        }
    };

    public static ImagePickerFragment getInstance(int bucketId, boolean showCameraButton, boolean showAlbumsButton) {
        Bundle args = new Bundle();
        args.putInt(INTENT_BUCKET_ID, bucketId);
        args.putBoolean(INTENT_SHOW_CAMERA, showCameraButton);
        args.putBoolean(INTENT_SHOW_ALBUMS, showAlbumsButton);
        ImagePickerFragment fragment = new ImagePickerFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override // android.app.Fragment
    public void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setRetainInstance(true);
        if (this.orientationLocker == null) {
            this.orientationLocker = new OrientationLocker();
        }
        Bundle bundle = getArguments();
        if (bundle != null) {
            this.bucketId = bundle.getInt(INTENT_BUCKET_ID);
            this.showCamera = bundle.getBoolean(INTENT_SHOW_CAMERA, true);
            this.showAlbums = bundle.getBoolean(INTENT_SHOW_ALBUMS, true);
            this.albumEntry = MainController.getInstance().getMediaStoreController().getBucketById(this.bucketId);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onAlbumsLoaded() {
        if (PhotoPickerUtils.isUiThread()) {
            onAlbumsLoadedInternal();
        } else {
            handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.fragment.ImagePickerFragment.1
                @Override // java.lang.Runnable
                public void run() {
                    ImagePickerFragment.this.onAlbumsLoadedInternal();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onAlbumsLoadedInternal() {
        Activity a = getActivity();
        if (a != null) {
            this.progressBar.setVisibility(8);
            this.gridView.setVisibility(0);
            this.mergeAdapter = new MergeAdapter();
            boolean isAdapterEmpty = true;
            if (this.showCamera && CameraUtils.getDeviceHasCamera()) {
                isAdapterEmpty = false;
                this.cameraPreview = new TextureViewCameraPreview(a);
                this.cameraPreview.setOnClickListener(new AnonymousClass2());
                this.mergeAdapter.addView(this.cameraPreview);
                handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.fragment.ImagePickerFragment.3
                    @Override // java.lang.Runnable
                    public void run() {
                        ImagePickerFragment.this.startCameraPreview();
                    }
                });
            }
            if (this.showAlbums) {
                isAdapterEmpty = false;
                this.albumsPickView = new AlbumsView(getActivity());
                this.albumsPickView.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.photopicker.fragment.ImagePickerFragment.4
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        if (ImagePickerFragment.this.onAlbumsClickRunnable != null) {
                            ImagePickerFragment.this.onAlbumsClickRunnable.run();
                        }
                        NotificationCenter.getInstance().fireEvent(4);
                    }
                });
                this.mergeAdapter.addView(this.albumsPickView);
            }
            if (this.albumEntry != null && this.albumEntry.getBucketImages() != null && this.albumEntry.getBucketImages().size() > 0) {
                isAdapterEmpty = false;
                this.imagePickAdapter = new ImagePickAdapter(a, getHeadersCount(), this.albumEntry.getBucketImages(), this.gridView);
                this.mergeAdapter.addAdapter(this.imagePickAdapter);
            }
            this.gridView.setAdapter((ListAdapter) this.mergeAdapter);
            if (isAdapterEmpty) {
                this.gridView.setVisibility(8);
                this.noImages.setVisibility(0);
            } else {
                this.gridView.setVisibility(0);
                this.noImages.setVisibility(8);
            }
        }
    }

    /* JADX INFO: renamed from: com.vkontakte.android.photopicker.fragment.ImagePickerFragment$2, reason: invalid class name */
    class AnonymousClass2 implements View.OnClickListener {
        AnonymousClass2() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            ImagePickerFragment.this.stopCameraPreview(new Runnable() { // from class: com.vkontakte.android.photopicker.fragment.ImagePickerFragment.2.1
                @Override // java.lang.Runnable
                public void run() {
                    ImagePickerFragment.handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.fragment.ImagePickerFragment.2.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            ImagePickerFragment.this.orientationLocker.lockOrientation(ImagePickerFragment.this.getActivity());
                            CameraUtils.launchCamera(ImagePickerFragment.this);
                        }
                    });
                }
            });
        }
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        getActivity();
        View rootView = inflater.inflate(R.layout.fragment_image_pick, container, false);
        this.progressBar = (ProgressBar) rootView.findViewById(R.id.progress);
        this.gridView = (GridView) rootView.findViewById(R.id.gv_images);
        this.noImages = (TextView) rootView.findViewById(R.id.tv_no_images_message);
        this.gridView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.vkontakte.android.photopicker.fragment.ImagePickerFragment.5
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                int realPosition = position - ImagePickerFragment.this.getHeadersCount();
                openViewer(realPosition);
            }

            private void openViewer(final int realPosition) {
                ImagePickerFragment.handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.fragment.ImagePickerFragment.5.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            ImageViewer.getInstance().openPhoto(ImagePickerFragment.this.getActivity(), ImagePickerFragment.this.albumEntry.getBucketImages(), realPosition, ImagePickerFragment.this);
                            ImageViewer.getInstance().setOnDismissCallback(ImagePickerFragment.this.onDoneClickCallback);
                        } catch (Throwable ex) {
                        }
                    }
                });
            }
        });
        if (this.albumEntry != null) {
            onAlbumsLoadedInternal();
        } else {
            NotificationCenter.getInstance().addListener(7, new NotificationListener() { // from class: com.vkontakte.android.photopicker.fragment.ImagePickerFragment.6
                @Override // com.vkontakte.android.photopicker.events.NotificationListener
                public void onNotification(int eventType, int eventId, Object[] eventArgs) {
                    NotificationCenter.getInstance().removeListener(this);
                    ImagePickerFragment.this.albumEntry = MainController.getInstance().getMediaStoreController().getBucketById(ImagePickerFragment.this.bucketId);
                    ImagePickerFragment.this.onAlbumsLoaded();
                }
            });
            MediaStoreUtils.loadAlbums();
        }
        return rootView;
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
        NotificationCenter.getInstance().addListener(1, this.photoSelectNotificationListener);
        NotificationCenter.getInstance().addListener(2, this.photoDeselectNotificationListener);
        NotificationCenter.getInstance().addListener(3, this.photoEditNotificationListener);
    }

    @Override // android.app.Fragment
    public void onPause() {
        super.onPause();
        NotificationCenter.getInstance().removeListener(this.photoSelectNotificationListener);
        NotificationCenter.getInstance().removeListener(this.photoDeselectNotificationListener);
        NotificationCenter.getInstance().removeListener(this.photoEditNotificationListener);
        stopCameraPreview(null);
    }

    @Override // android.app.Fragment, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        configurePreview(true);
    }

    @Override // android.app.Fragment
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        this.orientationLocker.unlockOrientation(getActivity());
        if (requestCode == 100) {
            if (resultCode != -1) {
                CameraUtils.deleteImage();
            } else {
                MainController.getInstance().getDiskExecutorService().submit(new Runnable() { // from class: com.vkontakte.android.photopicker.fragment.ImagePickerFragment.7
                    @Override // java.lang.Runnable
                    public void run() {
                        File file = CameraUtils.getCurrentPhotoFile();
                        if (file != null) {
                            CameraUtils.addImageToGallery();
                            final ImageEntry image = new ImageEntry(ImageEntry.getTempId(), Uri.fromFile(file), 0, System.currentTimeMillis());
                            ImageLoader.setOrientationByPath(image, file);
                            ImagePickerFragment.handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.fragment.ImagePickerFragment.7.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    ImagePickerFragment.this.addNewImageToCameraAlbum(image);
                                }
                            });
                        }
                    }
                });
            }
        }
    }

    @Override // com.vkontakte.android.photopicker.view.ImageViewer.PhotoViewerProvider
    public ImageViewer.PlaceProviderObject getPlaceForPhoto(int index) {
        ImageViewer.PlaceProviderObject object = null;
        int firstPosition = this.gridView.getFirstVisiblePosition() - getHeadersCount();
        int wantedChild = index - firstPosition;
        if (wantedChild < 0 || wantedChild >= this.gridView.getChildCount()) {
            Logger.w(TAG, "Unable to getTexture imageView for desired position, because it's not being displayed on screen.");
        } else {
            View view = this.gridView.getChildAt(wantedChild);
            ThumbnailImageView imageView = (ThumbnailImageView) view.findViewById(R.id.id_image_thumbnail);
            if (imageView != null) {
                object = new ImageViewer.PlaceProviderObject();
                object.imageView = imageView;
                object.containerView = view;
                object.parentView = this.gridView;
                ImageEntry imageEntry = this.albumEntry.getBucketImages().get(index);
                object.thumb = MainController.getInstance().getImageCache().get(imageEntry.getDisplayImageKey());
                if (object.thumb == null) {
                    object.thumb = imageView.getBitmap();
                    if (object.thumb == null) {
                        object.thumb = MainController.getInstance().getImageCache().get(imageEntry.getThumbnailImageKey());
                    }
                }
            }
        }
        return object;
    }

    @Override // com.vkontakte.android.photopicker.view.ImageViewer.PhotoViewerProvider
    public void onPhotoSwitch(int fromIndex, int toIndex) {
        if (fromIndex != -1) {
            ImageViewer.PlaceProviderObject oldObject = getPlaceForPhoto(fromIndex);
            if (oldObject != null) {
                oldObject.containerView.setVisibility(0);
            }
            ImageViewer.PlaceProviderObject newObject = getPlaceForPhoto(toIndex);
            if (newObject != null) {
                newObject.containerView.setVisibility(4);
            }
        }
    }

    @Override // com.vkontakte.android.photopicker.view.ImageViewer.PhotoViewerProvider
    public void onPhotoSelected(final ImageEntry imageEntry) {
        SelectionContext.getInstance().addToSelection(imageEntry);
        handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.fragment.ImagePickerFragment.8
            @Override // java.lang.Runnable
            public void run() {
                if (ImagePickerFragment.this.imagePickAdapter != null) {
                    ImagePickerFragment.this.imagePickAdapter.updateViews();
                }
                NotificationCenter.getInstance().fireEvent(1, new Object[]{imageEntry});
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addNewImageToCameraAlbum(final ImageEntry image) {
        AlbumEntry cameraAlbum = MainController.getInstance().getMediaStoreController().getCameraBucket();
        if (cameraAlbum == null) {
            cameraAlbum = new AlbumEntry(-100, "Camera", image);
            cameraAlbum.setCameraBucket(true);
            MainController.getInstance().getMediaStoreController().getAlbumEntries().add(cameraAlbum);
        }
        cameraAlbum.addImageToBeginning(image);
        cameraAlbum.setBucketPreview(image);
        AlbumEntry allImagesAlbum = MainController.getInstance().getMediaStoreController().getBucketById(-1);
        if (allImagesAlbum == null) {
            allImagesAlbum = new AlbumEntry(-1, getString(R.string.all_photos), image);
            MainController.getInstance().getMediaStoreController().getAlbumEntries().add(allImagesAlbum);
        }
        allImagesAlbum.addImageToBeginning(image);
        allImagesAlbum.setBucketPreview(image);
        this.mergeAdapter.notifyDataSetChanged();
        SelectionContext.getInstance().addToSelection(image);
        Activity a = getActivity();
        if (a != null) {
            try {
                ImageViewer.getInstance().openPhoto(a, new ArrayList<ImageEntry>() { // from class: com.vkontakte.android.photopicker.fragment.ImagePickerFragment.9
                    {
                        add(image);
                    }
                }, 0, null);
            } catch (Throwable ex) {

            }
        }
    }

    public void setOnDoneClickCallback(Runnable onDoneClickCallback) {
        this.onDoneClickCallback = onDoneClickCallback;
    }

    public void setOnAlbumsClickRunnable(Runnable onAlbumsClickRunnable) {
        this.onAlbumsClickRunnable = onAlbumsClickRunnable;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getHeadersCount() {
        if (this.showCamera && this.showAlbums) {
            return 2;
        }
        return (this.showCamera || this.showAlbums) ? 1 : 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startCameraPreview() {
        if (this.showCamera && CameraUtils.getDeviceHasCamera()) {
            stopCameraPreview(null);
            MainController.getInstance().getCameraExecutorService().submit(new Runnable() { // from class: com.vkontakte.android.photopicker.fragment.ImagePickerFragment.13
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        final Camera cameraResult = Camera.open(0);
                        ImagePickerFragment.handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.fragment.ImagePickerFragment.13.1
                            @Override // java.lang.Runnable
                            public void run() {
                                ImagePickerFragment.this.startCameraPreviewInternal(cameraResult);
                            }
                        });
                    } catch (Exception e) {
                        Logger.e(ImagePickerFragment.TAG, "", e);
                    }
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startCameraPreviewInternal(Camera _camera) {
        if (_camera != null) {
            try {
                this.camera = _camera;
                Camera.Parameters params = this.camera.getParameters();
                if (params.getSupportedFocusModes().contains("continuous-video")) {
                    params.setFocusMode("continuous-video");
                }
                if (params.getSupportedWhiteBalance().contains("auto")) {
                    params.setWhiteBalance("auto");
                }
                List<int[]> fpsRanges = params.getSupportedPreviewFpsRange();
                if (fpsRanges != null && fpsRanges.size() > 0) {
                    int[] minFps = fpsRanges.get(0);
                    for (int[] i : fpsRanges) {
                        if (i[1] < minFps[1]) {
                            minFps = i;
                        }
                    }
                    params.setPreviewFpsRange(minFps[0], minFps[1]);
                }
                int OPTIMAL_W = PhotoPickerUtils.getScreenWidth() / 6;
                Camera.Size retSize = null;
                int minDiff = Integer.MAX_VALUE;
                for (Camera.Size size : params.getSupportedPreviewSizes()) {
                    int diff = Math.abs(OPTIMAL_W - size.width);
                    if (diff < minDiff) {
                        minDiff = diff;
                        retSize = size;
                    }
                }
                if (retSize != null) {
                    this.cameraPreviewSize = retSize;
                    params.setPreviewSize(retSize.width, retSize.height);
                    params.setPreviewFormat(17);
                    this.camera.setDisplayOrientation(0);
                    this.camera.setParameters(params);
                    initTextureViewCameraPreview();
                    return;
                }
                throw new RuntimeException();
            } catch (Exception e) {
                Logger.d(TAG, "", e);
                try {
                    this.camera.release();
                    this.camera = null;
                } catch (Exception e1) {
                    Logger.d(TAG, "", e1);
                }
            }
        }
    }

    private void initTextureViewCameraPreview() {
        if (this.cameraPreview != null) {
            this.cameraPreview.createTextureView();
            this.cameraPreview.getTextureView().setSurfaceTextureListener(new TextureView.SurfaceTextureListener() { // from class: com.vkontakte.android.photopicker.fragment.ImagePickerFragment.14
                @Override // android.view.TextureView.SurfaceTextureListener
                public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
                    ImagePickerFragment.this.configurePreview(false);
                    try {
                        ImagePickerFragment.this.camera.setPreviewTexture(surface);
                        ImagePickerFragment.this.camera.startPreview();
                    } catch (Exception e) {
                        ImagePickerFragment.this.stopCameraPreview(null);
                        Logger.e(ImagePickerFragment.TAG, "", e);
                    }
                }

                @Override // android.view.TextureView.SurfaceTextureListener
                public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
                }

                @Override // android.view.TextureView.SurfaceTextureListener
                public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
                    ImagePickerFragment.this.stopCameraPreview(null);
                    return true;
                }

                @Override // android.view.TextureView.SurfaceTextureListener
                public void onSurfaceTextureUpdated(SurfaceTexture surface) {
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void configurePreview(final boolean delayed) {
        if (this.cameraPreview != null) {
            this.cameraPreview.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.vkontakte.android.photopicker.fragment.ImagePickerFragment.15
                @Override // android.view.ViewTreeObserver.OnPreDrawListener
                public boolean onPreDraw() {
                    ImagePickerFragment.this.cameraPreview.getViewTreeObserver().removeOnPreDrawListener(this);
                    ImagePickerFragment.handler.postDelayed(new Runnable() { // from class: com.vkontakte.android.photopicker.fragment.ImagePickerFragment.15.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (ImagePickerFragment.this.cameraPreview != null && ImagePickerFragment.this.cameraPreviewSize != null) {
                                ImagePickerFragment.this.cameraPreview.configure(ImagePickerFragment.this.cameraPreview.getWidth(), ImagePickerFragment.this.cameraPreview.getHeight(), ImagePickerFragment.this.cameraPreviewSize.width, ImagePickerFragment.this.cameraPreviewSize.height, ImagePickerFragment.this.getCurrentRotationInDegrees());
                            }
                        }
                    }, delayed ? 200L : 0L);
                    return true;
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getCurrentRotationInDegrees() {
        WindowManager manager;
        Activity a = getActivity();
        if (a == null || (manager = (WindowManager) a.getSystemService("window")) == null || manager.getDefaultDisplay() == null) {
            return 0;
        }
        int rotation = manager.getDefaultDisplay().getRotation();
        int orientation = a.getResources().getConfiguration().orientation;
        return rotation == 3 ? orientation == 1 ? 90 : 180 : rotation == 1 ? orientation == 1 ? 270 : 0 : rotation == 0 ? orientation == 2 ? 0 : 90 : orientation == 2 ? 180 : 270;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopCameraPreview(final Runnable callback) {
        if (this.showCamera && CameraUtils.getDeviceHasCamera() && this.camera != null) {
            MainController.getInstance().getCameraExecutorService().submit(new Runnable() { // from class: com.vkontakte.android.photopicker.fragment.ImagePickerFragment.16
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        ImagePickerFragment.this.camera.setPreviewTexture(null);
                        ImagePickerFragment.this.camera.stopPreview();
                        ImagePickerFragment.this.camera.release();
                        ImagePickerFragment.this.camera = null;
                        ImagePickerFragment.this.cameraPreview.destroyTextureView();
                    } catch (Exception e) {
                        ImagePickerFragment.this.camera = null;
                    }
                    if (callback != null) {
                        callback.run();
                    }
                }
            });
        } else if (callback != null) {
            callback.run();
        }
    }
}
