package com.zatsm1ka.widgetsyou;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;

import java.util.List;

/**
 * Android shows the playing track only to apps with access to notifications.
 * The notifications themselves are never read: this class has no code for them.
 */
public class MediaService extends NotificationListenerService {
    private static MediaService running;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private MediaSessionManager manager;
    private MediaController player;
    private Bitmap cover;
    private String coverOf;

    private final MediaController.Callback changes = new MediaController.Callback() {
        @Override
        public void onPlaybackStateChanged(PlaybackState state) { soon(); }

        @Override
        public void onMetadataChanged(MediaMetadata metadata) { soon(); }

        @Override
        public void onSessionDestroyed() { choose(); }
    };

    private final MediaSessionManager.OnActiveSessionsChangedListener sessions = new MediaSessionManager.OnActiveSessionsChangedListener() {
        @Override
        public void onActiveSessionsChanged(List<MediaController> list) { choose(); }
    };

    /** Players report a change several times in a row: the widget is drawn once. */
    private final Runnable draw = new Runnable() {
        @Override
        public void run() {
            handler.removeCallbacks(this);
            if (!Widgets.any(MediaService.this, Kind.PLAYER)) return;
            Widgets.update(MediaService.this, Kind.PLAYER);
            // The progress moves only while somebody can see it.
            boolean seen = ((PowerManager) getSystemService(POWER_SERVICE)).isInteractive();
            if (seen && playing()) handler.postDelayed(this, 15000);
        }
    };

    private final BroadcastReceiver screen = new BroadcastReceiver() {
        @Override
        public void onReceive(Context c, Intent i) {
            if (playing()) soon();
        }
    };

    static boolean allowed(Context c) {
        String s = Settings.Secure.getString(c.getContentResolver(), "enabled_notification_listeners");
        if (s == null) return false;
        ComponentName me = new ComponentName(c, MediaService.class);
        for (String part : s.split(":")) if (me.equals(ComponentName.unflattenFromString(part))) return true;
        return false;
    }

    @Override
    public void onListenerConnected() {
        running = this;
        manager = (MediaSessionManager) getSystemService(MEDIA_SESSION_SERVICE);
        try {
            manager.addOnActiveSessionsChangedListener(sessions, new ComponentName(this, MediaService.class));
            registerReceiver(screen, new IntentFilter(Intent.ACTION_SCREEN_ON));
        } catch (RuntimeException e) {
            return;
        }
        choose();
    }

    @Override
    public void onDestroy() {
        running = null;
        handler.removeCallbacksAndMessages(null);
        if (player != null) player.unregisterCallback(changes);
        player = null;
        try {
            if (manager != null) manager.removeOnActiveSessionsChangedListener(sessions);
            unregisterReceiver(screen);
        } catch (RuntimeException ignored) {
        }
        Widgets.update(this, Kind.PLAYER);
        super.onDestroy();
    }

    private void soon() {
        handler.removeCallbacks(draw);
        handler.postDelayed(draw, 250);
    }

    /** The player that plays now, otherwise the last used one. */
    private void choose() {
        MediaController next = null;
        try {
            for (MediaController m : manager.getActiveSessions(new ComponentName(this, MediaService.class))) {
                if (next == null) next = m;
                PlaybackState s = m.getPlaybackState();
                if (s != null && s.getState() == PlaybackState.STATE_PLAYING) {
                    next = m;
                    break;
                }
            }
        } catch (RuntimeException e) {
            // the access has just been taken away
        }
        if (player != null) player.unregisterCallback(changes);
        player = next;
        if (player != null) player.registerCallback(changes, handler);
        soon();
    }

    private boolean playing() {
        PlaybackState s = player == null ? null : player.getPlaybackState();
        return s != null && s.getState() == PlaybackState.STATE_PLAYING;
    }

    static PendingIntent open() {
        MediaService m = running;
        return m == null || m.player == null ? null : m.player.getSessionActivity();
    }

    static void press(Context c, int action) {
        MediaService m = running;
        if (m == null || m.player == null) return;
        MediaController.TransportControls t = m.player.getTransportControls();
        if (action == Actions.PREV) t.skipToPrevious();
        else if (action == Actions.NEXT) t.skipToNext();
        else if (m.playing()) t.pause();
        else t.play();
    }

    static void fill(Context c, Data d) {
        MediaService m = running;
        d.title = "Ничего не играет";
        d.artist = allowed(c) ? "Включи музыку" : "Нажми, чтобы дать доступ";
        MediaMetadata t = m == null || m.player == null ? null : m.player.getMetadata();
        if (t == null) return;
        String title = t.getString(MediaMetadata.METADATA_KEY_TITLE), artist = t.getString(MediaMetadata.METADATA_KEY_ARTIST);
        if (title == null && t.getDescription().getTitle() != null) title = t.getDescription().getTitle().toString();
        d.title = title == null || title.length() == 0 ? "Без названия" : title;
        d.artist = artist == null ? "" : artist;
        d.playing = m.playing();
        d.cover = m.cover(t, d.title + "\n" + d.artist);
        long length = t.getLong(MediaMetadata.METADATA_KEY_DURATION);
        PlaybackState s = m.player.getPlaybackState();
        if (s != null && length > 0) {
            long at = s.getPosition();
            if (d.playing) at += (long) ((SystemClock.elapsedRealtime() - s.getLastPositionUpdateTime()) * s.getPlaybackSpeed());
            d.progress = Math.max(0, Math.min(1, at / (float) length));
        }
    }

    private Bitmap cover(MediaMetadata t, String key) {
        if (cover != null && key.equals(coverOf)) return cover;
        Bitmap b = t.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
        if (b == null) b = t.getBitmap(MediaMetadata.METADATA_KEY_ART);
        if (b == null) b = t.getDescription().getIconBitmap();
        cover = null;
        if (b == null) return null;
        coverOf = key;
        float k = 400f / Math.max(b.getWidth(), b.getHeight());
        cover = k < 1 ? Bitmap.createScaledBitmap(b, Math.max(1, Math.round(b.getWidth() * k)), Math.max(1, Math.round(b.getHeight() * k)), true) : b;
        if ("HARDWARE".equals(String.valueOf(cover.getConfig()))) cover = cover.copy(Bitmap.Config.ARGB_8888, false);
        return cover;
    }
}
