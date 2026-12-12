package com.colive.controller;
import java.security.Principal;
import com.colive.repository.ConnectionRequestRepository;
import com.colive.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequiredArgsConstructor
public class RoommateController {
    private final UserService users;
    private final ConnectionService connections;
    private final ConnectionRequestRepository requests;
    @GetMapping("/roommates") public String roommates(Principal principal,Model model) {
        var current=users.current(principal.getName());
        model.addAttribute("complete",users.complete(current)); model.addAttribute("matches",users.recommend(current));
        return "roommates";
    }
    @GetMapping("/connections") public String requests(Principal principal,Model model) {
        var current=users.current(principal.getName());
        model.addAttribute("incoming",requests.findByReceiverIdOrderByCreatedAtDesc(current.getId()));
        model.addAttribute("outgoing",requests.findBySenderIdOrderByCreatedAtDesc(current.getId()));
        return "connections";
    }
    @PostMapping("/connections/send/{userId}")
    public String send(@PathVariable Long userId,Principal principal,RedirectAttributes flash) {
        try { connections.send(users.current(principal.getName()),userId); flash.addFlashAttribute("message","Request sent"); }
        catch (IllegalArgumentException ex) { flash.addFlashAttribute("message",ex.getMessage()); }
        catch (DataIntegrityViolationException ex) { flash.addFlashAttribute("message","A connection request already exists between you"); }
        return "redirect:/connections";
    }
    @PostMapping("/connections/{id}/accept") public String accept(@PathVariable Long id,Principal principal,RedirectAttributes flash) {
        return respond(id,principal,true,flash);
    }
    @PostMapping("/connections/{id}/reject") public String reject(@PathVariable Long id,Principal principal,RedirectAttributes flash) {
        return respond(id,principal,false,flash);
    }
    private String respond(Long id,Principal principal,boolean accept,RedirectAttributes flash) {
        try { connections.respond(id,users.current(principal.getName()),accept); flash.addFlashAttribute("message",accept?"Request accepted":"Request rejected"); }
        catch (IllegalArgumentException ex) { flash.addFlashAttribute("message",ex.getMessage()); }
        return "redirect:/connections";
    }
    @GetMapping("/connections/contact/{userId}") public String contact(@PathVariable Long userId,Principal principal,Model model) {
        model.addAttribute("contact",connections.contact(users.current(principal.getName()),userId)); return "contact";
    }
}
