/* =========================================================
   모바일: 주요자재가격 통합 화면 (PC와 같은 구성·같은 선택 상태 공유)
   ========================================================= */
function m_renderPricesU(){
  const i=PC.row,r=CATALOG[i],vals=uVals(i),cats=[...new Set(CATALOG.map(x=>x[0]))];
  const it={id:r[5]||('u'+i),name:r[1],full:r[1],spec:r[2],unit:r[3],values:vals};
  const quick=SAMPLE.map(s=>{const k=CATALOG.findIndex(x=>x[5]===s.id);return `<button type="button" data-urow="${k}" aria-pressed="${k===i}">${s.name}</button>`;}).join('');
  const list=CATALOG.map((x,k)=>x[0]!==PC.cat?'':`<button type="button" class="m-uitem${k===i?' m-on':''}" data-urow="${k}"><span class="m-uname">${m_esc(x[1])}${x[5]?' <span class="m-ubadge">추이 분석</span>':''}</span><span class="m-uspec">${m_esc(x[2])}</span><span class="m-uprice m-num">${m_fmt(uPrice(k,U_REG))}<small>원/${m_esc(x[3])}</small>${uDiffMini(k,U_REG)}</span></button>`).join('');
  const sample=!r[5];
  return `<div class="m-pagehead"><p class="m-crumb">가격정보</p><h1>주요자재가격</h1><p class="m-desc">지역별 가격과 물가추이·시황·AI 분석을 품목별로 봅니다.</p></div>
  <section class="m-sec">
    <p class="m-uprog">물가추이 분석 <b class="m-num">${U_ANALYZED.length}</b>개 품목 공개 · 매월 2개씩 확대 (목표 ${U_TARGET}개)<i class="m-ubar"><i style="width:${Math.round(U_ANALYZED.length/U_TARGET*100)}%"></i></i></p>
    <p class="m-ulabel">추이 분석 품목</p><div class="m-chips">${quick}</div>
    <p class="m-ulabel">분류</p><div class="m-chips" id="m-ucat">${cats.map(c=>`<button type="button" data-ucat="${c}" aria-pressed="${c===PC.cat}">${c}</button>`).join('')}</div>
    <p class="m-ulabel">가격 기준 지역</p><div class="m-chips">${REGIONS.map((x,j)=>`<button type="button" data-ureg="${j}" aria-pressed="${j===U_REG}">${x}</button>`).join('')}</div>
    <div class="m-card m-ulist" style="margin-top:12px">${list}</div>
    <p class="m-note" style="margin-top:8px">${REGIONS[U_REG]} 2026.11 가격과 전월 대비. <b>추이 분석</b> 품목은 협회 제공 가격, 나머지는 화면 구성용 <b>예시</b>입니다.</p>
  </section>
  <section class="m-sec" id="m-udetail">
    <div class="m-sec-head"><h2>${m_esc(r[1])}</h2><span class="m-tag">${sample?'예시 화면':'물가추이 분석'}</span></div>
    <div class="m-card"><div class="m-info"><div><span>대표규격</span><b>${m_esc(r[2])}</b></div><div><span>단위</span><b>원/${m_esc(r[3])}</b></div><div><span>기준월</span><b class="m-num">${SAMPLE_MONTHS.at(-1)}</b></div></div></div>
    <div class="m-sec-head" style="margin-top:16px"><h2 style="font-size:18px">지역별 가격</h2><span class="m-note">전월 대비${sample?' · 예시':''}</span></div>
    <div class="m-card">${m_regionRows(it)}</div>
    <div class="m-card m-chartbox" style="margin-top:12px"><h3>최근 12개월 추이</h3><div class="m-chart" id="m-chart">${m_chartSVG(it)}</div>
      <p class="m-tip m-num" id="m-tip" aria-live="polite">그래프를 누르면 그 달의 가격이 보입니다.</p>
      <div class="m-legend" role="group" aria-label="지역 표시 켜고 끄기">${REGIONS.map((x,j)=>`<button type="button" aria-pressed="${m_on[j]}" data-r="${j}"><i class="m-dot" style="background:var(--m-r${j+1})"></i>${x}</button>`).join('')}</div></div>
    <div class="m-sec-head" style="margin-top:16px"><h2 style="font-size:18px">월별 가격표</h2><span class="m-note">원/${m_esc(r[3])}</span></div>
    <div class="m-card" style="overflow:hidden"><table class="m-table m-num"><thead><tr><th>월</th>${REGIONS.map(x=>`<th>${x}</th>`).join('')}</tr></thead>
      <tbody>${SAMPLE_MONTHS.map((m,mi)=>[m,mi]).reverse().map(([m,mi])=>`<tr><td>${m.slice(2)}</td>${vals.map(v=>`<td>${m_fmt(v[mi])}</td>`).join('')}</tr>`).join('')}</tbody></table></div>
    <div class="m-sec-head" style="margin-top:16px"><h2 style="font-size:18px">시황 · AI 분석 · 관련 뉴스</h2></div>
    ${sample?`<div class="m-card m-usoon"><span class="m-tag">공개 예정</span><p>매월 2개 품목씩 추이 분석을 공개합니다. 이 품목이 공개되면 시황 요약, AI 가격분석, 관련 기사(뉴스 검색 API)가 이 자리에 표시됩니다.</p></div>`
      :`<div class="m-seg" role="tablist" aria-label="분석 항목">${[['market','시황'],['ai','AI 분석'],['news','관련 뉴스']].map(([k,l])=>`<button type="button" role="tab" aria-selected="${k===m_aTab}" data-tab="${k}">${l}</button>`).join('')}</div><div class="m-card" style="margin-top:10px" id="m-apanel" role="tabpanel"></div>`}
  </section>`;
}
/* 분류·지역·품목 선택 */
function m_bindPricesU(){
  const i=PC.row,r=CATALOG[i],it={id:r[5]||('u'+i),name:r[1],unit:r[3],values:uVals(i)};
  const re=(jump)=>{m_$('#m-main').innerHTML=m_renderPricesU();m_bindPricesU();if(jump){const d=m_$('#m-udetail');window.scrollTo(0,d.getBoundingClientRect().top+scrollY-70);}};
  m_$$('[data-urow]').forEach(b=>b.addEventListener('click',()=>{PC.row=+b.dataset.urow;PC.cat=CATALOG[PC.row][0];if(CATALOG[PC.row][5])TC.item=CATALOG[PC.row][5];re(true);}));
  m_$$('[data-ucat]').forEach(b=>b.addEventListener('click',()=>{PC.cat=b.dataset.ucat;const y=scrollY;PC.row=CATALOG.findIndex(x=>x[0]===PC.cat);re(false);scrollTo(0,y);}));
  m_$$('[data-ureg]').forEach(b=>b.addEventListener('click',()=>{U_REG=+b.dataset.ureg;const y=scrollY;re(false);scrollTo(0,y);}));
  const bindHit=()=>{const svg=m_$('#m-chart svg');if(!svg)return;const hit=m_$('.m-hit',svg);if(!hit)return;
    const show=e=>{const rc=svg.getBoundingClientRect(),px=(e.clientX-rc.left)*(360/rc.width),n=SAMPLE_MONTHS.length,k=Math.max(0,Math.min(n-1,Math.round((px-44)/((360-64)/(n-1)))));
      m_$('#m-tip').innerHTML=`<b>${SAMPLE_MONTHS[k]}</b> · `+it.values.map((v,j)=>m_on[j]?`${REGIONS[j]} ${m_fmt(v[k])}`:'').filter(Boolean).join(' · ');};
    hit.addEventListener('pointerdown',show);};
  bindHit();
  m_$$('.m-legend button').forEach(b=>b.addEventListener('click',()=>{const j=+b.dataset.r;m_on[j]=!m_on[j];b.setAttribute('aria-pressed',String(m_on[j]));m_$('#m-chart').innerHTML=m_chartSVG(it);bindHit();}));
  if(r[5])m_bindAnalysis(r[5]);
}
