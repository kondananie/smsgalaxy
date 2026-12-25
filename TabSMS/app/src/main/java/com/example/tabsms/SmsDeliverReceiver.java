package com.example.tabsms;

import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.provider.Telephony;
import android.telephony.SmsMessage;
import android.os.Bundle;

public class SmsDeliverReceiver extends BroadcastReceiver {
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
    }
}
