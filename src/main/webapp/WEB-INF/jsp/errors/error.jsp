<jsp:include page="/WEB-INF/jsp/comun/base_inicio.jsp">
    <jsp:param name="tituloPagina" value="Error · Ligas de fútbol"/>
</jsp:include>

<main class="container py-7">
    <section class="card p-5 sm:p-6">
        <p class="small fg-2 mb-2">Error <c:out value="${codigo}"/></p>
        <c:choose>
            <c:when test="${codigo eq 404}">
                <h1 class="h3">Página no encontrada</h1>
                <p>La página que buscas puede haber cambiado de dirección o ya no estar disponible.</p>
            </c:when>
            <c:when test="${codigo eq 403}">
                <h1 class="h3">Acceso denegado</h1>
                <p>Tu cuenta no tiene permiso para acceder a esta página.</p>
            </c:when>
            <c:otherwise>
                <h1 class="h3">No se pudo completar la solicitud</h1>
                <p>Vuelve al inicio o inténtalo de nuevo más tarde.</p>
            </c:otherwise>
        </c:choose>
        <a href="<c:url value='/'/>" class="btn-solid theme-success align-self-start">Volver al inicio</a>
    </section>
</main>

<jsp:include page="/WEB-INF/jsp/comun/base_fin.jsp"/>
