/* 지역별가격·주요생활물가.
   분류·품종 검색과 지역 비교, 표, 추이 그래프를 그린다.
   지역별 가격은 /api/regional-prices/sheet 를 읽고, 같은 조회는 잠깐 재사용한다. */

(() => {
  'use strict';
  const cities=['부산','대전','대구','광주','춘천','강릉','청주','천안','전주','울산','창원','제주'];
  const consumerCities=['서울','부산','대전','대구','광주'];
  const livingRows=[];
  const states={regional:{mainId:'',typeId:'',category:'',item:'',rows:null,cities:new Set(['부산','대전','대구','광주']),chartRow:0,chartMode:'trend',chartPoint:null,page:0},living:{cities:new Set(['대구']),chartRow:0,chartMode:'trend',chartPoint:null}};
  // shortcut: 세션 메모리만·공개 API 응답만. 로그인 연동·만료 정책을 바꿀 때 교체
  const SHEET_MEM_TTL=30*60*1000, SHEET_MEM_MAX=8;
  const sheetMem=new Map();
  const PAGE_SIZE=10, GROUP_SIZE=5;
  /* 10건씩 페이지 번호 */
  function pageWindow(total, page){
    const totalPages=Math.max(1, Math.ceil(total/PAGE_SIZE));
    page=Math.min(Math.max(page,0), totalPages-1);
    const groupStart=Math.floor(page/GROUP_SIZE)*GROUP_SIZE;
    return {total,totalPages,page,start:page*PAGE_SIZE,end:Math.min(page*PAGE_SIZE+PAGE_SIZE,total),groupStart,groupEnd:Math.min(groupStart+GROUP_SIZE-1,totalPages-1)};
  }
  function pagerHtml(w){
    const btn=(action,label,disabled,current)=>`<button type="button" class="lp-page" data-lp-page="${action}"${disabled?' disabled':''}${current?' aria-current="page"':''}>${label}</button>`;
    let nums='';
    for(let i=w.groupStart;i<=w.groupEnd;i++)nums+=btn(String(i),String(i+1),false,i===w.page);
    const last=w.totalPages-1,first=w.page===0,end=w.page>=last;
    return `<nav class="lp-pager" aria-label="페이지">${btn('group-prev','«',first)}${btn('prev','‹',first)}${nums}${btn('next','›',end)}${btn('group-next','»',end)}</nav>`;
  }
  const num=n=>n==null?'—':Number(n).toLocaleString('ko-KR');
  const shownPage=v=>v==null||String(v).trim()===''?'—':v;
  const esc=s=>String(s??'').replace(/[&<>"']/g,ch=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[ch]));
  const cityList=kind=>kind==='living'?consumerCities:cities;
  const selected=kind=>cityList(kind).filter(name=>states[kind].cities.has(name));
  const choice=(items,selectedId)=>items.map(item=>`<option value="${esc(item.id)}"${item.id===selectedId?' selected':''}>${esc(item.name)}</option>`).join('');
  /* 비교할 지역 버튼 */
  function cityControls(kind){
    const state=states[kind];
    const living=kind==='living';
    return `<fieldset class="lp-cities"><legend>비교할 지역</legend>
      <p class="lp-cap">비교할 지역</p><div class="lp-chiprow">${cityList(kind).map(name=>`<button type="button" class="lp-chip" data-lp-city="${name}" aria-pressed="${state.cities.has(name)}">${name}</button>`).join('')}</div>
      <p class="lp-help" data-lp-help aria-live="polite">${living?'도시 이름을 누르면 표의 가격 열이 켜지거나 꺼집니다.':'최대 6개 지역을 동시에 비교할 수 있습니다.'}</p></fieldset>`;
  }
  /* 지역별가격·생활물가 화면 뼈대 */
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
        <p class="lp-sample" data-lp-sample>${living?'생활물가 조회 결과가 이 표에 표시됩니다.':'월별 · 협회 게시자료 기준'}</p>
        <div class="lp-panel lp-controls">
          ${living?'':`<form class="lp-form" aria-label="지역별 가격 검색">
            <label>물가 분류<select data-lp-category></select></label>
            <label>품종<select data-lp-product></select></label>
            <button class="lp-primary" type="submit">검색</button>
          </form>`}
          ${cityControls(kind)}
        </div>
        ${results+chart}
      </div></section>`;
  }
  function columns(names,symbol=''){
    return names.map(name=>`<th scope="col" class="lp-number">${name}${symbol}</th>`).join('');
  }
  const palette=['#1d55aa','#7b449e','#087d72','#ac4a12','#a33563','#62772c','#156480','#623ca0','#496d39','#905717','#6365a1','#8b4966'];
  /* 선택 품목의 지역별 그래프 값 */
  function chartInfo(kind){
    const state=states[kind],living=kind==='living',list=cityList(kind);
    const rows=living?livingRows.map(([name,spec,...values])=>({name,spec,values})): (state.rows||[]);
    if(!rows.length)return null;
    const row=rows[state.chartRow]||rows[0];
    return {rows,row,series:selected(kind).map(city=>({city,color:palette[list.indexOf(city)],value:living?row.values[list.indexOf(city)]:(row.latest?.[city]??null)})),
      unit:living?'원':`원${row.unit?'/'+row.unit:''}`};
  }
  // shortcut: 기간 이력이 없어 시연 비율로 추이를 만든다. 지역별가격의 마지막 달은 표 가격 그대로.
  const pattern=[[101,103,99,102,104,102],[98,100,103,101,102,105],[102,99,100,103,101,104],[100,98,101,102,105,103]];
  function monthLabel(point,short){
    const year=short?String(point.year%100).padStart(2,'0'):String(point.year);
    return `${year}.${String(point.month).padStart(2,'0')}`;
  }
  function trendModel(kind,info){
    if(kind==='regional'){
      const points=info.row.trend||[];
      return {trend:true,labels:points.map(point=>monthLabel(point,true)),fullLabels:points.map(point=>monthLabel(point,false)),series:info.series.map(series=>({...series,points:points.map(point=>point.prices?.[series.city]??null)}))};
    }
    const list=cityList(kind);
    return {trend:true,labels:Array.from({length:6},(_,i)=>`시연 ${i+1}주`),series:info.series.map(series=>{
      const factors=pattern[(list.indexOf(series.city)+states.living.chartRow)%pattern.length];
      return {...series,points:factors.map(factor=>series.value==null?null:Math.round(series.value*factor/1000)*10)};
    })};
  }
  const compareModel=info=>({trend:false,labels:info.series.map(s=>s.city),series:info.series});
  function chartModel(kind,info){
    return states[kind].chartMode==='trend'?trendModel(kind,info):compareModel(info);
  }
  function chartReadout(model,index){
    const rows=model.trend?model.series.map(s=>({...s,price:s.points[index]})):
      [{...model.series[index],price:model.series[index].value}];
    const title=model.trend?(model.fullLabels?.[index]??model.labels[index]):model.labels[index]+' 가격';
    return `<b>${title}</b>${rows.map(({city,color,price})=>
      `<span><i class="lp-chart-dot" style="--lp-series:${color}" aria-hidden="true"></i>${model.trend?city+' ':''}<strong>${price==null?'자료 없음':num(price)+'원'}</strong></span>`).join('')}`;
  }
  function chartSvg(model,unit,active){
    const {labels,series,trend}=model;
    const values=(trend?series.flatMap(s=>s.points):series.map(s=>s.value)).filter(Number.isFinite);
    if(!values.length)return '<p class="lp-chart-empty">선택한 지역에 표시할 수 있는 가격이 없습니다.</p>';
    const W=780,H=280,L=76,R=22,T=24,B=37,plot=W-L-R,base=H-B;
    const max=Math.max(...values),min=Math.min(...values);
    const raw=(trend?Math.max(max-min,max*.05):max)/4;
    const factor=10**Math.floor(Math.log10(Math.max(1,raw)));
    const step=([1,2,2.5,5,10].find(n=>n*factor>=raw)||10)*factor;
    const low=trend?Math.max(0,Math.floor((min-step*.35)/step)*step):0;
    const high=Math.max(low+step,Math.ceil((max+(trend?step*.25:0))/step)*step);
    const y=value=>base-(value-low)/(high-low)*(base-T);
    const dx=plot/labels.length,x=index=>L+dx*(index+.5);
    const title=trend?(String(labels[0]||'').startsWith('시연')?'기간별 가격추이 시연 그래프':'기간별 가격추이'):'지역별 가격 비교 그래프';
    const grid=Array.from({length:Math.round((high-low)/step)+1},(_,i)=>low+i*step);
    const rw=Math.min(dx*.54,72);
    return `<svg viewBox="0 0 ${W} ${H}" role="group" aria-label="${title}">
      <text x="8" y="13">${unit}</text>
      ${grid.map(n=>`<line class="lp-axis-grid" x1="${L}" y1="${y(n)}" x2="${W-R}" y2="${y(n)}"/><text text-anchor="end" x="${L-8}" y="${y(n)+4}">${num(n)}</text>`).join('')}
      ${trend?series.filter(s=>s.points.some(Number.isFinite)).map(s=>`<polyline fill="none" stroke="${s.color}" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round" points="${s.points.flatMap((n,i)=>Number.isFinite(n)?[x(i)+','+y(n)]:[]).join(' ')}"/>
        ${s.points.map((n,i)=>Number.isFinite(n)?`<circle cx="${x(i)}" cy="${y(n)}" r="3.6" fill="#fff" stroke="${s.color}" stroke-width="2"/>`:'').join('')}`).join(''):
      series.map((s,i)=>s.value==null?'':
        `<rect x="${x(i)-rw/2}" y="${y(s.value)}" width="${rw}" height="${base-y(s.value)}" rx="5" fill="${s.color}"/><text text-anchor="middle" x="${x(i)}" y="${y(s.value)-6}">${num(s.value)}</text>`).join('')}
      ${labels.map((label,i)=>`<g class="lp-point" data-lp-point="${i}" tabindex="0" role="button" aria-pressed="${i===active}" aria-label="${label} 가격 보기">
        <rect class="lp-hit" x="${L+dx*i+2}" y="${T-3}" width="${dx-4}" height="${base-T+29}" rx="5" fill="transparent"/>
        ${trend?`<line class="lp-guide" x1="${x(i)}" x2="${x(i)}" y1="${T}" y2="${base}"/>`:''}
        <text x="${x(i)}" y="${base+23}" text-anchor="middle">${!trend||i%4===0||i===labels.length-1?label:''}</text>
      </g>`).join('')}
    </svg>`;
  }
  function periodCaption(kind){
    if(kind!=='regional')return '';
    const info=chartInfo(kind);
    if(!info)return '월별 · 협회 게시자료 기준';
    const labels=trendModel(kind,info).labels;
    if(!labels.length)return '월별 · 협회 게시자료 기준';
    return `${labels[0]} ~ ${labels[labels.length-1]} · 월별 · 협회 게시자료 기준`;
  }
  function compareCaption(kind){
    const info=chartInfo(kind);
    if(!info||!info.row.year||!info.row.month)return '월별 · 협회 게시자료 기준';
    return `${monthLabel(info.row,true)} · 월별 · 협회 게시자료 기준`;
  }
  /* 추이·비교 그래프 */
  function drawChart(root,full){
    const kind=root.dataset.lpKind,living=kind==='living',state=states[kind],card=root.querySelector('[data-lp-trend]'),info=chartInfo(kind);
    card.hidden=!info;
    if(!info){card.innerHTML='';return;}
    if(full)card.innerHTML=`<div class="lp-section-head"><h2>${living?info.row.name+' 가격추이':'가격추이'}</h2>${living?`<p class="lp-chart-spec">${info.row.spec}</p>`:''}</div>
      <div class="lp-chart-controls">
      <p class="lp-chart-note" data-lp-chart-note></p>
      <div class="lp-chart-switch" role="group" aria-label="그래프 유형">
        <button type="button" class="lp-chip" data-lp-chart-mode="trend">기간별 추이</button><button type="button" class="lp-chip" data-lp-chart-mode="compare">지역 비교</button>
      </div></div><div class="lp-chart-content" data-lp-chart-content></div>`;
    const model=chartModel(kind,info);
    const index=Math.min(state.chartPoint??(model.trend?model.labels.length-1:0),model.labels.length-1);
    for(const b of card.querySelectorAll('[data-lp-chart-mode]'))b.setAttribute('aria-pressed',String(b.dataset.lpChartMode===state.chartMode));
    const note=card.querySelector('[data-lp-chart-note]');
    if(note)note.innerHTML=kind==='regional'?(model.trend?periodCaption(kind):compareCaption(kind)):(model.trend?'<span class="lp-chart-tag">시연용 가상값</span> 기간별 표시 방식 예시이며, 협회 조사 이력이 아닙니다.':'조회 표에 표시한 같은 품목의 확인 가격입니다.');
    card.querySelector('[data-lp-chart-content]').innerHTML=`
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
  function columnWidth(cell,text){
    const style=getComputedStyle(cell);
    const probe=columnWidth.probe||(columnWidth.probe=document.body.appendChild(document.createElement('span')));
    probe.style.cssText='position:absolute;left:-9999px;top:0;visibility:hidden;white-space:nowrap;pointer-events:none';
    probe.style.font=style.font;
    probe.style.fontWeight=style.fontWeight;
    probe.style.letterSpacing=style.letterSpacing;
    probe.style.fontVariantNumeric=style.fontVariantNumeric;
    probe.textContent=text==null?'':String(text);
    const pad=parseFloat(style.paddingLeft)+parseFloat(style.paddingRight)+parseFloat(style.borderLeftWidth)+parseFloat(style.borderRightWidth);
    return Math.ceil(probe.getBoundingClientRect().width+pad)+2;
  }
  function widest(cell,texts){
    return texts.reduce((max,text)=>Math.max(max,columnWidth(cell,text)),0);
  }
  function fixedColumnWidths(table,rows){
    const state=states.regional;
    if(state.fixedRows===rows&&state.fixedWidths)return state.fixedWidths;
    const head=table.tHead.rows[0].cells;
    const body=table.tBodies[0].rows[0].cells;
    const widths={
      nameW:Math.max(columnWidth(head[0],'품명'),widest(body[0],rows.map(row=>row.itemName))),
      vendorW:Math.max(columnWidth(head[1],'업체명'),widest(body[1],rows.map(row=>row.vendorName))),
      specW:Math.max(columnWidth(head[2],'모델 · 규격'),widest(body[2],rows.map(row=>row.spec))),
      unitW:Math.max(columnWidth(head[3],'단위'),widest(body[3],rows.map(row=>row.unit))),
      pageW:Math.max(columnWidth(head[head.length-1],'페이지'),widest(body[body.length-1],rows.map(row=>shownPage(row.pageNo))))
    };
    state.fixedRows=rows;
    state.fixedWidths=widths;
    return widths;
  }
  /* 지역 열 너비를 글자에 맞춘다 */
  function layoutRegionalTable(table){
    const scroll=table&&table.parentElement;
    if(!scroll||scroll.clientWidth<=0||!table.tBodies[0]||!table.tBodies[0].rows[0])return;
    const names=selected('regional');
    const rows=states.regional.rows||[];
    const fixed=fixedColumnWidths(table,rows);
    const {nameW,vendorW,specW,unitW,pageW}=fixed;
    const head=table.tHead.rows[0].cells;
    const body=table.tBodies[0].rows[0].cells;
    let regionMin=0;
    for(const name of names){
      regionMin=Math.max(regionMin,columnWidth(head[4],name));
      regionMin=Math.max(regionMin,widest(body[4],rows.map(row=>num(row.prices?.[name]))));
    }
    const fixedSum=nameW+vendorW+specW+unitW+pageW;
    const room=scroll.clientWidth-fixedSum;
    const region=[];
    if(names.length&&room>=regionMin*names.length){
      const base=Math.floor(room/names.length);
      let extra=room-base*names.length;
      for(let i=0;i<names.length;i++)region.push(base+(i<extra?1:0));
    }else{
      for(let i=0;i<names.length;i++)region.push(Math.max(regionMin,1));
    }
    const widths=[nameW,vendorW,specW,unitW,...region,pageW];
    const tableW=widths.reduce((sum,width)=>sum+width,0);
    const key=widths.join(',');
    if(table.dataset.lpCols===key)return;
    table.dataset.lpCols=key;
    const cols=table.querySelectorAll('col');
    cols.forEach((col,index)=>{
      const px=widths[index]+'px';
      col.style.width=px;
      col.style.minWidth=px;
      col.style.maxWidth=px;
    });
    table.style.width=tableW+'px';
    table.style.minWidth=tableW+'px';
    table.style.maxWidth='none';
  }
  function watchRegionalTable(table){
    if(!table)return;
    const root=table.closest('[data-lp-kind]');
    if(root._lpCols)root._lpCols.disconnect();
    const observer=new ResizeObserver(()=>layoutRegionalTable(table));
    root._lpCols=observer;
    observer.observe(table.parentElement);
    layoutRegionalTable(table);
  }
  /* 조회 결과 표와 그래프를 채운다 */
  function draw(root){
    const kind=root.dataset.lpKind;
    const state=states[kind];
    const living=kind==='living';
    const names=selected(kind);
    const result=root.querySelector('[data-lp-result]');
    let body,summary;
    if(living){
      summary='품목별 생활물가';
      body=`<div class="lp-scroll lp-living-scroll" tabindex="0" role="region" aria-label="생활물가 표, 가로·세로 스크롤 가능"><table class="lp-living-table"><thead><tr><th scope="col" class="lp-cell-name">품목</th><th scope="col">규격</th>${columns(names)}</tr></thead>
        <tbody>${livingRows.map(([name,spec,...values],i)=>`<tr data-lp-living-row="${i}" data-selected="${i===state.chartRow}"><th scope="row" class="lp-cell-name"><button class="lp-item" type="button" aria-pressed="${i===state.chartRow}" aria-label="${name} 가격추이 보기">${name}</button></th><td>${spec}</td>${names.map(city=>`<td class="lp-number">${num(values[consumerCities.indexOf(city)])}</td>`).join('')}</tr>`).join('')}</tbody></table></div>
        <div class="lp-foot"><p>${livingRows.length?'단위: 원':'조회된 생활물가가 없습니다.'}</p></div>`;
    }else if(state.rows==null){
      summary='지역별가격';
      body='<div class="lp-empty"><p>마감 가격을 불러오는 중입니다.</p></div>';
    }else if(state.rows.length){
      summary=`${state.category} / ${state.item}`;
      const w=pageWindow(state.rows.length, state.page||0);
      state.page=w.page;
      const colgroup=`<colgroup><col class="lp-col-name"><col class="lp-col-vendor"><col class="lp-col-spec"><col class="lp-col-unit">${names.map(()=>'<col class="lp-col-price">').join('')}<col class="lp-col-page"></colgroup>`;
      body=`<div class="lp-scroll" tabindex="0" role="region" aria-label="지역별가격 표, 가로 스크롤 가능"><table class="lp-reg-table" style="--lp-prices:${names.length}">${colgroup}<thead><tr><th scope="col" class="lp-cell-name">품명</th><th scope="col">업체명</th><th scope="col">모델 · 규격</th><th scope="col" class="lp-mid">단위</th>${columns(names)}<th scope="col" class="lp-mid">페이지</th></tr></thead>
        <tbody>${state.rows.slice(w.start,w.end).map((row,rowIndex)=>{const i=w.start+rowIndex;return `<tr data-lp-row="${i}" data-selected="${i===state.chartRow}" tabindex="0"><th scope="row" class="lp-cell-name">${esc(row.itemName)}</th><td class="lp-clip">${esc(row.vendorName)}</td><td class="lp-spec">${esc(row.spec)}</td><td class="lp-mid">${esc(row.unit)}</td>
          ${names.map(city=>`<td class="lp-number">${num(row.prices?.[city])}</td>`).join('')}<td class="lp-mid">${esc(shownPage(row.pageNo))}</td></tr>`;}).join('')}</tbody></table></div>
        ${pagerHtml(w)}
        <div class="lp-foot"><p>단위: 원 · ${periodCaption(kind)}. 행을 누르면 아래 그래프에 그 품목이 표시됩니다.</p></div>`;
    }else{
      summary=`${state.category}${state.item?' / '+state.item:''}`;
      state.page=0;
      body='<div class="lp-empty"><p>표시할 가격이 없습니다.</p></div>'+pagerHtml(pageWindow(0,0));
    }
    const previousScroll=living?result.querySelector('.lp-living-scroll'):null;
    const offset=previousScroll?[previousScroll.scrollTop,previousScroll.scrollLeft]:null;
    result.innerHTML=`<div class="lp-section-head"><h2>${summary}</h2>${living?'<p class="lp-chart-spec" data-lp-living-status aria-live="polite">품목을 누르면 아래 그래프가 바뀝니다.</p>':''}</div>${body}`;
    if(!living)watchRegionalTable(result.querySelector('.lp-reg-table'));
    if(offset){
      const scroll=result.querySelector('.lp-living-scroll');scroll.scrollTop=offset[0];scroll.scrollLeft=offset[1];
    }
    drawChart(root,true);
    const sample=root.querySelector('[data-lp-sample]');
    if(sample&&!living)sample.textContent=periodCaption(kind);
    for(const button of root.querySelectorAll('[data-lp-city]'))button.setAttribute('aria-pressed',String(state.cities.has(button.dataset.lpCity)));
  }
  function selectRegionalRow(root,row){
    const index=Number(row.dataset.lpRow),state=states.regional;
    if(!state.rows||!Number.isInteger(index)||!state.rows[index])return;
    state.chartRow=index;state.chartPoint=null;
    for(const item of root.querySelectorAll('[data-lp-row]'))item.setAttribute('data-selected',String(Number(item.dataset.lpRow)===index));
    drawChart(root,false);
    const foot=root.querySelector('[data-lp-result] .lp-foot p');
    if(foot)foot.textContent=`단위: 원 · ${periodCaption('regional')}. 행을 누르면 아래 그래프에 그 품목이 표시됩니다.`;
    const sample=root.querySelector('[data-lp-sample]');
    if(sample)sample.textContent=periodCaption('regional');
    const card=root.querySelector('[data-lp-trend]');
    if(card.getBoundingClientRect().top>window.innerHeight-180){
      const behavior=window.matchMedia('(prefers-reduced-motion: reduce)').matches?'instant':'smooth';
      card.scrollIntoView({block:'start',behavior});
    }
  }
  /* 검색·지역·페이지 클릭 */
  function bind(root){
    if(!root)return;
    const kind=root.dataset.lpKind;
    const state=states[kind];
    const hint=root.querySelector('[data-lp-help]');
    const form=root.querySelector('.lp-form');
    if(form){
      const cat=form.querySelector('[data-lp-category]');
      const prod=form.querySelector('[data-lp-product]');
      cat.addEventListener('change',()=>{
        loadRegional(root,cat.value,'',true).then(()=>{
          const first=prod.value;
          if(first)prefetchRegional(cat.value,first);
        });
      });
      prod.addEventListener('change',()=>{prefetchRegional(cat.value,prod.value);});
      form.addEventListener('submit',event=>{
        event.preventDefault();state.chartRow=0;state.chartPoint=null;state.page=0;
        if(!memGet(cat.value,prod.value,false))state.rows=null;
        const pending=loadRegional(root,cat.value,prod.value,false);
        draw(root);
        pending.then(()=>{draw(root);hint.textContent=`${state.category} / ${state.item} 검색 결과를 표시했습니다.`;});
      });
    }
    root.addEventListener('pointerover',event=>activatePoint(root,event.target.closest('[data-lp-point]')));
    root.addEventListener('focusin',event=>activatePoint(root,event.target.closest('[data-lp-point]')));
    root.addEventListener('keydown',event=>{
      const point=event.target.closest('[data-lp-point]');
      if(point&&(event.key==='Enter'||event.key===' ')){event.preventDefault();activatePoint(root,point);}
      const priceRow=event.target.closest('[data-lp-row]');
      if(priceRow&&(event.key==='Enter'||event.key===' ')){event.preventDefault();selectRegionalRow(root,priceRow);}
    });
    root.addEventListener('click',event=>{
      const livingRow=event.target.closest('[data-lp-living-row]');
      if(livingRow){selectLivingItem(root,livingRow);return;}
      const pageButton=event.target.closest('[data-lp-page]');
      if(pageButton&&kind==='regional'){
        if(pageButton.disabled)return;
        const w=pageWindow(state.rows?state.rows.length:0,state.page||0),act=pageButton.dataset.lpPage;
        const last=w.totalPages-1;
        const next=act==='group-prev'?0:act==='prev'?Math.max(0,w.page-5):act==='next'?Math.min(last,w.page+5):act==='group-next'?last:Number(act);
        state.page=next;draw(root);return;
      }
      const priceRow=event.target.closest('[data-lp-row]');
      if(priceRow){selectRegionalRow(root,priceRow);return;}
      const cityButton=event.target.closest('[data-lp-city]');
      const mode=event.target.closest('[data-lp-chart-mode]');
      if(mode){state.chartMode=mode.dataset.lpChartMode;state.chartPoint=null;drawChart(root,false);return;}
      const point=event.target.closest('[data-lp-point]');
      if(point){activatePoint(root,point);return;}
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
    if(kind==='regional'){
      const warm=memGet(state.mainId,state.typeId,false);
      if(warm)applySheet(root,warm,false);
      draw(root);
      loadRegional(root,state.mainId,state.typeId,false).then(()=>draw(root)).catch(()=>{state.rows=[];draw(root);hint.textContent='가격을 불러오지 못했습니다.';});
    }else draw(root);
  }
  /* 같은 조건의 조회 결과를 잠깐 재사용 */
  function memKey(mainId,typeId,listsOnly){
    return (listsOnly?'1':'0')+'|'+((mainId||'')+'|'+(typeId||''));
  }
  function memGet(mainId,typeId,listsOnly){
    const key=memKey(mainId,typeId,listsOnly);
    const hit=sheetMem.get(key);
    if(!hit)return null;
    if(Date.now()>hit.exp){sheetMem.delete(key);return null;}
    return hit.sheet;
  }
  function memPut(mainId,typeId,listsOnly,sheet){
    const resolvedMain=sheet.mainId||mainId||'';
    const resolvedType=listsOnly?'':(sheet.typeId||typeId||'');
    const key=memKey(resolvedMain,resolvedType,listsOnly);
    sheetMem.set(key,{sheet,exp:Date.now()+SHEET_MEM_TTL});
    if(!listsOnly&&!mainId&&!typeId)sheetMem.set(memKey('','',false),{sheet,exp:Date.now()+SHEET_MEM_TTL});
    while(sheetMem.size>SHEET_MEM_MAX){
      const oldest=sheetMem.keys().next().value;
      if(oldest===key)break;
      sheetMem.delete(oldest);
    }
  }
  function applySheet(root,sheet,listsOnly){
    const state=states.regional;
    state.mainId=sheet.mainId||'';
    state.typeId=sheet.typeId||'';
    state.category=sheet.mainName||'';
    state.item=sheet.typeName||'';
    if(!listsOnly)state.rows=sheet.rows||[];
    const cat=root.querySelector('[data-lp-category]');
    const prod=root.querySelector('[data-lp-product]');
    if(cat)cat.innerHTML=choice(sheet.mains||[],sheet.mainId);
    if(prod)prod.innerHTML=choice((sheet.types||[]).slice().sort((a,b)=>(a.name||'').localeCompare(b.name||'','ko')),sheet.typeId);
  }
  /* 검색 전에 서버 캐시만 채운다. 화면의 현재 표는 바꾸지 않는다. */
  function prefetchRegional(mainId,typeId){
    if(!mainId||!typeId||memGet(mainId,typeId,false))return;
    const query=new URLSearchParams({mainId,typeId});
    fetch((window.__KPRC_CTX||'')+'/api/regional-prices/sheet?'+query).then(response=>{
      if(!response.ok)throw new Error('sheet');
      return response.json();
    }).then(sheet=>{memPut(mainId,typeId,false,sheet);}).catch(()=>{});
  }
  /* 가격표 API */
  function loadRegional(root,mainId,typeId,listsOnly){
    const warm=memGet(mainId,typeId,listsOnly);
    if(warm)applySheet(root,warm,listsOnly);
    const query=new URLSearchParams();
    if(mainId)query.set('mainId',mainId);
    if(typeId)query.set('typeId',typeId);
    if(listsOnly)query.set('listsOnly','true');
    const url=(window.__KPRC_CTX||'')+'/api/regional-prices/sheet?'+query;
    return fetch(url).then(response=>{
      if(!response.ok)throw new Error('sheet');
      return response.json();
    }).then(sheet=>{
      applySheet(root,sheet,listsOnly);
      memPut(mainId,typeId,listsOnly,sheet);
    });
  }
  // PC·모바일 라우터가 이 화면을 부른다. 다른 화면은 그대로 둔다.
  renderRegional=()=>render(REG_TAB==='living'?'living':'regional',false);
  bindRegional=()=>bind(document.querySelector('#app [data-lp-kind]'));
  m_renderRegional=tab=>render(tab==='living'?'living':'regional',true);
  m_bindRegional=()=>bind(document.querySelector('#m-main [data-lp-kind]'));
})();
