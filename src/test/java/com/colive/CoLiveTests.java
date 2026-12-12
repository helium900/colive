package com.colive;
import com.colive.entities.*;
import com.colive.form.*;
import com.colive.repository.*;
import com.colive.service.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
@SpringBootTest @AutoConfigureMockMvc @Transactional
class CoLiveTests {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired UserService userService;
    @Autowired AccommodationService accommodations;
    @Autowired AccommodationRepository listings;
    @Autowired ConnectionService connections;
    @Autowired ConnectionRequestRepository requests;
    private User person(String email) {
        User u=new User();u.setFirstName("Test");u.setLastName("Person");u.setEmail(email);u.setPassword("simple");
        u.setAge(25);u.setOccupation("Engineer");u.setPhoneNumber("9876543210");u.setFoodHabit("VEGETARIAN");
        u.setSmokingHabit("NON_SMOKER");u.setSleepingHabit("EARLY_BIRD");u.setCleanliness("VERY_TIDY");
        return users.saveAndFlush(u);
    }
    private AccommodationForm room() {
        AccommodationForm f=new AccommodationForm();f.setTitle("Shared home");f.setLocation("Pune");
        f.setDescription("Near the station");f.setMonthlyRent(new BigDecimal("8000.00"));f.setTotalRooms(2);f.setAvailableRooms(1);return f;
    }
    @Test void registrationNormalizesEmailAndUsesDirectPassword() throws Exception {
        mvc.perform(post("/register").with(csrf()).param("firstName","A").param("lastName","B")
            .param("email","NEW@example.com").param("password","simple"))
            .andExpect(redirectedUrl("/login?registered"));
        assertEquals("simple",users.findByEmail("new@example.com").orElseThrow().getPassword());
        mvc.perform(post("/register").with(csrf()).param("firstName","A").param("lastName","B")
            .param("email","new@example.com").param("password","simple"))
            .andExpect(model().attributeHasFieldErrors("form","email"));
    }
    @Test void loginLogoutAndAuthenticationWork() throws Exception {
        person("login@example.com");
        mvc.perform(get("/profile")).andExpect(status().is3xxRedirection());
        mvc.perform(post("/login").with(csrf()).param("email","login@example.com").param("password","simple"))
            .andExpect(redirectedUrl("/"));
        mvc.perform(post("/login").with(csrf()).param("email","login@example.com").param("password","wrong"))
            .andExpect(redirectedUrl("/login?error"));
        mvc.perform(post("/logout").with(csrf()).with(user("login@example.com"))).andExpect(redirectedUrl("/login?logout"));
        mvc.perform(post("/profile").with(user("login@example.com"))).andExpect(status().isForbidden());
    }
    @Test void profileUpdatesCannotChangePasswordOrStatus() throws Exception {
        User u=person("profile@example.com");
        mvc.perform(post("/profile").with(csrf()).with(user(u.getEmail()))
            .param("firstName","Changed").param("lastName","Person").param("age","30")
            .param("occupation","Student").param("phoneNumber","9876543210")
            .param("foodHabit","VEGAN").param("smokingHabit","NON_SMOKER")
            .param("sleepingHabit","NIGHT_OWL").param("cleanliness","MODERATE")
            .param("password","hacked").param("status","false").param("id","999"))
            .andExpect(redirectedUrl("/profile"));
        assertEquals("Changed",u.getFirstName());assertEquals("simple",u.getPassword());assertTrue(u.isStatus());
    }
    @Test void scoresAreSortedAndMissingPreferencesDoNotMatch() {
        User me=person("me@example.com"),best=person("best@example.com"),partial=person("partial@example.com");
        partial.setFoodHabit("VEGAN");User incomplete=person("empty@example.com");incomplete.setCleanliness(null);
        assertEquals(100,userService.score(me,best));assertEquals(75,userService.score(me,partial));
        assertEquals(0,userService.score(new User(),new User()));
        var matches=userService.recommend(me);assertEquals(2,matches.size());assertEquals(best.getId(),matches.get(0).id());
        assertTrue(userService.recommend(incomplete).isEmpty());
    }
    @Test void listingSearchVacanciesAndOwnerAuthorization() throws Exception {
        User owner=person("owner@example.com"),other=person("other@example.com");
        accommodations.save(null,owner,room());var listing=listings.findAll().getFirst();
        assertEquals(1,listings.search("pUn",new BigDecimal("9000")).size());
        assertTrue(listings.search("Mumbai",null).isEmpty());assertTrue(listings.search("",new BigDecimal("7000")).isEmpty());
        assertThrows(ResponseStatusException.class,()->accommodations.delete(listing.getId(),other));
        mvc.perform(get("/accommodations/"+listing.getId()+"/edit").with(user(other.getEmail()))).andExpect(status().isForbidden());
        mvc.perform(post("/accommodations/"+listing.getId()+"/delete").with(csrf()).with(user(other.getEmail()))).andExpect(status().isForbidden());
        AccommodationForm update=room();update.setAvailableRooms(0);accommodations.save(listing.getId(),owner,update);
        assertEquals(0,listing.getAvailableRooms());
        update.setAvailableRooms(3);assertThrows(IllegalArgumentException.class,()->accommodations.save(listing.getId(),owner,update));
        accommodations.delete(listing.getId(),owner);assertTrue(listings.findAll().isEmpty());
    }
    @Test void invalidVacanciesAreRejectedByController() throws Exception {
        User owner=person("validation@example.com");
        mvc.perform(post("/accommodations").with(csrf()).with(user(owner.getEmail()))
            .param("title","Room").param("location","Pune").param("description","Test")
            .param("monthlyRent","5000").param("totalRooms","1").param("availableRooms","2"))
            .andExpect(model().attributeHasFieldErrors("form","vacancyValid"));
        assertTrue(listings.findAll().isEmpty());
    }
    @Test void contactsRequireAcceptanceAndOnlyReceiverCanAnswer() throws Exception {
        User sender=person("sender@example.com"),receiver=person("receiver@example.com"),stranger=person("stranger@example.com");
        assertThrows(IllegalArgumentException.class,()->connections.send(sender,sender.getId()));
        connections.send(sender,receiver.getId());var request=requests.findAll().getFirst();
        assertThrows(IllegalArgumentException.class,()->connections.send(receiver,sender.getId()));
        assertThrows(ResponseStatusException.class,()->connections.contact(sender,receiver.getId()));
        mvc.perform(get("/connections/contact/"+receiver.getId()).with(user(sender.getEmail()))).andExpect(status().isForbidden());
        mvc.perform(post("/connections/"+request.getId()+"/accept").with(csrf()).with(user(sender.getEmail()))).andExpect(status().isForbidden());
        connections.respond(request.getId(),receiver,true);
        assertEquals(receiver.getEmail(),connections.contact(sender,receiver.getId()).email());
        assertEquals(sender.getEmail(),connections.contact(receiver,sender.getId()).email());
        assertThrows(ResponseStatusException.class,()->connections.contact(stranger,receiver.getId()));
        assertThrows(IllegalArgumentException.class,()->connections.respond(request.getId(),receiver,false));
    }
    @Test void rejectedRequestDoesNotShareContacts() {
        User sender=person("rejectsender@example.com"),receiver=person("rejectreceiver@example.com");
        connections.send(sender,receiver.getId());connections.respond(requests.findAll().getFirst().getId(),receiver,false);
        assertFalse(connections.accepted(sender.getId(),receiver.getId()));
        assertThrows(ResponseStatusException.class,()->connections.contact(sender,receiver.getId()));
    }
}
