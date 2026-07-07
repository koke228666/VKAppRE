package com.vkontakte.android;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.support.v4.view.MotionEventCompat;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
//import com.google.android.gms.location.LocationClient;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.MapsInitializer;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.places.PlacesAdd;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class SelectGeoPointActivity extends Activity {
    private EditText addressEdit;
    private boolean firstLocUpdate = true;
    //private LocationClient locationClient;
    private GoogleMap map;
    private boolean mapMoved;
    private MapView mapView;
    private Marker marker;
    private View okBtn;
    private LatLng selectedPoint;
    private EditText titleEdit;

    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        getActionBar().setDisplayHomeAsUpEnabled(true);
        this.okBtn = View.inflate(this, R.layout.ab_done_right, null);
        ((TextView) this.okBtn.findViewById(R.id.ab_done_text)).setText(getIntent().getBooleanExtra("create_place", false) ? R.string.done : R.string.select);
        if (ActivityUtils.requireGoogleMaps(this, true)) {
            enableBtn(false);
            this.okBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.SelectGeoPointActivity.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    final GeoAttachment att = new GeoAttachment();
                    att.lat = SelectGeoPointActivity.this.selectedPoint.latitude;
                    att.lon = SelectGeoPointActivity.this.selectedPoint.longitude;
                    if (!SelectGeoPointActivity.this.getIntent().getBooleanExtra("create_place", false)) {
                        final ProgressDialog pdlg = new ProgressDialog(SelectGeoPointActivity.this);
                        pdlg.setMessage(SelectGeoPointActivity.this.getResources().getString(R.string.loading));
                        pdlg.setCancelable(false);
                        pdlg.show();
                        new Thread(new Runnable() { // from class: com.vkontakte.android.SelectGeoPointActivity.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                String country = "??";
                                try {
                                    Geocoder geocoder = new Geocoder(SelectGeoPointActivity.this.getBaseContext(), Locale.getDefault());
                                    List<Address> addrs = geocoder.getFromLocation(att.lat, att.lon, 1);
                                    Address addr = addrs.get(0);
                                    new ArrayList();
                                    String a = addr.getAddressLine(0);
                                    country = addr.getCountryCode();
                                    att.address = a;
                                } catch (Exception x) {
                                    Log.w("vk", x);
                                }
                                pdlg.dismiss();
                                Intent intent = new Intent();
                                intent.putExtra("point", att);
                                intent.putExtra("country", country);
                                SelectGeoPointActivity.this.setResult(-1, intent);
                                SelectGeoPointActivity.this.finish();
                            }
                        }).start();
                        return;
                    }
                    new PlacesAdd(SelectGeoPointActivity.this.titleEdit.getText().toString(), SelectGeoPointActivity.this.addressEdit.getText().toString(), att.lat, att.lon).setCallback(new SimpleCallback<Integer>(SelectGeoPointActivity.this) { // from class: com.vkontakte.android.SelectGeoPointActivity.1.2
                        @Override // com.vkontakte.android.api.Callback
                        public void success(Integer id) {
                            att.id = id.intValue();
                            att.address = SelectGeoPointActivity.this.addressEdit.getText().toString();
                            att.title = SelectGeoPointActivity.this.titleEdit.getText().toString();
                            Intent intent = new Intent();
                            intent.putExtra("point", att);
                            SelectGeoPointActivity.this.setResult(-1, intent);
                            SelectGeoPointActivity.this.finish();
                        }
                    }).wrapProgress(SelectGeoPointActivity.this).exec(SelectGeoPointActivity.this);
                }
            });
            this.mapView = new MapView(this);
            if (getIntent().getBooleanExtra("create_place", false)) {
                setTitle(R.string.add_place);
                LinearLayout ll = new LinearLayout(this);
                ll.setOrientation(1);
                ll.addView(this.mapView, new LinearLayout.LayoutParams(-1, -1, 1.0f));
                View sep = new View(this);
                sep.setBackgroundColor(-3158065);
                ll.addView(sep, new LinearLayout.LayoutParams(-1, Global.scale(1.0f)));
                this.titleEdit = new EditText(this);
                this.titleEdit.setBackgroundResource(R.drawable.bg_post_comments_top);
                this.titleEdit.setPadding(this.titleEdit.getPaddingLeft() + Global.scale(10.0f), this.titleEdit.getPaddingTop() + Global.scale(10.0f), this.titleEdit.getPaddingRight() + Global.scale(10.0f), this.titleEdit.getPaddingBottom() + Global.scale(10.0f));
                this.titleEdit.setInputType(524289);
                ll.addView(this.titleEdit, new LinearLayout.LayoutParams(-1, -2));
                this.addressEdit = new EditText(this);
                this.addressEdit.setInputType(524289);
                this.addressEdit.setBackgroundResource(R.drawable.bg_post_comments_btm);
                this.addressEdit.setPadding(this.addressEdit.getPaddingLeft() + Global.scale(10.0f), this.addressEdit.getPaddingTop() + Global.scale(10.0f), this.addressEdit.getPaddingRight() + Global.scale(10.0f), this.addressEdit.getPaddingBottom() + Global.scale(10.0f));
                ll.addView(this.addressEdit, new LinearLayout.LayoutParams(-1, -2));
                this.titleEdit.setHint(R.string.create_album_title);
                this.addressEdit.setHint(R.string.address);
                this.titleEdit.setText(getIntent().getStringExtra("place_title"));
                this.addressEdit.setText(getIntent().getStringExtra("place_address"));
                setContentView(ll);
            } else {
                setContentView(this.mapView);
            }
            this.mapView.onCreate(b);
            this.map = this.mapView.getMap();
            if (this.map == null) {
                Toast.makeText(this, R.string.error, 0).show();
                finish();
            }
            this.map.setMyLocationEnabled(true);
            try {
                MapsInitializer.initialize(this);
            } catch (Exception e) {
            }
            this.map.setOnMyLocationChangeListener(new GoogleMap.OnMyLocationChangeListener() { // from class: com.vkontakte.android.SelectGeoPointActivity.2
                @Override // com.google.android.gms.maps.GoogleMap.OnMyLocationChangeListener
                public void onMyLocationChange(Location ml) {
                    if (!SelectGeoPointActivity.this.mapMoved || SelectGeoPointActivity.this.firstLocUpdate) {
                        SelectGeoPointActivity.this.map.moveCamera(CameraUpdateFactory.newLatLngZoom(SelectGeoPointActivity.this.selectedPoint = new LatLng(ml.getLatitude(), ml.getLongitude()), 15.0f));
                    }
                    if (SelectGeoPointActivity.this.firstLocUpdate) {
                        SelectGeoPointActivity.this.enableBtn(true);
                        if (!SelectGeoPointActivity.this.getIntent().hasExtra("prevLat")) {
                            SelectGeoPointActivity.this.initMarker(ml.getLatitude(), ml.getLongitude());
                        }
                        SelectGeoPointActivity.this.firstLocUpdate = false;
                    }
                }
            });
            this.map.setOnCameraChangeListener(new GoogleMap.OnCameraChangeListener() { // from class: com.vkontakte.android.SelectGeoPointActivity.3
                @Override // com.google.android.gms.maps.GoogleMap.OnCameraChangeListener
                public void onCameraChange(CameraPosition pos) {
                    SelectGeoPointActivity.this.mapMoved = true;
                }
            });
            this.map.setOnMapClickListener(new GoogleMap.OnMapClickListener() { // from class: com.vkontakte.android.SelectGeoPointActivity.4
                @Override // com.google.android.gms.maps.GoogleMap.OnMapClickListener
                public void onMapClick(LatLng ll2) {
                    if (SelectGeoPointActivity.this.marker != null) {
                        SelectGeoPointActivity.this.marker.setPosition(ll2);
                    } else {
                        SelectGeoPointActivity.this.initMarker(ll2.latitude, ll2.longitude);
                        SelectGeoPointActivity.this.enableBtn(true);
                    }
                    SelectGeoPointActivity.this.selectedPoint = ll2;
                }
            });
            if (getIntent().hasExtra("prevLat")) {
                initMarker(getIntent().getDoubleExtra("prevLat", 0.0d), getIntent().getDoubleExtra("prevLon", 0.0d));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void enableBtn(boolean enable) {
        this.okBtn.setEnabled(enable);
        if (Build.VERSION.SDK_INT >= 11) {
            this.okBtn.findViewById(R.id.ab_done_text).setAlpha(enable ? 1.0f : 0.5f);
        } else {
            ((TextView) this.okBtn.findViewById(R.id.ab_done_text)).getCompoundDrawables()[0].setAlpha(enable ? MotionEventCompat.ACTION_MASK : 128);
            ((TextView) this.okBtn.findViewById(R.id.ab_done_text)).setTextColor(enable ? -1 : -2130706433);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initMarker(double lat, double lon) {
        this.marker = this.map.addMarker(new MarkerOptions().position(new LatLng(lat, lon)).draggable(true));
        this.map.setOnMarkerDragListener(new GoogleMap.OnMarkerDragListener() { // from class: com.vkontakte.android.SelectGeoPointActivity.5
            @Override // com.google.android.gms.maps.GoogleMap.OnMarkerDragListener
            public void onMarkerDragStart(Marker arg0) {
            }

            @Override // com.google.android.gms.maps.GoogleMap.OnMarkerDragListener
            public void onMarkerDragEnd(Marker m) {
                SelectGeoPointActivity.this.selectedPoint = m.getPosition();
            }

            @Override // com.google.android.gms.maps.GoogleMap.OnMarkerDragListener
            public void onMarkerDrag(Marker arg0) {
            }
        });
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuItem item = menu.add(R.string.send);
        item.setActionView(this.okBtn);
        item.setShowAsAction(2);
        return true;
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 16908332) {
            setResult(0);
            finish();
            return true;
        }
        return true;
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        if (this.mapView != null) {
            this.mapView.onResume();
        }
    }

    @Override // android.app.Activity
    public void onPause() {
        super.onPause();
        if (this.mapView != null) {
            this.mapView.onPause();
        }
    }

    @Override // android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        if (Build.VERSION.SDK_INT < 11) {
            ((TextView) this.okBtn.findViewById(R.id.ab_done_text)).getCompoundDrawables()[0].setAlpha(MotionEventCompat.ACTION_MASK);
        }
        if (this.mapView != null) {
            this.mapView.onDestroy();
        }
    }
}
