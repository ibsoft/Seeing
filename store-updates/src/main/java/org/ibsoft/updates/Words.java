package org.ibsoft.updates;
import android.content.Context;
import java.util.Locale;
public final class Words {
 private Words() {}
 static String language(Context c) {
  String pkg=c.getPackageName(), file="settings", key="greek";
  if(pkg.equals("org.jupiterevents"))return c.getSharedPreferences("jupiter",0).getString("language","en");
  if(pkg.equals("org.ibsoft.seeing"))return c.getSharedPreferences("seeing",0).getString("language",Locale.getDefault().getLanguage().equals("el")?"el":"en");
  if(pkg.startsWith("org.marsevents")){String tag=c.getSharedPreferences("language_v1",0).getString("tag","");return android.os.Build.VERSION.SDK_INT<33&&!tag.isEmpty()?tag:c.getResources().getConfiguration().getLocales().get(0).getLanguage();}
  if(pkg.endsWith("astrocalculator"))file="astro";
  if(pkg.endsWith("venusevents"))file="venus";
  if(pkg.endsWith("mercuryevents"))file="mercury";
  if(pkg.endsWith("saturnevents"))file="saturn";
  if(pkg.endsWith("planetaryalerts"))file="planetary";
  return c.getSharedPreferences(file,0).getBoolean(key,false)?"el":"en";
 }
 public static String get(Context c,String key) {
  String lang=language(c);
  if(lang.equals("fr")||lang.equals("es")){boolean fr=lang.equals("fr");switch(key){
   case "title":return fr?"Mises à jour":"Actualizaciones";
   case "check":return fr?"Rechercher des mises à jour":"Buscar actualizaciones";
   case "checking":return fr?"Vérification…":"Comprobando…";
   case "auto":return fr?"Vérification quotidienne automatique":"Comprobación diaria automática";
   case "info":return fr?"Vérification au démarrage et environ une fois par jour en arrière-plan. Android peut la retarder pour économiser la batterie. Une notification par nouvelle version.":"Comprobación al abrir y aproximadamente una vez al día en segundo plano. Android puede retrasarla para ahorrar batería. Una notificación por versión nueva.";
   case "privacy":return fr?"myPlayStore reçoit uniquement des demandes de métadonnées publiques et votre adresse IP. Aucune position, aucun fichier, aucune note ni donnée de santé ne sont transmis. Les fonctions principales restent disponibles hors ligne.":"myPlayStore solo recibe solicitudes de metadatos públicos y su dirección IP. No se envían ubicaciones, archivos, notas ni datos de salud. Las funciones principales siguen disponibles sin conexión.";
   case "available":return fr?"Nouvelle version disponible":"Nueva versión disponible";
   case "current":return fr?"Vous avez la dernière version publiée ou une version plus récente.":"Tiene la última versión publicada o una más reciente.";
   case "unlisted":return fr?"Aucune version publiée disponible sur myPlayStore.":"No hay una versión publicada disponible en myPlayStore.";
   case "offline":return fr?"Vérification impossible. Vérifiez la connexion et réessayez.":"No se pudo comprobar. Revise la conexión e inténtelo de nuevo.";
   case "rate":return fr?"Trop de requêtes. Réessayez dans une minute.":"Demasiadas solicitudes. Reinténtelo en un minuto.";
   case "signature":return fr?"La nouvelle version possède un certificat différent et ne peut pas mettre à jour cette installation.":"La nueva versión tiene un certificado diferente y no puede actualizar esta instalación.";
   case "android":return fr?"La nouvelle version nécessite une version Android plus récente.":"La nueva versión requiere un Android más reciente.";
   case "invalid":return fr?"La fiche ne correspond pas à cette application.":"La ficha no corresponde a esta aplicación.";
   case "never":return fr?"Aucune vérification terminée.":"Aún no se ha completado una comprobación.";
   case "installed":return fr?"Version installée":"Versión instalada";
   case "checked":return fr?"Dernière vérification réussie":"Última comprobación correcta";
   case "download":return fr?"Télécharger et voir les notes de version":"Descargar y ver notas de versión";
   case "store":return fr?"Ouvrir dans myPlayStore":"Abrir en myPlayStore";
   case "permission":return fr?"Notifications Android":"Notificaciones de Android";
   case "enable":return fr?"Activer les notifications":"Activar notificaciones";
   case "allowed":return fr?"Les notifications sont autorisées.":"Las notificaciones están permitidas.";
   case "blocked":return fr?"Android bloque les notifications.":"Android bloquea las notificaciones.";
   case "consent":return fr?"Le téléchargement ouvre le navigateur. Vous devez approuver l’installation.":"La descarga abre el navegador. Debe aprobar la instalación.";
   case "back":return fr?"Retour":"Volver";
  }}
  boolean g=lang.equals("el");
  switch(key) {
   case "title":return g?"Ενημερώσεις εφαρμογής":"App updates";
   case "check":return g?"Έλεγχος για ενημερώσεις":"Check for updates";
   case "checking":return g?"Γίνεται έλεγχος…":"Checking…";
   case "auto":return g?"Αυτόματος καθημερινός έλεγχος":"Automatic daily checks";
   case "info":return g?"Έλεγχος στο άνοιγμα και περίπου μία φορά την ημέρα στο παρασκήνιο. Οι περιορισμοί μπαταρίας Android μπορεί να καθυστερήσουν τον έλεγχο. Μία ειδοποίηση ανά νέα έκδοση.":"Checks on opening and approximately once daily in the background. Android battery restrictions may delay checks. One notification per new version.";
   case "privacy":return g?"Το myPlayStore λαμβάνει μόνο αιτήματα δημόσιων στοιχείων εφαρμογής και τη διεύθυνση IP της σύνδεσης. Δεν στέλνονται τοποθεσία, αρχεία, σημειώσεις ή δεδομένα υγείας. Οι βασικές λειτουργίες παραμένουν διαθέσιμες εκτός σύνδεσης.":"myPlayStore receives only public app-metadata requests and your connection’s IP address. No location, files, notes or health data are sent. Core features remain available offline.";
   case "available":return g?"Διαθέσιμη νέα έκδοση":"New version available";
   case "current":return g?"Έχετε την πιο πρόσφατη δημοσιευμένη έκδοση ή νεότερη.":"You have the latest published version or newer.";
   case "unlisted":return g?"Δεν υπάρχει διαθέσιμη δημοσιευμένη έκδοση στο myPlayStore.":"No published release is currently available on myPlayStore.";
   case "offline":return g?"Δεν ήταν δυνατός ο έλεγχος. Ελέγξτε τη σύνδεση και δοκιμάστε ξανά.":"Could not check the store. Check your connection and try again.";
   case "rate":return g?"Πολλά αιτήματα. Περιμένετε ένα λεπτό και δοκιμάστε ξανά.":"Too many requests. Wait one minute and try again.";
   case "signature":return g?"Η νέα έκδοση έχει διαφορετική υπογραφή και δεν μπορεί να ενημερώσει αυτή την εγκατάσταση.":"The new release has a different signing certificate and cannot update this installation.";
   case "android":return g?"Η νέα έκδοση απαιτεί νεότερη έκδοση Android.":"The new release requires a newer Android version.";
   case "invalid":return g?"Τα στοιχεία δεν αντιστοιχούν σε αυτή την εφαρμογή.":"The listing does not match this app.";
   case "never":return g?"Δεν έχει γίνει ακόμη έλεγχος.":"No check has completed yet.";
   case "installed":return g?"Εγκατεστημένη έκδοση":"Installed version";
   case "checked":return g?"Τελευταίος επιτυχής έλεγχος":"Last successful check";
   case "download":return g?"Λήψη ενημέρωσης & σημειώσεις έκδοσης":"Download update & release notes";
   case "store":return g?"Άνοιγμα στο myPlayStore":"Open in myPlayStore";
   case "permission":return g?"Ρυθμίσεις ειδοποιήσεων Android":"Android notification settings";
   case "enable":return g?"Ενεργοποίηση ειδοποιήσεων":"Enable notifications";
   case "allowed":return g?"Οι ειδοποιήσεις ενημερώσεων επιτρέπονται.":"Update notifications are allowed.";
   case "blocked":return g?"Οι ειδοποιήσεις ενημερώσεων είναι αποκλεισμένες από το Android.":"Update notifications are blocked by Android.";
   case "consent":return g?"Η λήψη ανοίγει στον περιηγητή. Η εγκατάσταση απαιτεί τη δική σας έγκριση.":"Downloads open in your browser. Installation requires your approval.";
   case "back":return g?"Πίσω":"Back";
   default:return key;
  }
 }
}
