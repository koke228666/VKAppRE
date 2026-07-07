package com.vkontakte.android.fragments;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import com.vkontakte.android.ActivityUtils;
import com.vkontakte.android.Global;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.api.BoardTopic;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.board.BoardCloseTopic;
import com.vkontakte.android.api.board.BoardDeleteTopic;
import com.vkontakte.android.api.board.BoardFixTopic;
import com.vkontakte.android.api.board.BoardGetTopics;
import com.vkontakte.android.data.Groups;
import com.vkontakte.android.data.VKList;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;

/* JADX INFO: loaded from: classes.dex */
public class BoardTopicsFragment extends PreloadingListFragment<BoardTopic> {
    private static final int CREATE_TOPIC_RESULT = 1;
    public static final int ORDER_CREATED_ASC = -2;
    public static final int ORDER_CREATED_DESC = 2;
    public static final int ORDER_UPDATED_ASC = -1;
    public static final int ORDER_UPDATED_DESC = 1;
    private TopicListAdapter adapter;
    private boolean canCreate;
    private int defaultOrder;
    private long lastUpdate;
    private boolean refreshOnResume;
    private int type;

    public BoardTopicsFragment() {
        super(20);
        this.lastUpdate = 0L;
        this.refreshOnResume = false;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        ActivityUtils.setBeamLink(act, "board" + getArguments().getInt("gid", 0));
        loadData();
        Activity sa = getActivity();
        sa.getActionBar().setNavigationMode(0);
        sa.getActionBar().setDisplayShowTitleEnabled(true);
        setTitle(R.string.topics);
        setHasOptionsMenu(true);
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        if (this.adapter == null) {
            this.adapter = new TopicListAdapter();
        }
        return this.adapter;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListImageLoaderAdapter getImageLoaderAdapter() {
        return new UserPhotosAdapter();
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.topics_list, menu);
        menu.findItem(R.id.create).setVisible(this.canCreate);
    }

    @Override // android.app.Fragment, com.vkontakte.android.ui.FABHelper.OnOptionItemSelectedListener
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.create) {
            showCreateBox();
            return true;
        }
        return true;
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        if (this.currentRequest != null) {
            this.currentRequest.cancel();
        }
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected void setListViewAppearance(ListView l) {
        l.setDividerHeight(0);
        l.setBackgroundColor(-2039584);
        l.setCacheColorHint(-2039584);
        l.setDrawSelectorOnTop(true);
        l.setSelector(R.drawable.highlight_post);
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    public void doLoadData(int offset, int count) {
        this.currentRequest = new BoardGetTopics(getArguments().getInt("gid", 0), offset, count).setCallback(new SimpleCallback<BoardGetTopics.Result>(this) { // from class: com.vkontakte.android.fragments.BoardTopicsFragment.1
            @Override // com.vkontakte.android.api.Callback
            public void success(BoardGetTopics.Result res) {
                BoardTopicsFragment.this.onDataLoaded((VKList) res.topics);
                BoardTopicsFragment.this.canCreate = res.canCreate;
                BoardTopicsFragment.this.getActivity().invalidateOptionsMenu();
                BoardTopicsFragment.this.defaultOrder = res.order;
                BoardTopicsFragment.this.currentRequest = null;
            }
        }).exec(getActivity());
    }

    private void showCreateBox() {
        final EditText edit = new EditText(getActivity());
        edit.setHint(R.string.enter_topic_title);
        FrameLayout editWrap = new FrameLayout(getActivity());
        int pad = Global.scale(10.0f);
        editWrap.setPadding(pad, pad, pad, pad);
        editWrap.addView(edit);
        AlertDialog dlg = new VKAlertDialog.Builder(getActivity()).setTitle(R.string.create_topic).setView(editWrap).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.BoardTopicsFragment.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                BoardTopicsFragment.this.refreshOnResume = true;
                String title = edit.getText().toString();
                if (title.length() != 0) {
                    Bundle args = new Bundle();
                    args.putInt("tid", -1);
                    args.putInt("gid", BoardTopicsFragment.this.getArguments().getInt("gid", 0));
                    args.putCharSequence("title", title);
                    Navigate.to("BoardTopicViewFragment", args, BoardTopicsFragment.this.getActivity());
                }
            }
        }).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).create();
        dlg.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.vkontakte.android.fragments.BoardTopicsFragment.3
            @Override // android.content.DialogInterface.OnShowListener
            public void onShow(DialogInterface dialog) {
                InputMethodManager imm = (InputMethodManager) BoardTopicsFragment.this.getActivity().getSystemService("input_method");
                imm.showSoftInput(edit, 1);
            }
        });
        dlg.show();
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    public void updateList() {
        getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.BoardTopicsFragment.4
            @Override // java.lang.Runnable
            public void run() {
                BoardTopicsFragment.this.adapter.notifyDataSetChanged();
                BoardTopicsFragment.this.imgLoader.updateImages();
            }
        });
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> aview, View view, int pos, long id) {
        int pos2 = pos - this.list.getHeaderViewsCount();
        if (pos2 >= 0 && pos2 < this.data.size()) {
            Bundle args = new Bundle();
            args.putInt("tid", ((BoardTopic) this.data.get(pos2)).id);
            args.putInt("gid", getArguments().getInt("gid", 0));
            if (getArguments().containsKey("is_admin")) {
                args.putInt("is_admin", 1);
            }
            args.putCharSequence("title", ((BoardTopic) this.data.get(pos2)).title);
            if ((((BoardTopic) this.data.get(pos2)).flags & 1) > 0) {
                args.putInt("is_closed", 1);
            }
            Navigate.to("BoardTopicViewFragment", args, getActivity());
        }
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemLongClickListener
    public boolean onItemLongClick(AdapterView<?> aview, View view, int pos, long id) {
        int pos2 = pos - this.list.getHeaderViewsCount();
        if (pos2 < 0 || pos2 >= this.data.size()) {
            return false;
        }
        final BoardTopic topic = (BoardTopic) this.data.get(pos2);
        if (!Groups.isGroupAdmin(getArguments().getInt("gid", 0)) && topic.creator != Global.uid) {
            return false;
        }
        VKAlertDialog.Builder builder = new VKAlertDialog.Builder(getActivity());
        String[] strArr = new String[3];
        strArr[0] = getResources().getString(R.string.delete);
        strArr[1] = getResources().getString((topic.flags & 1) > 0 ? R.string.open_topic : R.string.close_topic);
        strArr[2] = getResources().getString((topic.flags & 2) > 0 ? R.string.unfix_topic : R.string.fix_topic);
        builder.setItems(strArr, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.BoardTopicsFragment.5
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                switch (which) {
                    case 0:
                        BoardTopicsFragment.this.confirmDeleteTopic(topic);
                        break;
                    case 1:
                        BoardTopicsFragment.this.toggleCloseTopic(topic);
                        break;
                    case 2:
                        BoardTopicsFragment.this.toggleFixTopic(topic);
                        break;
                }
            }
        }).show();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmDeleteTopic(final BoardTopic topic) {
        new VKAlertDialog.Builder(getActivity()).setTitle(R.string.delete_topic_title).setMessage(R.string.delete_topic_confirm).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.BoardTopicsFragment.6
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                BoardTopicsFragment.this.deleteTopic(topic);
            }
        }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).setIcon(17301543).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteTopic(final BoardTopic topic) {
        new BoardDeleteTopic(getArguments().getInt("gid", 0), topic.id).setCallback(new ResultlessCallback(this) { // from class: com.vkontakte.android.fragments.BoardTopicsFragment.7
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                BoardTopicsFragment.this.data.remove(topic);
                BoardTopicsFragment.this.updateList();
            }
        }).wrapProgress(getActivity()).exec(this.contentView);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toggleCloseTopic(final BoardTopic topic) {
        final boolean isClosed = (topic.flags & 1) > 0;
        new BoardCloseTopic(getArguments().getInt("gid", 0), topic.id, isClosed ? false : true).setCallback(new ResultlessCallback(this) { // from class: com.vkontakte.android.fragments.BoardTopicsFragment.8
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                Toast.makeText(BoardTopicsFragment.this.getActivity(), isClosed ? R.string.topic_opened : R.string.topic_closed, 0).show();
                if (isClosed) {
                    topic.flags &= -2;
                } else {
                    topic.flags |= 1;
                }
                BoardTopicsFragment.this.updateList();
            }
        }).wrapProgress(getActivity()).exec(this.contentView);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toggleFixTopic(final BoardTopic topic) {
        final boolean isFixed = (topic.flags & 2) > 0;
        new BoardFixTopic(getArguments().getInt("gid", 0), topic.id, isFixed ? false : true).setCallback(new ResultlessCallback(this) { // from class: com.vkontakte.android.fragments.BoardTopicsFragment.9
            /* JADX WARN: Type inference incomplete: some casts might be missing */
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                Toast.makeText(BoardTopicsFragment.this.getActivity(), isFixed ? R.string.topic_unfixed : R.string.topic_fixed, 0).show();
                if (isFixed) {
                    topic.flags &= -3;
                } else {
                    topic.flags |= 2;
                }
                if (isFixed) {
                    BoardTopicsFragment.this.data.remove(topic);
                    boolean z = false;
                    for (int i = 0; i < BoardTopicsFragment.this.data.size() - 1; i++) {
                        BoardTopic boardTopic = (BoardTopic) BoardTopicsFragment.this.data.get(i);
                        BoardTopic boardTopic2 = (BoardTopic) BoardTopicsFragment.this.data.get(i + 1);
                        if ((boardTopic.flags & 2) <= 0 && ((BoardTopicsFragment.this.defaultOrder == 1 && topic.updated < boardTopic.updated && topic.updated >= boardTopic2.updated) || ((BoardTopicsFragment.this.defaultOrder == -1 && topic.updated < boardTopic2.updated && topic.updated >= boardTopic.updated) || ((BoardTopicsFragment.this.defaultOrder == 2 && topic.created < boardTopic.created && topic.created >= boardTopic2.created) || (BoardTopicsFragment.this.defaultOrder == -2 && topic.created < boardTopic2.created && topic.created >= boardTopic.created))))) {
                            z = true;
                            BoardTopicsFragment.this.data.add(i + 1, topic);
                        }
                    }
                    if (!z) {
                        BoardTopicsFragment.this.data.add(topic);
                    }
                } else {
                    BoardTopicsFragment.this.data.remove(topic);
                    BoardTopicsFragment.this.data.add(0, topic);
                }
                BoardTopicsFragment.this.updateList();
            }
        }).wrapProgress(getActivity()).exec(this.contentView);
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference incomplete: some casts might be missing */
    @Override // android.app.Fragment
    public void onActivityResult(int i, int i2, Intent intent) {
        if (i == 1 && i2 == -1) {
            BoardTopic boardTopic = new BoardTopic();
            boardTopic.id = intent.getIntExtra("id", 0);
            int currentTime = TimeUtils.getCurrentTime();
            boardTopic.created = currentTime;
            boardTopic.updated = currentTime;
            boardTopic.title = intent.getStringExtra("title");
            boardTopic.lastCommentUid = Global.uid;
            boardTopic.numComments = 1;
            boardTopic.creator = Global.uid;
            int i3 = 0;
            while (true) {
                if (i3 >= this.data.size()) {
                    break;
                }
                if ((((BoardTopic) this.data.get(i3)).flags & 2) != 0) {
                    i3++;
                } else {
                    this.data.add(i3, boardTopic);
                    break;
                }
            }
            updateList();
            Bundle bundle = new Bundle();
            bundle.putInt("gid", getArguments().getInt("gid", 0));
            bundle.putInt("tid", boardTopic.id);
            bundle.putCharSequence("title", boardTopic.title);
            Navigate.to("BoardTopicViewActivity", bundle, getActivity());
        }
    }

    protected class TopicListAdapter extends BaseAdapter {
        protected TopicListAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return BoardTopicsFragment.this.data.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int pos) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int pos) {
            return pos;
        }

        @Override // android.widget.Adapter
        public View getView(int pos, View view, ViewGroup group) {
            if (view == null) {
                view = View.inflate(BoardTopicsFragment.this.getActivity(), R.layout.board_topic_row, null);
            }
            BoardTopic t = (BoardTopic) BoardTopicsFragment.this.data.get(pos);
            ((TextView) view.findViewById(R.id.board_topic_title)).setText(t.title);
            String info = BoardTopicsFragment.this.getResources().getQuantityString(R.plurals.topic_posts, t.numComments, Integer.valueOf(t.numComments));
            if ((t.flags & 1) > 0 && (t.flags & 2) > 0) {
                info = info + ", " + BoardTopicsFragment.this.getResources().getString(R.string.topic_info_fixed_closed);
            } else if ((t.flags & 1) > 0) {
                info = info + ", " + BoardTopicsFragment.this.getResources().getString(R.string.topic_info_closed);
            } else if ((t.flags & 2) > 0) {
                info = info + ", " + BoardTopicsFragment.this.getResources().getString(R.string.topic_info_fixed);
            }
            ((TextView) view.findViewById(R.id.board_topic_info)).setText(info);
            ((TextView) view.findViewById(R.id.board_topic_l_name)).setText(t.updatedBy.fullName);
            ((TextView) view.findViewById(R.id.board_topic_l_text)).setText(t.lastComment);
            ((TextView) view.findViewById(R.id.board_topic_l_updated)).setText(TimeUtils.langDateRelative(t.updated, BoardTopicsFragment.this.getResources()));
            if (BoardTopicsFragment.this.imgLoader.isAlreadyLoaded(t.updatedBy.photo)) {
                ((ImageView) view.findViewById(R.id.board_topic_photo)).setImageBitmap(BoardTopicsFragment.this.imgLoader.get(t.updatedBy.photo));
            } else {
                ((ImageView) view.findViewById(R.id.board_topic_photo)).setImageResource(R.drawable.user_placeholder);
            }
            return view;
        }
    }

    private class UserPhotosAdapter implements ListImageLoaderAdapter {
        private UserPhotosAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return BoardTopicsFragment.this.data.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return 1;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            return ((BoardTopic) BoardTopicsFragment.this.data.get(item)).updatedBy.photo;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            View v;
            View vv;
            int item2 = item + BoardTopicsFragment.this.list.getHeaderViewsCount();
            if (item2 >= BoardTopicsFragment.this.list.getFirstVisiblePosition() && item2 <= BoardTopicsFragment.this.list.getLastVisiblePosition() && (v = BoardTopicsFragment.this.list.getChildAt(item2 - BoardTopicsFragment.this.list.getFirstVisiblePosition())) != null && (vv = v.findViewById(R.id.board_topic_photo)) != null) {
                ((ImageView) vv).setImageBitmap(bitmap);
            }
        }
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
        updateList();
        if (this.refreshOnResume) {
            this.refreshOnResume = false;
            refresh();
        }
        this.imgLoader.deactivate();
    }

    @Override // android.app.Fragment
    public void onPause() {
        super.onPause();
        this.imgLoader.activate();
    }
}
