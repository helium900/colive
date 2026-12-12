package com.colive;
import com.colive.entities.User;
import com.colive.form.AccommodationForm;
import com.colive.repository.*;
import com.colive.service.*;
import java.math.BigDecimal;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties="spring.datasource.url=jdbc:h2:mem:jsp;MODE=MySQL;DB_CLOSE_DELAY=-1")
class JspPagesTest {
    @LocalServerPort int port;
    @Autowired UserRepository users;
    @Autowired AccommodationService listings;
    @Autowired AccommodationRepository repository;
    @Autowired ConnectionService connections;
    @Autowired ConnectionRequestRepository requests;
    private final HttpClient client=HttpClient.newBuilder().cookieHandler(new CookieManager(null,CookiePolicy.ACCEPT_ALL))
        .followRedirects(HttpClient.Redirect.NORMAL).build();
    private HttpResponse<String> get(String path) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:"+port+path)).GET().build(),HttpResponse.BodyHandlers.ofString());
    }
    private User person(String email) {
        User u=new User();u.setFirstName("<script>alert(1)</script>");u.setLastName("Test");u.setEmail(email);u.setPassword("simple");
        u.setAge(25);u.setOccupation("Student");u.setPhoneNumber("9876543210");u.setFoodHabit("VEGAN");
        u.setSmokingHabit("NON_SMOKER");u.setSleepingHabit("EARLY_BIRD");u.setCleanliness("VERY_TIDY");return users.saveAndFlush(u);
    }
    @Test void jspPagesRenderWithRealTomcatAndLoginSession() throws Exception {
        User me=person("jsp@example.com"),other=person("otherjsp@example.com");
        assertEquals(200,get("/register").statusCode());
        String login=get("/login").body();
        var matcher=Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"").matcher(login);
        assertTrue(matcher.find(),"Login needs a CSRF token");
        String data="email=jsp%40example.com&password=simple&_csrf="+URLEncoder.encode(matcher.group(1),StandardCharsets.UTF_8);
        var loggedIn=client.send(HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/login"))
            .header("Content-Type","application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(data)).build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(200,loggedIn.statusCode());assertTrue(loggedIn.body().contains("Find your next home"),loggedIn.body());
        AccommodationForm f=new AccommodationForm();f.setTitle("<script>bad()</script>");f.setLocation("Pune");f.setDescription("Simple home");
        f.setMonthlyRent(new BigDecimal("5000"));f.setTotalRooms(2);f.setAvailableRooms(1);listings.save(null,me,f);
        Long id=repository.findAll().getFirst().getId();
        connections.send(me,other.getId());
        for(String path:new String[]{"/profile","/accommodations","/accommodations/mine","/accommodations/new","/accommodations/"+id+"/edit","/roommates","/connections"}) {
            var response=get(path);assertEquals(200,response.statusCode(),path+" "+response.body());
            assertFalse(response.body().contains("<script>"),"User text must be escaped: "+path);
        }
        assertEquals(403,get("/connections/contact/"+other.getId()).statusCode());
        connections.respond(requests.findAll().getFirst().getId(),other,true);
        var contact=get("/connections/contact/"+other.getId());assertEquals(200,contact.statusCode());
        assertTrue(contact.body().contains("otherjsp@example.com"));
        String profile=get("/profile").body();assertTrue(profile.contains("&lt;script&gt;"),"Form values must escape HTML");
    }
}
