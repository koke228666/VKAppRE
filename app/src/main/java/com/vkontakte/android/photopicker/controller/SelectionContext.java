package com.vkontakte.android.photopicker.controller;

import android.net.Uri;
import com.vkontakte.android.photopicker.core.Logger;
import com.vkontakte.android.photopicker.events.NotificationCenter;
import com.vkontakte.android.photopicker.model.ImageEntry;
import java.io.File;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class SelectionContext {
    private static SelectionContext instance;
    private ArrayList<String> completeOptions;
    private ArrayList<String> completeSingleOptions;
    private final ArrayList<ImageEntry> selection = new ArrayList<>();
    private boolean singleMode = false;
    private int selectionLimit = 100;
    private boolean isInSelectionMode = false;
    private boolean selectionMode = false;
    private boolean scrollDisabled = false;
    private boolean preventStyling = false;

    public static SelectionContext getInstance() {
        if (instance == null) {
            instance = new SelectionContext();
        }
        return instance;
    }

    private SelectionContext() {
    }

    public boolean addToSelection(ImageEntry entry) {
        boolean z = false;
        if (this.selection.size() >= this.selectionLimit) {
            NotificationCenter.getInstance().fireEvent(6);
        } else if (positionInSelection(entry) == -1 && this.selection.size() < this.selectionLimit) {
            try {
                Uri path = entry.getPath();
                if (path != null) {
                    if (path.getScheme().equalsIgnoreCase("file")) {
                        File file = new File(path.toString().substring(7));
                        if (file.exists() && file.length() > 0) {
                            this.selection.add(entry);
                            NotificationCenter.getInstance().fireEvent(1, new Object[]{entry});
                            z = true;
                        }
                    } else {
                        this.selection.add(entry);
                        NotificationCenter.getInstance().fireEvent(1, new Object[]{entry});
                        z = true;
                    }
                }
            } catch (Exception e) {
            }
        }
        return z;
    }

    public int positionInSelection(ImageEntry entry) {
        for (int i = 0; i < this.selection.size(); i++) {
            if (entry.getId() == this.selection.get(i).getId()) {
                return i;
            }
        }
        return -1;
    }

    public void removeFromSelection(ImageEntry entry) {
        if (this.selection.remove(entry)) {
            NotificationCenter.getInstance().fireEvent(2, new Object[]{entry});
        }
    }

    public ArrayList<ImageEntry> getSelection() {
        return this.selection;
    }

    public void init(int limit, boolean singleMode, boolean preventStyling, ArrayList<String> options, ArrayList<String> singleOptions) {
        this.selection.clear();
        this.selectionLimit = limit;
        this.singleMode = singleMode;
        this.preventStyling = preventStyling;
        this.completeOptions = options;
        this.completeSingleOptions = singleOptions;
        try {
            for (ImageEntry ie : MainController.getInstance().getMediaStoreController().getAlbumEntries().get(0).getBucketImages()) {
                ie.getStyleEntry().clear();
            }
        } catch (Exception ignored) {
            Logger.d("tmp", ignored);
        }
    }

    public boolean isPreventStyling() {
        return this.preventStyling;
    }

    public boolean isSingleMode() {
        return this.singleMode;
    }

    public void setSingleModeEnabled(boolean enabled) {
        this.singleMode = enabled;
    }

    public boolean getIsInSelectionMode() {
        return this.isInSelectionMode;
    }

    public boolean enterSelectionMode(boolean mode) {
        this.selectionMode = mode;
        this.scrollDisabled = false;
        if (this.isInSelectionMode) {
            return false;
        }
        this.isInSelectionMode = true;
        return true;
    }

    public boolean leaveSelectionMode() {
        this.scrollDisabled = false;
        if (!this.isInSelectionMode) {
            return false;
        }
        this.isInSelectionMode = false;
        return true;
    }

    public boolean getSelectionMode() {
        return this.selectionMode;
    }

    public void setScrollEnabled(boolean isEnabled) {
        this.scrollDisabled = !isEnabled;
    }

    public boolean getScrollEnabled() {
        return !this.scrollDisabled;
    }

    public int getCompleteOptionsSize() {
        if (this.completeOptions == null || isSingleMode()) {
            return 0;
        }
        return this.completeOptions.size();
    }

    public CharSequence[] getCompleteOptions() {
        if (this.completeOptions == null && this.completeSingleOptions == null) {
            return null;
        }
        boolean useOptions = (this.completeOptions == null || isSingleMode()) ? false : true;
        boolean useSingleOptions = this.completeSingleOptions != null && (isSingleMode() || this.selection.size() <= 1);
        CharSequence[] sequences = new CharSequence[(useOptions ? this.completeOptions.size() : 0) + (useSingleOptions ? this.completeSingleOptions.size() : 0)];
        if (sequences.length != 0) {
            int j = 0;
            if (useOptions) {
                int i = 0;
                while (i < this.completeOptions.size()) {
                    sequences[j] = this.completeOptions.get(i);
                    i++;
                    j++;
                }
            }
            if (useSingleOptions) {
                int i2 = 0;
                while (i2 < this.completeSingleOptions.size()) {
                    sequences[j] = this.completeSingleOptions.get(i2);
                    i2++;
                    j++;
                }
                return sequences;
            }
            return sequences;
        }
        return sequences;
    }
}
