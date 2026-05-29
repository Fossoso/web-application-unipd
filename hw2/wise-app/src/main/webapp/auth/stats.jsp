<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="en" style="margin: 0; padding: 0; height: 100%;">
<head>
    <c:import url="/jsp/include/head.jsp"/>
    <title>Application Statistics</title>
</head>
<body style="margin: 0; padding: 0; display: flex; flex-direction: column; min-height: 100vh; height: 100%;">
<c:import url="/jsp/include/header.jsp"/>

<main style="flex: 1 0 auto; padding: 20px;">
    <h1>Application Statistics</h1>

    <c:if test="${not empty kpi}">
        <section>
            <h2>Key Performance Indicators</h2>
            <div style="display: flex; gap: 20px; flex-wrap: wrap;">
                <div style="border: 1px solid #ccc; padding: 15px; border-radius: 8px; min-width: 150px;">
                    <strong>Total Movies:</strong><br/>
                    <span style="font-size: 24px;"><c:out value="${kpi.total_movies}"/></span>
                </div>
                <div style="border: 1px solid #ccc; padding: 15px; border-radius: 8px; min-width: 150px;">
                    <strong>Active Users:</strong><br/>
                    <span style="font-size: 24px;"><c:out value="${kpi.active_users}"/></span>
                </div>
                <div style="border: 1px solid #ccc; padding: 15px; border-radius: 8px; min-width: 150px;">
                    <strong>Active Rents:</strong><br/>
                    <span style="font-size: 24px;"><c:out value="${kpi.active_rents}"/></span>
                </div>
                <div style="border: 1px solid #ccc; padding: 15px; border-radius: 8px; min-width: 150px;">
                    <strong>Total Rents:</strong><br/>
                    <span style="font-size: 24px;"><c:out value="${kpi.total_rents}"/></span>
                </div>
                <div style="border: 1px solid #ccc; padding: 15px; border-radius: 8px; min-width: 150px;">
                    <strong>Total Revenue:</strong><br/>
                    <span style="font-size: 24px;">€ <fmt:formatNumber value="${kpi.total_revenue}" minFractionDigits="2" maxFractionDigits="2"/></span>
                </div>
            </div>
        </section>
    </c:if>

    <div style="display: flex; gap: 40px; margin-top: 30px; flex-wrap: wrap;">
        <c:if test="${not empty rentalTrends}">
            <section style="flex: 1; min-width: 300px;">
                <h2>Rental Trends (per Month)</h2>
                <table style="width: 100%; border-collapse: collapse;">
                    <thead>
                        <tr style="background-color: #f2f2f2;">
                            <th style="border: 1px solid #ddd; padding: 8px; text-align: left;">Month</th>
                            <th style=" border: 1px solid #ddd; padding: 8px; text-align: left;">Rents</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="trend" items="${rentalTrends}">
                            <tr>
                                <td style="border: 1px solid #ddd; padding: 8px;">
                                    <fmt:formatDate value="${trend.month}" pattern="MMMM yyyy"/>
                                </td>
                                <td style="border: 1px solid #ddd; padding: 8px;"><c:out value="${trend.rents}"/></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </section>
        </c:if>

        <c:if test="${not empty mostRentedFilms}">
            <section style="flex: 1; min-width: 300px;">
                <h2>Top 10 Most Rented Films (Last 30 Days)</h2>
                <table style="width: 100%; border-collapse: collapse;">
                    <thead>
                        <tr style="background-color: #f2f2f2;">
                            <th style="border: 1px solid #ddd; padding: 8px; text-align: left;">Movie</th>
                            <th style="border: 1px solid #ddd; padding: 8px; text-align: left;">Rent Count</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="pair" items="${mostRentedFilms}">
                            <tr>
                                <td style="border: 1px solid #ddd; padding: 8px;"><c:out value="${pair.value0.title}"/></td>
                                <td style="border: 1px solid #ddd; padding: 8px;"><c:out value="${pair.value1}"/></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </section>
        </c:if>
    </div>
</main>

<%--<c:import url="/jsp/include/back-to-top.jsp"/>--%>
<%--<c:import url="/jsp/include/footer.jsp"/>--%>
<%--<c:import url="/jsp/include/foot.jsp"/>--%>

<script src="<c:url value='/js/back_to_top.js'/>"></script>

</body>
</html>
