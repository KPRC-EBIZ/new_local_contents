/* 주요자재 추이 화면의 관련 뉴스·시황 문구를 시안 카드로 바꾼다.
   실시간 뉴스 API 는 호출하지 않는다. */

const MATERIAL_NEWS = window.__KPRC_FEED.materialNews;
const autoStyle=document.createElement('style');autoStyle.textContent=`
.api-news-head{display:flex;justify-content:space-between;gap:14px;align-items:flex-start;margin-bottom:18px}.api-state{display:inline-flex;gap:6px;align-items:center;padding:6px 10px;border-radius:999px;background:#e8f5f1;color:#087b70;font-size:12px;font-weight:700}.api-state:before{content:'';width:7px;height:7px;border-radius:50%;background:#11a38e}.api-news-list{display:grid;gap:12px}.api-news-card{display:grid;grid-template-columns:108px 1fr auto;align-items:center;gap:18px;padding:17px 0;border-top:1px solid #e3e9ef}.api-news-card:first-child{border-top:0}.api-news-meta{font-size:12px;color:#6f7e8e}.api-news-card h3{font-size:16px;margin:4px 0 7px}.api-news-card p{margin:0;color:#566a7b;line-height:1.6;font-size:14px}.api-news-card a{white-space:nowrap;padding:8px 12px;border:1px solid #cad7e4;border-radius:8px;color:#164f89;font-size:13px}.auto-flow{display:flex;gap:7px;align-items:center;flex-wrap:wrap;margin-top:20px;padding-top:15px;border-top:1px dashed #d6e0e9}.auto-flow span{padding:6px 9px;border-radius:7px;background:#f1f5f8;color:#42576b;font-size:12px}.auto-flow i{color:#8da0b1;font-style:normal}@media(max-width:700px){.api-news-card{grid-template-columns:1fr}.api-news-card a{justify-self:start}.api-news-head{display:block}.api-state{margin-top:10px}}
`;document.head.appendChild(autoStyle);
/* 품목별 뉴스 카드 */
function apiNewsSection(it){
 const rows=MATERIAL_NEWS[it.id]||[];
 const list=rows.length?rows.map(n=>`<article class="api-news-card"><div class="api-news-meta"><b>${n.source}</b><br>${n.date}</div><div><h3>${n.title}</h3><p>${n.summary}</p></div><a href="${n.url}" target="_blank" rel="noopener noreferrer">원문 보기 ↗</a></article>`).join(''):'<article class="api-news-card"><div><h3>API 연동 전</h3></div><a href="#u-news">API 연동 전</a></article>';
 return `<section id="u-news" class="u-section u-news"><div class="api-news-head"><div><h2>관련 뉴스</h2><p class="u-source">품목 키워드 검색 → 중복·오래된 기사 제외 → 원문 링크 노출</p></div><span class="api-state">API 연동 화면 시안</span></div><div class="api-news-list">${list}</div><div class="auto-flow"><span>뉴스 API 수집</span><i>→</i><span>품목 분류·중복 제거</span><i>→</i><span>시황 요약</span><i>→</i><span>AI 가격분석</span><i>→</i><span>담당자 승인</span><i>→</i><span>홈페이지 게시</span></div><p class="u-source" style="margin-top:14px">현재는 검색 API 키 발급 전의 검증된 링크 샘플입니다. 운영 시 제목·출처·게시일·원문 링크만 수집하고 기사 전문과 이미지는 저장하지 않는 방식으로 구현합니다.</p></section>`;
}
const renderTestBeforeApi=renderTest;
/* 기존 추이 화면에 뉴스·시황 문구를 끼워 넣는다 */
renderTest=function(){
 if(!SAMPLE.length)return renderTestBeforeApi();
 const tpl=document.createElement('template');tpl.innerHTML=renderTestBeforeApi();
 const summary=[...tpl.content.querySelectorAll('.u-news b')].find(x=>x.textContent.trim()==='선택 지역 계산 요약');
 if(summary)summary.closest('.u-news')?.remove();
 const it=SAMPLE.find(d=>d.id===TC.item)||SAMPLE[0],news=tpl.content.querySelector('#u-news');
 if(news){const box=document.createElement('div');box.innerHTML=apiNewsSection(it);news.replaceWith(box.firstElementChild)}
 const market=tpl.content.querySelector('#u-market');if(market){
  const heading=market.querySelector('h2');if(heading)heading.textContent='시황 / AI분석';
  const tags=market.querySelectorAll('.p-tag');if(tags[0])tags[0].textContent='시황 자동요약 시안 · 공개자료 기반';if(tags[1])tags[1].textContent='AI 자동분석 시안 · 담당자 검수 전';
  const note=market.querySelectorAll('.u-source');if(note[0])note[0].textContent='운영 시 뉴스·공시·시황자료의 출처와 기준일을 함께 표시합니다.';if(note[1])note[1].textContent='내부 가격자료와 수집된 시장자료를 구분해 분석하며, 자동 생성 후 담당자 승인 시 게시합니다.';
 }
 const marketJump=tpl.content.querySelector('[data-jump="u-market"]');if(marketJump)marketJump.textContent='시황 / AI분석';
 const notice=tpl.content.querySelector('.pnotice');if(notice)notice.innerHTML='<b>자동화 화면 테스트</b> · 가격자료는 내부 제공값 / 관련 뉴스는 검증된 검색 결과 샘플<br>뉴스 API와 AI API는 아직 실시간 연결 전이며, 운영 구조와 노출 형태를 먼저 검토하는 시안입니다.';
 return tpl.innerHTML;
};
route();
