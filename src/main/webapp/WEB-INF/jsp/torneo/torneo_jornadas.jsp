<c:set var="division" value="${detalle.divisiones[param.indiceDivision]}"/>

<fieldset id="jornadas-${division.nivel}" class="border rounded p-4 mt-5">
    <legend class="float-none w-auto px-2 fw-semibold">Jornadas</legend>

    <c:choose>
        <c:when test="${empty division.jornadas}">
            <p class="fg-2 mb-0">Todavía no hay jornadas disponibles para esta división.</p>
        </c:when>
        <c:otherwise>
            <nav aria-label="Seleccionar jornada">
                <ul class="pagination flex-wrap mb-4">
                    <c:forEach var="jornada" items="${division.jornadas}">
                        <c:choose>
                            <c:when test="${jornada eq division.jornadaActiva}">
                                <li class="page-item active">
                                    <span class="page-link" aria-current="page" aria-label="Jornada ${jornada}">${jornada}</span>
                                </li>
                            </c:when>
                            <c:otherwise>
                                <c:url var="rutaJornada" value="/torneo/${detalle.id}">
                                    <c:param name="division" value="${division.nivel}"/>
                                    <c:param name="jornada" value="${jornada}"/>
                                </c:url>
                                <li class="page-item">
                                    <a class="page-link" href="${rutaJornada}#jornadas-${division.nivel}" aria-label="Jornada ${jornada}">${jornada}</a>
                                </li>
                            </c:otherwise>
                        </c:choose>
                    </c:forEach>
                </ul>
            </nav>

            <h2 class="h5 mb-3">Jornada ${division.jornadaActiva}</h2>
            <c:choose>
                <c:when test="${empty division.partidos}">
                    <p class="fg-2 mb-0">Esta jornada no tiene partidos en esta división.</p>
                </c:when>
                <c:otherwise>
                    <ul class="list-group">
                        <c:forEach var="partido" items="${division.partidos}">
                            <li class="list-group-item">
                                <div class="d-flex justify-content-between align-items-start gap-2 fg-2">
                                    <small class="text-capitalize"><c:out value="${partido.campo}"/></small>
                                    <small class="text-center">
                                        <c:choose>
                                            <c:when test="${not empty partido.fechaIso}">
                                                <time datetime="${partido.fechaIso}"><c:out value="${partido.horario}"/></time>
                                            </c:when>
                                            <c:otherwise><c:out value="${partido.horario}"/></c:otherwise>
                                        </c:choose>
                                    </small>
                                </div>
                                <div class="d-grid gap-2 align-items-center text-center my-3"
                                     style="grid-template-columns: minmax(0, 1fr) auto minmax(0, 1fr)">
                                    <span class="fw-semibold text-break"><c:out value="${partido.local}"/></span>
                                    <span class="fw-bold text-nowrap border rounded px-2 py-1 bg-1">
                                        <c:choose>
                                            <c:when test="${empty partido.marcador}"><span aria-label="Resultado pendiente">- - -</span></c:when>
                                            <c:otherwise><c:out value="${partido.marcador}"/></c:otherwise>
                                        </c:choose>
                                    </span>
                                    <span class="fw-semibold text-break"><c:out value="${partido.visitante}"/></span>
                                </div>
                                <div class="d-flex justify-content-center align-items-center gap-2 fg-2">
                                    <small class="text-capitalize"><i class="bi bi-mortarboard"></i> <c:out value="${partido.arbitro}"/></small>
                                </div>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </c:otherwise>
    </c:choose>
</fieldset>
