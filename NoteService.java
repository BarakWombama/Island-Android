package com.example.island;

import android.app.KeyguardManager;
import android.app.Notification;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

public class NoteService extends NotificationListenerService {
    @Override public void onNotificationPosted(StatusBarNotification s) {
        Notification n = s.getNotification();
        if (IslandService.instance == null || s.isOngoing()
                || (n.flags & Notification.FLAG_GROUP_SUMMARY) != 0
                || n.visibility == Notification.VISIBILITY_SECRET
                || getSystemService(KeyguardManager.class).isKeyguardLocked()) return;
        CharSequence title = n.extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence text = n.extras.getCharSequence(Notification.EXTRA_TEXT);
        if (title != null) IslandService.instance.showNote(title + (text == null ? "" : "\n" + text));
    }
}
