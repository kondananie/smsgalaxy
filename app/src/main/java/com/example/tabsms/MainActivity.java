package com.example.tabsms;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Telephony;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int REQ_PERMS = 100;
    private LinearLayout root, listContainer;
    private EditText search;
    private TextView allTab, unreadTab, status;
    private final ArrayList<Conversation> conversations = new ArrayList<>();
    private boolean unreadOnly = false;
    private boolean dark = false;
    private int bg, surface, ink, muted, line, accent;

    private static class Conversation {
        String address, name, body;
        long date;
        int unread;
        Conversation(String a, String n, String b, long d, int u) { address=a; name=n; body=b; date=d; unread=u; }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        SharedPreferences p = getSharedPreferences("tabsms", MODE_PRIVATE);
        dark = p.getBoolean("dark", false);
        colors(); buildUi(); requestRequiredPermissions();
    }

    @Override protected void onResume() {
        super.onResume();
        if (hasSmsPermissions()) refreshInbox();
        updateDefaultStatus();
    }

    private void colors() {
        bg = dark ? 0xFF101820 : 0xFFF4F6FA;
        surface = dark ? 0xFF1B2632 : Color.WHITE;
        ink = dark ? 0xFFF1F5F9 : 0xFF172334;
        muted = dark ? 0xFF9AA9B8 : 0xFF718096;
        line = dark ? 0xFF304050 : 0xFFE5EAF0;
        accent = 0xFF2563EB;
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private TextView label(String text, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(text); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t;
    }

    private void buildUi() {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(20, 18, 20, 10); root.setBackgroundColor(bg);
        LinearLayout top = new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout brand = new LinearLayout(this); brand.setOrientation(LinearLayout.VERTICAL);
        brand.addView(label("TabSMS", 28, ink, true));
        brand.addView(label("Your messages, together.", 13, muted, false));
        top.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        TextView settings = label("⚙", 25, ink, false); settings.setGravity(Gravity.CENTER); settings.setBackground(shape(surface, 40));
        settings.setPadding(14, 8, 14, 8); settings.setOnClickListener(v -> showSettings()); top.addView(settings);
        root.addView(top);

        status = label("", 12, muted, false); status.setPadding(2, 10, 2, 8); root.addView(status);
        search = new EditText(this); search.setSingleLine(true); search.setTextSize(15); search.setHint("Search names, numbers or messages");
        search.setPadding(16, 10, 16, 10); search.setBackground(shape(surface, 16)); search.setCompoundDrawablePadding(8);
        root.addView(search, new LinearLayout.LayoutParams(-1, 50));
        LinearLayout tabs = new LinearLayout(this); tabs.setPadding(0, 14, 0, 12);
        allTab = label("All messages", 14, Color.WHITE, true); unreadTab = label("Unread", 14, muted, true);
        allTab.setGravity(Gravity.CENTER); unreadTab.setGravity(Gravity.CENTER); allTab.setPadding(18, 10, 18, 10); unreadTab.setPadding(18, 10, 18, 10);
        allTab.setBackground(shape(accent, 30)); unreadTab.setBackground(shape(surface, 30));
        allTab.setOnClickListener(v -> setFilter(false)); unreadTab.setOnClickListener(v -> setFilter(true));
        tabs.addView(allTab); LinearLayout.LayoutParams up = new LinearLayout.LayoutParams(-2, -2); up.leftMargin=8; tabs.addView(unreadTab, up); root.addView(tabs);

        ScrollView scroll = new ScrollView(this); listContainer = new LinearLayout(this); listContainer.setOrientation(LinearLayout.VERTICAL); scroll.addView(listContainer);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        TextView compose = label("＋   New message", 16, Color.WHITE, true); compose.setGravity(Gravity.CENTER); compose.setBackground(shape(accent, 30)); compose.setPadding(18, 15, 18, 15);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2); cp.topMargin=10; cp.bottomMargin=6; root.addView(compose, cp);
        compose.setOnClickListener(v -> startActivity(new Intent(this, ComposeActivity.class)));
        setContentView(root);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s,int st,int c,int a){} public void onTextChanged(CharSequence s,int st,int before,int count){ renderList(); } public void afterTextChanged(Editable e){}
        });
    }

    private void setFilter(boolean unread) {
        unreadOnly = unread;
        allTab.setTextColor(unread ? muted : Color.WHITE); allTab.setBackground(shape(unread ? surface : accent, 30));
        unreadTab.setTextColor(unread ? Color.WHITE : muted); unreadTab.setBackground(shape(unread ? accent : surface, 30));
        renderList();
    }

    private void requestRequiredPermissions() {
        String[] permissions = {Manifest.permission.SEND_SMS, Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS, Manifest.permission.READ_CONTACTS};
        ArrayList<String> missing = new ArrayList<>();
        for (String p : permissions) if (Build.VERSION.SDK_INT < 23 || checkSelfPermission(p) != PackageManager.PERMISSION_GRANTED) missing.add(p);
        if (!missing.isEmpty() && Build.VERSION.SDK_INT >= 23) requestPermissions(missing.toArray(new String[0]), REQ_PERMS);
        else requestDefaultSmsApp();
    }
    private boolean hasSmsPermissions() {
        return Build.VERSION.SDK_INT < 23 || (checkSelfPermission(Manifest.permission.READ_SMS)==PackageManager.PERMISSION_GRANTED && checkSelfPermission(Manifest.permission.SEND_SMS)==PackageManager.PERMISSION_GRANTED && checkSelfPermission(Manifest.permission.RECEIVE_SMS)==PackageManager.PERMISSION_GRANTED);
    }
    @Override public void onRequestPermissionsResult(int code, String[] p, int[] r) {
        super.onRequestPermissionsResult(code,p,r);
        if (code==REQ_PERMS) { if (hasSmsPermissions()) { requestDefaultSmsApp(); refreshInbox(); } else Toast.makeText(this,"SMS permissions are needed to manage messages.",Toast.LENGTH_LONG).show(); }
    }
    private void requestDefaultSmsApp() {
        if (Build.VERSION.SDK_INT >= 19 && !getPackageName().equals(Telephony.Sms.getDefaultSmsPackage(this))) {
            Intent i = new Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT); i.putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME,getPackageName());
            try { startActivity(i); } catch(Exception e) { Toast.makeText(this,"Set TabSMS as the default SMS app in Settings.",Toast.LENGTH_LONG).show(); }
        }
    }
    private void updateDefaultStatus() {
        boolean def = Build.VERSION.SDK_INT < 19 || getPackageName().equals(Telephony.Sms.getDefaultSmsPackage(this));
        if (status != null) status.setText(def ? "●  Default SMS app" : "Set TabSMS as your default SMS app to receive and manage messages");
    }

    private String contactName(String number) {
        if (number == null) return "Unknown sender";
        Cursor c=null;
        try { c=getContentResolver().query(Uri.withAppendedPath(android.provider.ContactsContract.PhoneLookup.CONTENT_FILTER_URI, number), new String[]{android.provider.ContactsContract.PhoneLookup.DISPLAY_NAME}, null,null,null);
            if(c!=null && c.moveToFirst()) return c.getString(0);
        } catch(Exception ignored) {} finally { if(c!=null)c.close(); }
        return number;
    }

    private void refreshInbox() {
        if (!hasSmsPermissions()) return;
        LinkedHashMap<String,Conversation> map = new LinkedHashMap<>(); Cursor c=null;
        try {
            c=getContentResolver().query(Uri.parse("content://sms"), new String[]{"address","body","date","type","read"}, null,null,"date DESC");
            if(c!=null) while(c.moveToNext()) {
                String address=c.getString(0); if(address==null) address="Unknown";
                String body=c.getString(1); long date=c.getLong(2); int type=c.getInt(3); int read=c.getInt(4);
                Conversation item=map.get(address);
                if(item==null) { item=new Conversation(address,contactName(address),body==null?"":body,date,0); map.put(address,item); }
                if(read==0 && type==1) item.unread++;
            }
        } catch(Exception e) { Toast.makeText(this,"Unable to read SMS. Check default SMS permissions.",Toast.LENGTH_SHORT).show(); }
        finally { if(c!=null)c.close(); }
        conversations.clear(); conversations.addAll(map.values()); renderList();
    }

    private void renderList() {
        if(listContainer==null)return; listContainer.removeAllViews();
        String q=search==null?"":search.getText().toString().trim().toLowerCase(Locale.getDefault()); int shown=0;
        for(final Conversation item:conversations) {
            if(unreadOnly && item.unread==0) continue;
            if(!q.isEmpty() && !item.name.toLowerCase(Locale.getDefault()).contains(q) && !item.address.toLowerCase(Locale.getDefault()).contains(q) && !item.body.toLowerCase(Locale.getDefault()).contains(q)) continue;
            LinearLayout card=new LinearLayout(this); card.setGravity(Gravity.CENTER_VERTICAL); card.setPadding(12,13,12,13); card.setBackground(shape(surface,18));
            LinearLayout.LayoutParams cardp=new LinearLayout.LayoutParams(-1,-2); cardp.bottomMargin=9; listContainer.addView(card,cardp);
            TextView avatar=label(item.name.length()>0?item.name.substring(0,1).toUpperCase(Locale.getDefault()):"?",20,Color.WHITE,true); avatar.setGravity(Gravity.CENTER); avatar.setBackground(shape(avatarColor(item.name),50));
            card.addView(avatar,new LinearLayout.LayoutParams(48,48));
            LinearLayout info=new LinearLayout(this); info.setOrientation(LinearLayout.VERTICAL); info.setPadding(12,0,6,0);
            TextView name=label(item.name,16,ink,true); TextView preview=label(item.body.replace('\n',' '),13,muted,false); preview.setMaxLines(1); preview.setEllipsize(android.text.TextUtils.TruncateAt.END);
            info.addView(name); LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,-2); pp.topMargin=4; info.addView(preview,pp);
            card.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            LinearLayout meta=new LinearLayout(this); meta.setOrientation(LinearLayout.VERTICAL); meta.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
            TextView date=label(DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date(item.date)),11,muted,false); meta.addView(date);
            if(item.unread>0){TextView count=label(String.valueOf(item.unread),11,Color.WHITE,true); count.setGravity(Gravity.CENTER); count.setBackground(shape(accent,30)); LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(24,24); bp.topMargin=6; meta.addView(count,bp);}
            card.addView(meta);
            card.setOnClickListener(v -> { Intent i=new Intent(this,ComposeActivity.class); i.putExtra("phone",item.address); i.putExtra("name",item.name); startActivity(i); });
            card.setOnLongClickListener(v -> { new AlertDialog.Builder(this).setTitle(item.name).setItems(new String[]{"Mark as read","Delete conversation"},(d,w)->{ if(w==0) markRead(item.address); else confirmDelete(item.address); }).show(); return true; });
            shown++;
        }
        if(shown==0){ TextView empty=label(unreadOnly?"No unread messages":"No conversations yet",15,muted,false); empty.setGravity(Gravity.CENTER); empty.setPadding(20,50,20,50); listContainer.addView(empty); }
    }
    private int avatarColor(String s){ int[] colors={0xFF2563EB,0xFF0F766E,0xFF7C3AED,0xFFBE185D,0xFFB45309,0xFF475569}; return colors[Math.abs(s.hashCode())%colors.length]; }
    private void markRead(String address){ try{ContentValues v=new ContentValues();v.put("read",1);getContentResolver().update(Uri.parse("content://sms"),v,"address=?",new String[]{address});refreshInbox();}catch(Exception e){Toast.makeText(this,"Could not update message status.",Toast.LENGTH_SHORT).show();} }
    private void confirmDelete(String address){new AlertDialog.Builder(this).setMessage("Delete all SMS in this conversation? This cannot be undone.").setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->{try{getContentResolver().delete(Uri.parse("content://sms"),"address=?",new String[]{address});refreshInbox();}catch(Exception e){Toast.makeText(this,"Delete failed.",Toast.LENGTH_SHORT).show();}}).show();}
    private void showSettings(){ final String[] opts={dark?"Use light theme":"Use dark theme","About TabSMS"}; new AlertDialog.Builder(this).setTitle("Settings").setItems(opts,(d,w)->{if(w==0){dark=!dark;getSharedPreferences("tabsms",MODE_PRIVATE).edit().putBoolean("dark",dark).apply();colors();buildUi();refreshInbox();}else new AlertDialog.Builder(this).setTitle("TabSMS").setMessage("A lightweight SMS messenger for Android 7.1 and later. Uses your SIM and mobile network for carrier SMS.").setPositiveButton("OK",null).show();}).show(); }
}
