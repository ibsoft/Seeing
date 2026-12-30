package org.ibsoft.seeing
import android.content.*
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.content.pm.PackageManager
import org.json.JSONObject
import java.time.*

class ForecastProvider:ContentProvider(){
 override fun onCreate()=true
 override fun call(method:String,arg:String?,extras:Bundle?):Bundle{
 val c=context?:throw SecurityException();require(method=="latest")
 if(callingPackage!="org.ibsoft.planetaryalerts"||c.packageManager.checkSignatures(c.packageName,"org.ibsoft.planetaryalerts")!=PackageManager.SIGNATURE_MATCH)throw SecurityException("Caller")
 val value=c.getSharedPreferences("forecast-share",0).getString("snapshot",null)
 return Bundle().apply{putString("snapshot",value)}
 }
 override fun query(u:Uri,p:Array<out String>?,s:String?,a:Array<out String>?,o:String?):Cursor?=null
 override fun getType(u:Uri):String?=null
 override fun insert(u:Uri,v:ContentValues?):Uri?=throw UnsupportedOperationException()
 override fun delete(u:Uri,s:String?,a:Array<out String>?)=0
 override fun update(u:Uri,v:ContentValues?,s:String?,a:Array<out String>?)=0
}
internal fun MainActivity.shareForecast(raw:String,site:Site,loadedAt:Long){
 val greek=language()=="el"
 try{
 require(raw.length<150000&&loadedAt>0&&System.currentTimeMillis()-loadedAt<3*3600000)
 val decoded=org.json.JSONTokener(raw).nextValue() as? String?:error("unreadable")
 val j=JSONObject(decoded);require(!j.has("error")){j.optString("error")}
 require(kotlin.math.abs(j.getDouble("lat")-site.lat)<.01&&kotlin.math.abs(j.getDouble("lon")-site.lon)<.01){"location"}
 val zone=ZoneId.of(j.getString("zone"));val rows=j.getJSONArray("rows");var previous=Long.MIN_VALUE
 for(i in 0 until rows.length()){val r=rows.getJSONObject(i);val epoch=r.getLong("epoch");require(epoch>previous);previous=epoch;require(Instant.ofEpochSecond(epoch).atZone(zone).hour==r.getInt("localHour"))}
 require(previous>Instant.now().epochSecond){"expired"}
 j.put("capturedAt",loadedAt).put("siteName",site.name)
 getSharedPreferences("forecast-share",0).edit().putString("snapshot",j.toString()).apply()
 toast(if(greek)"Το στιγμιότυπο meteoblue είναι διαθέσιμο στο PlanetaryAlerts." else "Meteoblue snapshot shared with PlanetaryAlerts.")
 val intent=Intent().setClassName("org.ibsoft.planetaryalerts","org.ibsoft.planetaryalerts.MainActivity").putExtra("importSeeing",true)
 if(packageManager.checkSignatures(packageName,"org.ibsoft.planetaryalerts")==PackageManager.SIGNATURE_MATCH)runCatching{startActivity(intent)}
 }catch(_:Exception){toast(if(greek)"Δεν διαβάστηκε αξιόπιστα ο πίνακας. Ανοίξτε την πλήρη αγγλική πρόγνωση της επιλεγμένης θέσης και ανανεώστε." else "Table could not be verified. Open the full English forecast for the selected site and refresh.")}
}
