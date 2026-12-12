<%@ include file="header.jspf" %>
<section class="panel narrow"><h1>Welcome back</h1><p>Log in to explore homes and compatible roommates.</p>
<c:if test="${param.error != null}"><p class="error">Incorrect email or password.</p></c:if>
<c:if test="${param.logout != null}"><p class="notice">You have logged out.</p></c:if>
<c:if test="${param.registered != null}"><p class="notice">Account created. Please log in.</p></c:if>
<form method="post" action="<c:url value='/login'/>"><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
<label>Email<input type="email" name="email" autocomplete="username" required></label>
<label>Password<input type="password" name="password" autocomplete="current-password" required></label>
<button>Login</button></form><p>New here? <a href="<c:url value='/register'/>">Create an account</a></p></section>
<%@ include file="footer.jspf" %>
