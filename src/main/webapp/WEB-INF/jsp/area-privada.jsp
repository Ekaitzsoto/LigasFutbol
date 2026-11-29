<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="es">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${acceso.titulo}"/> · Ligas de fútbol</title>
    <link rel="stylesheet" href="<c:url value='/css/app.css'/>">
</head>
<body class="min-h-screen bg-stone-100 text-stone-950 antialiased">
    <%@ include file="fragmentos/cabecera.jspf" %>
    <main class="mx-auto max-w-5xl px-6 py-12">
        <a href="<c:url value='/mi-area'/>" class="mb-6 inline-block text-sm font-medium text-emerald-900 underline">Volver a Mi área</a>
        <h1 class="text-3xl font-bold tracking-tight"><c:out value="${acceso.titulo}"/></h1>
        <p class="mt-2 text-stone-600"><c:out value="${acceso.ambito}"/></p>
    </main>
</body>
</html>
