package org.ibsoft.seeing

import java.net.URI
import java.util.Locale
import java.util.UUID

data class Site(val id:String=UUID.randomUUID().toString(),val name:String,val lat:Double,val lon:Double,val widget:String="") {
 init { require(name.isNotBlank() && name.length<=80); require(lat.isFinite()&&lat in -90.0..90.0); require(lon.isFinite()&&lon in -180.0..180.0) }
 val coordinates:String get()=String.format(Locale.US,"%.4f°, %.4f°",lat,lon)
 val slug:String get()=String.format(Locale.US,"%.5f%s%.5f%s",kotlin.math.abs(lat),if(lat<0)"S" else "N",kotlin.math.abs(lon),if(lon<0)"W" else "E")
 fun page(lang:String)= "https://www.meteoblue.com/${if(lang=="el")"el" else "en"}/weather/outdoorsports/seeing/$slug"
 fun configure(lang:String)= "https://www.meteoblue.com/${if(lang=="el")"el" else "en"}/weather/widget/setupseeing/$slug"
}
object WidgetLink {
 fun parse(input:String):String {
  require(input.length<=16000)
  val raw=input.trim()
  val source=if(raw.startsWith("<")) Regex("""<iframe\b[^>]*\bsrc\s*=\s*["']([^"']+)["']""",RegexOption.IGNORE_CASE).find(raw)?.groupValues?.get(1) ?: throw IllegalArgumentException() else raw
  val value=source.replace("&amp;","&")
  val u=URI(value)
  require(u.scheme=="https" && u.host=="www.meteoblue.com" && u.port in listOf(-1,443) && u.userInfo==null && u.fragment==null)
  require(Regex("^/(en|el)/weather/widget/seeing(/.*)?$").matches(u.path))
  // Embed URLs are provider-generated. Preserve them exactly; never rewrite their signed parameters.
  require(u.rawQuery?.split('&')?.none { it=="geoloc=detect" } != false) { "automatic_location" }
  return value
 }
}

object ForecastLink {
 fun isInternal(value:String):Boolean = runCatching {
  val u=URI(value)
  u.scheme=="https" && u.host=="www.meteoblue.com" && u.userInfo==null && u.port in listOf(-1,443) &&
   Regex("^/(?:[a-z]{2}/)?weather/(?:widget/seeing|forecast/seeing|outdoorsports/seeing)(?:/.*)?$").matches(u.path)
 }.getOrDefault(false)
}
