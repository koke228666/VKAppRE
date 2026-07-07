package com.vkontakte.android;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.RemoteViews;
import com.vkontakte.android.cache.AlbumArtRetriever;

/* JADX INFO: loaded from: classes.dex */
public class PlayerBigWidget extends AppWidgetProvider {
    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        update(context, appWidgetManager);
    }

    public static void update(Context context, AppWidgetManager awm) {
        RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.widget_player_big);
        Intent playpause = new Intent(context, (Class<?>) AudioPlayerService.class);
        playpause.setAction("PlayPause");
        playpause.putExtra("action", 3);
        PendingIntent pendingPlaypause = PendingIntent.getService(context, 0, playpause, 0);
        Intent nextTrack = new Intent(context, (Class<?>) AudioPlayerService.class);
        nextTrack.setAction("Next");
        nextTrack.putExtra("action", 5);
        PendingIntent pendingNextTrack = PendingIntent.getService(context, 0, nextTrack, 0);
        Intent prevTrack = new Intent(context, (Class<?>) AudioPlayerService.class);
        prevTrack.setAction("Prev");
        prevTrack.putExtra("action", 6);
        PendingIntent pendingPrevTrack = PendingIntent.getService(context, 0, prevTrack, 0);
        Intent shuffle = new Intent(context, (Class<?>) AudioPlayerService.class);
        shuffle.setAction("Shuffle");
        shuffle.putExtra("action", 10);
        PendingIntent pendingShuffle = PendingIntent.getService(context, 0, shuffle, 0);
        Intent repeat = new Intent(context, (Class<?>) AudioPlayerService.class);
        repeat.setAction("Repeat");
        repeat.putExtra("action", 9);
        PendingIntent pendingRepeat = PendingIntent.getService(context, 0, repeat, 0);
        Intent showPlayer = new Intent(context, (Class<?>) AudioPlayerService.class);
        showPlayer.setAction("Show");
        showPlayer.putExtra("action", 4);
        showPlayer.putExtra("from_notify", true);
        PendingIntent pendingShowPlayer = PendingIntent.getService(context, 0, showPlayer, 0);
        Intent openApp = new Intent(context, (Class<?>) FragmentWrapperActivity.class);
        openApp.setAction("fdsafsafdsafs");
        openApp.putExtra("class", "AudioListFragment");
        openApp.putExtra("args", new Bundle());
        PendingIntent appPending = PendingIntent.getActivity(context, 0, openApp, 0);
        if (AudioPlayerService.sharedInstance != null && AudioPlayerService.sharedInstance.getCurrentFile() != null) {
            AudioFile f = AudioPlayerService.sharedInstance.getCurrentFile();
            if (f != null) {
                remoteViews.setOnClickPendingIntent(R.id.w_player_play_pause, pendingPlaypause);
                remoteViews.setOnClickPendingIntent(R.id.w_player_next, pendingNextTrack);
                remoteViews.setOnClickPendingIntent(R.id.w_player_prev, pendingPrevTrack);
                remoteViews.setOnClickPendingIntent(R.id.w_player_shuffle, pendingShuffle);
                remoteViews.setOnClickPendingIntent(R.id.w_player_repeat, pendingRepeat);
                remoteViews.setOnClickPendingIntent(R.id.w_player_clickbox, pendingShowPlayer);
                remoteViews.setTextViewText(R.id.w_player_artist, f.artist);
                remoteViews.setTextViewText(R.id.w_player_title, f.title);
                Bitmap cover = AlbumArtRetriever.getCoverImage(f.aid, f.oid, 0);
                if (cover != null) {
                    remoteViews.setImageViewBitmap(R.id.w_player_cover, cover);
                    remoteViews.setViewVisibility(R.id.w_player_cover, 0);
                    remoteViews.setViewVisibility(R.id.w_player_placeholder, 8);
                } else {
                    remoteViews.setViewVisibility(R.id.w_player_cover, 8);
                    remoteViews.setViewVisibility(R.id.w_player_placeholder, 0);
                }
            }
            remoteViews.setBoolean(R.id.w_player_artist, "setSingleLine", true);
            remoteViews.setImageViewResource(R.id.w_player_play_pause, AudioPlayerService.sharedInstance.isPlaying() ? R.drawable.ic_awidget_pause : R.drawable.ic_awidget_play);
            remoteViews.setImageViewResource(R.id.w_player_shuffle, AudioPlayerService.sharedInstance.isRandom() ? R.drawable.ic_aplayer_shuffle_active : R.drawable.ic_aplayer_shuffle_normal);
            remoteViews.setImageViewResource(R.id.w_player_repeat, AudioPlayerService.sharedInstance.isLoop() ? R.drawable.ic_aplayer_repeat_active : R.drawable.ic_aplayer_repeat_normal);
            remoteViews.setViewVisibility(R.id.w_player_inactive_view, 8);
            remoteViews.setInt(R.id.w_player_play_pause, "setBackgroundResource", R.drawable.highlight);
            remoteViews.setInt(R.id.w_player_next, "setBackgroundResource", R.drawable.highlight);
            remoteViews.setInt(R.id.w_player_prev, "setBackgroundResource", R.drawable.highlight);
            remoteViews.setInt(R.id.w_player_shuffle, "setBackgroundResource", R.drawable.highlight);
            remoteViews.setInt(R.id.w_player_repeat, "setBackgroundResource", R.drawable.highlight);
        } else {
            remoteViews.setOnClickPendingIntent(R.id.w_player_clickbox, appPending);
            remoteViews.setTextViewText(R.id.w_player_title, "");
            remoteViews.setTextViewText(R.id.w_player_artist, "");
            remoteViews.setInt(R.id.w_player_play_pause, "setBackgroundColor", 0);
            remoteViews.setInt(R.id.w_player_next, "setBackgroundColor", 0);
            remoteViews.setInt(R.id.w_player_prev, "setBackgroundColor", 0);
            remoteViews.setInt(R.id.w_player_shuffle, "setBackgroundColor", 0);
            remoteViews.setInt(R.id.w_player_repeat, "setBackgroundColor", 0);
            remoteViews.setViewVisibility(R.id.w_player_cover, 8);
            remoteViews.setViewVisibility(R.id.w_player_placeholder, 0);
            remoteViews.setViewVisibility(R.id.w_player_inactive_view, 0);
        }
        awm.updateAppWidget(new ComponentName(context, (Class<?>) PlayerBigWidget.class), remoteViews);
    }
}
