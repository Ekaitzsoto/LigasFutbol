<header class="border-b border-emerald-900 bg-emerald-950 text-white">
    <nav aria-label="Navegación principal" class="mx-auto flex max-w-5xl flex-wrap items-center justify-between gap-x-3 gap-y-2 px-4 py-3 sm:px-6">
        <a href="<c:url value='/'/>" class="inline-flex min-h-11 items-center text-lg font-semibold">Ligas de fútbol</a>
        <c:choose>
            <c:when test="${empty pageContext.request.userPrincipal}">
                <a href="<c:url value='/login'/>" class="inline-flex min-h-11 items-center rounded-md bg-white px-3 py-2 text-sm font-semibold text-emerald-950 hover:bg-emerald-100">Iniciar sesión</a>
            </c:when>
            <c:otherwise>
                <c:set var="cuenta" value="${pageContext.request.userPrincipal.principal}"/>
                
                <div class="flex w-full min-w-0 flex-col gap-3 border-t border-emerald-800 pt-3 text-sm sm:w-auto sm:flex-1 sm:flex-row sm:items-center sm:justify-end sm:border-t-0 sm:pt-0">
                    <div class="min-w-0 [overflow-wrap:anywhere] sm:text-right">
                        <p class="font-semibold"><c:out value="${cuenta.nombre}"/></p>
                        <c:if test="${not empty cuenta.rolesVisibles}">
                            <p class="text-xs text-emerald-200"><c:out value="${cuenta.rolesVisibles}"/></p>
                        </c:if>
                    </div>
                    <div class="flex flex-wrap items-center gap-2 sm:shrink-0">
                        <a href="<c:url value='/mi-area'/>" class="inline-flex min-h-11 items-center rounded-md bg-white px-3 py-2 font-semibold text-emerald-950 hover:bg-emerald-100">Mi área</a>
                        <form action="<c:url value='/logout'/>" method="post">
                            <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                            <button type="submit" class="min-h-11 cursor-pointer rounded-md border border-emerald-300 px-3 py-2 hover:bg-emerald-900">Cerrar sesión</button>
                        </form>
                    </div>
                </div>
            </c:otherwise>
        </c:choose>
    </nav>
</header>
