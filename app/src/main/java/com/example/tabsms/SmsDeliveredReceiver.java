package com.example.tabsms;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;
public class SmsDeliveredReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (getResultCode() == android.app.Activity.RESULT_OK) Toast.makeText(context, "SMS delivery confirmed by network.", Toast.LENGTH_SHORT).show();
    }
}
