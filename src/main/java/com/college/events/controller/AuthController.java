package com.college.events.controller;

import com.college.events.dto.SignupForm;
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

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login(Principal principal) {
        return principal != null ? "redirect:/" : "auth/login";
    }

    @GetMapping("/signup")
    public String signupForm(Model model, Principal principal) {
        if (principal != null) return "redirect:/";
        model.addAttribute("form", new SignupForm());
        return "auth/signup";
    }

    @PostMapping("/signup")
    public String signup(@Valid @ModelAttribute("form") SignupForm form, BindingResult result,
                         RedirectAttributes ra) {
        if (!result.hasFieldErrors("email") && userService.emailTaken(form.getEmail())) {
            result.rejectValue("email", "taken", "An account with this email already exists");
        }
        if (!result.hasFieldErrors("rollNumber") && userService.rollNumberTaken(form.getRollNumber())) {
            result.rejectValue("rollNumber", "taken", "This roll number is already registered");
        }
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords don't match");
        }
        if (result.hasErrors()) {
            return "auth/signup";
        }
        userService.registerStudent(form);
        ra.addFlashAttribute("success", "Account created! You can log in now.");
        return "redirect:/login";
    }
}
