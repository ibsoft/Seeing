package org.ibsoft.seeing

import android.location.Geocoder
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import java.util.Locale

@Composable internal fun SiteDialog(host:MainActivity,lang:String,initial:Site?,onDismiss:()->Unit,onSave:(Site)->Unit){
 fun t(a:String,b:String)=if(lang=="el")b else a
 var name by remember{mutableStateOf(initial?.name?:"")}
 var lat by remember{mutableStateOf(initial?.lat?.toString()?:"")}
 var lon by remember{mutableStateOf(initial?.lon?.toString()?:"")}
 var query by remember{mutableStateOf("")}
 var results by remember{mutableStateOf<List<Site>>(emptyList())}
 var busy by remember{mutableStateOf(false)}
 val scope=rememberCoroutineScope()
 AlertDialog(onDismissRequest=onDismiss,title={Text(if(initial==null)t("Add observing site","Προσθήκη τόπου παρατήρησης") else t("Edit observing site","Αλλαγή τόπου παρατήρησης"))},text={
  Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)){
   OutlinedTextField(query,{query=it},label={Text(t("Town or place","Πόλη ή τοποθεσία"))},singleLine=true,modifier=Modifier.fillMaxWidth())
   OutlinedButton(enabled=!busy&&query.trim().length>=2,onClick={
    if(!host.online()){host.toast(t("Search needs internet. Coordinates work offline.","Η αναζήτηση απαιτεί διαδίκτυο. Οι συντεταγμένες λειτουργούν χωρίς σύνδεση."));return@OutlinedButton}
    busy=true;scope.launch{
     val found=withContext(Dispatchers.IO){runCatching{
      @Suppress("DEPRECATION") val addresses=Geocoder(host,Locale.forLanguageTag(lang)).getFromLocationName(query.trim(),5)?:emptyList()
      addresses.map{a->Site(name=listOfNotNull(a.locality?:a.featureName?:query,a.adminArea,a.countryName).distinct().joinToString(", ").take(80),lat=a.latitude,lon=a.longitude)}
     }.getOrNull()}
     busy=false;results=found?:emptyList()
     if(results.isEmpty())host.toast(t("No places found. Try a different name or enter coordinates.","Δεν βρέθηκαν τοποθεσίες. Δοκιμάστε άλλο όνομα ή εισαγάγετε συντεταγμένες."))
    }
   }){Text(if(busy)t("Searching…","Αναζήτηση…") else t("Search places","Αναζήτηση τοποθεσίας"))}
   results.forEach{s->TextButton(onClick={name=s.name;lat=s.lat.toString();lon=s.lon.toString();results=emptyList()}){Text("${s.name}\n${s.coordinates}")}}
   HorizontalDivider()
   OutlinedTextField(name,{name=it.take(80)},label={Text(t("Location name","Όνομα τοποθεσίας"))},singleLine=true,modifier=Modifier.fillMaxWidth())
   OutlinedTextField(lat,{lat=it},label={Text(t("Latitude (−90 to 90)","Γεωγρ. πλάτος (−90 έως 90)"))},singleLine=true,modifier=Modifier.fillMaxWidth())
   OutlinedTextField(lon,{lon=it},label={Text(t("Longitude (−180 to 180)","Γεωγρ. μήκος (−180 έως 180)"))},singleLine=true,modifier=Modifier.fillMaxWidth())
   Text(t("Decimal degrees; south and west are negative. Changing coordinates disconnects the old widget.","Δεκαδικές μοίρες· νότια και δυτικά είναι αρνητικά. Η αλλαγή συντεταγμένων αποσυνδέει το παλιό widget."),style=MaterialTheme.typography.bodySmall)
  }
 },confirmButton={TextButton(onClick={
  val latitude=lat.trim().replace(',','.').toDoubleOrNull();val longitude=lon.trim().replace(',','.').toDoubleOrNull()
  val s=runCatching{Site(id=initial?.id?:java.util.UUID.randomUUID().toString(),name=name.trim(),lat=latitude?:Double.NaN,lon=longitude?:Double.NaN)}.getOrNull()
  if(s==null)host.toast(t("Enter a name and valid latitude/longitude.","Εισαγάγετε όνομα και έγκυρο γεωγραφικό πλάτος/μήκος."))else onSave(s)
 }){Text(t("Save","Αποθήκευση"))}},dismissButton={TextButton(onClick=onDismiss){Text(t("Cancel","Ακύρωση"))}})
}

@Composable internal fun WidgetDialog(host:MainActivity,lang:String,site:Site,onDismiss:()->Unit,onSave:(String)->Unit){
 fun t(a:String,b:String)=if(lang=="el")b else a
 var code by remember{mutableStateOf(site.widget)}
 var confirm by remember{mutableStateOf(false)}
 AlertDialog(onDismissRequest=onDismiss,title={Text(t("Connect meteoblue","Σύνδεση meteoblue"))},text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
  Text("${site.name}\n${site.coordinates}",color=MaterialTheme.colorScheme.primary)
  Text(t("1. Open the configurator and sign in to meteoblue. Keep the location fixed to this observing site.\n2. Copy the generated iframe code and paste it here. Its original language and location are preserved.","1. Ανοίξτε τη ρύθμιση και συνδεθείτε στο meteoblue. Κρατήστε σταθερή τη θέση σε αυτό τον τόπο παρατήρησης.\n2. Αντιγράψτε τον κώδικα iframe και επικολλήστε τον εδώ. Διατηρούνται η αρχική γλώσσα και τοποθεσία."))
  OutlinedButton(onClick={host.open(site.configure(lang))}){Text(t("Open widget configurator ↗","Άνοιγμα ρύθμισης widget ↗"))}
  OutlinedTextField(code,{code=it.take(16000)},label={Text(t("Embed code or widget URL","Κώδικας ή σύνδεσμος widget"))},modifier=Modifier.fillMaxWidth().heightIn(min=100.dp,max=160.dp))
  Row{Checkbox(confirm,{confirm=it});Text(t("I checked that this widget is for ${site.name}.","Επιβεβαιώνω ότι το widget αφορά: ${site.name}."),Modifier.padding(top=10.dp))}
  Text(t("The code is stored locally. Only the official meteoblue widget URL is loaded; pasted scripts are never executed.","Ο κώδικας αποθηκεύεται τοπικά. Φορτώνεται μόνο ο επίσημος σύνδεσμος widget meteoblue· δεν εκτελούνται επικολλημένα scripts."),style=MaterialTheme.typography.bodySmall)
 }},confirmButton={TextButton(enabled=confirm,onClick={
  val url=runCatching{WidgetLink.parse(code)}
  if(url.isSuccess)onSave(url.getOrThrow())else host.toast(t("Paste a fixed-location meteoblue Seeing widget. Automatic IP location cannot represent a saved site.","Επικολλήστε widget Seeing meteoblue σταθερής θέσης. Η αυτόματη θέση IP δεν αντιστοιχεί σε αποθηκευμένο τόπο."))
 }){Text(t("Connect","Σύνδεση"))}},dismissButton={TextButton(onClick=onDismiss){Text(t("Cancel","Ακύρωση"))}})
}
