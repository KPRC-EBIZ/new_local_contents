/* =========================================================
   주요자재가격 + 주요자재 물가추이 프로그램 통합 (한 화면)
   위: 품목 선택(분석 품목 바로가기 · 분류별 전체 품목) / 아래: 선택 품목 상세
   ========================================================= */
const uOrigTest=renderTest,uOrigBindTest=bindTest;
const U_ANALYZED=SAMPLE.map(s=>s.id);
const U_TARGET=32;
/* 주소의 품목 id 를 선택 상태에 맞춘다 */
function uSyncFromHash(){const h=window.kprcCurrentRoute?kprcCurrentRoute():String(location.hash||'').replace(/^#/,'');if(!(h.startsWith('test-')||h.startsWith('analysis-')))return;const id=(h.split('-')[1]||TC.item);const i=CATALOG.findIndex(r=>r[5]===id);if(i>=0){PC.row=i;PC.cat=CATALOG[i][0];TC.item=CATALOG[i][5]||TC.item;}}
/* 분류·품목 고르기 */
function uPicker(){
  const row=CATALOG[PC.row];const cats=[...new Set(CATALOG.map(r=>r[0]))];
  const quick=SAMPLE.map(s=>{const i=CATALOG.findIndex(r=>r[5]===s.id);return `<button type="button" class="u-q" data-row="${i}" aria-pressed="${i===PC.row}"><b>${esc(s.name)}</b><small>${esc(s.spec.split('×')[0])}</small></button>`;}).join('');
  const items=CATALOG.map((r,i)=>r[0]!==PC.cat?'':`<button type="button" class="u-item${r[5]?' has':''}" data-row="${i}" aria-pressed="${i===PC.row}">
      <span class="u-iname">${esc(r[1])}</span><span class="u-ispec">${esc(r[2])}</span>
      <span class="u-iprice num">${pf(r[4])}<small>원/${esc(r[3])}</small></span>${r[5]?'<span class="u-badge">추이 분석</span>':''}</button>`).join('');
  return `<section class="panel u-pick" aria-labelledby="u-pick-h">
    <div class="u-pick-head"><h2 id="u-pick-h">품목 선택</h2>
      <div class="u-progress"><span>물가추이 분석 공개</span><b class="num">${U_ANALYZED.length}</b><span>개 품목 · 매월 확대 (목표 ${U_TARGET}개)</span>
      <i class="u-bar"><i style="width:${Math.round(U_ANALYZED.length/U_TARGET*100)}%"></i></i></div></div>
    <div class="u-quick"><span class="u-l">추이 분석 품목</span>${quick}</div>
    <div class="u-cats ptabs" role="tablist" aria-label="품목 분류">${cats.map(c=>`<button type="button" role="tab" data-cat="${c}" aria-selected="${c===PC.cat}">${c}</button>`).join('')}</div>
    <div class="u-items">${items}</div>
    <p class="u-note">가격은 부산 기준 최근 조사 가격입니다. <span class="u-badge">추이 분석</span> 품목은 4개 지역 월별 추이·시황·AI 분석·관련 뉴스를 함께 제공합니다.</p>
  </section>`;
}
/* 추이 분석이 없는 품목의 기본 정보 */
function uBasic(row){
  return `<section class="panel u-basic"><div class="u-basic-main"><span class="p-tag">${esc(row[0])}</span><h2>${esc(row[1])}</h2><p class="p-source">${esc(row[2])} · 단위 ${esc(row[3])}</p>
      <div class="u-basic-price"><span>부산 기준 가격</span><strong class="num">${pf(row[4])}</strong><small>원/${esc(row[3])}</small></div>
      <p class="u-note">대전·대구·광주 가격과 월별 추이는 협회 가격자료 연동 후 표시합니다.</p></div>
    <div class="u-basic-soon"><b>물가추이 분석 순차 공개 예정</b><p>지역별 가격추이·시황·AI 분석·관련 뉴스는 매월 품목을 늘려 공개합니다. 지금은 아래 품목에서 볼 수 있습니다.</p>
      <div class="u-soon-links">${SAMPLE.map(s=>{const i=CATALOG.findIndex(r=>r[5]===s.id);return `<button type="button" class="btn btn-line btn-sm" data-row="${i}">${esc(s.name)} 추이 보기</button>`;}).join('')}</div></div></section>`;
}
/* 선택한 품목의 가격·추이 화면 */
function uRender(){
  uSyncFromHash();
  const row=CATALOG[PC.row];let detail;
  if(row[5]){TC.item=row[5];const t=uOrigTest();detail=t.replace(/^\s*<section class="subhero">[\s\S]*?<\/section>/,'');}
  else detail=`<div class="wrap" style="padding-bottom:40px">${uBasic(row)}</div>`;
  return subHero('주요자재가격','주요자재의 지역별 가격과 물가추이·시황·AI 분석을 품목별로 한 화면에서 봅니다.','가격정보')
    +`<div class="wrap u-top">${uPicker()}<h2 class="u-dtitle" id="u-detail">${esc(row[1])} <small>${row[5]?'물가추이 분석':'기본 정보'}</small></h2></div>`+detail;
}
/* 품목·분류 클릭 */
function uBind(){
  const row=CATALOG[PC.row];
  if(row[5]){uOrigBindTest();
    document.querySelectorAll('.u-jumps a[href="#prices"]').forEach(a=>a.remove());
    document.querySelectorAll('.u-filters > *').forEach(g=>{if(/^\s*품목/.test(g.textContent))g.remove();});}
  const pick=(i,jump)=>{PC.row=+i;PC.cat=CATALOG[PC.row][0];if(CATALOG[PC.row][5])TC.item=CATALOG[PC.row][5];
    if(window.kprcRouteToPath){const path=(window.__KPRC_CTX||'')+kprcRouteToPath('prices');if(location.pathname!==path)history.replaceState({route:'prices'},'',path);window.__KPRC_ROUTE='prices';}else if(location.hash!=='#prices')history.replaceState(null,'','#prices');CURRENT='prices';
    const y=scrollY;document.getElementById('app').innerHTML=uRender();uBind();
    if(jump){const d=document.getElementById('u-detail');window.scrollTo({top:d.getBoundingClientRect().top+scrollY-90,behavior:reduceMotion?'auto':'smooth'});}else scrollTo(0,y);};
  document.querySelectorAll('.u-item,.u-q,.u-soon-links [data-row]').forEach(b=>b.onclick=()=>pick(b.dataset.row,true));
  document.querySelectorAll('.u-cats [data-cat]').forEach(b=>b.onclick=()=>{PC.cat=b.dataset.cat;const i=CATALOG.findIndex(r=>r[0]===PC.cat);pick(i,false);});
}
renderPrices=uRender;renderTest=uRender;bindPrices=uBind;bindTest=uBind;
paintTest=function(){const y=scrollY;document.getElementById('app').innerHTML=uRender();uBind();scrollTo(0,y)};
