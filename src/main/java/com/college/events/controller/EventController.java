package com.college.events.controller;

import com.college.events.entity.Category;
import com.college.events.entity.Event;
import com.college.events.entity.User;
import com.college.events.exception.BusinessException;
import com.college.events.service.EventService;
import com.college.events.service.RegistrationService;
import com.college.events.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class EventController {

    private final EventService eventService;
    private final RegistrationService registrationService;
    private final UserService userService;

    public EventController(EventService eventService, RegistrationService registrationService,
                           UserService userService) {
        this.eventService = eventService;
        this.registrationService = registrationService;
        this.userService = userService;
    }

    @GetMapping({"/", "/events"})
    public String list(@RequestParam(required = false) Category category,
                       @RequestParam(required = false) String q,
                       @RequestParam(defaultValue = "upcoming") String status,
                       Model model) {
        model.addAttribute("events", eventService.search(category, q, status));
        model.addAttribute("selectedCategory", category);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("status", status);
        return "events/list";
    }

    @GetMapping("/events/{id}")
    public String detail(@PathVariable Long id, Principal principal, Model model) {
        Event event = eventService.get(id);
        User user = userService.getByEmail(principal.getName());
        model.addAttribute("view", eventService.view(event));
        model.addAttribute("myRegistration", registrationService.findActive(user, event).orElse(null));
        return "events/detail";
    }

    @PostMapping("/events/{id}/register")
    public String register(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        User user = userService.getByEmail(principal.getName());
        try {
            registrationService.register(user, id);
            ra.addFlashAttribute("success", "You're registered! See you there.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/events/" + id;
    }

    @PostMapping("/events/{id}/cancel")
    public String cancel(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        User user = userService.getByEmail(principal.getName());
        try {
            registrationService.cancel(user, id);
            ra.addFlashAttribute("success", "Your registration was cancelled and your seat freed up.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/events/" + id;
    }
}
