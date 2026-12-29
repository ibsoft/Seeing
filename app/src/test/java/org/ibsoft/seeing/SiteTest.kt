package org.ibsoft.seeing
import org.junit.Assert.*
import org.junit.Test
class SiteTest {
 @Test fun coordinatesRespectHemisphereAndLocale(){
  val s=Site(name="Test",lat=-33.8688,lon=151.2093)
  assertEquals("33.86880S151.20930E",s.slug)
  assertTrue(s.page("el").startsWith("https://www.meteoblue.com/el/"))
 }
 @Test fun rejectsInvalidCoordinates(){listOf(Double.NaN,Double.POSITIVE_INFINITY,91.0).forEach { n->assertThrows(IllegalArgumentException::class.java){Site(name="Test",lat=n,lon=0.0)} }}
 @Test fun preservesProviderUrl(){
  val u="https://www.meteoblue.com/en/weather/widget/seeing/athens_greece_264371?geoloc=fixed&noground=0"
  assertEquals(u,WidgetLink.parse("<iframe src=\"${u.replace("&","&amp;")}\"></iframe>"))
 }
 @Test fun refusesUnexpectedOriginsAndAutomaticLocation(){
  listOf("http://www.meteoblue.com/en/weather/widget/seeing/","https://evil.example/en/weather/widget/seeing/","https://www.meteoblue.com@evil.example/en/weather/widget/seeing/","javascript:alert(1)","https://www.meteoblue.com/en/weather/widget/seeing/?geoloc=detect","https://www.meteoblue.com/en/user/login").forEach { value ->assertThrows(IllegalArgumentException::class.java){WidgetLink.parse(value)} }
 }
 @Test fun fullForecastLinksStayInsideOnlyOnProviderSeeingPages(){
  listOf("https://www.meteoblue.com/weather/forecast/seeing/athens_greece_264371?utm_source=weather_widget","https://www.meteoblue.com/en/weather/outdoorsports/seeing/37.984N23.728E","https://www.meteoblue.com/el/weather/widget/seeing/athens_greece_264371").forEach{assertTrue(ForecastLink.isInternal(it))}
  listOf("https://evil.example/weather/forecast/seeing/","https://www.meteoblue.com@evil.example/weather/forecast/seeing/","https://www.meteoblue.com/en/user/login/index","http://www.meteoblue.com/weather/forecast/seeing/").forEach{assertFalse(ForecastLink.isInternal(it))}
 }
}
