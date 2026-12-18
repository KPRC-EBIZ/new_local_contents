/* 화면 이름(#prices)과 주소(/prices)를 서로 바꾼다.
   해시 링크와 뒤로 가기를 PC·모바일 라우터에 넘긴다. */

(function () {
  function ctx() {
    return window.__KPRC_CTX || '';
  }

  /* 화면 이름 → 주소 */
  function routeToPath(route) {
    route = String(route || 'home').replace(/^#/, '');
    if (route === 'home') return '/';
    if (route === 'prices' || route === 'analysis') return '/prices';
    if (route.indexOf('test-') === 0) return '/prices/trend/' + route.slice(5);
    if (route.indexOf('analysis-') === 0) {
      var parts = route.split('-');
      var path = '/analysis/' + (parts[1] || 'rebar');
      if (parts.length > 2) path += '/' + parts.slice(2).join('-');
      return path;
    }
    if (route === 'regional' || route === 'living' || route === 'ads' || route === 'market') return '/' + route;
    if (route === 'notice') return '/notices';
    if (route.indexOf('notice-') === 0) return '/notices/' + route.slice(7);
    if (route === 'bids') return '/bids';
    if (route.indexOf('bids-') === 0) return '/bids/' + route.slice(5);
    var branch = route.match(/^(busan|daejeon|daegu|gwangju)(?:-([a-z]+))?$/);
    if (branch) return '/branches/' + branch[1] + (branch[2] ? '/' + branch[2] : '');
    return '/';
  }

  /* 주소 → 화면 이름 */
  function pathToRoute(pathname) {
    var path = pathname || '/';
    var prefix = ctx();
    if (prefix && path.indexOf(prefix) === 0) path = path.slice(prefix.length) || '/';
    if (path.length > 1 && path.charAt(path.length - 1) === '/') path = path.slice(0, -1);
    if (path === '' || path === '/' || path === '/home') return 'home';
    if (path === '/prices') return 'prices';
    var trend = path.match(/^\/prices\/trend\/([A-Za-z0-9_-]+)$/);
    if (trend) return 'test-' + trend[1];
    if (path === '/regional' || path === '/living' || path === '/ads' || path === '/market') return path.slice(1);
    if (path === '/notices') return 'notice';
    var notice = path.match(/^\/notices\/(\d+)$/);
    if (notice) return 'notice-' + notice[1];
    if (path === '/bids') return 'bids';
    var bids = path.match(/^\/bids\/([a-z]+)$/);
    if (bids) return 'bids-' + bids[1];
    if (path === '/analysis') return 'analysis';
    var analysis = path.match(/^\/analysis\/([A-Za-z0-9_-]+)(?:\/([A-Za-z0-9_-]+))?$/);
    if (analysis) return 'analysis-' + analysis[1] + (analysis[2] ? '-' + analysis[2] : '');
    var branches = path.match(/^\/branches\/(busan|daejeon|daegu|gwangju)(?:\/([a-z]+))?$/);
    if (branches) return branches[1] + (branches[2] ? '-' + branches[2] : '');
    return 'home';
  }

  function isAppRoute(route) {
    return /^(home|prices|regional|living|ads|market|notice(-\d+)?|bids(-[a-z]+)?|analysis(-[A-Za-z0-9_-]+)*|test-[A-Za-z0-9_-]+|(busan|daejeon|daegu|gwangju)(-[a-z]+)?)$/.test(route);
  }

  window.kprcRouteToPath = routeToPath;
  window.kprcPathToRoute = pathToRoute;

  window.kprcCurrentRoute = function () {
    var hash = location.hash || '';
    if (hash.length > 1 && hash !== '#m-main' && hash !== '#app' && isAppRoute(hash.slice(1))) return hash.slice(1);
    return window.__KPRC_ROUTE || 'home';
  };

  window.kprcAdoptHash = function () {
    var hash = location.hash || '';
    if (hash.length < 2 || hash === '#m-main' || hash === '#app') return;
    if (!isAppRoute(hash.slice(1))) return;
    window.__KPRC_ROUTE = hash.slice(1);
    var url = ctx() + routeToPath(window.__KPRC_ROUTE);
    if (location.pathname !== url) history.replaceState({route: window.__KPRC_ROUTE}, '', url);
  };

  /* 화면 이동. 주소만 바꾸고 라우터를 다시 그린다 */
  window.kprcGo = function (route, replace) {
    route = String(route || 'home').replace(/^#/, '');
    if (!isAppRoute(route)) return;
    window.__KPRC_ROUTE = route;
    var url = ctx() + routeToPath(route);
    if (location.pathname !== url) {
      if (replace) history.replaceState({route: route}, '', url);
      else history.pushState({route: route}, '', url);
    }
    if (typeof window.route === 'function') window.route();
    if (typeof window.m_route === 'function') window.m_route();
  };

  /* #화면 링크를 주소 이동으로 바꾼다 */
  document.addEventListener('click', function (event) {
    if (event.defaultPrevented || event.button !== 0 || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return;
    var anchor = event.target && event.target.closest ? event.target.closest('a[href]') : null;
    if (!anchor) return;
    var href = anchor.getAttribute('href') || '';
    if (href.charAt(0) !== '#') return;
    var route = href.slice(1);
    if (!isAppRoute(route)) return;
    event.preventDefault();
    window.setTimeout(function () { window.kprcGo(route, false); }, 0);
  }, true);

  /* 뒤로 가기 */
  window.addEventListener('popstate', function () {
    window.__KPRC_ROUTE = pathToRoute(location.pathname);
    if (typeof route === 'function') window.route();
    if (typeof m_route === 'function') window.m_route();
  });
})();
