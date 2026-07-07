package com.vkontakte.android.fragments.groupadmin;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import com.google.android.gms.plus.PlusShare;
import com.vkontakte.android.GeoAttachment;
import com.vkontakte.android.Log;
import com.vkontakte.android.R;
import com.vkontakte.android.SelectGeoPointActivity;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.execute.FindCityByName;
import com.vkontakte.android.api.groups.GroupsEdit;
import com.vkontakte.android.api.groups.GroupsGetSettings;
import com.vkontakte.android.data.Posts;
import com.vkontakte.android.fragments.LoaderFragment;
import com.vkontakte.android.ui.CompoundRadioGroup;
import com.vkontakte.android.ui.DateTimeChooser;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class InfoFragment extends LoaderFragment {
    private static final int PLACE_RESULT = 102;
    private CompoundRadioGroup access;
    private TextView addEndTimeBtn;
    private EditText addrField;
    private ArrayAdapter<Category> categoryAdapter;
    private Spinner categorySelector;
    private EditText descrField;
    private Button endDate;
    private DateTimeChooser endDateChooser;
    private Button endTime;
    private View endTimeWrap;
    private int id;
    private GroupsGetSettings.Result info;
    private GeoAttachment place;
    private TextView placeBtn;
    private boolean placeChanged = false;
    private int placeCityID;
    private int placeCountryID;
    private View removeEndTimeBtn;
    private View sendBtn;
    private Button startDate;
    private DateTimeChooser startDateChooser;
    private Button startTime;
    private View subCategoryDivider;
    private ArrayAdapter<Category> subcategoryAdapter;
    private Spinner subcategorySelector;
    private EditText titleField;
    private int type;
    private EditText websiteField;

    @Override // android.app.Fragment
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        this.id = getArguments().getInt("id");
        loadData();
        setHasOptionsMenu(true);
        this.sendBtn = View.inflate(activity, R.layout.ab_done_right, null);
        ((TextView) this.sendBtn.findViewById(R.id.ab_done_text)).setText(R.string.save);
        this.sendBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.groupadmin.InfoFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                InfoFragment.this.save();
            }
        });
        if (!getArguments().getBoolean("_split")) {
            setTitle(R.string.group_info);
        }
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        if (this.loaded) {
            MenuItem item = menu.add(R.string.save);
            item.setActionView(this.sendBtn);
            item.setShowAsAction(2);
        }
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment, android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = super.onCreateView(inflater, container, savedInstanceState);
        v.setBackgroundColor(getResources().getColor(R.color.cards_bg));
        this.titleField = (EditText) v.findViewById(R.id.group_title);
        this.descrField = (EditText) v.findViewById(R.id.group_descr);
        this.addrField = (EditText) v.findViewById(R.id.group_address);
        this.websiteField = (EditText) v.findViewById(R.id.group_website);
        this.access = (CompoundRadioGroup) v.findViewById(R.id.group_access_radiogroup);
        this.categorySelector = (Spinner) v.findViewById(R.id.group_category);
        this.subcategorySelector = (Spinner) v.findViewById(R.id.group_subcategory);
        this.addEndTimeBtn = (TextView) v.findViewById(R.id.group_add_end_time);
        this.placeBtn = (TextView) v.findViewById(R.id.group_place);
        this.startTime = (Button) v.findViewById(R.id.btn_start_time);
        this.startDate = (Button) v.findViewById(R.id.btn_start_date);
        this.endTime = (Button) v.findViewById(R.id.btn_end_time);
        this.endDate = (Button) v.findViewById(R.id.btn_end_date);
        this.endTimeWrap = v.findViewById(R.id.group_end_time_wrap);
        this.removeEndTimeBtn = v.findViewById(R.id.group_remove_end_time);
        this.subCategoryDivider = v.findViewById(R.id.group_categoty_divider);
        this.startDateChooser = new DateTimeChooser(this.startDate, this.startTime, getActivity());
        this.endDateChooser = new DateTimeChooser(this.endDate, this.endTime, getActivity());
        this.type = getArguments().getInt("type");
        if (this.type == 2) {
            v.findViewById(R.id.group_access_block).setVisibility(8);
        } else if (this.type == 1) {
            v.findViewById(R.id.access_private).setVisibility(8);
            ((TextView) v.findViewById(R.id.group_access_title)).setText(R.string.group_access_event);
            ((TextView) v.findViewById(R.id.access_open).findViewById(R.id.description)).setText(R.string.group_open_descr_event);
            ((TextView) v.findViewById(R.id.access_closed).findViewById(R.id.description)).setText(R.string.group_closed_descr_event);
        }
        if (this.type != 2) {
            this.subcategorySelector.setVisibility(8);
            v.findViewById(R.id.group_categoty_divider).setVisibility(8);
        }
        if (this.type != 1) {
            v.findViewById(R.id.group_time_block).setVisibility(8);
        }
        ((TextView) v.findViewById(R.id.group_place_title)).setText(this.type == 1 ? R.string.group_event_location : R.string.group_place);
        this.addEndTimeBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.groupadmin.InfoFragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v2) {
                int i;
                InfoFragment.this.addEndTimeBtn.setVisibility(8);
                InfoFragment.this.endTimeWrap.setVisibility(0);
                int start = (int) (InfoFragment.this.startDateChooser.getDate().getTimeInMillis() / 1000);
                DateTimeChooser dateTimeChooser = InfoFragment.this.endDateChooser;
                if (InfoFragment.this.info.endTime > start) {
                    i = InfoFragment.this.info.endTime;
                } else {
                    i = start + 7200;
                }
                dateTimeChooser.setDate(i);
            }
        });
        this.removeEndTimeBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.groupadmin.InfoFragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v2) {
                InfoFragment.this.addEndTimeBtn.setVisibility(0);
                InfoFragment.this.endTimeWrap.setVisibility(8);
                InfoFragment.this.endDateChooser.setDate(0);
            }
        });
        this.categorySelector.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.vkontakte.android.fragments.groupadmin.InfoFragment.4
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                InfoFragment.this.updateSubCategoryList();
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        this.placeBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.groupadmin.InfoFragment.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v2) {
                Intent intent = new Intent(InfoFragment.this.getActivity(), (Class<?>) SelectGeoPointActivity.class);
                if (InfoFragment.this.place == null) {
                    if (InfoFragment.this.info != null && InfoFragment.this.info.place != null) {
                        intent.putExtra("prevLat", InfoFragment.this.info.place.lat);
                        intent.putExtra("prevLon", InfoFragment.this.info.place.lon);
                    }
                } else {
                    intent.putExtra("prevLat", InfoFragment.this.place.lat);
                    intent.putExtra("prevLon", InfoFragment.this.place.lon);
                }
                InfoFragment.this.startActivityForResult(intent, 102);
            }
        });
        return v;
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment
    protected View createContentView() {
        return View.inflate(getActivity(), R.layout.group_admin_info, null);
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment
    protected void doLoadData() {
        this.currentRequest = new GroupsGetSettings(this.id).setCallback(new SimpleCallback<GroupsGetSettings.Result>(this) { // from class: com.vkontakte.android.fragments.groupadmin.InfoFragment.6
            @Override // com.vkontakte.android.api.Callback
            public void success(GroupsGetSettings.Result result) {
                InfoFragment.this.info = result;
                InfoFragment.this.updateInfo();
                InfoFragment.this.dataLoaded();
                if (InfoFragment.this.getActivity() != null) {
                    InfoFragment.this.getActivity().invalidateOptionsMenu();
                }
            }
        }).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateInfo() {
        this.titleField.setText(this.info.title);
        this.descrField.setText(this.info.description);
        this.addrField.setText(this.info.address);
        this.websiteField.setText(this.info.website);
        if (this.type == 1 || this.type == 0) {
            switch (this.info.access) {
                case 0:
                    this.access.setCheckedId(R.id.access_open);
                    break;
                case 1:
                    this.access.setCheckedId(R.id.access_closed);
                    break;
                case 2:
                    this.access.setCheckedId(R.id.access_private);
                    break;
            }
        }
        this.categoryAdapter = new ArrayAdapter<>(getActivity(), R.layout.card_spinner_item);
        this.categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.categoryAdapter.addAll(this.info.categories);
        this.categorySelector.setAdapter((SpinnerAdapter) this.categoryAdapter);
        this.subcategoryAdapter = new ArrayAdapter<>(getActivity(), R.layout.card_spinner_item);
        this.subcategoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.subcategorySelector.setAdapter((SpinnerAdapter) this.subcategoryAdapter);
        for (int i = 0; i < this.categoryAdapter.getCount(); i++) {
            if (this.categoryAdapter.getItem(i).id == this.info.subject) {
                this.categorySelector.setSelection(i);
                break;
            }
        }
        updateSubCategoryList();
        if (this.type == 1) {
            this.startDateChooser.setDate(this.info.startTime);
            this.endDateChooser.setDate(this.info.endTime);
            if (this.info.endTime > this.info.startTime) {
                this.addEndTimeBtn.setVisibility(8);
                this.endTimeWrap.setVisibility(0);
            } else {
                this.addEndTimeBtn.setVisibility(0);
                this.endTimeWrap.setVisibility(8);
            }
        }
        if (this.info.place != null) {
            this.placeBtn.setCompoundDrawablesWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_attach_menu_location), (Drawable) null, (Drawable) null, (Drawable) null);
            this.placeBtn.setText(this.info.place.toString());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSubCategoryList() {
        Category selItem = (Category) this.categorySelector.getSelectedItem();
        if (selItem.subcategories != null) {
            this.subcategorySelector.setVisibility(0);
            this.subCategoryDivider.setVisibility(0);
            this.subcategoryAdapter.clear();
            this.subcategoryAdapter.addAll(selItem.subcategories);
            boolean found = false;
            int i = 0;
            while (true) {
                if (i >= this.subcategoryAdapter.getCount()) {
                    break;
                }
                if (this.subcategoryAdapter.getItem(i).id != this.info.subcategory) {
                    i++;
                } else {
                    this.subcategorySelector.setSelection(i);
                    found = true;
                    break;
                }
            }
            if (!found) {
                this.subcategorySelector.setSelection(0);
                return;
            }
            return;
        }
        this.subcategorySelector.setVisibility(8);
        this.subCategoryDivider.setVisibility(8);
        this.subcategoryAdapter.clear();
    }

    @Override // android.app.Fragment
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == 102 && resultCode == -1) {
            updateAddress((GeoAttachment) data.getParcelableExtra("point"), data.getStringExtra("country"));
        }
    }

    private void updateAddress(final GeoAttachment att, final String country) {
        this.place = att;
        final ProgressDialog progress = new ProgressDialog(getActivity());
        progress.setCancelable(false);
        progress.setMessage(getString(R.string.geo_loading_address));
        progress.show();
        new Thread(new Runnable() { // from class: com.vkontakte.android.fragments.groupadmin.InfoFragment.7
            @Override // java.lang.Runnable
            public void run() {
                String city;
                FindCityByName.Result res;
                try {
                    Geocoder geocoder = new Geocoder(InfoFragment.this.getActivity(), (country.equals("RU") || country.equals("UA") || country.equals("BY")) ? new Locale("ru", "RU") : Locale.US);
                    List<Address> addresses = geocoder.getFromLocation(att.lat, att.lon, 1);
                    if (addresses.size() > 0 && (city = addresses.get(0).getLocality()) != null && (res = (FindCityByName.Result) new FindCityByName(country, city).execSyncWithResult()) != null) {
                        InfoFragment.this.placeCityID = res.cityID;
                        InfoFragment.this.placeCountryID = res.countryID;
                    }
                } catch (Exception x) {
                    Log.w("vk", x);
                }
                if (InfoFragment.this.getActivity() != null) {
                    InfoFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.groupadmin.InfoFragment.7.1
                        @Override // java.lang.Runnable
                        public void run() {
                            InfoFragment.this.placeChanged = true;
                            progress.dismiss();
                            InfoFragment.this.placeBtn.setCompoundDrawablesWithIntrinsicBounds(InfoFragment.this.getResources().getDrawable(R.drawable.ic_attach_menu_location), (Drawable) null, (Drawable) null, (Drawable) null);
                            InfoFragment.this.placeBtn.setText((att.address == null || att.address.length() <= 0) ? att.lat + "," + att.lon : att.address);
                        }
                    });
                }
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void save() {
        Bundle fields = new Bundle();
        String newTitle = this.titleField.getText().toString();
        String newDescription = this.descrField.getText().toString();
        String newAddress = this.addrField.getText().toString();
        String newWebsite = this.websiteField.getText().toString();
        int newAccess = 0;
        switch (this.access.getCheckedId()) {
            case R.id.access_open /* 2131231028 */:
                newAccess = 0;
                break;
            case R.id.access_closed /* 2131231029 */:
                newAccess = 1;
                break;
            case R.id.access_private /* 2131231030 */:
                newAccess = 2;
                break;
        }
        int newCategory = ((Category) this.categorySelector.getSelectedItem()).id;
        int newSubCategory = this.subcategoryAdapter.getCount() > 0 ? ((Category) this.subcategorySelector.getSelectedItem()).id : 0;
        int newStartTime = (int) (this.startDateChooser.getDate().getTimeInMillis() / 1000);
        int newEndTime = (int) (this.startDateChooser.getDate().getTimeInMillis() / 1000);
        if (this.addEndTimeBtn.getVisibility() != 8) {
            newEndTime = 0;
        }
        if (!newTitle.equals(this.info.title)) {
            fields.putString("title", newTitle);
        }
        if (!newDescription.equals(this.info.description)) {
            fields.putString(PlusShare.KEY_CONTENT_DEEP_LINK_METADATA_DESCRIPTION, newDescription);
        }
        if (!newAddress.equals(this.info.address)) {
            fields.putString("address", newAddress);
        }
        if (!newWebsite.equals(this.info.website)) {
            fields.putString("website", newWebsite);
        }
        if (newAccess != this.info.access) {
            fields.putInt("access", newAccess);
        }
        if (newCategory != this.info.subject) {
            fields.putInt(this.type == 2 ? "public_category" : "subject", newCategory);
        }
        if (newSubCategory != this.info.subcategory) {
            fields.putInt("public_subcategory", newSubCategory);
        }
        if (newStartTime != this.info.startTime) {
            fields.putInt("event_start_date", newStartTime);
        }
        if (newEndTime != this.info.endTime) {
            fields.putInt("event_finish_date", newEndTime);
        }
        if (this.placeChanged) {
            fields.putInt("edit_place", 1);
            fields.putDouble("place_lat", this.place.lat);
            fields.putDouble("place_lon", this.place.lon);
            fields.putString("place_address", this.place.address);
            fields.putInt("place_country_id", this.placeCountryID);
            fields.putInt("place_city_id", this.placeCityID);
        }
        new GroupsEdit(this.id, fields).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.groupadmin.InfoFragment.8
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                Intent intent = new Intent(Posts.ACTION_RELOAD_PROFILE);
                intent.putExtra("id", -InfoFragment.this.id);
                InfoFragment.this.getActivity().sendBroadcast(intent);
                InfoFragment.this.getActivity().finish();
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    public static class Category {
        public int id;
        public List<Category> subcategories;
        public String title;

        public String toString() {
            return this.title;
        }
    }
}
