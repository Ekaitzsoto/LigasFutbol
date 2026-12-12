<c:if test="${panel.maximoFichas gt 0}">
    <p class="fg-2">${fn:length(panel.fichas)} de ${panel.maximoFichas} fichas</p>
</c:if>
<c:if test="${panel.editable and fn:length(panel.fichas) lt panel.maximoFichas}">
    <form action="<c:url value='${rutaEquipo}/fichas'/>" method="post" class="mb-5">
        <jsp:include page="equipo_campos_formulario.jsp"/>
        <fieldset class="border rounded p-4">
            <legend class="float-none w-auto px-2 fw-semibold">Añadir jugador</legend>
            <div class="row g-3">
                <label class="col-12 md:col-6">
                    <span class="form-label">DNI</span>
                    <input name="dni" class="form-control" maxlength="20" required>
                </label>
                <label class="col-12 md:col-6">
                    <span class="form-label">Nombre</span>
                    <input name="nombre" class="form-control" maxlength="160" required>
                </label>
                <label class="col-12 md:col-6">
                    <span class="form-label">Primer apellido</span>
                    <input name="primerApellido" class="form-control" maxlength="160" required>
                </label>
                <label class="col-12 md:col-6">
                    <span class="form-label">Segundo apellido (opcional)</span>
                    <input name="segundoApellido" class="form-control" maxlength="160">
                </label>
                <label class="col-12 md:col-6">
                    <span class="form-label">Fecha de nacimiento</span>
                    <input name="fechaNacimiento" type="date" class="form-control" required>
                </label>
                <label class="col-12 md:col-6">
                    <span class="form-label">Dorsal</span>
                    <input name="dorsal" type="number" class="form-control" min="1" max="99" required>
                </label>
            </div>
            <button class="btn-solid theme-success mt-4" type="submit">Guardar nueva ficha</button>
        </fieldset>
    </form>
</c:if>
<c:if test="${empty panel.fichas}">
    <p>No hay jugadores en la plantilla.</p>
</c:if>
<c:if test="${not panel.editable}">
    <p class="fg-2">La plantilla está en modo de consulta.</p>
</c:if>

<c:if test="${not empty panel.fichas}">
    <div class="table-responsive">
        <table class="table align-middle">
            <thead>
                <tr>
                    <th scope="col">Nombre y apellidos</th>
                    <th scope="col">Dorsal</th>
                    <c:if test="${panel.editable}"><th scope="col">Acciones</th></c:if>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="ficha" items="${panel.fichas}">
                    <tr>
                        <th scope="row"><c:out value="${ficha.nombre}"/></th>
                        <c:choose>
                            <c:when test="${panel.editable}">
                                <td>
                                    <input type="number" class="form-control" name="dorsal" value="${ficha.dorsal}"
                                           min="1" max="99" required form="ficha-${ficha.jugadorId}"
                                           aria-label="Dorsal de <c:out value='${ficha.nombre}'/>">
                                </td>
                                <td>
                                    <form id="ficha-${ficha.jugadorId}" class="d-flex flex-wrap gap-2"
                                          action="<c:url value='${rutaEquipo}/fichas'/>" method="post">
                                        <jsp:include page="equipo_campos_formulario.jsp"/>
                                        <input type="hidden" name="jugadorId" value="${ficha.jugadorId}">
                                        <button class="btn-outline theme-success" type="submit"
                                                aria-label="Guardar ficha de <c:out value='${ficha.nombre}'/>">Guardar</button>
                                        <button class="btn-text theme-danger" type="submit" formnovalidate
                                                formaction="<c:url value='${rutaEquipo}/fichas/${ficha.jugadorId}/eliminar'/>"
                                                aria-label="Eliminar ficha de <c:out value='${ficha.nombre}'/>">Eliminar</button>
                                    </form>
                                </td>
                            </c:when>
                            <c:otherwise><td>${ficha.dorsal}</td></c:otherwise>
                        </c:choose>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</c:if>
