/* 부산 지회 지역뉴스.
   __KPRC_BUSAN_NEWS__ 를 5건씩 보여주고 페이지를 넘긴다. */

function bindBusanNews() {
  var data = window.__KPRC_BUSAN_NEWS__;
  var box = document.getElementById('busan-news');
  if (!data || !data.items || !data.items.length || !box) return;
  var items = data.items;
  var w = window.kprcBidPages(items.length, Number(box.dataset.page) || 0, 5);
  box.dataset.page = String(w.page);
  box.textContent = '';
  items.slice(w.start, w.end).forEach(function (item) {
    var a = document.createElement('a');
    a.className = 'news';
    a.href = item.url || '#';
    a.target = '_blank';
    a.rel = 'noopener noreferrer';
    var cat = document.createElement('span');
    cat.className = 'ncat';
    cat.textContent = item.query || '뉴스';
    var body = document.createElement('div');
    var title = document.createElement('strong');
    title.textContent = item.title || '';
    var when = document.createElement('small');
    when.textContent = item.published || '';
    body.appendChild(title);
    body.appendChild(when);
    a.appendChild(cat);
    a.appendChild(body);
    box.appendChild(a);
  });
  var nav = document.getElementById('kprc-news-pager');
  if (!nav) {
    nav = document.createElement('div');
    nav.id = 'kprc-news-pager';
    box.after(nav);
  }
  nav.innerHTML = window.kprcBidPager(w);
  var pager = nav.querySelector('.lp-pager');
  if (pager) pager.onclick = function (e) {
    var b = e.target.closest('button');
    if (!b || b.disabled) return;
    box.dataset.page = String(window.kprcBidTurn(b.dataset.kprcPage, w));
    bindBusanNews();
  };
}
if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', bindBusanNews);
else bindBusanNews();
