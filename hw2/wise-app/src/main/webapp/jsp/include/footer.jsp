<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<footer class="wise-footer">
    <a href="<c:url value='/auth/catalog'/>" class="wise-clean-link">
        <div class="wordmark">
            <span>WISE</span>
            <span class="wordmark-plus">+</span>
        </div>
    </a>
    <p class="wise-footer__copyright">
        © <fmt:formatDate value="${now}" pattern="yyyy"/>
        WISE. All rights reserved.
    </p>

    <div class="wise-footer__links">
        <a href="<c:url value='/auth/catalog'/>" class="wise-footer__link">Catalog</a>
        <a href="#" class="wise-footer__link">Support</a>
    </div>

</footer>