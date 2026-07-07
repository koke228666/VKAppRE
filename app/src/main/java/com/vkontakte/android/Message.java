package com.vkontakte.android;

import android.content.ContentValues;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class Message implements Parcelable {
    public static final int ATTACH_AUDIO = 1;
    public static final int ATTACH_DOCUMENT = 3;
    public static final int ATTACH_FWD_MESSAGE = 4;
    public static final int ATTACH_LOCATION = 5;
    public static final int ATTACH_PHOTO = 0;
    public static final int ATTACH_POST = 6;
    public static final int ATTACH_VIDEO = 2;
    public static final Parcelable.Creator<Message> CREATOR = new Parcelable.Creator<Message>() { // from class: com.vkontakte.android.Message.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public Message createFromParcel(Parcel in) {
            return new Message(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public Message[] newArray(int size) {
            return new Message[size];
        }
    };
    public static final int FLAG_FAILED = 2;
    public static final int FLAG_SERVICE = 4;
    public static final int FLAG_UNREAD = 1;
    public ArrayList<Attachment> attachments;
    public CharSequence displayableText;
    public Bundle extras;
    public ArrayList<FwdMessage> fwdMessages;
    public int id;
    public boolean isServiceMessage;
    public boolean out;
    public int peer;
    public boolean readState;
    public boolean sendFailed;
    public int sender;
    public String text;
    public int time;
    public String title;

    public Message() {
        this.extras = new Bundle();
        this.out = false;
        this.sendFailed = false;
        this.fwdMessages = new ArrayList<>();
        this.isServiceMessage = false;
        this.readState = false;
        this.attachments = new ArrayList<>();
    }

    private Message(Parcel p) {
        this.extras = new Bundle();
        this.out = false;
        this.sendFailed = false;
        this.fwdMessages = new ArrayList<>();
        this.isServiceMessage = false;
        this.readState = false;
        this.attachments = new ArrayList<>();
        try {
            this.extras = p.readBundle(null);
            setText(p.readString());
            this.title = p.readString();
            this.out = p.readInt() == 1;
            this.sendFailed = p.readInt() == 1;
            this.readState = p.readInt() == 1;
            this.isServiceMessage = p.readInt() == 1;
            this.time = p.readInt();
            this.id = p.readInt();
            this.sender = p.readInt();
            this.peer = p.readInt();
            int len = p.readInt();
            this.attachments = new ArrayList<>();
            for (int i = 0; i < len; i++) {
                int bl = p.readInt();
                byte[] buf = new byte[bl];
                p.readByteArray(buf);
                ByteArrayInputStream ais = new ByteArrayInputStream(buf);
                DataInputStream is = new DataInputStream(ais);
                Attachment att = Attachment.deserialize(is, is.readInt());
                if (att != null) {
                    this.attachments.add(att);
                }
            }
            this.fwdMessages = new ArrayList<>();
            int len2 = p.readInt();
            for (int i2 = 0; i2 < len2; i2++) {
                byte[] sdata = new byte[p.readInt()];
                p.readByteArray(sdata);
                DataInputStream s = new DataInputStream(new ByteArrayInputStream(sdata));
                this.fwdMessages.add(FwdMessage.deserialize(s));
            }
        } catch (Exception x) {
            Log.w("vk", x);
        }
    }

    public Message(Message m) {
        this.extras = new Bundle();
        this.out = false;
        this.sendFailed = false;
        this.fwdMessages = new ArrayList<>();
        this.isServiceMessage = false;
        this.readState = false;
        this.attachments = new ArrayList<>();
        setText(m.text);
        this.title = m.title;
        this.out = m.out;
        this.sendFailed = m.sendFailed;
        this.readState = m.readState;
        this.isServiceMessage = m.isServiceMessage;
        this.time = m.time;
        this.id = m.id;
        this.sender = m.sender;
        this.peer = m.peer;
        this.attachments = new ArrayList<>();
        this.attachments.addAll(m.attachments);
        this.fwdMessages = new ArrayList<>();
        this.fwdMessages.addAll(m.fwdMessages);
        this.extras.putAll(m.extras);
    }

    public Message(JSONObject obj) {
        this(obj, new HashMap(), new HashMap());
    }

    public Message(JSONObject obj, HashMap<Integer, String> users, HashMap<Integer, String> photos) {
        this.extras = new Bundle();
        this.out = false;
        this.sendFailed = false;
        this.fwdMessages = new ArrayList<>();
        this.isServiceMessage = false;
        this.readState = false;
        this.attachments = new ArrayList<>();
        try {
            this.id = obj.optInt("id", obj.optInt("mid"));
            if (obj.has("from_id")) {
                this.sender = obj.getInt("from_id");
                this.peer = obj.has("chat_id") ? 2000000000 + obj.getInt("chat_id") : obj.optInt("user_id", obj.optInt("from_id"));
            } else if (obj.has(GiftCategoryFragment.Extra.User)) {
                this.sender = obj.getInt("out") == 1 ? Global.uid : obj.getInt(GiftCategoryFragment.Extra.User);
                this.peer = obj.has("chat_id") ? 2000000000 + obj.getInt("chat_id") : obj.getInt(GiftCategoryFragment.Extra.User);
            } else {
                this.sender = obj.getInt("out") == 1 ? Global.uid : obj.getInt("user_id");
                this.peer = obj.has("chat_id") ? 2000000000 + obj.getInt("chat_id") : obj.getInt("user_id");
            }
            setText(obj.getString("body"));
            this.time = obj.getInt("date");
            this.title = obj.optString("title");
            this.out = obj.optInt("out") == 1;
            this.readState = obj.getInt(LongPollService.EXTRA_READ_STATE) == 1;
            if (obj.has("action")) {
                this.isServiceMessage = true;
                this.extras.putString("action", obj.getString("action"));
                if (obj.has("action_text")) {
                    this.extras.putString("action_text", obj.getString("action_text"));
                }
                if (obj.has("action_mid")) {
                    this.extras.putInt("action_mid", obj.getInt("action_mid"));
                }
                if (obj.has("action_email")) {
                    this.extras.putString("action_email", obj.getString("action_email"));
                }
            }
            if (this.extras != null && this.extras.containsKey("action_mid")) {
                int actMid = this.extras.getInt("action_mid", 0);
                ArrayList<UserProfile> u = Friends.getUsersBlocking(Arrays.asList(Integer.valueOf(actMid)), 3);
                this.extras.putString("action_user_name_acc", u.get(0).fullName);
            }
            this.attachments = new ArrayList<>();
            if (obj.has("attachments")) {
                JSONArray atts = obj.getJSONArray("attachments");
                for (int i = 0; i < atts.length(); i++) {
                    Attachment att = Attachment.parse(atts.getJSONObject(i));
                    if (att != null) {
                        this.attachments.add(att);
                    }
                }
            }
            Attachment.sort(this.attachments);
            this.fwdMessages = new ArrayList<>();
            if (obj.has("fwd_messages")) {
                JSONArray fwds = obj.getJSONArray("fwd_messages");
                this.fwdMessages.addAll(parseFwdMessages(fwds, users, photos));
            }
            if (obj.has("geo")) {
                JSONObject jg = obj.getJSONObject("geo");
                if (jg.has("coordinates")) {
                    this.attachments.add(Attachment.parseGeo(jg));
                }
            }
        } catch (Exception x) {
            Log.w("vk", "error parsing message", x);
        }
    }

    public Message(ContentValues values) {
        this.extras = new Bundle();
        this.out = false;
        this.sendFailed = false;
        this.fwdMessages = new ArrayList<>();
        this.isServiceMessage = false;
        this.readState = false;
        this.attachments = new ArrayList<>();
        try {
            this.id = values.getAsInteger("mid").intValue();
            this.peer = values.getAsInteger("peer").intValue();
            this.sender = values.getAsInteger("sender").intValue();
            setText(values.getAsString("text"));
            this.time = values.getAsInteger("time").intValue();
            int flags = values.getAsInteger("flags").intValue();
            this.readState = (flags & 1) == 0;
            this.sendFailed = (flags & 2) > 0;
            this.isServiceMessage = (flags & 4) > 0;
            this.attachments = new ArrayList<>();
            byte[] att = values.getAsByteArray("attachments");
            if (att != null) {
                DataInputStream is = new DataInputStream(new ByteArrayInputStream(att));
                int num = is.read();
                for (int i = 0; i < num; i++) {
                    Attachment a = Attachment.deserialize(is, is.readInt());
                    if (a != null) {
                        this.attachments.add(a);
                    }
                }
            }
            this.fwdMessages = new ArrayList<>();
            byte[] fwd = values.getAsByteArray("fwd");
            if (fwd != null) {
                DataInputStream is2 = new DataInputStream(new ByteArrayInputStream(fwd));
                int num2 = is2.read();
                for (int i2 = 0; i2 < num2; i2++) {
                    this.fwdMessages.add(FwdMessage.deserialize(is2));
                }
            }
            this.out = this.sender == Global.uid;
            String xtra = values.getAsString("extras");
            if (xtra != null) {
                JSONObject obj = new JSONObject(xtra);
                Iterator<String> keys = obj.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    Object o = obj.get(k);
                    if (o instanceof Integer) {
                        this.extras.putInt(k, ((Integer) o).intValue());
                    } else if (o instanceof Boolean) {
                        this.extras.putBoolean(k, ((Boolean) o).booleanValue());
                    } else {
                        this.extras.putString(k, (String) o);
                    }
                }
            }
        } catch (Exception x) {
            Log.w("vk", "error parsing message", x);
        }
    }

    public void setText(String t) {
        this.text = t;
        this.displayableText = Global.replaceEmoji(LinkParser.parseLinks(t));
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel out, int flags) {
        out.writeBundle(this.extras);
        out.writeString(this.text);
        out.writeString(this.title);
        out.writeInt(this.out ? 1 : 0);
        out.writeInt(this.sendFailed ? 1 : 0);
        out.writeInt(this.readState ? 1 : 0);
        out.writeInt(this.isServiceMessage ? 1 : 0);
        out.writeInt(this.time);
        out.writeInt(this.id);
        out.writeInt(this.sender);
        out.writeInt(this.peer);
        out.writeInt(this.attachments == null ? 0 : this.attachments.size());
        if (this.attachments != null) {
            for (Attachment att : this.attachments) {
                try {
                    ByteArrayOutputStream os = new ByteArrayOutputStream();
                    att.serialize(new DataOutputStream(os));
                    byte[] b = os.toByteArray();
                    out.writeInt(b.length);
                    out.writeByteArray(b);
                } catch (Exception e) {
                }
            }
        }
        out.writeInt(this.fwdMessages != null ? this.fwdMessages.size() : 0);
        if (this.fwdMessages != null) {
            try {
                for (FwdMessage m : this.fwdMessages) {
                    ByteArrayOutputStream buf = new ByteArrayOutputStream();
                    m.serialize(new DataOutputStream(buf));
                    byte[] bb = buf.toByteArray();
                    out.writeInt(bb.length);
                    out.writeByteArray(bb);
                }
            } catch (Exception e2) {
            }
        }
    }

    public String toString() {
        return this.id + "; " + this.text + "; " + this.attachments + "; " + (this.attachments == null ? 0 : this.attachments.size()) + "; " + this.extras.getString("action");
    }

    public String getServiceMessageText(UserProfile senderProfile, String userAcc) {
        String name;
        String name2;
        if (senderProfile == null) {
            return "...";
        }
        String act = this.extras.getString("action");
        if ("chat_photo_update".equals(act)) {
            String dtext = VKApplication.context.getResources().getString(senderProfile.f ? R.string.chat_photo_updated_f : R.string.chat_photo_updated_m, senderProfile.fullName);
            return dtext;
        }
        if ("chat_photo_remove".equals(act)) {
            String dtext2 = VKApplication.context.getResources().getString(senderProfile.f ? R.string.chat_photo_removed_f : R.string.chat_photo_removed_m, senderProfile.fullName);
            return dtext2;
        }
        if ("chat_create".equals(act)) {
            String dtext3 = VKApplication.context.getResources().getString(senderProfile.f ? R.string.serv_created_chat_f : R.string.serv_created_chat_m, senderProfile.fullName, this.extras.getString("action_text"));
            return dtext3;
        }
        if ("chat_title_update".equals(act)) {
            String dtext4 = VKApplication.context.getResources().getString(senderProfile.f ? R.string.serv_renamed_chat_f : R.string.serv_renamed_chat_m, senderProfile.fullName, this.extras.getString("action_text"));
            return dtext4;
        }
        if ("chat_invite_user".equals(act)) {
            int uid = this.extras.getInt("action_mid");
            if (uid == this.sender) {
                String dtext5 = VKApplication.context.getResources().getString(senderProfile.f ? R.string.serv_user_returned_f : R.string.serv_user_returned_m, senderProfile.fullName);
                return dtext5;
            }
            if (this.extras.containsKey("action_email")) {
                name2 = this.extras.getString("action_email");
            } else {
                name2 = userAcc;
            }
            String dtext6 = VKApplication.context.getResources().getString(senderProfile.f ? R.string.serv_user_invited_f : R.string.serv_user_invited_m, senderProfile.fullName, name2);
            return dtext6;
        }
        if ("chat_kick_user".equals(act)) {
            int uid2 = this.extras.getInt("action_mid");
            if (uid2 == this.sender) {
                String dtext7 = VKApplication.context.getResources().getString(senderProfile.f ? R.string.serv_user_left_f : R.string.serv_user_left_m, senderProfile.fullName);
                return dtext7;
            }
            if (this.extras.containsKey("action_email")) {
                name = this.extras.getString("action_email");
            } else {
                name = userAcc;
            }
            String dtext8 = VKApplication.context.getResources().getString(senderProfile.f ? R.string.serv_user_kicked_f : R.string.serv_user_kicked_m, senderProfile.fullName, name);
            return dtext8;
        }
        return "";
    }

    public FwdMessage forward() {
        FwdMessage f = new FwdMessage();
        f.sender = this.sender;
        f.time = this.time;
        f.text = this.text;
        f.displayableText = this.displayableText;
        f.id = this.id;
        f.attachments = new ArrayList<>();
        f.attachments.addAll(this.attachments);
        f.fwdMessages = new ArrayList<>();
        f.fwdMessages.addAll(this.fwdMessages);
        return f;
    }

    private ArrayList<FwdMessage> parseFwdMessages(JSONArray msgs, HashMap<Integer, String> names, HashMap<Integer, String> photos) throws JSONException {
        ArrayList<FwdMessage> result = new ArrayList<>();
        for (int i = 0; i < msgs.length(); i++) {
            JSONObject jm = msgs.getJSONObject(i);
            FwdMessage m = new FwdMessage();
            m.sender = jm.optInt("user_id", jm.optInt(GiftCategoryFragment.Extra.User));
            m.time = jm.getInt("date");
            m.setText(jm.getString("body"));
            m.username = names.containsKey(Integer.valueOf(m.sender)) ? names.get(Integer.valueOf(m.sender)) : "DELETED";
            m.userphoto = photos.containsKey(Integer.valueOf(m.sender)) ? photos.get(Integer.valueOf(m.sender)) : "http://openvk.xyz/images/camera_c.gif";
            m.attachments = new ArrayList<>();
            if (jm.has("attachments")) {
                JSONArray atts = jm.getJSONArray("attachments");
                for (int j = 0; j < atts.length(); j++) {
                    Attachment att = Attachment.parse(atts.getJSONObject(j));
                    if (att != null) {
                        m.attachments.add(att);
                    }
                }
            }
            if (jm.has("geo")) {
                JSONObject jg = jm.getJSONObject("geo");
                if (jg.has("coordinates")) {
                    m.attachments.add(Attachment.parseGeo(jg));
                }
            }
            Attachment.sort(m.attachments);
            m.fwdMessages = new ArrayList<>();
            if (jm.has("fwd_messages")) {
                m.fwdMessages.addAll(parseFwdMessages(jm.getJSONArray("fwd_messages"), names, photos));
            }
            result.add(m);
        }
        return result;
    }

    public static class FwdMessage {
        public ArrayList<Attachment> attachments;
        public CharSequence displayableText;
        public ArrayList<FwdMessage> fwdMessages;
        public int id;
        public int sender;
        public String text;
        public int time;
        public String username = "";
        public String userphoto = "";

        public static FwdMessage deserialize(DataInputStream s) throws IOException {
            FwdMessage m = new FwdMessage();
            m.sender = s.readInt();
            m.time = s.readInt();
            m.setText(s.readUTF());
            m.username = s.readUTF();
            m.userphoto = s.readUTF();
            m.id = s.readInt();
            int atts = s.readInt();
            m.attachments = new ArrayList<>();
            for (int i = 0; i < atts; i++) {
                int type = s.readInt();
                Attachment att = Attachment.deserialize(s, type);
                if (att != null) {
                    m.attachments.add(att);
                }
            }
            int nfwd = s.readInt();
            m.fwdMessages = new ArrayList<>();
            for (int i2 = 0; i2 < nfwd; i2++) {
                m.fwdMessages.add(deserialize(s));
            }
            return m;
        }

        public void setText(String t) {
            this.text = t;
            this.displayableText = Global.replaceEmoji(LinkParser.parseLinks(t));
        }

        public void serialize(DataOutputStream s) throws IOException {
            s.writeInt(this.sender);
            s.writeInt(this.time);
            s.writeUTF(this.text);
            s.writeUTF(this.username);
            s.writeUTF(this.userphoto);
            s.writeInt(this.id);
            s.writeInt(this.attachments.size());
            for (Attachment a : this.attachments) {
                a.serialize(s);
            }
            s.writeInt(this.fwdMessages.size());
            for (FwdMessage m : this.fwdMessages) {
                m.serialize(s);
            }
        }
    }
}
