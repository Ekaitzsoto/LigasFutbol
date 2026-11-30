<jsp:include page="/WEB-INF/jsp/fragmentos/base_inicio.jsp">
    <jsp:param name="tituloPagina" value="${acceso.titulo} · Ligas de fútbol"/>
</jsp:include>

<main class="mx-auto max-w-5xl px-6 py-12">
    
    <jsp:include page="/WEB-INF/jsp/fragmentos/breadcrumb.jsp">
        <jsp:param name="breadcrumb" value="/|Inicio"/>
        <jsp:param name="breadcrumb" value="/mi-area|Mi área"/>
        <jsp:param name="breadcrumb" value="${acceso.ruta}|${acceso.titulo}"/>
    </jsp:include>

    <h1 class="text-3xl font-bold tracking-tight"><c:out value="${acceso.titulo}"/></h1>
    <p class="mt-2 text-stone-600"><c:out value="${acceso.ambito}"/></p>
</main>

<jsp:include page="/WEB-INF/jsp/fragmentos/base_fin.jsp"/>
