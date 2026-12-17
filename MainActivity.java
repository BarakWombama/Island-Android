package com.example.island;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
public class MainActivity extends Activity {
 int accent=0xff917cff; LinearLayout root;
 int dp(float n){return (int)(n*getResources().getDisplayMetrics().density);}
 GradientDrawable bg(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
 TextView txt(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
 LinearLayout card(){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(17),dp(16),dp(17),dp(16));c.setBackground(bg(0xff171923,22));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(10);c.setLayoutParams(p);return c;}
 Button btn(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setTextColor(-1);b.setTextSize(11);b.setAllCaps(false);b.setBackground(bg(0xff39334f,14));b.setOnClickListener(v->r.run());return b;}
 void gap(int n){View v=new View(this);root.addView(v,new LinearLayout.LayoutParams(1,dp(n)));}
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xff090a10);getWindow().setNavigationBarColor(0xff090a10);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(22),dp(25),dp(22),dp(30));root.setBackgroundColor(0xff090a10);
 LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);head.addView(txt("●",25,accent,true));LinearLayout name=new LinearLayout(this);name.setOrientation(1);name.setPadding(dp(10),0,0,0);name.addView(txt("ISLAND",22,-1,true));name.addView(txt("A little island. A lot of information.",11,0xffa5a7b5,false));head.addView(name,new LinearLayout.LayoutParams(0,-2,1));head.addView(txt("BETA",10,0xffc7bfff,true));root.addView(head);gap(24);
 root.addView(txt("YOUR ISLAND",11,0xff85899a,true));LinearLayout preview=card();TextView pill=txt("  9:41       ◉  ",16,-1,true);pill.setGravity(Gravity.CENTER);pill.setPadding(0,dp(14),0,dp(14));pill.setBackground(bg(0xff000000,40));preview.addView(pill);TextView desc=txt("Compact at rest · Expands for music, alerts and timers",10,0xffa5a7b5,false);desc.setGravity(Gravity.CENTER);desc.setPadding(0,dp(12),0,0);preview.addView(desc);root.addView(preview);gap(20);
 root.addView(txt("GET STARTED",11,0xff85899a,true));addSetup("1  Enable Island overlay","Required to display the floating pill",()->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));addSetup("2  Allow notification access","Show notification previews and control media",()->startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
 gap(20);root.addView(txt("QUICK CONTROLS",11,0xff85899a,true));LinearLayout timer=card();timer.addView(txt("Countdown timer",16,-1,true));TextView th=txt("Run a timer while using other apps.",11,0xffa5a7b5,false);th.setPadding(0,dp(5),0,dp(10));timer.addView(th);EditText mins=new EditText(this);mins.setSingleLine(true);mins.setTextColor(-1);mins.setHintTextColor(0xff85899a);mins.setHint("Minutes (1–999)");mins.setInputType(2);mins.setPadding(dp(12),dp(8),dp(12),dp(8));mins.setBackground(bg(0xff252733,12));timer.addView(mins);timer.addView(btn("START TIMER",()->{String s=mins.getText().toString();if(IslandService.instance==null){Toast.makeText(this,"Enable Island overlay first",0).show();return;}if(!s.matches("[1-9][0-9]{0,2}")){Toast.makeText(this,"Enter 1–999 minutes",0).show();return;}IslandService.instance.startTimer(Integer.parseInt(s));Toast.makeText(this,"Timer started",0).show();}));root.addView(timer);
 gap(20);root.addView(txt("PERSONALISE",11,0xff85899a,true));LinearLayout colors=card();colors.addView(txt("Accent colour",15,-1,true));LinearLayout sw=new LinearLayout(this);int[] cs={0xff917cff,0xff65d6c2,0xffff8caa,0xffffbd68,0xff78b7ff,0xffe9e9ef};for(int c:cs){View v=new View(this);v.setBackground(bg(c,30));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(34),dp(34));p.setMargins(0,dp(12),dp(12),0);v.setOnClickListener(w->{accent=c;if(IslandService.instance!=null)IslandService.instance.setAccent(c);});sw.addView(v,p);}colors.addView(sw);root.addView(colors);gap(18);TextView foot=txt("APPLE-INSPIRED  ·  ANDROID CUSTOMISATION",9,0xff656a7b,true);foot.setGravity(Gravity.CENTER);root.addView(foot);setContentView(root);}
 void addSetup(String title,String sub,Runnable action){LinearLayout c=card();c.addView(txt(title,15,-1,true));TextView d=txt(sub,11,0xffa5a7b5,false);d.setPadding(0,dp(5),0,dp(10));c.addView(d);c.addView(btn("OPEN SETTINGS",action));root.addView(c);}
}
