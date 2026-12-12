package com.colive.controller;
import java.security.Principal;
import com.colive.form.*;
import com.colive.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequiredArgsConstructor
public class AccountController {
    private final UserService users;
    @GetMapping("/login") public String login() { return "login"; }
    @GetMapping("/register") public String register(Model model) {
        model.addAttribute("form",new RegistrationForm()); return "register";
    }
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegistrationForm form,BindingResult errors) {
        if (errors.hasErrors()) return "register";
        try { users.register(form); }
        catch (IllegalArgumentException | DataIntegrityViolationException ex) {
            errors.rejectValue("email","duplicate","Email is already registered"); return "register";
        }
        return "redirect:/login?registered";
    }
    @GetMapping("/profile") public String profile(Principal principal,Model model) {
        model.addAttribute("form",users.profile(users.current(principal.getName()))); return "profile";
    }
    @PostMapping("/profile")
    public String profile(Principal principal,@Valid @ModelAttribute("form") ProfileForm form,BindingResult errors,RedirectAttributes flash) {
        if (errors.hasErrors()) return "profile";
        users.updateProfile(principal.getName(),form); flash.addFlashAttribute("message","Profile and preferences saved");
        return "redirect:/profile";
    }
}
