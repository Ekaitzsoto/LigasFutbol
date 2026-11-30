<jsp:include page="/WEB-INF/jsp/fragmentos/base_inicio.jsp">
    <jsp:param name="tituloPagina" value="Ligas de fútbol"/>
</jsp:include>

<main class="mx-auto max-w-5xl px-6 py-12">
    <h1 class="mb-6 text-4xl font-bold tracking-tight">Torneos</h1>
    <c:choose>
        <c:when test="${empty torneos}">
            <p class="rounded-lg border border-stone-200 bg-white px-5 py-6 text-stone-600">Todavía no hay torneos registrados.</p>
        </c:when>
        <c:otherwise>
            <ul class="divide-y divide-stone-200 rounded-lg border border-stone-200 bg-white">
                <c:forEach var="torneo" items="${torneos}">
                    <li class="px-5 py-4 font-medium"><c:out value="${torneo.nombre}"/></li>
                </c:forEach>
            </ul>
        </c:otherwise>
    </c:choose>
</main>

<jsp:include page="/WEB-INF/jsp/fragmentos/base_fin.jsp"/>
