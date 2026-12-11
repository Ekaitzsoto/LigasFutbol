<section class="mt-5" aria-labelledby="grupos-fase">
    <fieldset class="border rounded p-4">
        <legend id="grupos-fase" class="float-none w-auto px-2 fw-semibold">Grupos de la primera fase</legend>
        <c:choose>
            <c:when test="${not empty panel.grupos}">
                <div class="row g-4 mt-2">
                    <c:forEach var="grupo" items="${panel.grupos}">
                        <div class="col-12 sm:col-6 lg:col-4">
                            <div class="card h-100 overflow-hidden">
                                <h3 class="h5 mb-0 px-4 py-3 bg-1">Grupo <c:out value="${grupo.letra}"/></h3>
                                <ul class="list-group list-group-flush">
                                    <c:forEach var="equipo" items="${grupo.equipos}">
                                        <li class="list-group-item text-break"><c:out value="${equipo}"/></li>
                                    </c:forEach>
                                </ul>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:when>
            <c:when test="${panel.admiteSorteo}">
                <p class="mt-2 fg-2">El sorteo reparte los equipos en ${panel.numeroGrupos} ${panel.numeroGrupos eq 1 ? 'grupo' : 'grupos'}. Las plazas sin equipo figurarán como «Descanso».</p>
                <form action="<c:url value='${panel.acceso.ruta}/grupos'/>" method="post" class="mt-4">
                    <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                    <button type="submit" class="btn-solid theme-success btn-lg">Generar grupos</button>
                </form>
            </c:when>
            <c:otherwise>
                <p class="mt-2 fg-2">El sorteo está disponible durante la preparación de la primera fase.</p>
            </c:otherwise>
        </c:choose>
    </fieldset>
</section>
