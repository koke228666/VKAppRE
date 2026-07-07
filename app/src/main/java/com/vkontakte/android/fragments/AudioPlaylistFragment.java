package com.vkontakte.android.fragments;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.Dialog;
import android.app.DialogFragment;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.support.v4.widget.ExploreByTouchHelper;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.vkontakte.android.AudioFile;
import com.vkontakte.android.AudioPlayerService;
import com.vkontakte.android.Global;
import com.vkontakte.android.R;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.cache.AudioCache;
import com.vkontakte.android.ui.ReorderableListView;
import com.vkontakte.android.ui.SwipeDismissListViewTouchListener;
import com.vkontakte.android.ui.WindowCallbackDelegate;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class AudioPlaylistFragment extends DialogFragment {
    private AudioListAdapter adapter;
    private ListView list;
    private AudioFile nowPlaying;
    private SwipeDismissListViewTouchListener swipeDismiss;
    private ArrayList<AudioFile> files = new ArrayList<>();
    private boolean animatingTransitionOut = false;
    private boolean usePopUp = false;
    private BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.AudioPlaylistFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context arg0, Intent intent) {
            AudioFile file;
            if (AudioPlayerService.ACTION_UPDATE_AUDIO_LISTS.equals(intent.getAction())) {
                if (AudioPlayerService.sharedInstance != null && AudioPlaylistFragment.this.list != null && (file = AudioPlayerService.sharedInstance.getCurrentFile()) != null) {
                    if (file.equals(AudioPlaylistFragment.this.nowPlaying)) {
                        AudioPlaylistFragment.this.adapter.notifyDataSetChanged();
                        return;
                    }
                    int animOut = -1;
                    int animIn = -1;
                    int i = 0;
                    int j = 0;
                    while (true) {
                        if (j < AudioPlaylistFragment.this.adapter.getCount()) {
                            AudioFile f = (AudioFile) AudioPlaylistFragment.this.adapter.getItem(j);
                            if (f != null && f.equals(AudioPlaylistFragment.this.nowPlaying)) {
                                animOut = i;
                                break;
                            } else {
                                i++;
                                j++;
                            }
                        } else {
                            break;
                        }
                    }
                    int i2 = 0;
                    int j2 = 0;
                    while (true) {
                        if (j2 < AudioPlaylistFragment.this.adapter.getCount()) {
                            AudioFile f2 = (AudioFile) AudioPlaylistFragment.this.adapter.getItem(j2);
                            if (f2 != null && f2.equals(file)) {
                                animIn = i2;
                                break;
                            } else {
                                i2++;
                                j2++;
                            }
                        } else {
                            break;
                        }
                    }
                    if (animIn == -1 || animOut == -1 || animOut < animIn) {
                    }
                    AudioPlaylistFragment.this.nowPlaying = file;
                    AudioPlaylistFragment.this.animateStateTransition(animIn, true);
                    AudioPlaylistFragment.this.animateStateTransition(animOut, false);
                    return;
                }
                return;
            }
            if (AudioCache.ACTION_FILE_ADDED.equals(intent.getAction()) || AudioCache.ACTION_FILE_DELETED.equals(intent.getAction())) {
                AudioPlaylistFragment.this.update();
            }
        }
    };

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle b) {
        super.onCreate(b);
        update();
        IntentFilter filter = new IntentFilter();
        filter.addAction(AudioPlayerService.ACTION_UPDATE_AUDIO_LISTS);
        filter.addAction(AudioCache.ACTION_FILE_ADDED);
        filter.addAction(AudioCache.ACTION_FILE_DELETED);
        VKApplication.context.registerReceiver(this.receiver, filter, "com.vkontakte.android.permission.ACCESS_DATA", null);
        if (AudioPlayerService.sharedInstance != null) {
            this.nowPlaying = AudioPlayerService.sharedInstance.getCurrentFile();
        }
        int scrSize = VKApplication.context.getResources().getConfiguration().screenLayout & 15;
        this.usePopUp = Build.VERSION.SDK_INT >= 14 && (scrSize == 3 || scrSize == 4);
        setStyle(1, 0);
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        try {
            VKApplication.context.unregisterReceiver(this.receiver);
        } catch (Exception e) {
        }
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        if (savedInstanceState != null) {
            getActivity().getFragmentManager().beginTransaction().remove(this).commit();
        }
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        if (Build.VERSION.SDK_INT >= 14) {
            this.list = new ReorderableListView(getActivity()) { // from class: com.vkontakte.android.fragments.AudioPlaylistFragment.2
                @Override // android.widget.ListView, android.widget.AbsListView, android.view.View
                public void onMeasure(int wms, int hms) {
                    if (AudioPlaylistFragment.this.getDialog() == null || AudioPlaylistFragment.this.getDialog().getWindow() == null) {
                        setMeasuredDimension(20, 20);
                        setAdapter((ListAdapter) null);
                        return;
                    }
                    Drawable wbg = AudioPlaylistFragment.this.getDialog().getWindow().getDecorView().getBackground();
                    int pad = 0;
                    if (wbg != null) {
                        Rect r = new Rect();
                        wbg.getPadding(r);
                        pad = r.top + r.bottom;
                    }
                    if (!AudioPlaylistFragment.this.usePopUp) {
                        Rect r2 = new Rect();
                        AudioPlaylistFragment.this.getActivity().getWindow().getDecorView().getWindowVisibleDisplayFrame(r2);
                        pad += r2.top;
                    }
                    int h = (View.MeasureSpec.getSize(hms) - AudioPlaylistFragment.this.getActivity().getActionBar().getHeight()) - pad;
                    if (AudioPlaylistFragment.this.usePopUp) {
                        super.onMeasure(wms, View.MeasureSpec.makeMeasureSpec(h, ExploreByTouchHelper.INVALID_ID));
                        if (getMeasuredHeight() < Global.scale(300.0f)) {
                            setMeasuredDimension(getMeasuredWidth(), Global.scale(300.0f));
                            return;
                        }
                        return;
                    }
                    super.onMeasure(wms, View.MeasureSpec.makeMeasureSpec(h, APIRequest.ERROR_FLAG_LOCALIZED));
                }
            };
        } else {
            this.list = new ListView(getActivity()) { // from class: com.vkontakte.android.fragments.AudioPlaylistFragment.3
                @Override // android.widget.ListView, android.widget.AbsListView, android.view.View
                public void onMeasure(int wms, int hms) {
                    if (AudioPlaylistFragment.this.getDialog() == null || AudioPlaylistFragment.this.getDialog().getWindow() == null) {
                        setMeasuredDimension(20, 20);
                        setAdapter((ListAdapter) null);
                        return;
                    }
                    Drawable wbg = AudioPlaylistFragment.this.getDialog().getWindow().getDecorView().getBackground();
                    int pad = 0;
                    if (wbg != null) {
                        Rect r = new Rect();
                        wbg.getPadding(r);
                        pad = r.top + r.bottom;
                    }
                    if (!AudioPlaylistFragment.this.usePopUp) {
                        Rect r2 = new Rect();
                        AudioPlaylistFragment.this.getActivity().getWindow().getDecorView().getWindowVisibleDisplayFrame(r2);
                        pad += r2.top;
                    }
                    int h = (View.MeasureSpec.getSize(hms) - AudioPlaylistFragment.this.getActivity().getActionBar().getHeight()) - pad;
                    if (AudioPlaylistFragment.this.usePopUp) {
                        super.onMeasure(wms, View.MeasureSpec.makeMeasureSpec(h, ExploreByTouchHelper.INVALID_ID));
                        if (getMeasuredHeight() < Global.scale(300.0f)) {
                            setMeasuredDimension(getMeasuredWidth(), Global.scale(300.0f));
                            return;
                        }
                        return;
                    }
                    super.onMeasure(wms, View.MeasureSpec.makeMeasureSpec(h, APIRequest.ERROR_FLAG_LOCALIZED));
                }
            };
        }
        this.list.setSelector(R.drawable.highlight);
        this.list.setDivider(new ColorDrawable(-2104603));
        this.list.setDividerHeight(1);
        ListView listView = this.list;
        AudioListAdapter audioListAdapter = new AudioListAdapter();
        this.adapter = audioListAdapter;
        listView.setAdapter((ListAdapter) audioListAdapter);
        this.list.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.vkontakte.android.fragments.AudioPlaylistFragment.4
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> arg0, View arg1, int pos, long arg3) {
                if (AudioPlayerService.sharedInstance != null) {
                    int cp = AudioPlayerService.sharedInstance.getPlaylistPosition();
                    if (cp == pos) {
                        AudioPlayerService.sharedInstance.togglePlayPause();
                    } else {
                        AudioPlayerService.sharedInstance.jumpToTrack(pos);
                    }
                }
            }
        });
        if (AudioPlayerService.sharedInstance != null) {
            this.list.setSelectionFromTop(Math.max(0, AudioPlayerService.sharedInstance.getPlaylistPosition() - 1), 0);
        }
        if (Build.VERSION.SDK_INT >= 14) {
            this.swipeDismiss = new SwipeDismissListViewTouchListener(this.list, new SwipeDismissListViewTouchListener.DismissCallbacks() { // from class: com.vkontakte.android.fragments.AudioPlaylistFragment.5
                @Override // com.vkontakte.android.ui.SwipeDismissListViewTouchListener.DismissCallbacks
                public void onDismiss(ListView listView2, int[] reverseSortedPositions) {
                    if (AudioPlayerService.sharedInstance != null) {
                        for (int pos : reverseSortedPositions) {
                            AudioPlayerService.sharedInstance.removePlaylistItem(pos);
                            AudioPlaylistFragment.this.files.remove(pos);
                            if (AudioPlaylistFragment.this.adapter != null) {
                                AudioPlaylistFragment.this.adapter.notifyDataSetChanged();
                            }
                        }
                    }
                }

                @Override // com.vkontakte.android.ui.SwipeDismissListViewTouchListener.DismissCallbacks
                public boolean canDismiss(int position) {
                    return (AudioPlayerService.sharedInstance == null || position == AudioPlayerService.sharedInstance.getPlaylistPosition()) ? false : true;
                }
            });
            this.list.setOnTouchListener(this.swipeDismiss);
        } else {
            this.list.setOnItemLongClickListener(null);
        }
        getDialog().setCanceledOnTouchOutside(true);
        return this.list;
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
        Dialog dlg = getDialog();
        if (Global.isTablet) {
            dlg.getWindow().setFlags(0, 2);
        } else {
            dlg.getWindow().setFlags(2, 2);
            if (Build.VERSION.SDK_INT >= 14) {
                dlg.getWindow().setDimAmount(0.7f);
            }
        }
        WindowManager.LayoutParams lp = dlg.getWindow().getAttributes();
        lp.horizontalMargin = 0.0f;
        Rect r = new Rect();
        if (!this.usePopUp) {
            getActivity().getWindow().getDecorView().getWindowVisibleDisplayFrame(r);
        }
        lp.y = getActivity().getActionBar().getHeight() + r.top;
        lp.gravity = 53;
        lp.width = -1;
        if (this.usePopUp) {
            lp.width = Global.scale(400.0f);
        } else {
            dlg.getWindow().setBackgroundDrawable(new ColorDrawable(-1));
        }
        dlg.getWindow().setAttributes(lp);
        dlg.getWindow().setCallback(new WindowCallbackDelegate(dlg.getWindow().getCallback()) { // from class: com.vkontakte.android.fragments.AudioPlaylistFragment.6
            @Override // com.vkontakte.android.ui.WindowCallbackDelegate, android.view.Window.Callback
            public boolean dispatchTouchEvent(MotionEvent ev) {
                if (ev.getY() >= 0.0f) {
                    return super.dispatchTouchEvent(ev);
                }
                if (AudioPlaylistFragment.this.getDialog() != null) {
                    AudioPlaylistFragment.this.getDialog().dismiss();
                }
                return true;
            }
        });
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onDestroyView() {
        super.onDestroyView();
        this.list = null;
        this.adapter = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void update() {
        if (AudioPlayerService.sharedInstance != null) {
            this.files.clear();
            AudioPlayerService.sharedInstance.getPlaylist(this.files);
            if (this.adapter != null) {
                this.adapter.notifyDataSetChanged();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void animateStateTransition(int item, boolean in) {
        if (Build.VERSION.SDK_INT < 11) {
            this.adapter.notifyDataSetChanged();
            return;
        }
        if (this.list.getHeaderViewsCount() + item >= this.list.getFirstVisiblePosition() && this.list.getHeaderViewsCount() + item <= this.list.getLastVisiblePosition()) {
            int childIdx = (this.list.getHeaderViewsCount() + item) - this.list.getFirstVisiblePosition();
            final View v = this.list.getChildAt(childIdx);
            int iconSize = Global.scale(35.0f);
            if (in) {
                v.findViewById(R.id.audio_play_icon).setVisibility(0);
                ((ImageView) v.findViewById(R.id.audio_play_icon)).setImageResource(R.drawable.ic_audio_play);
                if (Build.VERSION.SDK_INT >= 11) {
                    ArrayList<Animator> anims = new ArrayList<>();
                    anims.add(ObjectAnimator.ofFloat(v.findViewById(R.id.audio_play_icon), "translationX", -iconSize, 0.0f).setDuration(200L));
                    anims.add(ObjectAnimator.ofFloat(v.findViewById(R.id.audio_artist), "translationX", -iconSize, 0.0f).setDuration(200L));
                    anims.add(ObjectAnimator.ofFloat(v.findViewById(R.id.audio_title), "translationX", -iconSize, 0.0f).setDuration(200L));
                    if (this.list.getPaddingLeft() > 0) {
                        anims.add(ObjectAnimator.ofFloat(v.findViewById(R.id.audio_play_icon), "alpha", 0.0f, 1.0f).setDuration(200L));
                    }
                    AnimatorSet set = new AnimatorSet();
                    set.playTogether(anims);
                    set.start();
                    return;
                }
                return;
            }
            this.animatingTransitionOut = true;
            if (Build.VERSION.SDK_INT >= 11) {
                ArrayList<Animator> anims2 = new ArrayList<>();
                anims2.add(ObjectAnimator.ofFloat(v.findViewById(R.id.audio_play_icon), "translationX", -iconSize).setDuration(200L));
                anims2.add(ObjectAnimator.ofFloat(v.findViewById(R.id.audio_artist), "translationX", -iconSize).setDuration(200L));
                anims2.add(ObjectAnimator.ofFloat(v.findViewById(R.id.audio_title), "translationX", -iconSize).setDuration(200L));
                if (this.list.getPaddingLeft() > 0) {
                    anims2.add(ObjectAnimator.ofFloat(v.findViewById(R.id.audio_play_icon), "alpha", 0.0f).setDuration(200L));
                }
                AnimatorSet set2 = new AnimatorSet();
                set2.playTogether(anims2);
                set2.addListener(new Animator.AnimatorListener() { // from class: com.vkontakte.android.fragments.AudioPlaylistFragment.7
                    @Override // android.animation.Animator.AnimatorListener
                    public void onAnimationStart(Animator animation) {
                    }

                    @Override // android.animation.Animator.AnimatorListener
                    public void onAnimationRepeat(Animator animation) {
                    }

                    @Override // android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animation) {
                        v.findViewById(R.id.audio_play_icon).setTranslationX(0.0f);
                        v.findViewById(R.id.audio_artist).setTranslationX(0.0f);
                        v.findViewById(R.id.audio_title).setTranslationX(0.0f);
                        v.findViewById(R.id.audio_play_icon).setVisibility(8);
                        AudioPlaylistFragment.this.animatingTransitionOut = false;
                    }

                    @Override // android.animation.Animator.AnimatorListener
                    public void onAnimationCancel(Animator animation) {
                    }
                });
                set2.start();
            }
        }
    }

    private class AudioListAdapter extends BaseAdapter implements ReorderableListView.Swappable {
        private AudioListAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return AudioPlaylistFragment.this.files.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int pos) {
            return AudioPlaylistFragment.this.files.get(pos);
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            if (position < 0 || position >= AudioPlaylistFragment.this.files.size()) {
                return -1L;
            }
            AudioFile file = (AudioFile) AudioPlaylistFragment.this.files.get(position);
            return (((long) file.oid) << 32) | ((long) file.aid);
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public boolean hasStableIds() {
            return true;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup q) {
            View v = null;
            if (AudioPlaylistFragment.this.getActivity() != null) {
                if (convertView == null) {
                    v = View.inflate(AudioPlaylistFragment.this.getActivity(), R.layout.audio_list_item, null);
                } else {
                    v = convertView;
                }
                AudioFile file = (AudioFile) AudioPlaylistFragment.this.files.get(position);
                ((TextView) v.findViewById(R.id.audio_artist)).setText(file.artist);
                ((TextView) v.findViewById(R.id.audio_title)).setText(file.title);
                boolean isCurrent = AudioPlayerService.sharedInstance != null && (file.equals(AudioPlayerService.sharedInstance.getCurrentFile()) || file.equalsAdded(AudioPlayerService.sharedInstance.getCurrentFile()));
                boolean isCached = AudioCache.cachedIDs.contains(file.oid + "_" + file.aid);
                boolean pt = isCurrent && AudioPlayerService.sharedInstance.isPlaying();
                if (!AudioPlaylistFragment.this.animatingTransitionOut) {
                    v.findViewById(R.id.audio_play_icon).setVisibility(isCurrent ? 0 : 8);
                }
                ((ImageView) v.findViewById(R.id.audio_play_icon)).setImageResource(pt ? R.drawable.ic_audio_play : R.drawable.ic_audio_pause);
                v.findViewById(R.id.audio_saved_icon).setVisibility(isCached ? 0 : 8);
                ((TextView) v.findViewById(R.id.audio_duration)).setText(String.format("%d:%02d", Integer.valueOf(file.duration / 60), Integer.valueOf(file.duration % 60)));
            }
            return v;
        }

        @Override // com.vkontakte.android.ui.ReorderableListView.Swappable
        public void swapItems(int first, int second) {
            AudioFile tmp = (AudioFile) AudioPlaylistFragment.this.files.get(first);
            AudioPlaylistFragment.this.files.set(first, AudioPlaylistFragment.this.files.get(second));
            AudioPlaylistFragment.this.files.set(second, tmp);
            if (AudioPlayerService.sharedInstance != null) {
                AudioPlayerService.sharedInstance.swapPlaylistItems(first, second);
            }
        }
    }
}
