package com.vkontakte.android.ui;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.AttributeSet;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListAdapter;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.Photo;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.photos.PhotosGetAll;
import com.vkontakte.android.data.VKList;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class PhotoFeedView extends FrameLayout {
    private static final int FIRST_PADDING = 8;
    private static final float touchslop = ViewConfiguration.get(VKApplication.context).getScaledTouchSlop();
    private PhotoViewsAdapter adapter;
    private ArrayList<Photo> allPhotos;
    private Paint bitmapPaint;
    private boolean dataLoading;
    private ListImageLoaderWrapper imgLoader;
    private int imgLoaderPage;
    private DecelerateInterpolator interpolator;
    private HorizontalListView list;
    private boolean moreAvailable;
    private int offset;
    private int oid;
    private int page;
    private int pageWidth;
    private ArrayList<PhotoLayout> photos;
    private Paint placeholderPaint;
    private int startOffset;
    private int totalPhotos;
    private VelocityTracker tracker;
    private ArrayList<Photo> unsortedPhotos;

    public PhotoFeedView(Context context) {
        super(context);
        this.startOffset = 0;
        this.unsortedPhotos = new ArrayList<>();
        this.photos = new ArrayList<>();
        this.totalPhotos = 0;
        this.page = 0;
        this.pageWidth = 0;
        this.offset = 0;
        this.allPhotos = new ArrayList<>();
        this.interpolator = new DecelerateInterpolator(1.5f);
        this.imgLoaderPage = 0;
        this.dataLoading = false;
        this.moreAvailable = true;
        init();
    }

    public PhotoFeedView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.startOffset = 0;
        this.unsortedPhotos = new ArrayList<>();
        this.photos = new ArrayList<>();
        this.totalPhotos = 0;
        this.page = 0;
        this.pageWidth = 0;
        this.offset = 0;
        this.allPhotos = new ArrayList<>();
        this.interpolator = new DecelerateInterpolator(1.5f);
        this.imgLoaderPage = 0;
        this.dataLoading = false;
        this.moreAvailable = true;
        init();
    }

    public PhotoFeedView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.startOffset = 0;
        this.unsortedPhotos = new ArrayList<>();
        this.photos = new ArrayList<>();
        this.totalPhotos = 0;
        this.page = 0;
        this.pageWidth = 0;
        this.offset = 0;
        this.allPhotos = new ArrayList<>();
        this.interpolator = new DecelerateInterpolator(1.5f);
        this.imgLoaderPage = 0;
        this.dataLoading = false;
        this.moreAvailable = true;
        init();
    }

    private void init() {
        this.placeholderPaint = new Paint();
        this.placeholderPaint.setColor(-921103);
        this.bitmapPaint = new Paint();
        this.bitmapPaint.setAntiAlias(true);
        this.bitmapPaint.setFilterBitmap(true);
        setFocusable(true);
        setFocusableInTouchMode(true);
        this.list = new HorizontalListView(getContext());
        HorizontalListView horizontalListView = this.list;
        PhotoViewsAdapter photoViewsAdapter = new PhotoViewsAdapter();
        this.adapter = photoViewsAdapter;
        horizontalListView.setAdapter((ListAdapter) photoViewsAdapter);
        this.list.setPadding(Global.scale(8.0f), 0, 0, 0);
        this.list.setClipToPadding(false);
        this.list.setDivider(new ColorDrawable(0));
        this.list.setDividerHeight(Global.scale(5.0f));
        this.list.setPadding(0, Global.scale(8.0f), 0, Global.scale(8.0f));
        if (Build.VERSION.SDK_INT <= 10) {
            this.list.setCacheColorHint(-13551805);
            this.list.setBackgroundColor(-13551805);
        }
        addView(this.list);
        this.list.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.vkontakte.android.ui.PhotoFeedView.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> arg0, View arg1, int pos, long arg3) {
                Bundle args = new Bundle();
                args.putInt("position", pos);
                args.putParcelableArrayList("list", PhotoFeedView.this.allPhotos);
                args.putInt("all_uid", PhotoFeedView.this.oid);
                args.putInt("total", PhotoFeedView.this.totalPhotos);
                Navigate.to("PhotoViewerFragment", args, (Activity) PhotoFeedView.this.getContext(), true, -1, -1);
            }
        });
        this.imgLoader = new ListImageLoaderWrapper(new ImageAdapter(), this.list, (ListImageLoaderWrapper.Listener) null);
        this.imgLoader.setOnScrollListener(new AbsListView.OnScrollListener() { // from class: com.vkontakte.android.ui.PhotoFeedView.2
            @Override // android.widget.AbsListView.OnScrollListener
            public void onScrollStateChanged(AbsListView view, int scrollState) {
            }

            @Override // android.widget.AbsListView.OnScrollListener
            public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                if (firstVisibleItem + visibleItemCount > totalItemCount - 5 && !PhotoFeedView.this.dataLoading && PhotoFeedView.this.moreAvailable) {
                    PhotoFeedView.this.preloadMorePhotos();
                }
            }
        });
    }

    public void init(List<Photo> firstPhotos, int oid, int total) {
        this.unsortedPhotos.addAll(firstPhotos);
        this.oid = oid;
        this.offset = firstPhotos.size();
        this.allPhotos.addAll(firstPhotos);
        this.totalPhotos = total;
        makePages(getWidth());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void makePages(int viewWidth) {
        Log.d("vk", "ViewWidth=" + viewWidth + ", unsorted size=" + this.unsortedPhotos.size());
        if (viewWidth == 0) {
            View v = ((Activity) getContext()).getWindow().getDecorView();
            Rect rect = new Rect();
            v.getGlobalVisibleRect(rect);
            viewWidth = rect.width();
            Log.d("vk", "NEW ViewWidth=" + viewWidth);
            if (viewWidth == 0) {
                post(new Runnable() { // from class: com.vkontakte.android.ui.PhotoFeedView.3
                    @Override // java.lang.Runnable
                    public void run() {
                        PhotoFeedView.this.makePages(0);
                    }
                });
                return;
            }
        }
        int viewWidth2 = Math.round(viewWidth * 1.2f);
        this.pageWidth = viewWidth2;
        float avgNphotos = viewWidth2 / Global.scale(80.0f);
        if (Global.isTablet) {
            avgNphotos *= 0.85f;
        }
        while (true) {
            if (this.unsortedPhotos.size() <= ((int) avgNphotos) && this.allPhotos.size() != this.totalPhotos) {
                break;
            }
            ArrayList<Float> ratios = new ArrayList<>();
            ArrayList<Float> ratiosCropped = new ArrayList<>();
            ArrayList<PhotoLayout> page = new ArrayList<>();
            for (Photo p : this.unsortedPhotos) {
                Photo.Image im = p.getImage('x');
                if (im == null) {
                    Log.e("vk", "x image is null");
                } else if (im.width > 0 && im.height > 0) {
                    ratios.add(Float.valueOf(im.width / im.height));
                } else {
                    ratios.add(Float.valueOf(1.2f));
                }
            }
            if (ratios.size() == 0) {
                break;
            }
            Iterator<Float> it2 = ratios.iterator();
            while (it2.hasNext()) {
                float ratio = it2.next().floatValue();
                ratiosCropped.add(Float.valueOf(Math.min(1.0f, ratio)));
            }
            float max_w = viewWidth2 - Global.scale(3.0f);
            float margin_w = Global.scale(4.0f);
            float nphotos = viewWidth2 / Global.scale(80.0f);
            for (int i = 0; i < Math.min(nphotos, ratios.size()); i++) {
                float r = ratios.get(i).floatValue();
                if (r < 0.9d) {
                    nphotos = (float) (((double) nphotos) + 0.3d);
                }
                if (r <= 1.1d && r >= 0.9d) {
                    nphotos = (float) (((double) nphotos) + 0.2d);
                }
            }
            if (max_w > Global.scale(800.0f)) {
                nphotos *= 0.85f;
            }
            float line_height_real = calculateMultiThumbsHeight(ratiosCropped.subList(0, Math.min(ratiosCropped.size(), Math.round(nphotos))), max_w, margin_w);
            float line_height = Global.scale(70.0f);
            int maxphotos = Math.min(Math.round(nphotos), this.unsortedPhotos.size());
            if ((this.unsortedPhotos.size() < Math.round(nphotos) && this.allPhotos.size() < this.totalPhotos) || this.unsortedPhotos.size() == 0) {
                break;
            }
            if (Math.round(nphotos) > this.unsortedPhotos.size()) {
                line_height_real = calculateMultiThumbsHeight(ratiosCropped.subList(0, Math.min(ratiosCropped.size(), Math.round(nphotos))), Math.round(Global.scale(80.0f) * maxphotos), margin_w);
            }
            for (int i2 = 0; i2 < maxphotos; i2++) {
                float thumb_ratio = ratiosCropped.remove(0).floatValue();
                int width = (int) (thumb_ratio * line_height_real);
                PhotoLayout layout = new PhotoLayout();
                layout.width = width;
                layout.height = (int) line_height;
                layout.photo = this.unsortedPhotos.remove(0);
                if (layout.photo != null) {
                    page.add(layout);
                }
            }
            this.photos.addAll(page);
            Log.i("vk", "Add page, size=" + page.size());
        }
        Log.i("vk", "photos : " + this.unsortedPhotos.size());
        updateEverything();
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

    private void updateEverything() {
        try {
            ((Activity) getContext()).runOnUiThread(new Runnable() { // from class: com.vkontakte.android.ui.PhotoFeedView.4
                @Override // java.lang.Runnable
                public void run() {
                    PhotoFeedView.this.invalidate();
                    PhotoFeedView.this.imgLoaderPage = PhotoFeedView.this.page;
                    PhotoFeedView.this.adapter.notifyDataSetChanged();
                    Log.i("vk", "Update photo feed images");
                    PhotoFeedView.this.imgLoader.updateImages();
                }
            });
        } catch (Exception x) {
            Log.w("vk", x);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void preloadMorePhotos() {
        this.dataLoading = true;
        new PhotosGetAll(this.oid, this.offset, 25).setCallback(new Callback<VKList<Photo>>() { // from class: com.vkontakte.android.ui.PhotoFeedView.5
            @Override // com.vkontakte.android.api.Callback
            public void success(VKList<Photo> photos) {
                PhotoFeedView.this.dataLoading = false;
                PhotoFeedView.this.totalPhotos = photos.total();
                PhotoFeedView.this.unsortedPhotos.addAll(photos);
                PhotoFeedView.this.offset += photos.size();
                PhotoFeedView.this.allPhotos.addAll(photos);
                PhotoFeedView.this.makePages(PhotoFeedView.this.getWidth());
                PhotoFeedView.this.moreAvailable = PhotoFeedView.this.allPhotos.size() < photos.total();
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                PhotoFeedView.this.dataLoading = false;
            }
        }).exec(this);
    }

    @Override // android.widget.FrameLayout, android.view.ViewGroup, android.view.View
    public void onLayout(boolean changed, int l, int t, int r, int b) {
        int w = r - l;
        int h = b - t;
        this.list.layout(0, ((-w) + h) - Global.scale(5.0f), w, h - Global.scale(5.0f));
    }

    public void onPause() {
        this.imgLoader.deactivate();
    }

    public void onResume() {
        this.imgLoader.activate();
    }

    private class PhotoLayout {
        int height;
        Bitmap image;
        Photo photo;
        int width;

        private PhotoLayout() {
        }
    }

    private class PhotoViewsAdapter extends BaseAdapter {
        private PhotoViewsAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return PhotoFeedView.this.photos.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return 0L;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            FixedImageView iv;
            if (convertView == null) {
                iv = PhotoFeedView.this.new FixedImageView(PhotoFeedView.this.getContext());
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            } else {
                iv = (FixedImageView) convertView;
            }
            PhotoLayout l = (PhotoLayout) PhotoFeedView.this.photos.get(position);
            iv.w = l.width;
            iv.h = l.height;
            if (PhotoFeedView.this.imgLoader.isAlreadyLoaded(l.photo.getImage('m').url)) {
                iv.setImageBitmap(PhotoFeedView.this.imgLoader.get(l.photo.getImage('m').url));
            } else {
                iv.setImageDrawable(new ColorDrawable(-921103));
            }
            return iv;
        }
    }

    private class ImageAdapter implements ListImageLoaderAdapter {
        private ImageAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return PhotoFeedView.this.photos.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return 1;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            return ((PhotoLayout) PhotoFeedView.this.photos.get(item)).photo.getImage('m').url;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            View v;
            if (item >= PhotoFeedView.this.list.getFirstVisiblePosition() && item <= PhotoFeedView.this.list.getLastVisiblePosition() && (v = PhotoFeedView.this.list.getChildAt(item - PhotoFeedView.this.list.getFirstVisiblePosition())) != null) {
                ((ImageView) v).setImageBitmap(bitmap);
            }
        }
    }

    private class FixedImageView extends ImageView {
        int h;
        int w;

        public FixedImageView(Context context) {
            super(context);
        }

        @Override // android.widget.ImageView, android.view.View
        public void onMeasure(int wms, int hms) {
            setMeasuredDimension(this.h, this.w);
        }

        @Override // android.widget.ImageView
        public void setImageBitmap(Bitmap bmp) {
            if (bmp != null) {
                Matrix m = new Matrix();
                m.postRotate(90.0f);
                bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, false);
            }
            super.setImageBitmap(bmp);
        }
    }

    public void onClick(int[] item) {
    }

    @Override // android.widget.FrameLayout, android.view.View
    public void onMeasure(int wms, int hms) {
        super.onMeasure(wms, View.MeasureSpec.makeMeasureSpec(Global.scale(85.0f), APIRequest.ERROR_FLAG_LOCALIZED));
    }
}
