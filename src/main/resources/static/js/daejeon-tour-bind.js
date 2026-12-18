/**
 * TourAPI 스냅샷(__KPRC_DAEJEON_TOUR__)을 지역정보 records에 반영.
 * 관광·문화 목업을 제거하고 실데이터로 교체한다.
 */
(function () {
  'use strict';

  function tourSnap() {
    return window.__KPRC_DAEJEON_TOUR__ || null;
  }

  /* 관광지 한 곳을 지역정보 레코드로 */
  function placeRecord(x) {
    return {
      id: x.id,
      region: x.region,
      district: x.district || x.region || '',
      cat: '관광·문화',
      title: x.title,
      sub: x.category || x.type || '관광지',
      intro: x.overview || ((x.address ? x.address + ' · ' : '') + '한국관광공사 관광정보에서 수집한 장소입니다.'),
      facts: [x.address ? '주소: ' + x.address : '', x.tel ? '문의: ' + x.tel : ''].filter(Boolean),
      url: x.url || '',
      image: x.image || '',
      imageCredit: x.imageLicense ? '사진: 한국관광공사 (' + x.imageLicense + ')' : '',
      source: x.source || '한국관광공사 관광정보(공공데이터포털)',
      events: [],
      sections: []
    };
  }

  /* 축제 한 건을 지역정보 레코드로 */
  function festRecord(x) {
    var start = x.startDate || '';
    var end = x.endDate || start;
    return {
      id: x.id,
      region: x.region,
      district: x.district || x.region || '',
      cat: '전시·행사',
      title: x.title,
      sub: (x.venue || x.address || '축제·행사') + (start ? ' · ' + start + (end && end !== start ? ' ~ ' + end : '') : ''),
      intro: x.overview || '한국관광공사 관광정보에서 수집한 축제·행사입니다.',
      facts: [x.address ? '장소: ' + x.address : '', start ? '기간: ' + start + (end && end !== start ? ' ~ ' + end : '') : ''].filter(Boolean),
      url: x.url || '',
      image: x.image || '',
      imageCredit: x.imageLicense ? '사진: 한국관광공사 (' + x.imageLicense + ')' : '',
      source: x.source || '한국관광공사 관광정보(공공데이터포털)',
      events: start ? [[start, end || start, x.title, x.venue || x.address || '']] : [],
      eventSources: start
        ? [{
            id: x.id,
            title: x.title,
            startDate: start,
            endDate: end || start,
            venue: x.venue || x.address || '',
            url: x.url || '',
            region: x.region,
            source: '한국관광공사 관광정보',
            sourceId: 'tourfest',
            collectedAt: (tourSnap() && tourSnap().updatedAt) || ''
          }]
        : [],
      sections: []
    };
  }

  /* 기존 관광·문화 목업을 빼고 수집 결과를 넣는다 */
  function mergeIntoArray(list) {
    var T = tourSnap();
    if (!T || !list || !list.splice) return false;
    var places = Array.isArray(T.places) ? T.places : [];
    var fests = Array.isArray(T.festivals) ? T.festivals : [];
    if (!places.length && !fests.length) return false;

    for (var i = list.length - 1; i >= 0; i--) {
      if (list[i] && list[i].cat === '관광·문화') list.splice(i, 1);
    }
    // 이전에 붙인 Tour 축제만 제거(DCC/OSCO 등은 유지)
    for (var j = list.length - 1; j >= 0; j--) {
      var id = list[j] && list[j].id;
      if (id && String(id).indexOf('tourfest-') === 0) list.splice(j, 1);
    }

    places.forEach(function (p) {
      if (p && p.title && p.region) list.push(placeRecord(p));
    });
    fests.forEach(function (f) {
      if (f && f.title && f.region) list.push(festRecord(f));
    });
    return true;
  }

  /** regional-live: records / originalRecords 갱신 훅 */
  window.kprcApplyDaejeonTour = function (records, originalRecords) {
    if (!mergeIntoArray(records)) return false;
    if (originalRecords && originalRecords.splice) {
      originalRecords.splice(0, originalRecords.length);
      records.forEach(function (r) {
        originalRecords.push(Object.assign({}, r));
      });
    }
    return true;
  };

  /** dj-region-explorer / __KPRC_INITIAL__ sources 보강 */
  window.kprcInjectTourSources = function () {
    var T = tourSnap();
    if (!T) return;
    var places = Array.isArray(T.places) ? T.places : [];
    var fests = Array.isArray(T.festivals) ? T.festivals : [];
    if (!places.length && !fests.length) return;

    window.__KPRC_INITIAL__ = window.__KPRC_INITIAL__ || {};
    var data = (window.__KPRC_INITIAL__.data = window.__KPRC_INITIAL__.data || {});
    var sources = (data.sources = Array.isArray(data.sources) ? data.sources : []);

    sources = sources.filter(function (s) {
      return s && s.id !== 'kprc-tourapi' && s.id !== 'kprc-tourfest';
    });
    if (places.length) {
      sources.push({
        id: 'kprc-tourapi',
        kind: 'tour',
        name: '한국관광공사 관광정보',
        credit: '자료: 한국관광공사 관광정보(공공데이터포털)',
        updatedAt: T.updatedAt,
        items: places.map(function (x) {
          return {
            id: x.id,
            title: x.title,
            region: x.region,
            district: x.district || '',
            category: x.category || x.type || '관광지',
            overview: x.overview || '',
            address: x.address || '',
            tel: x.tel || '',
            url: x.url || '',
            image: x.image || '',
            imageLicense: x.imageLicense || ''
          };
        })
      });
    }
    if (fests.length) {
      sources.push({
        id: 'kprc-tourfest',
        kind: 'events',
        name: '한국관광공사 축제·행사',
        credit: '자료: 한국관광공사 관광정보(공공데이터포털)',
        updatedAt: T.updatedAt,
        items: fests.map(function (x) {
          return {
            id: x.id,
            title: x.title,
            region: x.region,
            district: x.district || '',
            startDate: x.startDate,
            endDate: x.endDate || x.startDate,
            venue: x.venue || x.address || '',
            summary: x.overview || '',
            url: x.url || '',
            image: x.image || '',
            imageLicense: x.imageLicense || ''
          };
        })
      });
    }
    data.sources = sources;
  };

  // 호출은 지역정보 스크립트에서 (HTML의 __KPRC_INITIAL__ 덮어쓰기 이후)
})();
