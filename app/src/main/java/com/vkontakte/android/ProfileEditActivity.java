package com.vkontakte.android;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import android.widget.Toast;
import com.fourmob.datetimepicker.date.CalendarDatePickerDialog;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.api.APIController;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.account.AccountGetProfileInfo;
import com.vkontakte.android.api.account.AccountSaveProfileInfo;
import com.vkontakte.android.data.Posts;
import com.vkontakte.android.data.database.City;
import com.vkontakte.android.data.database.Country;
import com.vkontakte.android.fragments.CitySelectFragment;
import com.vkontakte.android.ui.ErrorView;
import com.vkontakte.android.ui.Fonts;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class ProfileEditActivity extends VKFragmentActivity {
    private static final int RELATION_PARTNER_RESULT = 101;
    private Spinner bdateVisSpinner;
    private int bday;
    private int bmonth;
    private int byear;
    private int cityID;
    private TextView citySelector;
    private FrameLayout content;
    private ArrayAdapter<Country> countryAdapter;
    private Spinner countrySpinner;
    private Bundle currentInfo;
    private APIRequest currentReq;
    private ErrorView error;
    private View form;
    private int gender;
    private boolean ignoreCountryChange = false;
    private ProgressBar progress;
    private ArrayAdapter<CharSequence> relationAdapter;
    private UserProfile relationPartner;
    private Spinner relationSpinner;
    private View sendBtn;
    private static final List<Integer> RELATIONS_WITH_PARTNER = Arrays.asList(2, 3, 4, 5, 7);
    private static final List<Integer> RELATIONS_SAME_GENDER = Arrays.asList(2, 5, 7);

    @Override // com.vkontakte.android.VKFragmentActivity, android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        this.content = new FrameLayout(this);
        this.content.setBackgroundColor(getResources().getColor(R.color.cards_bg));
        this.progress = new ProgressBar(this);
        this.content.addView(this.progress, new FrameLayout.LayoutParams(Global.scale(40.0f), Global.scale(40.0f), 17));
        this.error = (ErrorView) View.inflate(this, R.layout.error, null);
        this.content.addView(this.error);
        this.form = View.inflate(this, R.layout.profile_edit, null);
        this.content.addView(this.form);
        this.error.setVisibility(8);
        this.form.setVisibility(8);
        setContentView(this.content);
        ((TextView) findViewById(R.id.info_message)).setTypeface(Fonts.getRobotoCondensed(2));
        ((TextView) findViewById(R.id.info_new_name)).setTypeface(Fonts.getRobotoCondensed(3));
        this.bdateVisSpinner = (Spinner) findViewById(R.id.edit_bdate_visibility);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this, R.array.edit_bdate_visibility, R.layout.card_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.bdateVisSpinner.setAdapter((SpinnerAdapter) adapter);
        this.relationSpinner = (Spinner) findViewById(R.id.edit_relation);
        this.countrySpinner = (Spinner) findViewById(R.id.edit_country);
        this.countryAdapter = new ArrayAdapter<Country>(this, R.layout.card_spinner_item) { // from class: com.vkontakte.android.ProfileEditActivity.1
            @Override // android.widget.ArrayAdapter, android.widget.BaseAdapter, android.widget.SpinnerAdapter
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View v = super.getDropDownView(position, convertView, parent);
                if (v instanceof TextView) {
                    ((TextView) v).setTypeface(getItem(position).important ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                }
                return v;
            }
        };
        this.countryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        List<Country> cc = Country.getCountries(true, true, null);
        for (Country c : cc) {
            this.countryAdapter.add(c);
        }
        this.countrySpinner.setAdapter((SpinnerAdapter) this.countryAdapter);
        this.countrySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.vkontakte.android.ProfileEditActivity.2
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> arg0, View arg1, int pos, long arg3) {
                if (ProfileEditActivity.this.ignoreCountryChange) {
                    ProfileEditActivity.this.ignoreCountryChange = false;
                    return;
                }
                ProfileEditActivity.this.cityID = 0;
                Country c2 = (Country) ProfileEditActivity.this.countryAdapter.getItem(pos);
                ProfileEditActivity.this.citySelector.setText("");
                ProfileEditActivity.this.citySelector.setEnabled(c2.id > 0);
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> arg0) {
            }
        });
        this.citySelector = (TextView) findViewById(R.id.edit_city);
        this.citySelector.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.ProfileEditActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ProfileEditActivity.this.selectCity();
            }
        });
        findViewById(R.id.edit_bdate_chooser).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.ProfileEditActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ProfileEditActivity.this.selectBirthDate();
            }
        });
        findViewById(R.id.signup_gender_male).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.ProfileEditActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ProfileEditActivity.this.findViewById(R.id.signup_gender_male).setSelected(true);
                ProfileEditActivity.this.findViewById(R.id.signup_gender_female).setSelected(false);
                ProfileEditActivity.this.gender = 2;
                ProfileEditActivity.this.updateRelationOptions();
            }
        });
        findViewById(R.id.signup_gender_female).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.ProfileEditActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ProfileEditActivity.this.findViewById(R.id.signup_gender_male).setSelected(false);
                ProfileEditActivity.this.findViewById(R.id.signup_gender_female).setSelected(true);
                ProfileEditActivity.this.gender = 1;
                ProfileEditActivity.this.updateRelationOptions();
            }
        });
        this.error.setOnRetryListener(new View.OnClickListener() { // from class: com.vkontakte.android.ProfileEditActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ProfileEditActivity.this.error.setVisibility(8);
                ProfileEditActivity.this.progress.setVisibility(0);
                ProfileEditActivity.this.loadData();
            }
        });
        this.relationSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.vkontakte.android.ProfileEditActivity.8
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> arg0, View arg1, int pos, long arg3) {
                boolean show = ProfileEditActivity.RELATIONS_WITH_PARTNER.contains(Integer.valueOf(pos));
                ProfileEditActivity.this.findViewById(R.id.edit_relation_divider).setVisibility(show ? 0 : 8);
                ProfileEditActivity.this.findViewById(R.id.edit_relation_partner).setVisibility(show ? 0 : 8);
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> arg0) {
            }
        });
        findViewById(R.id.edit_relation_partner_remove).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.ProfileEditActivity.9
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ProfileEditActivity.this.setRelationPartner(null);
            }
        });
        findViewById(R.id.edit_relation_partner).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.ProfileEditActivity.10
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Bundle args = new Bundle();
                args.putBoolean("select", true);
                args.putBoolean("relation", true);
                args.putBoolean("no_online", true);
                args.putInt("my_gender", ProfileEditActivity.this.gender);
                args.putBoolean("show_same_gender", ProfileEditActivity.RELATIONS_SAME_GENDER.contains(Integer.valueOf(ProfileEditActivity.this.relationSpinner.getSelectedItemPosition())));
                Intent intent = new Intent(ProfileEditActivity.this, (Class<?>) FragmentWrapperActivity.class);
                intent.putExtra("class", "FriendsFragment");
                intent.putExtra("args", args);
                ProfileEditActivity.this.startActivityForResult(intent, 101);
            }
        });
        findViewById(R.id.info_cancel_btn).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.ProfileEditActivity.11
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ProfileEditActivity.this.cancelNameRequest();
            }
        });
        this.sendBtn = View.inflate(this, R.layout.ab_done_right, null);
        ((TextView) this.sendBtn.findViewById(R.id.ab_done_text)).setText(R.string.save);
        this.sendBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.ProfileEditActivity.12
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ProfileEditActivity.this.save();
            }
        });
        loadData();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void selectCity() {
        CitySelectFragment fragment = new CitySelectFragment();
        Bundle args = new Bundle();
        args.putString("hint", getString(R.string.edit_choose_city));
        args.putInt("country", ((Country) this.countrySpinner.getSelectedItem()).id);
        args.putBoolean("show_none", this.cityID > 0);
        fragment.setArguments(args);
        fragment.setCallback(new CitySelectFragment.CityCallback() { // from class: com.vkontakte.android.ProfileEditActivity.13
            @Override // com.vkontakte.android.fragments.DatabaseSearchFragment.Callback
            public void onItemSelected(City item) {
                ProfileEditActivity.this.cityID = item.id;
                if (ProfileEditActivity.this.cityID > 0) {
                    ProfileEditActivity.this.citySelector.setText(item.title);
                } else {
                    ProfileEditActivity.this.citySelector.setText("");
                }
            }
        });
        fragment.show(getFragmentManager(), "city");
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuItem item = menu.add(R.string.save);
        item.setActionView(this.sendBtn);
        item.setShowAsAction(2);
        return true;
    }

    @Override // android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        if (this.currentReq != null) {
            this.currentReq.cancel();
            this.currentReq = null;
        }
    }

    @Override // android.app.Activity
    public void onActivityResult(int reqCode, int resCode, Intent intent) {
        if (reqCode == 101 && resCode == -1) {
            UserProfile p = (UserProfile) intent.getParcelableExtra("user");
            setRelationPartner(p);
            this.sendBtn.postDelayed(new Runnable() { // from class: com.vkontakte.android.ProfileEditActivity.14
                @Override // java.lang.Runnable
                public void run() {
                    ProfileEditActivity.this.sendBtn.requestFocus();
                    InputMethodManager imm = (InputMethodManager) ProfileEditActivity.this.getSystemService("input_method");
                    imm.hideSoftInputFromWindow(ProfileEditActivity.this.getWindow().getDecorView().getWindowToken(), 0);
                }
            }, 100L);
        }
    }

    @Override // com.vkontakte.android.VKFragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        this.sendBtn.requestFocus();
        this.sendBtn.post(new Runnable() { // from class: com.vkontakte.android.ProfileEditActivity.15
            @Override // java.lang.Runnable
            public void run() {
                InputMethodManager imm = (InputMethodManager) ProfileEditActivity.this.getSystemService("input_method");
                imm.hideSoftInputFromWindow(ProfileEditActivity.this.getWindow().getDecorView().getWindowToken(), 0);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateRelationOptions() {
        int selected = this.relationSpinner.getSelectedItemPosition();
        this.relationAdapter = ArrayAdapter.createFromResource(this, this.gender == 1 ? R.array.edit_relation_f : R.array.edit_relation_m, R.layout.card_spinner_item);
        this.relationAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.relationSpinner.setAdapter((SpinnerAdapter) this.relationAdapter);
        this.relationSpinner.setSelection(selected);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadData() {
        this.currentReq = new AccountGetProfileInfo().setCallback(new Callback<Bundle>() { // from class: com.vkontakte.android.ProfileEditActivity.16
            @Override // com.vkontakte.android.api.Callback
            public void success(Bundle info) {
                ProfileEditActivity.this.currentReq = null;
                ProfileEditActivity.this.currentInfo = info;
                ((TextView) ProfileEditActivity.this.findViewById(R.id.edit_first_name)).setText(info.getString("first_name"));
                ((TextView) ProfileEditActivity.this.findViewById(R.id.edit_last_name)).setText(info.getString("last_name"));
                ProfileEditActivity.this.gender = info.getInt("gender");
                ProfileEditActivity.this.findViewById(R.id.signup_gender_male).setSelected(ProfileEditActivity.this.gender == 2);
                ProfileEditActivity.this.findViewById(R.id.signup_gender_female).setSelected(ProfileEditActivity.this.gender == 1);
                ProfileEditActivity.this.updateRelationOptions();
                ProfileEditActivity.this.bday = info.getInt("bday");
                ProfileEditActivity.this.bmonth = info.getInt("bmonth");
                ProfileEditActivity.this.byear = info.getInt("byear");
                if (ProfileEditActivity.this.bday > 0 && ProfileEditActivity.this.bday < 32 && ProfileEditActivity.this.bmonth > 0 && ProfileEditActivity.this.bmonth < 13) {
                    String date = ProfileEditActivity.this.bday + " " + ProfileEditActivity.this.getResources().getStringArray(R.array.months_full)[ProfileEditActivity.this.bmonth - 1];
                    if (ProfileEditActivity.this.byear > 0) {
                        date = date + " " + ProfileEditActivity.this.byear;
                    }
                    ((TextView) ProfileEditActivity.this.findViewById(R.id.edit_bdate_chooser)).setText(date);
                } else {
                    ((TextView) ProfileEditActivity.this.findViewById(R.id.edit_bdate_chooser)).setText(R.string.not_specified);
                }
                switch (info.getInt("bdate_vis")) {
                    case 0:
                        ProfileEditActivity.this.bdateVisSpinner.setSelection(2);
                        break;
                    case 1:
                        ProfileEditActivity.this.bdateVisSpinner.setSelection(0);
                        break;
                    case 2:
                        ProfileEditActivity.this.bdateVisSpinner.setSelection(1);
                        break;
                }
                ProfileEditActivity.this.relationSpinner.setSelection(Math.min(info.getInt("relation"), ProfileEditActivity.this.relationAdapter.getCount() - 1));
                if (!info.containsKey("relation_partner")) {
                    boolean show = ProfileEditActivity.RELATIONS_WITH_PARTNER.contains(Integer.valueOf(info.getInt("relation")));
                    ProfileEditActivity.this.findViewById(R.id.edit_relation_divider).setVisibility(show ? 0 : 8);
                    ProfileEditActivity.this.findViewById(R.id.edit_relation_partner).setVisibility(show ? 0 : 8);
                    ProfileEditActivity.this.setRelationPartner(null);
                } else {
                    UserProfile u = (UserProfile) info.getParcelable("relation_partner");
                    ProfileEditActivity.this.setRelationPartner(u);
                }
                ProfileEditActivity.this.ignoreCountryChange = true;
                int countryID = info.getInt("country_id");
                boolean found = false;
                for (int i = 0; i < ProfileEditActivity.this.countryAdapter.getCount(); i++) {
                    Country country = (Country) ProfileEditActivity.this.countryAdapter.getItem(i);

                    if (country.id == countryID) {
                        found = true;
                        ProfileEditActivity.this.countrySpinner.setSelection(i);
                        break;
                    }
                }
                if (!found) {
                    Country c = new Country();
                    c.id = countryID;
                    c.name = info.getString("country_name");
                    ProfileEditActivity.this.countryAdapter.add(c);
                    ProfileEditActivity.this.countrySpinner.setSelection(ProfileEditActivity.this.countryAdapter.getCount() - 1);
                }
                ProfileEditActivity.this.citySelector.setEnabled(countryID > 0);
                if (info.getInt("city_id") > 0) {
                    ProfileEditActivity.this.citySelector.setText(info.getString("city_name"));
                    ProfileEditActivity.this.cityID = info.getInt("city_id");
                }
                if (info.containsKey("name_req_status")) {
                    int status = info.getInt("name_req_status");
                    if (status == 1) {
                        ((TextView) ProfileEditActivity.this.findViewById(R.id.info_new_name)).setText(info.getString("name_req_name"));
                        ((TextView) ProfileEditActivity.this.findViewById(R.id.info_message)).setText(R.string.edit_name_req_processing);
                        ProfileEditActivity.this.findViewById(R.id.info_cancel_btn).setVisibility(status == 1 ? 0 : 8);
                    } else {
                        ((TextView) ProfileEditActivity.this.findViewById(R.id.info_message)).setText(Html.fromHtml(ProfileEditActivity.this.getString(R.string.edit_name_declined)));
                        ProfileEditActivity.this.findViewById(R.id.info_cancel_btn).setVisibility(8);
                        ProfileEditActivity.this.findViewById(R.id.info_new_name).setVisibility(8);
                    }
                } else {
                    ProfileEditActivity.this.findViewById(R.id.edit_info_box).setVisibility(8);
                }
                ViewUtils.setVisibilityAnimated(ProfileEditActivity.this.form, 0);
                ViewUtils.setVisibilityAnimated(ProfileEditActivity.this.progress, 8);
                ProfileEditActivity.this.invalidateOptionsMenu();
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse err) {
                ProfileEditActivity.this.currentReq = null;
                ProfileEditActivity.this.error.setErrorInfo(err);
                ViewUtils.setVisibilityAnimated(ProfileEditActivity.this.error, 0);
                ViewUtils.setVisibilityAnimated(ProfileEditActivity.this.progress, 8);
            }
        }).exec(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cancelNameRequest() {
        new AccountSaveProfileInfo(this.currentInfo.getInt("name_req_id")).setCallback(new SimpleCallback<AccountSaveProfileInfo.Result>(this) { // from class: com.vkontakte.android.ProfileEditActivity.17
            @Override // com.vkontakte.android.api.Callback
            public void success(AccountSaveProfileInfo.Result res) {
                Toast.makeText(ProfileEditActivity.this, R.string.name_request_canceled, 1).show();
                ProfileEditActivity.this.findViewById(R.id.edit_info_box).setVisibility(8);
            }
        }).wrapProgress(this).exec(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setRelationPartner(UserProfile p) {
        this.relationPartner = p;
        if (p != null) {
            ((TextView) findViewById(R.id.edit_relation_partner_name)).setText(p.fullName);
            findViewById(R.id.edit_relation_partner_remove).setVisibility(0);
            ((ImageView) findViewById(R.id.edit_relation_partner_photo)).setImageResource(R.drawable.user_placeholder);
            APIController.runInBg(new Runnable() { // from class: com.vkontakte.android.ProfileEditActivity.18
                @Override // java.lang.Runnable
                public void run() {
                    final Bitmap bmp = ImageCache.get(ProfileEditActivity.this.relationPartner.photo);
                    ProfileEditActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.ProfileEditActivity.18.1
                        @Override // java.lang.Runnable
                        public void run() {
                            ((ImageView) ProfileEditActivity.this.findViewById(R.id.edit_relation_partner_photo)).setImageBitmap(bmp);
                        }
                    });
                }
            });
            return;
        }
        ((TextView) findViewById(R.id.edit_relation_partner_name)).setText(R.string.edit_relation_partner);
        ((ImageView) findViewById(R.id.edit_relation_partner_photo)).setImageResource(R.drawable.user_placeholder);
        findViewById(R.id.edit_relation_partner_remove).setVisibility(8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void selectBirthDate() {
        if (Build.VERSION.SDK_INT < 14) {
            DatePickerDialog dpd = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() { // from class: com.vkontakte.android.ProfileEditActivity.19
                @Override // android.app.DatePickerDialog.OnDateSetListener
                public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                    ProfileEditActivity.this.byear = year;
                    ProfileEditActivity.this.bmonth = monthOfYear + 1;
                    ProfileEditActivity.this.bday = dayOfMonth;
                    String date = ProfileEditActivity.this.bday + " " + ProfileEditActivity.this.getResources().getStringArray(R.array.months_full)[ProfileEditActivity.this.bmonth - 1];
                    if (ProfileEditActivity.this.byear > 0) {
                        date = date + " " + ProfileEditActivity.this.byear;
                    }
                    ((TextView) ProfileEditActivity.this.findViewById(R.id.edit_bdate_chooser)).setText(date);
                }
            }, this.byear > 1900 ? this.byear : Calendar.getInstance().get(1) - 14, this.bmonth > 0 ? this.bmonth - 1 : 1, this.bday > 0 ? this.bday : 1);
            dpd.show();
        } else {
            CalendarDatePickerDialog dlg = CalendarDatePickerDialog.newInstance(new CalendarDatePickerDialog.OnDateSetListener() { // from class: com.vkontakte.android.ProfileEditActivity.20
                @Override // com.fourmob.datetimepicker.date.CalendarDatePickerDialog.OnDateSetListener
                public void onDateSet(CalendarDatePickerDialog view, int year, int monthOfYear, int dayOfMonth) {
                    ProfileEditActivity.this.byear = year;
                    ProfileEditActivity.this.bmonth = monthOfYear + 1;
                    ProfileEditActivity.this.bday = dayOfMonth;
                    String date = ProfileEditActivity.this.bday + " " + ProfileEditActivity.this.getResources().getStringArray(R.array.months_full)[ProfileEditActivity.this.bmonth - 1];
                    if (ProfileEditActivity.this.byear > 0) {
                        date = date + " " + ProfileEditActivity.this.byear;
                    }
                    ((TextView) ProfileEditActivity.this.findViewById(R.id.edit_bdate_chooser)).setText(date);
                }
            }, this.byear > 1900 ? this.byear : Calendar.getInstance().get(1) - 14, this.bmonth > 0 ? this.bmonth - 1 : 1, this.bday > 0 ? this.bday : 1);
            dlg.setYearRange(1905, Calendar.getInstance().get(1) - 14);
            dlg.setDoneButtonText(getString(R.string.done));
            dlg.show(getFragmentManager(), "_datepicker_");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void save() {
        final Bundle newInfo = new Bundle();
        String firstName = ((TextView) findViewById(R.id.edit_first_name)).getText().toString();
        String lastName = ((TextView) findViewById(R.id.edit_last_name)).getText().toString();
        if (firstName.length() < 2 || lastName.length() < 2) {
            Toast.makeText(this, R.string.signup_invalid_name, 0).show();
            return;
        }
        if (!firstName.equals(this.currentInfo.getString("first_name")) || !lastName.equals(this.currentInfo.getString("last_name"))) {
            newInfo.putString("first_name", firstName);
            newInfo.putString("last_name", lastName);
        }
        if (this.gender != this.currentInfo.getInt("gender")) {
            newInfo.putInt("gender", this.gender);
        }
        int relation = this.relationSpinner.getSelectedItemPosition();
        if (relation != this.currentInfo.getInt("relation")) {
            newInfo.putInt("relation", relation);
        }
        UserProfile relPartner = (UserProfile) this.currentInfo.getParcelable("relation_partner");
        int newRelPartnerId = relPartner != null ? relPartner.uid : 0;
        int relPartnerId = this.relationPartner != null ? this.relationPartner.uid : 0;
        if (relPartnerId != newRelPartnerId) {
            newInfo.putParcelable("relation_partner", this.relationPartner);
        }
        if (this.bday != this.currentInfo.getInt("bday") || this.bmonth != this.currentInfo.getInt("bmonth") || this.byear != this.currentInfo.getInt("byear")) {
            newInfo.putInt("bday", this.bday);
            newInfo.putInt("bmonth", this.bmonth);
            newInfo.putInt("byear", this.byear);
        }
        int bdateVis = -1;
        switch (this.bdateVisSpinner.getSelectedItemPosition()) {
            case 0:
                bdateVis = 1;
                break;
            case 1:
                bdateVis = 2;
                break;
            case 2:
                bdateVis = 0;
                break;
        }
        if (bdateVis != this.currentInfo.getInt("bdate_vis")) {
            newInfo.putInt("bdate_vis", bdateVis);
        }
        int country = ((Country) this.countrySpinner.getSelectedItem()).id;
        if (country != this.currentInfo.getInt("country_id")) {
            newInfo.putInt("country_id", country);
        }
        if (this.cityID != this.currentInfo.getInt("city_id")) {
            newInfo.putInt("city_id", this.cityID);
        }
        if (newInfo.size() == 0) {
            Log.d("vk", "Nothing to save.");
            finish();
        } else {
            new AccountSaveProfileInfo(newInfo).setCallback(new SimpleCallback<AccountSaveProfileInfo.Result>(this) { // from class: com.vkontakte.android.ProfileEditActivity.21
                @Override // com.vkontakte.android.api.Callback
                public void success(AccountSaveProfileInfo.Result res) {
                    if (res.nameStatus == 0) {
                        if (newInfo.containsKey("first_name") || newInfo.containsKey("last_name")) {
                            Intent intent = new Intent(Posts.ACTION_USER_NAME_CHANGED);
                            intent.putExtra("name", res.newFirst + " " + res.newLast);
                            ProfileEditActivity.this.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
                        }
                        ProfileEditActivity.this.setResult(-1);
                        ProfileEditActivity.this.finish();
                        return;
                    }
                    if (res.nameStatus == 1) {
                        ProfileEditActivity.this.showNameInfoDialog(ProfileEditActivity.this.getString(R.string.edit_name_processing), true);
                    }
                    if (res.nameStatus == 2) {
                        ProfileEditActivity.this.showNameInfoDialog(ProfileEditActivity.this.getString(R.string.edit_name_declined), false);
                    }
                    if (res.nameStatus == 3) {
                        ProfileEditActivity.this.showNameInfoDialog(ProfileEditActivity.this.getString(R.string.edit_name_was_accepted, new Object[]{TimeUtils.langDate(res.nameRetryIn)}), false);
                    }
                    if (res.nameStatus == 4) {
                        ProfileEditActivity.this.showNameInfoDialog(ProfileEditActivity.this.getString(R.string.edit_name_was_declined, new Object[]{TimeUtils.langDate(res.nameRetryIn)}), false);
                    }
                }

                @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                    if (error.code == 100) {
                        new VKAlertDialog.Builder(ProfileEditActivity.this).setMessage(ProfileEditActivity.this.getString(R.string.signup_invalid_name)).setTitle(R.string.error).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
                    } else {
                        super.fail(error);
                    }
                }
            }).wrapProgress(this).exec(this);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showNameInfoDialog(String text, final boolean finish) {
        AlertDialog dlg = new VKAlertDialog.Builder(this).setTitle(R.string.edit_name_dialog_title).setMessage(Html.fromHtml(text)).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
        dlg.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.vkontakte.android.ProfileEditActivity.22
            @Override // android.content.DialogInterface.OnDismissListener
            public void onDismiss(DialogInterface dialog) {
                if (finish) {
                    ProfileEditActivity.this.setResult(-1);
                    ProfileEditActivity.this.finish();
                }
            }
        });
    }
}
