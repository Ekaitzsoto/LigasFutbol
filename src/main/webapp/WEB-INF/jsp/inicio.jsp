<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="es">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Ligas de fútbol</title>
    <link rel="stylesheet" href="<c:url value='/css/app.css'/>">
</head>
<body class="min-h-screen bg-stone-100 text-stone-950 antialiased">
    <header class="border-b border-emerald-900 bg-emerald-950 text-white">
        <div class="mx-auto max-w-5xl px-6 py-5 text-lg font-semibold">Ligas de fútbol</div>
    </header>
    <main class="mx-auto max-w-5xl px-6 py-12">
        <h1 class="mb-6 text-4xl font-bold tracking-tight">Torneos</h1>
        <c:choose>
            <c:when test="${empty torneos}">
                <p class="rounded-lg border border-stone-200 bg-white px-5 py-6 text-stone-600">
                    Todavía no hay torneos registrados.
                </p>
            </c:when>
            <c:otherwise>
                <ul class="divide-y divide-stone-200 rounded-lg border border-stone-200 bg-white">
                    <c:forEach var="torneo" items="${torneos}">
                        <li class="px-5 py-4 font-medium"><c:out value="${torneo.nombre}"/></li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </main>
</body>
</html>
