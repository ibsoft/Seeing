(() => {try {
 const table=document.querySelector('.astronomy-table > table.table-seeing');
 if(!table||!table.getClientRects().length)throw Error('Table unavailable');
 const visible=e=>e.getClientRects().length && getComputedStyle(e).visibility!=='hidden' && !e.closest('[hidden],[aria-hidden="true"]');
 const headings=[...table.querySelectorAll(':scope > thead > tr.header-parameter > th')];
 if(headings.length!==14)throw Error('Unrecognised table');
 const loc=window.mb?.settings?.loc;
 if(!loc||!window.seeingExpected||Math.abs(Number(loc.lat)-window.seeingExpected.lat)>.01||Math.abs(Number(loc.lon)-window.seeingExpected.lon)>.01)throw Error('Location mismatch');
 const el=location.pathname.startsWith('/el/'),rows=[];
 for(const row of table.querySelectorAll(':scope > tbody > tr')){
  if(!visible(row))continue;
  const day=row.querySelector(':scope > td.new-day');
  if(day){rows.push({day:day.innerText.replace(/\s+/g,' ').trim()});continue;}
  if(!row.matches('.hour-row[data-hour]'))continue;
  const cells=[...row.children].filter(e=>e.tagName==='TD');
  if(cells.length!==14)throw Error('Unrecognised row');
  rows.push({cells:cells.map((c,i)=>({text:(i===13?c.querySelector('.touch')?.textContent:c.textContent)?.trim().replace(/\s+/g,' ')||'—',background:getComputedStyle(c).backgroundColor,color:getComputedStyle(c).color}))});
 }
 if(!rows.some(r=>r.cells)||rows.length>230)throw Error('Table unavailable');
 const widths=[50,65,65,65,80,60,60,95,90,90,100,80,85,130],width=widths.reduce((a,b)=>a+b,0)+32;
 const height=150+rows.reduce((n,r)=>n+(r.day?100:30),0)+90;
 const canvas=document.createElement('canvas');canvas.width=width;canvas.height=height;
 const ctx=canvas.getContext('2d');ctx.fillStyle='#0b1020';ctx.fillRect(0,0,width,height);
 ctx.fillStyle='#ffd27a';ctx.font='bold 24px sans-serif';ctx.fillText('Seeing · meteoblue',16,32);
 ctx.fillStyle='#e6ebf7';ctx.font='16px sans-serif';
 ctx.fillText((window.seeingSiteName||'')+' · '+Number(loc.lat).toFixed(4)+'°, '+Number(loc.lon).toFixed(4)+'° · '+loc.timezoneName,16,61,width-32);
 ctx.fillText((el?'Εξαγωγή: ':'Exported: ')+new Date().toLocaleString(el?'el-GR':'en-GB',{timeZone:loc.timezoneName}),16,87);
 let y=106;
 const labels=el?['Ώρα','Χαμηλά','Μέσα','Υψηλά','arcsec','Δείκτης 1','Δείκτης 2','Jet*','Βάση km','Κορυφή km','K/100m','Θερμ.*','Υγρασία','Ουρ. σώματα']:['Hour','Low','Mid','High','arcsec','Index 1','Index 2','Jet*','Base km','Top km','K/100m','Temp*','Humidity','Bodies'];
 function header(){let x=16;ctx.font='bold 12px sans-serif';ctx.textAlign='center';for(let i=0;i<14;i++){ctx.fillStyle='#26335a';ctx.fillRect(x,y,widths[i],34);ctx.fillStyle='#ffffff';ctx.fillText(labels[i],x+widths[i]/2,y+22,widths[i]-4);x+=widths[i];}ctx.textAlign='left';y+=34;}
 header();
 function wrap(text,max){const lines=[];let line='';for(const w of text.split(' ')){if(ctx.measureText(line+' '+w).width>max&&line){lines.push(line);line=w;}else line+=(line?' ':'')+w;}if(line)lines.push(line);return lines;}
 for(const row of rows){
  if(row.day){ctx.fillStyle='#18223f';ctx.fillRect(16,y,width-32,66);ctx.fillStyle='#ffffff';ctx.font='15px sans-serif';wrap(row.day,width-52).slice(0,3).forEach((line,i)=>ctx.fillText(line,24,y+20+i*19));y+=66;header();continue;}
  let x=16;ctx.font='15px sans-serif';ctx.textAlign='center';
  for(let i=0;i<14;i++){const c=row.cells[i];ctx.fillStyle='#18223f';ctx.fillRect(x,y,widths[i],30);ctx.fillStyle=c.background;ctx.fillRect(x,y,widths[i],30);ctx.fillStyle=c.color;ctx.fillText(c.text,x+widths[i]/2,y+20,widths[i]-5);ctx.strokeStyle='#47516b';ctx.strokeRect(x,y,widths[i],30);x+=widths[i];}ctx.textAlign='left';y+=30;
 }
 ctx.fillStyle='#9aa7c7';ctx.font='13px sans-serif';ctx.fillText(el?'* Οι μονάδες διατηρούνται από τον πίνακα. Νέφη και υγρασία: %. Οι ώρες είναι τοπικές.':'* Units preserved from the table. Clouds and humidity: %. Times are local.',16,y+26);
 ctx.fillText('Source: www.meteoblue.com · '+(el?'Πρόγνωση, όχι μέτρηση.':'Forecast, not a measurement.'),16,y+49);
 return JSON.stringify({png:canvas.toDataURL('image/png').split(',')[1],width,height});
 }catch(e){return JSON.stringify({error:String(e.message||e)});}})()
