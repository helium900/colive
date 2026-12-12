<%@ include file="header.jspf" %>
<section class="panel narrow"><h1>Create your account</h1><c:url value="/register" var="registerUrl"/>
<form:form modelAttribute="form" action="${registerUrl}" method="post"><form:errors path="*" cssClass="error" element="div"/>
<label>First name<form:input path="firstName" maxlength="50" required="required"/></label>
<label>Last name<form:input path="lastName" maxlength="50" required="required"/></label>
<label>Email<form:input path="email" type="email" maxlength="254" required="required"/></label>
<label>Password<form:password path="password" minlength="4" maxlength="100" required="required"/></label>
<button>Create account</button></form:form></section>
<%@ include file="footer.jspf" %>
