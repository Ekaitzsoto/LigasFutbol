<jsp:include page="/WEB-INF/jsp/comun/base_inicio.jsp">
    <jsp:param name="tituloPagina" value="Mi área · Ligas de fútbol"/>
</jsp:include>

<jsp:include page="/WEB-INF/jsp/comun/breadcrumb.jsp">
    <jsp:param name="breadcrumb" value="/|Inicio"/>
    <jsp:param name="breadcrumb" value="/mi-area|Mi área"/>
</jsp:include>

<h1 class="mb-5 fw-bold">Mi área</h1>
<c:if test="${puedeCrearTorneo}">
    <a href="<c:url value='/torneo/nuevo'/>" class="btn-solid theme-success btn-lg mb-5">Crear torneo</a>
</c:if>

<c:choose>
    <c:when test="${empty accesos}">
        <p class="card p-5 fg-2">Tu cuenta todavía no tiene accesos asignados.</p>
    </c:when>
    <c:otherwise>
        <ul class="row g-4 list-unstyled">
            <c:forEach var="acceso" items="${accesos}">
                <li class="col-12 sm:col-6">
                    <a href="<c:url value='${acceso.ruta}'/>" class="list-group-item list-group-item-action border rounded p-5 bg-body d-block text-decoration-none">
                        <span class="d-block fw-semibold"><c:out value="${acceso.titulo}"/></span>
                        <span class="d-block small fg-2 text-break"><c:out value="${acceso.ambito}"/></span>
                    </a>
                </li>
            </c:forEach>
        </ul>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/jsp/comun/base_fin.jsp"/>
