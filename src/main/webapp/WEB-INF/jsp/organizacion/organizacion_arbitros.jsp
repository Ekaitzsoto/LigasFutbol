<section class="mt-5" aria-labelledby="arbitros-torneo">
    <fieldset class="border rounded p-4">
        <legend id="arbitros-torneo" class="float-none w-auto px-2 fw-semibold">Árbitros del torneo</legend>
        <form action="<c:url value='${panel.acceso.ruta}/arbitros'/>" method="post" class="mt-4 d-flex flex-column align-items-start gap-4">
            <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
            <label>
                <span class="form-label">Correo de una cuenta existente</span>
                <input name="correo" type="email" maxlength="254" required class="form-control">
            </label>
            <button type="submit" class="btn-solid theme-success btn-lg">Vincular árbitro</button>
        </form>
        <details class="mt-5">
            <summary class="fw-semibold">Crear cuenta de árbitro</summary>
            <form action="<c:url value='${panel.acceso.ruta}/arbitros'/>" method="post" class="mt-4 d-flex flex-column align-items-start gap-4">
                <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                <jsp:include page="../comun/campos_cuenta.jsp"/>
                <button type="submit" class="btn-solid theme-success btn-lg">Crear y vincular árbitro</button>
            </form>
        </details>
        <c:if test="${not empty panel.arbitros}">
            <ul class="list-group mt-4">
                <c:forEach var="arbitro" items="${panel.arbitros}">
                    <li class="list-group-item d-flex flex-wrap justify-content-between align-items-center gap-2">
                        <div class="text-break">
                            <span class="d-block fw-semibold"><c:out value="${arbitro.nombre}"/></span>
                            <span class="small fg-2"><c:out value="${arbitro.correo}"/>
                                <c:if test="${not arbitro.activo}"> · Cuenta inactiva</c:if>
                            </span>
                        </div>
                        <form action="<c:url value='${panel.acceso.ruta}/arbitros/${arbitro.id}/quitar'/>" method="post">
                            <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                            <button type="submit" class="btn-outline theme-danger"
                                    aria-label="Quitar a <c:out value='${arbitro.nombre}'/> del torneo">Quitar</button>
                        </form>
                    </li>
                </c:forEach>
            </ul>
            <p class="small fg-2 mt-3 mb-0">Al quitar un árbitro, sus partidos de este torneo quedan sin designar.</p>
        </c:if>
    </fieldset>
</section>
