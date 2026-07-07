package com.vkontakte.android;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class DialogEntry {
    public Message lastMessage;
    public String lastMessagePhoto;
    public UserProfile profile;
    public int unreadCount;
    private Map<Integer, UserProfile> writesMessage;
    private final Object writesMessageMonitor = new Object();
    private List<UserProfile> writesMessageUsers;

    public DialogEntry() {
    }

    public DialogEntry(DialogEntry other) {
        this.profile = other.profile;
        this.lastMessage = other.lastMessage;
        this.lastMessagePhoto = other.lastMessagePhoto;
        this.unreadCount = other.unreadCount;
        if (other.writesMessage != null) {
            this.writesMessage.putAll(other.writesMessage);
        }
    }

    public String toString() {
        return "DialogEntry {profile=" + this.profile + ", lastMessage=" + this.lastMessage + "}";
    }

    public List<UserProfile> getWritesMessage() {
        List<UserProfile> list;
        synchronized (this.writesMessageMonitor) {
            list = this.writesMessageUsers;
        }
        return list;
    }

    public void setWritesMessage(Collection<? extends UserProfile> writesMessage) {
        synchronized (this.writesMessageMonitor) {
            if (this.writesMessage != null) {
                this.writesMessage.clear();
            } else {
                this.writesMessage = new HashMap();
            }
            if (this.writesMessageUsers != null) {
                this.writesMessageUsers.clear();
            } else {
                this.writesMessageUsers = new ArrayList();
            }
            for (UserProfile profile : writesMessage) {
                this.writesMessage.put(Integer.valueOf(profile.uid), profile);
            }
            this.writesMessageUsers.addAll(this.writesMessage.values());
        }
    }
}
