package com.example.island;

import android.accessibilityservice.AccessibilityService;
import android.app.AlarmManager;
import android.content.ComponentName;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.RingtoneManager;
import android.media.Ringtone;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class IslandService extends AccessibilityService {
    static IslandService instance;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private WindowManager wm;
    private WindowManager.LayoutParams lp;
    private LinearLayout island, controls;
    private TextView label;
    private Button play;
    private boolean expanded;
    private int accent = 0xff917cff;
    private TextView clock;
    private String note;
    private long timerEnd;
    private Ringtone ring;
    private final AlarmManager.OnAlarmListener alarm = this::timerDone;
    private final Runnable clearNote = () -> { note = null; refresh(); };
    private final Runnable tick = new Runnable() {
        @Override public void run() { refresh(); handler.postDelayed(this, 500); }
    };

    @Override protected void onServiceConnected() {
        instance = this;
        wm = getSystemService(WindowManager.class);
        island = new LinearLayout(this);
        island.setOrientation(LinearLayout.VERTICAL);
        island.setGravity(Gravity.CENTER);
        island.setPadding(dp(12), dp(4), dp(12), dp(4));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.BLACK); bg.setStroke(dp(1), accent);
        bg.setCornerRadius(dp(24));
        island.setBackground(bg);
        label = new TextView(this);
        label.setTextColor(Color.WHITE);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(3);
        label.setEllipsize(TextUtils.TruncateAt.END);
        island.addView(label);
        clock = new TextView(this); clock.setTextColor(0xffc9c5dc); clock.setTextSize(10); clock.setGravity(Gravity.CENTER); island.addView(clock);
        controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        button("⏮", v -> { MediaController m = media(); if (m != null) m.getTransportControls().skipToPrevious(); });
        play = button("⏯", v -> {
            MediaController m = media();
            if (m == null) return;
            if (playing(m)) m.getTransportControls().pause(); else m.getTransportControls().play();
        });
        button("⏭", v -> { MediaController m = media(); if (m != null) m.getTransportControls().skipToNext(); });
        island.addView(controls);
        island.setOnClickListener(v -> {
            if (ring != null) stopRing(); else expanded = !expanded;
            refresh();
        });
        island.setOnLongClickListener(v -> { cancelTimer(); return true; });
        lp = new WindowManager.LayoutParams(dp(110), WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        lp.y = dp(0); // centered at the top to sit over the Galaxy S20 FE camera cutout
        lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        wm.addView(island, lp);
        handler.post(tick);
    }

    private Button button(String text, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setBackgroundColor(Color.TRANSPARENT);
        b.setOnClickListener(click);
        controls.addView(b, new LinearLayout.LayoutParams(dp(64), dp(48)));
        return b;
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private MediaController media() {
        try {
            List<MediaController> list = getSystemService(MediaSessionManager.class)
                    .getActiveSessions(new ComponentName(this, NoteService.class));
            for (MediaController m : list) if (playing(m)) return m;
            return list.isEmpty() ? null : list.get(0);
        } catch (SecurityException e) { return null; } // notification access is off
    }

    private boolean playing(MediaController m) {
        PlaybackState s = m.getPlaybackState();
        return s != null && s.getState() == PlaybackState.STATE_PLAYING;
    }

    void showNote(String text) {
        note = text;
        handler.removeCallbacks(clearNote);
        handler.postDelayed(clearNote, 5000);
        refresh();
    }

    void startTimer(int minutes) {
        cancelTimer();
        timerEnd = SystemClock.elapsedRealtime() + minutes * 60000L;
        AlarmManager am = getSystemService(AlarmManager.class);
        if (android.os.Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) {
            am.setExact(AlarmManager.ELAPSED_REALTIME_WAKEUP, timerEnd, "island-timer", alarm, handler);
        } else {
            // Keep the timer functional if exact-alarm access has not been granted.
            am.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, timerEnd, "island-timer", alarm, handler);
        }
    }

    void setAccent(int color) { accent = color; refresh(); }

    private void cancelTimer() {
        getSystemService(AlarmManager.class).cancel(alarm);
        timerEnd = 0;
        stopRing();
    }

    private void timerDone() {
        timerEnd = 0;
        ring = RingtoneManager.getRingtone(this, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM));
        if (ring != null) ring.play();
        refresh();
    }

    private void stopRing() { if (ring != null) ring.stop(); ring = null; }

    private String clockText() {
        return new SimpleDateFormat("h:mm", Locale.getDefault()).format(new Date());
    }

    private void refresh() {
        if (island == null) return;
        MediaController m = media();
        long left = Math.max(0, (timerEnd - SystemClock.elapsedRealtime() + 999) / 1000);
        String time = timerEnd > 0 ? String.format("%d:%02d", left / 60, left % 60) : "";
        String song = "";
        if (m != null && m.getMetadata() != null) {
            String t = m.getMetadata().getString(MediaMetadata.METADATA_KEY_TITLE);
            if (t != null) song = t;
        }
        String text;
        if (ring != null) text = "Time’s up! Tap to stop";
        else if (note != null) text = note;
        else if (expanded) text = (song + "\n" + (time.isEmpty() ? clockText() : time)).trim();
        else text = !time.isEmpty() ? time : (m != null && playing(m) ? "♫" : clockText());
        boolean big = ring != null || note != null || expanded;
        label.setText(text);
        clock.setText(new java.text.SimpleDateFormat("EEE  h:mm", java.util.Locale.getDefault()).format(new java.util.Date()));
        clock.setVisibility(expanded ? View.VISIBLE : View.GONE);
        controls.setVisibility(expanded && note == null && m != null ? View.VISIBLE : View.GONE);
        if (m != null) play.setText(playing(m) ? "⏸" : "▶");
        int width = dp(big ? 320 : 110);
        island.setMinimumHeight(dp(32));
        if (lp.width != width) { lp.width = width; wm.updateViewLayout(island, lp); }
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) { }
    @Override public void onInterrupt() { }

    @Override public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        cancelTimer();
        if (island != null) wm.removeView(island);
        instance = null;
        super.onDestroy();
    }
}
