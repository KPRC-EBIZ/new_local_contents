function bidRow(x,past){
const row=el('article','gb-row');
const area=formatBidArea(x);
const tag=el('span','gb-tag',(area||'지역 미표기')+' · '+(x.type||'기타'));
const main=el('div','gb-main');
const url=x.demo?'https://www.g2b.go.kr/':bidSafeLink(x.url);
const title=el(url?'a':'strong','',x.title||'공고명 미표기');
if(url){
title.href=url;
title.target='_blank';
title.rel='noopener noreferrer';
if(x.demo)title.title='시연용 공고 · 나라장터 공식 사이트 열기'}const sub=el('div','gb-sub');
sub.append(el('span','',x.agency||'발주기관 미표기'));
if(x.no||x.noticeNumber)sub.append(el('span','','공고번호 '+(x.no||x.noticeNumber)));
if(x.demo)sub.append(el('span','gb-sample-label','샘플 · 실제 공고 아님'));
main.append(title,sub);
const dates=el('div','gb-dates');
if(x.publishedAt||x.postedAt)dates.append(el('span','','공고 '+(x.publishedAt||x.postedAt)));
dates.append(el('b','','마감 '+(x.deadline||x.bidCloseAt||'원문 확인')),el('span','gb-state'+(past?' past':''),bidState(x)));
row.append(tag,main,dates);
if(url){
const go=el('a','gb-link',x.demo?'나라장터 ↗':'원문 보기 ↗');
go.href=url;
go.target='_blank';
go.rel='noopener noreferrer';
row.append(go)}else row.append(el('span','gb-state past',x.demo?'시연용':'링크 미제공'));
return row}
 function bidEmptyText(title,body,icon){
document.getElementById('bid-empty-title').textContent=title;
document.getElementById('bid-empty-text').textContent=body;
bidEmpty.querySelector('.gb-empty-icon').textContent=icon}
 function renderBids(){
const q=bidQuery.value.trim().toLocaleLowerCase('ko'),type=bidType.value,district=bidDistrict.value;
const matches=bidItems.filter(x=>(bidRegion==='all'||x.region===bidRegion)&&(type==='all'||x.type===type||(type==='기타'&&!['물품','공사','용역'].includes(x.type)))&&(district==='all'||(x.district||x.cityCounty)===district)&&[x.title,x.agency,x.no,x.noticeNumber].join(' ').toLocaleLowerCase('ko').includes(q));
const open=matches.filter(x=>['마감 전','접수 예정'].includes(bidState(x))).sort((a,b)=>bidDate(a.deadline||a.bidCloseAt)-bidDate(b.deadline||b.bidCloseAt));
const past=matches.filter(x=>!open.includes(x));
bidRows.replaceChildren(...open.slice(0,bidLimit).map(x=>bidRow(x,false)));
document.getElementById('bid-recent-rows').replaceChildren(...past.slice(0,bidRecentLimit).map(x=>bidRow(x,true)));
document.ge