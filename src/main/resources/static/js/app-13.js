/* =========================================================
   입찰정보 탭 (시안) — 4개 지회 관할 지역 공고를 지역·분야별로 통합
   실제 운영: 협회 서버가 조달청 나라장터 입찰공고 API를 하루 3회 수집해 같은 형식으로 제공
   ========================================================= */
const BID_KINDS=[['all','전체 분야'],['공사','공사'],['물품','물품'],['용역','용역'],['기타','기타']];
/* 메인 입찰은 app-17이 지회 #kprc-bids를 합쳐 표시. 예시 샘플은 비움. */
const BID_SAMPLE=[];
const NB={br:'all',area:'all',kind:'all',q:'',hide:true,sort:'deadline'};
/* 마감까지 남은 날, 목록 필터, D-day */
function bidDays(iso){const t=new Date();t.setHours(0,0,0,0);return Math.round((new Date(iso+'T00:00:00')-t)/864e5);}
function bidList(){const q=NB.q.trim();
  let L=BID_SAMPLE.filter(b=>(NB.br==='all'||b.br===NB.br)&&(NB.area==='all'||b.area===NB.area)&&(NB.kind==='all'||b.kind===NB.kind)&&(!NB.hide||bidDays(b.deadline)>=0)&&(!q||(b.title+b.agency).includes(q)));
  return L.sort((a,c)=>NB.sort==='recent'?c.posted.localeCompare(a.posted):a.deadline.localeCompare(c.deadline));}
function bidDday(iso){const d=bidDays(iso);return d<0?'<span class="bdd off">마감</span>':d===0?'<span class="bdd hot">오늘 마감</span>':`<span class="bdd${d<=3?' hot':''}">D-${d}</span>`;}
function bidKindTag(k){return `<span class="bkind k-${k||'기타'}">${esc(k||'기타')}</span>`;}
/* PC 입찰 시안. 같은 함수는 app-17 이 이어서 다시 정의한다 */
renderBids=function(){
  const sum=BRANCH_ORDER.map(b=>{const n=BID_SAMPLE.filter(x=>x.br===b&&bidDays(x.deadline)>=0).length;const soon=BID_SAMPLE.filter(x=>x.br===b&&bidDays(x.deadline)>=0&&bidDays(x.deadline)<=3).length;
    return `<button type="button" class="bsum-card" data-br="${b}" style="--bc:${BR[b].color}" aria-pressed="${NB.br===b}"><i></i><b>${BR[b].name}</b><small>${BR[b].areas.join(' · ')}</small><span class="bsum-n"><strong class="num">${n}</strong>건 진행</span>${soon?`<span class="bsum-soon">마감 임박 ${soon}건</span>`:''}</button>`;}).join('');
  return subHero('입찰정보','4개 지회 관할 지역의 공공 입찰공고를 한곳에서 지역별·분야별로 나눠 봅니다.','정보서비스')+`
  <div class="wrap bidwrap">
    <div class="bsum">${sum}</div>
    <div class="panel bfilter">
      <div class="bf-row"><span class="bf-l">지역</span><div class="seg" id="nb-br">${[['all','전체 지회'],...BRANCH_ORDER.map(b=>[b,BR[b].short])].map(([k,l])=>`<button type="button" data-v="${k}" aria-pressed="${NB.br===k}">${l}</button>`).join('')}</div></div>
      <div class="bf-row" id="nb-area-row"></div>
      <div class="bf-row"><span class="bf-l">분야</span><div class="seg" id="nb-kind">${BID_KINDS.map(([k,l])=>`<button type="button" data-v="${k}" aria-pressed="${NB.kind===k}">${l}</button>`).join('')}</div>
        <div class="bf-tools"><label class="bf-chk"><input type="checkbox" id="nb-hide" ${NB.hide?'checked':''}> 마감 공고 숨기기</label>
        <label class="sr" for="nb-sort">정렬</label><select id="nb-sort" class="inp"><option value="deadline">마감 임박순</option><option value="recent">최신 공고순</option></select>
        <label class="sr" for="nb-q">공고명·발주기관 검색</label><input id="nb-q" class="inp" type="search" placeholder="공고명·발주기관 검색" value="${esc(NB.q)}"></div></div>
    </div>
    <div class="panel"><div class="bid-head"><span>총 <b id="nb-count" class="num">0</b>건</span><span class="note">${DEMO} 화면 시안 · 예시 공고</span></div><div id="nb-list"></div></div>
    <p class="note" style="margin-top:12px">실제 운영 시 협회 서버가 조달청 나라장터 입찰공고 API로 4개 지회 관할 지역 공고를 하루 3회 수집해 이 화면에 표시합니다. 공고 원문과 참가자격은 나라장터에서 확인하세요.</p>
  </div>`;
};
bindBids=function(){
  const area=()=>{const row=$('#nb-area-row');if(NB.br==='all'){row.innerHTML='';row.hidden=true;return;}row.hidden=false;
    row.innerHTML=`<span class="bf-l">시·도</span><div class="seg" id="nb-area">${[['all','전체'],...BR[NB.br].areas.map(a=>[a,a])].map(([k,l])=>`<button type="button" data-v="${k}" aria-pressed="${NB.area===k}">${l}</button>`).join('')}</div>`;
    $('#nb-area').onclick=e=>{const b=e.target.closest('button');if(!b)return;NB.area=b.dataset.v;$$('#nb-area button').forEach(x=>x.setAttribute('aria-pressed',String(x===b)));draw();};};
  const draw=()=>{const L=bidList();$('#nb-count').textContent=L.length;
    $('#nb-list').innerHTML=L.length?`<div class="tbl-wrap"><table class="tbl btbl"><thead><tr><th>분야</th><th>공고명 · 발주기관</th><th>지역</th><th>공고일</th><th>마감</th><th class="r">추정가격</th><th class="c">원문</th></tr></thead><tbody>${L.map(b=>`<tr>
      <td>${bidKindTag(b.kind)}</td><td><span class="t1">${esc(b.title)} <span class="demo">예시</span></span><small class="borg">${esc(b.agency)}</small></td>
      <td style="white-space:nowrap">${bchip(b.br)} ${b.area}</td><td class="num" style="white-space:nowrap">${b.posted.slice(5).replace('-','.')}</td>
      <td class="num" style="white-space:nowrap">${bidDday(b.deadline)} ${b.deadline.slice(5).replace('-','.')}</td><td class="r num" style="white-space:nowrap">${esc(b.price)}</td>
      <td class="c">${ext(b.url,'원문 보기','link')}</td></tr>`).join('')}</tbody></table></div>`:'<div class="empty">조건에 맞는 공고가 없습니다. 지역이나 분야를 바꿔 보세요.</div>';
    $$('.bsum-card').forEach(c=>c.setAttribute('aria-pressed',String(c.dataset.br===NB.br)));};
  const setBr=v=>{NB.br=v;NB.area='all';$$('#nb-br button').forEach(x=>x.setAttribute('aria-pressed',String(x.dataset.v===v)));area();draw();if(window.kprcRouteToPath){const route=v==='all'?'bids':'bids-'+v;const path=(window.__KPRC_CTX||'')+kprcRouteToPath(route);if(location.pathname!==path)history.replaceState({route:route},'',path);window.__KPRC_ROUTE=route;}else history.replaceState(null,'',v==='all'?'#bids':'#bids-'+v);};
  $('#nb-br').onclick=e=>{const b=e.target.closest('button');if(b)setBr(b.dataset.v);};
  $$('.bsum-card').forEach(c=>c.onclick=()=>setBr(NB.br===c.dataset.br?'all':c.dataset.br));
  $('#nb-kind').onclick=e=>{const b=e.target.closest('button');if(!b)return;NB.kind=b.dataset.v;$$('#nb-kind button').forEach(x=>x.setAttribute('aria-pressed',String(x===b)));draw();};
  $('#nb-hide').onchange=e=>{NB.hide=e.target.checked;draw();};
  $('#nb-sort').value=NB.sort;$('#nb-sort').onchange=e=>{NB.sort=e.target.value;draw();};
  $('#nb-q').oninput=e=>{NB.q=e.target.value;draw();};
  NB.br=BF.br||'all';NB.area='all';$$('#nb-br button').forEach(x=>x.setAttribute('aria-pressed',String(x.dataset.v===NB.br)));area();draw();
};
/* 모바일 입찰 시안 */
function m_renderBids(){
  return `<div class="m-pagehead"><p class="m-crumb">정보서비스</p><h1>입찰정보</h1><p class="m-desc">4개 지회 관할 지역 공고를 지역·분야별로 봅니다.</p></div>
  <section class="m-sec"><div class="m-chips" role="group" aria-label="지회" id="mb-br">${[['all','전체'],...m_ORDER.map(b=>[b,m_D.BR[b].short])].map(([k,l])=>`<button type="button" data-v="${k}" aria-pressed="${NB.br===k}">${l}</button>`).join('')}</div>
    <div class="m-chips" role="group" aria-label="분야" id="mb-kind" style="margin-top:8px">${BID_KINDS.map(([k,l])=>`<button type="button" data-v="${k}" aria-pressed="${NB.kind===k}">${l}</button>`).join('')}</div>
    <label class="m-sr" for="mb-q">공고 검색</label><input id="mb-q" class="m-search" type="search" placeholder="공고명·발주기관 검색" value="${m_esc(NB.q)}">
    <p class="m-note" style="margin:12px 2px 8px">총 <b id="mb-count" class="m-num">0</b>건 · 마감 임박순 · <span class="m-demo">예시</span></p>
    <div class="m-card" id="mb-list" style="overflow:hidden"></div>
    <p class="m-note" style="margin-top:10px">실제 운영 시 조달청 나라장터 API로 자동 수집해 표시합니다.</p></section>`;
}
function m_bindBids(){
  const draw=()=>{NB.area='all';const L=bidList();m_$('#mb-count').textContent=L.length;
    m_$('#mb-list').innerHTML=L.length?L.map(b=>`<a class="m-bid" href="${b.url}" target="_blank" rel="noopener noreferrer"><span class="m-bid-top">${m_bchip(b.br)}<span class="m-tag">${m_esc(b.kind||'기타')}</span><span class="m-bid-dd">${bidDday(b.deadline)}</span></span>
      <b>${m_esc(b.title)}</b><span class="m-bid-meta">${m_esc(b.agency)} · ${b.area} · 마감 ${b.deadline.slice(5).replace('-','.')}${b.price?' · '+m_esc(b.price):''}</span></a>`).join(''):'<p class="m-panel m-note">조건에 맞는 공고가 없습니다.</p>';};
  const seg=(id,key)=>m_$(id).addEventListener('click',e=>{const b=e.target.closest('button');if(!b)return;NB[key]=b.dataset.v;m_$$(id+' button').forEach(x=>x.setAttribute('aria-pressed',String(x===b)));draw();});
  seg('#mb-br','br');seg('#mb-kind','kind');m_$('#mb-q').addEventListener('input',e=>{NB.q=e.target.value;draw();});draw();
}
