package com.example.tabsms;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Telephony;
import android.telephony.SmsMessage;

public class SmsDeliverReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "tabsms_messages";
    @Override public void onReceive(Context context, Intent intent) {
        if (!Telephony.Sms.Intents.SMS_DELIVER_ACTION.equals(intent.getAction())) return;
        SmsMessage[] messages = Telephony.Sms.Intents.getMessagesFromIntent(intent);
        if (messages == null || messages.length == 0) return;
        StringBuilder body = new StringBuilder();
        String address = messages[0].getOriginatingAddress();
        long timestamp = messages[0].getTimestampMillis();
        for (SmsMessage sms : messages) { if (sms != null) body.append(sms.getMessageBody()); }
        ContentValues values = new ContentValues();
        values.put("address", address); values.put("body", body.toString()); values.put("date", timestamp);
        values.put("date_sent", timestamp); values.put("read", 0); values.put("seen", 0); values.put("type", 1);
        try { context.getContentResolver().insert(Uri.parse("content://sms/inbox"), values); }
        catch (Exception ignored) { }
        notifyUser(context, address, body.toString());
    }

    private void notifyUser(Context context, String sender, String body) {
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(new NotificationChannel(CHANNEL_ID, "SMS messages", NotificationManager.IMPORTANCE_HIGH));
        Intent open = new Intent(context, ComposeActivity.class);
        open.putExtra("phone", sender == null ? "" : sender);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pending = PendingIntent.getActivity(context, (int) System.currentTimeMillis(), open, flags);
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(context, CHANNEL_ID) : new Notification.Builder(context);
        Notification notification = builder.setSmallIcon(android.R.drawable.sym_action_chat)
                .setContentTitle(sender == null ? "New message" : sender)
                .setContentText(body)
                .setStyle(new Notification.BigTextStyle().bigText(body))
                .setAutoCancel(true).setContentIntent(pending).build();
        manager.notify((int) (System.currentTimeMillis() & 0x7fffffff), notification);
    }
}
