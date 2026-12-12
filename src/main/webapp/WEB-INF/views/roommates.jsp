<%@ include file="header.jspf" %>
<h1>Find compatible roommates</h1><p>Each matching lifestyle preference adds 25%. Results are sorted from highest to lowest.</p>
<c:if test="${not complete}"><p class="notice">Complete your <a href="<c:url value='/profile'/>">lifestyle preferences</a> to see matches.</p></c:if>
<div class="grid"><c:forEach items="${matches}" var="match"><article class="panel"><span class="badge">${match.score}% compatible</span><h2><c:out value="${match.name}"/></h2><p><c:out value="${match.age}"/> years · <c:out value="${match.occupation}"/></p>
<form method="post" action="<c:url value='/connections/send/${match.id}'/>"><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"><button>Send connection request</button></form></article></c:forEach></div>
<c:if test="${complete and empty matches}"><p class="panel">No completed roommate profiles yet. Check back after another user fills in their preferences.</p></c:if>
<%@ include file="footer.jspf" %>
