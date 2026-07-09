package com.wilerhub.x;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.net.HttpURLConnection;
import java.net.URL;

public class ApiCheckWorker extends Worker {

    private final String[] serverLinks = {
            "https://oms.darkdevit.com/api/test",
            "https://pp.darkdevit.com/api/test",
            "https://src.megadealswholesale.com/api/test",
            "https://stockapi.maskamode.com/api/test"
    };

    public ApiCheckWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        StringBuilder failedServers = new StringBuilder();
        boolean anyFail = false;

        for (String urlString : serverLinks) {
            try {

                System.out.println("Checking --- " + urlString);

                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                connection.connect();

                int responseCode = connection.getResponseCode();
                if (responseCode != 200) {

                    System.out.println("FAILED  --------- " + urlString + "---------------");

                    anyFail = true;
                    failedServers.append(urlString).append(" (Code: ").append(responseCode).append(")\n  || \n");
                }
                connection.disconnect();
            } catch (Exception e) {
                anyFail = true;
                failedServers.append(urlString).append(" (Unreachable)\n");


            }
        }

        if (anyFail) {
            sendNotification("Server Alert!", "Failed:\n" + failedServers);

            Data outputData = new Data.Builder()
                    .putString("error_log", failedServers.toString())
                    .build();
            return Result.failure(outputData);
        }

        return Result.success();
    }

    private void sendNotification(String title, String message) {
        NotificationManager notificationManager = (NotificationManager)
                getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);
        String channelId = "server_alerts";

        // 1. Create the Channel (Required for Android 8.0+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId, "Server Alerts", NotificationManager.IMPORTANCE_HIGH);
            notificationManager.createNotificationChannel(channel);
        }

        // 2. Build the Notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(getApplicationContext(), channelId)
                .setSmallIcon(android.R.drawable.stat_notify_error) // Use a standard error icon
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message)) // Show full list of failed URLs
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        // 3. Push it
        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }

}
