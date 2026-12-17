const body=document.getElementById('bid-rows');

    body.replaceChildren();

    filtered.forEach(function(x){

      const tr=document.createElement('tr');

      const st=cell(tr,(x.agencyRegion||'')+' / '+(x.kind||''));

      const sb=document.createElement('small');

      sb.className='bid-srcchip s-'+(x.source||'g2b');

      sb.textContent={
g2b:'나라장터',daegu:'대구시 게시판',gb:'경북도 게시판'}[x.source||'g2b']||'나라장터';

      st.append(sb);

      const title=cell(tr,'');

      const ta=document.createElement('a');

      ta.className='bid-title-link';

      ta.href=x.url||'#';

      ta.target='_blank';

      ta.rel='noopener noreferrer';

      ta.textContent=x.title;

      title.append(ta);

      const small=document.createElement('small');

      small.textContent=x.agency+(x.no?' · '+x.no:'')+(x.price?' · '+x.price:'');

      title.append(small);

      cell(tr,(x.eligibleRegions||[]).join(' · '));

      const dc=cell(tr,x.deadline?String(x.deadline).replace(/-/g,'.'):'공고문 참조');

      if(x.status){
const sc=document.createElement('small');
sc.className='bid-state';
sc.textContent=x.status;
dc.append(sc);
}
      const c=cell(tr,'');

      if(/^https:\/\//.test(x.url||'')){

        const a=document.createElement('a');

        a.className='bid-doc-btn'+(x.urlType==='게시판'?' board':'');

        a.href=x.url;
a.target='_blank';
a.rel='noopener noreferrer';

        a.textContent=(x.urlType==='게시판'?'게시판':'공고 보기')+' ↗';

        a.title=x.urlType==='게시판'?'시·도 고시공고 게시판에서 확인':'나라장터 공고 상세 페이지로 이동';

        c.append(a);

      } else {
 c.textContent='—';
 }
      body.append(tr);

    });

    if(!filtered.length){

      const tr=document.createElement('tr'), td=cell(tr, live?'조건에 맞는 공고가 없습니다.':'입찰정보를 불러오는 중입니다…');

      td.colSpan=5;
 body.append(tr);

    }
  }
  window.__kprcDaeguSetBids=function(items,updatedAt){

    rows=normList(items);

    live=true;

    status.innerHTML='나라장터 입찰공고 API 수집 구조 · 공고명이나 「공고 보기」를 누르면 나라장터 공고 상세 페이지로 이동합니다.<br>최종 수집 '+new Date(updatedAt||Date.now()).toLocaleString('ko-KR',{
timeZone:'Asia/Seoul'});

    const setup=document.querySelector('.bid-setup summary');

    if(setup) setup.textContent='자동 수집 연결됨 · 나라장터 스냅샷';

    render();

  };

  form.onsubmit=function(e){
e.preventDefault();
render();
};

  ['bid-basis','bid-region','bid-kind'].forEach(function(id){
 const el=document.getElementById(id);
 if(el) el.onchange=render;
 });

  const qEl=document.getElementById('bid-query');
 if(qEl) qEl.oninput=render;


  function loadFromInjected(){

    try{

      if(window.__KPRC_LIVE_BIDS__ && Array.isArray(window.__KPRC_LIVE_BIDS__.items) && window.__KPRC_LIVE_BIDS__.items.length){

        window.__kprcDaeguSetBids(window.__KPRC_LIVE_BIDS__.items, window.__KPRC_LIVE_BIDS__.updatedAt||window.__KPRC_LIVE_BIDS__.updated);

        return true;

      }
      const el=document.get