<jsp:include page="/WEB-INF/jsp/comun/base_inicio.jsp">
    <jsp:param name="tituloPagina" value="Crear torneo · Ligas de fútbol"/>
</jsp:include>

<main class="container col-12 lg:col-9 xl:col-8 py-6">

    <jsp:include page="/WEB-INF/jsp/comun/breadcrumb.jsp">
        <jsp:param name="breadcrumb" value="/|Inicio"/>
        <jsp:param name="breadcrumb" value="/mi-area|Mi área"/>
        <jsp:param name="breadcrumb" value="/torneo/nuevo|Crear torneo"/>
    </jsp:include>
    
    <h1 class="mb-5 fw-bold">Crear torneo</h1>

    <c:url var="rutaCrearTorneo" value="/torneo/nuevo"/>
    <c:set var="estiloControl" value="form-control"/>
    <c:set var="estiloLista" value="row g-3 align-items-end bg-1 border rounded p-4"/>
    <c:set var="estiloQuitar" value="btn-outline theme-danger btn-lg"/>
    <c:set var="estiloAnadir" value="mt-4 btn-outline theme-success btn-lg"/>

    <form:form id="formulario-torneo" action="${rutaCrearTorneo}" method="post" modelAttribute="torneoForm" cssClass="d-flex flex-column gap-5">
        <form:errors path="*" element="div" cssClass="alert theme-danger mb-0"/>
        <section class="card p-5 sm:p-6" aria-labelledby="datos-torneo">
            <h2 id="datos-torneo" class="h4 mb-4">Datos del torneo</h2>
            <div class="row g-4">
                <label class="col-12">
                    <span class="form-label">Nombre del torneo</span>
                    <form:input path="nombre" maxlength="120" required="required" cssClass="${estiloControl}"/>
                </label>
                <label class="col-12 sm:col-6">
                    <span class="form-label">Formato</span>
                    <form:select path="formato" items="${formatos}" itemLabel="etiqueta"
                                 required="required" cssClass="${estiloControl}"/>
                </label>
                <label class="col-12 sm:col-6">
                    <span class="form-label">Zona horaria</span>
                    <form:select path="zonaHoraria" items="${zonasHorarias}" cssClass="${estiloControl}"/>
                </label>
                <label class="col-12 sm:col-6">
                    <span class="form-label">Reserva de campo por partido (minutos)</span>
                    <form:input path="minutosReserva" type="number" min="1" required="required" cssClass="${estiloControl}"/>
                </label>
                <label class="col-12 sm:col-6">
                    <span class="form-label">Máximo de fichas por equipo</span>
                    <form:input path="maximoFichas" type="number" min="1" max="99" required="required" cssClass="${estiloControl}"/>
                </label>
            </div>
        </section>

        <section class="card p-5 sm:p-6" aria-labelledby="primera-temporada">
            <h2 id="primera-temporada" class="h4 mb-4">Temporada 1</h2>
            <div class="row g-4">
                <label class="col-12 sm:col-6">
                    <span class="form-label">Plazas de ascenso y descenso entre divisiones</span>
                    <form:input path="plazasIntercambio" type="number" min="1" required="required"
                                aria-describedby="limite-plazas-intercambio" cssClass="${estiloControl}"/>
                    <span id="limite-plazas-intercambio" class="small fg-2" aria-live="polite"></span>
                </label>
            </div>

            <fieldset class="mt-5">
                <legend class="mb-2 fw-semibold">Divisiones, de mayor a menor nivel</legend>
                <div class="d-flex flex-column gap-3" data-lista="divisiones">
                    <c:forEach items="${torneoForm.divisiones}" varStatus="fila">
                        <div class="${estiloLista}" data-fila>
                            <label class="col-12 sm:col">
                                <span class="form-label">Nombre</span>
                                <form:input path="divisiones[${fila.index}].nombre" maxlength="120" required="required" cssClass="${estiloControl}"/>
                            </label>
                            <label class="col-12 sm:col">
                                <span class="form-label">Cupo de equipos</span>
                                <form:input path="divisiones[${fila.index}].cupo" type="number" min="1" required="required" cssClass="${estiloControl}"/>
                            </label>
                            <div class="col-auto"><button type="button" data-quitar class="${estiloQuitar}">Quitar división</button></div>
                        </div>
                    </c:forEach>
                </div>
                <template id="plantilla-divisiones">
                    <div class="${estiloLista}" data-fila>
                        <label class="col-12 sm:col">
                            <span class="form-label">Nombre</span>
                            <input name="divisiones[0].nombre" maxlength="120" required class="${estiloControl}">
                        </label>
                        <label class="col-12 sm:col">
                            <span class="form-label">Cupo de equipos</span>
                            <input name="divisiones[0].cupo" type="number" min="1" value="10" required class="${estiloControl}">
                        </label>
                        <div class="col-auto"><button type="button" data-quitar class="${estiloQuitar}">Quitar división</button></div>
                    </div>
                </template>
                <button type="button" data-anadir="divisiones" class="${estiloAnadir}">Añadir división</button>
            </fieldset>
        </section>

        <section class="card p-5 sm:p-6" aria-labelledby="campos-torneo">
            <h2 id="campos-torneo" class="h4 mb-2">Campos de juego</h2>
            <p class="mb-4 small fg-2">Añade los campos disponibles para programar los partidos de la primera temporada.</p>
            <div class="d-flex flex-column gap-3" data-lista="campos">
                <c:forEach items="${torneoForm.campos}" varStatus="fila">
                    <div class="${estiloLista}" data-fila>
                        <label class="col-12 sm:col">
                            <span class="form-label">Nombre</span>
                            <form:input path="campos[${fila.index}].nombre" maxlength="160" required="required" cssClass="${estiloControl}"/>
                        </label>
                        <label class="col-12 sm:col">
                            <span class="form-label">Ubicación (opcional)</span>
                            <form:input path="campos[${fila.index}].ubicacion" maxlength="255" cssClass="${estiloControl}"/>
                        </label>
                        <div class="col-auto"><button type="button" data-quitar class="${estiloQuitar}">Quitar campo</button></div>
                    </div>
                </c:forEach>
            </div>
            <template id="plantilla-campos">
                <div class="${estiloLista}" data-fila>
                    <label class="col-12 sm:col">
                        <span class="form-label">Nombre</span>
                        <input name="campos[0].nombre" maxlength="160" required class="${estiloControl}">
                    </label>
                    <label class="col-12 sm:col">
                        <span class="form-label">Ubicación (opcional)</span>
                        <input name="campos[0].ubicacion" maxlength="255" class="${estiloControl}">
                    </label>
                    <div class="col-auto"><button type="button" data-quitar class="${estiloQuitar}">Quitar campo</button></div>
                </div>
            </template>
            <button type="button" data-anadir="campos" class="${estiloAnadir}">Añadir campo</button>
        </section>

        <section class="card p-5 sm:p-6" aria-labelledby="criterios-torneo">
            <h2 id="criterios-torneo" class="h4 mb-2">Criterios de desempate</h2>
            <p class="mb-4 small fg-2">Elige cada criterio una vez en orden de prioridad. Si el empate persiste, se resuelve por sorteo.</p>
            <div class="row g-4">
                <c:forEach items="${criterios}" varStatus="fila">
                    <label class="col-12 sm:col-6">
                        <span class="form-label">Prioridad ${fila.count}</span>
                        <form:select path="desempates[${fila.index}]" cssClass="${estiloControl}" required="required">
                            <form:option value="" label="Selecciona un criterio"/>
                            <form:options items="${criterios}" itemLabel="etiqueta"/>
                        </form:select>
                    </label>
                </c:forEach>
            </div>
        </section>

        <div class="d-flex flex-wrap gap-3">
            <button type="submit" class="btn-solid theme-success btn-lg">Crear torneo</button>
            <a href="<c:url value='/mi-area'/>" class="btn-outline btn-lg">Cancelar</a>
        </div>
    </form:form>
</main>

<script>
    const formularioTorneo = document.getElementById('formulario-torneo');
    const listaDivisiones = formularioTorneo.querySelector('[data-lista="divisiones"]');
    const plazasIntercambio = formularioTorneo.elements.namedItem('plazasIntercambio');
    const limitePlazasIntercambio = document.getElementById('limite-plazas-intercambio');

    function actualizarLimitePlazas() {
        const cupos = Array.from(listaDivisiones.querySelectorAll('input[name$=".cupo"]'));
        if (cupos.length < 2 || cupos.some(cupo => !cupo.validity.valid)) {
            plazasIntercambio.removeAttribute('max');
            limitePlazasIntercambio.textContent = '';
            return;
        }

        const limites = cupos.map((cupo, indice) => {
            return indice === 0 || indice === cupos.length - 1
                ? cupo.valueAsNumber
                : Math.floor(cupo.valueAsNumber / 2);
        });
        const maximo = Math.min(...limites);
        plazasIntercambio.max = maximo;
        limitePlazasIntercambio.textContent = maximo === 0
            ? 'Cada división intermedia necesita un cupo de al menos dos equipos.'
            : 'Máximo según los cupos: ' + maximo + '.';
    }

    function actualizarFilas(lista) {
        const filas = lista.querySelectorAll('[data-fila]');
        filas.forEach((fila, indice) => {
            fila.querySelectorAll('input').forEach(campo => {
                campo.name = campo.name.replace(/\[\d+\]/, '[' + indice + ']');
            });
            fila.querySelector('[data-quitar]').disabled = filas.length === 1;
        });
        if (lista === listaDivisiones) {
            actualizarLimitePlazas();
        }
    }

    formularioTorneo.querySelectorAll('[data-lista]').forEach(actualizarFilas);
    listaDivisiones.addEventListener('input', evento => {
        if (evento.target.matches('input[name$=".cupo"]')) {
            actualizarLimitePlazas();
        }
    });
    formularioTorneo.addEventListener('click', evento => {
        const anadir = evento.target.closest('[data-anadir]');
        if (anadir) {
            const nombre = anadir.dataset.anadir;
            const lista = formularioTorneo.querySelector('[data-lista="' + nombre + '"]');
            lista.append(document.getElementById('plantilla-' + nombre).content.cloneNode(true));
            actualizarFilas(lista);
            lista.lastElementChild.querySelector('input').focus();
        }

        const quitar = evento.target.closest('[data-quitar]');
        if (quitar) {
            const fila = quitar.closest('[data-fila]');
            const lista = fila.parentElement;
            const filaContigua = fila.nextElementSibling || fila.previousElementSibling;
            fila.remove();
            actualizarFilas(lista);
            filaContigua.querySelector('input').focus();
        }
    });
</script>

<jsp:include page="/WEB-INF/jsp/comun/base_fin.jsp"/>
