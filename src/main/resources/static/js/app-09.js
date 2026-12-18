/* 홈 주요자재. 기존 분류·품목 목록을 지금 디자인 안의 표로 유지한다. */
(function(){
  let homeCatalogCategory='공통자재';
  const catalogCategories=[...new Set(CATALOG.map(row=>row[0]))];
  const catalogStyle=document.createElement('style');
  catalogStyle.textContent=`
  .legacy-catalog{margin-top:20px;border:1px solid #dce5ed;border-radius:16px;background:#fff;overflow:hidden}
  .legacy-catalog-head{display:flex;justify-content:space-between;align-items:flex-start;gap:20px;padding:22px 24px 14px}
  .legacy-catalog-head h3{margin:0;color:#102d50;font-size:22px}
  .legacy-catalog-head p{margin:7px 0 0;color:#718298;font-size:13px}
  .legacy-count{flex:none;padding:7px 11px;border-radius:999px;background:#e9f5f2;color:#087c72;font-size:12px;font-weight:800}
  .legacy-tabs{display:grid;grid-template-columns:repeat(6,1fr);padding:0 24px 16px;gap:7px}
  .legacy-tabs button{border:1px solid #dbe4ec;background:#f7f9fb;color:#43576d;border-radius:9px;padding:11px 8px;font:inherit;font-size:14px;cursor:pointer}
  .legacy-tabs button[aria-pressed=true]{background:#102d50;border-color:#102d50;color:#fff;font-weight:800}
  .legacy-table-wrap{overflow:auto;max-height:420px;border-top:1px solid #e4eaf0}
  .legacy-table{width:100%;min-width:860px;border-collapse:collapse;font-size:13px}
  .legacy-table th,.legacy-table td{padding:13px 16px;border-bottom:1px solid #e8edf2;text-align:left;vertical-align:middle}
  .legacy-table th{position:sticky;top:0;z-index:1;background:#f5f7fa;color:#607187;font-weight:700}
  .legacy-table td:first-child{font-weight:700;color:#183d65}
  .legacy-table td:nth-child(3),.legacy-table td:nth-child(4){white-space:nowrap}
  .legacy-analysis{display:inline-flex;align-items:center;white-space:nowrap;padding:6px 9px;border-radius:999px;background:#e8f2ff;color:#1d59b6;font-size:11px;font-weight:800;text-decoration:none}
  .legacy-wait{color:#8a97a6;font-size:11px;white-space:nowrap}
  .legacy-catalog-foot{display:flex;justify-content:space-between;align-items:center;gap:15px;padding:16px 24px;background:#f8fafc;color:#6c7d90;font-size:12px}
  .legacy-catalog-foot a{flex:none;color:#174f9e;font-weight:800;text-decoration:none}
  @media(max-width:820px){.legacy-tabs{grid-template-columns:repeat(3,1fr)}.legacy-catalog-head,.legacy-catalog-foot{align-items:flex-start;flex-direction:column}.legacy-table-wrap{max-height:360px}}
  @media(max-width:480px){.legacy-tabs{grid-template-columns:repeat(2,1fr);padding-left:15px;padding-right:15px}.legacy-catalog-head,.legacy-catalog-foot{padding-left:17px;padding-right:17px}}
  `;
  document.head.appendChild(catalogStyle);

  /* 분류 탭과 품목 표 */
  function legacyCatalogPanel(){
    const rows=CATALOG.filter(row=>row[0]===homeCatalogCategory);
    return `<section class="legacy-catalog" aria-label="기존 주요자재 품목">
      <div class="legacy-catalog-head">
        <div><h3>기존 주요자재 품목</h3><p>기존 수록 품목과 대표규격은 유지하고, 4개 품목부터 추이·시황·AI분석을 시범 적용합니다.</p></div>
        <span class="legacy-count">6개 분류 · ${CATALOG.length}개 품목</span>
      </div>
      <div class="legacy-tabs" role="tablist" aria-label="주요자재 분류">
        ${catalogCategories.map(cat=>`<button type="button" data-home-catalog-cat="${cat}" aria-pressed="${cat===homeCatalogCategory}">${cat}</button>`).join('')}
      </div>
      <div class="legacy-table-wrap">
        <table class="legacy-table">
          <thead><tr><th>품목</th><th>대표규격</th><th>단위</th><th>기존 가격(부산)</th><th>추이·분석</th></tr></thead>
          <tbody>${rows.map(row=>`<tr>
            <td>${esc(row[1])}</td><td>${esc(row[2])}</td><td>${row[3]}</td>
            <td class="p-data">${row[4]==null?'—':pf(row[4])+'원'}</td>
            <td>${row[5]?`<a class="legacy-analysis" href="#test-${row[5]}">시범 분석 보기 →</a>`:'<span class="legacy-wait">가격정보 유지</span>'}</td>
          </tr>`).join('')}</tbody>
        </table>
      </div>
      <div class="legacy-catalog-foot">
        <span>현재 가격은 첨부된 기존 부산 화면 기준입니다. 운영 시 4개 지회의 내부 가격자료와 연동합니다.</span>
        <a href="#prices">전체 품목·지역별 가격 보기 →</a>
      </div>
    </section>`;
  }

  const catalogBasePriceBlock=priceBlock;
  priceBlock=function(id){
    const html=catalogBasePriceBlock(id);
    const end=html.lastIndexOf('</section>');
    return html; /* 메인에서는 기존 주요자재 품목 표 제외 (주요자재가격 탭에서 제공) */
  };

  const catalogBaseBindPrice=bindPrice;
  bindPrice=function(){
    catalogBaseBindPrice();
    const root=document.querySelector('#prices');
    if(!root)return;
    const priorClick=root.onclick;
    root.onclick=function(event){
      const tab=event.target.closest('[data-home-catalog-cat]');
      if(tab){
        homeCatalogCategory=tab.dataset.homeCatalogCat;
        const current=root.querySelector('.legacy-catalog');
        if(current){
          const holder=document.createElement('div');
          holder.innerHTML=legacyCatalogPanel();
          current.replaceWith(holder.firstElementChild);
        }
        return;
      }
      if(priorClick)priorClick.call(this,event);
    };
  };
  route();
})();
