<%@ include file="header.jspf" %>
<section class="panel narrow"><span class="badge">Accepted connection</span><h1><c:out value="${contact.name}"/></h1><p>Email: <c:out value="${contact.email}"/></p><p>Phone: <c:out value="${contact.phoneNumber}"/></p><a href="<c:url value='/connections'/>">Back to connections</a></section>
<%@ include file="footer.jspf" %>
