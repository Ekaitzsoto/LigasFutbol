<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="es">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Mi área · Ligas de fútbol</title>
    <link rel="stylesheet" href="<c:url value='/css/app.css'/>">
</head>
<body class="min-h-screen bg-stone-100 text-stone-950 antialiased">
    <%@ include file="fragmentos/cabecera.jspf" %>
    <main class="mx-auto max-w-5xl px-6 py-12">
        <h1 class="mb-6 text-3xl font-bold tracking-tight">Mi área</h1>
        <c:choose>
            <c:when test="${empty accesos}">
                <p class="rounded-lg border border-stone-200 bg-white p-5 text-stone-600">Tu cuenta todavía no tiene accesos asignados.</p>
            </c:when>
            <c:otherwise>
                <ul class="grid gap-4 sm:grid-cols-2">
                    <c:forEach var="acceso" items="${accesos}">
                        <li>
                            <a href="<c:url value='${acceso.ruta}'/>" class="block rounded-lg border border-stone-200 bg-white p-5 hover:border-emerald-700">
                                <span class="block font-semibold"><c:out value="${acceso.titulo}"/></span>
                                <span class="block text-sm text-stone-600"><c:out value="${acceso.ambito}"/></span>
                            </a>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </main>
</body>
</html>
