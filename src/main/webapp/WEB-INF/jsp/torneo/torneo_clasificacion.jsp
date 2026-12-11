<c:set var="tabla" value="${detalle.divisiones[param.indiceDivision].tabla}"/>

<fieldset class="border rounded p-4 mt-5">
    <legend class="float-none w-auto px-2 fw-semibold">Tabla</legend>

    <c:choose>
        <c:when test="${empty tabla}">
            <p class="fg-2 mb-0">Todavía no hay clasificación disponible para esta división.</p>
        </c:when>
        <c:otherwise>
            <div class="table-responsive table-card mb-4">
                <table class="table table-sm align-middle caption-top mb-0">
                    <caption class="fw-semibold"><c:out value="${tabla.titulo}"/></caption>
                    <thead>
                        <tr class="table-active">
                            <th scope="col">#</th>
                            <th scope="col">Equipo</th>
                            <th scope="col" class="text-end"><abbr title="Partidos jugados">PJ</abbr></th>
                            <th scope="col" class="text-end"><abbr title="Partidos ganados">G</abbr></th>
                            <th scope="col" class="text-end"><abbr title="Partidos empatados">E</abbr></th>
                            <th scope="col" class="text-end"><abbr title="Partidos perdidos">P</abbr></th>
                            <th scope="col" class="text-end"><abbr title="Goles a favor">GF</abbr></th>
                            <th scope="col" class="text-end"><abbr title="Goles en contra">GC</abbr></th>
                            <th scope="col" class="text-end"><abbr title="Diferencia de goles">DG</abbr></th>
                            <th scope="col" class="text-end"><abbr title="Puntos">Pts</abbr></th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="fila" items="${tabla.filas}">
                            <tr>
                                <td>${fila.posicion}</td>
                                <th scope="row" class="fw-medium"><c:out value="${fila.nombre}"/></th>
                                <td class="text-end">${fila.balance.partidos}</td>
                                <td class="text-end">${fila.balance.ganados}</td>
                                <td class="text-end">${fila.balance.empatados}</td>
                                <td class="text-end">${fila.balance.perdidos}</td>
                                <td class="text-end">${fila.balance.golesFavor}</td>
                                <td class="text-end">${fila.balance.golesContra}</td>
                                <td class="text-end">${fila.balance.diferenciaGoles}</td>
                                <td class="text-end fw-bold">${fila.balance.puntos}</td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</fieldset>
