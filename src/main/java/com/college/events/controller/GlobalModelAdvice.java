package com.college.events.controller;

import com.college.events.entity.Category;
import com.college.events.entity.User;
import com.college.events.repository.UserRepository;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;
import java.util.List;

/** Values every page can use: the logged-in user (for the navbar), categories and departments. */
@ControllerAdvice
public class GlobalModelAdvice {

    public static final List<String> DEPARTMENTS =
            List.of("CSE", "IT", "ECE", "EEE", "ME", "CE", "Chemical", "Biotech", "MBA", "Other");

    private final UserRepository userRepository;

    public GlobalModelAdvice(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @ModelAttribute("currentUser")
    public User currentUser(Principal principal) {
        if (principal == null) return null;
        return userRepository.findByEmailIgnoreCase(principal.getName()).orElse(null);
    }

    @ModelAttribute("categories")
    public Category[] categories() {
        return Category.values();
    }

    @ModelAttribute("departments")
    public List<String> departments() {
        return DEPARTMENTS;
    }
}
