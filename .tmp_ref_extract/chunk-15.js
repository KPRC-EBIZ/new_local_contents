
(() => {
  'use strict';
  const cities=['부산','대전','대구','광주','춘천','강릉','청주','천안','전주','울산','창원','제주'];
  const consumerCities=['서울','부산','대전','대구','광주'];
  const catalog={
    '공통자재':['철근','레미콘','H형강/경량H형강','냉연강판','시멘트'],
    '토목자재':[],'건축자재':[],'기계설비':[],'소방설비':[],'전기통신':[],
    '기계공구':[],'용지':[],'석유화학공업제품':[],'기타원자재':[]
  };
  const commonPrice=[925,845,930,915,910,915,855,855,915,930,930,955];
  const rebarRows=[
    ['D10(㎜)×9.53(㎜)×0.56(㎏/m)×6~12(m)',[930,850,935,920,915,920,860,860,920,935,935,960]],
    ['D13(㎜)×12.7(㎜)×0.995(㎏/m)×6~12(m)',commonPrice],
    ['D16(㎜)×15.9(㎜)×1.56(㎏/m)×6~12(m)',commonPrice],
    ['D19(㎜)×19.1(㎜)×2.25(㎏/m)×6~12(m)',commonPrice],
    ['D22(㎜)×22.2(㎜)×3.04(㎏/m)×6~12(m)',commonPrice]
  ];
  const readymixRows=[
    ['18(Mpa), 80(㎜)',[91400,93820,89100,96620,100430,94390,99420,103740,95350,91220,90390,127460]],
    ['18(Mpa), 120(㎜)',[93250,95570,91280,97990,101900,95770,100790,106260,97060,93050,92230,128790]],
    ['18(Mpa), 150(㎜)',[94080,96520,92610,99280,104060,97800,102220,107310,99200,93880,93030,130120]],
    ['18(Mpa), 180(㎜)',[94830,97970,93820,100650,106610,100200,103770,108470,101440,94640,93780,null]]
  ];
  const materials={
    '철근':{product:'고장력철근(SD400)',symbol:'③',unit:'㎏',page:'2',mid:'01',item:'1001',rows:rebarRows},
    '레미콘':{product:'레미콘(골재25mm #57)',symbol:'①',unit:'㎥',page:'71',mid:'61',item:'1114',rows:readymixRows}
  };
  const livingRows=[
    ['호박','애호박 / 개당 중량 300g 내외',1720,1680,1640,1720,1740],
    ['파프리카','개당 중량 200g 내외',1470,1400,1450,1500,1440],
    ['양배추','손질 / 한 통 중량 1.5kg 이상',3520,3420,3350,3490,3560],
    ['파','흙대파 / 1kg',3300,3400,3340,3320,3350],
    ['양파','1kg',2370,2600,2380,2280,2420],
    ['사과','부사 / 개당 중량 300g 내외',2270,2390,2270,2280,2390],
    ['오징어','냉동(해동) / 손질 / 大 이상',5420,5030,4950,5220,5480],
    ['상추','적상추 / 100g',1380,1510,1400,1410,1360],
    ['토마토','완숙 / 1kg',4740,5090,4920,4820,4900],
    ['배추','손질 / 한 포기당 중량 2.5kg 이상',2810,2790,2900,2970,2960]
  ];
  const states={regional:{draftCategory:'공통자재',draftItem:'철근',category:'공통자재',item:'철근',cities:new Set(['대구']),chartRow:0,chartMode:'trend',chartPoint:null},living:{cities:new Set(['대구']),chartRow:0,chartMode:'trend',chartPoint:null}};
  const num=n=>n==null?'—':n.toLocaleString('ko-KR');
  const cityList=kind=>kind==='living'?consumerCities:cities;
  const selected=kind=>cityList(kind).filter(name=>states[kind].cities.has(name));
  const options=(items,value)=>items.map(item=>`<option${item===value?' selected':''}>${item}</option>`).join('');
  const products=category=>catalog[category].length?catalog[category]:['품종 전체'];
  const matFor=state=>state.category==='공통자재'?materials[state.item]:undefined;
  function cityControls(kind){
    const state=states[kind];
    const living=kind==='living';
    return `<fieldset class="lp-cities"><legend>비교할 지역</legend>
      <p class="lp-cap">비교할 지역</p><div class="lp-chiprow">${cityList(kind).map(name=>`<button type="button" class="lp-chip" data-lp-city="${name}" aria-pressed="${state.cities.has(name)}">${name}</button>`).join('')}</div>
      <p class="lp-help" data-lp-help aria-live="polite">${living?'도시 이름을 누르면 표의 가격 열이 켜지거나 꺼집니다.':'최대 6개 지역을 동시에 비교할 수 있습니다.'}</p></fieldset>`;
  }
  function render(kind,mobile){
    const living=kind==='living';
    const state=states[kind];
    const title=living?'주요생활물가':'지역별가격';
    const results='<section class="lp-panel" data-lp-result aria-label="가격 조회 결과"></section>';
    const chart='<section class="lp-panel" data-lp-trend aria-label="가격 그래프"></section>';
    return `<section class="lp-view" data-lp-kind="${kind}">
      <div class="lp-banner"><div class="lp-wrap"><p class="lp-crumb"><a href="#home">로컬 MAIN</a> <span aria-hidden="true">›</span> 가격정보</p>
      <h1>${title}</h1><p>${living?'도시를 선택해 가격을 비교하고, 품목을 눌러 가격추이를 확인하세요.':'분류와 품종을 검색하고, 같은 규격의 가격을 지역별로 비교하세요.'}</p></div></div>
      <nav class="lp-tabs" aria-label="가격 조회 메뉴"><div class="lp-wrap">
        <a href="#regional"${living?'':' aria-current="page"'}>지역별가격</a><a href="#living"${living?' aria-current="page"':''}>주요생활물가</a>
      </div></nav>
      <div class="lp-wrap lp-body">
        <p class="lp-sample">시연용 · 한국물가협회 원본 조회 화면에서 확인한 가격 일부를 표시합니다. 실시간 연동 전입니다.</p>
        <div class="lp-panel lp-controls">
          ${living?'':`<form class="lp-form" aria-label="지역별 가격 검색">
            <label>물가 분류<select data-lp-category>${options(Object.keys(catalog),state.draftCategory)}</select></label>
            <label>품종<select data-lp-product>${options(products(state.draftCategory),state.draftItem)}</select></label>
            <button class="lp-primary" type="submit">검색</button>
          </form>`}
          ${cityControls(kind)}
        </div>
        ${living?results+chart:chart+results}
        ${living?'':`<dialog class="lp-dialog" aria-labelledby="lp-title-${mobile?'m':'d'}"><div class="lp-dialog-head"><h2 id="lp-title-${mobile?'m':'d'}">상품정보</h2><form method="dialog"><button type="submit" class="lp-close" autofocus>닫기</button></form></div><div data-lp-detail></div></dialog>`}
      </div></section>`;
  }
  function columns(names,symbol=''){
    return names.map(name=>`<th scope="col" class="lp-number">${name}${symbol}</th>`).join('');
  }
  const palette=['#1d55aa','#7b449e','#087d72','#ac4a12','#a33563','#62772c','#156480','#623ca0','#496d39','#905717','#6365a1','#8b4966'];
  function chartInfo(kind){
    const state=states[kind],living=kind==='living',material=matFor(state),list=cityList(kind);
    const rows=living?livingRows.map(([name,spec,...values])=>({name,spec,values})):
      (material?.rows||[]).map(([spec,values])=>({name:material.product,spec,values}));
    if(!rows.length)return null;
    const row=rows[state.chartRow]||rows[0];
    return {rows,row,series:selected(kind).map(city=>({city,color:palette[list.indexOf(city)],value:row.values[list.indexOf(city)]})),
      unit:living?'원':`원/${material.unit}`};
  }
  // These independent, simulated series only demonstrate period-chart behavior.
  const pattern=[[101,103,99,102,104,102],[98,100,103,101,102,105],[102,99,100,103,101,104],[100,98,101,102,105,103]];
  function chartModel(kind,info){
    const trend=states[kind].chartMode==='trend', living=kind==='living';
    if(!trend)return {trend,labels:info.series.map(s=>s.city),series:info.series};
    const list=cityList(kind), step=living?10:info.unit==='원/㎥'?100:5;
    return {trend,labels:Array.from({length:6},(_,i)=>`시연 ${i+1}${living?'주':'월'}`),series:info.series.map(s=>({...s,points:
      pattern[(list.indexOf(s.city)+states[kind].chartRow)%pattern.length].map(f=>s.value==null?null:Math.round(s.value*f/(100*step))*step)
    }))};
  }
  function chartReadout(model,index){
    const rows=model.trend?model.series.map(s=>({...s,price:s.points[index]})):
      [{...model.series[index],price:model.series[index].value}];
    return `<b>${model.trend?model.labels[index]:model.labels[index]+' 가격'}</b>${rows.map(({city,color,price})=>
      `<span><i class="lp-chart-dot" style="--lp-series:${color}" aria-hidden="true"></i>${model.trend?city+' ':''}<strong>${price==null?'자료 없음':num(price)+'원'}</strong></span>`).join('')}`;
  }
  function chartSvg(model,unit,active){
    const {labels,series,trend}=model;
    const values=(trend?series.flatMap(s=>s.points):series.map(s=>s.value)).filter(Number.isFinite);
    if(!values.length)return '<p class="lp-chart-empty">선택한 지역에 표시할 수 있는 가격이 없습니다.</p>';
    const W=780,H=220,L=76,R=22,T=24,B=37,plot=W-L-R,base=H-B;
    const max=Math.max(...values),min=Math.min(...values);
    const raw=(trend?Math.max(max-min,max*.05):max)/4;
    const factor=10**Math.floor(Math.log10(Math.max(1,raw)));
    const step=([1,2,2.5,5,10].find(n=>n*factor>=raw)||10)*factor;
    const low=trend?Math.max(0,Math.floor((min-step*.35)/step)*step):0;
    const high=Math.max(low+step,Math.ceil((max+(trend?step*.25:0))/step)*step);
    const y=value=>base-(value-low)/(high-low)*(base-T);
    const dx=plot/labels.length,x=index=>L+dx*(index+.5);
    const title=trend?'기간별 가격추이 시연 그래프':'지역별 가격 비교 그래프';
    const grid=Array.from({length:Math.round((high-low)/step)+1},(_,i)=>low+i*step);
    const rw=Math.min(dx*.54,72);
    return `<svg viewBox="0 0 ${W} ${H}" role="group" aria-label="${title}">
      <text x="8" y="13">${unit}</text>
      ${grid.map(n=>`<line class="lp-axis-grid" x1="${L}" y1="${y(n)}" x2="${W-R}" y2="${y(n)}"/><text text-anchor="end" x="${L-8}" y="${y(n)+4}">${num(n)}</text>`).join('')}
      ${trend?series.filter(s=>s.points.every(Number.isFinite)).map(s=>`<polyline fill="none" stroke="${s.color}" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round" points="${s.points.map((n,i)=>x(i)+','+y(n)).join(' ')}"/>
        ${s.points.map((n,i)=>`<circle cx="${x(i)}" cy="${y(n)}" r="3.6" fill="#fff" stroke="${s.color}" stroke-width="2"/>`).join('')}`).join(''):
      series.map((s,i)=>s.value==null?`<text x="${x(i)}" y="${base-8}" text-anchor="middle">—</text>`:
        `<rect x="${x(i)-rw/2}" y="${y(s.value)}" width="${rw}" height="${base-y(s.value)}" rx="5" fill="${s.color}"/><text text-anchor="middle" x="${x(i)}" y="${y(s.value)-6}">${num(s.value)}</text>`).join('')}
      ${labels.map((label,i)=>`<g class="lp-point" data-lp-point="${i}" tabindex="0" role="button" aria-pressed="${i===active}" aria-label="${label} 가격 보기">
        <rect class="lp-hit" x="${L+dx*i+2}" y="${T-3}" width="${dx-4}" height="${base-T+29}" rx="5" fill="transparent"/>
        ${trend?`<line class="lp-guide" x1="${x(i)}" x2="${x(i)}" y1="${T}" y2="${base}"/>`:''}
        <text x="${x(i)}" y="${base+23}" text-anchor="middle">${label}</text>
      </g>`).join('')}
    </svg>`;
  }
  function drawChart(root,full){
    const kind=root.dataset.lpKind,living=kind==='living',state=states[kind],card=root.querySelector('[data-lp-trend]'),info=chartInfo(kind);
    card.hidden=!info;
    if(!info){card.innerHTML='';return;}
    if(full)card.innerHTML=`<div class="lp-section-head"><h2>${living?info.row.name+' 가격추이':'가격추이'}</h2>${living?`<p class="lp-chart-spec">${info.row.spec}</p>`:''}</div>
      <div class="lp-chart-controls">${living?'':`<label>그래프 규격<select data-lp-chart-row>
        ${info.rows.map((r,i)=>`<option value="${i}"${i===state.chartRow?' selected':''}>${r.spec}</option>`).join('')}
      </select></label>`}
      <div class="lp-chart-switch" role="group" aria-label="그래프 유형">
        <button type="button" class="lp-chip" data-lp-chart-mode="trend">기간별 추이</button><button type="button" class="lp-chip" data-lp-chart-mode="compare">지역 비교</button>
      </div></div><div class="lp-chart-content" data-lp-chart-content></div>`;
    const model=chartModel(kind,info);
    const index=Math.min(state.chartPoint??(model.trend?model.labels.length-1:0),model.labels.length-1);
    for(const b of card.querySelectorAll('[data-lp-chart-mode]'))b.setAttribute('aria-pressed',String(b.dataset.lpChartMode===state.chartMode));
    card.querySelector('[data-lp-chart-content]').innerHTML=`
      <p class="lp-chart-note">${model.trend?'<span class="lp-chart-tag">시연용 가상값</span> 기간별 표시 방식 예시이며, 협회 조사 이력이 아닙니다.':'조회 표에 표시한 같은 품목·규격의 확인 가격입니다.'}</p>
      <div class="lp-chart-scroll">${chartSvg(model,info.unit,index)}</div>
      <div class="lp-chart-detail" data-lp-chart-detail role="status">${chartReadout(model,index)}</div>`;
  }
  function selectLivingItem(root,row){
    const index=Number(row.dataset.lpLivingRow),state=states.living;
    if(!Number.isInteger(index)||!livingRows[index])return;
    state.chartRow=index;state.chartPoint=null;state.chartMode='trend';
    for(const item of root.querySelectorAll('[data-lp-living-row]')){
      const active=Number(item.dataset.lpLivingRow)===index;
      item.setAttribute('data-selected',String(active));
      item.querySelector('button').setAttribute('aria-pressed',String(active));
    }
    drawChart(root,true);
    const card=root.querySelector('[data-lp-trend]');
    if(card.getBoundingClientRect().top>window.innerHeight-180){
      const behavior=window.matchMedia('(prefers-reduced-motion: reduce)').matches?'instant':'smooth';
      card.scrollIntoView({block:'start',behavior});
    }
    root.querySelector('[data-lp-living-status]').textContent=`${livingRows[index][0]} 가격추이를 표시했습니다.`;
  }
  function activatePoint(root,point){
    if(!point)return;
    const kind=root.dataset.lpKind,state=states[kind],index=Number(point.dataset.lpPoint);
    if(index===state.chartPoint)return;
    const info=chartInfo(kind),model=chartModel(kind,info);
    state.chartPoint=index;
    root.querySelector('[data-lp-chart-detail]').innerHTML=chartReadout(model,index);
    for(const p of root.querySelectorAll('[data-lp-point]'))p.setAttribute('aria-pressed',String(p===point));
  }
  function draw(root){
    const kind=root.dataset.lpKind;
    const state=states[kind];
    const living=kind==='living';
    const names=selected(kind);
    const mat=matFor(state);
    const result=root.querySelector('[data-lp-result]');
    let body,summary;
    if(living){
      summary='품목별 생활물가';
      body=`<div class="lp-scroll lp-living-scroll" tabindex="0" role="region" aria-label="생활물가 표, 가로·세로 스크롤 가능"><table class="lp-living-table"><thead><tr><th scope="col" class="lp-cell-name">품목</th><th scope="col">규격</th>${columns(names)}</tr></thead>
        <tbody>${livingRows.map(([name,spec,...values],i)=>`<tr data-lp-living-row="${i}" data-selected="${i===state.chartRow}"><th scope="row" class="lp-cell-name"><button class="lp-item" type="button" aria-pressed="${i===state.chartRow}" aria-label="${name} 가격추이 보기">${name}</button></th><td>${spec}</td>${names.map(city=>`<td class="lp-number">${num(values[consumerCities.indexOf(city)])}</td>`).join('')}</tr>`).join('')}</tbody></table></div>
        <div class="lp-foot"><p>단위: 원 · 원본 화면에서 확인한 10개 품목을 시연에 사용했습니다.</p></div>`;
    }else if(mat){
      summary=`${state.category} / ${state.item}`;
      body=`<div class="lp-scroll" tabindex="0" role="region" aria-label="지역별가격 표, 가로 스크롤 가능"><table class="lp-reg-table"><thead><tr><th scope="col" class="lp-cell-name">품명</th><th scope="col">업체명</th><th scope="col">모델 · 규격</th><th scope="col" class="lp-mid">단위</th>${columns(names,mat.symbol)}<th scope="col" class="lp-mid">페이지</th></tr></thead>
        <tbody>${mat.rows.map(([spec,values],i)=>`<tr><th scope="row" class="lp-cell-name"><button class="lp-item" type="button" aria-haspopup="dialog" aria-label="${mat.product} ${spec} 상품정보" data-lp-row="${i}">${mat.product}</button></th><td>시장거래가격</td><td>${spec}</td><td class="lp-mid">${mat.unit}</td>
          ${names.map(city=>{const value=values[cities.indexOf(city)];return `<td class="lp-number">${value==null?'—':`<button type="button" class="lp-price" aria-haspopup="dialog" aria-label="${city} ${num(value)}원, ${spec} 상품정보" data-lp-row="${i}" data-lp-price-city="${city}">${num(value)}</button>`}</td>`;}).join('')}<td class="lp-mid">${mat.page}</td></tr>`).join('')}</tbody></table></div>
        <div class="lp-foot"><p>단위: 원 · 지역명 옆 번호는 원본 가격의 거래조건 구분입니다. 품명이나 가격을 누르면 상품정보가 열립니다.</p>
        ${state.item==='철근'?'<p>③ 점포 상차도 · 현금(부가세 별도) · 거래규모 2M/T 정도</p>':''}</div>`;
    }else{
      summary=`${state.category}${state.item==='품종 전체'?'':' / '+state.item}`;
      body='<div class="lp-empty"><p>이 품목의 가격은 시안에 포함되지 않았습니다. 가격 자료가 연동되면 이 화면에 표시됩니다.</p></div>';
    }
    const previousScroll=living?result.querySelector('.lp-living-scroll'):null;
    const offset=previousScroll?[previousScroll.scrollTop,previousScroll.scrollLeft]:null;
    result.innerHTML=`<div class="lp-section-head"><h2>${summary}</h2>${living?'<p class="lp-chart-spec" data-lp-living-status aria-live="polite">품목을 누르면 아래 그래프가 바뀝니다.</p>':''}</div>${body}`;
    if(offset){
      const scroll=result.querySelector('.lp-living-scroll');scroll.scrollTop=offset[0];scroll.scrollLeft=offset[1];
    }
    drawChart(root,true);
    for(const button of root.querySelectorAll('[data-lp-city]'))button.setAttribute('aria-pressed',String(state.cities.has(button.dataset.lpCity)));
  }
  function openDetail(root,button){
    const state=states.regional;
    const mat=matFor(state);
    const [spec,values]=mat.rows[Number(button.dataset.lpRow)];
    const chosen=button.dataset.lpPriceCity;
    const dialog=root.querySelector('dialog');
    dialog.querySelector('[data-lp-detail]').innerHTML=`<dl>
      <div><dt>품명</dt><dd>${mat.product}</dd></div><div><dt>가격 성격</dt><dd>시장거래가격</dd></div>
      <div><dt>모델 · 규격</dt><dd>${spec}</dd></div><div><dt>단위 · 페이지</dt><dd>${mat.unit} · ${mat.page}쪽</dd></div>
      ${selected('regional').map(city=>{const value=values[cities.indexOf(city)];return `<div${city===chosen?' class="lp-selected"':''}><dt>${city}${mat.symbol}</dt><dd>${value==null?'—':num(value)+'원'}</dd></div>`;}).join('')}
      </dl>`;
    dialog.showModal();
  }
  function bind(root){
    if(!root)return;
    const kind=root.dataset.lpKind;
    const state=states[kind];
    const hint=root.querySelector('[data-lp-help]');
    const form=root.querySelector('.lp-form');
    if(form){
      const cat=form.querySelector('[data-lp-category]');
      const prod=form.querySelector('[data-lp-product]');
      cat.addEventListener('change',()=>{state.draftCategory=cat.value;state.draftItem=products(cat.value)[0];prod.innerHTML=options(products(cat.value),state.draftItem);});
      prod.addEventListener('change',()=>{state.draftItem=prod.value;});
      form.addEventListener('submit',event=>{
        event.preventDefault();state.category=cat.value;state.item=prod.value;state.chartRow=0;state.chartPoint=null;draw(root);
        hint.textContent=`${state.category} / ${state.item} 검색 결과를 표시했습니다.`;
      });
    }
    root.addEventListener('change',event=>{
      if(!event.target.matches('[data-lp-chart-row]'))return;
      state.chartRow=Number(event.target.value);state.chartPoint=null;drawChart(root,false);
    });
    root.addEventListener('pointerover',event=>activatePoint(root,event.target.closest('[data-lp-point]')));
    root.addEventListener('focusin',event=>activatePoint(root,event.target.closest('[data-lp-point]')));
    root.addEventListener('keydown',event=>{
      const point=event.target.closest('[data-lp-point]');
      if(point&&(event.key==='Enter'||event.key===' ')){event.preventDefault();activatePoint(root,point);}
    });
    root.addEventListener('click',event=>{
      const livingRow=event.target.closest('[data-lp-living-row]');
      if(livingRow){selectLivingItem(root,livingRow);return;}
      const cityButton=event.target.closest('[data-lp-city]');
      const detailButton=event.target.closest('[data-lp-row]');
      const mode=event.target.closest('[data-lp-chart-mode]');
      if(mode){state.chartMode=mode.dataset.lpChartMode;state.chartPoint=null;drawChart(root,false);return;}
      const point=event.target.closest('[data-lp-point]');
      if(point){activatePoint(root,point);return;}
      if(detailButton){openDetail(root,detailButton);return;}
      if(!cityButton)return;
      const city=cityButton.dataset.lpCity;
      if(state.cities.has(city)){
        if(state.cities.size===1){hint.textContent='비교할 지역을 하나 이상 선택해 주세요.';return;}
        state.cities.delete(city);
      }else{
        if(kind==='regional'&&state.cities.size>=6){hint.textContent='지역은 최대 6개까지 선택할 수 있습니다.';return;}
        state.cities.add(city);
      }
      state.chartPoint=null;draw(root);
      hint.textContent=`비교 지역 ${state.cities.size}개 선택${kind==='regional'?' · 최대 6개':''}`;
    });
    draw(root);
  }
  // Preserve the portal's existing hashes, router, and every unrelated screen.
  renderRegional=()=>render(REG_TAB==='living'?'living':'regional',false);
  bindRegional=()=>bind(document.querySelector('#app [data-lp-kind]'));
  m_renderRegional=tab=>render(tab==='living'?'living':'regional',true);
  m_bindRegional=()=>bind(document.querySelector('#m-main [data-lp-kind]'));
})();
