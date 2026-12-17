function bindBusanNews() {
  var data = window.__KPRC_BUSAN_NEWS__;
  var box = document.getElementById('busan-news');
  if (!data || !data.items || !data.items.length || !box) return;
  box.textContent = '';
  data.items.forEach(function (item) {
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
}
if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', bindBusanNews);
else bindBusanNews();
