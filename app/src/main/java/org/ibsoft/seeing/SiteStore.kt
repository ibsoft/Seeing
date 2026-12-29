package org.ibsoft.seeing
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
class SiteStore(context:Context) {
 val preferences=context.getSharedPreferences("seeing",Context.MODE_PRIVATE)
 fun read():List<Site> {
  if(!preferences.contains("sites")) {
   val athens=Site(id="athens",name="Athens · Αθήνα",lat=37.984,lon=23.728,widget="https://www.meteoblue.com/en/weather/widget/seeing/athens_greece_264371?geoloc=fixed&noground=0&user_key=fa2527cf995cdbcb&embed_key=cb624c4585ba363a&sig=830d3450738245acb5284ffa2ec01439921e348ef001d0995c9a2c7c45a32c7b")
   write(listOf(athens),athens.id)
  }
  return runCatching {
  val a=JSONArray(preferences.getString("sites","[]")); (0 until a.length()).mapNotNull { i -> runCatching { val o=a.getJSONObject(i); Site(o.getString("id"),o.getString("name"),o.getDouble("lat"),o.getDouble("lon"),o.optString("widget")) }.getOrNull() }
 }.getOrDefault(emptyList())
 }
 fun write(sites:List<Site>,selected:String){
  val a=JSONArray();sites.forEach { s->a.put(JSONObject().put("id",s.id).put("name",s.name).put("lat",s.lat).put("lon",s.lon).put("widget",s.widget)) }
  preferences.edit().putString("sites",a.toString()).putString("selected",selected).apply()
 }
}
