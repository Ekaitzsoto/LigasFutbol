<c:set var="partidos" value="${param.jugados eq 'true' ? panel.jugados : panel.proximos}"/>
<c:choose>
    <c:when test="${empty partidos}">
        <p>${param.jugados eq 'true' ? 'El equipo todavía no ha jugado ningún partido.' : 'No hay próximos partidos.'}</p>
    </c:when>
    <c:otherwise>
        <div class="table-responsive">
            <table class="table align-middle">
                <thead>
                    <tr>
                        <th scope="col">Fecha</th>
                        <th scope="col">Local</th>
                        <th scope="col">Visitante</th>
                        <th scope="col">Campo</th>
                        <c:if test="${param.jugados eq 'true'}"><th scope="col">Resultado</th></c:if>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="partido" items="${partidos}">
                        <tr>
                            <td><c:out value="${partido.fecha}"/></td>
                            <td><c:out value="${partido.local}"/></td>
                            <td><c:out value="${partido.visitante}"/></td>
                            <td><c:out value="${partido.campo}" default="Por determinar"/></td>
                            <c:if test="${param.jugados eq 'true'}">
                                <td><c:out value="${partido.resultado}" default="Pendiente de acta"/></td>
                            </c:if>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>
