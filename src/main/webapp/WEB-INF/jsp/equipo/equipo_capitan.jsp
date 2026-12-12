<c:choose>
    <c:when test="${panel.editable and not empty panel.fichas}">
        <form action="<c:url value='${rutaEquipo}/capitan'/>" method="post"
              class="d-flex flex-column align-items-start gap-3">
            <jsp:include page="equipo_campos_formulario.jsp"/>
            <label for="capitan-jugador" class="form-label">Capitán</label>
            <select id="capitan-jugador" name="jugadorId" required class="form-select">
                <option value="">Selecciona un jugador</option>
                <c:forEach var="ficha" items="${panel.fichas}">
                    <option value="${ficha.jugadorId}" ${ficha.jugadorId eq panel.capitanId ? 'selected' : ''}>
                        ${ficha.dorsal} · <c:out value="${ficha.nombre}"/>
                    </option>
                </c:forEach>
            </select>
            <button type="submit" class="btn-solid theme-success">Guardar capitán</button>
        </form>
    </c:when>
    <c:when test="${not empty panel.capitanId}">
        <c:forEach var="ficha" items="${panel.fichas}">
            <c:if test="${ficha.jugadorId eq panel.capitanId}">
                <p>Capitán <strong><c:out value="${ficha.nombre}"/></strong> · Dorsal ${ficha.dorsal}</p>
            </c:if>
        </c:forEach>
    </c:when>
    <c:otherwise><p>No hay capitán asignado.</p></c:otherwise>
</c:choose>
