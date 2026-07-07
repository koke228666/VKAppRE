package com.vkontakte.android.photopicker.events;

import android.os.Handler;
import android.os.Looper;
import com.vkontakte.android.photopicker.core.Logger;
import java.util.Collections;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/* JADX INFO: loaded from: classes.dex */
public class NotificationCenter {
    private static final String KEY_DELIMITER = "-";
    private static final int NO_ID = Integer.MIN_VALUE;
    private static final String TAG = "NotificationCenter";
    private static volatile NotificationCenter instance;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Object fireRemoveSyncObject = new Object();
    private final ExecutorService backgroundFireExecutor = Executors.newSingleThreadExecutor();
    private final Set<OnNotificationListenerContainer> listeners = Collections.newSetFromMap(new ConcurrentHashMap());
    private final ConcurrentHashMap<Integer, State> states = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Object[]> statesValues = new ConcurrentHashMap<>();

    public static NotificationCenter getInstance() {
        if (instance == null) {
            synchronized (NotificationCenter.class) {
                if (instance == null) {
                    instance = new NotificationCenter();
                }
            }
        }
        return instance;
    }

    private NotificationCenter() {
    }

    public State registerState(int eventType, StateInitValue stateInitValue) {
        State state = new State(eventType, stateInitValue);
        this.states.put(Integer.valueOf(eventType), state);
        return state;
    }

    public void addListener(int eventType, int eventId, NotificationListener notificationListener) {
        State state = this.states.get(Integer.valueOf(eventType));
        if (state != null) {
            Object[] value = this.statesValues.get(getKeyForEvent(eventType, eventId));
            if (value == null && state.getStateInitValue() != null) {
                value = state.getStateInitValue().initState(eventType, eventId);
            }
            if (notificationListener != null) {
                notificationListener.onNotification(eventType, eventId, value);
            }
        }
        if (notificationListener != null) {
            this.listeners.add(new OnNotificationListenerContainer(eventType, eventId, notificationListener, isUiThread()));
        }
    }

    public void addListener(int eventType, NotificationListener notificationListener) {
        addListener(eventType, Integer.MIN_VALUE, notificationListener);
    }

    public void removeListener(NotificationListener notificationListener) {
        Iterator<OnNotificationListenerContainer> it2 = this.listeners.iterator();
        while (it2.hasNext()) {
            OnNotificationListenerContainer listenerContainer = it2.next();
            if (listenerContainer == null) {
                it2.remove();
            } else if (listenerContainer.listener == notificationListener) {
                synchronized (this.fireRemoveSyncObject) {
                    it2.remove();
                    listenerContainer.setDeleted(true);
                }
            } else {
                continue;
            }
        }
    }

    public void fireEvent(final int eventType, final int eventId, final Object[] args) {
        Iterator<OnNotificationListenerContainer> it2 = this.listeners.iterator();
        boolean isUiThread = isUiThread();
        State state = this.states.get(Integer.valueOf(eventType));
        if (state != null) {
            this.statesValues.put(getKeyForEvent(eventType, eventId), args);
        }
        while (it2.hasNext()) {
            final OnNotificationListenerContainer listenerContainer = it2.next();
            if (listenerContainer == null) {
                it2.remove();
            } else if (listenerContainer.eventType == eventType && listenerContainer.eventId == eventId) {
                synchronized (this.fireRemoveSyncObject) {
                    if (!listenerContainer.isDeleted()) {
                        if (isUiThread && listenerContainer.wasAddedInUIThread) {
                            listenerContainer.listener.onNotification(eventType, eventId, args);
                        } else {
                            Runnable fireEvent = new Runnable() { // from class: com.vkontakte.android.photopicker.events.NotificationCenter.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    synchronized (NotificationCenter.this.fireRemoveSyncObject) {
                                        if (!listenerContainer.isDeleted()) {
                                            listenerContainer.listener.onNotification(eventType, eventId, args);
                                        }
                                    }
                                }
                            };
                            if (listenerContainer.wasAddedInUIThread) {
                                this.handler.post(fireEvent);
                            } else {
                                this.backgroundFireExecutor.submit(fireEvent);
                            }
                        }
                    }
                }
            }
        }
    }

    public void fireEvent(int eventType, int eventId) {
        fireEvent(eventType, eventId, null);
    }

    public void fireEvent(int eventType, Object[] args) {
        fireEvent(eventType, Integer.MIN_VALUE, args);
    }

    public void fireEvent(int eventType) {
        fireEvent(eventType, Integer.MIN_VALUE, null);
    }

    private String getKeyForEvent(int eventType, int eventId) {
        return eventType + KEY_DELIMITER + eventId;
    }

    private class OnNotificationListenerContainer {
        volatile boolean deleted;
        int eventId;
        int eventType;
        NotificationListener listener;
        boolean wasAddedInUIThread;

        private OnNotificationListenerContainer(int eventType, int eventId, NotificationListener listener, boolean wasAddedInUIThread) {
            this.deleted = false;
            this.eventType = eventType;
            this.eventId = eventId;
            this.listener = listener;
            this.wasAddedInUIThread = wasAddedInUIThread;
        }

        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            OnNotificationListenerContainer that = (OnNotificationListenerContainer) o;
            return this.eventId == that.eventId && this.eventType == that.eventType && this.listener.equals(that.listener);
        }

        public int hashCode() {
            int result = this.eventType;
            return (((result * 31) + this.eventId) * 31) + this.listener.hashCode();
        }

        public String toString() {
            return "OnNotificationListenerContainer{eventType=" + this.eventType + ", eventId=" + this.eventId + ", listener=" + this.listener + '}';
        }

        public boolean isDeleted() {
            return this.deleted;
        }

        public void setDeleted(boolean deleted) {
            this.deleted = deleted;
        }
    }

    public void printCurrentListeners() {
        synchronized (this.fireRemoveSyncObject) {
            Logger.d(TAG, "---------------------------------------");
            Iterator<OnNotificationListenerContainer> it2 = this.listeners.iterator();
            while (it2.hasNext()) {
                OnNotificationListenerContainer listenerContainer = it2.next();
                if (listenerContainer != null) {
                    Logger.d(TAG, this.listeners.toString());
                } else {
                    Logger.d(TAG, "Empty WeakReference, removing");
                    it2.remove();
                }
            }
            Logger.d(TAG, "---------------------------------------");
        }
    }

    private static boolean isUiThread() {
        return Looper.getMainLooper().getThread() == Thread.currentThread();
    }
}
