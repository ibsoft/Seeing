(() => {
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
   if(!visible(tr) || Number(tr.dataset.day)>2)continue;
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
