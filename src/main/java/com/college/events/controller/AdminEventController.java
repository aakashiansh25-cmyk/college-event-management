package com.college.events.controller;

import com.college.events.dto.EventForm;
import com.college.events.entity.Event;
import com.college.events.exception.BusinessException;
import com.college.events.service.EventService;
import com.college.events.service.RegistrationService;
import com.college.events.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/admin/events")
public class AdminEventController {

    private final EventService eventService;
    private final RegistrationService registrationService;
    private final UserService userService;

    public AdminEventController(EventService eventService, RegistrationService registrationService,
                                UserService userService) {
        this.eventService = eventService;
        this.registrationService = registrationService;
        this.userService = userService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("events", eventService.allForAdmin());
        return "admin/events";
    }

    // ---------- create ----------

    @GetMapping("/new")
    public String newForm(Model model) {
        EventForm form = new EventForm();
        form.setCapacity(50);
        model.addAttribute("form", form);
        model.addAttribute("eventId", null);
        model.addAttribute("posterPath", null);
        return "admin/event-form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("form") EventForm form, BindingResult result,
                         @RequestParam(value = "poster", required = false) MultipartFile poster,
                         Principal principal, Model model, RedirectAttributes ra) {
        eventService.validate(form, result, null);
        model.addAttribute("eventId", null);
        model.addAttribute("posterPath", null);
        if (result.hasErrors()) return "admin/event-form";
        try {
            Event event = eventService.create(form, poster, userService.getByEmail(principal.getName()));
            ra.addFlashAttribute("success", "Event \"" + event.getTitle() + "\" created.");
            return "redirect:/admin/events";
        } catch (BusinessException e) {
            model.addAttribute("posterError", e.getMessage());
            return "admin/event-form";
        }
    }

    // ---------- edit ----------

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Event event = eventService.get(id);
        model.addAttribute("form", EventForm.from(event));
        model.addAttribute("eventId", id);
        model.addAttribute("posterPath", event.getPosterPath());
        return "admin/event-form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") EventForm form, BindingResult result,
                         @RequestParam(value = "poster", required = false) MultipartFile poster,
                         Model model, RedirectAttributes ra) {
        eventService.validate(form, result, id);
        model.addAttribute("eventId", id);
        model.addAttribute("posterPath", eventService.get(id).getPosterPath());
        if (result.hasErrors()) return "admin/event-form";
        try {
            eventService.update(id, form, poster);
            ra.addFlashAttribute("success", "Event updated.");
            return "redirect:/admin/events";
        } catch (BusinessException e) {
            model.addAttribute("posterError", e.getMessage());
            return "admin/event-form";
        }
    }

    // ---------- cancel / delete ----------

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, RedirectAttributes ra) {
        eventService.cancel(id);
        ra.addFlashAttribute("success", "Event cancelled. Students will see it marked as Cancelled.");
        return "redirect:/admin/events";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            eventService.delete(id);
            ra.addFlashAttribute("success", "Event deleted.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/events";
    }

    // ---------- registrations, attendance, export ----------

    @GetMapping("/{id}/registrations")
    public String registrations(@PathVariable Long id, Model model) {
        Event event = eventService.get(id);
        model.addAttribute("view", eventService.view(event));
        model.addAttribute("registrations", registrationService.forEvent(event));
        return "admin/registrations";
    }

    @PostMapping("/{id}/attendance")
    public String saveAttendance(@PathVariable Long id,
                                 @RequestParam(value = "attended", required = false) List<Long> attended,
                                 RedirectAttributes ra) {
        registrationService.saveAttendance(eventService.get(id), attended);
        ra.addFlashAttribute("success", "Attendance saved.");
        return "redirect:/admin/events/" + id + "/registrations";
    }

    @GetMapping("/{id}/export")
    public ResponseEntity<byte[]> export(@PathVariable Long id) {
        Event event = eventService.get(id);
        // BOM so Excel opens the file as UTF-8
        byte[] body = ("﻿" + registrationService.exportCsv(event)).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"event-" + id + "-registrations.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(body);
    }
}
