package com.vkontakte.android.api.board;

import com.vkontakte.android.Attachment;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.PollOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class BoardGetComments extends APIRequest<BoardGetComments.Result> {
    Pattern ptn1;
    Pattern ptn2;
    Pattern ptn3;
    Pattern ptn4;
    Pattern ptn5;

    public static class Result {
        public ArrayList<BoardComment> comments;
        public int pollID;
        public ArrayList<PollOption> pollOptions;
        public String pollQuestion;
        public int pollUserAnswer;
        public int total;
    }

    public BoardGetComments(int gid, int tid, int offset, int count) {
        super("board.getComments");
        this.ptn1 = Pattern.compile("((?:(?:http|https)://)?[a-zA-Zа-яА-Я0-9-]+\\.[a-zA-Zа-яА-Я]{2,4}[a-zA-Z/?\\.=#%&-_]+)");
        this.ptn2 = Pattern.compile("\\[id(\\d+):bp\\-(\\d+)_(\\d+)\\|([^\\]]+)\\]");
        this.ptn3 = Pattern.compile("\\[club(\\d+):bp\\-(\\d+)_(\\d+)\\|([^\\]]+)\\]");
        this.ptn4 = Pattern.compile("\\[id(\\d+)\\|([^\\]]+)\\]");
        this.ptn5 = Pattern.compile("\\[club(\\d+)\\|([^\\]]+)\\]");
        param("group_id", gid).param("topic_id", tid).param("offset", offset).param("count", count);
        param("extended", 1).param("photo_sizes", 1);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            ArrayList<BoardComment> comments = new ArrayList<>();
            HashMap<Integer, String> names = new HashMap<>();
            HashMap<Integer, String> photos = new HashMap<>();
            JSONArray profiles = o.getJSONObject("response").getJSONArray("profiles");
            JSONArray groups = o.getJSONObject("response").getJSONArray("groups");
            for (int i = 0; i < profiles.length(); i++) {
                JSONObject u = profiles.getJSONObject(i);
                names.put(Integer.valueOf(u.getInt("id")), u.getString("first_name") + " " + u.getString("last_name"));
                photos.put(Integer.valueOf(u.getInt("id")), u.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50"));
            }
            for (int i2 = 0; i2 < groups.length(); i2++) {
                JSONObject u2 = groups.getJSONObject(i2);
                names.put(Integer.valueOf(-u2.getInt("id")), u2.getString("name"));
                photos.put(Integer.valueOf(-u2.getInt("id")), u2.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50"));
            }
            JSONArray comms = o.getJSONObject("response").getJSONArray("items");
            for (int i3 = 0; i3 < comms.length(); i3++) {
                JSONObject jc = comms.getJSONObject(i3);
                BoardComment c = new BoardComment();
                c.id = jc.getInt("id");
                c.uid = jc.getInt("from_id");
                c.text = jc.getString("text");
                c.time = jc.getInt("date");
                c.userName = names.get(Integer.valueOf(c.uid));
                c.userPhoto = photos.get(Integer.valueOf(c.uid));
                c.attachments = new ArrayList<>();
                if (jc.has("attachments")) {
                    JSONArray atts = jc.getJSONArray("attachments");
                    for (int j = 0; j < atts.length(); j++) {
                        c.attachments.add(Attachment.parse(atts.getJSONObject(j)));
                    }
                }
                Attachment.sort(c.attachments);
                c.linkUrls = new ArrayList<>();
                c.linkTitles = new ArrayList<>();
                Matcher matcher = this.ptn2.matcher(c.text);
                while (matcher.find()) {
                    c.linkUrls.add("vkontakte://profile/" + matcher.group(1));
                    c.linkTitles.add(matcher.group(4));
                }
                Matcher matcher2 = this.ptn3.matcher(c.text);
                while (matcher2.find()) {
                    c.linkUrls.add("vkontakte://profile/-" + matcher2.group(1));
                    c.linkTitles.add(matcher2.group(4));
                }
                Matcher matcher3 = this.ptn4.matcher(c.text);
                while (matcher3.find()) {
                    c.linkUrls.add("vkontakte://profile/" + matcher3.group(1));
                    c.linkTitles.add(matcher3.group(2));
                }
                Matcher matcher4 = this.ptn5.matcher(c.text);
                while (matcher4.find()) {
                    c.linkUrls.add("vkontakte://profile/-" + matcher4.group(1));
                    c.linkTitles.add(matcher4.group(2));
                }
                Matcher matcher5 = this.ptn1.matcher(c.text);
                while (matcher5.find()) {
                    c.linkUrls.add("vklink://view/?" + matcher5.group());
                    c.linkTitles.add(matcher5.group());
                }
                c.text = Global.replaceEmoji(c.text.toString().replaceAll("\\[(id|club)[0-9]+(?::bp[-_0-9]+)?\\|([^\\]]+)\\]", "$2"));
                comments.add(c);
            }
            int pollID = 0;
            String pollQuestion = null;
            int pollUserAnswer = 0;
            ArrayList<PollOption> pollOptions = new ArrayList<>();
            if (o.getJSONObject("response").has("poll")) {
                JSONObject poll = o.getJSONObject("response").getJSONObject("poll");
                pollID = poll.getInt("id");
                pollQuestion = poll.getString("question");
                pollUserAnswer = poll.getInt("answer_id");
                if (poll.optInt("is_closed") == 1) {
                    pollUserAnswer = 1;
                }
                JSONArray options = poll.getJSONArray("answers");
                for (int i4 = 0; i4 < options.length(); i4++) {
                    JSONObject jopt = options.getJSONObject(i4);
                    PollOption opt = new PollOption();
                    opt.id = jopt.getInt("id");
                    opt.title = jopt.getString("text");
                    opt.numVotes = jopt.getInt("votes");
                    opt.percent = (float) jopt.getDouble("rate");
                    pollOptions.add(opt);
                }
            }
            Result result = new Result();
            result.comments = comments;
            result.total = o.getJSONObject("response").getInt("count");
            result.pollID = pollID;
            result.pollQuestion = pollQuestion;
            result.pollUserAnswer = pollUserAnswer;
            result.pollOptions = pollOptions;
            return result;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}
