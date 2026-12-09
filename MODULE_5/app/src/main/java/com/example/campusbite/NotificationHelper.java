
package com.example.campusbite;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

public class NotificationHelper {

    private static final String CHANNEL_ID = "campusbite_orders";
    private static final String TAG = "CampusBiteNotification";

    // Create notification channel
    public static void createNotificationChannel(Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Order Notifications",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription(
                    "Notifications about CampusBite orders"
            );

            channel.enableVibration(true);

            NotificationManager manager =
                    context.getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
                Log.d(TAG, "Notification channel created");
            }
        }
    }

    // Check notification permission
    public static boolean hasNotificationPermission(Context context) {

        if (Build.VERSION.SDK_INT >= 33) {

            return ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED;
        }

        return true;
    }

    // Common notification method
    @SuppressLint("MissingPermission")
    private static void showNotification(
            Context context,
            String title,
            String message,
            int notificationId) {

        createNotificationChannel(context);

        if (!hasNotificationPermission(context)) {
            Log.e(TAG, "Notification permission not granted");
            return;
        }

        if (!NotificationManagerCompat.from(context)
                .areNotificationsEnabled()) {

            Log.e(TAG, "Notifications are disabled");
            return;
        }

        try {

            Intent intent = new Intent(context, MainActivity.class);

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TOP
            );

            PendingIntent pendingIntent = PendingIntent.getActivity(
                    context,
                    notificationId,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT |
                            PendingIntent.FLAG_IMMUTABLE
            );

            NotificationCompat.Builder builder =
                    new NotificationCompat.Builder(context, CHANNEL_ID)

                            .setSmallIcon(R.drawable.ic_launcher_foreground)

                            .setContentTitle(title)

                            .setContentText(message)

                            .setStyle(
                                    new NotificationCompat.BigTextStyle()
                                            .bigText(message)
                            )

                            .setPriority(
                                    NotificationCompat.PRIORITY_HIGH
                            )

                            .setCategory(
                                    NotificationCompat.CATEGORY_STATUS
                            )

                            .setAutoCancel(true)

                            .setContentIntent(pendingIntent);

            NotificationManagerCompat.from(context)
                    .notify(notificationId, builder.build());

            Log.d(TAG, "Notification posted: " + title);

        } catch (SecurityException e) {

            Log.e(TAG, "Notification security error", e);

        } catch (Exception e) {

            Log.e(TAG, "Notification error", e);
        }
    }

    // Order confirmation notification
    public static void showOrderNotification(
            Context context,
            String orderId,
            int amount) {

        String message =
                "Your order " + orderId +
                        " has been placed successfully.\n" +
                        "Order Amount: ₹" + amount +
                        "\nThank you for ordering with CampusBite!";

        showNotification(
                context,
                "CampusBite - Order Confirmed!",
                message,
                1001
        );
    }

    // Order preparation notification
    public static void showPreparingNotification(
            Context context,
            String orderId) {

        String message =
                "Your order " + orderId +
                        " is now being prepared. Please wait!";

        showNotification(
                context,
                "CampusBite - Preparing Your Order",
                message,
                1002
        );
    }

    // Order ready notification
    public static void showReadyNotification(
            Context context,
            String orderId) {

        String message =
                "Your order " + orderId +
                        " is ready for pickup. Enjoy your meal!";

        showNotification(
                context,
                "CampusBite - Order Ready!",
                message,
                1003
        );
    }
}
