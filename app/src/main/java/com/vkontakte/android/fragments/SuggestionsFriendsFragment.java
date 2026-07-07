package com.vkontakte.android.fragments;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.facebook.Request;
import com.facebook.Response;
import com.facebook.Session;
import com.facebook.SessionState;
import com.facebook.model.GraphUser;
import com.google.android.gms.auth.GoogleAuthException;
import com.google.android.gms.auth.GoogleAuthUtil;
import com.google.android.gms.auth.GooglePlayServicesAvailabilityException;
import com.google.android.gms.auth.UserRecoverableAuthException;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GooglePlayServicesClient;
import com.google.android.gms.common.GooglePlayServicesUtil;
import com.google.android.gms.plus.PlusClient;
import com.vkontakte.android.Auth;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.SuggestionsActivity;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.account.AccountLookupContacts;
import com.vkontakte.android.api.external.GmailGetContacts;
import com.vkontakte.android.api.friends.FriendsGetSuggestions;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.ui.Fonts;
import com.vkontakte.android.ui.MergeAdapter;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import com.vkontakte.android.ui.imageloader.MergeImageLoaderAdapter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class SuggestionsFriendsFragment extends SuggestionsFragment {
    private static final int FACEBOOK_RESULT = 101;
    public static final int GMAIL_ERROR_RESULT = 103;
    public static final int GPLUS_ERROR_RESULT = 102;
    private APIRequest currentReq;
    private int fbReqCode;
    private Account gmailAccount;
    private PlusClient plusClient;
    private ProgressDialog progress;
    private boolean importedContacts = false;
    private ArrayList<Item> importItems = new ArrayList<>();

    /* JADX INFO: Access modifiers changed from: private */
    public void updateItems() {
        this.importItems.clear();
        Item item = new Item();
        item.titleRes = R.string.suggest_type_contacts;
        item.descRes = (this.importedContacts && this.users.size() == 0) ? R.string.no_contacts_found : R.string.suggest_type_contacts_desc;
        item.imgRes = R.drawable.ic_registration_contacts;
        item.type = 0;
        this.importItems.add(item);
        Item item2 = new Item();
        item2.titleRes = R.string.suggest_type_gmail;
        item2.descRes = R.string.suggest_type_gmail_desc;
        item2.imgRes = R.drawable.ic_registration_gmail;
        item2.type = 3;
        this.importItems.add(item2);
        Item item3 = new Item();
        item3.titleRes = R.string.suggest_type_facebook;
        item3.descRes = R.string.suggest_type_facebook_desc;
        item3.imgRes = R.drawable.ic_registration_facebook;
        item3.type = 2;
        this.importItems.add(item3);
        Item item4 = new Item();
        item4.titleRes = R.string.suggest_type_ext_search;
        item4.descRes = R.string.suggest_type_ext_search_desc;
        item4.imgRes = R.drawable.ic_registration_search;
        item4.type = 4;
        this.importItems.add(item4);
        Item item5 = new Item();
        item5.titleRes = R.string.suggest_type_nearby;
        item5.descRes = R.string.suggest_type_nearby_desc;
        item5.imgRes = R.drawable.ic_registration_nearby;
        item5.type = 5;
        this.importItems.add(item5);
        updateList();
    }

    @Override // android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        this.progress = new ProgressDialog(act);
        this.progress.setCancelable(false);
        this.progress.setMessage(getResources().getString(R.string.loading));
        if (!(getActivity() instanceof SuggestionsActivity)) {
            getActivity().setTitle(R.string.find_friends);
        }
    }

    @Override // com.vkontakte.android.fragments.SuggestionsFragment, android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle b) {
        super.onCreate(b);
        if (getArguments().getBoolean("from_signup") && !this.importedContacts) {
            startImportContacts();
        }
    }

    @Override // com.vkontakte.android.fragments.SuggestionsFragment
    protected void loadData() {
        if (!getArguments().getBoolean("from_signup")) {
            this.currentReq = new FriendsGetSuggestions(!getArguments().getBoolean("from_signup")).setCallback(new Callback<ArrayList<UserProfile>>() { // from class: com.vkontakte.android.fragments.SuggestionsFriendsFragment.1
                @Override // com.vkontakte.android.api.Callback
                public void success(ArrayList<UserProfile> _users) {
                    SuggestionsFriendsFragment.this.currentReq = null;
                    SuggestionsFriendsFragment.this.users.clear();
                    SuggestionsFriendsFragment.this.users.addAll(_users);
                    SuggestionsFriendsFragment.this.updateItems();
                    SuggestionsFriendsFragment.this.updateList();
                    SuggestionsFriendsFragment.this.progress.dismiss();
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                    SuggestionsFriendsFragment.this.currentReq = null;
                    if (SuggestionsFriendsFragment.this.getActivity() != null) {
                        SuggestionsFriendsFragment.this.progress.dismiss();
                        SuggestionsFriendsFragment.this.onError(error.code, error.message);
                    }
                }
            }).exec(getActivity());
        }
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        if (this.currentReq != null) {
            this.currentReq.cancel();
            this.currentReq = null;
        }
        if (!getArguments().getBoolean("from_signup")) {
            Friends.reload(true);
        }
    }

    @Override // com.vkontakte.android.fragments.SuggestionsFragment, android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = super.onCreateView(inflater, container, savedInstanceState);
        if (getArguments().getBoolean("from_signup")) {
            updateList();
        }
        return v;
    }

    @Override // com.vkontakte.android.fragments.SuggestionsFragment
    protected BaseAdapter getAdapter() {
        MergeAdapter m = new MergeAdapter();
        if (!getArguments().getBoolean("from_signup")) {
            m.addAdapter(new ImportTypesAdapter());
        }
        m.addAdapter(new TitleItemAdapter());
        m.addAdapter(super.getAdapter());
        if (getArguments().getBoolean("from_signup")) {
            m.addAdapter(new ImportTypesAdapter());
        }
        return m;
    }

    @Override // com.vkontakte.android.fragments.SuggestionsFragment
    protected ListImageLoaderAdapter getImageLoaderAdapter() {
        MergeImageLoaderAdapter m = new MergeImageLoaderAdapter();
        if (!getArguments().getBoolean("from_signup")) {
            m.addAdapter(new ImportTypesImageAdapter());
        }
        m.addAdapter(new TitleItemImageLoaderAdapter());
        m.addAdapter(super.getImageLoaderAdapter());
        if (getArguments().getBoolean("from_signup")) {
            m.addAdapter(new ImportTypesImageAdapter());
        }
        return m;
    }

    @Override // com.vkontakte.android.fragments.SuggestionsFragment
    protected void onItemClick(int pos, long id, Object item) {
        if (id > 2000000000) {
            int svc = (int) (id - 2000000000);
            switch (svc) {
                case 1:
                    startImportContacts();
                    break;
                case 2:
                    startImportGoogle();
                    break;
                case 3:
                    startImportFacebook();
                    break;
                case 4:
                    startImportGmail();
                    break;
                case 5:
                    openSearch();
                    break;
                case 6:
                    openNearby();
                    break;
            }
            return;
        }
        Bundle args = new Bundle();
        args.putInt("id", (int) id);
        Navigate.to("ProfileFragment", args, getActivity());
    }

    private void openSearch() {
        Bundle args = new Bundle();
        Navigate.to("BrowseUsersFragment", args, getActivity());
    }

    private void openNearby() {
        //SuggestFriendsNearbyFragment fragment = new SuggestFriendsNearbyFragment();
        //fragment.show(getFragmentManager(), "nearby_dlg");
    }

    @Override // com.vkontakte.android.fragments.SuggestionsFragment
    protected String getListTitle() {
        return null;
    }

    private void startImportContacts() {
        if (getActivity().getSharedPreferences(null, 0).getBoolean("agreed_import_contacts", false) && !getArguments().getBoolean("from_signup")) {
            this.importedContacts = true;
            importContacts();
        } else {
            new VKAlertDialog.Builder(getActivity()).setTitle(R.string.confirm).setMessage(R.string.suggest_contacts_confirm).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.SuggestionsFriendsFragment.4
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    if (SuggestionsFriendsFragment.this.getActivity() != null) {
                        SuggestionsFriendsFragment.this.getActivity().getSharedPreferences(null, 0).edit().putBoolean("agreed_import_contacts", true).commit();
                        SuggestionsFriendsFragment.this.importedContacts = true;
                        SuggestionsFriendsFragment.this.importContacts();
                    }
                }
            }).setNegativeButton(R.string.no, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.SuggestionsFriendsFragment.3
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    SuggestionsFriendsFragment.this.updateItems();
                }
            }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.fragments.SuggestionsFriendsFragment.2
                @Override // android.content.DialogInterface.OnCancelListener
                public void onCancel(DialogInterface dialog) {
                    SuggestionsFriendsFragment.this.updateItems();
                }
            }).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void importContacts() {
        this.progress.show();
        new Thread(new Runnable() { // from class: com.vkontakte.android.fragments.SuggestionsFriendsFragment.5
            @Override // java.lang.Runnable
            public void run() {
                ArrayList<UserProfile> numbers = new ArrayList<>();
                ContentResolver resolver = SuggestionsFriendsFragment.this.getActivity().getContentResolver();
                Cursor cursor = null;
                ArrayList<Long> needRawContacts = new ArrayList<>();
                ArrayList<Long> needContacts = new ArrayList<>();
                HashMap<Long, Long> rawToContacts = new HashMap<>();
                HashMap<Long, String> names = new HashMap<>();
                HashMap<Long, String> photos = new HashMap<>();
                try {
                    cursor = resolver.query(ContactsContract.Data.CONTENT_URI, new String[]{"data1", "raw_contact_id"}, "mimetype='vnd.android.cursor.item/phone_v2' AND data2=2", null, null);
                    if (cursor == null || cursor.getCount() == 0) {
                        Log.w("vk", "cursor2.getCount = 0");
                    } else {
                        cursor.moveToFirst();
                        do {
                            String n = cursor.getString(cursor.getColumnIndex("data1"));
                            UserProfile u = new UserProfile();
                            u.extra = new Bundle();
                            u.extra.putString("external_id", n);
                            needRawContacts.add(Long.valueOf(cursor.getLong(1)));
                            numbers.add(u);
                        } while (cursor.moveToNext());
                    }
                } catch (Exception e) {
                }
                if (cursor != null) {
                    cursor.close();
                }
                Cursor cursor2 = null;
                try {
                    cursor2 = resolver.query(ContactsContract.RawContacts.CONTENT_URI, new String[]{"_id", "contact_id"}, "_id IN (" + TextUtils.join(",", needRawContacts) + ") AND account_type<>'" + Auth.ACCOUNT_TYPE + "'", null, null);
                    if (cursor2 == null || cursor2.getCount() == 0) {
                        Log.w("vk", "cursor2.getCount = 0");
                    } else {
                        cursor2.moveToFirst();
                        do {
                            rawToContacts.put(Long.valueOf(cursor2.getLong(0)), Long.valueOf(cursor2.getLong(1)));
                            needContacts.add(Long.valueOf(cursor2.getLong(1)));
                        } while (cursor2.moveToNext());
                    }
                } catch (Exception e2) {
                }
                if (cursor2 != null) {
                    cursor2.close();
                }
                Cursor cursor3 = null;
                try {
                    cursor3 = resolver.query(ContactsContract.Contacts.CONTENT_URI, Build.VERSION.SDK_INT < 11 ? new String[]{"_id", "display_name"} : new String[]{"_id", "display_name", "photo_thumb_uri"}, "_id IN (" + TextUtils.join(",", needContacts) + ")", null, null);
                    if (cursor3 == null || cursor3.getCount() == 0) {
                        Log.w("vk", "cursor2.getCount = 0");
                    } else {
                        cursor3.moveToFirst();
                        do {
                            names.put(Long.valueOf(cursor3.getLong(0)), cursor3.getString(1));
                            if (cursor3.getColumnCount() > 2 && cursor3.getString(2) != null) {
                                photos.put(Long.valueOf(cursor3.getLong(0)), cursor3.getString(2));
                            }
                        } while (cursor3.moveToNext());
                    }
                } catch (Exception e3) {
                }
                if (cursor3 != null) {
                    cursor3.close();
                }
                int i = 0;
                numbers.iterator();
                for (UserProfile p : numbers) {
                    Long contactId = rawToContacts.get(needRawContacts.get(i));
                    p.fullName = names.get(contactId);
                    p.photo = photos.containsKey(contactId) ? photos.get(contactId) : null;
                    i++;
                }
                if (numbers.size() != 0) {
                    SuggestionsFriendsFragment.this.doImport(numbers, null, "phone");
                } else if (SuggestionsFriendsFragment.this.getActivity() != null) {
                    SuggestionsFriendsFragment.this.progress.dismiss();
                    SuggestionsFriendsFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.SuggestionsFriendsFragment.5.1
                        @Override // java.lang.Runnable
                        public void run() {
                            new AlertDialog.Builder(SuggestionsFriendsFragment.this.getActivity()).setTitle(R.string.error).setMessage(R.string.no_contacts_to_import).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
                            SuggestionsFriendsFragment.this.updateItems();
                        }
                    });
                }
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doImport(final List<UserProfile> usrs, String myId, final String service) {
        ArrayList<String> ids = new ArrayList<>();
        for (UserProfile u : usrs) {
            ids.add(u.extra.getString("external_id"));
        }
        new AccountLookupContacts(ids, service, myId).setCallback(new SimpleCallback<AccountLookupContacts.Result>(this) { // from class: com.vkontakte.android.fragments.SuggestionsFriendsFragment.6
            @Override // com.vkontakte.android.api.Callback
            public void success(AccountLookupContacts.Result r) {
                for (int i = 0; i < r.other.size(); i++) {
                    String id = r.other.get(i).extra.getString("external_id");
                    Iterator it2 = usrs.iterator();
                    while (true) {
                        if (it2.hasNext()) {
                            UserProfile p = (UserProfile) it2.next();
                            if (id.equals(p.extra)) {
                                r.other.set(i, p);
                                break;
                            }
                        }
                    }
                }
                SuggestionsFriendsFragment.this.progress.dismiss();
                int srv = -1;
                String title = "";
                if ("phone".equals(service)) {
                    srv = 0;
                    title = SuggestionsFriendsFragment.this.getString(R.string.suggest_type_contacts);
                } else if ("google".equals(service)) {
                    srv = 1;
                    title = SuggestionsFriendsFragment.this.getString(R.string.suggest_type_google);
                } else if ("facebook".equals(service)) {
                    srv = 2;
                    title = SuggestionsFriendsFragment.this.getString(R.string.suggest_type_facebook);
                } else if ("email".equals(service)) {
                    srv = 3;
                    title = SuggestionsFriendsFragment.this.getString(R.string.suggest_type_gmail);
                }
                ArrayList<UserProfile> notFound = new ArrayList<>();
                ArrayList<String> foundExternalIDs = new ArrayList<>();
                Iterator<UserProfile> it3 = r.found.iterator();
                while (it3.hasNext()) {
                    foundExternalIDs.add(it3.next().extra.getString("external_id"));
                }
                for (UserProfile p2 : usrs) {
                    if (!foundExternalIDs.contains(p2.extra.getString("external_id"))) {
                        notFound.add(p2);
                    }
                }
                for (UserProfile p3 : notFound) {
                    if (p3.fullName == null) {
                        p3.fullName = p3.extra.getString("external_id");
                    }
                }
                Collections.sort(notFound, new Comparator<UserProfile>() { // from class: com.vkontakte.android.fragments.SuggestionsFriendsFragment.6.1
                    @Override // java.util.Comparator
                    public int compare(UserProfile userProfile, UserProfile userProfile2) {
                        return userProfile.fullName.compareToIgnoreCase(userProfile2.fullName);
                    }
                });
                Friends.saveImportedContacts(srv, r.found, notFound);
                if ("phone".equals(service) && SuggestionsFriendsFragment.this.getArguments().getBoolean("from_signup")) {
                    for (UserProfile user : r.found) {
                        if (!user.isFriend) {
                            SuggestionsFriendsFragment.this.users.add(user);
                        }
                    }
                    for (UserProfile user2 : r.found) {
                        if (user2.isFriend) {
                            SuggestionsFriendsFragment.this.users.add(user2);
                        }
                    }
                    SuggestionsFriendsFragment.this.updateList();
                    SuggestionsFriendsFragment.this.importedContacts = true;
                    SuggestionsFriendsFragment.this.updateItems();
                    return;
                }
                if (r.found.size() == 0 && r.other.size() == 0 && srv != 0 && srv != 3) {
                    Toast.makeText(SuggestionsFriendsFragment.this.getActivity(), R.string.nothing_found, 0).show();
                    return;
                }
                Bundle args = new Bundle();
                args.putInt("service", srv);
                args.putString("title", title);
                Navigate.to("SuggestionsImportedFragment", args, SuggestionsFriendsFragment.this.getActivity());
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                SuggestionsFriendsFragment.this.progress.dismiss();
                super.fail(error);
                if ("phone".equals(service)) {
                    SuggestionsFriendsFragment.this.importedContacts = false;
                }
                SuggestionsFriendsFragment.this.updateItems();
            }
        }).forceHTTPS(true).exec(getActivity());
    }

    private void startImportGoogle() {
        /*
        this.progress.show();
        this.plusClient = new PlusClient.Builder(getActivity(), new GooglePlayServicesClient.ConnectionCallbacks() { // from class: com.vkontakte.android.fragments.SuggestionsFriendsFragment.7
            @Override // com.google.android.gms.common.GooglePlayServicesClient.ConnectionCallbacks
            public void onConnected(Bundle arg0) {
                SuggestionsFriendsFragment.this.importGoogle();
            }

            @Override // com.google.android.gms.common.GooglePlayServicesClient.ConnectionCallbacks
            public void onDisconnected() {
                SuggestionsFriendsFragment.this.progress.dismiss();
            }
        }, new GooglePlayServicesClient.OnConnectionFailedListener() { // from class: com.vkontakte.android.fragments.SuggestionsFriendsFragment.8
            @Override // com.google.android.gms.common.GooglePlayServicesClient.OnConnectionFailedListener
            public void onConnectionFailed(ConnectionResult result) {
                SuggestionsFriendsFragment.this.progress.dismiss();
                if (result.hasResolution()) {
                    try {
                        result.startResolutionForResult(SuggestionsFriendsFragment.this.getActivity(), 102);
                    } catch (IntentSender.SendIntentException e) {
                        SuggestionsFriendsFragment.this.plusClient.connect();
                    }
                }
            }
        }).build();
        this.plusClient.connect();
        */
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void importGoogle() {
    }

    private void startImportGmail() {
        final Account[] accs = AccountManager.get(getActivity()).getAccountsByType(GoogleAuthUtil.GOOGLE_ACCOUNT_TYPE);
        if (accs.length == 0) {
            new AlertDialog.Builder(getActivity()).setTitle(R.string.error).setMessage(R.string.no_google_accounts).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
            return;
        }
        if (GooglePlayServicesUtil.isGooglePlayServicesAvailable(getActivity()) != 0) {
            startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://play.google.com/store/apps/details?id=com.google.android.gms")));
            return;
        }
        if (accs.length == 1) {
            this.progress.show();
            importGmail(accs[0]);
            return;
        }
        ArrayList<String> items = new ArrayList<>();
        for (Account acc : accs) {
            items.add(acc.name);
        }
        new AlertDialog.Builder(getActivity()).setTitle(R.string.import_gmail_select_account).setItems((CharSequence[]) items.toArray(new String[0]), new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.SuggestionsFriendsFragment.9
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                SuggestionsFriendsFragment.this.progress.show();
                SuggestionsFriendsFragment.this.importGmail(accs[which]);
            }
        }).show();
    }

    /* JADX INFO: renamed from: com.vkontakte.android.fragments.SuggestionsFriendsFragment$10, reason: invalid class name */
    class AnonymousClass10 implements Runnable {
        final /* synthetic */ Account val$acc;

        AnonymousClass10(Account account) {
            this.val$acc = account;
        }

        @Override // java.lang.Runnable
        public void run() {
            String token = null;
            try {
                token = GoogleAuthUtil.getToken(SuggestionsFriendsFragment.this.getActivity(), this.val$acc.name, "oauth2:https://www.google.com/m8/feeds", new Bundle());
            } catch (GooglePlayServicesAvailabilityException e) {
            } catch (UserRecoverableAuthException recoverableException) {
                Log.w("vk", recoverableException);
                Intent recoveryIntent = recoverableException.getIntent();
                SuggestionsFriendsFragment.this.startActivityForResult(recoveryIntent, SuggestionsFriendsFragment.GMAIL_ERROR_RESULT);
            } catch (GoogleAuthException authEx) {
                Log.e("vk", "Unrecoverable authentication exception: " + authEx.getMessage(), authEx);
                if (SuggestionsFriendsFragment.this.getActivity() != null) {
                    SuggestionsFriendsFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.SuggestionsFriendsFragment.10.1
                        @Override // java.lang.Runnable
                        public void run() {
                            Toast.makeText(SuggestionsFriendsFragment.this.getActivity(), R.string.error, 0).show();
                        }
                    });
                }
                SuggestionsFriendsFragment.this.progress.dismiss();
                return;
            } catch (IOException ioEx) {
                Log.i("vk", "transient error encountered: " + ioEx.getMessage());
                if (SuggestionsFriendsFragment.this.getActivity() != null) {
                    SuggestionsFriendsFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.SuggestionsFriendsFragment.10.2
                        @Override // java.lang.Runnable
                        public void run() {
                            Toast.makeText(SuggestionsFriendsFragment.this.getActivity(), R.string.err_text, 0).show();
                        }
                    });
                }
                SuggestionsFriendsFragment.this.progress.dismiss();
                return;
            }
            if (token != null) {
                new GmailGetContacts(token, this.val$acc.name).setCallback(new SimpleCallback<List<UserProfile>>(SuggestionsFriendsFragment.this.getActivity()) { // from class: com.vkontakte.android.fragments.SuggestionsFriendsFragment.10.3
                    @Override // com.vkontakte.android.api.Callback
                    public void success(List<UserProfile> users) {
                        if (users.size() != 0) {
                            SuggestionsFriendsFragment.this.doImport(users, AnonymousClass10.this.val$acc.name, "email");
                        } else if (SuggestionsFriendsFragment.this.getActivity() != null) {
                            SuggestionsFriendsFragment.this.progress.dismiss();
                            SuggestionsFriendsFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.SuggestionsFriendsFragment.10.3.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    new AlertDialog.Builder(SuggestionsFriendsFragment.this.getActivity()).setTitle(R.string.error).setMessage(R.string.no_gmail_to_import).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
                                    SuggestionsFriendsFragment.this.updateItems();
                                }
                            });
                        }
                    }

                    @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse err) {
                        Log.w("vk", "error " + err);
                        SuggestionsFriendsFragment.this.progress.dismiss();
                        Toast.makeText(SuggestionsFriendsFragment.this.getActivity(), R.string.error, 0).show();
                    }
                }).exec(SuggestionsFriendsFragment.this.getActivity());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void importGmail(Account acc) {
        this.gmailAccount = acc;
        new Thread(new AnonymousClass10(acc)).start();
    }

    private void startImportFacebook() {
        Session.StatusCallback statusCallback = new Session.StatusCallback() { // from class: com.vkontakte.android.fragments.SuggestionsFriendsFragment.11
            @Override // com.facebook.Session.StatusCallback
            public void call(Session session, SessionState state, Exception exception) {
                if (session.isOpened()) {
                    SuggestionsFriendsFragment.this.importFacebook(session);
                    session.removeCallback(this);
                }
            }
        };
        Activity act = new Activity() { // from class: com.vkontakte.android.fragments.SuggestionsFriendsFragment.12
            @Override // android.app.Activity
            public void startActivityForResult(Intent intent, int code) {
                SuggestionsFriendsFragment.this.fbReqCode = code;
                SuggestionsFriendsFragment.this.startActivityForResult(intent, 101);
            }

            @Override // android.content.ContextWrapper, android.content.Context
            public PackageManager getPackageManager() {
                return SuggestionsFriendsFragment.this.getActivity().getPackageManager();
            }

            @Override // android.content.ContextWrapper, android.content.Context
            public String getPackageName() {
                return SuggestionsFriendsFragment.this.getActivity().getPackageName();
            }

            @Override // android.content.ContextWrapper, android.content.Context
            public Context getApplicationContext() {
                return SuggestionsFriendsFragment.this.getActivity().getApplicationContext();
            }
        };
        Session.openActiveSession(act, true, (List<String>) Arrays.asList("email", "user_birthday"), statusCallback);
    }

    /* JADX INFO: renamed from: com.vkontakte.android.fragments.SuggestionsFriendsFragment$13, reason: invalid class name */
    class AnonymousClass13 implements Request.GraphUserCallback {
        final /* synthetic */ Session val$session;

        AnonymousClass13(Session session) {
            this.val$session = session;
        }

        @Override // com.facebook.Request.GraphUserCallback
        public void onCompleted(final GraphUser me, Response response) {
            if (response.getError() != null) {
                Toast.makeText(SuggestionsFriendsFragment.this.getActivity(), R.string.error, 0).show();
                this.val$session.close();
                if (SuggestionsFriendsFragment.this.getActivity() != null) {
                    SuggestionsFriendsFragment.this.progress.dismiss();
                    return;
                }
                return;
            }
            Request.newMyFriendsRequest(this.val$session, new Request.GraphUserListCallback() { // from class: com.vkontakte.android.fragments.SuggestionsFriendsFragment.13.1
                @Override // com.facebook.Request.GraphUserListCallback
                public void onCompleted(List<GraphUser> users, Response response2) {
                    AnonymousClass13.this.val$session.close();
                    if (response2.getError() != null) {
                        if (SuggestionsFriendsFragment.this.getActivity() != null) {
                            SuggestionsFriendsFragment.this.progress.dismiss();
                        }
                        Toast.makeText(SuggestionsFriendsFragment.this.getActivity(), R.string.error, 0).show();
                        return;
                    }
                    if (users.size() == 0) {
                        if (SuggestionsFriendsFragment.this.getActivity() != null) {
                            SuggestionsFriendsFragment.this.progress.dismiss();
                            SuggestionsFriendsFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.SuggestionsFriendsFragment.13.1.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    new AlertDialog.Builder(SuggestionsFriendsFragment.this.getActivity()).setTitle(R.string.error).setMessage(R.string.no_facebook_to_import).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
                                    SuggestionsFriendsFragment.this.updateItems();
                                }
                            });
                            return;
                        }
                        return;
                    }
                    ArrayList<UserProfile> friends = new ArrayList<>();
                    for (GraphUser user : users) {
                        UserProfile p = new UserProfile();
                        p.extra = new Bundle();
                        p.extra.putString("external_id", user.getId());
                        p.firstName = user.getFirstName();
                        p.lastName = user.getLastName();
                        p.fullName = user.getName();
                        int photoSize = Global.scale(60.0f);
                        p.photo = "https://graph.facebook.com/" + p.extra.getString("external_id") + "/picture?width=" + photoSize + "&height=" + photoSize;
                        friends.add(p);
                    }
                    SuggestionsFriendsFragment.this.doImport(friends, me.getId(), "facebook");
                }
            }).executeAsync();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void importFacebook(Session session) {
        this.progress.show();
        Request.newMeRequest(session, new AnonymousClass13(session)).executeAsync();
    }

    @Override // android.app.Fragment
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        if (reqCode == 101 && Session.getActiveSession() != null) {
            Session.getActiveSession().onActivityResult(getActivity(), this.fbReqCode, resCode, data);
        }
        if (reqCode == 102 && resCode == -1) {
            this.plusClient.connect();
        }
        if (reqCode == 103) {
            if (resCode == -1) {
                importGmail(this.gmailAccount);
            } else {
                this.progress.dismiss();
            }
        }
    }

    private class ImportTypesAdapter extends BaseAdapter {
        private ImportTypesAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return SuggestionsFriendsFragment.this.importItems.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return ((Item) SuggestionsFriendsFragment.this.importItems.get(position)).type + 2000000001;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = convertView;
            if (view == null) {
                view = View.inflate(SuggestionsFriendsFragment.this.getActivity(), R.layout.suggest_list_item, null);
                ((TextView) view.findViewById(R.id.flist_item_subtext)).setTypeface(Fonts.getRobotoLight());
                view.findViewById(R.id.flist_item_online).setVisibility(8);
            }
            if (position != 0) {
                if (position == SuggestionsFriendsFragment.this.importItems.size() - 1) {
                    view.setBackgroundResource(R.drawable.bg_post_comments_btm);
                } else {
                    view.setBackgroundResource(R.drawable.bg_post_comments_mid);
                }
            } else {
                view.setBackgroundResource(R.drawable.bg_post_comments_top);
            }
            Item item = (Item) SuggestionsFriendsFragment.this.importItems.get(position);
            ((TextView) view.findViewById(R.id.flist_item_text)).setText(item.titleRes);
            ((TextView) view.findViewById(R.id.flist_item_subtext)).setText(item.descRes);
            ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageResource(item.imgRes);
            return view;
        }
    }

    private class ImportTypesImageAdapter implements ListImageLoaderAdapter {
        private ImportTypesImageAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return SuggestionsFriendsFragment.this.importItems.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return 0;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            return null;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
        }
    }

    private class TitleItemAdapter extends BaseAdapter {
        private TitleItemAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return (SuggestionsFriendsFragment.this.users.size() <= 0 || SuggestionsFriendsFragment.this.getArguments().getBoolean("from_signup")) ? 0 : 1;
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
            if (convertView != null) {
                return convertView;
            }
            TextView txt = (TextView) View.inflate(SuggestionsFriendsFragment.this.getActivity(), R.layout.list_cards_section_header, null);
            txt.setText(SuggestionsFriendsFragment.this.getString(R.string.suggest_friends).toUpperCase());
            return txt;
        }
    }

    private class TitleItemImageLoaderAdapter implements ListImageLoaderAdapter {
        private TitleItemImageLoaderAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return (SuggestionsFriendsFragment.this.users.size() <= 0 || SuggestionsFriendsFragment.this.getArguments().getBoolean("from_signup")) ? 0 : 1;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return 0;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            return null;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
        }
    }

    private class Item {
        int descRes;
        int imgRes;
        int titleRes;
        int type;

        private Item() {
        }
    }
}
