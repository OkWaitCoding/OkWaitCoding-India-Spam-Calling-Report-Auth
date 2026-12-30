package com.spamreporter;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.telecom.Call;
import android.telecom.CallScreeningService;

public class ScreeningService extends CallScreeningService {
    @Override
    public void onScreenCall(Call.Details details) {
        CallResponse.Builder response = new CallResponse.Builder();
        boolean incoming = details.getCallDirection() == Call.Details.DIRECTION_INCOMING;
        String number = details.getHandle() == null ? null
                : Complaint.normalise(details.getHandle().getSchemeSpecificPart());

        if (incoming && number != null && Store.blocked(this).contains(number)) {
            response.setDisallowCall(true).setRejectCall(true);
            respondToCall(details, response.build());
            return;
        }
        // Answer Android first; it allows only a few seconds.
        respondToCall(details, response.build());
        if (incoming && number != null) {
            long now = System.currentTimeMillis();
            Store.addCall(this, number, now);
            notifyUser(number, now);
        }
    }

    private void notifyUser(String number, long time) {
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(
                "calls", "Unknown callers", NotificationManager.IMPORTANCE_DEFAULT));
        Intent i = new Intent(this, ReportActivity.class)
                .putExtra("number", number).putExtra("time", time)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent pi = PendingIntent.getActivity(this, number.hashCode(), i,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        nm.notify(number.hashCode(), new Notification.Builder(this, "calls")
                .setSmallIcon(android.R.drawable.ic_menu_call)
                .setContentTitle("Call from " + number)
                .setContentText("Spam? Tap to block and report")
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build());
    }
}
