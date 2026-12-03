<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<title>페이지를 찾을 수 없습니다</title>
</head>
<body>
<p>요청하신 페이지를 표시할 수 없습니다. (<c:out value="${status}"/>)</p>
<p><a href="<c:url value='/'/>">홈으로 이동</a></p>
</body>
</html>
