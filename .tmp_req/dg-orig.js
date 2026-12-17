const body=document.getElementById('bid-rows');
body.replaceChildren();
filtered.forEach(x=>{
const tr=document.createElement('tr');
const st=cell(tr,x.agencyRegion+' / '+x.kind),sb=document.createElement('small');
sb.className='bid-srcchip s-'+(x.source||'g2b');
sb.textContent={
g2b:'나라장터',daegu:'대구시 게시판',gb:'경북도 게시판'}[x.source||'g2b'];
st.append(sb);
const title=cell(tr,''),ta=document.createElement('a');
ta.className='bid-title-link';
ta.href=x.url;
ta.target='_blank';
ta.rel='noopener noreferrer';
ta.textContent=x.title;
title.append(ta);
const small=document.createElement('small');
small.textContent=x.agency+(x.no?' · '+x.no:'')+(x.price?' · '+x.price:'');
title.append(small);
cell(tr,x.eligibleRegions.join(' · '));
const dc=cell(tr,x.deadline?x.deadline.replace(/-/g,'.'):'공고문 참조');
if(x.status){
const sc=document.createElement('small');
sc.className='bid-state';
sc.textContent=x.status;
dc.append(sc);
}const c=cell(tr,'');
if(/^https:\/\//.test(x.url)){
const a=document.createElement('a');
a.className='bid-doc-btn'+(x.urlType==='게시판'?' board':'');
a.href=x.url;
a.target='_blank';
a.rel='noopener noreferrer';
a.textContent=(x.urlType==='게시판'?'게시판':'공고 보기')+' ↗';
a.title=x.urlType==='게시판'?'시·도 고시공고 게시판에서 확인':'나라장터 공고 상세 페이지로 이동';
c.append(a);
}else{
c.textContent='—';
}body.append(tr);
});
if(!filtered.length){
const tr=document.createElement('tr'),td=cell(tr,live?'조건에 맞는 공고가 없습니다.':'조건에 맞는 예시가 없습니다.');
td.colSpan=5;
body.append(tr);
}}
 document.getElementById('bid-form').onsubmit=e=>{
e.preventDefault();
render();
};
['bid-basis','bid-region','bid-kind'].forEach(id=>document.getElementById(id).onchange=render);
document.getElementById('bid-query').oninput=render;
render();

 if(BID_API_ENDPOINT){
status.textContent='입찰정보를 불러오는 중입니다…';
fetch(BID_API_ENDPOINT,{
signal:AbortSignal.timeout(12000)}).then(r=>{
if(!r.ok)throw Error();
return r.json();
}).then(data=>{
if(!Array.isArray(data.items)||!data.updatedAt)throw Error();
rows=data.items.filter(x=>typeof x.title==='string'&&typeof x.agency==='string'&&Array.isArray(x.eligibleRegions)&&typeof x.deadline==='string'&&!isNaN(Date.parse(x.deadline))&&Date.parse(x.deadline)>Date.now());
live=true;
status.textContent='나라장터 수집자료 · 최종 수집 '+new Date(data.updatedAt).toLocaleString('ko-KR',{
timeZone:'Asia/Seoul'});
render();
}).catch(()=>{
rows=[];
live=true;
render();
status.textContent='입찰정보 연결에 실패했습니다. 실제 공고를 불러오지 못했습니다. 잠시 후 다시 확인해 주세요.';
});
}
})();

</script>
<script>
(function(){

  function esc(s){
return String(s).replace(/[&<>"]/g,function(c){
return {
"&":"&amp;
","<":"&lt;
",">":"&gt;
",'"':"&quot;
"}[c];
});
}

  /* 차트: 가로 막대 — 항목이 많은 분포는 도넛보다 정렬된 막대가 한눈에 들어옴.
     상위 5개 + 기타로 묶고, 원본 전체 항목은 "세부 항목 보기"에서 확인 가능 */
  function barChart(id,data,ramp){

    var el=document.getElementById(id);
 if(!el) return;

    var full=data.slice().sort(function(a,b){
return b[1]-a[1];
});

    va