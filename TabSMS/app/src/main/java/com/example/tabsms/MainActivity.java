package com.example.tabsms;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Telephony;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import android.widget.Toast;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

public class MainActivity extends Activity {
    private static final int REQ_PERMS = 100;
    private ListView list;
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildUi();
        requestRequiredPermissions();
    }

    @Override protected void onResume() {
        super.onResume();
        if (hasSmsPermissions()) refreshInbox();
        updateDefaultStatus();
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16, 16, 16, 16);
        root.setBackgroundColor(0xFFF5F7FA);

        TextView title = new TextView(this);
        title.setText("Tab SMS"); title.setTextSize(26); title.setTextColor(0xFF12345A);
        title.setPadding(4, 4, 4, 12);
        root.addView(title);

        status = new TextView(this); status.setTextSize(13); status.setPadding(4, 4, 4, 10);
        root.addView(status);

        Button compose = new Button(this); compose.setText("Compose new message");
        compose.setOnClickListener(v -> startActivity(new Intent(this, ComposeActivity.class)));
        root.addView(compose);

        list = new ListView(this);
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
    }

    private void requestRequiredPermissions() {
        String[] permissions = { Manifest.permission.SEND_SMS, Manifest.permission.RECEIVE_SMS,
                Manifest.permission.READ_SMS, Manifest.permission.READ_CONTACTS };
        ArrayList<String> missing = new ArrayList<>();
        for (String p : permissions) if (checkSelfPermission(p) != PackageManager.PERMISSION_GRANTED) missing.add(p);
        if (!missing.isEmpty()) requestPermissions(missing.toArray(new String[0]), REQ_PERMS);
        else requestDefaultSmsApp();
    }

    private boolean hasSmsPermissions() {
        return checkSelfPermission(Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED
                && checkSelfPermission(Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
                && checkSelfPermission(Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED;
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == REQ_PERMS) {
            if (hasSmsPermissions()) requestDefaultSmsApp();
            else new AlertDialog.Builder(this).setTitle("Permissions required")
                    .setMessage("Tab SMS needs SMS permissions to send, receive and display messages.")
                    .setPositiveButton("OK", (d, w) -> requestRequiredPermissions()).show();
        }
    }

    private void requestDefaultSmsApp() {
        if (Build.VERSION.SDK_INT >= 19 && !getPackageName().equals(Telephony.Sms.getDefaultSmsPackage(this))) {
            Intent intent = new Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT);
            intent.putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, getPackageName());
            try { startActivity(intent); } catch (Exception e) { Toast.makeText(this, "Set Tab SMS as the default SMS app in Android settings.", Toast.LENGTH_LONG).show(); }
        }
    }

    private void updateDefaultStatus() {
        boolean isDefault = Build.VERSION.SDK_INT < 19 || getPackageName().equals(Telephony.Sms.getDefaultSmsPackage(this));
        status.setText(isDefault ? "Default SMS app • Messages on this device" : "Please make Tab SMS your default SMS application to receive and manage SMS.");
    }

    private void refreshInbox() {
        ArrayList<HashMap<String,String>> rows = new ArrayList<>();
        Uri uri = Uri.parse("content://sms");
        Cursor c = null;
        try {
            c = getContentResolver().query(uri, new String[]{"_id", "address", "body", "date", "type", "read"}, null, null, "date DESC");
            if (c != null) while (c.moveToNext()) {
                String address = c.getString(1); String body = c.getString(2);
                long date = c.getLong(3); int type = c.getInt(4);
                HashMap<String,String> row = new HashMap<>();
                row.put("title", (type == 2 ? "To: " : "From: ") + (address == null ? "Unknown" : address));
                row.put("body", body == null ? "" : body);
                row.put("date", DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(new Date(date)));
                rows.add(row);
            }
        } catch (SecurityException e) {
            Toast.makeText(this, "SMS access is not available. Set this app as default SMS app.", Toast.LENGTH_LONG).show();
        } finally { if (c != null) c.close(); }

        SimpleAdapter adapter = new SimpleAdapter(this, rows, android.R.layout.simple_list_item_2,
                new String[]{"title", "body"}, new int[]{android.R.id.text1, android.R.id.text2});
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> {
            HashMap<String,String> item = rows.get(position);
            Intent i = new Intent(this, ComposeActivity.class);
            String title = item.get("title");
            if (title.startsWith("From: ")) i.putExtra("phone", title.substring(6));
            else i.putExtra("phone", title.substring(4));
            startActivity(i);
        });
    }
}
