/* 지회 화면에서 API·DB 가 아직 없을 때의 표시.
   부산 입찰표와 대전·대구 회원 비율을 '연동 전' 상태로 둔다. */

(function () {
  var feed = window.__KPRC_BRANCH;
  if (!feed) return;

  /* 부산 입찰표 */
  var table = document.querySelector('#bids table.bidlist tbody');
  if (table && feed.busanBids && feed.busanBids.status !== 'OK' && Array.isArray(feed.busanBids.items)) {
    table.innerHTML = feed.busanBids.items.map(function (item) {
      return '<tr><td>' + item.date + '</td><td><strong>' + item.title + '</strong></td><td>' + item.amount + '원</td><td><span class="status">' + item.state + '</span></td></tr>';
    }).join('');
    var pill = document.querySelector('#bids .pill');
    if (pill) pill.textContent = 'API 연동 전';
    var note = document.querySelector('#bids p.note');
    if (note && note.textContent.indexOf('API 연동 전') < 0) {
      note.textContent = 'API 연동 전 · ' + note.textContent.replace('2026년 11월 9일', 'API 연동 전');
    }
  }

  /* 대전 광고·구독 비율 */
  document.querySelectorAll('.kprc-mix-card').forEach(function (card) {
    var title = card.querySelector('h4');
    if (!title || !feed.stats) return;
    var key = title.textContent.indexOf('광고') >= 0 ? 'daejeon-ad' : (title.textContent.indexOf('구독') >= 0 ? 'daejeon-member' : '');
    var series = feed.stats[key];
    if (!series || series.status === 'OK') return;
    card.querySelectorAll('.kprc-mix-row strong').forEach(function (el) { el.textContent = '0%'; });
    var donut = card.querySelector('.kprc-mix-donut');
    if (donut) donut.style.background = '#d9e3df';
    var center = card.querySelector('.kprc-mix-center');
    if (center) center.innerHTML = '<strong>0<span>%</span></strong><small>DB 연동 전</small>';
    var highlight = card.querySelector('.kprc-mix-highlight strong');
    if (highlight) highlight.innerHTML = '0<small>%</small>';
    var chart = card.querySelector('.kprc-mix-chart');
    if (chart) chart.setAttribute('aria-label', 'DB 연동 전. ' + (chart.getAttribute('aria-label') || ''));
  });

  /* 대구 광고·구독 차트 문구 */
  ['chart-ad', 'chart-sub'].forEach(function (id) {
    var note = document.querySelector('#' + id + ' .note');
    var key = id === 'chart-ad' ? 'daegu-ad' : 'daegu-member';
    if (note && feed.stats && feed.stats[key] && feed.stats[key].status !== 'OK') note.textContent = 'DB 연동 전';
  });
})();
