package com.nikhil.gamebooster;
import android.app.*;import android.os.*;import android.content.*;import android.graphics.Color;import android.graphics.Typeface;import android.graphics.drawable.GradientDrawable;import android.net.Uri;import android.provider.Settings;import android.view.*;import android.widget.*;import java.util.*;
public class MainActivity extends Activity {
 LinearLayout root,gamesList; String selectedName="No game selected"; int cyan=Color.rgb(0,229,255),white=Color.WHITE;
 int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
 GradientDrawable bg(int c,int s,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));if(s!=0)d.setStroke(dp(1),s);return d;}
 TextView text(String s,int z,int c,boolean b){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(b)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
 LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;} LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 void pad(View v,int a){v.setPadding(dp(a),dp(a),dp(a),dp(a));}
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(Color.rgb(8,11,25));getWindow().setNavigationBarColor(Color.rgb(8,11,25));
 ScrollView scroll=new ScrollView(this);root=vertical();root.setBackgroundColor(Color.rgb(8,11,25));pad(root,18);scroll.addView(root);setContentView(scroll);
 root.addView(text("NIKHIL  /  GAME BOOSTER",20,white,true));root.addView(text("V2  •  GAMING CONTROL CENTER",11,cyan,true));
 View gap=new View(this);root.addView(gap,new LinearLayout.LayoutParams(1,dp(24)));
 LinearLayout hero=vertical();pad(hero,20);hero.setBackground(bg(Color.rgb(18,27,54),cyan,22));root.addView(hero);
 hero.addView(text("PERFORMANCE MODE",12,cyan,true));hero.addView(text("Ready for battle?",25,white,true));hero.addView(text("Launch a game and open your floating gaming panel.",13,0xffB8C4DF,false));
 Button overlay=button("OPEN FLOATING PANEL  ↗");hero.addView(overlay);overlay.setOnClickListener(v->startOverlay());
 View gap2=new View(this);root.addView(gap2,new LinearLayout.LayoutParams(1,dp(20)));
 root.addView(text("YOUR GAMES",16,white,true));root.addView(text("Choose a game installed on this phone.",12,0xff8794B4,false));gamesList=vertical();root.addView(gamesList);loadGames();
 TextView note=text("TOOLS  •  FPS / CPU / RAM / NETWORK",11,cyan,true);note.setPadding(0,dp(20),0,dp(8));root.addView(note);
 LinearLayout metrics=horizontal();root.addView(metrics);metrics.addView(metric("RAM","Live memory"),new LinearLayout.LayoutParams(0,dp(82),1));metrics.addView(metric("BATTERY","Device status"),new LinearLayout.LayoutParams(0,dp(82),1));
 TextView disclaimer=text("Note: Android does not let ordinary apps force GPU overclocking or read another game's true FPS. The panel shows available device information and shortcuts.",11,0xff8C98B6,false);disclaimer.setPadding(0,dp(18),0,dp(12));root.addView(disclaimer);}
 Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(Color.BLACK);b.setTextSize(12);b.setTypeface(null,Typeface.BOLD);b.setAllCaps(false);b.setBackground(bg(cyan,0,16));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(52));p.topMargin=dp(16);b.setLayoutParams(p);return b;}
 View metric(String a,String b){LinearLayout l=vertical();pad(l,14);l.setBackground(bg(0xff111A33,0xff27385E,16));l.addView(text(a,13,cyan,true));l.addView(text(b,11,0xffB8C4DF,false));return l;}
 void loadGames(){gamesList.removeAllViews();ArrayList<android.content.pm.ApplicationInfo> apps=new ArrayList<>();for(android.content.pm.ApplicationInfo a:getPackageManager().getInstalledApplications(0)){if(getPackageManager().getLaunchIntentForPackage(a.packageName)!=null&&(a.flags&android.content.pm.ApplicationInfo.FLAG_SYSTEM)==0)apps.add(a);}
 Collections.sort(apps,(a,b)->getPackageManager().getApplicationLabel(a).toString().compareToIgnoreCase(getPackageManager().getApplicationLabel(b).toString()));int count=0;
 for(android.content.pm.ApplicationInfo a:apps){String name=getPackageManager().getApplicationLabel(a).toString();LinearLayout row=horizontal();pad(row,12);row.setBackground(bg(0xff111A33,0xff27385E,14));LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,dp(58));rp.topMargin=dp(7);gamesList.addView(row,rp);ImageView icon=new ImageView(this);icon.setImageDrawable(getPackageManager().getApplicationIcon(a));row.addView(icon,new LinearLayout.LayoutParams(dp(34),dp(34)));TextView label=text(name,14,white,true);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.leftMargin=dp(12);row.addView(label,lp);row.addView(text("PLAY  ›",12,cyan,true));row.setOnClickListener(v->{selectedName=name;Intent i=getPackageManager().getLaunchIntentForPackage(a.packageName);if(i!=null)startActivity(i);});if(++count>=12)break;}
 if(count==0)gamesList.addView(text("No launchable games found.",13,white,false));}
 void startOverlay(){if(!Settings.canDrawOverlays(this)){Intent i=new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()));startActivity(i);Toast.makeText(this,"Allow display over other apps, then tap again.",Toast.LENGTH_LONG).show();return;}Intent s=new Intent(this,BoosterOverlayService.class);s.putExtra("game",selectedName);if(Build.VERSION.SDK_INT>=26)startForegroundService(s);else startService(s);Toast.makeText(this,"Floating panel started",Toast.LENGTH_SHORT).show();}
}