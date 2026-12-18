/* 부산 지회 소비자물가.
   서버가 넣은 __KPRC_BUSAN_CPI__ 로 지수, 등락, 지역 비교표를 그린다. */

/* 물가 카드와 지역 비교표 */
function bindBusanCpi() {
  var data = window.__KPRC_BUSAN_CPI__;
  var view = data && data.view;
  var body = document.getElementById('cpi-body');
  if (!view || !body) return;
  var pill = document.getElementById('cpi-pill');
  if (pill) pill.textContent = view.pill || '';
  var head = view.headline || {};
  var index = document.getElementById('cpi-index');
  if (index) index.textContent = head.index || '–';
  var rates = document.getElementById('cpi-rates');
  if (rates) {
    rates.textContent = '';
    rates.appendChild(document.createTextNode('전년동월비 '));
    rates.appendChild(rateNode(head.yoy));
    rates.appendChild(document.createTextNode(' · 전월비 '));
    rates.appendChild(rateNode(head.mom));
  }
  var prevH = document.getElementById('cpi-prev-h');
  if (prevH) prevH.innerHTML = (view.prevLabel || '전월') + '<br/>전년동월비';
  var yoyH = document.getElementById('cpi-yoy-h');
  if (yoyH) yoyH.innerHTML = (view.monthLabel || '당월') + '<br/>전년동월비';
  var trend = document.getElementById('cpi-trend');
  if (trend) {
    trend.textContent = '';
    var max = 0;
    (view.trend || []).forEach(function (bar) { max = Math.max(max, Math.abs(Number(bar.yoy) || 0)); });
    (view.trend || []).forEach(function (bar) {
      var cell = document.createElement('div');
      if (bar.current) cell.className = 'on';
      var mark = document.createElement('i');
      var size = max ? Math.abs(Number(bar.yoy) || 0) / max * 100 : 0;
      mark.style.height = Math.max(8, size) + '%';
      var value = document.createElement('b');
      value.textContent = Number(bar.yoy).toFixed(1);
      var label = document.createElement('small');
      label.textContent = bar.label || '';
      cell.appendChild(mark);
      cell.appendChild(value);
      cell.appendChild(label);
      trend.appendChild(cell);
    });
  }
  body.textContent = '';
  (view.regions || []).forEach(function (row) {
    var tr = document.createElement('tr');
    if (row.badge) tr.className = 'hl';
    var th = document.createElement('th');
    th.scope = 'row';
    th.textContent = row.name || '';
    if (row.badge) {
      var em = document.createElement('em');
      em.textContent = row.badge;
      th.appendChild(em);
    }
    var idx = document.createElement('td');
    idx.className = 'cidx';
    idx.textContent = row.index || '–';
    var mom = document.createElement('td');
    mom.appendChild(rateNode(row.mom));
    var prev = document.createElement('td');
    prev.className = 'cprev';
    prev.textContent = row.prevYoy == null || row.prevYoy === '' ? '–' : Number(row.prevYoy).toFixed(1) + '%';
    var yoy = document.createElement('td');
    yoy.className = 'cyoy';
    yoy.appendChild(rateNode(row.yoy));
    var living = document.createElement('td');
    var fresh = document.createElement('td');
    dash(living);
    dash(fresh);
    tr.appendChild(th);
    tr.appendChild(idx);
    tr.appendChild(mom);
    tr.appendChild(prev);
    tr.appendChild(yoy);
    tr.appendChild(living);
    tr.appendChild(fresh);
    body.appendChild(tr);
  });
}

/* 등락률. 오르면 ▲, 내리면 ▼ */
function rateNode(value) {
  var span = document.createElement('span');
  if (value == null || value === '') {
    span.className = 'cz';
    span.textContent = '–';
    return span;
  }
  var n = Number(value);
  span.className = n > 0 ? 'up' : (n < 0 ? 'dn' : 'cz');
  span.textContent = (n > 0 ? '▲ ' : (n < 0 ? '▼ ' : '')) + Math.abs(n).toFixed(1) + '%';
  return span;
}

function dash(cell) {
  var span = document.createElement('span');
  span.className = 'cz';
  span.textContent = '–';
  cell.appendChild(span);
}

if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', bindBusanCpi);
else bindBusanCpi();
