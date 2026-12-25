package com.example.tabsms;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class ComposeActivity extends Activity {
    private EditText message;
    private LinearLayout messages;
    private ScrollView scroll;
    private String destination, contactName;
    private int bg, surface, ink, muted;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        destination=getIntent().getStringExtra("phone");
        if(destination==null && getIntent().getData()!=null) destination=getIntent().getData().getSchemeSpecificPart();
        if(destination==null) destination="";
        contactName=getIntent().getStringExtra("name"); if(contactName==null)contactName=destination;
        boolean dark=getSharedPreferences("tabsms",MODE_PRIVATE).getBoolean("dark",false);
        bg=dark?0xFF101820:0xFFF4F6FA; surface=dark?0xFF1B2632:Color.WHITE; ink=dark?0xFFF1F5F9:0xFF172334; muted=dark?0xFF9AA9B8:0xFF718096;
        buildUi(); loadMessages(); markRead();
    }
    private GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d;}
    private TextView text(String value,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}

    private void buildUi(){
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(bg);root.setPadding(14,12,14,10);
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);
        TextView back=text("‹",34,ink,false);back.setGravity(Gravity.CENTER);header.addView(back,new LinearLayout.LayoutParams(42,48));back.setOnClickListener(v->finish());
        LinearLayout title=new LinearLayout(this);title.setOrientation(LinearLayout.VERTICAL);title.setPadding(8,0,0,0);
        title.addView(text(contactName,18,ink,true));title.addView(text(destination,12,muted,false));header.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        TextView more=text("⋮",26,ink,true);more.setGravity(Gravity.CENTER);header.addView(more,new LinearLayout.LayoutParams(38,48));more.setOnClickListener(v->new AlertDialog.Builder(this).setItems(new String[]{"Copy phone number","Delete conversation"},(d,w)->{if(w==0){android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);cm.setPrimaryClip(android.content.ClipData.newPlainText("Phone number",destination));Toast.makeText(this,"Number copied",Toast.LENGTH_SHORT).show();}else confirmDelete();}).show());
        root.addView(header);
        scroll=new ScrollView(this);messages=new LinearLayout(this);messages.setOrientation(LinearLayout.VERTICAL);messages.setPadding(4,12,4,16);scroll.addView(messages);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout composer=new LinearLayout(this);composer.setGravity(Gravity.BOTTOM|Gravity.CENTER_VERTICAL);composer.setPadding(0,8,0,0);
        message=new EditText(this);message.setHint("Text message");message.setTextSize(15);message.setMinLines(1);message.setMaxLines(4);message.setPadding(16,10,16,10);message.setBackground(shape(surface,22));composer.addView(message,new LinearLayout.LayoutParams(0,-2,1));
        TextView send=text("➤",21,Color.WHITE,true);send.setGravity(Gravity.CENTER);send.setBackground(shape(0xFF2563EB,50));LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(48,48);sp.leftMargin=8;composer.addView(send,sp);send.setOnClickListener(v->sendSms());
        root.addView(composer); TextView count=text("SMS · carrier charges may apply",10,muted,false);count.setPadding(5,5,5,0);root.addView(count);
        setContentView(root);
    }
    private void loadMessages(){
        messages.removeAllViews();Cursor c=null;int count=0;
        try{c=getContentResolver().query(Uri.parse("content://sms"),new String[]{"body","date","type"},"address=?",new String[]{destination},"date ASC");
            if(c!=null)while(c.moveToNext()){String body=c.getString(0);long date=c.getLong(1);int type=c.getInt(2);addBubble(body,date,type==2);count++;}
        }catch(Exception e){Toast.makeText(this,"Could not load conversation history.",Toast.LENGTH_SHORT).show();}finally{if(c!=null)c.close();}
        if(count==0){TextView empty=text("Start a conversation with "+contactName,13,muted,false);empty.setGravity(Gravity.CENTER);empty.setPadding(8,30,8,30);messages.addView(empty);}
        scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));
    }
    private void addBubble(String body,long date,boolean outgoing){
        LinearLayout wrap=new LinearLayout(this);wrap.setOrientation(LinearLayout.VERTICAL);wrap.setGravity(outgoing?Gravity.RIGHT:Gravity.LEFT);wrap.setPadding(0,4,0,4);
        TextView bubble=text(body==null?"":body,15,outgoing?Color.WHITE:ink,false);bubble.setPadding(14,10,14,8);bubble.setMaxWidth((int)(getResources().getDisplayMetrics().widthPixels*.78f));bubble.setBackground(shape(outgoing?0xFF2563EB:surface,18));wrap.addView(bubble);
        TextView time=text(DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date(date)),10,muted,false);time.setPadding(5,3,5,0);wrap.addView(time);messages.addView(wrap);
    }
    private void markRead(){try{ContentValues v=new ContentValues();v.put("read",1);v.put("seen",1);getContentResolver().update(Uri.parse("content://sms"),v,"address=? AND type=1",new String[]{destination});}catch(Exception ignored){}}
    private void confirmDelete(){new AlertDialog.Builder(this).setMessage("Delete this entire conversation?").setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->{try{getContentResolver().delete(Uri.parse("content://sms"),"address=?",new String[]{destination});finish();}catch(Exception e){Toast.makeText(this,"Delete failed.",Toast.LENGTH_SHORT).show();}}).show();}

    private void sendSms(){
        String body=message.getText().toString().trim();
        if(destination.trim().length()==0||body.length()==0){Toast.makeText(this,"Enter a recipient and message.",Toast.LENGTH_SHORT).show();return;}
        if(Build.VERSION.SDK_INT>=23&&checkSelfPermission(Manifest.permission.SEND_SMS)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.SEND_SMS},40);return;}
        try{
            SmsManager manager=SmsManager.getDefault();ArrayList<String> parts=manager.divideMessage(body);ArrayList<PendingIntent> sent=new ArrayList<>();ArrayList<PendingIntent> delivered=new ArrayList<>();
            int requestBase=(int)(System.currentTimeMillis() & 0x3fffffff);
            for(int i=0;i<parts.size();i++){
                Intent s=new Intent(this,SmsSentReceiver.class);s.putExtra("address",destination);s.putExtra("body",body);s.putExtra("save_message",i==0);
                Intent d=new Intent(this,SmsDeliveredReceiver.class);
                int flags=PendingIntent.FLAG_UPDATE_CURRENT; if(Build.VERSION.SDK_INT>=23)flags|=PendingIntent.FLAG_IMMUTABLE;
                sent.add(PendingIntent.getBroadcast(this,requestBase+i,s,flags));delivered.add(PendingIntent.getBroadcast(this,requestBase+100+i,d,flags));
            }
            manager.sendMultipartTextMessage(destination,null,parts,sent,delivered);
            message.setText("");Toast.makeText(this,"SMS submitted. Delivery depends on the mobile network.",Toast.LENGTH_LONG).show();
            messages.postDelayed(()->{loadMessages();},700);
        }catch(Exception e){Toast.makeText(this,"Could not send SMS: "+e.getMessage(),Toast.LENGTH_LONG).show();}
    }
}
