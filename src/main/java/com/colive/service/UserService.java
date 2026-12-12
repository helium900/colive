package com.colive.service;
import java.util.*;
import com.colive.entities.User;
import com.colive.form.*;
import com.colive.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Service @RequiredArgsConstructor
public class UserService {
    private final UserRepository users;
    public User current(String email) {
        return users.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
    public User find(Long id) {
        return users.findById(id).filter(User::isStatus)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
    }
    @Transactional
    public void register(RegistrationForm form) {
        String email = form.getEmail().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmail(email)) throw new IllegalArgumentException("Email is already registered");
        User user = new User();
        user.setFirstName(form.getFirstName().trim()); user.setLastName(form.getLastName().trim());
        user.setEmail(email); user.setPassword(form.getPassword());
        users.saveAndFlush(user);
    }
    public ProfileForm profile(User user) {
        ProfileForm form = new ProfileForm();
        form.setFirstName(user.getFirstName()); form.setLastName(user.getLastName());
        form.setAge(user.getAge()); form.setOccupation(user.getOccupation());
        form.setPhoneNumber(user.getPhoneNumber()); form.setFoodHabit(user.getFoodHabit());
        form.setSmokingHabit(user.getSmokingHabit()); form.setSleepingHabit(user.getSleepingHabit());
        form.setCleanliness(user.getCleanliness()); return form;
    }
    @Transactional
    public void updateProfile(String email, ProfileForm form) {
        User user = current(email);
        user.setFirstName(form.getFirstName().trim()); user.setLastName(form.getLastName().trim());
        user.setAge(form.getAge()); user.setOccupation(form.getOccupation().trim());
        user.setPhoneNumber(form.getPhoneNumber().trim()); user.setFoodHabit(form.getFoodHabit());
        user.setSmokingHabit(form.getSmokingHabit()); user.setSleepingHabit(form.getSleepingHabit());
        user.setCleanliness(form.getCleanliness());
    }
    public boolean complete(User user) {
        return user.getFoodHabit()!=null && user.getSmokingHabit()!=null
            && user.getSleepingHabit()!=null && user.getCleanliness()!=null;
    }
    // Each matching preference contributes 25 points. Missing preferences never match.
    public int score(User first, User second) {
        int score = 0;
        if (matches(first.getFoodHabit(), second.getFoodHabit())) score += 25;
        if (matches(first.getSmokingHabit(), second.getSmokingHabit())) score += 25;
        if (matches(first.getSleepingHabit(), second.getSleepingHabit())) score += 25;
        if (matches(first.getCleanliness(), second.getCleanliness())) score += 25;
        return score;
    }
    private boolean matches(String a, String b) { return a!=null && !a.isBlank() && a.equals(b); }
    public record Recommendation(Long id, String name, Integer age, String occupation, int score) {
        public Long getId(){return id;} public String getName(){return name;}
        public Integer getAge(){return age;} public String getOccupation(){return occupation;}
        public int getScore(){return score;}
    }
    public List<Recommendation> recommend(User current) {
        List<Recommendation> result = new ArrayList<>();
        if (!complete(current)) return result;
        for (User user : users.findByStatusTrueAndIdNot(current.getId())) {
            if (complete(user)) result.add(new Recommendation(user.getId(),user.getFullName(),user.getAge(),user.getOccupation(),score(current,user)));
        }
        result.sort(Comparator.comparingInt(Recommendation::score).reversed().thenComparing(Recommendation::id));
        return result;
    }
}
