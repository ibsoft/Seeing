package org.ibsoft.seeing
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
@Composable internal fun Guide(lang:String){
 fun t(a:String,b:String)=if(lang=="el")b else a
 val items=listOf(
 t("Atmospheric seeing","Ατμοσφαιρικό seeing") to t("Turbulence distorts incoming starlight. Smaller predicted arcsecond values generally indicate finer potential resolution. These are forecasts, not measurements at your telescope.","Η τύρβη παραμορφώνει το φως των άστρων. Μικρότερες προβλεπόμενες τιμές σε δευτερόλεπτα τόξου συνήθως υποδηλώνουν καλύτερη δυνητική ανάλυση. Πρόκειται για προγνώσεις, όχι μετρήσεις στο τηλεσκόπιό σας."),
 t("Clear is not always steady","Καθαρός δεν σημαίνει σταθερός") to t("Cloud cover and seeing describe different conditions. A cloudless sky may still blur planetary detail. Check both before planning high-resolution imaging.","Η νεφοκάλυψη και το seeing περιγράφουν διαφορετικές συνθήκες. Ένας ανέφελος ουρανός μπορεί να θολώνει τις πλανητικές λεπτομέρειες. Ελέγξτε και τα δύο πριν από λήψεις υψηλής ανάλυσης."),
 t("Local effects matter","Οι τοπικές συνθήκες μετρούν") to t("Warm roofs, nearby buildings, the telescope's temperature and a target low above the horizon can degrade the view. Compare the forecast with actual observations.","Ζεστές στέγες, γειτονικά κτίρια, η θερμοκρασία του τηλεσκοπίου και το μικρό ύψος του στόχου μπορεί να υποβαθμίσουν την εικόνα. Συγκρίνετε την πρόγνωση με πραγματικές παρατηρήσεις."),
 t("One widget per observing site","Ένα widget ανά τόπο παρατήρησης") to t("The full forecast opens for any saved coordinates. The optional compact widget is fixed to a location and needs its own official embed code. Seeing never substitutes Athens data for another site.","Η πλήρης πρόγνωση ανοίγει για κάθε αποθηκευμένη θέση. Το προαιρετικό συνοπτικό widget αντιστοιχεί σε σταθερή θέση και χρειάζεται δικό του επίσημο κώδικα. Δεν εμφανίζονται δεδομένα Αθήνας για άλλο τόπο."),
 t("Online forecasts, offline places","Προγνώσεις online, τοποθεσίες offline") to t("Saved sites and this guide remain available offline. The provider controls the forecast period, update times and widget language. Forecast data is not downloaded into an offline dataset.","Οι αποθηκευμένες τοποθεσίες και ο οδηγός παραμένουν διαθέσιμα χωρίς σύνδεση. Ο πάροχος καθορίζει το διάστημα πρόγνωσης, την ενημέρωση και τη γλώσσα του widget. Δεν αποθηκεύεται σύνολο δεδομένων πρόγνωσης για χρήση offline.")
 )
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
  Text(t("Read the sky","Διαβάζοντας τον ουρανό"),style=MaterialTheme.typography.headlineMedium)
  Text(t("A field guide for a better observing night.","Ένας πρακτικός οδηγός για καλύτερη παρατήρηση."),color=MaterialTheme.colorScheme.onSurfaceVariant)
  items.forEach{(title,body)->Surface(shape=RoundedCornerShape(20.dp),color=MaterialTheme.colorScheme.surface,border=BorderStroke(1.dp,MaterialTheme.colorScheme.outline)){Column(Modifier.padding(20.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){Text(title,style=MaterialTheme.typography.titleLarge,color=MaterialTheme.colorScheme.primary);Text(body,style=MaterialTheme.typography.bodyLarge)}}}
 }
}
