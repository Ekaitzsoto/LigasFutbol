<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="es">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Iniciar sesión · Ligas de fútbol</title>
    <link rel="stylesheet" href="<c:url value='/css/app.css'/>">
</head>
<body class="min-h-screen bg-stone-100 text-stone-950 antialiased">
    <%@ include file="fragmentos/cabecera.jspf" %>
    <main class="mx-auto max-w-md px-6 py-12">
        <h1 class="mb-6 text-3xl font-bold tracking-tight">Iniciar sesión</h1>
        <form action="<c:url value='/login'/>" method="post" class="space-y-5 rounded-lg border border-stone-200 bg-white p-6">
            <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
            <c:if test="${param.error != null}">
                <p role="alert" class="rounded-md bg-red-50 px-3 py-2 text-sm text-red-800">No se ha podido iniciar sesión con esos datos.</p>
            </c:if>
            <div>
                <label for="correo" class="mb-1 block text-sm font-medium">Correo electrónico</label>
                <input id="correo" type="email" name="correo" maxlength="254" required autocomplete="username"
                       class="w-full rounded-md border border-stone-400 px-3 py-2 focus-visible:outline-2 focus-visible:outline-emerald-700">
            </div>
            <div>
                <label for="password" class="mb-1 block text-sm font-medium">Contraseña</label>
                <input id="password" type="password" name="password" required autocomplete="current-password"
                       class="w-full rounded-md border border-stone-400 px-3 py-2 focus-visible:outline-2 focus-visible:outline-emerald-700">
            </div>
            <button type="submit" class="w-full cursor-pointer rounded-md bg-emerald-900 px-4 py-2 font-semibold text-white hover:bg-emerald-800">Entrar</button>
        </form>
    </main>
</body>
</html>
