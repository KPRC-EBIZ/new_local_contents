const MATERIAL_NEWS={
 rebar:[
  {date:'2026.11.16',source:'한국철근거래소',title:'철근 하반기 최저가…유통가격 추가 하락',summary:'11월 셋째 주 철근 유통가격 약세와 제강사 가격정책을 다룬 시황입니다.',url:'https://www.bestbar.co.kr/newsList.do'},
  {date:'2026.11.10',source:'하나증권',title:'철근 유통가격 80만원선 하회',summary:'수요 부진과 재고 부담 속에서 국내 철근 유통가격이 약세를 보인 배경을 정리한 주간자료입니다.',url:'https://consensus.hankyung.com/analysis/downpdf?report_idx=653964'},
  {date:'2026.11.02',source:'대한경제',title:'11월 철근 기준가격 2개월 연속 하락',summary:'11월 철근 기준가격 조정과 철스크랩 가격 변화의 연관성을 다룬 기사입니다.',url:'https://www.dnews.co.kr/m_home/view_dnews.jsp?idxno=202610301747198030985'}
 ],
 remicon:[
  {date:'2026.11.13',source:'대한경제',title:'시멘트·레미콘 시장, 내년 완만한 회복 전망',summary:'건설경기 침체 이후 레미콘 출하량과 향후 수요 전망을 다룬 기사입니다.',url:'https://www.dnews.co.kr/m_home/view_dnews.jsp?idxno=202611111346500240595'},
  {date:'2026.11.13',source:'뉴시스',title:'시멘트·레미콘 실질가격 장기 하락 분석',summary:'명목가격과 물가를 반영한 실질가격의 차이를 비교한 업계 발표 내용입니다.',url:'https://www.newsis.com/view/NISX20261113_0003867799'},
  {date:'2026.11.12',source:'아시아타임즈',title:'레미콘 시장의 제품 경쟁력 강화 전망',summary:'출하량 확대보다 품질과 공기 단축 등 제품 차별화가 중요해지는 흐름을 소개합니다.',url:'https://www.asiatime.co.kr/article/20261112500108'}
 ],
 ascon:[
  {date:'2026.09.09',source:'대한경제',title:'아스팔트 공급 감소로 아스콘 생산 차질 우려',summary:'아스팔트 공급과 가격 변동이 아스콘 생산 및 도로 포장공사에 미치는 영향을 다룬 기사입니다.',url:'https://m.cnews.co.kr/uhtml/view.jsp?idxno=202609091405205670286'},
  {date:'2026.08.14',source:'한국거래소 KIND',title:'아스팔트유·골재 가격과 아스콘 원가 변동',summary:'아스콘의 핵심 원재료와 매입단가 변동을 확인할 수 있는 기업 공시자료입니다.',url:'https://kind.krx.co.kr/external/2026/08/14/003716/20260814013057/10001.htm'},
  {date:'2026.04.09',source:'조달청',title:'아스콘 수급 안정화 및 계약금액 조정기준 개선',summary:'원자재 가격 변동을 계약단가에 신속하게 반영하기 위한 공공조달 개선 내용입니다.',url:'https://www.pps.go.kr/kor/bbs/view.do?bbsSn=2604090004&key=00318'}
 ],
 scrap:[
  {date:'2026.11.16',source:'한국철근거래소',title:'제강사 철스크랩 구매가격 추가 인하',summary:'주요 제강사의 등급별 철스크랩 구매가격 인하 움직임을 정리한 시장 소식입니다.',url:'https://www.bestbar.co.kr/newsList.do?pageNo=28'},
  {date:'2026.11.10',source:'철강금속신문',title:'국내 철스크랩 가격 조정과 저점 점검',summary:'제강사 매입가격 조정과 입고 흐름을 중심으로 국내 철스크랩 시장을 살핀 기사 목록입니다.',url:'https://www.snmnews.com/news/articleList.html?page=1&sc_area=A&sc_word=%EC%A0%9C%EA%B0%95%EC%82%AC&view_type=sm'},
  {date:'2026.10.25',source:'한국경제',title:'국내 고철값, 건설 불황 영향으로 약세',summary:'국내 철스크랩 가격과 해외 시장의 엇갈린 흐름, 건설수요 부진의 영향을 다룬 기사입니다.',url:'https://www.hankyung.com/article/2026102535981'}
 ]
};
const autoStyle=document.createElement('style');autoStyle.textContent=`
.api-news-head{display:flex;justify-content:space-between;gap:14px;align-items:flex-start;margin-bottom:18px}.api-state{display:inline-flex;gap:6px;align-items:center;padding:6px 10px;border-radius:999px;background:#e8f5f1;color:#087b70;font-size:12px;font-weight:700}.api-state:before{content:'';width:7px;height:7px;border-radius:50%;background:#11a38e}.api-news-list{display:grid;gap:12px}.api-news-card{display:grid;grid-template-columns:108px 1fr auto;align-items:center;gap:18px;padding:17px 0;border-top:1px solid #e3e9ef}.api-news-card:first-child{border-top:0}.api-news-meta{font-size:12px;color:#6f7e8e}.api-news-card h3{font-size:16px;margin:4px 0 7px}.api-news-card p{margin:0;color:#566a7b;line-height:1.6;font-size:14px}.api-news-card a{white-space:nowrap;padding:8px 12px;border:1px solid #cad7e4;border-radius:8px;color:#164f89;font-size:13px}.auto-flow{display:flex;gap:7px;align-items:center;flex-wrap:wrap;margin-top:20px;padding-top:15px;border-top:1px dashed #d6e0e9}.auto-flow span{padding:6px 9px;border-radius:7px;background:#f1f5f8;color:#42576b;font-size:12px}.auto-flow i{color:#8da0b1;font-style:normal}@media(max-width:700px){.api-news-card{grid-template-columns:1fr}.api-news-card a{justify-self:start}.api-news-head{display:block}.api-state{margin-top:10px}}
`;document.head.appendChild(autoStyle);
function apiNewsSection(it){
 const rows=MATERIAL_NEWS[it.id]||[];
 return `<section id="u-news" class="u-section u-news"><div class="api-news-head"><div><h2>관련 뉴스</h2><p class="u-source">품목 키워드 검색 → 중복·오래된 기사 제외 → 원문 링크 노출</p></div><span class="api-state">API 연동 화면 시안</span></div><div class="api-news-list">${rows.map(n=>`<article class="api-news-card"><div class="api-news-meta"><b>${n.source}</b><br>${n.date}</div><div><h3>${n.title}</h3><p>${n.summary}</p></div><a href="${n.url}" target="_blank" rel="noopener noreferrer">원문 보기 ↗</a></article>`).join('')}</div><div class="auto-flow"><span>뉴스 API 수집</span><i>→</i><span>품목 분류·중복 제거</span><i>→</i><span>시황 요약</span><i>→</i><span>AI 가격분석</span><i>→</i><span>담당자 승인</span><i>→</i><span>홈페이지 게시</span></div><p class="u-source" style="margin-top:14px">현재는 검색 API 키 발급 전의 검증된 링크 샘플입니다. 운영 시 제목·출처·게시일·원문 링크만 수집하고 기사 전문과 이미지는 저장하지 않는 방식으로 구현합니다.</p></section>`;
}
const renderTestBeforeApi=renderTest;
renderTest=function(){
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
