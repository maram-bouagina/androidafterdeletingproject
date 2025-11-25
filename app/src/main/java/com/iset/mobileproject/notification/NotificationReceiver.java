package com.iset.mobileproject.notification;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.iset.mobileproject.ChildDetailActivity;
import com.iset.mobileproject.R;

public class NotificationReceiver extends BroadcastReceiver {
    public static final String CHANNEL_ID = "kidhealth_notifications";

    @Override
    public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra("title");
        String text = intent.getStringExtra("text");
        long childId = intent.getLongExtra("childId", 0);

        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "KidHealth Notifications", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Reminders for vaccines and visits");
            channel.enableLights(true);
            channel.setLightColor(Color.BLUE);
            nm.createNotificationChannel(channel);
        }

        Intent activityIntent = new Intent(context, ChildDetailActivity.class);
        activityIntent.putExtra(ChildDetailActivity.EXTRA_ENFANT_ID, childId);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, activityIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(text)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        nm.notify((int) System.currentTimeMillis(), builder.build());
    }
}
