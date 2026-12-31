/* 주요자재 공통 시황 시연.
   시연용 가격은 원본 그대로 두고 외부 API 는 호출하지 않는다.
   PC·모바일 상세와 홈 가격 카드에 시황·뉴스 문구를 끼워 넣는다. */
(() => {
  "use strict";
  const materials = {"rebar":{"name":"이형철근","data":{"verifiedOn":"2026-12-08","market":{"title":"국내 철근 시장 동향","items":[{"label":"가격","status":"전주 보합","tone":"flat","value":"79만 원/톤","detail":"국내 철근 유통가 지표 · 한 달 전보다 3.7% 낮음","basis":"2026.12.04 기준","newsIndex":1,"sourcePage":6},{"label":"판매·재고","status":"재고 증가","tone":"rise","value":"34만 톤대","detail":"주요 제강사 재고 전월 대비 5.2% 증가 · 판매는 늘었지만 목표 미달","basis":"2026년 11월 실적","newsIndex":1,"sourcePage":4},{"label":"공급","status":"예정","tone":"planned","value":"대한제강 생산물량 이관","detail":"12월 31일 신평공장 압연라인 가동 중단 예정 · 녹산·평택 등으로 생산 이관","basis":"2026.11.17 공시","newsIndex":2}]},"analysis":{"title":"보합 이후에는 재고가 줄어드는지가 관건","paragraphs":["유통가격이 보합이고 판매는 소폭 늘었지만, 아직 재고 소진으로 이어지지는 않았습니다.","대한제강은 생산물량을 다른 공장으로 옮길 계획이어서, 가동 중단 공시만으로 국내 공급이 줄었다고 보기는 이릅니다."],"watch":"다음 월간 집계에서 출하가 유지되면서 재고가 줄어드는지 확인할 필요가 있습니다."},"news":[{"key":"가격 동향","storyId":"rebar-domestic-mill-gate-2026-12-03","title":"12월 초 국산 철근 출고 거래가, 제강사 고시가 밑돌아","summary":"SD400 D10 공장 출고 거래가는 톤당 75만 5천~75만 7천 원으로 전주와 비슷했습니다.","source":"철강정보원","date":"2026-12-07","observed":"2026-12-03","url":"https://steelinfosys.com/index.php/news/1800"},{"key":"판매·재고","storyId":"rebar-mills-nov-sales-inventory-2026","title":"11월 철근 판매는 목표 미달, 제강사 재고는 전월보다 증가","summary":"하나증권 12월 7일 보고서에 따르면 주요 제강사의 11월 판매량은 전월보다 소폭 늘었지만 목표에 못 미쳤고, 보유 재고는 34만 톤대로 전월 대비 5.2% 늘었습니다.","source":"하나증권 리서치","date":"2026-12-07","url":"https://file.hanaw.com/download/research/FileServer/WEB/industry/industry/2026/12/06/steel_weekly_261207.pdf#page=4","observation":"12.04 국내 철근 유통가격 지표 79만원/t, 전주 보합, 한 달 전 대비 −3.7%(보고서 6쪽). 11월 주요 제강사 판매량은 전월보다 소폭 증가했으나 목표 미달. 재고 34만 톤대, 전월 대비 +5.2%(4쪽에 정리된 조사)."},{"key":"공급 계획","storyId":"daehan-sinpyeong-line-transfer-2026","title":"대한제강, 신평공장 압연라인 가동 중단과 물량 이관 계획","summary":"대한제강은 12월 31일 신평공장 압연라인의 가동을 중단하고, 해당 생산물량을 녹산·평택 등 다른 공장으로 이관할 계획이라고 공시했습니다.","source":"대한제강 공시","date":"2026-11-17","url":"https://stock.mk.co.kr/news/disclosure/template/1195255"},{"key":"수요 전망","storyId":"rebar-demand-2026-q1-q3","title":"철근 수요 1~3분기 5.1% 감소, 연간 640만 톤 추산","summary":"1~3분기 국내 철근 수요는 전년 동기보다 5.1% 감소했습니다. 연간 640만 톤은 확정치가 아닌 추산입니다.","source":"철강금속신문","date":"2026-11-11","url":"https://www.snmnews.com/news/articleView.html?idxno=577227","reference":"https://kosia.co.kr/scrap-news/?bmode=view&idx=175564141","paid":true}]}},"remicon":{"name":"레미콘","data":{"verifiedOn":"2026-12-08","market":{"title":"레미콘 시장 동향","items":[{"label":"협정단가","status":"인상 보도","tone":"rise","value":"대구권 102,500원/㎥","detail":"구미권은 102,800원/㎥. 두 권역 모두 4.2% 인상으로 보도됐습니다. 위 차트와는 다른 기준의 협정단가입니다.","basis":"2026.11.29 보도","newsIndex":0},{"label":"주택 착공","status":"전년 대비 증가","tone":"rise","value":"전국 24,920호","detail":"수도권 13,964호(+37.8%), 비수도권 10,956호(+59.3%). 착공은 향후 수요의 참고 지표이며 레미콘 출하량은 아닙니다.","basis":"2026년 10월, 전년 동월 비교","newsIndex":1},{"label":"원가·운반","status":"기업 공시","tone":"planned","value":"혼화제·운송비 부담","detail":"GS건설은 수도권 레미콘 공시 단가로 95,400원/㎥를 제시했습니다(2025년 91,400원/㎥). 혼화제 등 원재료와 운송비 상승을 사유로 설명했습니다.","basis":"2026년 3분기 보고서, 개별 기업 사례","newsIndex":2}]},"analysis":{"title":"착공 증가와 지역 납품단가는 따로 봐야","paragraphs":["착공 증가는 향후 수요를 살필 단서이지만, 착공에서 타설까지 시차가 있어 당장 대구·구미 출하가 늘었다는 뜻은 아닙니다.","수도권 건설사 공시는 원가 부담을 보여주는 별도 사례입니다. 대구·구미 협정단가에도 같은 요인이 작용했는지는 확인이 필요합니다."],"watch":"협정단가 인상분이 같은 규격·운반조건의 실제 납품가에 반영되는지, 이후 지역 출하량도 함께 늘어나는지 확인할 필요가 있습니다."},"news":[{"key":"언론 보도","storyId":"remicon-daegu-gumi-agreed-prices-2026","title":"대구·구미권 레미콘 협정단가 인상","summary":"대구·구미 모두 협정단가가 4.2% 올랐다고 한국경제가 보도했습니다. 협회 조사가격이나 고시가격은 아닙니다.","source":"한국경제","date":"2026-11-29","url":"https://www.hankyung.com/article/2026112971471"},{"key":"공공 통계","storyId":"molit-housing-starts-2026-10","title":"국토교통부 10월 주택통계 발표","summary":"10월 전국 주택 착공은 24,920호로 집계됐습니다. 주택 착공 호수와 레미콘 실출하량은 서로 다른 지표입니다.","source":"국토교통부","date":"2026-11-30","url":"https://www.molit.go.kr/USR/NEWS/m_71/dtl.jsp?id=95092655"},{"key":"기업 공시","storyId":"gs-remicon-cost-2026-q3","title":"GS건설 3분기 보고서, 레미콘 구매가격 변동 공개","summary":"GS건설이 수도권 대표 규격의 가격과 함께 원재료·운송비 변동에 대한 설명을 공개했습니다. 개별 기업 사례입니다.","source":"GS건설 공시","date":"2026-11-13","url":"https://dart.fss.or.kr/dsaf001/main.do?rcpNo=20261113000557"}]}}};
  const chartNotice = "시연용 가격 · 협회 가격자료 미연동. 지역별 차트와 표는 시안에 입력한 값이며, 아래 공개 시황의 수치와는 별개입니다.";
  const demoList = () => `${esc(REGIONS[U_REG])} 2026.11 기준 화면입니다. 초기 4품목의 가격은 시연용이며, 협회 가격자료와 연동하지 않았습니다.`;
  const dotDate = d => d.replaceAll("-", ".");
  const next = ' target="_blank" rel="noopener noreferrer"';
  const source = (data, item, label) => {
    const ref = data.news[item.newsIndex];
    const url = item.sourcePage ? ref.url.split("#")[0] + "#page=" + item.sourcePage : ref.url;
    return `<a href="${esc(url)}"${next} aria-label="${esc(label || ref.source)} (새 창)">${esc(label || ref.source)}</a>`;
  };
  const demoNotice = data => `시안 자료 확인일 ${dotDate(data.verifiedOn)} · 공개자료 기반 예시이며 자동 갱신은 연결하지 않았습니다.`;
  function currentBranch(){
    return ["BGN","DCC","DGB","GJL"][U_REG] || "";
  }
  function publishedEntry(list, itemId){
    const branch = currentBranch();
    return (Array.isArray(list) ? list : []).find(item => item && item.branch === branch && item.itemId === itemId && item.html) || null;
  }
  function publishedMarketHtml(itemId){
    const feed = window.__KPRC_FEED || {};
    if(!feed.localMarketReceived) return "";
    const entry = publishedEntry(feed.localMarkets, itemId);
    return entry ? entry.html : "";
  }
  function publishedCardHtml(kind, itemId){
    const feed = window.__KPRC_FEED || {};
    if(kind === "ai"){
      if(!feed.localAnalysisReceived) return "";
      const entry = publishedEntry(feed.localAnalyses, itemId);
      return entry ? entry.html : "";
    }
    if(kind === "news"){
      if(!feed.localNewsReceived) return "";
      const entry = publishedEntry(feed.localNews, itemId);
      return entry ? entry.html : "";
    }
    return publishedMarketHtml(itemId);
  }
  function mountPublishedMarket(){
    if(!window.MarketCardFrame) return;
    document.querySelectorAll("[data-market-card]").forEach(host => {
      const itemId = host.getAttribute("data-item") || "";
      const kind = host.getAttribute("data-kind") || "market";
      const html = publishedCardHtml(kind, itemId);
      if(html) window.MarketCardFrame.mount(host, html);
    });
  }
  /* 시황 카드 */
  function marketBody(data, itemId){
    const html = publishedMarketHtml(itemId);
    if(html){
      return `<div class="market-card-host" data-market-card data-kind="market" data-item="${esc(itemId)}"></div>`;
    }
    const rows = data.market.items.map(item => `<li class="rb-market-row">
      <div class="rb-market-label"><span>${esc(item.label)}</span><span class="rb-status" data-tone="${esc(item.tone)}">${esc(item.status)}</span></div>
      <div><strong class="rb-market-value">${esc(item.value)}</strong><p class="rb-market-detail">${esc(item.detail)}</p>
      <p class="u-source rb-market-origin">${esc(item.basis)} <span aria-hidden="true">·</span> ${source(data,item)}</p></div>
    </li>`).join("");
    return `<h3>${esc(data.market.title)}</h3><ul class="rb-market-list">${rows}</ul>`;
  }
  /* AI 분석 문단 */
  function aiBody(data, itemId){
    const feed = window.__KPRC_FEED || {};
    const published = feed.localAnalysisReceived ? publishedEntry(feed.localAnalyses, itemId) : null;
    if(published){
      return `${published.title ? `<h3>${esc(published.title)}</h3>` : ""}<div class="market-card-host" data-market-card data-kind="ai" data-item="${esc(itemId)}"></div>`;
    }
    const paragraphs = data.analysis.paragraphs.map(p => `<p>${esc(p)}</p>`).join("");
    return `<h3>${esc(data.analysis.title)}</h3><div class="rb-ai-copy">${paragraphs}</div>
      <div class="rb-watch"><strong>다음에 볼 지표</strong><p>${esc(data.analysis.watch)}</p></div>`;
  }
  const articleKey = item => item.storyId || item.url.split("#")[0];
  function supplementalNews(data){
    // 편집 단계에서 같은 사건에는 동일 storyId를 부여한다. 원문은 시황에서 계속 열 수 있다.
    const seen = new Set(data.market.items.map(item => articleKey(data.news[item.newsIndex])));
    return [...data.news].sort((a,b) => b.date.localeCompare(a.date)).filter(item => {
      const key = articleKey(item);
      if(seen.has(key)) return false;
      seen.add(key);
      return true;
    }).slice(0,2);
  }
  /* 관련 뉴스 목록 */
  function newsRows(items,mobile){
    return items.map(item => {
      const tag = `<span class="p-tag">${esc(item.key)}</span>`;
      const date = `<time datetime="${esc(item.date)}">${dotDate(item.date)}</time>`;
      const more = `<a href="${esc(item.url)}"${next} aria-label="${esc(item.title)} 원문 보기 (새 창${item.paid ? ", 전문 유료" : ""})">원문 보기${item.paid ? " (전문 유료)" : ""}</a>`;
      return mobile
        ? `<article class="m-news">${tag}<p class="m-meta m-num">${date} · ${esc(item.source)}</p><h3>${esc(item.title)}</h3><p>${esc(item.summary)}</p>${more}</article>`
        : `<article class="api-news-card"><div class="api-news-meta"><b>${esc(item.source)}</b><br>${date}</div><div>${tag}<h3>${esc(item.title)}</h3><p>${esc(item.summary)}</p></div>${more}</article>`;
    }).join("");
  }
  function renderDesktopNews(f,data){
    const items = supplementalNews(data);
    const news = f.getElementById("u-news");
    const feed = window.__KPRC_FEED || {};
    const itemId = CATALOG[PC.row] && CATALOG[PC.row][5];
    const published = feed.localNewsReceived ? publishedEntry(feed.localNews, itemId) : null;
    if(published){
      if(news) news.innerHTML = `<div class="api-news-head"><div><h2>관련 뉴스</h2></div></div><div class="api-news-list"><article class="api-news-card"><div>${published.title ? `<h3>${esc(published.title)}</h3>` : ""}<div class="market-card-host" data-market-card data-kind="news" data-item="${esc(itemId)}"></div></div></article></div>`;
      return;
    }
    if(!items.length){
      news?.remove();
      f.querySelector('.u-jumps [data-jump="u-news"]')?.remove();
      return;
    }
    if(news) news.innerHTML = `<div class="api-news-head"><div><h2>관련 뉴스</h2><p class="u-source">시황에서 다루지 않은 소식입니다.</p></div></div><div class="api-news-list">${newsRows(items,false)}</div>`;
  }
  function renderMobileNewsTab(detail,data){
    const feed = window.__KPRC_FEED || {};
    const itemId = CATALOG[PC.row] && CATALOG[PC.row][5];
    if(feed.localNewsReceived && publishedEntry(feed.localNews, itemId)) return;
    if(supplementalNews(data).length) return;
    const tab = detail.querySelector('[data-tab="news"]');
    const heading = tab?.parentElement?.previousElementSibling?.querySelector("h2");
    if(heading) heading.textContent = "시황 · AI 분석";
    tab?.remove();
  }
  /* PC 상세 화면에 시황·뉴스를 끼움 */
  const baseU = uRender;
  uRender = function(){
    const view = baseU();
    const row = CATALOG[PC.row], id = row[5], entry = materials[id];
    const tpl = document.createElement("template");
    tpl.innerHTML = view;
    const f = tpl.content;
    const listNote = f.querySelector(".u-pick .u-note");
    if(listNote) listNote.textContent = demoList();
    if(!id) return tpl.innerHTML;
    const filters = f.querySelector(".u-filters");
    const note = filters?.nextElementSibling;
    if(note){
      note.innerHTML = `<b>${esc(row[1])} · ${esc(row[2])}</b> · 원/${esc(row[3]==="m3"?"㎥":row[3])} · 시연 기준월 ${esc(SAMPLE_MONTHS.at(-1))}<br><strong class="rb-demo">시안 안내</strong> ${esc(chartNotice)}`;
      note.classList.add("rb-chart-source");
    }
    const table = [...f.querySelectorAll(".u-section")].find(s => s.querySelector("h2")?.textContent === "월별 가격표");
    if(table) table.querySelector("h2").textContent = "월별 가격표 · 시연용";
    const exportFoot = f.getElementById("export-prices")?.nextElementSibling;
    if(exportFoot) exportFoot.textContent = "시안에서는 저장된 자료로 보여주며, 협회 DB·뉴스 API·AI 자동 갱신은 연결하지 않았습니다.";
    const exportButton = f.getElementById("export-prices");
    if(exportButton) exportButton.textContent = "시연용 가격 CSV 내려받기";
    if(!entry) return tpl.innerHTML;
    const {name,data} = entry;
    const title = f.getElementById("u-detail");
    title.innerHTML = `${esc(name)} <small>물가추이 분석</small>`;
    const quick = f.querySelector(`.u-q[data-row="${PC.row}"] b`);
    if(quick) quick.textContent = name;
    const chart = f.getElementById("u-price");
    chart.querySelector("h2").textContent = `${name} 가격추이 · ${TC.period}개월`;
    const market = f.getElementById("u-market");
    market.innerHTML = `<h2>시황 / AI분석</h2><div class="u-two rb-market">
      <article><span class="p-tag">시황</span>${marketBody(data, id)}</article>
      <article><span class="p-tag">AI 분석 예시</span>${aiBody(data, id)}</article>
      </div><p class="u-source rb-note">${esc(demoNotice(data))}</p>`;
    renderDesktopNews(f,data);
    return tpl.innerHTML;
  };
  renderPrices = renderTest = uRender;

  /* 모바일 가격 화면 */
  const originalMobile = m_renderPricesU;
  m_renderPricesU = function(){
    const view = originalMobile();
    const id = CATALOG[PC.row][5], entry = materials[id];
    const tpl = document.createElement("template");
    tpl.innerHTML = view;
    const f = tpl.content, detail = f.getElementById("m-udetail");
    const listNote = f.querySelector(".m-ulist + .m-note");
    if(listNote) listNote.textContent = demoList();
    if(!id) return tpl.innerHTML;
    detail.querySelector(".m-sec-head").insertAdjacentHTML("afterend", `<p class="m-note rb-mobile-note"><strong class="rb-demo">시안 안내</strong> ${esc(chartNotice)}</p>`);
    if(!entry) return tpl.innerHTML;
    detail.querySelector("h2").textContent = `${entry.name} 물가추이`;
    const quick = f.querySelector(`.m-chips [data-urow="${PC.row}"]`);
    if(quick) quick.textContent = entry.name;
    renderMobileNewsTab(detail,entry.data);
    detail.querySelector("#m-apanel").insertAdjacentHTML("afterend", `<p class="m-note rb-mobile-note">${esc(demoNotice(entry.data))}</p>`);
    return tpl.innerHTML;
  };
  const originalMobileBind = m_bindAnalysis;
  m_bindAnalysis = function(id) {
    const entry = materials[id];
    if(!entry || !document.getElementById("m-udetail")) return originalMobileBind(id);
    const data = entry.data, items = supplementalNews(data);
    const feed = window.__KPRC_FEED || {};
    const publishedNews = feed.localNewsReceived ? publishedEntry(feed.localNews, id) : null;
    const panel = document.getElementById("m-apanel");
    const tabs = [...document.getElementById("m-udetail").querySelectorAll("[data-tab]")];
    function draw(){
      if(!tabs.some(b => b.dataset.tab === m_aTab) || (m_aTab === "news" && !items.length && !publishedNews)) m_aTab = "market";
      tabs.forEach(b => b.setAttribute("aria-selected", String(b.dataset.tab === m_aTab)));
      panel.innerHTML = m_aTab === "news" ? (publishedNews ? `<article class="m-news">${publishedNews.title ? `<h3>${esc(publishedNews.title)}</h3>` : ""}<div class="market-card-host" data-market-card data-kind="news" data-item="${esc(id)}"></div></article>` : newsRows(items,true)) :
        `<div class="m-panel rb-market-mobile"><span class="m-tag">${m_aTab === "ai" ? "AI 분석 예시" : "시황"}</span>${m_aTab === "ai" ? aiBody(data, id) : marketBody(data, id)}</div>`;
    }
    tabs.forEach(b => b.onclick = () => {m_aTab = b.dataset.tab;draw();mountPublishedMarket();});
    draw();
    mountPublishedMarket();
  };
  /* 홈 가격 카드 문구 */
  const previousPriceBlock = priceBlock;
  priceBlock = function(id) {
    const view = previousPriceBlock(id).replace("내부 제공 가격자료 · 동일 대표규격 기준", "시연용 가격 · 협회 가격자료 미연동");
    const entry = materials[id];
    if(!entry) return view;
    return view.replace(new RegExp('(<a href="#test-'+id+'" data-main-analysis>)[^<]+'), (_,start)=>start+`${esc(entry.name)} 물가추이 보기`);
  };
  const previousMobileHome = m_drawHomePrice;
  m_drawHomePrice = function(){
    previousMobileHome();
    for(const [id,entry] of Object.entries(materials)){
      const link = document.querySelector(`#m-homeprice a[data-goitem="${id}"]`);
      if(link){link.href="#test-"+id;link.removeAttribute("data-goitem");link.textContent=entry.name+" 물가추이 보기";}
    }
  };
  // 메인 시연 품목 링크는 해당 상세로 바로 이동.
  function enterDetail(mobile){
    const route=(window.kprcCurrentRoute?kprcCurrentRoute():String(location.hash||'').replace(/^#/,''));
    if(!route.startsWith('test-') || !Object.prototype.hasOwnProperty.call(materials,route.slice(5)) || m_isMobile() !== mobile) return;
    requestAnimationFrame(() => {
      const now=(window.kprcCurrentRoute?kprcCurrentRoute():String(location.hash||'').replace(/^#/,''));
      if(now !== route || m_isMobile() !== mobile) return;
      const target = document.getElementById(mobile ? "m-udetail" : "u-detail");
      if(target) window.scrollTo(0, Math.max(0, target.getBoundingClientRect().top+scrollY-(mobile?74:118)));
    });
  }
  /* 주소가 바뀌면 상세 화면을 맞춘다 */
  const previousRoute=route;
  route=function(){previousRoute();enterDetail(false);mountPublishedMarket();};
  const previousMobileRoute=m_route;
  m_route=function(){previousMobileRoute();enterDetail(true);mountPublishedMarket();};
  document.addEventListener("click", event => {
    if(event.target.closest("[data-ureg]")) requestAnimationFrame(() => mountPublishedMarket());
  });
  mountPublishedMarket();
})();
