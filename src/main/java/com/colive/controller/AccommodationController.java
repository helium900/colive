package com.colive.controller;
import java.math.BigDecimal;
import java.security.Principal;
import com.colive.form.AccommodationForm;
import com.colive.repository.AccommodationRepository;
import com.colive.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequiredArgsConstructor
@RequestMapping("/accommodations")
public class AccommodationController {
    private final AccommodationRepository listings;
    private final AccommodationService service;
    private final UserService users;
    @GetMapping
    public String list(@RequestParam(defaultValue="") String location,@RequestParam(required=false) BigDecimal budget,Model model) {
        model.addAttribute("listings",listings.search(location.trim(),budget));
        model.addAttribute("location",location); model.addAttribute("budget",budget); return "accommodations";
    }
    @GetMapping("/mine") public String mine(Principal principal,Model model) {
        model.addAttribute("listings",listings.findByOwnerIdOrderByCreatedAtDesc(users.current(principal.getName()).getId()));
        model.addAttribute("mine",true); return "accommodations";
    }
    @GetMapping("/new") public String create(Model model) {
        model.addAttribute("form",new AccommodationForm()); return "accommodation-form";
    }
    @GetMapping("/{id}/edit") public String edit(@PathVariable Long id,Principal principal,Model model) {
        model.addAttribute("form",service.form(service.owned(id,users.current(principal.getName()))));
        model.addAttribute("listingId",id); return "accommodation-form";
    }
    @PostMapping
    public String create(Principal principal,@Valid @ModelAttribute("form") AccommodationForm form,BindingResult errors,RedirectAttributes flash) {
        if(errors.hasErrors()) return "accommodation-form";
        service.save(null,users.current(principal.getName()),form); flash.addFlashAttribute("message","Listing added");
        return "redirect:/accommodations/mine";
    }
    @PostMapping("/{id}")
    public String update(@PathVariable Long id,Principal principal,@Valid @ModelAttribute("form") AccommodationForm form,BindingResult errors,Model model,RedirectAttributes flash) {
        service.owned(id,users.current(principal.getName()));
        if(errors.hasErrors()) { model.addAttribute("listingId",id); return "accommodation-form"; }
        service.save(id,users.current(principal.getName()),form); flash.addFlashAttribute("message","Listing and vacancies updated");
        return "redirect:/accommodations/mine";
    }
    @PostMapping("/{id}/delete") public String delete(@PathVariable Long id,Principal principal,RedirectAttributes flash) {
        service.delete(id,users.current(principal.getName())); flash.addFlashAttribute("message","Listing deleted");
        return "redirect:/accommodations/mine";
    }
}
