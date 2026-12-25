package com.example.tabsms;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

/**
 * Declares the WAP_PUSH_DELIVER endpoint required for default SMS-app
 * eligibility on Android. MMS parsing and downloading are not implemented
 * in this SMS-only starter release.
 */
public class MmsWapPushReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Toast.makeText(context,
                "MMS is not supported in this version of Tab SMS.",
                Toast.LENGTH_LONG).show();
    }
}
