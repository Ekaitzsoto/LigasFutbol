<jsp:include page="/WEB-INF/jsp/comun/base_inicio.jsp">
    <jsp:param name="tituloPagina" value="${panel.nombre} · Ligas de fútbol"/>
</jsp:include>

<jsp:include page="/WEB-INF/jsp/comun/breadcrumb.jsp">
    <jsp:param name="breadcrumb" value="/|Inicio"/>
    <jsp:param name="breadcrumb" value="/mi-area|Mi área"/>
    <jsp:param name="breadcrumb" value="${rutaEquipo}|Gestión de equipo"/>
</jsp:include>

<h1 class="fw-bold text-break"><c:out value="${panel.nombre}"/></h1>
<p class="mt-2 fg-2"><c:out value="${panel.torneo}"/></p>

<c:if test="${not empty confirmacion}">
    <p role="status" class="alert theme-success mt-4"><c:out value="${confirmacion}"/></p>
</c:if>
<c:if test="${not empty errorPanel}">
    <p role="alert" class="alert theme-danger mt-4"><c:out value="${errorPanel}"/></p>
</c:if>

<c:set var="plantilla" value="${vista eq 'fichas' or vista eq 'capitan'}"/>
<nav class="nav nav-tabs mt-5" aria-label="Gestión de equipo">
    <a class="nav-link ${plantilla ? '' : 'active'}" aria-current="${plantilla ? 'false' : 'true'}"
       href="<c:url value='${rutaEquipo}'/>">Partidos</a>
    <a class="nav-link ${plantilla ? 'active' : ''}" aria-current="${plantilla ? 'true' : 'false'}"
       href="<c:url value='${rutaEquipo}?vista=fichas'/>">Plantilla</a>
</nav>

<c:set var="secciones" value="${plantilla ? ['fichas', 'capitan'] : ['proximos', 'jugados']}"/>
<c:set var="titulos" value="${{'fichas': 'Lista de fichas', 'capitan': 'Selector de capitán',
        'proximos': 'Próximos', 'jugados': 'Jugados'}}"/>
<nav class="nav nav-pills gap-2 mt-4" aria-label="${plantilla ? 'Plantilla' : 'Partidos'}">
    <c:forEach var="seccion" items="${secciones}">
        <a class="nav-link ${vista eq seccion ? 'active' : ''}" aria-current="${vista eq seccion ? 'page' : 'false'}"
           href="<c:url value='${rutaEquipo}?vista=${seccion}'/>"><c:out value="${titulos[seccion]}"/></a>
    </c:forEach>
</nav>

<section class="mt-4" aria-label="<c:out value='${titulos[vista]}'/>">
    <c:choose>
        <c:when test="${vista eq 'fichas'}"><jsp:include page="equipo_fichas.jsp"/></c:when>
        <c:when test="${vista eq 'capitan'}"><jsp:include page="equipo_capitan.jsp"/></c:when>
        <c:otherwise>
            <jsp:include page="equipo_partidos.jsp">
                <jsp:param name="jugados" value="${vista eq 'jugados'}"/>
            </jsp:include>
        </c:otherwise>
    </c:choose>
</section>

<jsp:include page="/WEB-INF/jsp/comun/base_fin.jsp"/>
