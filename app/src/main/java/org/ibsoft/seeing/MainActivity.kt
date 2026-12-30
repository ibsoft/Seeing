package org.ibsoft.seeing

import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import android.Manifest
import android.annotation.SuppressLint
import android.content.*
import android.content.pm.PackageManager
import android.location.*
import android.net.*
import android.os.*
import android.webkit.*
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.*
import java.util.Locale

class MainActivity:ComponentActivity() {
 internal var observingPopup by mutableStateOf<Pair<String,String>?>(null)
 private var alertsPermissionDone:((Boolean)->Unit)?=null
 private val alertsPermission=registerForActivityResult(ActivityResultContracts.RequestPermission()){granted->
  SeeingAlerts.setEnabled(this,granted);alertsPermissionDone?.invoke(granted);alertsPermissionDone=null
  if(!granted)toast(if(language()=="el")"Επιτρέψτε τις ειδοποιήσεις στις ρυθμίσεις Android." else "Allow notifications in Android settings.")
 }
 fun enableSeeingAlerts(value:Boolean,done:(Boolean)->Unit){
  if(value&&Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){alertsPermissionDone=done;alertsPermission.launch(Manifest.permission.POST_NOTIFICATIONS)}
  else{SeeingAlerts.setEnabled(this,value);done(value)}
 }
 private var exportBytes:ByteArray?=null
 private val saveTable=registerForActivityResult(ActivityResultContracts.CreateDocument("image/png")){uri->
  val bytes=exportBytes;exportBytes=null
  if(uri!=null&&bytes!=null)lifecycleScope.launch{
   val saved=withContext(Dispatchers.IO){runCatching{contentResolver.openOutputStream(uri)?.use{it.write(bytes)}?:error("No output stream")}.isSuccess}
   toast(if(saved){if(language()=="el")"Ο πίνακας αποθηκεύτηκε ως εικόνα." else "Table saved as an image."}else{if(language()=="el")"Δεν ήταν δυνατή η αποθήκευση της εικόνας." else "Could not save the image."})
  }
 }
 fun exportTable(raw:String?){
  runCatching{
   require(raw!=null&&raw.length<16000000)
   val json=org.json.JSONObject(org.json.JSONTokener(raw).nextValue() as String)
   require(!json.has("error"))
   val bytes=android.util.Base64.decode(json.getString("png"),android.util.Base64.DEFAULT)
   require(bytes.size>8&&bytes.take(8)==listOf(137,80,78,71,13,10,26,10).map{it.toByte()})
   exportBytes=bytes
   saveTable.launch("Seeing-forecast-${java.time.LocalDate.now()}.png")
  }.onFailure{exportBytes=null;toast(if(language()=="el")"Ο πίνακας δεν είναι έτοιμος για εξαγωγή. Περιμένετε τη φόρτωση και δοκιμάστε ξανά." else "The table is not ready to export. Wait for it to load and try again.")}
 }

 private var gpsListener:LocationListener?=null
 private var gpsDone:((Location?)->Unit)?=null
 private val handler=Handler(Looper.getMainLooper())
 private val expire=Runnable { finishGps(null) }
 private var afterPermission:(()->Unit)?=null
 private val requestPermission=registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){ result ->
  if(result.values.any{it}) afterPermission?.invoke() else {toast(if(language()=="el")"Δεν δόθηκε άδεια τοποθεσίας. Μπορείτε να εισαγάγετε συντεταγμένες." else "Location permission denied. You can enter coordinates instead.");finishGps(null)}
  afterPermission=null
 }
 fun language()=getSharedPreferences("seeing",0).getString("language",null) ?: if(Locale.getDefault().language=="el")"el" else "en"
 fun toast(s:String){Toast.makeText(this,s,Toast.LENGTH_LONG).show()}
 fun online():Boolean {val cm=getSystemService(ConnectivityManager::class.java);return cm.getNetworkCapabilities(cm.activeNetwork)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)==true}
 fun open(url:String){runCatching{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url)))}.onFailure{toast(if(language()=="el")"Δεν υπάρχει διαθέσιμος περιηγητής." else "No browser available.")}}
 fun gps(done:(Location?)->Unit){
  finishGps(null);gpsDone=done
  if(checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)!=PackageManager.PERMISSION_GRANTED && checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED){afterPermission={startGps()};requestPermission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION))}else startGps()
 }
 @SuppressLint("MissingPermission") private fun startGps(){
  val lm=getSystemService(LocationManager::class.java)
  val fine=checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED
  val providers=listOf(LocationManager.GPS_PROVIDER,LocationManager.NETWORK_PROVIDER).filter{lm.isProviderEnabled(it)&&(fine||it!=LocationManager.GPS_PROVIDER)}
  if(providers.isEmpty()){toast(if(language()=="el")"Ενεργοποιήστε την τοποθεσία στις ρυθμίσεις της συσκευής ή εισαγάγετε συντεταγμένες." else "Enable device location or enter coordinates.");finishGps(null);return}
  val listener=object:LocationListener {override fun onLocationChanged(location:Location){if(location.accuracy<=1000f)finishGps(location)} }
  gpsListener=listener
  try{providers.forEach{lm.requestLocationUpdates(it,1000,0f,listener,Looper.getMainLooper())};handler.postDelayed(expire,30000)}catch(_:SecurityException){finishGps(null)}
 }
 private fun finishGps(location:Location?){handler.removeCallbacks(expire);gpsListener?.let{getSystemService(LocationManager::class.java).removeUpdates(it)};gpsListener=null;val f=gpsDone;gpsDone=null;f?.invoke(location)}
 override fun onStop(){super.onStop();if(gpsListener!=null)finishGps(null)}
 override fun onCreate(savedInstanceState:Bundle?){installSplashScreen();super.onCreate(savedInstanceState);org.ibsoft.updates.StoreUpdates.start(this);enableEdgeToEdge(statusBarStyle=SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),navigationBarStyle=SystemBarStyle.dark(android.graphics.Color.TRANSPARENT));setContent{SeeingApp(this)}}
}

private val Night=darkColorScheme(primary=Color(0xFFFFD27A),secondary=Color(0xFF5AA9FF),background=Color(0xFF0B1020),surface=Color(0xFF121A31),surfaceVariant=Color(0xFF18223F),onSurface=Color(0xFFE6EBF7),onBackground=Color(0xFFE6EBF7),onSurfaceVariant=Color(0xFF9AA7C7),outline=Color(0xFF26335A),outlineVariant=Color(0xFF26335A))
private val Red=darkColorScheme(primary=Color(0xFFFF8175),secondary=Color(0xFFDD776D),background=Color(0xFF080000),surface=Color(0xFF190707),surfaceVariant=Color(0xFF2C1010),onSurface=Color(0xFFECA69E),onBackground=Color(0xFFECA69E),onSurfaceVariant=Color(0xFFCA8880),outline=Color(0xFF5A2824))
@Composable private fun Panel(modifier:Modifier=Modifier,content:@Composable ColumnScope.()->Unit){Surface(modifier.fillMaxWidth(),color=MaterialTheme.colorScheme.surface,shape=RoundedCornerShape(20.dp),border=BorderStroke(1.dp,MaterialTheme.colorScheme.outline)){Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp),content=content)}}

@Composable private fun SeeingApp(host:MainActivity){
 val store=remember{SiteStore(host)}
 var lang by rememberSaveable{mutableStateOf(host.language())}
 fun t(en:String,el:String)=if(lang=="el")el else en
 var sites by remember{mutableStateOf(store.read())}
 var selected by rememberSaveable{mutableStateOf(store.preferences.getString("selected",sites.firstOrNull()?.id?:"")?:"")}
 val site=sites.find{it.id==selected}?:sites.firstOrNull()
 var tab by rememberSaveable{mutableIntStateOf(0)}
 var showSplash by rememberSaveable{mutableStateOf(true)}
 var red by rememberSaveable{mutableStateOf(store.preferences.getBoolean("red",false))}
 var editor by remember{mutableStateOf<Site?>(null)}
 var adding by rememberSaveable{mutableStateOf(false)}
 var connect by remember{mutableStateOf<Site?>(null)}
 var deleting by remember{mutableStateOf<Site?>(null)}
 var refreshing by remember{mutableIntStateOf(0)}
 var observingAlerts by remember{mutableStateOf(SeeingAlerts.enabled(host))}
 var gpsBusy by remember{mutableStateOf(false)}
 fun persist(updated:List<Site>,id:String){SeeingAlerts.clear(host);sites=updated;selected=id;store.write(updated,id)}
 MaterialTheme(colorScheme=if(red)Red else Night,typography=SeeingTypography,shapes=Shapes(medium=RoundedCornerShape(18.dp),large=RoundedCornerShape(24.dp))){
  if(showSplash){SeeingSplash(lang,red){showSplash=false};return@MaterialTheme}
  Surface(Modifier.fillMaxSize(),color=MaterialTheme.colorScheme.background){Column(Modifier.fillMaxSize().systemBarsPadding().imePadding()){
   Row(Modifier.fillMaxWidth().padding(horizontal=20.dp,vertical=12.dp),verticalAlignment=Alignment.CenterVertically){
    Image(painterResource(R.drawable.seeing_mark),null,Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)),colorFilter=if(red)androidx.compose.ui.graphics.ColorFilter.tint(Color.Red,androidx.compose.ui.graphics.BlendMode.Modulate)else null)
    Spacer(Modifier.width(10.dp))
    Column(Modifier.weight(1f)){Text("Seeing",style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.SemiBold);Text(t("PLAN YOUR NIGHT","ΣΧΕΔΙΑΣΤΕ ΤΗ ΝΥΧΤΑ ΣΑΣ"),style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.secondary)}
    TextButton(onClick={red=!red;store.preferences.edit().putBoolean("red",red).apply()}){Text(if(red)t("Day mode","Ημέρα") else t("Night mode","Νύχτα"))}
   }
   Box(Modifier.weight(1f)) {when(tab){
    0-> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())){
     Column(Modifier.fillMaxWidth().padding(horizontal=16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
      Surface(color=MaterialTheme.colorScheme.surface,shape=RoundedCornerShape(14.dp)){
       Row(Modifier.fillMaxWidth().padding(start=12.dp,end=4.dp),verticalAlignment=Alignment.CenterVertically){
        Text(site?.name?:t("Choose your observing site","Επιλέξτε τόπο παρατήρησης"),modifier=Modifier.weight(1f),maxLines=1,overflow=androidx.compose.ui.text.style.TextOverflow.Ellipsis,style=MaterialTheme.typography.titleSmall,color=MaterialTheme.colorScheme.primary)
        TextButton(onClick={tab=1}){Text(t("Location","Τοποθεσία"))}
        if(site!=null)IconButton(onClick={if(host.online()){refreshing++}else host.toast(t("Offline. Forecasts need internet.","Εκτός σύνδεσης. Οι προγνώσεις απαιτούν διαδίκτυο."))},modifier=Modifier.semantics{contentDescription=t("Refresh forecast","Ανανέωση πρόγνωσης")}){Text("↻",style=MaterialTheme.typography.headlineSmall)}
       }
      }
     }
     if(site==null){Column(Modifier.fillMaxWidth().padding(24.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
      Text(t("A clearer view of your next observing night.","Μια καλύτερη εικόνα για την επόμενη νύχτα παρατήρησης."),style=MaterialTheme.typography.headlineMedium)
      Text(t("Seeing describes atmospheric steadiness. Clear skies alone do not guarantee sharp planetary images.","Το seeing περιγράφει την ατμοσφαιρική σταθερότητα. Ο καθαρός ουρανός δεν εγγυάται ευκρινείς πλανητικές εικόνες."),color=MaterialTheme.colorScheme.onSurfaceVariant)
      Button(onClick={tab=1;adding=true}){Text(t("Add your first location","Προσθήκη πρώτης τοποθεσίας"))}
     }}else key(site.id,site.widget,refreshing,lang){WidgetView(site,lang,red,host,Modifier.fillMaxWidth())}
    }
    1->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
     Text(t("Your observing sites","Οι τόποι παρατήρησής σας"),style=MaterialTheme.typography.headlineSmall)
     Text(t("Choose a saved site, find a town, or enter exact coordinates.","Επιλέξτε αποθηκευμένη τοποθεσία, βρείτε πόλη ή εισαγάγετε συντεταγμένες."),color=MaterialTheme.colorScheme.onSurfaceVariant)
     Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
      Button(onClick={adding=true}){Text(t("＋ Add location","＋ Προσθήκη"))}
      OutlinedButton(enabled=!gpsBusy,onClick={gpsBusy=true;host.gps{l->gpsBusy=false;if(l==null){host.toast(t("No fresh location fix. Try outside or enter coordinates.","Δεν βρέθηκε πρόσφατη θέση. Δοκιμάστε σε εξωτερικό χώρο ή εισαγάγετε συντεταγμένες."))}else {editor=Site(name=t("GPS observing site","Τόπος παρατήρησης GPS"),lat=l.latitude,lon=l.longitude);host.toast(t("GPS location received. Check the name and save.","Η θέση GPS λήφθηκε. Ελέγξτε το όνομα και αποθηκεύστε."))}}}){Text(if(gpsBusy)t("Locating…","Εντοπισμός…") else t("Use GPS","Χρήση GPS"))}
     }
     if(gpsBusy)LinearProgressIndicator(Modifier.fillMaxWidth())
     sites.forEach{s->Panel{
      Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(s.name,style=MaterialTheme.typography.titleLarge);Text(s.coordinates,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)};if(s.id==site?.id)Text("●",color=MaterialTheme.colorScheme.primary)}
      Text(if(s.widget.isNotBlank())t("Widget connected","Το widget συνδέθηκε") else t("Optional summary not connected","Η προαιρετική σύνοψη δεν έχει συνδεθεί"),style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.secondary)
      Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
       Button(onClick={persist(sites,s.id);tab=0}){Text(t("View","Προβολή"))}
       TextButton(onClick={editor=s}){Text(t("Edit","Αλλαγή"))}
       TextButton(onClick={deleting=s}){Text(t("Delete","Διαγραφή"))}
      }
      TextButton(onClick={connect=s}){Text(t("Connect / replace widget","Σύνδεση / αντικατάσταση widget"))}
     }}
     if(sites.isEmpty())Panel{Text(t("No saved locations yet","Δεν υπάρχουν αποθηκευμένες τοποθεσίες"));Text(t("GPS is requested only when you tap the button. Nothing tracks your location in the background.","Το GPS ζητείται μόνο όταν πατάτε το κουμπί. Δεν γίνεται παρακολούθηση τοποθεσίας στο παρασκήνιο."),color=MaterialTheme.colorScheme.onSurfaceVariant)}
    }
    2->Guide(lang)
    else->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
      Button(onClick={org.ibsoft.updates.StoreUpdates.open(host)},modifier=Modifier.fillMaxWidth()){Text(org.ibsoft.updates.Words.get(host,"check"))}
     Text(t("Observing settings","Ρυθμίσεις παρατήρησης"),style=MaterialTheme.typography.headlineSmall)
     Panel{Text(t("Language","Γλώσσα"),style=MaterialTheme.typography.titleLarge);Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){listOf("en" to "English","el" to "Ελληνικά").forEach{(value,label)->FilterChip(selected=lang==value,onClick={lang=value;store.preferences.edit().putString("language",value).apply()},label={Text(label)})}}}
     Panel{Row(verticalAlignment=Alignment.CenterVertically){Text(t("Night vision","Νυχτερινή όραση"),Modifier.weight(1f));Switch(red,{red=it;store.preferences.edit().putBoolean("red",it).apply()})};Text(t("The red filter also dims the connected widget. Forecast colours will change in night mode.","Το κόκκινο φίλτρο μειώνει και τη φωτεινότητα του widget. Τα χρώματα της πρόγνωσης αλλάζουν στη νυχτερινή λειτουργία."),style=MaterialTheme.typography.bodySmall)}
     Panel{
      Row(verticalAlignment=Alignment.CenterVertically){Text(t("Favourable-condition alerts","Ειδοποιήσεις ευνοϊκών συνθηκών"),Modifier.weight(1f));Switch(observingAlerts,{value->host.enableSeeingAlerts(value){observingAlerts=it}})}
      Text(t("When you open or refresh the table, check for two consecutive favourable night-time samples in the next 12 hours. Uses the same cloud, seeing, jet-stream and humidity limits as the daily analysis.","Όταν ανοίγετε ή ανανεώνετε τον πίνακα, γίνεται έλεγχος για δύο διαδοχικές ευνοϊκές νυχτερινές ώρες στις επόμενες 12 ώρες. Ισχύουν τα ίδια όρια νεφών, seeing, αεροχειμάρρου και υγρασίας με την ημερήσια ανάλυση."))
      Text(t("A popup and Android notification when a window is found, plus a reminder around 30 minutes beforehand. Reminders use the last loaded table, expire after 12 hours and may be delayed by Android. No forecasts are fetched in the background. Open Seeing regularly to refresh.","Αναδυόμενο μήνυμα και ειδοποίηση Android όταν βρεθεί διάστημα, μαζί με υπενθύμιση περίπου 30 λεπτά πριν. Οι υπενθυμίσεις χρησιμοποιούν τον τελευταίο φορτωμένο πίνακα, λήγουν μετά από 12 ώρες και μπορεί να καθυστερήσουν λόγω Android. Δεν γίνεται λήψη πρόγνωσης στο παρασκήνιο. Ανοίγετε τακτικά το Seeing για ανανέωση."),style=MaterialTheme.typography.bodySmall)
      if(observingAlerts)Text(SeeingAlerts.status(host,lang=="el"),style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.primary)
      TextButton(onClick={host.observingPopup=t("Test observing alert","Δοκιμή ειδοποίησης") to t("This is a test popup, not a forecast.","Αυτό είναι δοκιμαστικό αναδυόμενο μήνυμα, όχι πρόγνωση.");if(!SeeingAlerts.test(host))host.toast(t("Notifications are disabled in Android settings.","Οι ειδοποιήσεις είναι απενεργοποιημένες στις ρυθμίσεις Android."))}){Text(t("Test popup & notification","Δοκιμή αναδυόμενου και ειδοποίησης"))}
      TextButton(onClick={host.startActivity(Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,host.packageName))}){Text(t("Android notification settings","Ρυθμίσεις ειδοποιήσεων Android"))}
     }
     Panel{Text(t("Privacy & connection","Απόρρητο & σύνδεση"),style=MaterialTheme.typography.titleLarge);Text(t("Saved locations stay on this device. Opening forecasts shares the selected location with meteoblue. Town search uses Android's geocoding service and may require internet. GPS permission is optional. No background tracking, ads SDK or analytics SDK is included.","Οι τοποθεσίες αποθηκεύονται σε αυτή τη συσκευή. Το άνοιγμα πρόγνωσης κοινοποιεί την επιλεγμένη θέση στο meteoblue. Η αναζήτηση πόλης χρησιμοποιεί την υπηρεσία γεωκωδικοποίησης Android και μπορεί να απαιτεί διαδίκτυο. Το GPS είναι προαιρετικό. Δεν περιλαμβάνεται παρακολούθηση στο παρασκήνιο ή SDK διαφημίσεων και αναλυτικών στοιχείων."));Text(t("The embedded provider may use cookies and its own privacy controls. Widget language follows its original embed configuration.","Ο ενσωματωμένος πάροχος μπορεί να χρησιμοποιεί cookies και δικούς του ελέγχους απορρήτου. Η γλώσσα του widget ακολουθεί την αρχική του ρύθμιση."),style=MaterialTheme.typography.bodySmall)}
     Panel{Text(t("Support Seeing","Υποστήριξη του Seeing"),style=MaterialTheme.typography.titleLarge);Button(onClick={host.open("https://www.paypal.com/paypalme/insbhrs/4EUR")},modifier=Modifier.fillMaxWidth()){Text(t("Buy me a coffee · €4 ↗","Κέρασέ με έναν καφέ · 4 € ↗"))}}
     Panel{Text(t("Credits","Συντελεστές"),style=MaterialTheme.typography.titleLarge);Text("Seeing · 1.2.0\nIoannis (Yannis) A. Bouhras · IBSoft");Text(t("Forecast widget: meteoblue. Independent app; not an official meteoblue product. Interface inspired by MarsEvents.","Widget πρόγνωσης: meteoblue. Ανεξάρτητη εφαρμογή· δεν είναι επίσημο προϊόν meteoblue. Σχεδίαση βασισμένη στο MarsEvents."));TextButton(onClick={host.open("https://business.meteoblue.com/products/plug-and-play-visuals/astronomy-seeing-widget")}){Text(t("meteoblue widget information ↗","Πληροφορίες widget meteoblue ↗"))}}
    }
   }}
   NavigationBar(containerColor=MaterialTheme.colorScheme.surface){listOf("◉" to t("Forecast","Πρόγνωση"),"⌖" to t("Locations","Τοποθεσίες"),"◎" to t("Guide","Οδηγός"),"⚙" to t("Settings","Ρυθμίσεις")).forEachIndexed{i,(icon,label)->NavigationBarItem(selected=tab==i,onClick={tab=i},icon={Text(icon)},label={Text(label,maxLines=1)})}}
  }}
  host.observingPopup?.let{popup->AlertDialog(onDismissRequest={host.observingPopup=null},title={Text(popup.first)},text={Text(popup.second)},confirmButton={TextButton(onClick={host.observingPopup=null;tab=0}){Text(t("View forecast","Προβολή πρόγνωσης"))}},dismissButton={TextButton(onClick={host.observingPopup=null}){Text(t("Close","Κλείσιμο"))}})}
  if(adding||editor!=null)SiteDialog(host,lang,editor,onDismiss={adding=false;editor=null},onSave={s->val old=sites.find{it.id==s.id};val updated=s.copy(widget=if(old!=null&&old.lat==s.lat&&old.lon==s.lon)old.widget else "");persist(sites.filterNot{it.id==s.id}+updated,updated.id);adding=false;editor=null;host.toast(t("Location saved","Η τοποθεσία αποθηκεύτηκε"))})
  connect?.let{s->WidgetDialog(host,lang,s,onDismiss={connect=null},onSave={url->persist(sites.map{if(it.id==s.id)it.copy(widget=url) else it},s.id);connect=null;tab=0;host.toast(t("Widget saved","Το widget αποθηκεύτηκε"))})}
  deleting?.let{s->AlertDialog(onDismissRequest={deleting=null},title={Text(t("Delete location?","Διαγραφή τοποθεσίας;"))},text={Text(s.name)},confirmButton={TextButton(onClick={val remaining=sites.filterNot{it.id==s.id};persist(remaining,if(selected==s.id)remaining.firstOrNull()?.id?:"" else selected);deleting=null;host.toast(t("Location deleted","Η τοποθεσία διαγράφηκε"))}){Text(t("Delete","Διαγραφή"))}},dismissButton={TextButton(onClick={deleting=null}){Text(t("Cancel","Ακύρωση"))}})}
 }
}
