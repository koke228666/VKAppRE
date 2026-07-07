package com.vkontakte.android;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.GoogleMapOptions;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.MapsInitializer;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.places.PlacesSearch;
import com.vkontakte.android.data.VKList;
import com.vkontakte.android.ui.LoadMoreFooterView;
import com.vkontakte.android.ui.PaddingColorDrawable;
import com.vkontakte.android.ui.SearchViewWrapper;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class CheckInActivity extends VKActivity {
    private static final int CHECKIN_RESULT = 8345;
    private static final int CREATE_PLACE_RESULT = 8346;
    private PlacesAdapter adapter;
    private APIRequest currentRequest;
    private ListImageLoaderWrapper imgLoader;
    private ListView list;
    private GoogleMap map;
    private MapView mapView;
    private ArrayList<GeoPlace> places;
    private Location prevLocation;
    private LoadMoreFooterView progress;
    private Runnable searchRunnable;
    private SearchViewWrapper searchView;
    private boolean firstLocationUpdate = false;
    private ArrayList<GeoPlace> nearPlaces = new ArrayList<>();
    private ArrayList<GeoPlace> searchResults = new ArrayList<>();
    private GeoPlace currentLocation = new GeoPlace();
    private GeoPlace addPlace = new GeoPlace();

    @Override // com.vkontakte.android.VKActivity, android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        if (ActivityUtils.requireGoogleMaps(this, true)) {
            this.places = this.nearPlaces;
            this.list = new ListView(this);
            this.list.setBackgroundColor(-1);
            this.list.setDrawSelectorOnTop(true);
            int pad = getResources().getDimensionPixelOffset(R.dimen.list_side_padding);
            this.list.setDivider(new PaddingColorDrawable(-1644826, pad / 2));
            this.list.setDividerHeight(Global.scale(1.0f));
            MapsInitializer.initialize(this);
            this.mapView = new MapView(this, new GoogleMapOptions().compassEnabled(false).zoomControlsEnabled(false)) { // from class: com.vkontakte.android.CheckInActivity.1
                @Override // android.view.ViewGroup, android.view.View
                public boolean dispatchTouchEvent(MotionEvent ev) {
                    return false;
                }

                @Override // android.view.ViewGroup, android.view.View
                public void dispatchDraw(Canvas c) {
                    c.save();
                    if (Build.VERSION.SDK_INT >= 14) {
                        c.clipRect(0.0f, 0.0f, getWidth(), getHeight() - getTranslationY());
                    }
                    super.dispatchDraw(c);
                    c.restore();
                }
            };
            AbsListView.LayoutParams mlp = new AbsListView.LayoutParams(-1, getResources().getDimensionPixelSize(R.dimen.map_height));
            this.mapView.setLayoutParams(mlp);
            this.mapView.onCreate(b);
            this.map = this.mapView.getMap();
            if (this.map == null) {
                Toast.makeText(this, R.string.error, 0).show();
                finish();
                return;
            }
            this.map.setMyLocationEnabled(true);
            this.map.getUiSettings().setMyLocationButtonEnabled(false);
            this.map.getUiSettings().setZoomControlsEnabled(false);
            this.map.setOnMyLocationChangeListener(new GoogleMap.OnMyLocationChangeListener() { // from class: com.vkontakte.android.CheckInActivity.2
                @Override // com.google.android.gms.maps.GoogleMap.OnMyLocationChangeListener
                public void onMyLocationChange(Location loc) {
                    CameraPosition cp = new CameraPosition.Builder().target(new LatLng(loc.getLatitude(), loc.getLongitude())).zoom(16.0f).build();
                    CheckInActivity.this.map.moveCamera(CameraUpdateFactory.newCameraPosition(cp));
                    CheckInActivity.this.firstLocationUpdate = false;
                    if (CheckInActivity.this.prevLocation != null) {
                        float dist = CheckInActivity.this.prevLocation.distanceTo(loc);
                        if (dist > 20.0f || (CheckInActivity.this.prevLocation.getAccuracy() > 100.0f && loc.getAccuracy() < 100.0f)) {
                            CheckInActivity.this.prevLocation = loc;
                            if (CheckInActivity.this.searchView.getText().length() == 0) {
                                CheckInActivity.this.loadData(null);
                            }
                        }
                    }
                    if (CheckInActivity.this.prevLocation == null) {
                        CheckInActivity.this.prevLocation = loc;
                        CheckInActivity.this.loadData(null);
                    }
                }
            });
            this.progress = new LoadMoreFooterView(this);
            this.list.addHeaderView(this.mapView, null, false);
            this.list.addFooterView(this.progress, null, false);
            ListView listView = this.list;
            LayerDrawable ld = new LayerDrawable(new Drawable[]{getResources().getDrawable(R.drawable.highlight)});
            listView.setSelector(ld);
            ld.setLayerInset(0, pad, 0, pad, 0);
            ListView listView2 = this.list;
            PlacesAdapter placesAdapter = new PlacesAdapter();
            this.adapter = placesAdapter;
            listView2.setAdapter((ListAdapter) placesAdapter);
            setContentView(this.list);
            this.imgLoader = new ListImageLoaderWrapper(new PlacePhotosAdapter(), this.list, (ListImageLoaderWrapper.Listener) null);
            this.currentLocation.title = getString(R.string.current_location);
            this.currentLocation.id = -1;
            this.currentLocation.address = getString(R.string.loading);
            this.addPlace.title = getString(R.string.add_place);
            this.addPlace.id = -2;
            this.places.add(this.currentLocation);
            this.list.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.vkontakte.android.CheckInActivity.3
                @Override // android.widget.AdapterView.OnItemClickListener
                public void onItemClick(AdapterView<?> arg0, View arg1, int pos, long arg3) {
                    int pos2 = pos - CheckInActivity.this.list.getHeaderViewsCount();
                    if (pos2 >= 0) {
                        GeoPlace place = (GeoPlace) CheckInActivity.this.places.get(pos2);
                        if (place.id == -1) {
                            if (CheckInActivity.this.prevLocation != null) {
                                GeoAttachment point = new GeoAttachment();
                                point.lat = CheckInActivity.this.prevLocation.getLatitude();
                                point.lon = CheckInActivity.this.prevLocation.getLongitude();
                                point.address = place.address;
                                Intent intent = new Intent();
                                intent.putExtra("point", point);
                                CheckInActivity.this.setResult(-1, intent);
                                CheckInActivity.this.finish();
                                return;
                            }
                            return;
                        }
                        if (place.id == -2) {
                            if (CheckInActivity.this.prevLocation != null) {
                                Intent intent2 = new Intent(CheckInActivity.this, (Class<?>) SelectGeoPointActivity.class);
                                intent2.putExtra("create_place", true);
                                intent2.putExtra("place_address", CheckInActivity.this.addPlace.address);
                                intent2.putExtra("place_title", CheckInActivity.this.searchView.getText() + "");
                                CheckInActivity.this.startActivityForResult(intent2, CheckInActivity.CREATE_PLACE_RESULT);
                                return;
                            }
                            return;
                        }
                        GeoAttachment att = new GeoAttachment();
                        att.lat = place.lat;
                        att.lon = place.lon;
                        att.address = place.address;
                        att.id = place.id;
                        att.title = place.title;
                        att.photo = place.photo;
                        Bundle args = new Bundle();
                        args.putBoolean("checkin", true);
                        args.putParcelable("point", att);
                        Intent intent3 = new Intent(CheckInActivity.this, (Class<?>) FragmentWrapperActivity.class);
                        intent3.putExtra("class", "GeoPlaceFragment");
                        intent3.putExtra("args", args);
                        CheckInActivity.this.startActivityForResult(intent3, CheckInActivity.CHECKIN_RESULT);
                    }
                }
            });
            this.imgLoader.setOnScrollListener(new AbsListView.OnScrollListener() { // from class: com.vkontakte.android.CheckInActivity.4
                @Override // android.widget.AbsListView.OnScrollListener
                public void onScrollStateChanged(AbsListView view, int scrollState) {
                    if (scrollState == 1 && CheckInActivity.this.getCurrentFocus() != null) {
                        InputMethodManager imm = (InputMethodManager) CheckInActivity.this.getSystemService("input_method");
                        imm.hideSoftInputFromWindow(CheckInActivity.this.getCurrentFocus().getWindowToken(), 0);
                        CheckInActivity.this.getCurrentFocus().clearFocus();
                    }
                }

                @Override // android.widget.AbsListView.OnScrollListener
                public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                    if (Build.VERSION.SDK_INT >= 14 && firstVisibleItem == 0) {
                        CheckInActivity.this.mapView.setTranslationY((-CheckInActivity.this.mapView.getTop()) / 2);
                        CheckInActivity.this.mapView.invalidate();
                    }
                }
            });
            this.searchView = new SearchViewWrapper(this, new SearchViewWrapper.SearchListener() { // from class: com.vkontakte.android.CheckInActivity.5
                @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
                public void onQueryConfirmed(String query) {
                    CheckInActivity.this.loadData(query);
                }

                @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
                public void onQuerySubmitted(String query) {
                }

                @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
                public void onQueryChanged(String query) {
                    if (query != null && query.length() > 0) {
                        CheckInActivity.this.places = CheckInActivity.this.searchResults;
                        CheckInActivity.this.searchResults.clear();
                        CheckInActivity.this.progress.setVisible(true);
                    } else {
                        CheckInActivity.this.places = CheckInActivity.this.nearPlaces;
                    }
                    CheckInActivity.this.updateList();
                }
            });
        }
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        this.searchView.onCreateOptionsMenu(menu);
        return true;
    }

    @Override // com.vkontakte.android.VKActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        if (this.mapView != null) {
            this.mapView.onPause();
        }
    }

    @Override // com.vkontakte.android.VKActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        if (this.mapView != null) {
            this.mapView.onResume();
        }
    }

    @Override // android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        if (this.currentRequest != null) {
            this.currentRequest.cancel();
            this.currentRequest = null;
        }
    }

    @Override // android.app.Activity
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        if (resCode == -1 && reqCode == CHECKIN_RESULT) {
            setResult(-1, data);
            finish();
        }
        if (resCode == -1 && reqCode == CREATE_PLACE_RESULT) {
            setResult(-1, data);
            finish();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadData(final String q) {
        int i = 1;
        if (this.currentRequest != null) {
            this.currentRequest.cancel();
        }
        if (this.prevLocation != null) {
            this.progress.setVisible(this.places.size() == 0);
            this.currentLocation.address = this.prevLocation.getLatitude() + "," + this.prevLocation.getLongitude();
            updateList();
            new Thread(new Runnable() { // from class: com.vkontakte.android.CheckInActivity.6
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        Geocoder geocoder = new Geocoder(CheckInActivity.this.getBaseContext());
                        List<Address> addrs = geocoder.getFromLocation(CheckInActivity.this.prevLocation.getLatitude(), CheckInActivity.this.prevLocation.getLongitude(), 1);
                        Address addr = addrs.get(0);
                        ArrayList<String> t = new ArrayList<>();
                        if (addr.getThoroughfare() != null) {
                            t.add(addr.getThoroughfare());
                        }
                        if (addr.getSubThoroughfare() != null) {
                            t.add(addr.getSubThoroughfare());
                        }
                        if (addr.getFeatureName() != null && !addr.getFeatureName().equals(addr.getSubThoroughfare())) {
                            t.add(addr.getFeatureName());
                        }
                        String a = TextUtils.join(", ", t);
                        if (a == null || "null".equals(a)) {
                            a = CheckInActivity.this.getString(R.string.loading);
                        }
                        CheckInActivity.this.currentLocation.address = a;
                        CheckInActivity.this.addPlace.address = a;
                        CheckInActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.CheckInActivity.6.1
                            @Override // java.lang.Runnable
                            public void run() {
                                CheckInActivity.this.updateList();
                            }
                        });
                    } catch (Exception x) {
                        Log.w("vk", x);
                    }
                }
            }).start();
            if (q != null) {
                this.progress.setVisible(true);
            }
            double latitude = this.prevLocation.getLatitude();
            double longitude = this.prevLocation.getLongitude();
            if (q != null) {
                i = 3;
            } else if (this.prevLocation.getAccuracy() > 100.0f) {
                i = 2;
            }
            this.currentRequest = new PlacesSearch(latitude, longitude, i, q).setCallback(new Callback<VKList<GeoPlace>>() { // from class: com.vkontakte.android.CheckInActivity.7
                @Override // com.vkontakte.android.api.Callback
                public void success(VKList<GeoPlace> _places) {
                    CheckInActivity.this.currentRequest = null;
                    CheckInActivity.this.places.clear();
                    if (q == null) {
                        CheckInActivity.this.places.add(CheckInActivity.this.currentLocation);
                    }
                    CheckInActivity.this.places.addAll(_places);
                    if (q != null) {
                        CheckInActivity.this.places.add(CheckInActivity.this.addPlace);
                    }
                    CheckInActivity.this.progress.setVisible(false);
                    CheckInActivity.this.updateList();
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                    CheckInActivity.this.currentRequest = null;
                }
            }).exec(this);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateList() {
        this.adapter.notifyDataSetChanged();
        this.imgLoader.updateImages();
    }

    private class PlacesAdapter extends BaseAdapter {
        private PlacesAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return CheckInActivity.this.places.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return ((GeoPlace) CheckInActivity.this.places.get(position)).id;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = convertView;
            if (view == null) {
                view = View.inflate(CheckInActivity.this, R.layout.places_item, null);
                ViewHolder holder = new ViewHolder();
                holder.title = (TextView) view.findViewById(R.id.flist_item_text);
                holder.subtitle = (TextView) view.findViewById(R.id.flist_item_subtext);
                holder.checkins = (TextView) view.findViewById(R.id.places_item_checkins);
                holder.photo = (ImageView) view.findViewById(R.id.flist_item_photo);
                view.setTag(holder);
            }
            GeoPlace place = (GeoPlace) CheckInActivity.this.places.get(position);
            ViewHolder holder2 = (ViewHolder) view.getTag();
            holder2.title.setText(place.title);
            holder2.subtitle.setText((place.distance > 0 ? place.distance + " " + CheckInActivity.this.getString(R.string.meters) + ", " : "") + place.address);
            holder2.checkins.setText((place.checkins > 0 ? Integer.valueOf(place.checkins) : "") + "");
            holder2.checkins.setVisibility(place.checkins > 0 ? 0 : 4);
            if (place.id == -1) {
                holder2.photo.setImageResource(R.drawable.ic_current_place);
            } else if (place.id == -2) {
                holder2.photo.setImageBitmap(null);
            } else if (place.photo != null && CheckInActivity.this.imgLoader.isAlreadyLoaded(place.photo)) {
                holder2.photo.setImageBitmap(CheckInActivity.this.imgLoader.get(place.photo));
            } else {
                holder2.photo.setImageResource(R.drawable.ic_place_placeholder);
            }
            return view;
        }
    }

    private class ViewHolder {
        TextView checkins;
        ImageView photo;
        TextView subtitle;
        TextView title;

        private ViewHolder() {
        }
    }

    private class PlacePhotosAdapter implements ListImageLoaderAdapter {
        private PlacePhotosAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return CheckInActivity.this.places.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return ((GeoPlace) CheckInActivity.this.places.get(item)).photo != null ? 1 : 0;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            return ((GeoPlace) CheckInActivity.this.places.get(item)).photo;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            View v;
            View vv;
            int item2 = item + CheckInActivity.this.list.getHeaderViewsCount();
            if (item2 >= CheckInActivity.this.list.getFirstVisiblePosition() && item2 <= CheckInActivity.this.list.getLastVisiblePosition() && (v = CheckInActivity.this.list.getChildAt(item2 - CheckInActivity.this.list.getFirstVisiblePosition())) != null && (vv = v.findViewById(R.id.flist_item_photo)) != null) {
                ((ImageView) vv).setImageBitmap(bitmap);
            }
        }
    }
}
