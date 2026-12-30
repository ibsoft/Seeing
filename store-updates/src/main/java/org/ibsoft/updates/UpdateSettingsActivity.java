package org.ibsoft.updates;
import android.Manifest;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.text.DateFormat;
import java.util.Date;

public final class UpdateSettingsActivity extends Activity {
 private LinearLayout box;
 private boolean busy;
 private int dp(int value){return Math.round(value*getResources().getDisplayMetrics().density);}
 private String t(String key){return Words.get(this,key);}
 @Override public void onCreate(Bundle state){super.onCreate(state);render();runCheck();}
 @Override public void onResume(){super.onResume();render();}
 private TextView text(String value,int size){TextView v=new TextView(this);v.setText(value);v.setTextSize(size);v.setTextColor(Color.rgb(230,235,247));v.setPadding(0,dp(8),0,dp(8));box.addView(v);return v;}
 private void button(String value,Runnable run){Button b=new Button(this);b.setText(value);b.setAllCaps(false);b.setTextColor(Color.rgb(255,210,122));b.setTextSize(15);GradientDrawable bg=new GradientDrawable();bg.setColor(Color.rgb(24,34,63));bg.setCornerRadius(dp(12));b.setBackground(bg);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(6),0,dp(6));b.setPadding(dp(16),dp(12),dp(16),dp(12));box.addView(b,lp);b.setOnClickListener(v->run.run());}
 private void render(){
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(Color.rgb(11,16,32));
  box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(20),dp(16),dp(20),dp(32));scroll.addView(box);
  scroll.setOnApplyWindowInsetsListener((v,insets)->{if(Build.VERSION.SDK_INT>=30){android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);}else{v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());}return insets;});
  button("‹ "+t("back"),this::finish);
  text(t("title"),27).setTypeface(Typeface.DEFAULT,Typeface.BOLD);
  text(getApplicationInfo().loadLabel(getPackageManager()).toString()+" · myPlayStore",16);
  try{text(t("installed")+": "+StoreUpdates.installed(this).versionName,14);}catch(Exception ignored){/* own package always present */}
  Switch auto=new Switch(this);auto.setText(t("auto"));auto.setTextColor(Color.WHITE);auto.setTextSize(16);auto.setChecked(StoreUpdates.enabled(this));auto.setPadding(0,dp(16),0,dp(16));box.addView(auto);
  auto.setOnCheckedChangeListener((b,on)->{StoreUpdates.setEnabled(this,on);if(on)permission();});
  text(t("info"),14);
  String status=StoreUpdates.prefs(this).getString("status","never");
  text(busy?t("checking"):t(status),18);
  if(status.equals("available"))text(StoreUpdates.prefs(this).getString("version",""),20);
  long checked=StoreUpdates.prefs(this).getLong("checked",0);
  if(checked>0)text(t("checked")+": "+DateFormat.getDateTimeInstance(DateFormat.MEDIUM,DateFormat.SHORT,java.util.Locale.forLanguageTag(Words.language(this))).format(new Date(checked)),13);
  button(busy?t("checking"):t("check"),this::runCheck);
  if(status.equals("available"))button(t("download"),this::store);
  else button(t("store"),this::store);
  NotificationManager nm=getSystemService(NotificationManager.class);android.app.NotificationChannel ch=nm.getNotificationChannel(StoreUpdates.CHANNEL);
  boolean allowed=nm.areNotificationsEnabled()&&(ch==null||ch.getImportance()!=NotificationManager.IMPORTANCE_NONE);
  text(t(allowed?"allowed":"blocked"),14);
  button(t(allowed?"permission":"enable"),this::permission);
  text(t("consent"),14);text(t("privacy"),13);text(StoreClient.ORIGIN,13);
  setContentView(scroll);scroll.requestApplyInsets();
 }
 private void runCheck(){if(busy)return;busy=true;render();StoreUpdates.manual(this,()->{if(isDestroyed()||isFinishing())return;busy=false;render();Toast.makeText(this,t(StoreUpdates.prefs(this).getString("status","offline")),Toast.LENGTH_LONG).show();});}
 private void permission(){
  if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED&&!StoreUpdates.prefs(this).getBoolean("permission_asked",false)){
   StoreUpdates.prefs(this).edit().putBoolean("permission_asked",true).apply();requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},7342);
  }else{safe(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName()));}
 }
 @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results){super.onRequestPermissionsResult(request,permissions,results);render();}
 private void store(){String id=StoreUpdates.prefs(this).getString("id",getString(R.string.store_listing_id));String path=id.matches("[0-9a-f]{64}")?"/apps/"+id:"/";safe(new Intent(Intent.ACTION_VIEW,Uri.parse(StoreClient.ORIGIN+path)));}
 private void safe(Intent i){try{startActivity(i);}catch(android.content.ActivityNotFoundException e){Toast.makeText(this,t("offline"),Toast.LENGTH_LONG).show();}}
}
