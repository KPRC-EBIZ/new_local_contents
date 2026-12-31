<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover">
<title>한국물가협회 로컬컨텐츠 통합 홈페이지</title>
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=IBM+Plex+Sans+KR:wght@400;500;600;700&amp;display=swap" rel="stylesheet">
<link rel="stylesheet" href="<c:url value='/css/app-01.css'/>">
<link rel="stylesheet" href="<c:url value='/css/app-02.css'/>">
<link rel="stylesheet" href="<c:url value='/css/app-03.css'/>">
<link rel="stylesheet" href="<c:url value='/css/app-04.css'/>">
<link rel="stylesheet" href="<c:url value='/css/app-design.css'/>">
<link rel="stylesheet" href="<c:url value='/css/market-card-frame.css'/>">
</head>
<body>
<jsp:include page="layout/original-body.jsp"/>
<jsp:include page="common/api-placeholder-modal.jsp"/>
<script>
window.__KPRC_CTX = '${pageContext.request.contextPath}';
window.__KPRC_ROUTE = '<c:out value="${route}"/>';
window.__KPRC_FEED = ${screenFeedJson};
</script>
<script src="<c:url value='/js/data-source.js'/>"></script>
<script src="<c:url value='/js/route-bridge.js'/>"></script>
<script src="<c:url value='/js/app-05.js'/>"></script>
<script src="<c:url value='/js/app-06.js'/>"></script>
<script src="<c:url value='/js/app-07.js'/>"></script>
<script src="<c:url value='/js/app-08.js'/>"></script>
<script src="<c:url value='/js/app-09.js'/>"></script>
<script src="<c:url value='/js/app-10.js'/>"></script>
<script src="<c:url value='/js/app-posters-extra.js'/>"></script>
<script src="<c:url value='/js/app-11.js'/>"></script>
<script src="<c:url value='/js/app-12.js'/>"></script>
<script src="<c:url value='/js/app-13.js'/>"></script>
<script src="<c:url value='/js/app-14.js'/>"></script>
<script src="<c:url value='/js/app-15.js'/>"></script>
<script src="<c:url value='/js/app-16.js'/>"></script>
<script src="<c:url value='/js/app-17.js'/>"></script>
<script src="<c:url value='/js/market-card-frame.js'/>"></script>
<script src="<c:url value='/js/app-18.js'/>"></script>
<script src="<c:url value='/js/app-19.js'/>"></script>
<script src="<c:url value='/js/api-placeholder.js'/>"></script>
</body>
</html>
