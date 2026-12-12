<%@ include file="header.jspf" %>
<div class="heading"><div><h1>${mine ? 'My listings' : 'Find your next home'}</h1><p>Browse locations, compare rent, and check available rooms.</p></div><a class="button" href="<c:url value='/accommodations/new'/>">Add accommodation</a></div>
<c:if test="${not mine}"><form class="panel filters" method="get" action="<c:url value='/accommodations'/>">
<label>Location<input name="location" value="<c:out value='${location}'/>" placeholder="e.g. Pune"></label><label>Maximum monthly rent (INR)<input name="budget" type="number" min="0" step="0.01" value="<c:out value='${budget}'/>"></label><button>Search</button><a href="<c:url value='/accommodations'/>">Clear</a></form></c:if>
<div class="grid"><c:forEach items="${listings}" var="listing"><article class="panel"><span class="badge"><c:out value="${listing.location}"/></span><h2><c:out value="${listing.title}"/></h2><p class="price">INR <c:out value="${listing.monthlyRent}"/> / month</p><p class="description"><c:out value="${listing.description}"/></p>
<p><strong>${listing.availableRooms}</strong> of ${listing.totalRooms} rooms available</p><p>Listed by <c:out value="${listing.owner.fullName}"/></p>
<c:if test="${mine}"><div class="actions"><a href="<c:url value='/accommodations/${listing.id}/edit'/>">Edit listing &amp; vacancies</a><form method="post" action="<c:url value='/accommodations/${listing.id}/delete'/>"><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"><button class="danger">Delete</button></form></div></c:if>
</article></c:forEach></div><c:if test="${empty listings}"><div class="panel"><p>No accommodation found. Try another search or add your first listing.</p></div></c:if>
<%@ include file="footer.jspf" %>
