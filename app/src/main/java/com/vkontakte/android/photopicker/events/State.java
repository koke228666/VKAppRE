package com.vkontakte.android.photopicker.events;

/* JADX INFO: loaded from: classes.dex */
public class State {
    private int eventType;
    private boolean isStorageEnabled;
    private StateInitValue stateInitValue;

    public State(int eventType, StateInitValue stateInitValue) {
        this.eventType = eventType;
        this.stateInitValue = stateInitValue;
    }

    public void enableStorage() {
        this.isStorageEnabled = true;
    }

    public boolean isStorageEnabled() {
        return this.isStorageEnabled;
    }

    public StateInitValue getStateInitValue() {
        return this.stateInitValue;
    }
}
