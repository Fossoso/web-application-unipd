<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<footer style="flex-shrink: 0; text-align: center;">
    <jsp:useBean id="now" class="java.util.Date"/>
    <p>© Copyright WISE <fmt:formatDate value="${now}" pattern="yyyy"/>. All rights reserved</p>
</footer>
