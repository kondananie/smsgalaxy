package com.example.tabsms;
import android.app.Service;
import android.content.Intent;
import android.net.Uri;
import android.os.IBinder;
public class RespondViaMessageService extends Service {
    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        Uri data = intent == null ? null : intent.getData();
        Intent compose = new Intent(this, ComposeActivity.class);
        compose.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (data != null) compose.putExtra("phone", data.getSchemeSpecificPart());
        startActivity(compose);
        stopSelf(startId);
        return START_NOT_STICKY;
    }
    @Override public IBinder onBind(Intent intent) { return null; }
}
