<nav aria-label="Ruta de navegación" class="mb-4 text-sm text-stone-600">
    <ol class="flex flex-wrap items-center gap-2">
        <c:forEach var="elemento" items="${paramValues.breadcrumb}" varStatus="estado">
            <c:url var="rutaBreadcrumb" value="${fn:substringBefore(elemento, '|')}"/>
            <li class="flex items-center gap-2">
                <c:if test="${not estado.first}"><span aria-hidden="true">/</span></c:if>
                <a href="<c:out value='${rutaBreadcrumb}'/>" aria-current="${estado.last ? 'page' : 'false'}"
                   class="hover:underline aria-[current=page]:font-semibold">
                    <c:out value="${fn:substringAfter(elemento, '|')}"/>
                </a>
            </li>
        </c:forEach>
    </ol>
</nav>
