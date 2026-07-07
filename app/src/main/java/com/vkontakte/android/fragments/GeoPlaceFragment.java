package com.vkontakte.android.fragments;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.google.android.gms.common.GooglePlayServicesUtil;
import com.google.android.gms.drive.DriveFile;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.GoogleMapOptions;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.MapsInitializer;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.vkontakte.android.ActivityUtils;
import com.vkontakte.android.GeoAttachment;
import com.vkontakte.android.GeoPlace;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImageCache;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.places.PlacesGetInfo;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class GeoPlaceFragment extends VKFragment {
    private GeoAttachment att;
    private APIRequest currentRequest;
    private MapView mapView;
    private View view;
    private GeoPlace place = null;
    private String groupPhoto = "";
    private String groupStatus = "";
    private ArrayList<String> userPhotos = new ArrayList<>();
    private boolean noMaps = false;

    @Override // android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        this.att = (GeoAttachment) getArguments().getParcelable("point");
        setTitle(R.string.place);
        if (!ActivityUtils.requireGoogleMaps(getActivity(), true)) {
            this.noMaps = true;
        }
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        if (this.noMaps) {
            return new View(getActivity());
        }
        this.view = inflater.inflate(R.layout.place_header, (ViewGroup) null);
        if (!Global.isAppInstalled(getActivity(), "com.google.android.apps.maps") || GooglePlayServicesUtil.isGooglePlayServicesAvailable(VKApplication.context) != 0) {
            return this.view;
        }
        this.mapView = new MapView(getActivity(), new GoogleMapOptions().compassEnabled(false).zoomControlsEnabled(false)) { // from class: com.vkontakte.android.fragments.GeoPlaceFragment.1
            @Override // android.view.ViewGroup, android.view.View
            public boolean dispatchTouchEvent(MotionEvent ev) {
                return false;
            }
        };
        this.mapView.onCreate(savedInstanceState);
        try {
            MapsInitializer.initialize(getActivity());
        } catch (Exception e) {
        }
        ((ViewGroup) this.view.findViewById(R.id.place_map_wrap)).addView(this.mapView);
        GoogleMap map = this.mapView.getMap();
        map.setMyLocationEnabled(true);
        map.getUiSettings().setMyLocationButtonEnabled(false);
        map.moveCamera(CameraUpdateFactory.newCameraPosition(new CameraPosition.Builder().target(new LatLng(this.att.lat, this.att.lon)).zoom(16.0f).build()));
        map.addMarker(new MarkerOptions().position(new LatLng(this.att.lat, this.att.lon)));
        ((TextView) this.view.findViewById(R.id.place_title)).setText(this.att.title);
        ((TextView) this.view.findViewById(R.id.place_address)).setText(this.att.address);
        ((TextView) this.view.findViewById(R.id.place_status)).setText(this.groupStatus);
        ((TextView) this.view.findViewById(R.id.place_checkins)).setText(this.place == null ? "" : "" + this.place.checkins);
        updateUserPhotos();
        updateFieldsVisibility();
        this.view.findViewById(R.id.place_map_wrap).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.GeoPlaceFragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                try {
                    Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("geo:" + GeoPlaceFragment.this.place.lat + "," + GeoPlaceFragment.this.place.lon + "?z=18&q=" + GeoPlaceFragment.this.place.lat + "," + GeoPlaceFragment.this.place.lon));
                    GeoPlaceFragment.this.startActivity(intent);
                } catch (Throwable th) {
                    new VKAlertDialog.Builder(GeoPlaceFragment.this.getActivity()).setTitle(R.string.maps_not_available).setMessage(R.string.maps_not_available_descr).setPositiveButton(R.string.open_google_play, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.GeoPlaceFragment.2.1
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog, int which) {
                            Intent intent2 = new Intent("android.intent.action.VIEW", Uri.parse("https://play.google.com/store/apps/details?id=com.google.android.apps.maps"));
                            intent2.addFlags(DriveFile.MODE_READ_ONLY);
                            GeoPlaceFragment.this.startActivity(intent2);
                        }
                    }).setNegativeButton(R.string.close, (DialogInterface.OnClickListener) null).show();
                }
            }
        });
        if (getArguments().getBoolean("checkin")) {
            this.view.findViewById(R.id.place_btn_checkin).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.GeoPlaceFragment.3
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    Intent intent = new Intent();
                    intent.putExtra("point", GeoPlaceFragment.this.att);
                    GeoPlaceFragment.this.getActivity().setResult(-1, intent);
                    GeoPlaceFragment.this.getActivity().finish();
                }
            });
        } else {
            this.view.findViewById(R.id.place_btn_checkin).setVisibility(8);
        }
        View.OnClickListener clickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.GeoPlaceFragment.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (GeoPlaceFragment.this.place != null && GeoPlaceFragment.this.place.groupID != 0) {
                    Bundle args = new Bundle();
                    args.putInt("id", -GeoPlaceFragment.this.place.groupID);
                    Navigate.to("ProfileFragment", args, GeoPlaceFragment.this.getActivity());
                }
            }
        };
        this.view.findViewById(R.id.place_photo).setOnClickListener(clickListener);
        this.view.findViewById(R.id.place_title).setOnClickListener(clickListener);
        this.view.findViewById(R.id.place_status).setOnClickListener(clickListener);
        this.view.findViewById(R.id.place_checkins_wrap).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.GeoPlaceFragment.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Bundle args = new Bundle();
                args.putInt("place_id", GeoPlaceFragment.this.att.id);
                args.putString("title", GeoPlaceFragment.this.getResources().getString(R.string.checked_in));
                Navigate.to("userlist.CheckinsListFragment", args, GeoPlaceFragment.this.getActivity());
            }
        });
        return this.view;
    }

    @Override // android.app.Fragment
    public void onPause() {
        super.onPause();
        if (this.mapView != null) {
            this.mapView.onPause();
        }
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
        if (this.mapView != null) {
            this.mapView.onResume();
        }
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle b) {
        super.onCreate(b);
        loadData();
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        if (this.currentRequest != null) {
            this.currentRequest.cancel();
            this.currentRequest = null;
        }
    }

    @Override // android.app.Fragment, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration cfg) {
        super.onConfigurationChanged(cfg);
        updateVisiblePhotos();
    }

    private void updateVisiblePhotos() {
        this.view.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.vkontakte.android.fragments.GeoPlaceFragment.6
            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public boolean onPreDraw() {
                GeoPlaceFragment.this.view.getViewTreeObserver().removeOnPreDrawListener(this);
                ViewGroup vg = (ViewGroup) GeoPlaceFragment.this.view.findViewById(R.id.place_checkins_wrap);
                for (int i = 0; i < vg.getChildCount(); i++) {
                    View v = vg.getChildAt(i);
                    if (v.getRight() > vg.getWidth() - Global.scale(10.0f)) {
                        v.setVisibility(4);
                    } else {
                        v.setVisibility(0);
                    }
                }
                return true;
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateFieldsVisibility() {
        this.view.findViewById(R.id.place_checkins_highlight).setVisibility((this.place == null || this.place.checkins <= 0) ? 8 : 0);
        this.view.findViewById(R.id.place_address).setVisibility((this.place == null || this.place.address == null || this.place.address.length() <= 0) ? 8 : 0);
        if (this.view.findViewById(R.id.place_checkins_highlight).getVisibility() != 0 || this.view.findViewById(R.id.place_address).getVisibility() != 0) {
            this.view.findViewById(R.id.place_separator).setVisibility(8);
        } else {
            this.view.findViewById(R.id.place_separator).setVisibility(0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateUserPhotos() {
        for (int i = 0; i < Math.min(10, this.userPhotos.size()); i++) {
            ImageView iv = new ImageView(getActivity());
            iv.setImageResource(R.drawable.user_placeholder);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Global.scale(35.0f), Global.scale(35.0f));
            lp.rightMargin = Global.scale(4.0f);
            ((ViewGroup) this.view.findViewById(R.id.place_checkins_wrap)).addView(iv, lp);
        }
        updateVisiblePhotos();
        new Thread(new Runnable() { // from class: com.vkontakte.android.fragments.GeoPlaceFragment.7
            @Override // java.lang.Runnable
            public void run() {
                if (GeoPlaceFragment.this.groupPhoto != null) {
                    final Bitmap gp = ImageCache.get(GeoPlaceFragment.this.groupPhoto);
                    if (GeoPlaceFragment.this.view != null) {
                        GeoPlaceFragment.this.view.post(new Runnable() { // from class: com.vkontakte.android.fragments.GeoPlaceFragment.7.1
                            @Override // java.lang.Runnable
                            public void run() {
                                ((ImageView) GeoPlaceFragment.this.view.findViewById(R.id.place_photo)).setImageBitmap(gp);
                            }
                        });
                    } else {
                        return;
                    }
                }
                for (int i2 = 0; i2 < Math.min(10, GeoPlaceFragment.this.userPhotos.size()); i2++) {
                    final ImageView iv2 = (ImageView) ((ViewGroup) GeoPlaceFragment.this.view.findViewById(R.id.place_checkins_wrap)).getChildAt(i2 + 1);
                    final Bitmap bmp = ImageCache.get((String) GeoPlaceFragment.this.userPhotos.get(i2));
                    if (GeoPlaceFragment.this.view != null) {
                        GeoPlaceFragment.this.view.post(new Runnable() { // from class: com.vkontakte.android.fragments.GeoPlaceFragment.7.2
                            @Override // java.lang.Runnable
                            public void run() {
                                iv2.setImageBitmap(bmp);
                            }
                        });
                    } else {
                        return;
                    }
                }
            }
        }).start();
    }

    private void loadData() {
        this.currentRequest = new PlacesGetInfo(this.att.id).setCallback(new Callback<PlacesGetInfo.Result>() { // from class: com.vkontakte.android.fragments.GeoPlaceFragment.8
            @Override // com.vkontakte.android.api.Callback
            public void success(PlacesGetInfo.Result r) {
                GeoPlaceFragment.this.currentRequest = null;
                GeoPlaceFragment.this.place = r.place;
                GeoPlaceFragment.this.userPhotos = r.userPhotos;
                GeoPlaceFragment.this.groupStatus = r.groupStatus;
                GeoPlaceFragment.this.groupPhoto = r.groupPhoto;
                if (GeoPlaceFragment.this.view != null) {
                    ((TextView) GeoPlaceFragment.this.view.findViewById(R.id.place_status)).setText(GeoPlaceFragment.this.groupStatus);
                    ((TextView) GeoPlaceFragment.this.view.findViewById(R.id.place_checkins)).setText("" + GeoPlaceFragment.this.place.checkins);
                    GeoPlaceFragment.this.updateUserPhotos();
                    GeoPlaceFragment.this.updateFieldsVisibility();
                }
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                GeoPlaceFragment.this.currentRequest = null;
            }
        }).exec(getActivity());
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onDestroyView() {
        super.onDestroyView();
        if (this.mapView != null) {
            this.mapView.onDestroy();
        }
        this.view = null;
        this.mapView = null;
    }
}
