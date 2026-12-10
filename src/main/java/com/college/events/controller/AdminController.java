package com.college.events.controller;

import com.college.events.entity.User;
import com.college.events.service.EventService;
import com.college.events.service.RegistrationService;
import com.college.events.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final EventService eventService;
    private final RegistrationService registrationService;
    private final UserService userService;

    public AdminController(EventService eventService, RegistrationService registrationService,
                           UserService userService) {
        this.eventService = eventService;
        this.registrationService = registrationService;
        this.userService = userService;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("totalEvents", eventService.countAll());
        model.addAttribute("upcomingEvents", eventService.countUpcoming());
        model.addAttribute("totalStudents", userService.countStudents());
        model.addAttribute("totalRegistrations", registrationService.countActive());
        model.addAttribute("nextEvents", eventService.nextFiveUpcoming());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("users", userService.search(q));
        model.addAttribute("q", q == null ? "" : q);
        return "admin/users";
    }

    @PostMapping("/users/{id}/promote")
    public String promote(@PathVariable Long id, RedirectAttributes ra) {
        User user = userService.promoteToAdmin(id);
        ra.addFlashAttribute("success", user.getName() + " is now an admin (takes effect at their next login).");
        return "redirect:/admin/users";
    }
}
