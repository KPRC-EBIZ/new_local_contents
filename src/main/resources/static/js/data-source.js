(function () {
  var incoming = window.__KPRC_FEED || {};
  function list(name) {
    return Array.isArray(incoming[name]) ? incoming[name] : [];
  }
  function obj(name) {
    var value = incoming[name];
    return value && typeof value === 'object' && !Array.isArray(value) ? value : {};
  }
  window.__KPRC_FEED = {
    dbStatus: incoming.dbStatus || 'NOT_CONNECTED',
    dbMessage: incoming.dbMessage || 'DB 연동 전',
    notices: list('notices'),
    localNoticesReceived: incoming.localNoticesReceived === true,
    cards: list('cards'),
    localCards: list('localCards'),
    localCardsReceived: incoming.localCardsReceived === true,
    posterCards: list('posterCards'),
    posters: obj('posters'),
    items: list('items'),
    living: list('living'),
    mats2: list('mats2'),
    bids: list('bids'),
    market: list('market'),
    ads: list('ads'),
    sample: list('sample'),
    sampleMonths: list('sampleMonths'),
    catalog: list('catalog'),
    research: obj('research'),
    materialNews: obj('materialNews'),
    materialPhotos: obj('materialPhotos')
  };
  window.kprcDbMessage = function () {
    return window.__KPRC_FEED.dbMessage;
  };
  window.kprcDbPending = function () {
    return '<p class="kprc-db-pending" role="status">' + window.kprcDbMessage() + '</p>';
  };
  window.kprcAreaStatus = window.kprcAreaStatus || {};
  window.kprcPricePending = function () {
    return window.__KPRC_FEED.dbStatus !== 'OK';
  };
  window.kprcDbNote = function (area) {
    var status = window.kprcAreaStatus[area] || window.__KPRC_FEED.dbStatus;
    if (area !== 'prices' || status === 'OK') return '';
    return '<p class="kprc-db-pending" role="status">' + window.kprcDbMessage() + '</p>';
  };
  window.kprcApiPending = function (area) {
    return window.kprcAreaStatus[area] === 'OK' ? '' : '<p class="kprc-db-pending" role="status">API 연동 전</p>';
  };
  var style = document.createElement('style');
  style.textContent = '.kprc-db-pending{margin:14px 0;color:#3d4c5a;font-size:14px;font-weight:700;line-height:1.5}';
  document.head.appendChild(style);
})();
