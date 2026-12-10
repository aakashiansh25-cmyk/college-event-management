package com.college.events.service;

import com.college.events.dto.PasswordForm;
import com.college.events.dto.ProfileForm;
import com.college.events.dto.SignupForm;
import com.college.events.entity.Role;
import com.college.events.entity.User;
import com.college.events.exception.BusinessException;
import com.college.events.exception.NotFoundException;
import com.college.events.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Used by Spring Security at login. The username is the email. */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("No account for " + email));
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
    }

    public boolean emailTaken(String email) {
        return email != null && userRepository.existsByEmailIgnoreCase(email.trim());
    }

    public boolean rollNumberTaken(String rollNumber) {
        return rollNumber != null && userRepository.existsByRollNumberIgnoreCase(rollNumber.trim());
    }

    @Transactional
    public User registerStudent(SignupForm form) {
        if (emailTaken(form.getEmail())) throw new BusinessException("An account with this email already exists.");
        if (rollNumberTaken(form.getRollNumber())) throw new BusinessException("This roll number is already registered.");

        User user = new User();
        user.setName(form.getName().trim());
        user.setEmail(form.getEmail().trim().toLowerCase());
        user.setRollNumber(form.getRollNumber().trim().toUpperCase());
        user.setDepartment(form.getDepartment().trim());
        user.setYear(form.getYear());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRole(Role.STUDENT);
        return userRepository.save(user);
    }

    @Transactional
    public User createAdmin(String name, String email, String rawPassword) {
        User admin = new User();
        admin.setName(name);
        admin.setEmail(email.toLowerCase());
        admin.setPassword(passwordEncoder.encode(rawPassword));
        admin.setRole(Role.ADMIN);
        return userRepository.save(admin);
    }

    @Transactional
    public User createStudent(String name, String email, String rawPassword, String roll, String dept, int year) {
        User u = new User();
        u.setName(name);
        u.setEmail(email.toLowerCase());
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setRollNumber(roll);
        u.setDepartment(dept);
        u.setYear(year);
        u.setRole(Role.STUDENT);
        return userRepository.save(u);
    }

    public User getByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    public boolean adminExists() {
        return userRepository.existsByRole(Role.ADMIN);
    }

    @Transactional
    public void updateProfile(User user, ProfileForm form) {
        user.setName(form.getName().trim());
        user.setDepartment(form.getDepartment() == null ? null : form.getDepartment().trim());
        user.setYear(form.getYear());
        userRepository.save(user);
    }

    @Transactional
    public void changePassword(User user, PasswordForm form) {
        if (!passwordEncoder.matches(form.getCurrentPassword(), user.getPassword())) {
            throw new BusinessException("Current password is incorrect.");
        }
        if (!form.getNewPassword().equals(form.getConfirmPassword())) {
            throw new BusinessException("New passwords don't match.");
        }
        user.setPassword(passwordEncoder.encode(form.getNewPassword()));
        userRepository.save(user);
    }

    public List<User> search(String q) {
        return userRepository.search(q == null ? "" : q.trim());
    }

    @Transactional
    public User promoteToAdmin(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
        user.setRole(Role.ADMIN);
        return userRepository.save(user);
    }

    public long countStudents() {
        return userRepository.countByRole(Role.STUDENT);
    }
}
