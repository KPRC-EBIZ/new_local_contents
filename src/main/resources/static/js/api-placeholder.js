/* 지회 화면에서 아직 연결되지 않은 링크를 막는다.
   클릭하면 'API 연동 전' 안내를 띄우고, 나라장터·공고 원문 링크는 그대로 연다. */

(function () {
  var RULES = [
    {key: 'material-news', selector: '#u-news .api-news-card a, #sec-news a[href^="http"]', message: '현재 API 연동 전입니다.'},
    {key: 'busan-events', selector: '#eventCards article.richcard', message: '현재 API 연동 전입니다.'},
    {key: 'busan-partner-url', selector: '#partners .pmore', message: 'URL 연동 전'},
    {key: 'daejeon-news', selector: '[data-probe]', message: '현재 API 연동 전입니다.'},
    {key: 'daejeon-live', selector: '#lc-region-news a, #lc-region-bids a', message: 'URL 연결 전'},
    {key: 'daejeon-source', selector: '.rc-data-row a, .rg-fact a, a.rg-event-source', message: 'URL 연결 전'},
    {key: 'gwangju-places', selector: '#sightgrid a, #sightgrid article, #local .sight, #local .place-card', message: '현재 API 연동 전입니다.'}
  ];

  /* 지회가 넣은 문구가 있으면 그 문구를 쓴다 */
  function messageFor(key, fallback) {
    var feed = window.__KPRC_BRANCH;
    var custom = feed && feed.messages && feed.messages[key];
    return custom || fallback;
  }

  function modal() {
    return document.getElementById('kprc-api-modal');
  }

  /* 안내 모달 */
  function showModal(message) {
    var box = modal();
    if (!box || box.classList.contains('is-open')) return;
    var title = box.querySelector('#kprc-api-modal-title');
    if (title) title.textContent = message || '현재 API 연동 전입니다.';
    box.classList.add('is-open');
    box.removeAttribute('hidden');
    var button = box.querySelector('[data-api-close]');
    if (button) button.focus();
  }

  function hideModal() {
    var box = modal();
    if (!box) return;
    box.classList.remove('is-open');
    box.setAttribute('hidden', '');
  }

  /* 미연동 요소에 표시를 붙인다 */
  function mark(root) {
    var scope = root || document;
    RULES.forEach(function (rule) {
      scope.querySelectorAll(rule.selector).forEach(function (el) {
        if (el.closest('.filterbar, nav, [role="tablist"]')) return;
        el.setAttribute('data-kprc-pending', rule.key);
        el.setAttribute('data-kprc-message', messageFor(rule.key, rule.message));
      });
    });
  }

  /* 미연동 링크 클릭을 가로챈다 */
  document.addEventListener('click', function (event) {
    var close = event.target && event.target.closest ? event.target.closest('[data-api-close]') : null;
    if (close && modal() && modal().contains(close)) {
      event.preventDefault();
      hideModal();
      return;
    }
    var pending = event.target && event.target.closest ? event.target.closest('[data-kprc-pending],[data-url-pending]') : null;
    if (!pending) return;
    if (pending.closest('.filterbar, nav, [role="tablist"]')) return;
    // 나라장터·공고 원문 링크는 실제 이동 허용
    if (event.target.closest && event.target.closest('a.bid-doc-btn, a.bid-title-link, a.bdoc, #bid-rows a[href^="http"], #bidRows a[href^="http"]')) return;
    if (event.target.closest && event.target.closest('a.credit')) return;
    event.preventDefault();
    event.stopPropagation();
    var message = pending.getAttribute('data-kprc-message');
    if (!message && pending.hasAttribute('data-url-pending')) {
      message = messageFor(pending.getAttribute('data-url-pending'), 'URL 연결 전');
    }
    showModal(message);
  }, true);

  document.addEventListener('keydown', function (event) {
    if (event.key === 'Escape') hideModal();
  });

  window.kprcMarkApiPending = mark;
  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', function () { mark(document); });
  } else {
    mark(document);
  }
  if (window.MutationObserver) {
    var observer = new MutationObserver(function () { mark(document); });
    var start = function () {
      if (document.body) observer.observe(document.body, {childList: true, subtree: true});
    };
    if (document.body) start();
    else document.addEventListener('DOMContentLoaded', start);
  }
})();
