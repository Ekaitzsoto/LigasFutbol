<jsp:include page="/WEB-INF/jsp/comun/base_inicio.jsp">
    <jsp:param name="tituloPagina" value="Ligas de fútbol"/>
</jsp:include>

<h1 class="mb-5 fw-bold">Torneos</h1>
<c:choose>
    <c:when test="${empty torneos}">
        <p class="card p-5 fg-2">Todavía no hay torneos registrados.</p>
    </c:when>
    <c:otherwise>
        <ul class="list-group">
            <c:forEach var="torneo" items="${torneos}">
                <li class="list-group-item p-0">
                    <a href="<c:url value='/torneo/${torneo.id}'/>" class="list-group-item-action d-block px-4 py-4 fw-semibold text-break">
                        <c:out value="${torneo.nombre}"/>
                    </a>
                </li>
            </c:forEach>
        </ul>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/jsp/comun/base_fin.jsp"/>
