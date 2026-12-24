/* 입찰·뉴스 목록이 같이 쓰는 페이지 이동.
   kprcBidPages, kprcBidPager, kprcBidTurn 을 전역에 둔다. */

(function(){
  /* 현재 페이지의 시작·끝 */
  window.kprcBidPages=function(total,page,size){
    size=size||10;
    var pages=Math.max(1,Math.ceil(total/size)||1);
    page=page<0||page>=pages?0:page|0;
    var g=Math.floor(page/5)*5;
    return {pages:pages,page:page,start:page*size,end:Math.min(page*size+size,total),groupStart:g,groupEnd:Math.min(g+4,pages-1)};
  };
  /* 페이지 버튼 HTML */
  window.kprcBidPager=function(w){
    function b(a,l,d,c){return '<button type="button" class="lp-page" data-kprc-page="'+a+'"'+(d?' disabled':'')+(c?' aria-current="page"':'')+'>'+l+'</button>';}
    var n='',i;
    for(i=w.groupStart;i<=w.groupEnd;i++)n+=b(i,i+1,false,i===w.page);
    var last=Math.max(0,w.pages-1),first=w.page===0,end=w.page>=last;
    return '<nav class="lp-pager" aria-label="페이지">'+b('group-prev','«',first)+b('prev','‹',first)+n+b('next','›',end)+b('group-next','»',end)+'</nav>';
  };
  /* « 첫 페이지, ‹ 5페이지 앞, › 5페이지 뒤, » 마지막 페이지 */
  window.kprcBidTurn=function(a,w){
    var last=Math.max(0,(w.pages!=null?w.pages:w.totalPages)-1);
    if(a==='prev')return Math.max(0,w.page-5);
    if(a==='next')return Math.min(last,w.page+5);
    if(a==='group-prev')return 0;
    if(a==='group-next')return last;
    return Number(a);
  };
  if(!document.getElementById('kprc-bid-page-style')){
    var s=document.createElement('style');
    s.id='kprc-bid-page-style';
    s.textContent='.lp-pager{display:flex;justify-content:center;align-items:center;flex-wrap:wrap;gap:4px;padding:14px 12px}.lp-page{min-width:32px;height:32px;border:0;border-radius:8px;background:transparent;color:#64748b;font-weight:700;cursor:pointer}.lp-page[aria-current=page]{background:#3b6cff;color:#fff}.lp-page:disabled{opacity:.35;cursor:default}';
    document.head.appendChild(s);
  }
})();
