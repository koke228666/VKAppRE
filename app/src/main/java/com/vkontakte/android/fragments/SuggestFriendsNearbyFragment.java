package com.vkontakte.android.fragments;

import android.R;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.support.v4.view.MotionEventCompat;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GooglePlayServicesClient;
import com.google.android.gms.common.GooglePlayServicesUtil;
//import com.google.android.gms.location.LocationClient;
//import com.google.android.gms.location.LocationListener;
//import com.google.android.gms.location.LocationRequest;
import com.vkontakte.android.Global;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.users.UsersGetNearby;
import com.vkontakte.android.data.VKList;
import com.vkontakte.android.fragments.SuggestionsFragment;

/* JADX INFO: loaded from: classes.dex */
/*
public class SuggestFriendsNearbyFragment extends SuggestionsFragment {
    private LocationClient locationClient;
    private LocationListener locationListener = new LocationListener() { // from class: com.vkontakte.android.fragments.SuggestFriendsNearbyFragment.1
        @Override // com.google.android.gms.location.LocationListener
        public void onLocationChanged(Location location) {
            SuggestFriendsNearbyFragment.this.onLocationUpdated(location);
        }
    };
    private android.location.LocationListener locationListener2 = new android.location.LocationListener() { // from class: com.vkontakte.android.fragments.SuggestFriendsNearbyFragment.2
        @Override // android.location.LocationListener
        public void onLocationChanged(Location location) {
            SuggestFriendsNearbyFragment.this.onLocationUpdated(location);
        }

        @Override // android.location.LocationListener
        public void onStatusChanged(String provider, int status, Bundle extras) {
        }

        @Override // android.location.LocationListener
        public void onProviderEnabled(String provider) {
        }

        @Override // android.location.LocationListener
        public void onProviderDisabled(String provider) {
        }
    };
    private Location lastLocation = null;

    @Override // com.vkontakte.android.fragments.SuggestionsFragment, android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(1, 0);
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
        startUpdatingLocation();
    }

    @Override // android.app.Fragment
    public void onPause() {
        stopUpdatingLocation();
        super.onPause();
    }

    @Override // com.vkontakte.android.fragments.SuggestionsFragment, android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        FrameLayout fl = (FrameLayout) super.onCreateView(inflater, container, savedInstanceState);
        Context themedContext = new ContextThemeWrapper(getActivity(), android.R.style.Theme_Holo_Light_Dialog);
        View placeholder = inflater.inflate(com.vkontakte.android.R.layout.friends_nearby_placeholder, (ViewGroup) null);
        fl.addView(placeholder, new FrameLayout.LayoutParams(-1, Global.scale(214.0f)));
        fl.removeView(this.progress);
        this.list.setEmptyView(placeholder);
        this.list.setDrawSelectorOnTop(true);
        fl.setMinimumHeight(Global.scale(214.0f));
        fl.setBackgroundColor(0);
        ImageView icon = (ImageView) placeholder.findViewById(com.vkontakte.android.R.id.nearby_icon);
        icon.setImageDrawable(new LayerDrawable(new Drawable[]{getResources().getDrawable(com.vkontakte.android.R.drawable.ic_nearby), new AnimatedGradientMaskDrawable(Global.getResBitmap(getResources(), com.vkontakte.android.R.drawable.ic_nearby))}));
        this.list.setSelector(com.vkontakte.android.R.drawable.highlight);
        LinearLayout content = new LinearLayout(themedContext);
        content.setOrientation(1);
        content.addView(fl, new LinearLayout.LayoutParams(-1, -2));
        View divider = new View(themedContext);
        TypedArray ta = themedContext.obtainStyledAttributes(new int[]{R.attr.dividerHorizontal});
        divider.setBackgroundDrawable(ta.getDrawable(0));
        this.list.setDivider(ta.getDrawable(0));
        this.list.setDividerHeight(Global.scale(1.0f));
        ta.recycle();
        content.addView(divider, new LinearLayout.LayoutParams(-1, Global.scale(1.0f)));
        Button qrBtn = new Button(themedContext, null, R.attr.buttonBarButtonStyle);
        qrBtn.setText(com.vkontakte.android.R.string.friends_nearby_qr);
        content.addView(qrBtn);
        qrBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.SuggestFriendsNearbyFragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                BarcodeShareFragment fragment = new BarcodeShareFragment();
                SuggestFriendsNearbyFragment.this.getDialog().hide();
                SuggestFriendsNearbyFragment.this.onPause();
                fragment.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.vkontakte.android.fragments.SuggestFriendsNearbyFragment.3.1
                    @Override // android.content.DialogInterface.OnDismissListener
                    public void onDismiss(DialogInterface dialog) {
                        if (!SuggestFriendsNearbyFragment.this.isDetached() && SuggestFriendsNearbyFragment.this.getDialog() != null) {
                            SuggestFriendsNearbyFragment.this.getDialog().show();
                            SuggestFriendsNearbyFragment.this.onResume();
                        }
                    }
                });
                fragment.show(SuggestFriendsNearbyFragment.this.getFragmentManager(), "qrcode_dlg");
            }
        });
        return content;
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onStart() {
        super.onStart();
        if (getDialog() != null) {
            int minDisplaySize = Math.min(getResources().getDisplayMetrics().widthPixels, getResources().getDisplayMetrics().heightPixels);
            getDialog().getWindow().setLayout(Math.min(minDisplaySize - Global.scale(20.0f), Global.scale(330.0f)), -2);
        }
    }

    @Override // com.vkontakte.android.fragments.SuggestionsFragment
    protected void loadData() {
    }

    @Override // com.vkontakte.android.fragments.SuggestionsFragment
    protected void onItemClick(int pos, long id, Object item) {
        Bundle args = new Bundle();
        args.putInt("id", (int) id);
        Navigate.to("ProfileFragment", args, getActivity());
    }

    @Override // com.vkontakte.android.fragments.SuggestionsFragment
    protected String getListTitle() {
        return null;
    }

    private void startUpdatingLocation() {
        if (GooglePlayServicesUtil.isGooglePlayServicesAvailable(getActivity()) == 0) {
            this.locationClient = new LocationClient(getActivity(), new GooglePlayServicesClient.ConnectionCallbacks() { // from class: com.vkontakte.android.fragments.SuggestFriendsNearbyFragment.4
                @Override // com.google.android.gms.common.GooglePlayServicesClient.ConnectionCallbacks
                public void onConnected(Bundle bundle) {
                    SuggestFriendsNearbyFragment.this.locationClient.requestLocationUpdates(LocationRequest.create().setPriority(100), SuggestFriendsNearbyFragment.this.locationListener);
                }

                @Override // com.google.android.gms.common.GooglePlayServicesClient.ConnectionCallbacks
                public void onDisconnected() {
                }
            }, new GooglePlayServicesClient.OnConnectionFailedListener() { // from class: com.vkontakte.android.fragments.SuggestFriendsNearbyFragment.5
                @Override // com.google.android.gms.common.GooglePlayServicesClient.OnConnectionFailedListener
                public void onConnectionFailed(ConnectionResult connectionResult) {
                    SuggestFriendsNearbyFragment.this.locationClient = null;
                    SuggestFriendsNearbyFragment.this.startUpdationgLocationOld();
                }
            });
            this.locationClient.connect();
        } else {
            startUpdationgLocationOld();
        }
    }

    // JADX INFO: Access modifiers changed from: private
    public void startUpdationgLocationOld() {
        LocationManager mgr = (LocationManager) VKApplication.context.getSystemService("location");
        try {
            mgr.requestLocationUpdates("network", 10000L, 100.0f, this.locationListener2);
        } catch (Exception e) {
        }
        try {
            mgr.requestLocationUpdates("gps", 10000L, 100.0f, this.locationListener2);
        } catch (Exception e2) {
        }
    }

    private void stopUpdatingLocation() {
        this.lastLocation = null;
        if (this.locationClient != null) {
            this.locationClient.removeLocationUpdates(this.locationListener);
            this.locationClient.disconnect();
            this.locationClient = null;
        } else {
            LocationManager mgr = (LocationManager) VKApplication.context.getSystemService("location");
            mgr.removeUpdates(this.locationListener2);
        }
    }

    // JADX INFO: Access modifiers changed from: private
    public void onLocationUpdated(Location loc) {
        boolean first = this.lastLocation == null;
        this.lastLocation = loc;
        if (first) {
            poll();
        }
    }

    // JADX INFO: Access modifiers changed from: private
    public void poll() {
        if (this.lastLocation != null && getActivity() != null) {
            new UsersGetNearby(this.lastLocation.getLatitude(), this.lastLocation.getLongitude(), Math.round(this.lastLocation.getAccuracy()), 2, 300).setCallback(new Callback<VKList<UserProfile>>() { // from class: com.vkontakte.android.fragments.SuggestFriendsNearbyFragment.6
                @Override // com.vkontakte.android.api.Callback
                public void success(VKList<UserProfile> _users) {
                    SuggestFriendsNearbyFragment.this.users.clear();
                    SuggestFriendsNearbyFragment.this.users.addAll(_users);
                    SuggestFriendsNearbyFragment.this.updateList();
                    new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.SuggestFriendsNearbyFragment.6.1
                        @Override // java.lang.Runnable
                        public void run() {
                            SuggestFriendsNearbyFragment.this.poll();
                        }
                    }, 2000L);
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                    new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.SuggestFriendsNearbyFragment.6.2
                        @Override // java.lang.Runnable
                        public void run() {
                            SuggestFriendsNearbyFragment.this.poll();
                        }
                    }, 5000L);
                }
            }).exec(getActivity());
        }
    }

    @Override // com.vkontakte.android.fragments.SuggestionsFragment
    protected BaseAdapter getAdapter() {
        return new UsersAdapter();
    }

    protected class UsersAdapter extends SuggestionsFragment.UsersAdapter {
        protected UsersAdapter() {
            super();
        }

        @Override // com.vkontakte.android.fragments.SuggestionsFragment.UsersAdapter, android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            View v = super.getView(position, convertView, parent);
            v.setBackgroundDrawable(null);
            if (v.findViewById(com.vkontakte.android.R.id.view1) != null) {
                ((ViewGroup) v).removeView(v.findViewById(com.vkontakte.android.R.id.view1));
            }
            v.setPadding(0, 0, 0, 0);
            return v;
        }
    }

    private class AnimatedGradientMaskDrawable extends Drawable {
        private static final long DURATION = 5000;
        private Bitmap bitmap;
        private Paint colorPaint;
        private long animStartTime = System.currentTimeMillis();
        private Paint maskPaint = new Paint();
        private Paint bmpPaint = new Paint();

        public AnimatedGradientMaskDrawable(Bitmap b) {
            this.bitmap = b;
            this.bmpPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
            this.colorPaint = new Paint();
            this.colorPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
            this.colorPaint.setColor(-15108419);
        }

        @Override // android.graphics.drawable.Drawable
        public void draw(Canvas canvas) {
            canvas.saveLayer(new RectF(getBounds()), null, 31);
            float time = ((System.currentTimeMillis() - this.animStartTime) % DURATION) / 5000.0f;
            int alpha = ((double) time) < 0.7d ? MotionEventCompat.ACTION_MASK : Math.round((1.0f - ((time - 0.7f) / 0.3f)) * 255.0f);
            this.maskPaint.setShader(new RadialGradient(this.bitmap.getWidth() / 2, this.bitmap.getHeight() / 2, Math.max(Math.round(((double) this.bitmap.getWidth()) * 1.25d * ((double) time)), 1.0E-5f), new int[]{0, alpha << 24, 0}, new float[]{0.2f, 0.5f, 1.0f}, Shader.TileMode.CLAMP));
            canvas.drawRect(getBounds(), this.maskPaint);
            canvas.drawBitmap(this.bitmap, (Rect) null, copyBounds(), this.bmpPaint);
            canvas.drawRect(getBounds(), this.colorPaint);
            canvas.restore();
            invalidateSelf();
        }

        @Override // android.graphics.drawable.Drawable
        public void setAlpha(int alpha) {
        }

        @Override // android.graphics.drawable.Drawable
        public void setColorFilter(ColorFilter cf) {
        }

        @Override // android.graphics.drawable.Drawable
        public int getOpacity() {
            return 0;
        }

        @Override // android.graphics.drawable.Drawable
        public int getIntrinsicWidth() {
            return this.bitmap.getWidth();
        }

        @Override // android.graphics.drawable.Drawable
        public int getIntrinsicHeight() {
            return this.bitmap.getHeight();
        }
    }
}*/
