/**
 * 지회 페이지에 주입된 __KPRC_LIVE_BIDS__ 로 각 지회 입찰 UI를 채웁니다.
 */
(function () {
  var B = window.__KPRC_LIVE_BIDS__;
  var id = window.__KPRC_BRANCH_ID__ || '';
  if (!B || !Array.isArray(B.items)) return;

  function esc(s) {
    return String(s == null ? '' : s).replace(/[&<>"']/g, function (c) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
    });
  }

  function stamp() {
    return B.updated || B.updatedAt || '';
  }

  /* 스냅샷 한 건을 화면 필드로 맞춘다 */
  function mapCommon(x) {
    return {
      type: x.type || x.kind || '기타',
      kind: x.kind || x.type || '기타',
      region: x.region || '',
      agencyRegion: x.agencyRegion || x.region || '',
      agency: x.agency || '',
      title: x.title || '',
      no: x.no || '',
      deadline: x.deadline || '',
      posted: x.posted || '',
      price: x.price || '',
      status: x.status || '',
      url: x.url || '#',
      source: x.source || '',
      urlType: x.urlType || '',
      district: x.district || '',
      eligibleRegions: x.eligibleRegions || x.eligible || (x.region ? [x.region] : [])
    };
  }

  var items = B.items.filter(function (x) { return x.source === 'g2b' && x.urlType !== '게시판'; }).map(mapCommon).filter(function (x) { return x.title; });

  /* 광주 입찰표 */
  if (id === 'gwangju') {
    if (typeof window.setGwangjuBids === 'function') {
      window.setGwangjuBids(items, true, stamp(), B.note || '');
      return;
    }
    if (typeof window.loadBids === 'function') {
      try { window.loadBids(false); } catch (e) {}
    }
    return;
  }

  /* 대구 입찰표 */
  if (id === 'daegu') {
    if (typeof window.__kprcDaeguSetBids === 'function') {
      window.__kprcDaeguSetBids(items, B.updatedAt || stamp());
      var setup = document.querySelector('.bid-setup summary');
      if (setup) setup.textContent = '자동 수집 연결됨 · 나라장터 스냅샷';
      return;
    }
    var body = document.getElementById('bid-rows');
    var status = document.getElementById('bid-status');
    var count = document.getElementById('bid-count');
    if (!body) return;
    if (status) {
      status.textContent = '나라장터 수집자료 · 최종 수집 '
        + new Date(B.updatedAt || Date.now()).toLocaleString('ko-KR', { timeZone: 'Asia/Seoul' });
    }
    if (count) count.textContent = '공고 ' + items.length + '건';
    body.replaceChildren();
    items.forEach(function (x) {
      var tr = document.createElement('tr');
      function cell(text) {
        var td = document.createElement('td');
        td.textContent = text;
        tr.append(td);
        return td;
      }
      cell((x.agencyRegion || '') + ' / ' + (x.kind || ''));
      var title = cell(x.title);
      var small = document.createElement('small');
      small.textContent = x.agency;
      title.append(small);
      cell((x.eligibleRegions || []).join(' · '));
      cell(x.deadline || '원문 확인');
      var linkTd = document.createElement('td');
      if (x.url && x.url !== '#') {
        var a = document.createElement('a');
        a.href = x.url;
        a.target = '_blank';
        a.rel = 'noopener noreferrer';
        a.textContent = '공고 보기 ↗';
        linkTd.append(a);
      } else {
        linkTd.textContent = '—';
      }
      tr.append(linkTd);
      body.append(tr);
    });
    var setup2 = document.querySelector('.bid-setup summary');
    if (setup2) setup2.textContent = '자동 수집 연결됨 · 나라장터 스냅샷';
    return;
  }

  /* 부산 입찰표 */
  if (id === 'busan') {
    if (typeof window.setBusanBids === 'function') {
      window.setBusanBids(items, stamp());
      return;
    }
    var section = document.getElementById('bids');
    if (!section) return;
    var tbody = document.getElementById('bidRows') || section.querySelector('table.bidlist tbody');
    if (!tbody) return;
    var list = items.slice().sort(function (a, c) {
      return String(c.posted || c.deadline || '').localeCompare(String(a.posted || a.deadline || ''));
    });
    if (!list.length) return;
    function orgBadge(agency, region) {
      var a = String(agency || '') + ' ' + String(region || '');
      if (/울산/.test(a)) return {cls: 'b-us', label: '울산시청', code: 'us'};
      if (/경남|경상남/.test(a)) return {cls: 'b-gn', label: '경남도청', code: 'gn'};
      return {cls: 'b-busan', label: /부산/.test(a) ? '부산시청' : (agency || '발주기관'), code: 'busan'};
    }
    tbody.innerHTML = list.map(function (x) {
      var d = (x.posted || x.deadline || '').slice(5).replace('-', '.');
      var st = x.status || '공고';
      var open = st === '진행중' || st === '진행전' || st === '마감 전';
      var org = orgBadge(x.agency, x.region);
      return '<tr class="bidrow" data-org="' + org.code + '" data-href="' + esc(x.url) + '" tabindex="0"><td><span class="orgbadge '
        + org.cls + '">' + esc(org.label) + '</span></td><td class="bname"><a href="' + esc(x.url)
        + '" target="_blank" rel="noopener noreferrer"><strong>' + esc(x.title) + '</strong></a></td>'
        + '<td class="bprice">' + esc(x.price || '') + '</td><td class="bdate">' + esc(d) + '</td>'
        + '<td><span class="bstat' + (open ? ' pre' : '') + '">' + esc(st) + '</span></td>'
        + '<td class="bopen"><a href="' + esc(x.url) + '" target="_blank" rel="noopener noreferrer" aria-label="공고문 보기">공고문 ↗</a></td></tr>';
    }).join('');
    var pill = section.querySelector('.pill');
    if (pill) pill.textContent = stamp() + ' 기준 · 나라장터';
    var basis = document.getElementById('bidBasis');
    if (basis) basis.textContent = '나라장터 수집 스냅샷 · ' + stamp() + ' · 공고명을 누르면 공고문이 열립니다';
    if (typeof window.__kprcBusanApply === 'function') window.__kprcBusanApply();
    return;
  }

  /* 대전은 페이지 쪽 load 가 스냅샷을 다시 읽게 한다 */
  if (id === 'daejeon' && typeof window.load === 'function') {
    try {
      if (window.D) window.D = null;
    } catch (e) {}
  }
})();
