/* =========================================================
   반응형 통합: 화면 폭 720px 이하에서만 모바일 화면(m-) 사용
   데이터는 PC 화면과 같은 전역 데이터를 그대로 참조합니다.
   ========================================================= */
const m_mq=window.matchMedia('(max-width:720px)');
const m_isMobile=()=>m_mq.matches;
const m_D={SAMPLE,SAMPLE_MONTHS,REGIONS,CATALOG,RESEARCH,MATERIAL_NEWS,NOTICES,NOTICE_URL,KPRC_URL,KMAP,CARDNEWS,POSTERS,MATERIAL_PHOTOS,LIVING,
  IMG_REBAR:IMG.rebar,
  BR:Object.fromEntries(BRANCH_ORDER.map(b=>[b,{name:BR[b].name,short:BR[b].short,areas:BR[b].areas,contact:BR[b].contact}])),
  MATROWS:[...ITEMS.map(it=>{const L=latest(it);return [it.name,it.specs[0].label,it.unit,BRANCH_ORDER.map(b=>L[b].cur)]}),...MATS2]};
/* =========================================================
   한국물가협회 로컬컨텐츠 — 모바일 전용 스크립트 (모든 함수·변수 m_ 접두사)
   ========================================================= */
const m_$=(s,r=document)=>r.querySelector(s);
const m_$$=(s,r=document)=>Array.from(r.querySelectorAll(s));
const m_esc=s=>String(s??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const m_fmt=n=>(window.kprcPricePending&&kprcPricePending())||n==null?'—':Number(n).toLocaleString('ko-KR',{maximumFractionDigits:2});
const m_ORDER=['busan','daejeon','daegu','gwangju'];
const m_ITEM_IDS=m_D.SAMPLE.map(s=>s.id);
const m_reduce=window.matchMedia&&window.matchMedia('(prefers-reduced-motion: reduce)').matches;
let m_timers=[];
const m_ext=(href,label,cls='')=>`<a class="${cls}" href="${m_esc(href)}" target="_blank" rel="noopener noreferrer">${label}<span class="m-sr"> (새 창)</span></a>`;
const m_bchip=b=>`<span class="m-chip" style="background:var(--m-${b})">${m_D.BR[b].short}</span>`;
const m_icon={
  phone:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 4h4l2 5-2.5 1.5a11 11 0 005 5L15 13l5 2v4a2 2 0 01-2 2A16 16 0 013 6a2 2 0 012-2"/></svg>',
  chev:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" aria-hidden="true"><path d="M6 9l6 6 6-6"/></svg>',
  left:'<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" aria-hidden="true"><path d="M15 5l-7 7 7 7"/></svg>',
  right:'<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" aria-hidden="true"><path d="M9 5l7 7-7 7"/></svg>'
};
const m_telHref=t=>'tel:'+String(t).split(',')[0].replace(/[^0-9]/g,'');

/* 지회 페이지 내부 메뉴 (각 지회 HTML의 메뉴 이름·순서 그대로) */
const m_BRANCH_MENU={
  busan:[['services','원가계산·시가조사'],['market','주요시황'],['region','지역별 산업'],['specialties','특산물'],['events','전시·관광'],['bids','입찰정보'],['partners','우수업체']],
  daejeon:[['member','구독·품목등재'],['cost','원가계산·시가조사'],['partners','지역우수기업'],['intro','지회소개'],['region','지역정보']],
  daegu:[['intro','지회소개'],['ad','품목수록·구독'],['partners','지역우수기업'],['cost','원가·시가'],['local','지역정보'],['bids','입찰정보']],
  gwangju:[['intro','지회소개'],['service','원가계산·시가조사'],['publication','구독·품목등재'],['industry','지역산업'],['news','전시·지역정보'],['contact','상담·오시는 길']]
};
const m_PRICE_MENU=[['prices','주요자재가격'],['analysis-rebar','물가추이·시황 분석'],['regional','지역별 가격'],['living','주요생활물가']];

/* ---------- drawer ---------- */
function m_buildDrawer(){
  const grp=(id,label,href,subs,dot)=>`<div class="m-nav-group">
    <div class="m-nav-row"><a class="m-nav-link" href="${href}" data-route="${href.slice(1)}">${dot?`<i class="m-dot" style="background:var(--m-${dot})"></i>`:''}${label}</a>
    <button type="button" class="m-nav-toggle" aria-expanded="false" aria-controls="m-sub-${id}" aria-label="${label} 하위 메뉴 펼치기">${m_icon.chev}</button></div>
    <ul class="m-nav-sub" id="m-sub-${id}">${subs.map(([h,l])=>`<li><a href="${h}">${l}</a></li>`).join('')}</ul></div>`;
  const one=(href,label)=>`<div class="m-nav-row"><a class="m-nav-link" href="${href}" data-route="${href.slice(1)}">${label}</a></div>`;
  m_$('#m-drawer-body').innerHTML=
    one('#home','홈')+
    '<p class="m-nav-label">지회 홈페이지</p>'+
    m_ORDER.map(b=>grp(b,m_D.BR[b].name,'#'+b,m_BRANCH_MENU[b].map(([k,l])=>['#'+b+'-'+k,l]),b)).join('')+
    '<p class="m-nav-label">정보</p>'+
    grp('price','가격정보','#prices',m_PRICE_MENU.map(([k,l])=>['#'+k,l]))+
    one('#notice','공지사항');
  m_$$('.m-nav-toggle').forEach(t=>t.addEventListener('click',()=>{
    const o=t.getAttribute('aria-expanded')!=='true';t.setAttribute('aria-expanded',String(o));
    const sub=document.getElementById(t.getAttribute('aria-controls'));sub.classList.toggle('m-on',o);
    t.setAttribute('aria-label',t.getAttribute('aria-label').replace(o?'펼치기':'접기',o?'접기':'펼치기'));
  }));
  m_$('#m-drawer').addEventListener('click',e=>{if(e.target.closest('a[href^="#"]'))m_closeDrawer();});
}
let m_lastFocus=null;
function m_lock(on){document.documentElement.classList.toggle('m-lock',on);}
function m_openDrawer(){
  m_lastFocus=document.activeElement;const d=m_$('#m-drawer'),s=m_$('.m-scrim');
  s.hidden=false;requestAnimationFrame(()=>{s.classList.add('m-on');d.classList.add('m-on');});
  d.setAttribute('aria-hidden','false');m_$('.m-burger').setAttribute('aria-expanded','true');m_lock(true);
  setTimeout(()=>m_$('.m-close',d).focus(),60);
}
function m_closeDrawer(){
  const d=m_$('#m-drawer'),s=m_$('.m-scrim');if(!d.classList.contains('m-on'))return;
  d.classList.remove('m-on');s.classList.remove('m-on');d.setAttribute('aria-hidden','true');
  m_$('.m-burger').setAttribute('aria-expanded','false');setTimeout(()=>{s.hidden=true;},260);
  if(m_$('.m-sheet').hidden)m_lock(false);if(m_lastFocus)m_lastFocus.focus();
}

/* ---------- 전화 문의 시트 ---------- */
function m_buildSheet(){
  m_$('#m-sheet-body').innerHTML=m_ORDER.map(b=>{const B=m_D.BR[b],c=B.contact;
    const tels=(c.tel||[]).map(t=>`<a class="m-tel" href="${m_telHref(t)}">${m_icon.phone}<span class="m-num">${m_esc(t)}</span></a>`).join('');
    return `<div class="m-call" style="--m-bc:var(--m-${b})"><b>${B.name}</b><span class="m-area">${B.areas.join('·')}</span>
      <div class="m-callbtns">${tels}<a class="m-mail" href="mailto:${c.email}" aria-label="${B.name} 이메일">메일</a></div></div>`;}).join('');
}
function m_openSheet(){
  m_closeDrawer();m_lastFocus=document.activeElement;const sh=m_$('.m-sheet'),s=m_$('.m-scrim');
  sh.hidden=false;s.hidden=false;requestAnimationFrame(()=>{sh.classList.add('m-on');s.classList.add('m-on');});m_lock(true);
  setTimeout(()=>m_$('.m-close',sh).focus(),60);
}
function m_closeSheet(){
  const sh=m_$('.m-sheet'),s=m_$('.m-scrim');if(sh.hidden)return;
  sh.classList.remove('m-on');s.classList.remove('m-on');setTimeout(()=>{sh.hidden=true;s.hidden=true;},280);
  m_lock(false);if(m_lastFocus)m_lastFocus.focus();
}

/* ---------- 지도 ---------- */
function m_mapSVG(){
  const M=m_D.KMAP;const lab={서울:[0,-2],인천:[-16,6],경기:[6,22],세종:[-8,-6],대전:[4,10],울산:[6,0],부산:[6,8],충남:[-10,4]};
  const small=['서울','인천','세종','대전','광주','대구','울산','부산'];
  return `<svg class="m-map" viewBox="40 0 ${M.w-40} ${M.h}" role="group" aria-label="대한민국 지역 선택 지도">
    ${M.p.map(([n,b,d])=>b?`<a href="#${b}" class="m-rg" aria-label="${n} 지역 · ${m_D.BR[b].name}로 이동"><path d="${d}" style="fill:var(--m-${b})"/></a>`:`<path class="m-none" d="${d}"/>`).join('')}
    ${M.p.map(([n,b,,x,y])=>{const o=lab[n]||[0,0];return `<text x="${x+o[0]}" y="${y+o[1]+5}" text-anchor="middle" class="m-lb${b?'':' m-mute'}${small.includes(n)?' m-sm':''}">${n}</text>`}).join('')}
  </svg>`;
}

/* ---------- 가격 공통 ---------- */
function m_item(id){return m_D.SAMPLE.find(s=>s.id===id)||null;}
function m_photo(id){return id==='rebar'?m_D.IMG_REBAR:(m_D.MATERIAL_PHOTOS[id]||'');}
function m_trend(cur,prev){const d=cur-prev;return d>0?['m-up','상승세','▲']:d<0?['m-down','하락세','▼']:['m-flat','보합세','—'];}
function m_regionRows(it){
  return it.values.map((v,i)=>{
    const name=`<span class="m-rn"><i class="m-dot" style="background:var(--m-r${i+1})"></i>${m_D.REGIONS[i]}</span>`;
    if(window.kprcPricePending&&kprcPricePending())return `<div class="m-prow">${name}<span class="m-pv m-num">—</span><span class="m-pd"><span class="m-flat">—</span></span></div>`;
    const cur=v.at(-1),prev=v.at(-2),d=cur-prev,[cls,label,sym]=m_trend(cur,prev);
    return `<div class="m-prow">${name}
      <span class="m-pv m-num">${m_fmt(cur)}<small>원/${it.unit}</small></span>
      <span class="m-pd"><span class="${cls} m-num">${sym} ${m_fmt(Math.abs(d))} (${d>0?'+':''}${(prev?d/prev*100:0).toFixed(2)}%)</span><span class="m-trend ${cls}">${label}</span></span></div>`;}).join('');
}
function m_itemChips(cur,routeBase){
  return `<div class="m-chips" role="tablist" aria-label="품목 선택">${m_D.SAMPLE.map(s=>`<button type="button" role="tab" aria-selected="${s.id===cur}" data-item="${s.id}">${s.name}</button>`).join('')}</div>`;
}

/* ---------- 홈 ---------- */
let m_homeItem='rebar',m_curItem='rebar';
function m_renderHome(){
  const notices=m_D.NOTICES.map((n,i)=>`<li><a href="#notice-${i}">${m_bchip(n.br)}<span class="m-t">${m_esc(n.title)}</span><span class="m-d m-num">${n.date}</span></a></li>`).join('');
  const posters=m_D.CARDNEWS.map((c,i)=>`<button type="button" class="m-poster" data-poster="${i}" aria-label="${m_esc(c.title)} 크게 보기"><img src="${m_D.POSTERS[c.key]}" alt="${m_esc(c.alt)}"></button>`).join('');
  const contacts=m_ORDER.map(b=>{const B=m_D.BR[b],c=B.contact;return `<div class="m-fbr"><b><i class="m-dot" style="background:var(--m-${b})"></i>${B.name}</b>
    <p>${m_esc(c.addr)}</p><p class="m-num">TEL ${c.tel.join(', ')}${c.fax?' · FAX '+c.fax:''}</p><p>${c.email}</p>
    <div class="m-fbtns"><a href="${m_telHref(c.tel[0])}">전화</a><a href="mailto:${c.email}">메일</a><a href="#${b}">지회 홈</a></div></div>`;}).join('');
  return `
  <section class="m-hero" aria-labelledby="m-h1">
    <h1 id="m-h1">지회를 선택하세요</h1>
    <p>4개 지회 홈페이지로 바로 이동합니다.</p>
    <div class="m-brgrid">${m_ORDER.map(b=>`<a class="m-brbtn" href="#${b}" style="--m-bc:var(--m-${b})"><b>${m_D.BR[b].short}</b><span>${m_D.BR[b].areas.join('·')}</span><em aria-hidden="true">›</em></a>`).join('')}</div>
    <div class="m-mapcard">${m_mapSVG()}</div>
  </section>
  <section class="m-sec" aria-labelledby="m-h-notice">
    <div class="m-sec-head"><h2 id="m-h-notice">공지사항</h2><a class="m-more" href="#notice">전체 보기 ›</a></div>
    <ul class="m-list m-card">${notices ? kprcDbNote('notices')+notices : kprcDbPending()}</ul>
  </section>
  <section class="m-sec" aria-labelledby="m-h-card">
    <div class="m-sec-head"><h2 id="m-h-card">카드뉴스</h2><span class="m-note m-num" id="m-card-count"></span></div>
    <div class="m-carousel" id="m-cards">${posters?kprcDbNote('cards'):''}<div class="m-track">${posters || kprcDbPending()}</div></div>
    <div class="m-carobar"><button type="button" data-act="prev" aria-label="이전 카드뉴스">${m_icon.left}</button><div class="m-dots" aria-hidden="true">${m_D.CARDNEWS.map(()=>'<i></i>').join('')}</div><button type="button" data-act="next" aria-label="다음 카드뉴스">${m_icon.right}</button></div>
  </section>
  <section class="m-sec" aria-labelledby="m-h-price">
    <div class="m-sec-head"><h2 id="m-h-price">주요자재가격</h2><a class="m-more" href="#prices">자세히 ›</a></div>
    <div id="m-homeprice"></div>
  </section>
  <footer class="m-footer"><h2>지회 연락처</h2>${contacts}
    <div class="m-copy">© Korea Price Research Center<br>로컬컨텐츠 통합 홈페이지 모바일 시안 · DEMO 표시 자료는 실제 공표자료가 아닙니다.<br>${m_ext(m_D.KPRC_URL,'한국물가협회 공식 홈페이지')}</div></footer>`;
}
function m_drawHomePrice(){
  const it=m_item(m_homeItem);
  const box=m_$('#m-homeprice');
  if(!box)return;
  if(!it){box.innerHTML=kprcDbPending();return;}
  box.innerHTML=`${kprcDbNote('prices')}${m_itemChips(m_homeItem)}<div class="m-card" style="margin-top:10px">
    <div style="padding:12px 16px 0;font-size:14px;color:var(--m-muted)">${m_esc(it.full)} · 원/${it.unit} · ${m_D.SAMPLE_MONTHS.at(-1)} 기준</div>${m_regionRows(it)}</div>
    <a class="m-btn m-btn-line" style="margin-top:10px" href="#prices" data-goitem="${it.id}">${it.name} 추이·지역 비교 보기</a>`;
  m_$$('#m-homeprice [data-item]').forEach(b=>b.addEventListener('click',()=>{m_homeItem=b.dataset.item;m_drawHomePrice();m_$(`#m-homeprice [data-item="${m_homeItem}"]`).focus();}));
}
function m_bindHome(){
  m_drawHomePrice();
  const root=m_$('#m-cards'),track=m_$('.m-track',root),n=m_D.CARDNEWS.length;let i=0,paused=m_reduce;
  if(!n||!root||!track)return;
  const go=k=>{i=(k+n)%n;track.style.transform=`translateX(${-i*100}%)`;m_$('#m-card-count').textContent=`${i+1} / ${n}`;m_$$('.m-dots i').forEach((d,j)=>d.classList.toggle('m-on',j===i));m_$$('.m-poster',root).forEach((p,j)=>{p.tabIndex=j===i?0:-1;p.setAttribute('aria-hidden',String(j!==i));});};
  m_$('[data-act=prev]').onclick=()=>{paused=true;go(i-1)};m_$('[data-act=next]').onclick=()=>{paused=true;go(i+1)};
  let sx=0,sy=0;root.addEventListener('touchstart',e=>{sx=e.touches[0].clientX;sy=e.touches[0].clientY;paused=true;},{passive:true});
  root.addEventListener('touchend',e=>{const t=e.changedTouches[0],dx=t.clientX-sx,dy=t.clientY-sy;if(Math.abs(dx)>40&&Math.abs(dx)>Math.abs(dy))go(i+(dx<0?1:-1));},{passive:true});
  m_$$('.m-poster',root).forEach(p=>p.addEventListener('click',()=>m_openViewer(Number(p.dataset.poster))));
  go(0);m_timers.push(setInterval(()=>{if(!paused&&!document.hidden)go(i+1)},6500));
}

/* ---------- 카드뉴스 크게 보기 ---------- */
let m_viewIdx=0;
function m_openViewer(i){
  m_viewIdx=(i+m_D.CARDNEWS.length)%m_D.CARDNEWS.length;const c=m_D.CARDNEWS[m_viewIdx],v=m_$('.m-viewer');
  if(v.hidden)m_lastFocus=document.activeElement;
  m_$('#m-viewer-title').textContent=`${c.title} (${m_viewIdx+1}/${m_D.CARDNEWS.length})`;
  m_$('#m-viewer-img').innerHTML=`<img src="${m_D.POSTERS[c.key]}" alt="${m_esc(c.alt)}">`;
  v.hidden=false;m_lock(true);setTimeout(()=>m_$('[data-v=close]',v).focus(),40);
}
function m_closeViewer(){const v=m_$('.m-viewer');if(v.hidden)return;v.hidden=true;m_lock(false);if(m_lastFocus)m_lastFocus.focus();}

/* ---------- 주요자재가격 ---------- */
let m_cat='공통자재',m_on=[true,true,true,true];
function m_chartSVG(it){if(window.kprcPricePending&&kprcPricePending())return '<p class="m-note" style="text-align:center;padding:40px 0">—</p>';if(!it||!m_D.SAMPLE_MONTHS.length)return kprcDbPending();
  const W=360,H=210,pl=44,pr=20,pt=12,pb=26,months=m_D.SAMPLE_MONTHS,n=months.length;
  const on=it.values.map((v,i)=>m_on[i]?v:null);const all=on.filter(Boolean).flat();
  if(!all.length)return '<p class="m-note" style="text-align:center;padding:40px 0">지역을 하나 이상 선택하세요.</p>';
  let mn=Math.min(...all),mx=Math.max(...all);if(!isFinite(mn)||!isFinite(mx)||mn===mx){mn=0;mx=1;}const pad=(mx-mn)*.12;mn-=pad;mx+=pad;
  const x=i=>pl+i*(W-pl-pr)/(n-1),y=v=>pt+(1-(v-mn)/(mx-mn))*(H-pt-pb);
  const ticks=[mn+(mx-mn)*.1,mn+(mx-mn)*.5,mn+(mx-mn)*.9];
  return `<svg viewBox="0 0 ${W} ${H}" role="img" aria-label="${m_esc(it.name)} 최근 12개월 지역별 가격 추이">
    ${ticks.map(t=>`<line x1="${pl}" x2="${W-pr}" y1="${y(t)}" y2="${y(t)}" stroke="var(--m-line-2)"/><text x="${pl-6}" y="${y(t)+4}" text-anchor="end" font-size="10.5" fill="var(--m-faint)">${m_fmt(Math.round(t))}</text>`).join('')}
    ${months.map((m,i)=>i%3===0||i===n-1?`<text x="${x(i)}" y="${H-8}" text-anchor="middle" font-size="10.5" fill="var(--m-faint)">${m.slice(2).replace('.','.')}</text>`:'').join('')}
    ${on.map((v,ri)=>v?`<polyline points="${v.map((p,i)=>x(i)+','+y(p)).join(' ')}" fill="none" stroke="var(--m-r${ri+1})" stroke-width="2.6" stroke-linejoin="round" ${ri===1?'stroke-dasharray="5 3"':''}/><circle cx="${x(n-1)}" cy="${y(v.at(-1))}" r="4" fill="var(--m-r${ri+1})"/>`:'').join('')}
    <rect class="m-hit" x="${pl}" y="${pt}" width="${W-pl-pr}" height="${H-pt-pb}" fill="transparent"/>
  </svg>`;
}
function m_renderPrices(id){
  const it=m_item(id);
  if(!it)return '<div class="m-pagehead"><h1>주요자재가격</h1></div>'+kprcDbPending();
  return `${kprcDbNote('prices')}<div class="m-pagehead"><p class="m-crumb">가격정보</p><h1>주요자재가격</h1><p class="m-desc">4개 지역의 같은 규격 가격을 비교합니다. ${m_D.SAMPLE_MONTHS.at(-1)} 기준.</p></div>
  <section class="m-sec">${m_itemChips(it.id)}
    <div class="m-card" style="margin-top:12px"><div class="m-photo">${m_photo(it.id)?`<img src="${m_photo(it.id)}" alt="${m_esc(it.full)} 사진">`:''}</div>
      <div class="m-info"><div><span>품목</span><b>${m_esc(it.full)}</b></div><div><span>대표규격</span><b>${m_esc(it.spec)}</b></div><div><span>단위</span><b>원/${it.unit}</b></div><div><span>기준월</span><b class="m-num">${m_D.SAMPLE_MONTHS.at(-1)}</b></div></div></div>
  </section>
  <section class="m-sec"><div class="m-sec-head"><h2>지역별 가격</h2><span class="m-note">전월 대비</span></div><div class="m-card">${m_regionRows(it)}</div></section>
  <section class="m-sec"><div class="m-card m-chartbox"><h3>최근 12개월 추이</h3><div class="m-chart" id="m-chart">${m_chartSVG(it)}</div>
    <p class="m-tip m-num" id="m-tip" aria-live="polite">그래프를 누르면 그 달의 가격이 보입니다.</p>
    <div class="m-legend" role="group" aria-label="지역 표시 켜고 끄기">${m_D.REGIONS.map((r,i)=>`<button type="button" aria-pressed="${m_on[i]}" data-r="${i}"><i class="m-dot" style="background:var(--m-r${i+1})"></i>${r}</button>`).join('')}</div></div></section>
  <section class="m-sec"><div class="m-sec-head"><h2>월별 가격표</h2><span class="m-note">원/${it.unit}</span></div>
    <div class="m-card" style="overflow:hidden"><table class="m-table m-num"><thead><tr><th>월</th>${m_D.REGIONS.map(r=>`<th>${r}</th>`).join('')}</tr></thead>
    <tbody>${m_D.SAMPLE_MONTHS.map((m,mi)=>[m,mi]).reverse().map(([m,mi])=>`<tr><td>${m.slice(2)}</td>${it.values.map(v=>`<td>${m_fmt(v[mi])}</td>`).join('')}</tr>`).join('')}</tbody></table></div>
    <a class="m-btn m-btn-pri" style="margin-top:12px" href="#analysis-${it.id}">${it.name} 시황 · AI 분석 · 관련 뉴스</a></section>
  <section class="m-sec" aria-labelledby="m-h-cat"><div class="m-sec-head"><h2 id="m-h-cat">전체 주요자재 품목</h2><span class="m-note">부산 기준 가격</span></div>
    <div class="m-chips" role="tablist" aria-label="분류 선택" id="m-catchips">${[...new Set(m_D.CATALOG.map(c=>c[0]))].map(c=>`<button type="button" role="tab" aria-selected="${c===m_cat}" data-cat="${c}">${c}</button>`).join('')}</div>
    <div class="m-card" style="margin-top:10px" id="m-catlist"></div></section>`;
}
function m_bindPrices(id){
  const it=m_item(id);
  if(!it)return;
  m_$$('.m-sec [data-item]').forEach(b=>b.addEventListener('click',()=>{m_curItem=b.dataset.item;m_route();}));
  const drawChart=()=>{m_$('#m-chart').innerHTML=m_chartSVG(it);bindHit();};
  const bindHit=()=>{const svg=m_$('#m-chart svg');if(!svg)return;const hit=m_$('.m-hit',svg);
    const show=e=>{const r=svg.getBoundingClientRect(),px=(e.clientX-r.left)*(360/r.width);const n=m_D.SAMPLE_MONTHS.length;const i=Math.max(0,Math.min(n-1,Math.round((px-44)/((360-64)/(n-1)))));
      m_$('#m-tip').innerHTML=`<b>${m_D.SAMPLE_MONTHS[i]}</b> · `+it.values.map((v,ri)=>m_on[ri]?`${m_D.REGIONS[ri]} ${m_fmt(v[i])}`:'').filter(Boolean).join(' · ');};
    hit.addEventListener('pointerdown',show);hit.addEventListener('pointermove',e=>{if(e.pointerType==='mouse')show(e)});};
  bindHit();
  m_$$('.m-legend button').forEach(b=>b.addEventListener('click',()=>{const r=Number(b.dataset.r);m_on[r]=!m_on[r];b.setAttribute('aria-pressed',String(m_on[r]));drawChart();}));
  const drawCat=()=>{m_$('#m-catlist').innerHTML=m_D.CATALOG.filter(c=>c[0]===m_cat).map(c=>`<div class="m-cat"><b>${m_esc(c[1])}</b><p class="m-spec">${m_esc(c[2])}</p>
    <div class="m-cp"><span><strong class="m-num">${m_fmt(c[4])}</strong> 원/${m_esc(c[3])}</span>${c[5]?`<a href="#prices" data-goitem="${c[5]}">추이 보기 ›</a>`:''}</div></div>`).join('');};
  m_$$('#m-catchips button').forEach(b=>b.addEventListener('click',()=>{m_cat=b.dataset.cat;m_$$('#m-catchips button').forEach(x=>x.setAttribute('aria-selected',String(x===b)));drawCat();}));
  drawCat();
}

/* ---------- 시황·AI 분석·관련 뉴스 ---------- */
let m_aTab='market';
function m_renderAnalysis(id){
  const it=m_item(id);
  if(!it)return '<div class="m-pagehead"><h1>물가추이·시황 분석</h1></div><section id="u-news"><div class="api-news-card"><a href="#u-news">API 연동 전</a></div></section>'+kprcDbPending();
  return `<div class="m-pagehead"><p class="m-crumb">가격정보 › 주요자재가격</p><h1>물가추이·시황 분석</h1><p class="m-desc">품목별 시황, AI 분석, 관련 뉴스를 한곳에서 봅니다.</p></div>
  <section class="m-sec">${m_itemChips(it.id)}
    <div class="m-seg" role="tablist" aria-label="분석 항목" style="margin-top:12px">${[['market','시황'],['ai','AI 분석'],['news','관련 뉴스']].map(([k,l])=>`<button type="button" role="tab" aria-selected="${k===m_aTab}" data-tab="${k}">${l}</button>`).join('')}</div>
    <div class="m-card" style="margin-top:12px" id="m-apanel" role="tabpanel"></div>
    <a class="m-btn m-btn-line" style="margin-top:12px" href="#prices" data-goitem="${it.id}">${it.name} 가격 추이 보기</a></section>`;
}
function m_bindAnalysis(id){
  const it=m_item(id);
  if(!it)return;
  const R=m_D.RESEARCH[id]||{},N=m_D.MATERIAL_NEWS[id]||[];
  m_$$('.m-sec [data-item]').forEach(b=>b.addEventListener('click',()=>{kprcGo('analysis-'+b.dataset.item);}));
  const draw=()=>{
    m_$$('.m-seg button').forEach(b=>b.setAttribute('aria-selected',String(b.dataset.tab===m_aTab)));
    let h='';
    if(m_aTab==='market')h=`<div class="m-panel"><span class="m-tag">${m_esc(it.name)} 시황</span><h3 style="margin-top:8px">${m_esc(R.title||'')}</h3>
      <div class="m-keys">${(R.keys||[]).map(k=>`<span class="m-tag">${m_esc(k)}</span>`).join('')}</div><p>${m_esc(R.market||'')}</p>
      <div class="m-src"><span>${m_esc(R.source||'')} · ${m_esc(R.date||'')}</span>${R.url?m_ext(R.url,'원문 보기 ↗'):''}</div></div>`;
    else if(m_aTab==='ai')h=`<div class="m-panel"><span class="m-aibadge">AI 분석 · 테스트 단계</span><h3 style="margin-top:8px">${m_esc(R.title||'')}</h3><p>${m_esc(R.analysis||'')}</p>
      <p class="m-note" style="margin-top:12px">AI가 정리한 참고 해석입니다. 협회 공표가격을 대신하지 않습니다.</p></div>`;
    else h=N.map(n=>`<article class="m-news"><p class="m-meta m-num">${m_esc(n.date)} · ${m_esc(n.source)}</p><h3>${m_esc(n.title)}</h3><p>${m_esc(n.summary)}</p>${m_ext(n.url,'원문 보기 ↗')}</article>`).join('')||kprcApiPending('news');
    m_$('#m-apanel').innerHTML=h;};
  m_$$('.m-seg button').forEach(b=>b.addEventListener('click',()=>{m_aTab=b.dataset.tab;draw();}));
  draw();
}

/* ---------- 지역별 가격 · 주요생활물가 ---------- */
function m_renderRegional(tab){
  const rows=tab==='living'?m_D.LIVING:m_D.MATROWS;const brs=m_ORDER.map(b=>m_D.BR[b].short);
  return `<div class="m-pagehead"><p class="m-crumb">가격정보</p><h1>${tab==='living'?'주요생활물가':'지역별 가격'}</h1><p class="m-desc">같은 품목·규격의 4개 지역 가격입니다. 빨강은 가장 높은 지역, 파랑은 가장 낮은 지역.</p></div>
  <section class="m-sec"><div class="m-seg" role="tablist" style="grid-template-columns:1fr 1fr"><button type="button" role="tab" aria-selected="${tab!=='living'}" data-go="regional">주요자재</button><button type="button" role="tab" aria-selected="${tab==='living'}" data-go="living">주요생활물가</button></div>
    ${rows.length?kprcDbNote('regional')+'<p class="m-note" style="margin-top:10px"><span class="m-demo">DEMO</span> 시연용 예시 수치입니다.</p>':kprcDbPending()}
    <div class="m-card" style="margin-top:10px">${rows.map(([n,s,u,v])=>{const mx=Math.max(...v),mn=Math.min(...v);
      return `<div class="m-ritem"><b>${m_esc(n)}</b> <span class="m-spec">${m_esc(s)} · ${m_esc(u)}</span><div class="m-rgrid m-num">${v.map((x,i)=>`<div class="${x===mx?'m-max':x===mn?'m-min':''}"><span>${brs[i]}</span><strong>${m_fmt(x)}</strong></div>`).join('')}</div></div>`;}).join('')}</div></section>`;
}
function m_bindRegional(){m_$$('[data-go]').forEach(b=>b.addEventListener('click',()=>{kprcGo(b.dataset.go);}));}

/* ---------- 공지사항 ---------- */
let m_nf={br:'all',q:''};
function m_noticeItems(){return m_D.NOTICES.map((n,i)=>({...n,idx:i,cat:/사례/.test(n.title)?'우수사례':'협업안내'}));}
function m_renderNotice(){
  return `<div class="m-pagehead"><p class="m-crumb">로컬컨텐츠</p><h1>공지사항</h1><p class="m-desc">4개 지회의 소식과 안내를 한곳에서 확인하세요.</p></div>
  <section class="m-sec"><div class="m-chips" role="group" aria-label="지회 선택" id="m-nfbr">${[['all','전체'],...m_ORDER.map(b=>[b,m_D.BR[b].short])].map(([k,l])=>`<button type="button" aria-pressed="${m_nf.br===k}" data-v="${k}">${l}</button>`).join('')}</div>
    <label class="m-sr" for="m-nfq">공지 제목 검색</label><input id="m-nfq" class="m-search" type="search" placeholder="제목으로 검색" value="${m_esc(m_nf.q)}">
    <p class="m-note" style="margin:12px 2px 8px">총 <b id="m-nfcount" class="m-num">0</b>건 · 최신순</p>
    <div class="m-card" id="m-nflist" style="overflow:hidden"></div>
    <p class="m-note" style="margin-top:10px">본문은 협회 공식 게시판과 연동되면 이 화면에서 바로 펼쳐 볼 수 있습니다.</p>
    <a class="m-btn m-btn-line" style="margin-top:10px" href="${m_D.NOTICE_URL}" target="_blank" rel="noopener noreferrer">협회 공지사항 바로가기 ↗</a></section>`;
}
function m_bindNotice(open){
  const items=m_noticeItems();
  const draw=()=>{const q=m_nf.q.trim();const list=items.filter(n=>(m_nf.br==='all'||n.br===m_nf.br)&&(!q||n.title.includes(q)));
    m_$('#m-nfcount').textContent=list.length;
    m_$('#m-nflist').innerHTML=list.length?list.map(n=>`<div id="m-nt-${n.idx}"><button type="button" class="m-nrow" aria-expanded="false" aria-controls="m-nd-${n.idx}">${m_bchip(n.br)}<span class="m-t">${m_esc(n.title)}</span><span class="m-d m-num">${n.cat} · ${n.date}</span>${m_icon.chev}</button>
      <div class="m-ndetail" id="m-nd-${n.idx}" hidden><p class="m-note">작성 <b>${m_D.BR[n.br].name}</b> · 등록일 <b class="m-num">${n.date}</b></p><div class="m-box">게시물 본문은 협회 공식 게시판과 연동되면 이곳에 표시됩니다.</div>
      ${m_ext(m_D.NOTICE_URL,'협회 게시판에서 원문 보기 ↗','m-btn m-btn-pri')}<a class="m-btn m-btn-line" href="#${n.br}">${m_D.BR[n.br].name} 홈페이지</a></div></div>`).join(''):'<p class="m-panel m-note">조건에 맞는 공지가 없습니다.</p>';};
  m_$('#m-nfbr').addEventListener('click',e=>{const b=e.target.closest('button');if(!b)return;m_nf.br=b.dataset.v;m_$$('#m-nfbr button').forEach(x=>x.setAttribute('aria-pressed',String(x===b)));draw();});
  m_$('#m-nfq').addEventListener('input',e=>{m_nf.q=e.target.value;draw();});
  m_$('#m-nflist').addEventListener('click',e=>{const r=e.target.closest('.m-nrow');if(!r)return;const d=document.getElementById(r.getAttribute('aria-controls'));const o=r.getAttribute('aria-expanded')!=='true';r.setAttribute('aria-expanded',String(o));d.hidden=!o;});
  draw();
  if(open!=null){const r=m_$(`#m-nt-${open} .m-nrow`);if(r){r.click();setTimeout(()=>{window.scrollTo(0,r.getBoundingClientRect().top+scrollY-80);r.focus();},60);}}
}

/* ---------- 지회 페이지 (지회 제출 HTML 원본) ---------- */
const m_origCache={};
function m_origHTML(b){
  return origHTML(b);   /* PC 화면과 같은 지회 원본 사용 */
}
function m_renderBranch(b){
  return `<nav class="m-bbar" aria-label="지회 전환"><a class="m-home" href="#home">‹ MAIN</a>${m_ORDER.map(x=>`<a href="#${x}" style="--m-bc:var(--m-${x})"${x===b?' aria-current="page"':''}>${m_D.BR[x].short.slice(0,2)}</a>`).join('')}</nav>
  <iframe class="m-frame" id="m-frame" title="${m_D.BR[b].name} 페이지"></iframe>`;
}
function m_bindBranch(b,sec){
  const f=m_$('#m-frame');const entry=(m_BRANCH_MENU[b]||[]).find(x=>x[0]===sec);
  f.addEventListener('load',()=>{if(!sec)return;setTimeout(()=>{
    try{const d=f.contentDocument;const label=entry?entry[1]:'';
      /* 1순위: 지회 페이지의 같은 이름 메뉴를 눌러 이동 (지회별 메뉴 방식 차이를 흡수) */
      const cands=label?Array.from(d.querySelectorAll('nav a, nav button, header a, header button')).filter(e=>e.textContent.replace(/\s+/g,' ').trim()===label):[];
      if(cands.length){cands[0].click();}
      else{f.contentWindow.location.hash=sec;}   /* 2순위: 구역 주소(#)로 이동 */
    }catch(e){try{f.contentWindow.location.hash=sec;}catch(_){}}
  },150);},{once:true});
  f.src=(window.__KPRC_CTX||'')+'/branch-documents/'+b;
}

/* ---------- 라우터 ---------- */
function m_route(){
  m_timers.forEach(t=>clearInterval(t));m_timers=[];m_closeDrawer();m_closeSheet();m_closeViewer();
  const h=kprcCurrentRoute();
  const showPc=m_isMobile()&&h==='market';
  document.body.classList.toggle('m-show-pc',showPc);
  if(!m_isMobile()){m_$('#m-main').innerHTML='';document.body.classList.remove('m-branch');return;}
  const main=m_$('#m-main');
  if(showPc){main.innerHTML='';document.body.classList.remove('m-branch');document.title='관련 뉴스·시황·AI 분석 | 한국물가협회';window.scrollTo(0,0);m_fabCheck();return;}
  let html='',bind=null,nav='home',branch=false;
  let m;
  if((m=h.match(/^(busan|daejeon|daegu|gwangju)(?:-([a-z]+))?$/))){html=m_renderBranch(m[1]);bind=()=>m_bindBranch(m[1],m[2]);nav=m[1];branch=true;document.title=m_D.BR[m[1]].name+' | 로컬컨텐츠';}
  else if(h==='prices'){const id=m_curItem;html=m_renderPrices(id);bind=()=>m_bindPrices(id);nav='prices';document.title='주요자재가격 | 로컬컨텐츠';}
  else if((m=h.match(/^analysis(?:-(\w+))?$/))){const id=m_ITEM_IDS.includes(m[1])?m[1]:'rebar';html=m_renderAnalysis(id);bind=()=>m_bindAnalysis(id);nav='analysis-rebar';document.title='물가추이·시황 분석 | 로컬컨텐츠';}
  else if(h==='regional'||h==='living'){html=m_renderRegional(h);bind=m_bindRegional;nav=h;document.title=(h==='living'?'주요생활물가':'지역별 가격')+' | 로컬컨텐츠';}
  else if((m=h.match(/^notice(?:-(\d+))?$/))){const o=m[1]!=null?Number(m[1]):null;if(o==null)m_nf.br='all';html=m_renderNotice();bind=()=>m_bindNotice(o);nav='notice';document.title='공지사항 | 로컬컨텐츠';}
  else {html=m_renderHome();bind=m_bindHome;document.title='한국물가협회 로컬컨텐츠';}
  main.innerHTML=html;if(bind)bind();
  document.body.classList.toggle('m-branch',branch);
  m_$$('.m-nav-link').forEach(a=>a.toggleAttribute('aria-current',false));
  const cur=m_$(`.m-nav-link[data-route="${nav}"]`)||m_$(`.m-nav-link[data-route="${nav.split('-').slice(0,2).join('-')}"]`);if(cur)cur.setAttribute('aria-current','page');
  window.scrollTo(0,0);m_fabCheck();
}
function m_fabCheck(){m_$('.m-fab').classList.toggle('m-on',!document.body.classList.contains('m-branch')&&window.scrollY>320);}

function m_init(){
  m_buildDrawer();m_buildSheet();
  m_$('.m-burger').addEventListener('click',m_openDrawer);
  m_$('#m-drawer .m-close').addEventListener('click',m_closeDrawer);
  m_$('.m-scrim').addEventListener('click',()=>{m_closeDrawer();m_closeSheet();});
  m_$$('[data-m-call]').forEach(b=>b.addEventListener('click',m_openSheet));
  m_$('.m-sheet .m-close').addEventListener('click',m_closeSheet);
  m_$('.m-viewer [data-v=close]').addEventListener('click',m_closeViewer);
  m_$('.m-viewer [data-v=prev]').addEventListener('click',()=>m_openViewer(m_viewIdx-1));
  m_$('.m-viewer [data-v=next]').addEventListener('click',()=>m_openViewer(m_viewIdx+1));
  document.addEventListener('keydown',e=>{if(e.key==='Escape'){m_closeViewer();m_closeSheet();m_closeDrawer();}});
  window.addEventListener('scroll',m_fabCheck,{passive:true});
  document.addEventListener('click',e=>{const a=e.target.closest('[data-goitem]');if(a){m_curItem=a.dataset.goitem;if(kprcCurrentRoute()==='prices'){e.preventDefault();m_route();}}});
  const mk=document.querySelector('.b3mark'),wd=document.querySelector('.b3word');if(mk)m_$('.m-logo-mark').src=mk.src;if(wd)m_$('.m-logo-word').src=wd.src;
  window.addEventListener('hashchange',function(){if(window.kprcAdoptHash)kprcAdoptHash();m_route();});
  m_mq.addEventListener('change',()=>{m_route();if(typeof route==='function')route();});
  m_route();
}
if(document.readyState==='loading')document.addEventListener('DOMContentLoaded',m_init);else m_init();

