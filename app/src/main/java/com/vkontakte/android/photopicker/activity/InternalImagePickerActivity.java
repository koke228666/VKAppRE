package com.vkontakte.android.photopicker.activity;

import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Fragment;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import com.vkontakte.android.photopicker.R;
import com.vkontakte.android.photopicker.adapter.AlbumPickSpinnerAdapter;
import com.vkontakte.android.photopicker.controller.MainController;
import com.vkontakte.android.photopicker.controller.SelectionContext;
import com.vkontakte.android.photopicker.core.Logger;
import com.vkontakte.android.photopicker.events.NotificationCenter;
import com.vkontakte.android.photopicker.events.NotificationListener;
import com.vkontakte.android.photopicker.fragment.ImagePickerFragment;
import com.vkontakte.android.photopicker.model.AlbumEntry;
import com.vkontakte.android.photopicker.model.ImageEntry;
import com.vkontakte.android.photopicker.utils.AnimUtils;
import com.vkontakte.android.photopicker.utils.MediaStoreUtils;
import com.vkontakte.android.photopicker.view.ImageViewer;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class InternalImagePickerActivity extends Activity {
    private Button done;
    private boolean preventStyling;
    private int selectionLimit;
    private boolean singleMode;
    private Spinner spinner;
    private AlbumPickSpinnerAdapter spinnerAdapter;
    private final NotificationListener selectionCounterUpdate = new NotificationListener() { // from class: com.vkontakte.android.photopicker.activity.InternalImagePickerActivity.1
        @Override // com.vkontakte.android.photopicker.events.NotificationListener
        public void onNotification(int eventType, int eventId, Object[] eventArgs) {
            int cnt = SelectionContext.getInstance().getSelection().size();
            if (cnt == 0) {
                InternalImagePickerActivity.this.done.setText(InternalImagePickerActivity.this.getString(R.string.done_cap));
            } else {
                InternalImagePickerActivity.this.done.setText(InternalImagePickerActivity.this.getString(R.string.done_cap) + " (" + cnt + ")");
            }
        }
    };
    private final NotificationListener selectionLimitReached = new NotificationListener() { // from class: com.vkontakte.android.photopicker.activity.InternalImagePickerActivity.2
        @Override // com.vkontakte.android.photopicker.events.NotificationListener
        public void onNotification(int eventType, int eventId, Object[] eventArgs) {
            if (InternalImagePickerActivity.this.done != null) {
                AnimUtils.shakeBadge(InternalImagePickerActivity.this.done);
            }
        }
    };

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = getIntent();
        this.selectionLimit = intent.getIntExtra("selection_limit", -1);
        this.singleMode = intent.getBooleanExtra("single_mode", false);
        this.preventStyling = intent.getBooleanExtra("prevent_styling", false);
        SelectionContext.getInstance().init(this.selectionLimit, this.singleMode, this.preventStyling, intent.hasExtra("complete_options") ? intent.getStringArrayListExtra("complete_options") : null, intent.hasExtra("complete_single_options") ? intent.getStringArrayListExtra("complete_single_options") : null);
        MainController.getInstance().init(this);
        try {
            ImageViewer.getInstance().setParentActivity(this);
        } catch (Throwable ex) {

        }
        initActionBar();
        setContentView(R.layout.activity_image_picker);
        NotificationCenter.getInstance().addListener(7, new NotificationListener() { // from class: com.vkontakte.android.photopicker.activity.InternalImagePickerActivity.3
            @Override // com.vkontakte.android.photopicker.events.NotificationListener
            public void onNotification(int eventType, int eventId, Object[] eventArgs) {
                NotificationCenter.getInstance().removeListener(this);
                InternalImagePickerActivity.this.onAlbumsLoaded();
            }
        });
        MediaStoreUtils.loadAlbums();
        NotificationCenter.getInstance().addListener(1, this.selectionCounterUpdate);
        NotificationCenter.getInstance().addListener(2, this.selectionCounterUpdate);
        NotificationCenter.getInstance().addListener(6, this.selectionLimitReached);
    }

    @Override // android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        NotificationCenter.getInstance().removeListener(this.selectionCounterUpdate);
        NotificationCenter.getInstance().removeListener(this.selectionLimitReached);
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (this.spinnerAdapter != null) {
            this.spinnerAdapter.notifyDataSetChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onAlbumsLoaded() {
        findViewById(R.id.progress).setVisibility(8);
        final ArrayList<AlbumEntry> albums = MainController.getInstance().getMediaStoreController().getAlbumEntries();
        if (albums == null || albums.size() == 0) {
            findViewById(R.id.tv_no_images_message).setVisibility(0);
            this.spinner.setVisibility(8);
        } else {
            this.spinnerAdapter = new AlbumPickSpinnerAdapter(this, albums);
            this.spinner.setAdapter((SpinnerAdapter) this.spinnerAdapter);
            this.spinner.setVisibility(0);
            this.spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.vkontakte.android.photopicker.activity.InternalImagePickerActivity.4
                @Override // android.widget.AdapterView.OnItemSelectedListener
                public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                    try {
                        ImagePickerFragment fr2 = ImagePickerFragment.getInstance(((AlbumEntry) albums.get(i)).getId(), false, false);
                        if (InternalImagePickerActivity.this.singleMode) {
                            fr2.setOnDoneClickCallback(new Runnable() { // from class: com.vkontakte.android.photopicker.activity.InternalImagePickerActivity.4.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    InternalImagePickerActivity.this.finishActivityAndSetResult();
                                }
                            });
                        }
                        InternalImagePickerActivity.this.showFragment(fr2, true);
                    } catch (Exception e) {
                        Logger.e("InternalImagePickerActivity", "", e);
                    }
                }

                @Override // android.widget.AdapterView.OnItemSelectedListener
                public void onNothingSelected(AdapterView<?> adapterView) {
                }
            });
        }
    }

    public void finishActivityAndSetResult() {
        if (SelectionContext.getInstance().getSelection().size() == 0) {
            setResult(0);
            finish();
        } else if (SelectionContext.getInstance().getCompleteOptionsSize() > 0) {
            showOptions();
        } else {
            internalFinishActivity(-1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void internalFinishActivity(int option) {
        ArrayList<String> uris = new ArrayList<>();
        for (ImageEntry entry : SelectionContext.getInstance().getSelection()) {
            uris.add(entry.serializeToString());
        }
        if (uris.size() == 0) {
            setResult(0);
            finish();
            return;
        }
        Intent data = new Intent();
        data.putExtra("images", uris);
        data.putExtra("chosen_option", option);
        setResult(-1, data);
        finish();
    }

    private void showOptions() {
        CharSequence[] options = SelectionContext.getInstance().getCompleteOptions();
        if (options == null || options.length == 0) {
            finishActivity(-1);
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getResources().getQuantityString(R.plurals.share_photo_plural, SelectionContext.getInstance().getSelection().size()));
        builder.setItems(options, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.photopicker.activity.InternalImagePickerActivity.5
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                InternalImagePickerActivity.this.internalFinishActivity(i);
            }
        });
        builder.create().show();
    }

    private void initActionBar() {
        getActionBar().setDisplayShowCustomEnabled(true);
        getActionBar().setDisplayHomeAsUpEnabled(false);
        getActionBar().setDisplayShowHomeEnabled(false);
        getActionBar().setDisplayShowTitleEnabled(false);
        getActionBar().setDisplayUseLogoEnabled(false);
        getActionBar().setCustomView(createActionBarView(), new ActionBar.LayoutParams(-1, -1));
    }

    private View createActionBarView() {
        View v = LayoutInflater.from(this).inflate(R.layout.ab_image_picker, (ViewGroup) null);
        this.done = (Button) v.findViewById(R.id.button_done);
        this.spinner = (Spinner) v.findViewById(R.id.spinner);
        this.spinner.setVisibility(4);
        this.done.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.vkontakte.android.photopicker.activity.InternalImagePickerActivity.6
            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public boolean onPreDraw() {
                InternalImagePickerActivity.this.done.getViewTreeObserver().removeOnPreDrawListener(this);
                try {
                    ((RelativeLayout.LayoutParams) InternalImagePickerActivity.this.spinner.getLayoutParams()).rightMargin = InternalImagePickerActivity.this.done.getWidth();
                    return true;
                } catch (Exception e) {
                    return true;
                }
            }
        });
        this.done.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.photopicker.activity.InternalImagePickerActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                InternalImagePickerActivity.this.finishActivityAndSetResult();
            }
        });
        return v;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showFragment(Fragment fr2, boolean animated) {
        try {
            if (animated) {
                getFragmentManager().beginTransaction().setCustomAnimations(R.animator.scale_in, R.animator.scale_out).replace(R.id.container, fr2).commitAllowingStateLoss();
            } else {
                getFragmentManager().beginTransaction().replace(R.id.container, fr2).commitAllowingStateLoss();
            }
        } catch (Exception e) {
            Logger.e("InternalImagePickerActivity", "", e);
        }
    }
}
