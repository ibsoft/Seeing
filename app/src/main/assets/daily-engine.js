var SeeingDaily = {
 grade(r){
 const keys=['low','mid','high','arcseconds','index1','index2','jet','humidity'];
 if(keys.some(k=>!Number.isFinite(r[k])))return 'unknown';
 if(r.arcseconds<=0||r.jet<0)return 'unknown';
 const cloud=Math.max(r.low,r.mid,r.high),index=Math.min(r.index1,r.index2);
 if(cloud>=70||index<=2||r.arcseconds>2.5)return 'poor';
 return cloud<=20&&index>=4&&r.arcseconds<=1.5&&r.jet>=5&&r.jet<=20&&r.humidity<85?'good':'mixed';
 },
 candidate(rows,now,lat,lon){
  const good=rows.filter(r=>r.epoch>=now&&r.epoch<=now+12*3600&&this.grade(r)==='good'&&this.sunAltitude(r.epoch,lat,lon)<-12);
  return this.windows(good).find(run=>run.length>=2)||[];
 },
 windows(rows){const runs=[];for(const r of rows){const last=runs.at(-1);if(last&&r.epoch-last.at(-1).epoch===3600)last.push(r);else runs.push([r]);}return runs;},
 sunAltitude(epoch,lat,lon){
 const rad=Math.PI/180,d=epoch/86400+2440587.5-2451545;
 const g=(357.529+.98560028*d)*rad,L=(280.459+.98564736*d)*rad;
 const lambda=L+(1.915*Math.sin(g)+.020*Math.sin(2*g))*rad,e=(23.439-.00000036*d)*rad;
 const ra=Math.atan2(Math.cos(e)*Math.sin(lambda),Math.cos(lambda)),dec=Math.asin(Math.sin(e)*Math.sin(lambda));
 const h=(280.46061837+360.98564736629*d+lon)*rad-ra;
 return Math.asin(Math.sin(lat*rad)*Math.sin(dec)+Math.cos(lat*rad)*Math.cos(dec)*Math.cos(h))/rad;
 }
};
