<c:set var="rutaCalendario" value="${calendario.acceso.ruta}/calendario"/>
<c:set var="control" value="form-control"/>
<c:set var="accion" value="btn-solid theme-success btn-lg"/>
<c:choose>
    <c:when test="${calendario.admiteCruces}">
        <form action="<c:url value='${rutaCalendario}/cruces'/>" method="post" class="card p-5 sm:p-6 mt-5 d-block">
            <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
            <p class="mb-4 fg-2">El sorteo genera una vuelta dentro de cada grupo. Las plazas libres y los cruces sin rival se muestran como descansos.</p>
            <button type="submit" class="${accion}">Generar cruces</button>
        </form>
    </c:when>
    <c:when test="${empty calendario.jornadas}">
        <p class="card p-5 mt-5">Para generar cruces hace falta al menos un grupo con dos equipos.</p>
    </c:when>
    <c:otherwise>
        <p class="mt-4 fg-2">Al guardar la fecha de una jornada, todos sus partidos pasan a ese día y conservan su hora y campo. Después puedes cambiar la fecha de cada partido.</p>
        <nav aria-label="Jornadas">
            <div id="pestanas-jornadas" role="tablist" aria-label="Jornadas" class="nav nav-tabs flex-nowrap overflow-x-auto pt-2">
                <c:forEach var="jornada" items="${calendario.jornadas}" varStatus="estado">
                    <button id="pestana-${jornada.id}" type="button" class="nav-link flex-shrink-0 text-nowrap py-4 ${estado.first ? 'active' : ''}"
                        role="tab" data-bs-toggle="tab" data-bs-target="#jornada-${jornada.id}"
                        aria-controls="jornada-${jornada.id}" aria-selected="${estado.first}" tabindex="${estado.first ? '0' : '-1'}">
                        Jornada ${jornada.numero}
                    </button>
                </c:forEach>
            </div>
        </nav>
        
        <div class="tab-content">
            <c:forEach var="jornada" items="${calendario.jornadas}" varStatus="estado">
                <section id="jornada-${jornada.id}" role="tabpanel" aria-labelledby="pestana-${jornada.id}" tabindex="0"
                    class="tab-pane tab-pane-instant bg-body border border-top-0 rounded-bottom p-4 sm:p-6 ${estado.first ? 'show active' : ''}">
                    <h2 class="h4">Jornada ${jornada.numero}</h2>
                    
                    <c:if test="${jornada.admiteFecha}">
                        <form action="<c:url value='${rutaCalendario}/jornadas/${jornada.id}'/>" method="post"
                            class="mt-3 d-flex flex-wrap align-items-end gap-3">
                            <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                            <label class="form-label mb-0">Fecha de jornada
                                <input type="date" name="fecha" value="${jornada.fecha}" required class="${control}">
                            </label>
                            <button type="submit" class="${accion}">Guardar fecha</button>
                        </form>
                    </c:if>

                    <c:forEach var="grupo" items="${jornada.grupos}">
                        <div class="mt-5 border-top pt-4">
                            <h3 class="h5 mb-3">Grupo <c:out value="${grupo.letra}"/></h3>
                            <c:forEach var="partido" items="${grupo.partidos}">
                                <article id="partido-${partido.id}" class="card bg-1 mb-4 p-4">
                                    <h4 class="h6 text-break"><c:out value="${partido.local}"/> – <c:out value="${partido.visitante}"/></h4>
                                    <c:if test="${empty partido.hora}">
                                        <p class="mt-1 mb-0 small fg-2">Pendiente de programar</p>
                                    </c:if>
                                    <c:if test="${partido.editable and not empty jornada.fecha}">
                                        <form action="<c:url value='${rutaCalendario}/partidos/${partido.id}'/>" method="post" class="mt-3">
                                            <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                                            <div class="row g-3">
                                                <label class="col-12 sm:col-6 lg:col-3">
                                                    <span class="form-label">Fecha</span>
                                                    <input type="date" name="fecha" value="${partido.fecha}" required class="${control}">
                                                </label>
                                                <label class="col-12 sm:col-6 lg:col-3">
                                                    <span class="form-label">Hora</span>
                                                    <input type="time" name="hora" value="${partido.hora}" required class="${control}">
                                                </label>
                                                <label class="col-12 sm:col-6 lg:col-3">
                                                    <span class="form-label">Campo</span>
                                                    <select name="campoId" required class="${control}">
                                                        <option value="">Selecciona un campo</option>
                                                        <c:forEach var="campo" items="${calendario.campos}">
                                                            <option value="${campo.id}" ${campo.id eq partido.campoId ? 'selected' : ''}><c:out value="${campo.nombre}"/></option>
                                                        </c:forEach>
                                                    </select>
                                                </label>
                                                <label class="col-12 sm:col-6 lg:col-3">
                                                    <span class="form-label">Árbitro</span>
                                                    <select name="arbitroId" ${jornada.admiteArbitro ? '' : 'disabled'} class="${control}">
                                                        <option value="">Sin designar</option>
                                                        <c:forEach var="arbitro" items="${calendario.arbitros}">
                                                            <option value="${arbitro.id}" ${arbitro.id eq partido.arbitroId ? 'selected' : ''}><c:out value="${arbitro.nombre}"/> · <c:out value="${arbitro.correo}"/></option>
                                                        </c:forEach>
                                                    </select>
                                                </label>
                                            </div>
                                            <c:if test="${not jornada.admiteArbitro}">
                                                <input type="hidden" name="arbitroId" value="${partido.arbitroId}">
                                                <p class="mt-2 mb-0 small fg-2">Plazo de designación arbitral cerrado.</p>
                                            </c:if>
                                            <button type="submit" class="mt-3 ${accion}">Guardar partido</button>
                                        </form>
                                    </c:if>
                                
                                    <c:if test="${not partido.editable and not empty partido.hora}">
                                        <p class="mt-1 mb-0 small fg-2">${partido.fecha} · ${partido.hora}
                                            <c:forEach var="campo" items="${calendario.campos}">
                                                <c:if test="${campo.id eq partido.campoId}"> · <c:out value="${campo.nombre}"/></c:if>
                                            </c:forEach>
                                        </p>
                                    </c:if>
                                </article>
                            </c:forEach>
                            
                            <c:forEach var="equipo" items="${grupo.descansos}">
                                <p class="small fg-2">Descansa <c:out value="${equipo}"/>.</p>
                            </c:forEach>
                        </div>
                    </c:forEach>
                </section>
            </c:forEach>
        </div>
        <script>
            const lista = document.getElementById('pestanas-jornadas');
            const primera = lista.querySelector('[role="tab"]');
            let restaurando = false;

            function mostrarDesdeUrl() {
                const destino = document.getElementById(location.hash.slice(1));
                const panel = destino?.closest('[id^="jornada-"]');
                const pestana = panel ? document.getElementById(panel.getAttribute('aria-labelledby')) : primera;
                restaurando = true;
                pestana.click();
                restaurando = false;
                if (panel) {
                    pestana.scrollIntoView({block: 'nearest', inline: 'nearest'});
                    (destino === panel ? lista : destino).scrollIntoView({block: 'start'});
                }
            }

            lista.addEventListener('show.bs.tab', evento => {
                const pestana = evento.target;
                const destino = pestana.getAttribute('data-bs-target');
                if (!restaurando && location.hash !== destino) {
                    history.pushState(null, '', destino);
                }
            });
            
            lista.addEventListener('shown.bs.tab', evento => {
                evento.target.scrollIntoView({block: 'nearest', inline: 'nearest'});
            });
            window.addEventListener('load', mostrarDesdeUrl, {once: true});
            window.addEventListener('hashchange', mostrarDesdeUrl);
        </script>
    </c:otherwise>
</c:choose>
<c:if test="${calendario.admiteConfirmar}">
    <form action="<c:url value='${rutaCalendario}/confirmar'/>" method="post" class="mt-5">
        <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
        <p>Guarda la fecha de cada jornada y programa todos los partidos antes de confirmar.</p>
        <button type="submit" class="${accion}">Confirmar calendario y poner el torneo en curso</button>
    </form>
</c:if>
