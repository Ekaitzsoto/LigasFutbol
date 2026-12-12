<jsp:include page="/WEB-INF/jsp/comun/base_inicio.jsp">
    <jsp:param name="tituloPagina" value="Organización · Ligas de fútbol"/>
</jsp:include>

    <jsp:include page="/WEB-INF/jsp/comun/breadcrumb.jsp">
        <jsp:param name="breadcrumb" value="/|Inicio"/>
        <jsp:param name="breadcrumb" value="/mi-area|Mi área"/>
        <jsp:param name="breadcrumb" value="${panel.acceso.ruta}|Organización"/>
    </jsp:include>

    <h1 class="fw-bold text-break">
        <c:out value="${panel.acceso.ambito}"/>
        <span class="badge badge-subtle ${panel.estado eq 'EN_CURSO' ? 'theme-success' : 'theme-secondary'}">
            <c:out value="${panel.estado.etiqueta}"/>
        </span>
    </h1>
    <c:if test="${not empty panel.temporada}">
        <p class="mt-2 fg-2">
            <c:out value="${panel.temporada}"/>
            <c:if test="${not empty panel.estadoFase}">
                · Fase <c:out value="${panel.numeroFase}"/>
                <span class="badge badge-subtle ${panel.estadoFase eq 'ABIERTA' ? 'theme-success' : 'theme-secondary'}">
                    <c:out value="${panel.estadoFase.etiqueta}"/>
                </span>
            </c:if>
        </p>
    </c:if>

    <c:if test="${not empty confirmacion}">
        <p role="status" class="alert theme-success mt-5"><c:out value="${confirmacion}"/></p>
    </c:if>
    <c:if test="${not empty errorPanel}">
        <p role="alert" class="alert theme-danger mt-5"><c:out value="${errorPanel}"/></p>
    </c:if>

    <c:if test="${empty panel.temporada}">
        <p class="card p-5 mt-5">El torneo todavía no tiene una primera temporada configurada.</p>
    </c:if>

    <c:set var="activa" value="${panel.estado.pestana}"/>
    <c:set var="pestanas" value="${['inscripciones', 'grupos', 'calendario', 'en_curso', 'arbitros']}"/>
    <c:set var="titulos" value="${{'inscripciones': 'Inscripciones', 'grupos': 'Grupos',
            'calendario': 'Cruces y calendario', 'en_curso': 'En curso', 'arbitros': 'Árbitros'}}"/>
    <c:set var="bloqueadas" value="${{'grupos': not panel.estado.gruposDisponibles,
            'calendario': not panel.estado.calendarioDisponible, 'en_curso': panel.estado ne 'EN_CURSO'}}"/>

    <div class="nav nav-tabs flex-nowrap overflow-x-auto mt-5" role="tablist" aria-label="Gestión del torneo">
        <c:forEach var="pestana" items="${pestanas}">
            <button type="button" class="nav-link flex-shrink-0 text-nowrap ${pestana eq activa ? 'active' : ''}"
                    id="tab-${pestana}" data-bs-toggle="tab" data-bs-target="#${pestana}" role="tab"
                    aria-controls="${pestana}" aria-selected="${pestana eq activa}"
                    tabindex="${pestana eq activa ? '0' : '-1'}" ${bloqueadas[pestana] ? 'disabled' : ''}>
                <c:out value="${titulos[pestana]}"/>
            </button>
        </c:forEach>
    </div>

    <script>
        function mostrarPestanaDeDestino() {
            const destino = document.getElementById(location.hash.slice(1));
            const pestana = destino?.closest('#calendario, #arbitros');
            if (pestana) {
                document.getElementById('tab-' + pestana.id).click();
            }
        }

        window.addEventListener('load', mostrarPestanaDeDestino, {once: true});
        window.addEventListener('hashchange', mostrarPestanaDeDestino);
    </script>

    <div class="tab-content">
        <div id="inscripciones" class="tab-pane tab-pane-instant ${activa eq 'inscripciones' ? 'show active' : ''}"
             role="tabpanel" aria-labelledby="tab-inscripciones" tabindex="0">
            <c:if test="${not empty panel.temporada}">
                <jsp:include page="organizacion_equipos.jsp"/>
            </c:if>
        </div>
        <div id="grupos" class="tab-pane tab-pane-instant ${activa eq 'grupos' ? 'show active' : ''}"
             role="tabpanel" aria-labelledby="tab-grupos" tabindex="0">
            <c:if test="${panel.estado.gruposDisponibles}">
                <jsp:include page="organizacion_grupos_fase.jsp"/>
            </c:if>
        </div>
        <div id="calendario" class="tab-pane tab-pane-instant ${activa eq 'calendario' ? 'show active' : ''}"
             role="tabpanel" aria-labelledby="tab-calendario" tabindex="0">
            <c:if test="${not empty calendario}">
                <fieldset class="border rounded p-4 mt-5">
                    <legend class="float-none w-auto px-2 fw-semibold">Cruces y calendario</legend>
                    <jsp:include page="organizacion_calendario_fase.jsp"/>
                </fieldset>
            </c:if>
        </div>
        <div id="en_curso" class="tab-pane tab-pane-instant ${activa eq 'en_curso' ? 'show active' : ''}"
             role="tabpanel" aria-labelledby="tab-en_curso" tabindex="0">
            <c:if test="${panel.estado eq 'EN_CURSO'}">
                <fieldset class="border rounded p-4 mt-5">
                    <legend class="float-none w-auto px-2 fw-semibold">Torneo en curso</legend>
                    <p class="mb-0">Puedes gestionar los cruces, el calendario y los árbitros desde sus pestañas.</p>
                </fieldset>
            </c:if>
        </div>
        <div id="arbitros" class="tab-pane tab-pane-instant" role="tabpanel" aria-labelledby="tab-arbitros" tabindex="0">
            <jsp:include page="organizacion_arbitros.jsp"/>
        </div>
    </div>

<jsp:include page="/WEB-INF/jsp/comun/base_fin.jsp"/>
