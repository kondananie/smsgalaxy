package com.example.tabsms;
import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;
public class SmsSentReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        boolean ok = getResultCode() == android.app.Activity.RESULT_OK;
        if (ok && intent.getBooleanExtra("save_message", false)) {
            ContentValues values = new ContentValues();
            values.put("address", intent.getStringExtra("address"));
            values.put("body", intent.getStringExtra("body"));
            values.put("date", System.currentTimeMillis());
            values.put("date_sent", System.currentTimeMillis());
            values.put("read", 1); values.put("seen", 1); values.put("type", 2);
            try { context.getContentResolver().insert(Uri.parse("content://sms/sent"), values); } catch (Exception ignored) { }
        }
        String result = ok ? "SMS sent successfully." : "SMS sending failed. Check signal, SIM and airtime.";
        Toast.makeText(context, result, Toast.LENGTH_LONG).show();
    }
}
