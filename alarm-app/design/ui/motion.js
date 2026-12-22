// Deterministic clip: render(t) draws the app at t seconds.
const $=id=>document.getElementById(id), cl=(x,a=0,b=1)=>Math.min(b,Math.max(a,x)), lerp=(a,b,k)=>a+(b-a)*k;
const io=(a,b,t)=>{t=cl((t-a)/(b-a));return t*t*t*(t*(6*t-15)+10)}, eo=(a,b,t)=>{t=cl((t-a)/(b-a));return 1-Math.pow(1-t,4)};
const spr=(a,t,f=2.1,z=.62)=>t<=a?0:1-Math.exp(-z*6.283*f*(t-a))*(Math.cos(6.283*f*Math.sqrt(1-z*z)*(t-a))+z/Math.sqrt(1-z*z)*Math.sin(6.283*f*Math.sqrt(1-z*z)*(t-a)));
const Q=1.6, T=window.T={tap:2.45,set:2.5,d1:[3.45,4.75],d2:[5.05,7.9],d3:[8.25,9.95],save:8.95+Q,saved:9+Q,blk:[10.25+Q,10.8+Q],thin:[10.75+Q,11.65+Q],ring:11.7+Q,pull:[13.35+Q,14.15+Q],fill:[14.8+Q,16.2+Q],done1:16.35+Q,fly:[16.55+Q,17.1+Q],math:17.05+Q,k:[17.95+Q,18.3+Q,18.65+Q,19.1+Q],ok:19.2+Q,scan:19.8+Q,lock:21.6+Q,close:22.1+Q,morn:22.25+Q,end:27.3+Q};
const tz=(a,b,t,r=.16)=>{t=cl((t-a)/(b-a));const v=1/(1-r);return t<r?v*t*t/(2*r):t>1-r?1-v*(1-t)*(1-t)/(2*r):v*(t-r/2)};
const PH=['night','first','civil','sunrise','morning'];
const FD=[[7,19,26],[6,18,30],[9,22,30],[13,28,35],[14,32,38]], hex=h=>[1,3,5].map(i=>parseInt(h.slice(i,i+2),16));
const NG=[['#FFF7E4','#F3E5C8','#8F9EAB',48],['#FFF9EA','#FFE9C6','#F39A62',45],['#FFFDF5','#FFF1DA','#FFC9A0',55],['#17324A','#2B3F56','#8B6B60',45],['#0F3A55','#1B4C68','#7FA0AC',55]].map(g=>[hex(g[0]),hex(g[1]),hex(g[2]),g[3]]);
const mix=(a,b,k)=>a.map((v,i)=>Math.round(lerp(v,b[i],k))), rgb=c=>`rgb(${c})`;
const show=(e,o)=>{e.style.opacity=o;e.style.visibility=o<=.003?'hidden':'visible'};
PH.forEach((p,i)=>{skies.insertAdjacentHTML('beforeend',`<div class="bg" id="k${i}" style="background-image:url(../art/him_sky_${p}.png)"></div>`);lands.insertAdjacentHTML('beforeend',`<div class="bg" id="l${i}" style="background-image:url(../art/him_land_${p}.png)"></div>`)});
let rs=7;const rnd=()=>(rs=(rs*16807)%2147483647)/2147483647;const ST=[...Array(54)].map(()=>[rnd()*360,rnd()*300,.45+rnd()*.75,rnd()*6.28,.6+rnd()*1.9]);
// minutes being set, and the light that belongs to them
const mins=t=>t<T.d1[0]?300:t<T.d2[0]?lerp(300,255,io(...T.d1,t)):t<T.d3[0]?lerp(255,390,tz(...T.d2,t)):lerp(390,300,tz(...T.d3,t,.2));
const sOf=m=>{const p=[[262,0],[282,1],[300,2],[328,3],[352,4]];if(m<=262)return 0;if(m>=352)return 4;for(let i=0;i<4;i++)if(m<=p[i+1][0]){const k=(m-p[i][0])/(p[i+1][0]-p[i][0]);return p[i][1]+k}};
const sky=t=>t<T.set?0:t<T.saved?lerp(0,sOf(mins(t)),io(T.set,T.set+.75,t)):t<T.ring?lerp(2,0,io(T.saved,T.saved+.9,t)):t<T.ok?lerp(1,2,io(T.fill[0]+.2,T.fly[1],t)):t<T.morn?lerp(2,3,io(T.ok,T.ok+.8,t)):lerp(3,4,io(T.morn+.1,T.morn+1.9,t));
const fmt=m=>{m=Math.round(m/5)*5;return `${Math.floor(m/60)}:${String(m%60).padStart(2,'0')}`};
const C={};const wd=(txt,w,h,g)=>{const k=[txt,w,h,g].join();if(!(k in C)){const e=document.createElement('div');e.className='num';e.style.position='absolute';e.style.visibility='hidden';e.textContent=txt;document.body.append(e);fitNum(e,w,h,g);C[k]=+e.dataset.wdth;e.remove()}return C[k]};
const ruler=(center,rise)=>{const c=180,px=2.05;let s='';for(let m=Math.ceil((center-92)/5)*5;m<=center+92;m+=5){const x=c+(m-center)*px,hh=m%60===0,q=m%15===0,a=1-Math.min(1,Math.abs(m-center)/96)*.75;s+=`<rect x="${x-1}" y="${hh?22:q?27:30}" width="2" height="${hh?22:q?12:6}" rx="1" fill="#F7F1E6" opacity="${(hh?1:.62)*a}"/>`;
 if(hh){const o=.72*cl((Math.abs(m-center)-14)/9)*cl((Math.abs(m-rise)-17)/8)*cl((x-14)/16)*cl((346-x)/16);if(o>.01)s+=`<text x="${x}" y="62" text-anchor="middle" font-size="14" font-weight="560" fill="#F7F1E6" opacity="${o}">${m/60} am</text>`}}
 const rx=c+(rise-center)*px,ro=cl((Math.abs(rx-c)-20)/12)*cl((rx+6)/20)*cl((366-rx)/20);if(ro>.01)s+=`<g transform="translate(${rx} 0)" opacity="${ro}"><path d="M-9 19a9 9 0 0 1 18 0z" fill="#FFC062"/><rect x="-14" y="20.500" width="28" height="2" rx="1" fill="#FFC062"/><text x="0" y="62" text-anchor="middle" font-size="14" font-weight="620" fill="#FFD08A">5:28</text></g>`;return s};
kp.innerHTML=['1','2','3','4','5','6','7','8','9'].map(k=>`<div class="key">${k}</div>`).join('')+'<div class="key dim"><i class="ic" style="font-size:26px">backspace</i></div><div class="key">0</div><div class="key go"><i class="ic" style="font-size:30px;font-weight:600">check</i></div>';
(()=>{let s='',x=108;[3,1.5,2,4,1.5,3,1.5,5,2,1.5,3,1.5,4,1.5,2,3,1.5,4.5,1.5,2,3,1.5,2,4,1.5,3].forEach((q,i)=>{s+=`<rect x="${x}" y="388" width="${q}" height="96"/>`;x+=q+(i%3===0?3.4:i%3===1?2:2.8)});bars.innerHTML=s})();
sbw.innerHTML=statusbar('10:48',84);const SB=sbw.querySelector('.sb'),sbt=SB.children[0],sbb=SB.querySelector('.r>span');
let D2e=T.d2[0];while(180+(300-mins(D2e))*2.05>42)D2e+=.01;
const F=[[1.75,236,372,0,1],[2.05,222,340,1,1],[2.38,190,262,1,1],[2.46,190,262,1,.78],[2.62,190,262,1,1],[2.85,196,270,0,1],
 [3.05,180,452,0,1],[3.3,180,431,1,1],[3.42,180,431,1,.8],[D2e,42,431,1,.8],[D2e+.2,30,431,0,1],
 [T.d3[0]-.42,90,440,0,1],[T.d3[0]-.16,95.5,431,1,1],[T.d3[0]-.03,95.5,431,1,.8],[T.d3[1]+.05,280,431,1,.8],[T.d3[1]+.17,280,431,1,1],
 [T.save-.15,312,70,1,1],[T.save-.03,312,66,1,.78],[T.save+.1,312,66,1,1],[T.save+.3,314,72,0,1],
 ...[[12.75,188,640,0,1],[13.05,180,598,1,1],[13.25,180,598,1,.8],[14.2,180,330,1,.8],[14.26,180,330,1,1],[14.4,182,336,0,1],
 [17.55,196,600,0,1],[17.82,180,554,1,1],[17.95,180,554,1,.78],[18.05,180,554,1,1],[18.2,70.67,618,1,1],[18.3,70.67,618,1,.78],[18.4,70.67,618,1,1],[18.55,70.67,682,1,1],[18.65,70.67,682,1,.78],[18.75,70.67,682,1,1],[19.0,289.33,746,1,1],[19.1,289.33,746,1,.78],[19.2,289.33,746,1,1],[19.4,292,752,0,1]].map(k=>[k[0]+Q,...k.slice(1)])];
function finger_(t){if(t<F[0][0]||t>F[F.length-1][0])return[0,0,0,1];let i=0;while(i<F.length-2&&t>F[i+1][0])i++;const a=F[i],b=F[i+1],k=io(a[0],b[0],t);let x=lerp(a[1],b[1],k),y=lerp(a[2],b[2],k);
 if(t>3.42&&t<D2e)x=180+(300-mins(t))*2.05;if(t>T.d3[0]-.03&&t<T.d3[1]+.05)x=95.5+(390-mins(t))*2.05;if(t>13.25+Q&&t<14.25+Q){x=180;y=sunY(t)}return[x,y,lerp(a[3],b[3],k),lerp(a[4],b[4],k)]}
const sunY=t=>lerp(598,330,io(...T.pull,t));
window.render=t=>{
 const s=sky(t),i=Math.min(3,Math.floor(s)),f=s-i;
 for(let j=0;j<5;j++){const o=j===i?1:j===i+1?f:0;show($('k'+j),o);show($('l'+j),o)}
 const off=-108*io(T.math-.15,T.math+.6,t)*(1-io(T.ok+.35,T.ok+1.0,t)), m=mins(t), inset=io(T.set,T.set+.7,t)*(1-io(T.saved,T.saved+.7,t));
 skies.style.transform=`translate(${(300-m)*.09*inset}px,${off}px) scale(1.05)`;lands.style.transform=`translateY(${off}px)`;
 const tw_=1-io(.7,1.9,s);tw.style.transform=`translate(${(300-m)*.09*inset}px,${off}px)`;tw.innerHTML=tw_<.02?'':ST.map(q=>`<circle cx="${q[0]}" cy="${q[1]}" r="${q[2]}" fill="#fff" opacity="${tw_*(.18+.62*Math.pow(.5+.5*Math.sin(q[3]+t*q[4]*2.1),2))}"/>`).join('');
 // numerals
 const q=t>T.fly[0]&&t<T.scan+.7?1:0, txt=t<T.set?'5:00':t<T.saved?fmt(m):t<T.fly[0]?'5:00':t<T.scan+.7?'5:04':'5:06';
 let top=150,op=1,dx=0;
 if(t<T.set){top=lerp(372,150,eo(.05,1.75,t));op=io(0,.35,t)}
 else if(t<T.ring){top=lerp(150,112,inset)}
 else if(t<T.fly[0]){const p=io(T.pull[0]+.05,T.pull[1]-.1,t);top=lerp(206,330,p);op=1-io(T.pull[0]+.25,T.pull[1]-.1,t);const c=(t-T.ring)%.95;dx=1.9*Math.sin(t*88)*Math.exp(-c*3.2)*(1-io(T.pull[0],T.pull[0]+.25,t))}
 else if(t<T.scan+.7){top=lerp(292,104,eo(T.math,T.math+1.0,t));op=io(T.math,T.math+.25,t)}
 else{top=lerp(380,126,eo(T.morn+.12,T.morn+1.75,t));op=io(T.morn,T.morn+.3,t)}
 const W=q?218:322,H=q?150:240,G=q?640:620;num.textContent=txt;num.style.fontSize=H+'px';num.style.fontWeight=G;num.style.paddingRight='14px';num.style.fontVariationSettings=`'ROND' 100,'opsz' 144,'wdth' ${wd(txt,W,H,G)}`;num.style.left=(q?122:19)+'px';num.style.top=top+'px';num.style.transform=`translateX(${dx}px)`;show(num,op);
 const g0=NG[i],g1=NG[i+1],kk=i===2?io(.43,.55,f):f;num.style.backgroundImage=`linear-gradient(180deg,${rgb(mix(g0[0],g1[0],kk))} 0%,${rgb(mix(g0[1],g1[1],kk))} ${lerp(g0[3],g1[3],kk)}%,${rgb(mix(g0[2],g1[2],kk))} 100%)`;
 const fc=mix(FD[i],FD[i+1],f),ink=rgb(mix(hex('#F7F1E6'),hex('#0F3044'),io(2.43,2.55,s)));
 fade.style.background=`linear-gradient(180deg,rgba(${fc},0),rgba(${fc},.74) 24%,rgb(${fc.map(v=>Math.round(v*.95))}) 48%)`;show(fade,1-io(T.pull[0],T.pull[1],t)*.0);
 const fl=io(T.math-.1,T.math+.5,t)*(1-io(T.ok+.4,T.ok+1,t));flat.style.background='linear-gradient(180deg,rgba(10,24,32,0) 292px,#0A1820 372px)';show(flat,fl);
 // home
 const ho=1-io(T.set,T.set+.28,t);show(Uhome,t<T.set+.4?1:0);[...Uhome.querySelectorAll('.e')].forEach((e,j)=>{const a=.55+j*.11,k=eo(a,a+.8,t);show(e,Math.min(io(a,a+.4,t),ho));e.style.transform=`translateY(${(1-k)*26+(1-ho)*10}px)`});
 // set a time
 const so=io(T.set+.12,T.set+.5,t)*(1-io(T.saved,T.saved+.3,t));show(Uset,so);if(so>0){const dr=io(3.42,3.7,t)*(1-io(T.d3[1]+.08,T.d3[1]+.45,t));rul.innerHTML=`<svg style="position:absolute;left:0;top:398px" width="360" height="84" viewBox="0 0 360 84">${ruler(m,328)}<circle cx="180" cy="33" r="${27+5*dr}" fill="#FFC062" opacity=".20"/><circle cx="180" cy="33" r="${19+1.5*dr}" fill="#FFC062"/><path d="M173 28l-5 5 5 5M187 28l5 5-5 5" stroke="#2A1803" stroke-width="2.400" fill="none" stroke-linecap="round" stroke-linejoin="round"/></svg>`;
  const d=Math.round(m/5)*5-328,ab=Math.abs(d);cap.textContent=(ab>=60?Math.floor(ab/60)+' h ':'')+(ab%60)+' min '+(d<0?'before':'after')+' sunrise';show(cap,dr);show(low,1-dr);low.style.transform=`translateY(${dr*14+(1-eo(T.set+.1,T.set+.9,t))*26}px)`;sethd.style.color=ink;save.style.transform=`scale(${1-.07*io(T.save-.09,T.save-.01,t)*(1-io(T.save+.03,T.save+.15,t))})`}
 show(Usaved,io(T.saved+.35,T.saved+.7,t)*(1-io(T.blk[0],T.blk[1],t)));
 // ringing
 const ro=t>=T.ring&&t<T.fill[0]?1:0;show(Uring,ro);if(ro){const pk=io(...T.pull,t),grow=io(T.pull[1]-.05,T.pull[1]+.4,t),y=sunY(t),b=(t-T.ring)%.95,pop=spr(T.ring,t,1.9,.68),r=lerp(46*pop*(1+.05*Math.exp(-b*5)),104,grow);
  const rg=[0,1].map(n=>{const c=((t-T.ring)/.95+n*.5)%1;return `<circle cx="180" cy="${y}" r="${48+c*92}" stroke="#FFD08A" stroke-width="${2.6*(1-c)}" fill="none" opacity="${.55*(1-c)*(1-pk)}"/>`}).join('');
  const ch=[0,1,2].map(n=>{const c=(t*1.5+(2-n)*.0+n*.28)%1;return `<path d="M167 ${y-101+(2-n)*19}l13-12 13 12" opacity="${(.22+.78*Math.pow(Math.sin(Math.PI*c),2))*(1-io(T.pull[0],T.pull[0]+.2,t))}"/>`}).join('');
  sunh.innerHTML=`<defs><radialGradient id="g1"><stop offset="0" stop-color="#FFC46B" stop-opacity=".60"/><stop offset=".45" stop-color="#FF9E55" stop-opacity=".22"/><stop offset="1" stop-color="#FF9E55" stop-opacity="0"/></radialGradient></defs><circle cx="180" cy="${y}" r="${lerp(104,220,pk)*pop}" fill="url(#g1)" opacity="${1-.6*grow}"/>${rg}<g stroke="#FFD79A" stroke-width="4" fill="none" stroke-linecap="round" stroke-linejoin="round">${ch}</g><circle cx="180" cy="${y}" r="${r}" fill="#FFC062" opacity="${1-grow}"/><circle cx="180" cy="${y}" r="${r}" fill="none" stroke="#FFE7BC" stroke-width="2.500" opacity="${.85*(1-grow)}"/>`;
  show(dev,io(T.ring+.1,T.ring+.45,t)*(1-io(T.pull[0]+.1,T.pull[0]+.45,t)));[pl,snz].forEach(e=>show(e,io(T.ring+.15,T.ring+.5,t)*(1-io(T.pull[0],T.pull[0]+.3,t))))}
 // light mission
 const lo=t>T.pull[1]-.1&&t<T.fly[1]+.02?1:0;show(Ulight,lo);const L=t<T.fill[0]?.018+.006*Math.sin(t*9):lerp(.02,1,io(...T.fill,t));
 if(lo){const a=io(T.pull[1]-.05,T.pull[1]+.35,t),fy=io(...T.fly,t),sc=lerp(lerp(.62,1,eo(T.pull[1]-.05,T.pull[1]+.5,t))*(1+.07*(spr(T.done1,t,2.6,.35)*(t<T.done1?0:Math.exp(-(t-T.done1)*5)))),.163,fy),cx=lerp(180,41,fy),cy=lerp(330,69,fy),ys=140+104-212*L+4;
  const wv=(A,k,w,p)=>{let d='M30 260';for(let x=30;x<=250;x+=6)d+=`L${x} ${(ys+A*(1-L*.6)*Math.sin(x*k+t*w+p)).toFixed(2)}`;return d+'L250 260Z'};
  let ry='';for(let n=0;n<24;n++){const an=n/24*Math.PI*2-Math.PI/2,on=cl(L*24-n),r2=127+6*on+3*on*Math.sin(t*7+n);ry+=`<line x1="${140+118*Math.cos(an)}" y1="${140+118*Math.sin(an)}" x2="${140+r2*Math.cos(an)}" y2="${140+r2*Math.sin(an)}" opacity="${.28+.72*on}"/>`}
  const dn=io(T.done1-.1,T.done1+.1,t);
  dial.innerHTML=`<defs><clipPath id="cp"><circle cx="140" cy="140" r="104"/></clipPath><linearGradient id="lg" x1="0" y1="1" x2="0" y2="0"><stop offset="0" stop-color="#FF9A55"/><stop offset="1" stop-color="#FFD98C"/></linearGradient></defs><g opacity="${a*(1-io(T.fly[1]-.08,T.fly[1],t))}" transform="translate(${cx} ${cy}) scale(${sc}) translate(-140 -140)"><g stroke="#FFD08A" stroke-width="6" stroke-linecap="round" opacity="${1-fy}">${ry}</g><circle cx="140" cy="140" r="104" fill="#0D2230" opacity=".80"/><g clip-path="url(#cp)"><path d="${wv(7,.045,4.2,0)}" fill="url(#lg)"/><path d="${wv(8,.038,-3.4,2)}" fill="#FFE3AE" opacity=".35"/></g><circle cx="140" cy="140" r="104" fill="#A5D6AE" opacity="${dn*io(T.fly[0]-.05,T.fly[1]-.1,t)}"/><circle cx="140" cy="140" r="104" fill="none" stroke="#FFE7BC" stroke-width="3" opacity="${.9*(1-fy)}"/><path d="M96 144l31 31 58-62" stroke="#2A1803" stroke-width="15" stroke-linecap="round" stroke-linejoin="round" fill="none" stroke-dasharray="132" stroke-dashoffset="${132*(1-eo(T.done1-.08,T.done1+.22,t))}" opacity="${dn>0?1:0}"/></g>`;
  lxn.textContent=Math.round(L*120);lux.style.color=rgb(mix(hex('#F7F1E6'),hex('#2A1803'),io(.42,.62,L)));show(lux,a*(1-dn));const lt=io(T.pull[1]+.1,T.pull[1]+.5,t)*(1-io(T.done1+.05,T.done1+.3,t));show(ltx,lt);ltx.style.transform=`translateY(${(1-eo(T.pull[1]+.1,T.pull[1]+.8,t))*22}px)`;show(lpl,lt)}
 const gl=(io(T.pull[0]+.3,T.pull[1]+.3,t)*.35+L*.65*(t>T.pull[1]?1:0))*(1-io(...T.fly,t))*(t>T.ring?1:0);show(glow,gl>.01?1:0);glow.style.background=`radial-gradient(circle at 180px 330px,rgba(255,196,112,${.55*gl}),rgba(255,160,80,${.20*gl}) 42%,rgba(255,150,70,0) 78%),linear-gradient(180deg,rgba(6,18,30,${.12*gl}),rgba(6,18,30,${.45*gl}) 52%,rgba(6,18,30,${.6*gl}) 78%)`;
 // maths
 const mo=t>T.math&&t<T.ok+1?1:0;show(Umath,mo);if(mo){const out=io(T.ok+.38,T.ok+.7,t);[[mh,0],[mq,.07],[ans,.12]].forEach(([e,d])=>{show(e,io(T.math+d+.1,T.math+d+.45,t)*(1-out));e.style.transform=`translateY(${(1-eo(T.math+d+.1,T.math+d+.9,t))*30}px)`});
  kp.style.transform=`translateY(${(1-eo(T.math+.05,T.math+.8,t))*300+out*300}px)`;const K=[[1,T.k[0]],[3,T.k[1]],[6,T.k[2]],[11,T.k[3]]];[...kp.children].forEach((e,j)=>{const h=K.find(z=>z[0]===j),p=h?io(h[1]-.05,h[1]+.02,t)*(1-io(h[1]+.08,h[1]+.32,t)):0;e.style.transform=`scale(${1-.07*p})`;e.style.background=j===11?'':p>0?rgb(mix(hex('#152C37'),hex('#3E6273'),p)):''});
  const n=T.k.slice(0,3).filter(z=>t>=z).length,ok=t>=T.ok;ans.style.color=ok?'#A5D6AE':'#FFC062';ans.innerHTML='247'.slice(0,n)+(ok?`<i class="ic f" style="font-size:36px;margin-left:12px;transform:scale(${spr(T.ok,t,2.6,.45)})">check_circle</i>`:`<span style="width:3px;height:36px;border-radius:2px;background:var(--sun);margin-left:4px;opacity:${(t*1.6)%1<.6?1:0}"></span>`)}
 // barcode
 const cIn=io(T.scan,T.scan+.72,t),cOut=io(T.close,T.close+.68,t),co=cIn>0&&cOut<1;show(Uscan,co?1:0);if(co){const R=cOut>0?lerp(860,0,cOut):cIn*820,px=cOut>0?319:226.33;Uscan.style.clipPath=`circle(${R}px at ${px}px 69px)`;
  const sh=(1-io(T.scan+.5,T.lock-.1,t));pack.setAttribute('transform',`translate(${sh*(26*Math.sin(t*2.6)+3*Math.sin(t*9))} ${sh*(-16*Math.cos(t*2.2)+2*Math.sin(t*11))})`);
  const k=spr(T.lock,t,2.4,.5),gg=io(T.lock-.02,T.lock+.12,t),x0=lerp(60,72,k),x1=360-x0,y0=lerp(292,350,k),y1=lerp(562,514,k),col=rgb(mix(hex('#FFF6E2'),hex('#A5D6AE'),gg));
  msk.setAttribute('d',`M0 0H360V800H0ZM${x0} ${y0+26}a26 26 0 0 1 26-26H${x1-26}a26 26 0 0 1 26 26V${y1-26}a26 26 0 0 1-26 26H${x0+26}a26 26 0 0 1-26-26Z`);
  brk.innerHTML=`<path d="M${x0} ${y0+60}V${y0+26}a26 26 0 0 1 26-26h34M${x1-60} ${y0}h34a26 26 0 0 1 26 26v34M${x1} ${y1-60}v34a26 26 0 0 1-26 26h-34M${x0+60} ${y1}H${x0+26}a26 26 0 0 1-26-26v-34" stroke="${col}" stroke-width="5.500" fill="none" stroke-linecap="round"/>`;
  const p=(t-T.scan-.45)/.62,tri=1-Math.abs((p%2+2)%2-1),ly=lerp(322,532,tri*tri*(3-2*tri)),dir=((p%2+2)%2)<1?1:-1;ln.innerHTML=`<g opacity="${(1-gg)*io(T.scan+.4,T.scan+.6,t)}"><rect x="72" y="${ly}" width="216" height="3.500" rx="1.750" fill="#FFC062"/><rect x="72" y="${dir>0?ly-28:ly+3.5}" width="216" height="28" fill="#FFC062" opacity=".15"/></g>`;
  sck.style.transform=`scale(${spr(T.lock+.05,t,2.3,.48)})`;show(sct,1-gg);show(scf,1-gg)}
 // mission trail
 const po=io(T.pull[1]+.05,T.pull[1]+.4,t)*(1-io(T.close+.55,T.close+.95,t));show(Uprog,po);if(po>0){const D=[T.fly[1]-.06,T.ok+.05,T.lock+.1],N=[0,T.fly[1]+.05,T.scan+.1],I=['lightbulb','calculate','barcode_scanner'];[...Uprog.querySelectorAll('i')].forEach((e,j)=>{if(j<3){const d=t>=D[j],n=!d&&t>=N[j];e.className='ic '+(d?'d':n?'n f':'');e.textContent=d?'check':I[j];const a=d?D[j]:N[j];e.style.transform=`scale(${a>0?1+.32*Math.exp(-(t-a)*6)*(t>=a?1:0):1})`}else{const a=T.close+.56,k=t>=a?1+.55*Math.exp(-(t-a)*4.5):1;e.style.transform=`scale(${k})`;e.style.background=t>=a?'#FFC062':'';e.style.color=t>=a?'#2A1803':''}})}
 // good morning
 const go=t>T.morn+.6?1:0;show(Umorn,go);if(go){const b=T.morn;show(gm,io(b+.75,b+1.2,t));gm.style.transform=`translateY(${(1-eo(b+.75,b+1.5,t))*-14}px)`;[...sts.children].forEach((e,j)=>{const a=b+1.05+j*.12;show(e,io(a,a+.35,t));e.style.transform=`translateY(${(1-eo(a,a+.8,t))*22}px)`});c1.textContent=Math.round(6*io(b+1.05,b+1.7,t))+' min';const up=t>=b+1.95;c2.textContent=up?'14':'13';c2.style.transformOrigin='0 60%';c2.style.transform=`scale(${up?1+.4*Math.exp(-(t-b-1.95)*6):1})`;c2.style.color=up?rgb(mix(hex('#FFC062'),hex('#F7F1E6'),io(b+2.3,b+3,t))):'';
  [...Umorn.querySelectorAll('.g')].forEach((e,j)=>{const a=b+1.5+j*.13;show(e,io(a,a+.35,t));e.style.transform=`translateY(${(1-eo(a,a+.85,t))*26}px)`})}
 // chrome
 sbt.textContent=t<T.ring?'10:48':t<T.fly[0]?'5:00':t<T.scan+.3?'5:04':t<T.morn?'5:05':'5:06';sbb.textContent=(t<T.ring?84:81)+'%';{const w=co?Math.min(io(.12,.3,cIn),1-io(.55,.8,cOut)):0,c0=mix(hex('#F7F1E6'),hex('#0F3044'),io(2.43,2.55,s));SB.style.color=rgb(mix(c0,hex('#F7F1E6'),w))}hb.style.color='#F7F1E6';const bk=t<T.ring?io(...T.blk,t):1-io(T.ring,T.ring+.28,t);show(sbw,Math.min(io(.2,.6,t),1-bk));show(hb,.75*(1-bk));show(black,.97*bk);
 const th=io(T.thin[0],T.thin[0]+.3,t)*(1-io(T.thin[1],T.ring,t));thin.textContent='4:59';thin.style.fontSize='118px';thin.style.fontWeight=150;thin.style.fontVariationSettings="'ROND' 100,'opsz' 144,'wdth' 70";show(thin,th*.9);
 const [x,y,o,sc]=finger_(t);show(finger,o);finger.style.left=(x-23)+'px';finger.style.top=(y-23)+'px';finger.style.transform=`scale(${sc})`;
};
window.ready=(async()=>{await document.fonts.ready;await Promise.all(PH.flatMap(p=>[`../art/him_sky_${p}.png`,`../art/him_land_${p}.png`]).map(u=>{const i=new Image();i.src=u;return i.decode()}));fitNum(mq,298,62,640);render(0);return true})();
