<%@ include file="header.jspf" %>
<section class="panel narrow"><h1>Profile &amp; lifestyle</h1><p>Complete all four preferences to get roommate recommendations.</p><c:url value="/profile" var="profileUrl"/>
<form:form modelAttribute="form" action="${profileUrl}" method="post"><form:errors path="*" cssClass="error" element="div"/>
<label>First name<form:input path="firstName" maxlength="50" required="required"/></label>
<label>Last name<form:input path="lastName" maxlength="50" required="required"/></label>
<label>Age<form:input path="age" type="number" min="18" max="120" required="required"/></label>
<label>Occupation<form:input path="occupation" maxlength="100" required="required"/></label>
<label>Contact number<form:input path="phoneNumber" maxlength="20" required="required"/></label>
<label>Food habits<form:select path="foodHabit"><form:option value="" label="Choose"/><form:option value="VEGETARIAN" label="Vegetarian"/><form:option value="NON_VEGETARIAN" label="Non-vegetarian"/><form:option value="VEGAN" label="Vegan"/></form:select></label>
<label>Smoking<form:select path="smokingHabit"><form:option value="" label="Choose"/><form:option value="NON_SMOKER" label="Non-smoker"/><form:option value="SMOKER" label="Smoker"/></form:select></label>
<label>Sleeping habits<form:select path="sleepingHabit"><form:option value="" label="Choose"/><form:option value="EARLY_BIRD" label="Early bird"/><form:option value="NIGHT_OWL" label="Night owl"/></form:select></label>
<label>Cleanliness<form:select path="cleanliness"><form:option value="" label="Choose"/><form:option value="VERY_TIDY" label="Very tidy"/><form:option value="MODERATE" label="Moderate"/><form:option value="RELAXED" label="Relaxed"/></form:select></label>
<button>Save profile</button></form:form><p>Your contact details are shared only with accepted connections.</p></section>
<%@ include file="footer.jspf" %>
