package com.vkontakte.android;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Bundle;
import android.support.v4.view.ViewCompat;
import android.widget.RemoteViews;
import com.vkontakte.android.cache.AlbumArtRetriever;

/* JADX INFO: loaded from: classes.dex */
public class PlayerWidget extends AppWidgetProvider {
    @Override // android.appwidget.AppWidgetProvider
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        update(context, appWidgetManager);
    }

    public static void update(Context context, AppWidgetManager awm) {
        RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.widget_player);
        Intent playpause = new Intent(context, (Class<?>) AudioPlayerService.class);
        playpause.setAction("PlayPause");
        playpause.putExtra("action", 3);
        PendingIntent pendingPlaypause = PendingIntent.getService(context, 0, playpause, 0);
        remoteViews.setOnClickPendingIntent(R.id.w_player_play_pause, pendingPlaypause);
        Intent nextTrack = new Intent(context, (Class<?>) AudioPlayerService.class);
        nextTrack.setAction("Next");
        nextTrack.putExtra("action", 5);
        PendingIntent pendingNextTrack = PendingIntent.getService(context, 0, nextTrack, 0);
        remoteViews.setOnClickPendingIntent(R.id.w_player_next, pendingNextTrack);
        Intent prevTrack = new Intent(context, (Class<?>) AudioPlayerService.class);
        prevTrack.setAction("Prev");
        prevTrack.putExtra("action", 6);
        PendingIntent pendingPrevTrack = PendingIntent.getService(context, 0, prevTrack, 0);
        remoteViews.setOnClickPendingIntent(R.id.w_player_prev, pendingPrevTrack);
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
                remoteViews.setOnClickPendingIntent(R.id.w_player_title_wrap, pendingShowPlayer);
                remoteViews.setTextViewText(R.id.w_player_artist, f.artist + " - ");
                remoteViews.setTextViewText(R.id.w_player_title, f.title);
                Bitmap cover = AlbumArtRetriever.getCoverImage(f.aid, f.oid, 0);
                if (cover != null) {
                    Bitmap cv = Bitmap.createBitmap(200, 200, Bitmap.Config.ARGB_8888);
                    Canvas c = new Canvas(cv);
                    Paint paint = new Paint();
                    paint.setFilterBitmap(true);
                    c.drawBitmap(cover, (Rect) null, new Rect(0, 0, c.getWidth(), c.getHeight()), paint);
                    remoteViews.setImageViewBitmap(R.id.w_player_cover, cv);
                    try {
                        Bitmap bl = AlbumArtRetriever.getCoverImage(f.aid, f.oid, 2).copy(Bitmap.Config.ARGB_8888, true);
                        int[] pixels = new int[bl.getWidth() * bl.getHeight()];
                        bl.getPixels(pixels, 0, bl.getWidth(), 0, 0, bl.getWidth(), bl.getHeight());
                        for (int i = 0; i < pixels.length; i++) {
                            pixels[i] = (pixels[i] & ViewCompat.MEASURED_SIZE_MASK) | (-1291845632);
                        }
                        bl.setPixels(pixels, 0, bl.getWidth(), 0, 0, bl.getWidth(), bl.getHeight());
                        remoteViews.setImageViewBitmap(R.id.w_player_bg, bl);
                    } catch (Exception e) {
                    }
                } else {
                    remoteViews.setImageViewResource(R.id.w_player_cover, R.drawable.awidget_small_placeholder);
                    remoteViews.setImageViewResource(R.id.w_player_bg, R.drawable.transparent);
                }
            }
            remoteViews.setBoolean(R.id.w_player_artist, "setSingleLine", true);
            remoteViews.setImageViewResource(R.id.w_player_play_pause, AudioPlayerService.sharedInstance.isPlaying() ? R.drawable.ic_audio_panel_pause : R.drawable.ic_audio_panel_play);
            remoteViews.setViewVisibility(R.id.w_player_btns_wrap, 0);
        } else {
            remoteViews.setTextViewText(R.id.w_player_title, "");
            remoteViews.setTextViewText(R.id.w_player_artist, context.getResources().getString(R.string.audio_widget_inactive));
            remoteViews.setBoolean(R.id.w_player_artist, "setSingleLine", false);
            remoteViews.setOnClickPendingIntent(R.id.w_player_wrap, appPending);
            remoteViews.setViewVisibility(R.id.w_player_btns_wrap, 8);
            remoteViews.setImageViewResource(R.id.w_player_cover, R.drawable.awidget_small_placeholder);
            remoteViews.setImageViewResource(R.id.w_player_bg, R.drawable.transparent);
        }
        awm.updateAppWidget(new ComponentName(context, (Class<?>) PlayerWidget.class), remoteViews);
    }
}
