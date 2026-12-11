<jsp:include page="/WEB-INF/jsp/comun/base_inicio.jsp">
    <jsp:param name="tituloPagina" value="${acceso.titulo} · Ligas de fútbol"/>
</jsp:include>

<jsp:include page="/WEB-INF/jsp/comun/breadcrumb.jsp">
    <jsp:param name="breadcrumb" value="/|Inicio"/>
    <jsp:param name="breadcrumb" value="/mi-area|Mi área"/>
    <jsp:param name="breadcrumb" value="${acceso.ruta}|${acceso.titulo}"/>
</jsp:include>

<h1 class="fw-bold"><c:out value="${acceso.titulo}"/></h1>
<p class="mt-2 fg-2"><c:out value="${acceso.ambito}"/></p>

<jsp:include page="/WEB-INF/jsp/comun/base_fin.jsp"/>
