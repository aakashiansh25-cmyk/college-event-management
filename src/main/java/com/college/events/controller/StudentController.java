package com.college.events.controller;

import com.college.events.dto.PasswordForm;
import com.college.events.dto.ProfileForm;
import com.college.events.entity.Registration;
import com.college.events.entity.User;
import com.college.events.exception.BusinessException;
import com.college.events.service.RegistrationService;
import com.college.events.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
public class StudentController {

    private final UserService userService;
    private final RegistrationService registrationService;

    public StudentController(UserService userService, RegistrationService registrationService) {
        this.userService = userService;
        this.registrationService = registrationService;
    }

    @GetMapping("/my-events")
    public String myEvents(Principal principal, Model model) {
        User user = userService.getByEmail(principal.getName());
        List<Registration> all = registrationService.myRegistrations(user);
        model.addAttribute("upcoming", all.stream().filter(r -> !r.getEvent().isEnded()).toList());
        model.addAttribute("past", all.stream().filter(r -> r.getEvent().isEnded())
                .sorted((a, b) -> b.getEvent().getStartDateTime().compareTo(a.getEvent().getStartDateTime()))
                .toList());
        return "events/my-events";
    }

    @GetMapping("/profile")
    public String profile(Principal principal, Model model) {
        User user = userService.getByEmail(principal.getName());
        model.addAttribute("profileForm", ProfileForm.from(user));
        model.addAttribute("passwordForm", new PasswordForm());
        return "auth/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("profileForm") ProfileForm form, BindingResult result,
                                Principal principal, Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("passwordForm", new PasswordForm());
            return "auth/profile";
        }
        userService.updateProfile(userService.getByEmail(principal.getName()), form);
        ra.addFlashAttribute("success", "Profile updated.");
        return "redirect:/profile";
    }

    @PostMapping("/profile/password")
    public String changePassword(@Valid @ModelAttribute("passwordForm") PasswordForm form, BindingResult result,
                                 Principal principal, Model model, RedirectAttributes ra) {
        User user = userService.getByEmail(principal.getName());
        if (result.hasErrors()) {
            model.addAttribute("profileForm", ProfileForm.from(user));
            return "auth/profile";
        }
        try {
            userService.changePassword(user, form);
            ra.addFlashAttribute("success", "Password changed.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profile";
    }
}
