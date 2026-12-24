package com.shi001.poleposition;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.RingtoneManager;

// Pomodoro ve geri sayım bitişini uygulama arkadayken bildirir
public class Alarm extends BroadcastReceiver {
    static final int KIMLIK = 1;

    static PendingIntent niyet(Context c, String baslik, boolean sesli) {
        Intent i = new Intent(c, Alarm.class);
        i.putExtra("baslik", baslik);
        i.putExtra("sesli", sesli);
        return PendingIntent.getBroadcast(c, KIMLIK, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static PendingIntent ac(Context c) {
        return PendingIntent.getActivity(c, 0, c.getPackageManager().getLaunchIntentForPackage(c.getPackageName()),
                PendingIntent.FLAG_IMMUTABLE);
    }

    // an <= 0 ise kurulu alarm iptal edilir
    static void kur(Context c, long an, String baslik, boolean sesli) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        PendingIntent p = niyet(c, baslik, sesli);
        if (an <= 0) {
            am.cancel(p);
            return;
        }
        try {
            am.setAlarmClock(new AlarmManager.AlarmClockInfo(an, ac(c)), p);
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, an, p);
        }
    }

    @Override
    public void onReceive(Context c, Intent i) {
        // Uygulama ekrandaysa uyarıyı sayfa kendisi verir
        if (MainActivity.onde) return;
        boolean sesli = i.getBooleanExtra("sesli", true);
        String kanal = sesli ? "sayac_sesli" : "sayac_sessiz";
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        NotificationChannel k = new NotificationChannel(kanal, sesli ? "Sayaç bitişi" : "Sayaç bitişi (sessiz)",
                sesli ? NotificationManager.IMPORTANCE_HIGH : NotificationManager.IMPORTANCE_LOW);
        if (sesli) {
            k.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                    new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
            k.enableVibration(true);
            k.setVibrationPattern(new long[]{0, 300, 150, 300, 150, 300});
        }
        nm.createNotificationChannel(k);
        nm.notify(KIMLIK, new Notification.Builder(c, kanal)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(i.getStringExtra("baslik"))
                .setContentText("Pole Position")
                .setCategory(Notification.CATEGORY_ALARM)
                .setContentIntent(ac(c))
                .setAutoCancel(true)
                .build());
    }
}
