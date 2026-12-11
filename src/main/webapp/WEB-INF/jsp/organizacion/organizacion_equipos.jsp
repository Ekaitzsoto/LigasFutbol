<section class="mt-5" aria-labelledby="equipos-torneo">
    <fieldset class="border rounded p-4">
        <legend id="equipos-torneo" class="float-none w-auto px-2 fw-semibold">Equipos inscritos</legend>
        <p class="mt-1 small fg-2">${fn:length(panel.equipos)} de ${panel.cupo} plazas ocupadas</p>
        <c:if test="${panel.admiteEquipos}">
            <form action="<c:url value='${panel.acceso.ruta}/equipos'/>" method="post" class="mt-4 d-flex flex-column align-items-start gap-4">
                <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                <label class="d-block w-100">
                    <span class="form-label">Nombre del equipo</span>
                    <input name="nombre" value="<c:out value='${nombreEquipo}'/>" required maxlength="120"
                    class="form-control">
                </label>
                <fieldset class="border rounded bg-1 p-4 w-100">
                    <legend class="float-none w-auto px-2 fw-semibold">Cuenta del responsable de equipo</legend>
                    <jsp:include page="../comun/campos_cuenta.jsp"/>
                </fieldset>
                <button class="btn-solid theme-success btn-lg" type="submit">Añadir equipo</button>
            </form>
        </c:if>
        <c:if test="${not empty panel.equipos}">
            <ul class="list-group mt-4">
                <c:forEach var="equipo" items="${panel.equipos}">
                    <li class="list-group-item d-flex align-items-center justify-content-between gap-2">
                        <span class="text-break"><c:out value="${equipo.nombre}"/></span>
                        <c:if test="${panel.admiteEliminarEquipos}">
                            <form action="<c:url value='${panel.acceso.ruta}/equipos/${equipo.id}/eliminar'/>" method="post" class="flex-shrink-0">
                                <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                                <button type="submit" aria-label="Eliminar <c:out value='${equipo.nombre}'/>"
                                    class="btn-text theme-danger btn-lg">
                                    <span aria-hidden="true">×</span>
                                </button>
                            </form>
                        </c:if>
                    </li>
                </c:forEach>
            </ul>
        </c:if>
        <c:if test="${panel.admiteEliminarEquipos}">
            <form action="<c:url value='${panel.acceso.ruta}/inscripciones/cerrar'/>" method="post" class="mt-4">
                <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                <c:choose>
                    <c:when test="${panel.admiteCierreInscripciones}">
                        <p>Al cerrar las inscripciones, las plazas libres se cubrirán con descansos.</p>
                    </c:when>
                    <c:otherwise>
                        <p>Para cerrar las inscripciones se necesitan al menos dos equipos y un grupo con capacidad para enfrentarlos.</p>
                    </c:otherwise>
                </c:choose>
                <button type="submit" class="btn-outline theme-success btn-lg"
                        ${panel.admiteCierreInscripciones ? '' : 'disabled'}>Cerrar inscripciones</button>
            </form>
        </c:if>
    </fieldset>
</section>
