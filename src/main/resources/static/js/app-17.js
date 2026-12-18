/* =========================================================
   메인 입찰정보: 4개 지회 페이지의 표준 입찰 데이터(kprc-bids)를 모아 표시
   - 지회 페이지에 공고가 올라오면 메인에도 그대로 표시됩니다.
   - 운영 시: 지회와 메인이 같은 협회 서버 응답(/api/bids)을 함께 사용
   ========================================================= */
NB.src='all';NB.hide=false;NB.page=0;
/* 10건 단위 페이지 계산·버튼 */
function bidWindow(total){
  const pages=Math.max(1,Math.ceil(total/10)||1);
  let page=NB.page|0;
  if(page<0||page>=pages)page=0;
  NB.page=page;
  const groupStart=Math.floor(page/5)*5;
  return {pages,page,start:page*10,end:Math.min(page*10+10,total),groupStart,groupEnd:Math.min(groupStart+4,pages-1)};
}
function bidPager(w){
  const btn=(action,label,disabled,current)=>`<button type="button" class="lp-page" data-bid-page="${action}"${disabled?' disabled':''}${current?' aria-current="page"':''}>${label}</button>`;
  let nums='';
  for(let i=w.groupStart;i<=w.groupEnd;i++)nums+=btn(i,i+1,false,i===w.page);
  return `<nav class="lp-pager" aria-label="페이지">${btn('group-prev','«',w.groupStart===0)}${btn('prev','‹',w.page===0)}${nums}${btn('next','›',w.page>=w.pages-1)}${btn('group-next','»',w.groupEnd>=w.pages-1)}</nav>`;
}
function bidTurn(action,w){
  if(action==='prev')NB.page=w.page-1;
  else if(action==='next')NB.page=w.page+1;
  else if(action==='group-prev')NB.page=w.groupStart-1;
  else if(action==='group-next')NB.page=w.groupEnd+1;
  else NB.page=Number(action);
}
/* 4개 지회 스냅샷을 한곳에 모은다 */
function bidLoadAll(){
  if(window.__KPRC_BIDS)return window.__KPRC_BIDS;
  return window.__KPRC_BIDS={items:[],meta:Object.fromEntries(BRANCH_ORDER.map(b=>[b,{ok:false}])),loading:true};
}
function bidIngest(b,d){
  const src=d.sources||{};
  const items=(d.items||[]).map(x=>Object.assign({},x,{br:b,area:x.region,srcType:x.source==='g2b'?'g2b':'sido',srcName:src[x.source]||x.source}));
  return {ok:true,updatedAt:d.updatedAt,mode:d.mode||'',items};
}
/** 지회 페이지(#kprc-bids)와 같은 스냅샷을 /branch-bids 로 모아 홈 입찰탭에 반영 */
function bidRefreshFromBranches(done){
  const ctx=window.__KPRC_CTX||'';
  const items=[],meta={};
  let left=BRANCH_ORDER.length;
  const finish=(b,part)=>{
    meta[b]={ok:!!part.ok,updatedAt:part.updatedAt,mode:part.mode||'',error:!!part.error};
    if(part.items&&part.items.length)items.push.apply(items,part.items);
    if(--left===0){window.__KPRC_BIDS={items,meta,loading:false};if(done)done(window.__KPRC_BIDS);}
  };
  BRANCH_ORDER.forEach(b=>{
    fetch(ctx+'/branch-bids/'+b,{credentials:'same-origin',cache:'no-store'})
      .then(r=>{if(!r.ok)throw new Error('no');return r.json();})
      .then(d=>finish(b,bidIngest(b,d)))
      .catch(()=>{
        try{
          const html=typeof origHTML==='function'?origHTML(b):'';
          const m=html&&html.match(/<script type="application\/json" id="kprc-bids">([\s\S]*?)<\/script>/);
          if(m){finish(b,bidIngest(b,JSON.parse(m[1])));return;}
        }catch(e){}
        finish(b,{ok:false});
      });
  });
}
/* 마감 여부, D-day, 공고 버튼 */
function bidClosed(x){return x.status==='지난 공고'||x.status==='마감'||(x.deadline&&bidDays(x.deadline)<0);}
bidList=function(){const {items}=bidLoadAll(),q=NB.q.trim();
  const L=items.filter(b=>(NB.br==='all'||b.br===NB.br)&&(NB.area==='all'||b.area===NB.area)&&(NB.kind==='all'||b.kind===NB.kind)&&(NB.src==='all'||b.srcType===NB.src)&&(!NB.hide||!bidClosed(b))&&(!q||(b.title+b.agency+(b.no||'')).includes(q)));
  const key=x=>x.deadline||x.posted||'';
  return L.sort((a,c)=>NB.sort==='recent'?(c.posted||'').localeCompare(a.posted||''):(!bidClosed(a)&&bidClosed(c)?-1:bidClosed(a)&&!bidClosed(c)?1:key(c).localeCompare(key(a))));};
function bidDeadlineHTML(x){if(!x.deadline)return '<span class="bdd off">공고문 참조</span>';const d=bidDays(x.deadline);return (d<0?'<span class="bdd off">마감</span>':d===0?'<span class="bdd hot">오늘 마감</span>':`<span class="bdd${d<=3?' hot':''}">D-${d}</span>`)+' '+x.deadline.slice(5).replace('-','.');}
function bidDocBtn(x){return `<a class="bdoc${x.urlType==='게시판'?' board':''}" href="${esc(x.url)}" target="_blank" rel="noopener noreferrer" title="${x.urlType==='게시판'?'시·도 고시공고 게시판에서 확인':'나라장터 공고 상세 페이지로 이동'}">${x.urlType==='게시판'?'게시판':'공고 보기'} ↗<span class="sr"> (새 창)</span></a>`;}
/* PC 입찰 화면. 지회 스냅샷을 합쳐 보여 준다 */
renderBids=function(){
  const {items,meta}=bidLoadAll();
  const sum=BRANCH_ORDER.map(b=>{const ok=meta[b]&&meta[b].ok;const n=items.filter(x=>x.br===b).length;
    return `<button type="button" class="bsum-card${ok?'':' wait'}" data-br="${b}" style="--bc:${BR[b].color}" aria-pressed="${NB.br===b}"><i></i><b>${BR[b].name}</b><small>${BR[b].areas.join(' · ')}</small>`+
      (ok?`<span class="bsum-n"><strong class="num">${n}</strong>건</span><span class="bsum-src">지회 페이지 연동</span>`:`<span class="bsum-n wait">연동 대기</span><span class="bsum-src">지회 페이지 반영 후 자동 표시</span>`)+`</button>`;}).join('');
  return subHero('입찰정보','4개 지회 홈페이지의 입찰정보(나라장터 · 시·도 공고)를 한곳에 모아 지역별·분야별로 봅니다.','정보서비스')+`
  <div class="wrap bidwrap">
    <div class="bid-banner"><b>지회 연동 · 나라장터 API</b> 각 지회 페이지에 올라온 입찰정보가 이 화면에 그대로 모입니다. 공고명이나 「공고 보기」를 누르면 나라장터(또는 시·도) 공고 페이지로 이동합니다. 4개 지회 스냅샷은 협회 서버 수집 결과와 동기화됩니다.</div>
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
  const area=()=>{const row=$('#nb-area-row');if(NB.br==='all'){row.innerHTML='';row.hidden=true;return;}row.hidden=false;
    row.innerHTML=`<span class="bf-l">시·도</span><div class="seg" id="nb-area">${[['all','전체'],...BR[NB.br].areas.map(a=>[a,a])].map(([k,l])=>`<button type="button" data-v="${k}" aria-pressed="${NB.area===k}">${l}</button>`).join('')}</div>`;
    $('#nb-area').onclick=e=>{const b=e.target.closest('button');if(!b)return;NB.area=b.dataset.v;NB.page=0;$$('#nb-area button').forEach(x=>x.setAttribute('aria-pressed',String(x===b)));draw();};};
  const paintSummary=()=>{const {items,meta}=bidLoadAll();
    $$('.bsum-card').forEach(c=>{const b=c.dataset.br,ok=meta[b]&&meta[b].ok,n=items.filter(x=>x.br===b).length;
      c.classList.toggle('wait',!ok);
      const nEl=c.querySelector('.bsum-n'),sEl=c.querySelector('.bsum-src');
      if(nEl)nEl.innerHTML=ok?`<strong class="num">${n}</strong>건`:'연동 대기';
      if(sEl)sEl.textContent=ok?'지회 페이지 연동':'지회 페이지 반영 후 자동 표시';
      c.setAttribute('aria-pressed',String(b===NB.br));});};
  const draw=()=>{const {meta}=bidLoadAll(),L=bidList(),w=bidWindow(L.length);$('#nb-count').textContent=L.length;
    let html='';
    if(bidLoadAll().loading)html='<div class="empty">지회 입찰정보를 불러오는 중입니다…</div>';
    else if(L.length)html=`<div class="tbl-wrap"><table class="tbl btbl"><thead><tr><th>분야</th><th>공고명 · 발주기관 · 공고번호</th><th>지역</th><th>출처</th><th>공고일</th><th>마감</th><th class="c">공고</th></tr></thead><tbody>${L.slice(w.start,w.end).map(b=>`<tr${bidClosed(b)?' class="closed"':''}>
      <td>${bidKindTag(b.kind)}</td>
      <td><a class="t1 tlink" href="${esc(b.url)}" target="_blank" rel="noopener noreferrer">${esc(b.title)}</a><small class="borg">${esc(b.agency)}${b.no?' · '+esc(b.no):''}${b.price?' · '+esc(b.price):''}</small></td>
      <td style="white-space:nowrap">${bchip(b.br)} ${b.area}</td>
      <td style="white-space:nowrap"><span class="bsrc ${b.srcType}">${esc(b.srcName)}</span></td>
      <td class="num" style="white-space:nowrap">${b.posted?b.posted.slice(5).replace('-','.'):'—'}</td>
      <td class="num" style="white-space:nowrap">${bidDeadlineHTML(b)}</td>
      <td class="c">${bidDocBtn(b)}</td></tr>`).join('')}</tbody></table></div>${bidPager(w)}`;
    else html='<div class="empty">조건에 맞는 공고가 없습니다. 지역·분야·출처를 바꾸거나 "마감·지난 공고 숨기기"를 해제해 보세요.</div>';
    const waits=BRANCH_ORDER.filter(b=>!(meta[b]&&meta[b].ok)&&(NB.br==='all'||NB.br===b));
    if(waits.length)html+=`<p class="bwait">${waits.map(b=>BR[b].name).join(' · ')}: 지회 홈페이지 입찰정보 반영 후 이 목록에 자동으로 합쳐집니다.</p>`;
    $('#nb-list').innerHTML=html;
    const nav=$('#nb-list .lp-pager');
    if(nav)nav.onclick=e=>{const b=e.target.closest('button');if(!b||b.disabled)return;bidTurn(b.dataset.bidPage,w);draw();};
    paintSummary();};
  const setBr=v=>{NB.br=v;NB.area='all';NB.page=0;$$('#nb-br button').forEach(x=>x.setAttribute('aria-pressed',String(x.dataset.v===v)));area();draw();if(window.kprcRouteToPath){const route=v==='all'?'bids':'bids-'+v;const path=(window.__KPRC_CTX||'')+kprcRouteToPath(route);if(location.pathname!==path)history.replaceState({route:route},'',path);window.__KPRC_ROUTE=route;}else history.replaceState(null,'',v==='all'?'#bids':'#bids-'+v);};
  $('#nb-br').onclick=e=>{const b=e.target.closest('button');if(b)setBr(b.dataset.v);};
  $$('.bsum-card').forEach(c=>c.onclick=()=>setBr(NB.br===c.dataset.br?'all':c.dataset.br));
  const seg=(id,key)=>{$(id).onclick=e=>{const b=e.target.closest('button');if(!b)return;NB[key]=b.dataset.v;NB.page=0;$$(id+' button').forEach(x=>x.setAttribute('aria-pressed',String(x===b)));draw();};};
  seg('#nb-kind','kind');seg('#nb-src','src');
  $('#nb-hide').onchange=e=>{NB.hide=e.target.checked;NB.page=0;draw();};
  $('#nb-sort').value=NB.sort;$('#nb-sort').onchange=e=>{NB.sort=e.target.value;NB.page=0;draw();};
  $('#nb-q').oninput=e=>{NB.q=e.target.value;NB.page=0;draw();};
  NB.br=BF.br||'all';NB.area='all';$$('#nb-br button').forEach(x=>x.setAttribute('aria-pressed',String(x.dataset.v===NB.br)));area();draw();
  window.__KPRC_BIDS=null;bidRefreshFromBranches(()=>{area();draw();});
};
/* 모바일 입찰 화면 */
function m_renderBids(){
  return `<div class="m-pagehead"><p class="m-crumb">정보서비스</p><h1>입찰정보</h1><p class="m-desc">4개 지회 홈페이지의 입찰정보를 모아 봅니다.</p></div>
  <section class="m-sec"><p class="m-note m-bidnote">지회 연동 · 공고를 누르면 나라장터(또는 시·도) 공고 페이지로 이동합니다. 4개 지회 스냅샷과 동기화됩니다.</p>
    <div class="m-chips" role="group" aria-label="지회" id="mb-br">${[['all','전체'],...m_ORDER.map(b=>[b,m_D.BR[b].short])].map(([k,l])=>`<button type="button" data-v="${k}" aria-pressed="${NB.br===k}">${l}</button>`).join('')}</div>
    <div class="m-chips" role="group" aria-label="분야" id="mb-kind" style="margin-top:8px">${BID_KINDS.map(([k,l])=>`<button type="button" data-v="${k}" aria-pressed="${NB.kind===k}">${l}</button>`).join('')}</div>
    <div class="m-chips" role="group" aria-label="출처" id="mb-src" style="margin-top:8px">${[['all','출처 전체'],['g2b','나라장터'],['sido','시·도']].map(([k,l])=>`<button type="button" data-v="${k}" aria-pressed="${NB.src===k}">${l}</button>`).join('')}</div>
    <label class="m-sr" for="mb-q">공고 검색</label><input id="mb-q" class="m-search" type="search" placeholder="공고명·발주기관·공고번호 검색" value="${m_esc(NB.q)}">
    <p class="m-note" style="margin:12px 2px 8px">총 <b id="mb-count" class="m-num">0</b>건</p>
    <div class="m-card" id="mb-list" style="overflow:hidden"></div>
    <p class="m-note" id="mb-wait" style="margin-top:10px"></p></section>`;
}
function m_bindBids(){
  const draw=()=>{const {meta}=bidLoadAll();NB.area='all';const L=bidList(),w=bidWindow(L.length);m_$('#mb-count').textContent=L.length;
    m_$('#mb-list').innerHTML=bidLoadAll().loading?'<p class="m-panel m-note">지회 입찰정보를 불러오는 중입니다…</p>':(L.length?L.slice(w.start,w.end).map(b=>`<a class="m-bid" href="${m_esc(b.url)}" target="_blank" rel="noopener noreferrer"><span class="m-bid-top">${m_bchip(b.br)}<span class="m-tag">${m_esc(b.kind||'기타')}</span><span class="m-tag">${m_esc(b.srcName)}</span><span class="m-bid-dd">${b.urlType==='게시판'?'게시판 ↗':'공고 보기 ↗'}</span></span>
      <b>${m_esc(b.title)}</b><span class="m-bid-meta">${m_esc(b.agency)} · ${b.area}${b.no?' · '+m_esc(b.no):''}${b.deadline?' · 마감 '+b.deadline.slice(5).replace('-','.'):''}${b.status?' · '+m_esc(b.status):''}</span></a>`).join('')+bidPager(w):'<p class="m-panel m-note">조건에 맞는 공고가 없습니다.</p>');
    const nav=m_$('#mb-list .lp-pager');
    if(nav)nav.onclick=e=>{const b=e.target.closest('button');if(!b||b.disabled)return;bidTurn(b.dataset.bidPage,w);draw();};
    const waits=BRANCH_ORDER.filter(b=>!(meta[b]&&meta[b].ok)&&(NB.br==='all'||NB.br===b));
    m_$('#mb-wait').textContent=waits.length?waits.map(b=>BR[b].name).join(' · ')+': 지회 홈페이지 입찰정보 반영 후 자동으로 합쳐집니다.':'';};
  const seg=(id,key)=>m_$(id).addEventListener('click',e=>{const b=e.target.closest('button');if(!b)return;NB[key]=b.dataset.v;NB.page=0;m_$$(id+' button').forEach(x=>x.setAttribute('aria-pressed',String(x===b)));draw();});
  seg('#mb-br','br');seg('#mb-kind','kind');seg('#mb-src','src');m_$('#mb-q').addEventListener('input',e=>{NB.q=e.target.value;NB.page=0;draw();});draw();
  window.__KPRC_BIDS=null;bidRefreshFromBranches(draw);
}
