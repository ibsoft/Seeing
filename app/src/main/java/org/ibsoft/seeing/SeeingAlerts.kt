package org.ibsoft.seeing

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import org.json.JSONObject
import org.json.JSONTokener
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale

internal object SeeingAlerts {
 private const val CHANNEL="observing_windows"
 private const val NOTICE=7401
 private const val ALARM=7402
 fun prefs(c:Context)=c.getSharedPreferences("observing-alerts",0)
 fun enabled(c:Context)=prefs(c).getBoolean("enabled",false)
 private fun greek(c:Context)=c.getSharedPreferences("seeing",0).getString("language",if(Locale.getDefault().language=="el")"el" else "en")=="el"
 private fun pending(c:Context)=PendingIntent.getBroadcast(c,ALARM,Intent(c,SeeingAlertReceiver::class.java).setAction("org.ibsoft.seeing.OBSERVING_REMINDER"),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
 fun clear(c:Context){c.getSystemService(AlarmManager::class.java).cancel(pending(c));prefs(c).edit().remove("window").remove("checked").apply();c.getSystemService(NotificationManager::class.java).cancel(NOTICE)}
 fun setEnabled(c:Context,value:Boolean){prefs(c).edit().putBoolean("enabled",value).apply();if(!value)clear(c)}
 private fun allowed(c:Context):Boolean{
  val nm=c.getSystemService(NotificationManager::class.java)
  nm.createNotificationChannel(NotificationChannel(CHANNEL,if(greek(c))"Ευνοϊκές ώρες παρατήρησης" else "Favourable observing windows",NotificationManager.IMPORTANCE_HIGH))
  return nm.areNotificationsEnabled() && nm.getNotificationChannel(CHANNEL).importance!=NotificationManager.IMPORTANCE_NONE && (Build.VERSION.SDK_INT<33||c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED)
 }
 fun receive(c:Context,raw:String?,site:Site,readAt:Long):Boolean{
  if(!enabled(c))return false
  return runCatching{
   require(raw!=null&&raw.length<5000)
   val o=JSONObject(JSONTokener(raw).nextValue() as String)
   if(!o.optBoolean("ready"))return false
   val p=prefs(c)
   val selected=c.getSharedPreferences("seeing",0).getString("selected","")
   require(selected==site.id)
   clear(c)
   p.edit().putLong("checked",System.currentTimeMillis()).putString("siteName",site.name).putString("status","none").apply()
   if(o.isNull("start"))return true
   require(kotlin.math.abs(o.getDouble("lat")-site.lat)<.01&&kotlin.math.abs(o.getDouble("lon")-site.lon)<.01)
   val now=System.currentTimeMillis();val start=o.getLong("start")*1000;val end=o.getLong("end")*1000
   require(AlertPolicy.valid(now,readAt,start,end))
   val zone=ZoneId.of(o.getString("zone"))
   o.put("start",start).put("end",end).put("readAt",readAt).put("siteId",site.id).put("siteName",site.name)
   // One initial alert and one reminder per location/local day, even after repeated refreshes.
   o.put("key",site.id+":"+Instant.ofEpochMilli(start).atZone(zone).toLocalDate())
   p.edit().putString("window",o.toString()).putString("status","window").apply()
   notify(c,o,false)
   if(AlertPolicy.trigger(now,start)>now)schedule(c,o) else p.edit().putString("reminded",o.getString("key")).apply()
   true
  }.getOrElse{false}
 }
 private fun schedule(c:Context,o:JSONObject){
  val now=System.currentTimeMillis()
  if(!AlertPolicy.valid(now,o.getLong("readAt"),o.getLong("start"),o.getLong("end")))return
  c.getSystemService(AlarmManager::class.java).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,AlertPolicy.trigger(now,o.getLong("start")),pending(c))
 }
 fun restore(c:Context){if(!enabled(c))return;runCatching{schedule(c,JSONObject(prefs(c).getString("window","")!!))}}
 fun deliver(c:Context){if(!enabled(c))return;runCatching{
  val o=JSONObject(prefs(c).getString("window","")!!)
  require(c.getSharedPreferences("seeing",0).getString("selected","")==o.getString("siteId"))
  require(AlertPolicy.valid(System.currentTimeMillis(),o.getLong("readAt"),o.getLong("start"),o.getLong("end")))
  notify(c,o,true)
 }}
 private fun notify(c:Context,o:JSONObject,reminder:Boolean){
  if(!allowed(c))return
  val key=o.getString("key");val pref=if(reminder)"reminded" else "notified"
  if(prefs(c).getString(pref,"")==key)return
  val el=greek(c);val zone=ZoneId.of(o.getString("zone"));val fmt=DateTimeFormatter.ofPattern("EEE d MMM HH:mm",Locale.forLanguageTag(if(el)"el" else "en")).withZone(zone)
  val window=fmt.format(Instant.ofEpochMilli(o.getLong("start")))+"–"+DateTimeFormatter.ofPattern("HH:mm").withZone(zone).format(Instant.ofEpochMilli(o.getLong("end")))
  val read=DateTimeFormatter.ofPattern("HH:mm").withZone(zone).format(Instant.ofEpochMilli(o.getLong("readAt")))
  val title=if(reminder){if(el)"Υπενθύμιση παρατήρησης" else "Observing reminder"}else{if(el)"Προβλέπεται ευνοϊκό διάστημα" else "Favourable window forecast"}
  val body=o.getString("siteName")+" · "+window+" ("+zone.id+"). "+if(el)"Από τον πίνακα που φορτώθηκε στις $read. Δεν έγινε νέα λήψη. Ανοίξτε για ανανέωση." else "From the table loaded at $read. No new forecast was fetched. Open to refresh."
  post(c,title,body,NOTICE)
  prefs(c).edit().putString(pref,key).apply()
 }
 private fun post(c:Context,title:String,body:String,id:Int){
  val open=PendingIntent.getActivity(c,id,Intent(c,MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
  c.getSystemService(NotificationManager::class.java).notify(id,Notification.Builder(c,CHANNEL).setSmallIcon(R.drawable.seeing_mark).setContentTitle(title).setContentText(body).setStyle(Notification.BigTextStyle().bigText(body)).setContentIntent(open).setAutoCancel(true).setVisibility(Notification.VISIBILITY_PRIVATE).build())
 }
 fun popup(c:Context):Pair<String,String>?=runCatching{
  if(!enabled(c))return null
  val o=JSONObject(prefs(c).getString("window","")!!)
  if(!AlertPolicy.valid(System.currentTimeMillis(),o.getLong("readAt"),o.getLong("start"),o.getLong("end")))return null
  val key=o.getString("key");if(prefs(c).getString("popup","")==key)return null
  prefs(c).edit().putString("popup",key).apply()
  val el=greek(c);val zone=ZoneId.of(o.getString("zone"));val fmt=DateTimeFormatter.ofPattern("EEE d MMM HH:mm",Locale.forLanguageTag(if(el)"el" else "en")).withZone(zone)
  val start=fmt.format(Instant.ofEpochMilli(o.getLong("start")));val end=DateTimeFormatter.ofPattern("HH:mm").withZone(zone).format(Instant.ofEpochMilli(o.getLong("end")))
  (if(el)"Προβλέπεται ευνοϊκό διάστημα" else "Favourable window forecast") to (o.getString("siteName")+"\n"+start+"–"+end+" · "+zone.id+"\n\n"+if(el)"Δύο ή περισσότερες διαδοχικές νυχτερινές τιμές πληρούν τα όρια της ημερήσιας ανάλυσης. Πρόκειται για πρόγνωση, όχι μέτρηση. Ελέγξτε τον ουρανό πριν την παρατήρηση." else "Two or more consecutive night-time samples meet the daily analysis limits. This is a forecast, not a measurement. Check the sky before observing.")
 }.getOrNull()
 fun test(c:Context):Boolean{
  if(!allowed(c))return false
  post(c,if(greek(c))"Δοκιμή ειδοποίησης" else "Test observing alert",if(greek(c))"Οι ειδοποιήσεις λειτουργούν. Αυτό δεν είναι πρόγνωση." else "Notifications are working. This is not a forecast.",7403);return true
 }
 fun status(c:Context,el:Boolean):String{
  val p=prefs(c);val checked=p.getLong("checked",0)
  if(checked==0L)return if(el)"Ανοίξτε ή ανανεώστε την πρόγνωση για έλεγχο." else "Open or refresh the forecast to check."
  if(System.currentTimeMillis()-checked>AlertPolicy.HORIZON)return if(el)"Ο προηγούμενος έλεγχος έχει λήξει. Ανανεώστε την πρόγνωση." else "The previous check has expired. Refresh the forecast."
  val time=java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT,java.text.DateFormat.SHORT,Locale.forLanguageTag(if(el)"el" else "en")).format(java.util.Date(checked))
  return (if(el)"Τελευταίος έλεγχος: " else "Last checked: ")+time+" · "+p.getString("siteName","")+"\n"+if(p.getString("status","")=="window"){if(el)"Βρέθηκε ευνοϊκό διάστημα. Η υπενθύμιση βασίζεται στον αποθηκευμένο έλεγχο." else "A favourable window was found. The reminder uses this saved check."}else{if(el)"Δεν βρέθηκαν δύο διαδοχικές ευνοϊκές νυχτερινές ώρες στις επόμενες 12 ώρες." else "No two consecutive favourable night-time samples in the next 12 hours."}
 }
}
class SeeingAlertReceiver:BroadcastReceiver(){override fun onReceive(context:Context,intent:Intent){if(intent.action in listOf(Intent.ACTION_BOOT_COMPLETED,Intent.ACTION_MY_PACKAGE_REPLACED))SeeingAlerts.restore(context) else SeeingAlerts.deliver(context)}}
