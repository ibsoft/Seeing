(() => {
if(document.getElementById('seeing-daily'))return;
const snapshot=JSON.parse((() => {
 try {
  if(location.protocol!=='https:' || location.hostname!=='www.meteoblue.com' || !/^\/(en|el)\/weather\/(outdoorsports|forecast)\/seeing\//.test(location.pathname)) throw Error('source');
  const table=document.querySelector('.astronomy-table > table.table-seeing');
  if(!table || !table.getClientRects().length) throw Error('table');
  const heads=[...table.querySelectorAll(':scope > thead > tr.header-parameter > th')].map(e=>e.textContent.trim().toLowerCase());
  // Fail closed on an unfamiliar schema instead of treating a shifted column as seeing.
  if(heads.length!==14 || !/arc\s*sec/.test(heads[4]) || heads[5]!=='1' || heads[6]!=='2' || !/jet/.test(heads[7])) throw Error('columns');
  const loc=window.mb?.settings?.loc;
  if(!loc || !Number.isFinite(Number(loc.lat)) || !Number.isFinite(Number(loc.lon)) || !loc.timezoneName) throw Error('location');
  const visible=e=>e.getClientRects().length>0 && getComputedStyle(e).visibility!=='hidden' && getComputedStyle(e).display!=='none' && !e.closest('[hidden],[aria-hidden="true"]');
  const number=s=>{const x=s.trim().replace(/\u2212/g,'-').replace(/,/g,'.');const m=x.match(/^(-?\d+(?:\.\d+)?)\s*(?:%|m\/s|km\/h|mph|°C|°F|K)?$/);return m?Number(m[1]):null;};
  const rows=[];
  for(const tr of table.querySelectorAll(':scope > tbody > tr.hour-row[data-hour]')) {
   if(!visible(tr))continue;
   const td=[...tr.children].filter(e=>e.tagName==='TD');
   if(td.length!==14 || !td[0].classList.contains('time'))throw Error('row');
   const frame=tr.querySelector('.astro-viewer[frame-src]');if(!frame)throw Error('timestamp');
   const u=new URL(frame.getAttribute('frame-src'));const epoch=Number(u.searchParams.get('time'));
   if(!Number.isSafeInteger(epoch)||Math.abs(Number(u.searchParams.get('lat'))-Number(loc.lat))>.002||Math.abs(Number(u.searchParams.get('lon'))-Number(loc.lon))>.002||u.searchParams.get('tz')!==loc.timezoneName)throw Error('row_location');
   const values=td.slice(1,13).map(e=>number(e.textContent));
   const jet=td[7].textContent;const temp=td[11].textContent;
   let wind=values[6];if(wind!==null){if(/km\/h/.test(jet))wind/=3.6;else if(/mph/.test(jet))wind*=.44704;else if(!/m\/s/.test(jet))throw Error('jet_unit');}
   let temperature=values[10];if(temperature!==null){if(/°F/.test(temp))temperature=(temperature-32)*5/9;else if(!/°C/.test(temp))throw Error('temperature_unit');}
   rows.push({epoch,localHour:Number(tr.dataset.hour),low:values[0],mid:values[1],high:values[2],arcseconds:values[3],index1:values[4],index2:values[5],jet:wind,badBottom:values[7],badTop:values[8],badGradient:values[9],temperature,humidity:values[11]});
  }
  if(!rows.length || rows.length>200)throw Error('empty');
  return JSON.stringify({version:1,source:'meteoblue-visible-table',url:location.href,lat:Number(loc.lat),lon:Number(loc.lon),zone:loc.timezoneName,rows});
 } catch(e) {return JSON.stringify({error:String(e.message||e)});}
})()
);
if(snapshot.error)return;
if(window.seeingExpected && (Math.abs(snapshot.lat-window.seeingExpected.lat)>.01 || Math.abs(snapshot.lon-window.seeingExpected.lon)>.01))return;
try {new Intl.DateTimeFormat('en',{timeZone:snapshot.zone}).format();}catch(e){return;}

const el=document.documentElement.lang.startsWith('el') || location.pathname.startsWith('/el/');
const t=(a,b)=>el?b:a;
const root=document.createElement('section');root.id='seeing-daily';
root.style.cssText='padding:16px;margin:12px 0;background:#121a31;color:#e6ebf7;border:1px solid #26335a;border-radius:16px;font:16px/1.6 sans-serif';
const text=(tag,s,parent=root)=>{const e=document.createElement(tag);e.textContent=s;parent.appendChild(e);return e;};
text('h2',t('Daily observing analysis','Ανάλυση παρατήρησης ανά ημέρα'));
text('p',t('Based on the visible meteoblue table. Read at ','Από τον ορατό πίνακα meteoblue. Ανάγνωση στις ')+new Date().toLocaleString(el?'el-GR':'en-GB',{timeZone:snapshot.zone})+' · '+snapshot.zone);
const help=document.createElement('details');root.appendChild(help);
text('summary',t('How to read these conclusions','Πώς προκύπτουν τα συμπεράσματα'),help);
text('p',t('Seeing indices run from 1 (poor) to 5 (excellent), independently of clouds. Smaller arcseconds suggest steadier images, not guaranteed telescope resolution. Cloud layers overlap: their percentages must not be added. Fog is not included. The table warns about jet stream above 20 m/s; the separate help page flags below 5 and above 35 m/s. We use the more cautious 5–20 m/s interval. This is not wind at your telescope. A strong temperature gradient marks a potentially turbulent layer. Humidity alone cannot predict dew.', 'Οι δείκτες seeing κυμαίνονται από 1 (κακό) έως 5 (εξαιρετικό), ανεξάρτητα από τα σύννεφα. Μικρότερη τιμή σε δευτερόλεπτα τόξου υποδηλώνει σταθερότερη εικόνα, όχι εγγυημένη διακριτική ικανότητα. Τα στρώματα νεφών επικαλύπτονται: δεν προσθέτουμε τα ποσοστά τους. Η ομίχλη δεν περιλαμβάνεται. Ο πίνακας προειδοποιεί για αεροχείμαρρο πάνω από 20 m/s· η ξεχωριστή βοήθεια αναφέρει κάτω από 5 και πάνω από 35 m/s. Χρησιμοποιούμε το πιο συντηρητικό διάστημα 5–20 m/s. Δεν είναι ο άνεμος στο τηλεσκόπιο. Μεγάλη θερμοβαθμίδα υποδεικνύει πιθανή ανατάραξη. Η υγρασία μόνη της δεν προβλέπει τη δρόσο.'),help);
text('p',t('App planning rule: a promising hour needs every cloud layer ≤20%, both indices ≥4, seeing ≤1.5 arcsec, jet stream 5–20 m/s and humidity <85%. Clouds ≥70%, either index ≤2 or seeing >2.5 arcsec are unfavourable. Other complete hours are mixed; missing values remain unknown. Only remaining hours with the Sun below −12° count towards the conclusion. Times belong to this location; nights split at midnight. These are planning thresholds, not a meteoblue rating. Target altitude, Moon, fog, ground wind and local turbulence still matter.', 'Κανόνας σχεδιασμού της εφαρμογής: μια υποσχόμενη ώρα χρειάζεται κάθε στρώμα νεφών ≤20%, και τους δύο δείκτες ≥4, seeing ≤1,5 arcsec, αεροχείμαρρο 5–20 m/s και υγρασία <85%. Νέφη ≥70%, οποιοσδήποτε δείκτης ≤2 ή seeing >2,5 arcsec είναι δυσμενή. Οι υπόλοιπες πλήρεις ώρες είναι μέτριες· οι ελλιπείς παραμένουν άγνωστες. Το συμπέρασμα αφορά μόνο ώρες που απομένουν, με τον Ήλιο κάτω από −12°. Οι ώρες είναι τοπικές και οι νύχτες χωρίζονται στα μεσάνυχτα. Πρόκειται για όρια σχεδιασμού, όχι βαθμολογία του meteoblue. Μετρούν επίσης το ύψος του στόχου, η Σελήνη, η ομίχλη, ο επίγειος άνεμος και η τοπική ανατάραξη.'),help);
const a=text('a',t('meteoblue: explanations ↗','meteoblue: επεξηγήσεις ↗'),help);a.href='https://content.meteoblue.com/en/private-customers/website-help/outdoor-and-sports/astronomy-seeing';a.style.color='#7ebdff';
const groups=new Map();let previous=0,invalidRows=0;
for(const r of snapshot.rows){
 if(!Number.isSafeInteger(r.epoch)||r.epoch<=previous){invalidRows++;continue;}previous=r.epoch;
 if(Number(new Intl.DateTimeFormat('en-GB',{timeZone:snapshot.zone,hour:'2-digit',hourCycle:'h23'}).format(new Date(r.epoch*1000)))!==r.localHour){invalidRows++;continue;}

 for(const k of ['low','mid','high','humidity'])if(r[k]!==null&&(!Number.isFinite(r[k])||r[k]<0||r[k]>100))return;
 for(const k of ['index1','index2'])if(r[k]!==null&&(!Number.isInteger(r[k])||r[k]<1||r[k]>5))return;
 const date=new Intl.DateTimeFormat('en-CA',{timeZone:snapshot.zone,year:'numeric',month:'2-digit',day:'2-digit'}).format(new Date(r.epoch*1000));
 if(!groups.has(date))groups.set(date,[]);groups.get(date).push(r);
}
if(invalidRows)text('p',t('Some rows have inconsistent timestamps and were excluded.','Ορισμένες γραμμές έχουν ασυνεπείς χρονικές σημάνσεις και εξαιρέθηκαν.'));
const time=r=>new Date(r.epoch*1000).toLocaleTimeString(el?'el-GR':'en-GB',{timeZone:snapshot.zone,hour:'2-digit',minute:'2-digit',hour12:false});
const range=(rs,k,unit='')=>{const v=rs.map(r=>r[k]).filter(Number.isFinite);return v.length?Math.min(...v).toFixed(1)+'–'+Math.max(...v).toFixed(1)+unit+(v.length<rs.length?t(' (incomplete)',' (ελλιπή)'):''):t('unknown','άγνωστο');};
for(const rs of groups.values()){
 const card=document.createElement('article');root.appendChild(card);card.style.cssText='border-top:1px solid #47516b;padding:12px 0';
 text('h3',new Date(rs[0].epoch*1000).toLocaleDateString(el?'el-GR':'en-GB',{timeZone:snapshot.zone,weekday:'long',day:'numeric',month:'long'}),card);
 const night=rs.filter(r=>r.epoch>=Date.now()/1000-3600&&SeeingDaily.sunAltitude(r.epoch,snapshot.lat,snapshot.lon)<-12);
 const good=night.filter(r=>SeeingDaily.grade(r)==='good');
 const mixed=night.filter(r=>SeeingDaily.grade(r)==='mixed');
 const unknown=night.filter(r=>SeeingDaily.grade(r)==='unknown');
 let conclusion=!night.length?t('No remaining night-time samples for this date.','Δεν υπάρχουν διαθέσιμες νυχτερινές ώρες που απομένουν για αυτή την ημερομηνία.'):good.length?t('A promising window for observing is present. Check the sky and start with moderate magnification.','Υπάρχει υποσχόμενο διάστημα για παρατήρηση. Ελέγξτε τον ουρανό και ξεκινήστε με μέτρια μεγέθυνση.'):mixed.length?t('Conditions are mixed. Short sessions may be worthwhile, but expect interruptions or a less steady image.','Οι συνθήκες είναι μέτριες. Μια σύντομη παρατήρηση μπορεί να αξίζει, με πιθανές διακοπές ή λιγότερο σταθερή εικόνα.'):unknown.length?t('The available values are insufficient for a reliable recommendation.','Οι διαθέσιμες τιμές δεν επαρκούν για αξιόπιστη σύσταση.'):t('The sampled night hours are unfavourable for steady, clear views.','Οι διαθέσιμες νυχτερινές ώρες είναι δυσμενείς για σταθερή, καθαρή εικόνα.');
 text('strong',conclusion,card);
 if(good.length){const runs=SeeingDaily.windows(good);const best=runs.sort((a,b)=>b.length-a.length)[0];text('p',t('Promising samples: ','Υποσχόμενες ώρες: ')+time(best[0])+(best.length>1?'–'+time(best.at(-1)):'')+' ('+best.length+t(' hourly samples).',' ωριαίες τιμές).'),card);}
 text('p',night.length+t(' remaining night samples; ',' νυχτερινές τιμές που απομένουν· ')+unknown.length+t(' incomplete. Ranges below cover all loaded hours of this date.',' ελλιπείς. Τα παρακάτω εύρη καλύπτουν όλες τις φορτωμένες ώρες της ημέρας.'),card);
 const fields=[['low','Low clouds','Χαμηλά νέφη','%'],['mid','Middle clouds','Μέσα νέφη','%'],['high','High clouds','Υψηλά νέφη','%'],['arcseconds','Seeing','Seeing',' arcsec'],['index1','Seeing index 1','Δείκτης seeing 1',' /5'],['index2','Seeing index 2','Δείκτης seeing 2',' /5'],['jet','Jet stream','Αεροχείμαρρος',' m/s'],['humidity','Humidity','Υγρασία','%'],['temperature','Temperature','Θερμοκρασία',' °C'],['badBottom','Turbulent layer base','Βάση στρώματος ανατάραξης',' km'],['badTop','Turbulent layer top','Κορυφή στρώματος ανατάραξης',' km'],['badGradient','Temperature gradient','Θερμοβαθμίδα',' K/100m']];
 const list=document.createElement('ul');card.appendChild(list);for(const [k,en,gr,u] of fields)text('li',t(en,gr)+': '+range(rs,k,u),list);
 if(night.some(r=>r.jet!==null&&(r.jet<5||r.jet>20)))text('p',t('Jet stream is outside our cautious 5–20 m/s interval; the table warns that fast upper-air winds can affect seeing even with clear skies.','Ο αεροχείμαρρος βρίσκεται έξω από το συντηρητικό διάστημα 5–20 m/s· σύμφωνα με τον πίνακα, οι ισχυροί άνεμοι ψηλά μπορεί να επηρεάσουν το seeing ακόμη και με καθαρό ουρανό.'),card);
 if(night.some(r=>r.badGradient>.5))text('p',t('A layer with a temperature gradient above 0.5 K/100 m is present. Read its altitude alongside both seeing indices; conditions near the ground can still differ.','Υπάρχει στρώμα με θερμοβαθμίδα πάνω από 0,5 K/100 m. Εξετάστε το ύψος του μαζί με τους δύο δείκτες seeing· οι συνθήκες κοντά στο έδαφος μπορεί να διαφέρουν.'),card);
 if(night.some(r=>r.humidity>=85))text('p',t('High humidity: watch optics for moisture; dew point is not supplied here.','Υψηλή υγρασία: ελέγχετε τα οπτικά για υγρασία· εδώ δεν παρέχεται σημείο δρόσου.'),card);
}
const candidate=SeeingDaily.candidate([...groups.values()].flat(),Date.now()/1000,snapshot.lat,snapshot.lon);
window.seeingAlertCandidate={ready:true,lat:snapshot.lat,lon:snapshot.lon,zone:snapshot.zone,start:candidate.length?candidate[0].epoch:null,end:candidate.length?candidate.at(-1).epoch:null};
const table=document.querySelector('.astronomy-table');table.parentNode.insertBefore(root,table.nextSibling);
})();
