package org.ibsoft.seeing

import kotlinx.coroutines.delay
import android.annotation.SuppressLint
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.net.Uri
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import androidx.compose.ui.Alignment
import android.view.View
import android.webkit.*
import androidx.compose.foundation.layout.*
import androidx.activity.compose.BackHandler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@SuppressLint("SetJavaScriptEnabled")
@Composable internal fun WidgetView(site:Site,lang:String,red:Boolean,host:MainActivity,modifier:Modifier=Modifier){
 fun t(a:String,b:String)=if(lang=="el")b else a
 var alertReadAt by remember{mutableLongStateOf(0L)}
 var alertHandled by remember{mutableStateOf(false)}
 var pageHeight by remember{mutableIntStateOf(900)}
 var loading by remember{mutableStateOf(true)}
 var failed by remember{mutableStateOf(false)}
 var web by remember{mutableStateOf<WebView?>(null)}
 var fullForecast by remember{mutableStateOf(true)}
 var offline by remember{mutableStateOf(!host.online())}
 var lastUrl by remember{mutableStateOf(site.page(lang))}
 LaunchedEffect(web,fullForecast,failed,offline){
  val v=web
  while(v!=null&&!failed&&!offline){
   if(fullForecast&&!loading){
    v.evaluateJavascript(SeeingFocus.script,null)
    v.evaluateJavascript("window.seeingExpected={lat:${site.lat},lon:${site.lon}};\n"+host.assets.open("daily-engine.js").bufferedReader().use{it.readText()}+"\n"+host.assets.open("daily-analysis.js").bufferedReader().use{it.readText()},null)
   }
   if(fullForecast&&!loading&&!alertHandled&&alertReadAt>0&&SeeingAlerts.enabled(host)){
    val readAt=alertReadAt
    v.evaluateJavascript("JSON.stringify(window.seeingAlertCandidate||{ready:false})"){raw->if(readAt==alertReadAt&&!failed&&!offline){alertHandled=SeeingAlerts.receive(host,raw,site,readAt);if(alertHandled)SeeingAlerts.popup(host)?.let{host.observingPopup=it}}}
   }
   v.evaluateJavascript("Math.ceil((document.body?.scrollHeight||900)/window.innerWidth*1000)"){raw->
    raw.toIntOrNull()?.let{ratio->val density=host.resources.displayMetrics.density;val h=(ratio/1000f*v.width/density).toInt().coerceIn(400,60000);if(kotlin.math.abs(h-pageHeight)>4)pageHeight=h}
   }
   delay(1500)
  }
 }
 DisposableEffect(host){
  val cm=host.getSystemService(ConnectivityManager::class.java)
  val handler=Handler(Looper.getMainLooper())
  var active=true
  fun check(){handler.post{if(active){
   val disconnected=!host.online()
   if(disconnected&&!offline){
    web?.stopLoading();web?.visibility=View.INVISIBLE;loading=false;failed=true
    host.toast(t("No internet connection. Connect and tap Retry.","Δεν υπάρχει σύνδεση στο διαδίκτυο. Συνδεθείτε και πατήστε Επανάληψη."))
   }
   offline=disconnected
  }}}
  val callback=object:ConnectivityManager.NetworkCallback(){
   override fun onAvailable(network:Network){check()}
   override fun onLost(network:Network){check()}
   override fun onCapabilitiesChanged(network:Network,capabilities:NetworkCapabilities){check()}
  }
  cm.registerDefaultNetworkCallback(callback)
  onDispose{active=false;cm.unregisterNetworkCallback(callback)}
 }
 fun navigate(url:String){
  lastUrl=url
  offline=!host.online()
  if(offline){failed=true;loading=false;web?.visibility=View.INVISIBLE;host.toast(t("Offline. This meteoblue page requires internet.","Εκτός σύνδεσης. Αυτή η σελίδα meteoblue απαιτεί διαδίκτυο."));return}
  failed=false;loading=true;web?.loadUrl(url)
 }
 BackHandler(enabled=fullForecast&&site.widget.isNotBlank()){navigate(site.widget)}
 DisposableEffect(Unit){onDispose{web?.stopLoading();web?.destroy();web=null}}
 Column(modifier.fillMaxWidth()){
  if(site.widget.isNotBlank())Row(Modifier.fillMaxWidth().padding(horizontal=16.dp),horizontalArrangement=Arrangement.End){
   if(site.widget.isNotBlank())TextButton(onClick={navigate(if(fullForecast)site.widget else site.page(lang))}){Text(if(fullForecast)t("Compact summary","Συνοπτική προβολή") else t("Full data & explanations","Πλήρη δεδομένα & επεξηγήσεις"))}
  }
  if(loading)LinearProgressIndicator(Modifier.fillMaxWidth())
  Box(Modifier.fillMaxWidth().height(if(failed||offline)420.dp else pageHeight.dp)){
  AndroidView(modifier=Modifier.fillMaxSize(),factory={context->WebView(context).also{v->
   web=v
   v.settings.javaScriptEnabled=true
   v.settings.domStorageEnabled=true
   v.settings.allowFileAccess=false
   v.settings.allowContentAccess=false
   v.settings.mixedContentMode=WebSettings.MIXED_CONTENT_NEVER_ALLOW
   v.settings.setSupportZoom(true);v.settings.builtInZoomControls=true;v.settings.displayZoomControls=false
   v.settings.useWideViewPort=true;v.settings.loadWithOverviewMode=true
   v.settings.cacheMode=WebSettings.LOAD_NO_CACHE
   v.settings.setGeolocationEnabled(false)
   v.settings.setSupportMultipleWindows(true)
   CookieManager.getInstance().setAcceptThirdPartyCookies(v,false)
   v.webViewClient=object:WebViewClient(){
    override fun shouldOverrideUrlLoading(view:WebView,request:WebResourceRequest):Boolean{
     if(!request.isForMainFrame)return false
     val uri=request.url
     if(!host.online()){navigate(uri.toString());return true}
     if(ForecastLink.isInternal(uri.toString()))return false
     if(uri.scheme in listOf("https","http"))host.open(uri.toString())
     return true
    }
    override fun onPageStarted(view:WebView,url:String,favicon:android.graphics.Bitmap?){
     lastUrl=url;offline=!host.online();loading=true;failed=false;pageHeight=900;alertReadAt=0;alertHandled=false;SeeingAlerts.clear(host)
     if(offline){view.stopLoading();view.visibility=View.INVISIBLE;failed=true;loading=false}
     fullForecast=ForecastLink.isInternal(url)&&!Uri.parse(url).path.orEmpty().contains("/widget/seeing")
    }
    override fun onPageFinished(view:WebView,url:String){
     loading=false;alertReadAt=System.currentTimeMillis()
     if(ForecastLink.isInternal(url)&&!Uri.parse(url).path.orEmpty().contains("/widget/seeing"))view.evaluateJavascript(SeeingFocus.script,null)
    }
    override fun onReceivedError(view:WebView,request:WebResourceRequest,error:WebResourceError){if(request.isForMainFrame){view.visibility=View.INVISIBLE;offline=!host.online();failed=true;loading=false;host.toast(t("Forecast unavailable. Check your internet connection.","Η πρόγνωση δεν είναι διαθέσιμη. Ελέγξτε τη σύνδεση."))}}
    override fun onReceivedHttpError(view:WebView,request:WebResourceRequest,response:WebResourceResponse){if(request.isForMainFrame){view.visibility=View.INVISIBLE;failed=true;loading=false}}
   }
   v.webChromeClient=object:WebChromeClient(){
    override fun onCreateWindow(view:WebView,isDialog:Boolean,isUserGesture:Boolean,resultMsg:android.os.Message):Boolean{
     if(!isUserGesture)return false
     val popup=WebView(view.context)
     popup.settings.allowFileAccess=false;popup.settings.allowContentAccess=false
     var routed=false
     fun route(url:String){
      if(routed||url=="about:blank")return
      routed=true
      if(ForecastLink.isInternal(url))navigate(url)
      else if(Uri.parse(url).scheme=="https")host.open(url)
      popup.stopLoading();popup.post{popup.destroy()}
     }
     popup.webViewClient=object:WebViewClient(){
      override fun shouldOverrideUrlLoading(child:WebView,request:WebResourceRequest):Boolean{route(request.url.toString());return true}
      override fun onPageStarted(child:WebView,url:String,favicon:android.graphics.Bitmap?){route(url)}
     }
     (resultMsg.obj as WebView.WebViewTransport).webView=popup
     resultMsg.sendToTarget()
     return true
    }
   }
   if(host.online())v.loadUrl(site.page(lang))else{loading=false;failed=true;host.toast(t("Offline. Saved locations remain available.","Εκτός σύνδεσης. Οι αποθηκευμένες τοποθεσίες παραμένουν διαθέσιμες."))}
  }},update={v->
   v.visibility=if(failed||offline)View.INVISIBLE else View.VISIBLE
   if(red){val paint=Paint();paint.colorFilter=ColorMatrixColorFilter(ColorMatrix(floatArrayOf(.25f,.50f,.15f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f,0f,1f,0f)));v.setLayerType(View.LAYER_TYPE_HARDWARE,paint)}else v.setLayerType(View.LAYER_TYPE_NONE,null)
  })
  if(failed||offline)Column(Modifier.fillMaxSize().padding(24.dp),verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally){
   Text(if(offline)t("No internet connection","Δεν υπάρχει σύνδεση στο διαδίκτυο") else t("Forecast unavailable","Η πρόγνωση δεν είναι διαθέσιμη"),style=MaterialTheme.typography.titleLarge)
   Spacer(Modifier.height(12.dp))
   Text(if(offline)t("Connect to Wi-Fi or mobile data, then tap Retry. Saved locations and the guide remain available.","Συνδεθείτε σε Wi-Fi ή δεδομένα κινητής και πατήστε Επανάληψη. Οι αποθηκευμένες τοποθεσίες και ο οδηγός παραμένουν διαθέσιμα.") else t("The forecast could not be loaded. Please try again.","Δεν ήταν δυνατή η φόρτωση της πρόγνωσης. Δοκιμάστε ξανά."))
   Spacer(Modifier.height(16.dp))
   Button(onClick={navigate(lastUrl)}){Text(t("Retry","Επανάληψη"))}
  }
  }
  Row(Modifier.fillMaxWidth().padding(horizontal=12.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
   TextButton(onClick={host.open("https://www.meteoblue.com/en/weather/week/index")}){Text("meteoblue ↗")}
  if(fullForecast&&!failed&&!offline)TextButton(enabled=!loading,onClick={
   web?.evaluateJavascript("window.seeingExpected={lat:${site.lat},lon:${site.lon}};window.seeingSiteName="+org.json.JSONObject.quote(site.name)+";\n"+host.assets.open("export-table.js").bufferedReader().use{it.readText()}){raw->host.exportTable(raw)}
  }){Text(t("Export table as image","Εξαγωγή πίνακα ως εικόνα"))}
  }
 }
}
