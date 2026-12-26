package com.shi001.poleposition;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;

public class StudyNotificationService extends Service {
    private static final String CHANNEL = "study_timer_ongoing";
    private static final int NOTIFICATION_ID = 2;
    private static final String PREFS = "study_notification";
    private static final String ACTIVE = "active";
    private static final String TITLE = "title";
    private static final String BREAK = "break";
    private static final String STARTED_AT = "started_at";

    @Override
    public void onCreate() {
        super.onCreate();
        NotificationChannel channel = new NotificationChannel(
                CHANNEL, "Çalışma sayacı", NotificationManager.IMPORTANCE_LOW);
        channel.setDescription("Sayaç çalışırken görünen sabit bildirim");
        channel.setShowBadge(false);
        getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        if (intent != null && "stop".equals(intent.getAction())) {
            prefs.edit().putBoolean(ACTIVE, false).apply();
            stopForeground(STOP_FOREGROUND_REMOVE);
            stopSelf();
            return START_NOT_STICKY;
        }

        if (intent != null) {
            String title = intent.getStringExtra("ders");
            boolean isBreak = intent.getBooleanExtra("mola", false);
            long elapsed = Math.max(0L, intent.getLongExtra("gecen_ms", 0L));
            prefs.edit()
                    .putBoolean(ACTIVE, true)
                    .putString(TITLE, title == null || title.trim().isEmpty() ? "Çalışma" : title)
                    .putBoolean(BREAK, isBreak)
                    .putLong(STARTED_AT, System.currentTimeMillis() - elapsed)
                    .apply();
        } else if (!prefs.getBoolean(ACTIVE, false)) {
            stopSelf();
            return START_NOT_STICKY;
        }

        String title = prefs.getString(TITLE, "Çalışma");
        boolean isBreak = prefs.getBoolean(BREAK, false);
        long startedAt = prefs.getLong(STARTED_AT, System.currentTimeMillis());
        Notification notification = buildNotification(title, isBreak, startedAt);
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
        return START_STICKY;
    }

    private Notification buildNotification(String title, boolean isBreak, long startedAt) {
        Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
        PendingIntent contentIntent = launch == null ? null : PendingIntent.getActivity(
                this, 0, launch, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        String heading = isBreak ? "Mola devam ediyor" : "Çalışma devam ediyor";
        String detail = isBreak ? "Mola" : title;
        Notification.Builder builder = new Notification.Builder(this, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(heading)
                .setContentText(detail + " · Pole Position")
                .setCategory(Notification.CATEGORY_SERVICE)
                .setVisibility(Notification.VISIBILITY_PRIVATE)
                .setWhen(startedAt)
                .setUsesChronometer(true)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(true)
                .setPriority(Notification.PRIORITY_LOW);
        if (contentIntent != null) builder.setContentIntent(contentIntent);
        return builder.build();
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        super.onTaskRemoved(rootIntent);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
