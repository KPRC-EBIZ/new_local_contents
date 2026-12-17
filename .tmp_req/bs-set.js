window.setBusanBids=function(items,updatedAt){
const body=document.getElementById('bidRows');
if(!body)return;
const list=(items||[]).filter(x=>x&&x.title).slice().sort((a,c)=>String(c.posted||c.deadline||'').localeCompare(String(a.posted||a.deadline||'')));
body.innerHTML=list.map(x=>{
const org=orgOf(x);
const d=String(x.posted||x.deadline||'').slice(5).replace('-','.');
const st=x.status||'공고';
const openStat=st==='진행중'||st==='진행전'||st==='마감 전';
return '<tr class="bidrow" data-org="'+org.code+'" data-href="'+esc(x.url||'#')+'" tabindex="0"><td><span class="orgbadge '+org.cls+'">'+esc(org.label)+'</span></td><td class="bname"><a href="'+esc(x.url||'#')+'" target="_blank" rel="noopener noreferrer"><strong>'+esc(x.title)+'</strong></a><br/><small>'+esc(x.agency||'')+' · '+esc(x.kind||x.type||'')+'</small></td><td class="bprice">'+esc(String(x.price||'').replace(/^추정가격\s*/,''))+'</td><td class="bdate">'+esc(d)+'</td><td><span class="bstat'+(openStat?' pre':'')+'">'+esc(st)+'</span></td><td class="bopen"><a href="'+esc(x.url||'#')+'" target="_blank" rel="noopener noreferrer" aria-label="공고문 보기">공고문 ↗</a></td></tr>';
}).join('');
updateTabCounts(list);
const pill=document.querySelector('#bids .pill');
if(pill)pill.textContent=(updatedAt||'')+' 기준 · 나라장터';
const basis=document.getElementById('bidBasis');
if(basis)basis.textContent='나라장터 수집 스냅샷'+(updatedAt?' · '+updatedAt:'')+' · 공고명을 누르면 공고문이 열립니다';
const h2=document.querySelector('#bids .secthead h2');
if(h2)h2.textContent='입찰정보';
const p=document.querySelector('#bids .secthead p');
if(p)p.textContent='나라장터에 올라온 부산시청·울산시청·경남도청 발주 공고를 한 곳에서 확인합니다