/* ===== Blue / white chart helpers (Chart.js 4) ===== */
Chart.defaults.font.family="'Inter',sans-serif";
Chart.defaults.color='#64748b';
Chart.defaults.plugins.legend.labels.usePointStyle=true;
Chart.defaults.plugins.legend.labels.boxWidth=8;
Chart.defaults.plugins.tooltip.backgroundColor='#0a2a6b';
Chart.defaults.plugins.tooltip.padding=12;
Chart.defaults.plugins.tooltip.cornerRadius=10;

const STATUS=[
 {key:'assigned',   label:'Assigned',     color:'#93c5fd'},
 {key:'inProgress', label:'In Progress',  color:'#3b82f6'},
 {key:'taskDone',   label:'Task Done',    color:'#22d3ee'},
 {key:'testingDone',label:'Testing Done', color:'#1e40af'},
 {key:'commitDone', label:'Commit Done',  color:'#10b981'},
 {key:'onHold',     label:'On Hold',      color:'#f59e0b'}
];
const BLUES=['#0a2a6b','#1450c8','#3b82f6','#60a5fa','#93c5fd','#bfdbfe'];
const PRIO_COLORS=['#e11d48','#f97316','#3b82f6','#94a3b8'];
const AGE_COLORS=['#10b981','#facc15','#f97316','#e11d48'];

const centerText={id:'centerText',afterDraw(chart,args,opts){
  if(!opts||!opts.text)return;
  const {ctx,chartArea:{left,right,top,bottom}}=chart;
  ctx.save();ctx.textAlign='center';ctx.textBaseline='middle';
  ctx.fillStyle='#0a2a6b';ctx.font=(opts.size||20)+'px Inter, sans-serif';ctx.font='800 '+(opts.size||20)+'px Inter, sans-serif';
  ctx.fillText(opts.text,(left+right)/2,(top+bottom)/2-(opts.sub?6:0));
  if(opts.sub){ctx.fillStyle='#64748b';ctx.font='500 11px Inter, sans-serif';ctx.fillText(opts.sub,(left+right)/2,(top+bottom)/2+14);}
  ctx.restore();}};

function grad(base){return function(c){
  const {ctx,chartArea}=c.chart; if(!chartArea)return base;
  const g=ctx.createLinearGradient(0,chartArea.bottom,0,chartArea.top);
  g.addColorStop(0,base+'88');g.addColorStop(1,base);return g;};}
function el(id){return document.getElementById(id);}

/* small doughnut inside a project card, % complete in centre */
function projectDoughnut(id,s){
  const c=el(id);if(!c)return;
  const vals=STATUS.map(x=>s[x.key]);const empty=vals.every(v=>v===0);
  new Chart(c,{type:'doughnut',
    data:{labels:empty?['No tasks']:STATUS.map(x=>x.label),
      datasets:[{data:empty?[1]:vals,backgroundColor:empty?['#e2e8f0']:STATUS.map(x=>x.color),borderWidth:3,borderColor:'#fff',hoverOffset:4}]},
    options:{cutout:'72%',maintainAspectRatio:false,plugins:{legend:{display:false},tooltip:{enabled:!empty},centerText:{text:s.completion+'%',size:17}}},
    plugins:[centerText]});
}

/* big doughnut by status (counts map {label:count}) */
function statusDoughnut(id,counts,centerLabel){
  const c=el(id);if(!c)return;
  const labels=Object.keys(counts),vals=Object.values(counts),total=vals.reduce((a,b)=>a+b,0);
  new Chart(c,{type:'doughnut',
    data:{labels:labels,datasets:[{data:total?vals:[1],backgroundColor:total?STATUS.map(x=>x.color):['#e2e8f0'],borderWidth:4,borderColor:'#fff',hoverOffset:8}]},
    options:{cutout:'68%',maintainAspectRatio:false,plugins:{legend:{position:'bottom'},centerText:{text:String(total),sub:centerLabel||'Tasks',size:28}}},
    plugins:[centerText]});
}

/* PROJECT-WISE stacked bar - one bar per project, split by task status */
function projectStackedBar(id,stats){
  const c=el(id);if(!c)return;
  new Chart(c,{type:'bar',
    data:{labels:stats.map(s=>s.name),
      datasets:STATUS.map(x=>({label:x.label,data:stats.map(s=>s[x.key]),backgroundColor:grad(x.color),borderRadius:6,borderSkipped:false,maxBarThickness:46}))},
    options:{maintainAspectRatio:false,interaction:{mode:'index',intersect:false},
      scales:{x:{stacked:true,grid:{display:false}},y:{stacked:true,beginAtZero:true,ticks:{precision:0},grid:{color:'#eaf1ff'}}},
      plugins:{legend:{position:'bottom'}}}});
}

/* project-wise completion % (horizontal) */
function completionBars(id,stats){
  const c=el(id);if(!c)return;
  new Chart(c,{type:'bar',
    data:{labels:stats.map(s=>s.name),datasets:[{label:'Completion %',data:stats.map(s=>s.completion),backgroundColor:stats.map((s,i)=>BLUES[i%BLUES.length]),borderRadius:10,maxBarThickness:26}]},
    options:{indexAxis:'y',maintainAspectRatio:false,scales:{x:{max:100,beginAtZero:true,grid:{color:'#eaf1ff'},ticks:{callback:v=>v+'%'}},y:{grid:{display:false}}},plugins:{legend:{display:false}}}});
}

/* generic single-series vertical bar from a map */
function mapBar(id,map,colors,label){
  const c=el(id);if(!c)return;
  const cols=Array.isArray(colors)?colors:[colors];
  new Chart(c,{type:'bar',
    data:{labels:Object.keys(map),datasets:[{label:label||'Tasks',data:Object.values(map),backgroundColor:Object.keys(map).map((k,i)=>cols[i%cols.length]),borderRadius:10,maxBarThickness:52}]},
    options:{maintainAspectRatio:false,scales:{x:{grid:{display:false}},y:{beginAtZero:true,ticks:{precision:0},grid:{color:'#eaf1ff'}}},plugins:{legend:{display:false}}}});
}

function mapDoughnut(id,map,colors,centerLabel){
  const c=el(id);if(!c)return;
  const vals=Object.values(map),total=vals.reduce((a,b)=>a+b,0);
  new Chart(c,{type:'doughnut',
    data:{labels:Object.keys(map),datasets:[{data:total?vals:[1],backgroundColor:total?colors:['#e2e8f0'],borderWidth:4,borderColor:'#fff',hoverOffset:8}]},
    options:{cutout:'66%',maintainAspectRatio:false,plugins:{legend:{position:'bottom'},centerText:{text:String(total),sub:centerLabel||'',size:26}}},
    plugins:[centerText]});
}

/* employee workload: stacked pending / on hold / completed */
function workloadBar(id,emp){
  const c=el(id);if(!c)return;
  new Chart(c,{type:'bar',
    data:{labels:emp.map(e=>e.name),datasets:[
      {label:'Pending',data:emp.map(e=>e.pending),backgroundColor:grad('#3b82f6'),borderRadius:6,borderSkipped:false,maxBarThickness:40},
      {label:'On Hold',data:emp.map(e=>e.onHold),backgroundColor:grad('#f59e0b'),borderRadius:6,borderSkipped:false,maxBarThickness:40},
      {label:'Completed',data:emp.map(e=>e.completed),backgroundColor:grad('#10b981'),borderRadius:6,borderSkipped:false,maxBarThickness:40}]},
    options:{maintainAspectRatio:false,interaction:{mode:'index',intersect:false},
      scales:{x:{stacked:true,grid:{display:false}},y:{stacked:true,beginAtZero:true,ticks:{precision:0},grid:{color:'#eaf1ff'}}},plugins:{legend:{position:'bottom'}}}});
}

/* productivity score (0-100) per employee */
function scoreBars(id,emp){
  const c=el(id);if(!c)return;
  new Chart(c,{type:'bar',
    data:{labels:emp.map(e=>e.name),datasets:[{label:'Productivity score',data:emp.map(e=>e.score),backgroundColor:emp.map((e,i)=>BLUES[(i+1)%BLUES.length]),borderRadius:10,maxBarThickness:28}]},
    options:{indexAxis:'y',maintainAspectRatio:false,scales:{x:{max:100,beginAtZero:true,grid:{color:'#eaf1ff'}},y:{grid:{display:false}}},plugins:{legend:{display:false}}}});
}
