<jsp:include page="/WEB-INF/jsp/comun/base_inicio.jsp">
    <jsp:param name="tituloPagina" value="${detalle.nombre} · Ligas de fútbol"/>
</jsp:include>

<h1 class="fw-bold text-break"><c:out value="${detalle.nombre}"/></h1>
<c:if test="${not empty detalle.fase}">
    <p class="fg-2"><c:out value="${detalle.fase}"/></p>
</c:if>

<c:choose>
    <c:when test="${empty detalle.divisiones}">
        <p class="fg-2 mt-5">Todavía no hay divisiones configuradas para este torneo.</p>
    </c:when>
    <c:otherwise>
        <div class="nav nav-tabs flex-nowrap overflow-x-auto mt-5" role="tablist" aria-label="Divisiones del torneo">
            <c:forEach var="division" items="${detalle.divisiones}">
                <c:set var="activa" value="${division.nivel eq detalle.divisionActiva}"/>
                <button id="tab-division-${division.nivel}" type="button" role="tab" data-bs-toggle="tab"
                        class="nav-link flex-shrink-0 text-nowrap ${activa ? 'active' : ''}"
                        data-bs-target="#panel-division-${division.nivel}" aria-controls="panel-division-${division.nivel}"
                        aria-selected="${activa}" tabindex="${activa ? '0' : '-1'}">
                    <c:out value="${division.nombre}"/>
                </button>
            </c:forEach>
        </div>

        <div class="tab-content">
            <c:forEach var="division" items="${detalle.divisiones}" varStatus="estado">
                <div id="panel-division-${division.nivel}" role="tabpanel"
                     aria-labelledby="tab-division-${division.nivel}" tabindex="0"
                     class="tab-pane tab-pane-instant ${division.nivel eq detalle.divisionActiva ? 'show active' : ''}">
                    <div class="nav nav-tabs mt-4" role="tablist" aria-label="Detalle de la división">
                        <button id="tab-clasificacion-${division.nivel}" type="button" class="nav-link active" role="tab"
                                data-bs-toggle="tab" data-bs-target="#panel-clasificacion-${division.nivel}"
                                aria-controls="panel-clasificacion-${division.nivel}" aria-selected="true">Clasificación</button>
                    </div>
                    <div class="tab-content">
                        <div id="panel-clasificacion-${division.nivel}" class="tab-pane tab-pane-instant show active"
                             role="tabpanel" aria-labelledby="tab-clasificacion-${division.nivel}" tabindex="0">
                            <jsp:include page="torneo_clasificacion.jsp">
                                <jsp:param name="indiceDivision" value="${estado.index}"/>
                            </jsp:include>
                            <jsp:include page="torneo_jornadas.jsp">
                                <jsp:param name="indiceDivision" value="${estado.index}"/>
                            </jsp:include>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/jsp/comun/base_fin.jsp"/>
