<jsp:include page="/WEB-INF/jsp/comun/base_inicio.jsp">
    <jsp:param name="tituloPagina" value="Iniciar sesión · Ligas de fútbol"/>
</jsp:include>

<section class="mx-auto w-100" style="max-width: 24rem;">
    <h1 class="mb-5 fw-bold text-center">Iniciar sesión</h1>

    <form action="<c:url value='/login'/>" method="post" class="card p-4 sm:p-5">
        <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
        <c:if test="${param.error != null}">
            <p role="alert" class="alert theme-danger">No se ha podido iniciar sesión con esos datos.</p>
        </c:if>
        <div class="mb-4">
            <label for="correo" class="form-label">Correo electrónico</label>
            <input id="correo" type="email" name="correo" maxlength="254" required autocomplete="username" class="form-control">
        </div>
        <div class="mb-4">
            <label for="password" class="form-label">Contraseña</label>
            <input id="password" type="password" name="password" required autocomplete="current-password" class="form-control">
        </div>
        <button type="submit" class="btn-solid theme-success btn-lg align-self-center px-6">Entrar</button>
    </form>
</section>

<jsp:include page="/WEB-INF/jsp/comun/base_fin.jsp"/>
