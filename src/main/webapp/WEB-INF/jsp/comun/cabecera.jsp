<header>
    <nav aria-label="Navegación principal" class="navbar theme-success theme-muted" data-bs-theme="dark">
        <div class="container col-12 lg:col-9 xl:col-8">
            <a href="<c:url value='/'/>" class="navbar-brand fw-bold m-0">Ligas de fútbol</a>
            <c:choose>
                <c:when test="${empty pageContext.request.userPrincipal}">
                    <a href="<c:url value='/login'/>" class="btn-outline theme-inverse btn-lg">Iniciar sesión</a>
                </c:when>
                <c:otherwise>
                    <c:set var="cuenta" value="${pageContext.request.userPrincipal.principal}"/>
                    <div class="d-flex flex-wrap align-items-center gap-3 col-12 md:col-auto">
                        <div>
                            <p class="mb-0 fw-semibold"><c:out value="${cuenta.nombre}"/></p>
                            <c:if test="${not empty cuenta.rolesVisibles}">
                                <p class="small mb-0"><c:out value="${cuenta.rolesVisibles}"/></p>
                            </c:if>
                        </div>
                        <a href="<c:url value='/mi-area'/>" class="btn-solid theme-inverse btn-lg">Mi área</a>
                        <form action="<c:url value='/logout'/>" method="post">
                            <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                            <button type="submit" class="btn-outline theme-inverse btn-lg">Cerrar sesión</button>
                        </form>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </nav>
</header>
