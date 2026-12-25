package com.example.tabsms;

import android.Manifest;
import android.app.Activity;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.telephony.SubscriptionManager;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import java.util.ArrayList;

public class ComposeActivity extends Activity {
    private EditText number, message;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(18,18,18,18);
        number = new EditText(this); number.setHint("Recipient phone number"); number.setInputType(3);
        String preset = getIntent().getStringExtra("phone");
        if (preset == null && getIntent().getData() != null) preset = getIntent().getData().getSchemeSpecificPart();
        if (preset != null) number.setText(preset);
        root.addView(number);
        message = new EditText(this); message.setHint("Type your SMS message"); message.setMinLines(5); message.setGravity(48);
        if (getIntent().hasExtra(Intent.EXTRA_TEXT)) message.setText(getIntent().getStringExtra(Intent.EXTRA_TEXT));
        root.addView(message, new LinearLayout.LayoutParams(-1, 0, 1));
        Button send = new Button(this); send.setText("Send SMS"); send.setOnClickListener(v -> sendSms()); root.addView(send);
        setContentView(root);
    }

    private void sendSms() {
        String destination = number.getText().toString().trim();
        String text = message.getText().toString();
        if (TextUtils.isEmpty(destination) || TextUtils.isEmpty(text)) { Toast.makeText(this, "Enter a phone number and message.", Toast.LENGTH_SHORT).show(); return; }
        if (checkSelfPermission(Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) { Toast.makeText(this, "SMS permission has not been granted.", Toast.LENGTH_LONG).show(); return; }
        try {
            SmsManager manager = SmsManager.getDefault();
            ArrayList<String> parts = manager.divideMessage(text);
            ArrayList<PendingIntent> sent = new ArrayList<>();
            ArrayList<PendingIntent> delivered = new ArrayList<>();
            for (int i=0; i<parts.size(); i++) {
                Intent s = new Intent(this, SmsSentReceiver.class);
                s.putExtra("address", destination);
                s.putExtra("body", text);
                s.putExtra("save_message", i == 0);
                Intent d = new Intent(this, SmsDeliveredReceiver.class);
                sent.add(PendingIntent.getBroadcast(this, 2000+i, s, PendingIntent.FLAG_UPDATE_CURRENT));
                delivered.add(PendingIntent.getBroadcast(this, 3000+i, d, PendingIntent.FLAG_UPDATE_CURRENT));
            }
            manager.sendMultipartTextMessage(destination, null, parts, sent, delivered);
            Toast.makeText(this, "SMS submitted to the mobile network.", Toast.LENGTH_LONG).show();
            finish();
        } catch (Exception e) { Toast.makeText(this, "Could not send SMS: " + e.getMessage(), Toast.LENGTH_LONG).show(); }
    }
}
