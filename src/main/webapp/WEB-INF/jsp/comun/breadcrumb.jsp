<nav aria-label="breadcrumb" class="mb-5">
    <ol class="breadcrumb">
        <c:forEach var="elemento" items="${paramValues.breadcrumb}" varStatus="estado">
            <c:set var="etiqueta" value="${fn:substringAfter(elemento, '|')}"/>
            <c:choose>
                <c:when test="${estado.last}">
                    <li class="breadcrumb-item" aria-current="page">
                        <a class="breadcrumb-link active"><c:out value="${etiqueta}"/></a>
                    </li>
                </c:when>
                <c:otherwise>
                    <c:url var="rutaBreadcrumb" value="${fn:substringBefore(elemento, '|')}"/>
                    <li class="breadcrumb-item">
                        <a class="breadcrumb-link" href="<c:out value='${rutaBreadcrumb}'/>"><c:out value="${etiqueta}"/></a>
                    </li>
                    <li class="breadcrumb-divider"></li>
                </c:otherwise>
            </c:choose>
        </c:forEach>
    </ol>
</nav>
