<%@ include file="header.jspf" %>
<section class="panel narrow"><h1>${empty listingId ? 'Add accommodation' : 'Edit accommodation'}</h1><c:url value="/accommodations${empty listingId ? '' : '/'}${listingId}" var="saveUrl"/>
<form:form modelAttribute="form" action="${saveUrl}" method="post"><form:errors path="*" cssClass="error" element="div"/>
<label>Title<form:input path="title" maxlength="100" required="required"/></label><label>Location<form:input path="location" maxlength="100" required="required"/></label>
<label>Description<form:textarea path="description" maxlength="1000" rows="4" required="required"/></label>
<label>Monthly rent (INR)<form:input path="monthlyRent" type="number" min="0.01" step="0.01" required="required"/></label>
<label>Total rooms<form:input path="totalRooms" type="number" min="1" max="1000" required="required"/></label>
<label>Available rooms<form:input path="availableRooms" type="number" min="0" max="1000" required="required"/></label>
<button>Save accommodation</button></form:form></section>
<%@ include file="footer.jspf" %>
