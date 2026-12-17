
/* =========================================================
   메인 입찰정보: 4개 지회 페이지의 표준 입찰 데이터(kprc-bids)를 모아 표시
   - 지회 페이지에 공고가 올라오면 메인에도 그대로 표시됩니다.
   - 운영 시: 지회와 메인이 같은 협회 서버 응답(/api/bids)을 함께 사용
   ========================================================= */
NB.src='all';NB.hide=false;
function bidLoadAll(){
  if(window.__KPRC_BIDS)return window.__KPRC_BIDS;
  const items=[],meta={};
  BRANCH_ORDER.forEach(b=>{let html='';try{html=origHTML(b);}catch(e){}
    const m=html.match(/<script type="application\/json" id="kprc-bids">([\s\S]*?)<\/script>/);
    if(!m){meta[b]={ok:false};return;}
    try{const d=JSON.parse(m[1]);const src=d.sources||{};meta[b]={ok:true,updatedAt:d.updatedAt,mode:d.mode||''};
      (d.items||[]).forEach(x=>items.push(Object.assign({},x,{br:b,area:x.region,srcType:x.source==='g2b'?'g2b':'sido',srcName:src[x.source]||x.source})));}
    catch(e){meta[b]={ok:false,error:true};}});
  return window.__KPRC_BIDS={items,meta};
}
function bidClosed(x){return x.status==='지난 공고'||x.status==='마감'||(x.deadline&&bidDays(x.deadline)<0);}
bidList=function(){const {items}=bidLoadAll(),q=NB.q.trim();
  const L=items.filter(b=>(NB.br==='all'||b.br===NB.br)&&(NB.area==='all'||b.area===NB.area)&&(NB.kind==='all'||b.kind===NB.kind)&&(NB.src==='all'||b.srcType===NB.src)&&(!NB.hide||!bidClosed(b))&&(!q||(b.title+b.agency+(b.no||'')).includes(q)));
  const key=x=>x.deadline||x.posted||'';
  return L.sort((a,c)=>NB.sort==='recent'?(c.posted||'').localeCompare(a.posted||''):(!bidClosed(a)&&bidClosed(c)?-1:bidClosed(a)&&!bidClosed(c)?1:key(c).localeCompare(key(a))));};
function bidDeadlineHTML(x){if(!x.deadline)return '<span class="bdd off">공고문 참조</span>';const d=bidDays(x.deadline);return (d<0?'<span class="bdd off">마감</span>':d===0?'<span class="bdd hot">오늘 마감</span>':`<span class="bdd${d<=3?' hot':''}">D-${d}</span>`)+' '+x.deadline.slice(5).replace('-','.');}
function bidDocBtn(x){return `<a class="bdoc${x.urlType==='게시판'?' board':''}" href="${esc(x.url)}" target="_blank" rel="noopener noreferrer" title="${x.urlType==='게시판'?'시·도 고시공고 게시판에서 확인':'나라장터 공고 상세 페이지로 이동'}">${x.urlType==='게시판'?'게시판':'공고 보기'} ↗<span class="sr"> (새 창)</span></a>`;}
renderBids=function(){
  const {items,meta}=bidLoadAll();
  const sum=BRANCH_ORDER.map(b=>{const ok=meta[b]&&meta[b].ok;const n=items.filter(x=>x.br===b).length;
    return `<button type="button" class="bsum-card${ok?'':' wait'}" data-br="${b}" style="--bc:${BR[b].color}" aria-pressed="${NB.br===b}"><i></i><b>${BR[b].name}</b><small>${BR[b].areas.join(' · ')}</small>`+
      (ok?`<span class="bsum-n"><strong class="num">${n}</strong>건</span><span class="bsum-src">지회 페이지 연동</span>`:`<span class="bsum-n wait">연동 대기</span><span class="bsum-src">지회 페이지 반영 후 자동 표시</span>`)+`</button>`;}).join('');
  return subHero('입찰정보','4개 지회 홈페이지의 입찰정보(나라장터 · 시·도 공고)를 한곳에 모아 지역별·분야별로 봅니다.','정보서비스')+`
  <div class="wrap bidwrap">
    <div class="bid-banner"><b>지회 연동 · 나라장터 API</b> 각 지회 페이지에 올라온 입찰정보가 이 화면에 그대로 모입니다. 공고명이나 「공고 보기」를 누르면 나라장터(또는 시·도) 공고 페이지로 이동합니다. 대구경북은 현재 시안 스냅샷(최근 공고 일부)이며, 지회 수집 프로그램 실행 시 진행 중 공고로 자동 교체됩니다.</div>
    <div class="bsum">${sum}</div>
    <div class="panel bfilter">
      <div class="bf-row"><span class="bf-l">지역</span><div class="seg" id="nb-br">${[['all','전체 지회'],...BRANCH_ORDER.map(b=>[b,BR[b].short])].map(([k,l])=>`<button type="button" data-v="${k}" aria-pressed="${NB.br===k}">${l}</button>`).join('')}</div></div>
      <div class="bf-row" id="nb-area-row"></div>
      <div class="bf-row"><span class="bf-l">분야</span><div class="seg" id="nb-kind">${BID_KINDS.map(([k,l])=>`<button type="button" data-v="${k}" aria-pressed="${NB.kind===k}">${l}</button>`).join('')}</div>
        <span class="bf-l" style="margin-left:8px">출처</span><div class="seg" id="nb-src">${[['all','전체'],['g2b','나라장터'],['sido','시·도']].map(([k,l])=>`<button type="button" data-v="${k}" aria-pressed="${NB.src===k}">${l}</button>`).join('')}</div></div>
      <div class="bf-row"><div class="bf-tools" style="margin-left:0"><label class="bf-chk"><input type="checkbox" id="nb-hide" ${NB.hide?'checked':''}> 마감·지난 공고 숨기기</label>
        <label class="sr" for="nb-sort">정렬</label><select id="nb-sort" class="inp"><option value="deadline">마감 임박순</option><option value="recent">최신 공고순</option></select>
        <label class="sr" for="nb-q">공고명·발주기관·공고번호 검색</label><input id="nb-q" class="inp" type="search" placeholder="공고명·발주기관·공고번호 검색" value="${esc(NB.q)}"></div></div>
    </div>
    <div class="panel"><div class="bid-head"><span>총 <b id="nb-count" class="num">0</b>건</span><span class="note">출처: 각 지회 홈페이지 입찰정보</span></div><div id="nb-list"></div></div>
    <p class="note" style="margin-top:12px">운영 시 협회 서버가 조달청 나라장터 입찰공고 API와 시·도 고시공고 게시판을 수집하고, 지회 페이지와 이 화면이 같은 자료를 함께 사용합니다. 참가자격은 반드시 공고문에서 확인하세요.</p>
  </div>`;
};
bindBids=function(){
  const {meta}=bidLoadAll();
  const area=()=>{const row=$('#nb-area-row');if(NB.br==='all'){row.innerHTML='';row.hidden=true;return;}row.hidden=false;
    row.innerHTML=`<span class="bf-l">시·도</span><div class="seg" id="nb-area">${[['all','전체'],...BR[NB.br].areas.map(a=>[a,a])].map(([k,l])=>`<button type="button" data-v="${k}" aria-pressed="${NB.area===k}">${l}</button>`).join('')}</div>`;
    $('#nb-area').onclick=e=>{const b=e.target.closest('button');if(!b)return;NB.area=b.dataset.v;$$('#nb-area button').forEach(x=>x.setAttribute('aria-pressed',String(x===b)));draw();};};
  const draw=()=>{const L=bidList();$('#nb-count').textContent=L.length;
    let html='';
    if(L.length)html=`<div class="tbl-wrap"><table class="tbl btbl"><thead><tr><th>분야</th><th>공고명 · 발주기관 · 공고번호</th><th>지역</th><th>출처</th><th>공고일</th><th>마감</th><th class="c">공고</th></tr></thead><tbody>${L.map(b=>`<tr${bidClosed(b)?' class="closed"':''}>
      <td>${bidKindTag(b.kind)}</td>
      <td><a class="t1 tlink" href="${esc(b.url)}" target="_blank" rel="noopener noreferrer">${esc(b.title)}</a><small class="borg">${esc(b.agency)}${b.no?' · '+esc(b.no):''}${b.price?' · '+esc(b.price):''}</small></td>
      <td style="white-space:nowrap">${bchip(b.br)} ${b.area}</td>
      <td style="white-space:nowrap"><span class="bsrc ${b.srcType}">${esc(b.srcName)}</span></td>
      <td class="num" style="white-space:nowrap">${b.posted?b.posted.slice(5).replace('-','.'):'—'}</td>
      <td class="num" style="white-space:nowrap">${bidDeadlineHTML(b)}</td>
      <td class="c">${bidDocBtn(b)}</td></tr>`).join('')}</tbody></table></div>`;
    else html='<div class="empty">조건에 맞는 공고가 없습니다. 지역·분야·출처를 바꾸거나 "마감·지난 공고 숨기기"를 해제해 보세요.</div>';
    const waits=BRANCH_ORDER.filter(b=>!(meta[b]&&meta[b].ok)&&(NB.br==='all'||NB.br===b));
    if(waits.length)html+=`<p class="bwait">${waits.map(b=>BR[b].name).join(' · ')}: 지회 홈페이지 입찰정보 반영 후 이 목록에 자동으로 합쳐집니다.</p>`;
    $('#nb-list').innerHTML=html;
    $$('.bsum-card').forEach(c=>c.setAttribute('aria-pressed',String(c.dataset.br===NB.br)));};
  const setBr=v=>{NB.br=v;NB.area='all';$$('#nb-br button').forEach(x=>x.setAttribute('aria-pressed',String(x.dataset.v===v)));area();draw();history.replaceState(null,'',v==='all'?'#bids':'#bids-'+v);};
  $('#nb-br').onclick=e=>{const b=e.target.closest('button');if(b)setBr(b.dataset.v);};
  $$('.bsum-card').forEach(c=>c.onclick=()=>setBr(NB.br===c.dataset.br?'all':c.dataset.br));
  const seg=(id,key)=>{$(id).onclick=e=>{const b=e.target.closest('button');if(!b)return;NB[key]=b.dataset.v;$$(id+' button').forEach(x=>x.setAttribute('aria-pressed',String(x===b)));draw();};};
  seg('#nb-kind','kind');seg('#nb-src','src');
  $('#nb-hide').onchange=e=>{NB.hide=e.target.checked;draw();};
  $('#nb-sort').value=NB.sort;$('#nb-sort').onchange=e=>{NB.sort=e.target.value;draw();};
  $('#nb-q').oninput=e=>{NB.q=e.target.value;draw();};
  NB.br=BF.br||'all';NB.area='all';$$('#nb-br button').forEach(x=>x.setAttribute('aria-pressed',String(x.dataset.v===NB.br)));area();draw();
};
/* 모바일 */
function m_renderBids(){
  return `<div class="m-pagehead"><p class="m-crumb">정보서비스</p><h1>입찰정보</h1><p class="m-desc">4개 지회 홈페이지의 입찰정보를 모아 봅니다.</p></div>
  <section class="m-sec"><p class="m-note m-bidnote">지회 연동 · 공고를 누르면 나라장터(또는 시·도) 공고 페이지로 이동합니다. 대구경북은 현재 시안 스냅샷입니다.</p>
    <div class="m-chips" role="group" aria-label="지회" id="mb-br">${[['all','전체'],...m_ORDER.map(b=>[b,m_D.BR[b].short])].map(([k,l])=>`<button type="button" data-v="${k}" aria-pressed="${NB.br===k}">${l}</button>`).join('')}</div>
    <div class="m-chips" role="group" aria-label="분야" id="mb-kind" style="margin-top:8px">${BID_KINDS.map(([k,l])=>`<button type="button" data-v="${k}" aria-pressed="${NB.kind===k}">${l}</button>`).join('')}</div>
    <div class="m-chips" role="group" aria-label="출처" id="mb-src" style="margin-top:8px">${[['all','출처 전체'],['g2b','나라장터'],['sido','시·도']].map(([k,l])=>`<button type="button" data-v="${k}" aria-pressed="${NB.src===k}">${l}</button>`).join('')}</div>
    <label class="m-sr" for="mb-q">공고 검색</label><input id="mb-q" class="m-search" type="search" placeholder="공고명·발주기관·공고번호 검색" value="${m_esc(NB.q)}">
    <p class="m-note" style="margin:12px 2px 8px">총 <b id="mb-count" class="m-num">0</b>건</p>
    <div class="m-card" id="mb-list" style="overflow:hidden"></div>
    <p class="m-note" id="mb-wait" style="margin-top:10px"></p></section>`;
}
function m_bindBids(){
  const {meta}=bidLoadAll();
  const draw=()=>{NB.area='all';const L=bidList();m_$('#mb-count').textContent=L.length;
    m_$('#mb-list').innerHTML=L.length?L.map(b=>`<a class="m-bid" href="${m_esc(b.url)}" target="_blank" rel="noopener noreferrer"><span class="m-bid-top">${m_bchip(b.br)}<span class="m-tag">${b.kind==='물품'?'물품·제조':b.kind}</span><span class="m-tag">${m_esc(b.srcName)}</span><span class="m-bid-dd">${b.urlType==='게시판'?'게시판 ↗':'공고 보기 ↗'}</span></span>
      <b>${m_esc(b.title)}</b><span class="m-bid-meta">${m_esc(b.agency)} · ${b.area}${b.no?' · '+m_esc(b.no):''}${b.deadline?' · 마감 '+b.deadline.slice(5).replace('-','.'):''}${b.status?' · '+m_esc(b.status):''}</span></a>`).join(''):'<p class="m-panel m-note">조건에 맞는 공고가 없습니다.</p>';
    const waits=BRANCH_ORDER.filter(b=>!(meta[b]&&meta[b].ok)&&(NB.br==='all'||NB.br===b));
    m_$('#mb-wait').textContent=waits.length?waits.map(b=>BR[b].name).join(' · ')+': 지회 홈페이지 입찰정보 반영 후 자동으로 합쳐집니다.':'';};
  const seg=(id,key)=>m_$(id).addEventListener('click',e=>{const b=e.target.closest('button');if(!b)return;NB[key]=b.dataset.v;m_$$(id+' button').forEach(x=>x.setAttribute('aria-pressed',String(x===b)));draw();});
  seg('#mb-br','br');seg('#mb-kind','kind');seg('#mb-src','src');m_$('#mb-q').addEventListener('input',e=>{NB.q=e.target.value;draw();});draw();
}
