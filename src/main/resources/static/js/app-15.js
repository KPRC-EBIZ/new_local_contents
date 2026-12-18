/* =========================================================
   주요자재가격 통합 화면 보강: 전 품목 4개 지역 · 12개월 예시 가격
   (추이 분석 4개 품목은 실제 제공값, 나머지는 화면 구성용 예시)
   ========================================================= */
let U_REG=0;
const U_SERIES=(()=>{const out={};
  const rng=s=>()=>{s|=0;s=s+0x6D2B79F5|0;let t=Math.imul(s^s>>>15,1|s);t=t+Math.imul(t^t>>>7,61|t)^t;return((t^t>>>14)>>>0)/4294967296;};
  const rnd=(v,base)=>{const st=base>=100000?100:base>=1000?10:1;return Math.round(v/st)*st;};
  CATALOG.forEach((r,i)=>{if(r[5])return;const R=rng(i*97+13),base=r[4];
    const fac=[1,1+(R()-.5)*.07,1+(R()-.5)*.07,1+(R()-.5)*.07];
    const steps=Array.from({length:11},()=>{const x=R();return x<.3?0:(R()-.45)*.035;});
    out[i]=fac.map((f,j)=>{let v=base*f;const arr=[v];for(let k=10;k>=0;k--){v=v/(1+steps[k]+(j?(R()-.5)*.006:0));arr.unshift(v);}return arr.map((x,k)=>k===11&&j===0?base:rnd(x,base));});});
  return out;})();
/* 품목의 지역별 12개월 값. 추이 품목은 제공값, 나머지는 예시 */
function uVals(i){const r=CATALOG[i];if(r[5]){const s=SAMPLE.find(x=>x.id===r[5]);return s?s.values:null;}return U_SERIES[i];}
function uPrice(i,reg){const v=uVals(i);return v?v[reg].at(-1):CATALOG[i][4];}
function uDiffMini(i,reg){if(window.kprcPricePending&&kprcPricePending())return'';const v=uVals(i);if(!v)return'';const a=v[reg].at(-1),b=v[reg].at(-2),d=a-b;return d===0?'<span class="flat u-dm">— 보합</span>':`<span class="${d>0?'up':'down'} u-dm">${d>0?'▲':'▼'} ${pf(Math.abs(d))}</span>`;}
/* 지역 기준이 들어간 품목 선택 */
uPicker=function(){
  const cats=[...new Set(CATALOG.map(r=>r[0]))];
  const quick=SAMPLE.map(s=>{const i=CATALOG.findIndex(r=>r[5]===s.id);return `<button type="button" class="u-q" data-row="${i}" aria-pressed="${i===PC.row}"><b>${esc(s.name)}</b><small>${esc(String(s.spec||'').split('×')[0])}</small></button>`;}).join('');
  const items=CATALOG.map((r,i)=>r[0]!==PC.cat?'':`<button type="button" class="u-item${r[5]?' has':''}" data-row="${i}" aria-pressed="${i===PC.row}">
      <span class="u-iname">${esc(r[1])}</span><span class="u-ispec">${esc(r[2])}</span>
      <span class="u-iprice num">${pf(uPrice(i,U_REG))}<small>원/${esc(r[3])}</small>${uDiffMini(i,U_REG)}</span>${r[5]?'<span class="u-badge">추이 분석</span>':''}</button>`).join('');
  return `<section class="panel u-pick" aria-labelledby="u-pick-h">
    <div class="u-pick-head"><h2 id="u-pick-h">품목 선택</h2>
      <div class="u-progress"><span>물가추이 분석 공개</span><b class="num">${U_ANALYZED.length}</b><span>개 품목 · 매월 2개씩 확대 (목표 ${U_TARGET}개)</span>
      <i class="u-bar"><i style="width:${Math.round(U_ANALYZED.length/U_TARGET*100)}%"></i></i></div></div>
    <div class="u-quick"><span class="u-l">추이 분석 품목</span>${quick}</div>
    <div class="u-row2"><div class="u-cats ptabs" role="tablist" aria-label="품목 분류">${cats.map(c=>`<button type="button" role="tab" data-cat="${c}" aria-selected="${c===PC.cat}">${c}</button>`).join('')}</div>
      <div class="u-regs" role="group" aria-label="가격 기준 지역"><span class="u-l2">가격 기준</span>${REGIONS.map((r,j)=>`<button type="button" data-ureg="${j}" aria-pressed="${j===U_REG}" style="--c:${COLORS[j]}">${r}</button>`).join('')}</div></div>
    <div class="u-items">${items}</div>
    <p class="u-note">${REGIONS[U_REG]} 2026.11 가격과 전월 대비입니다. <span class="u-badge">추이 분석</span> 품목은 협회 제공 실제 가격이고, 나머지 품목 가격은 화면 구성을 위한 <b>예시</b>입니다.</p>
  </section>`;
};
/* 예시 가격 품목의 추이·시황 영역 */
function uDetailSample(i){
  const r=CATALOG[i],vals=U_SERIES[i],n=TC.period,regs=TC.on.flatMap((v,j)=>v?[j]:[]);
  const it={id:'u'+i,name:r[1],full:r[1],spec:r[2],unit:r[3],values:vals};
  const months=SAMPLE_MONTHS.slice(-n);
  return `<div class="wrap" style="padding-bottom:40px">
   <nav class="u-jumps u-jumps2" aria-label="품목 화면 바로가기"><button type="button" data-ujump="us-trend">가격추이·지역비교</button><button type="button" data-ujump="us-ai">시황 / AI분석</button><button type="button" data-ujump="us-news">관련 뉴스</button></nav>
   <div class="u-filters u-filters2"><div><span class="u-fl">기간</span>${[6,12].map(p=>`<button type="button" data-uperiod="${p}" aria-pressed="${p===n}">${p}개월</button>`).join('')}</div>
     <div><span class="u-fl">비교 지역 · 눌러서 켜고 끄기</span>${REGIONS.map((v,j)=>`<button type="button" data-utoggle="${j}" aria-pressed="${TC.on[j]}" style="border-bottom:3px solid ${COLORS[j]}">${v}</button>`).join('')}</div></div>
   <p class="u-source">${esc(r[1])} · ${esc(r[2])} · 원/${esc(r[3])} | <b class="u-ex">예시 가격</b> 화면 구성용 수치이며 실제 협회 가격이 아닙니다. 협회 가격자료 연동 후 실제 값으로 바뀝니다.</p>
   <div class="p-metrics">${REGIONS.map((name,j)=>`<div class="p-metric" style="--c:${COLORS[j]}"><span>${name} · 2026.11</span><b class="p-data">${pf(vals[j].at(-1))}</b><small>원/${esc(r[3])}</small><p style="margin-top:10px;font-size:14px">${diff(vals[j].at(-1),vals[j].at(-2))}</p></div>`).join('')}</div>
   <section class="u-section panel u-chart" id="us-trend"><h2>${esc(r[1])} 가격추이 · ${n}개월</h2>${pchart(it,regs,n)}</section>
   <section class="u-section panel"><h2>월별 가격표 <small class="u-ex2">원/${esc(r[3])} · 예시</small></h2><div class="p-table-wrap"><table class="p-table p-data"><thead><tr><th>지역</th>${months.map(m=>`<th>${m.slice(2)}</th>`).join('')}</tr></thead><tbody>${REGIONS.map((name,j)=>`<tr><th style="color:${COLORS[j]}">${name}</th>${vals[j].slice(-n).map(v=>`<td>${pf(v)}</td>`).join('')}</tr>`).join('')}</tbody></table></div></section>
   <section class="u-section" id="us-ai"><h2>시황 / AI분석</h2><div class="u-soonbox"><span class="u-soontag">공개 예정</span><b>시황 요약 · AI 가격분석</b><p>매월 2개 품목씩 추이 분석을 공개합니다. 이 품목이 공개되면 가격 변동 원인, 지역 차이, 시장 배경을 이 자리에 보여줍니다.</p></div></section>
   <section class="u-section" id="us-news"><h2>관련 뉴스</h2><div class="u-soonbox"><span class="u-soontag">공개 예정</span><b>품목 키워드 관련 기사</b><p>뉴스 검색 API로 「${esc(r[1].replace(/\(.*$/,''))}」 관련 기사 제목·출처·원문 링크를 자동으로 모아 보여줍니다.</p></div></section>
  </div>`;
}
uRender=function(){
  if(!CATALOG.length)return subHero('주요자재가격','품목과 월별 가격은 자료 연결 후 표시됩니다.','가격정보')+'<div class="wrap" style="padding-bottom:40px"><div class="panel">'+kprcDbPending()+'</div></div>';
  uSyncFromHash();const row=CATALOG[PC.row]||CATALOG[0];let detail;
  if(row[5]&&SAMPLE.some(x=>x.id===row[5])){TC.item=row[5];detail=uOrigTest().replace(/^\s*<section class="subhero">[\s\S]*?<\/section>/,'');}
  else detail=uDetailSample(CATALOG.indexOf(row));
  return subHero('주요자재가격','주요자재의 지역별 가격과 물가추이·시황·AI 분석을 품목별로 한 화면에서 봅니다.','가격정보')
    +`<div class="wrap u-top">${uPicker()}<h2 class="u-dtitle" id="u-detail">${esc(row[1])} <small>${row[5]?'물가추이 분석':'물가추이 · 예시 화면'}</small></h2></div>`+detail;
};
const uBindPrev=uBind;
uBind=function(){uBindPrev();
  const repaint=()=>{const y=scrollY;document.getElementById('app').innerHTML=uRender();uBind();scrollTo(0,y);};
  document.querySelectorAll('[data-ureg]').forEach(b=>b.onclick=()=>{U_REG=+b.dataset.ureg;repaint();});
  document.querySelectorAll('[data-uperiod]').forEach(b=>b.onclick=()=>{TC.period=+b.dataset.uperiod;repaint();});
  document.querySelectorAll('[data-utoggle]').forEach(b=>b.onclick=()=>{const j=+b.dataset.utoggle;TC.on[j]=!TC.on[j];repaint();});
  document.querySelectorAll('[data-ujump]').forEach(b=>b.onclick=()=>{const t=document.getElementById(b.dataset.ujump);if(t)window.scrollTo({top:t.getBoundingClientRect().top+scrollY-140,behavior:reduceMotion?'auto':'smooth'});});
};
renderPrices=uRender;renderTest=uRender;bindPrices=uBind;bindTest=uBind;
paintTest=function(){const y=scrollY;document.getElementById('app').innerHTML=uRender();uBind();scrollTo(0,y)};
