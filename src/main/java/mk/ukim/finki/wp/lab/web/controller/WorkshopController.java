package mk.ukim.finki.wp.lab.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.InstructorService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

@Controller
public class WorkshopController {

    private final WorkshopService workshopService;
    private final InstructorService instructorService;

    public WorkshopController(WorkshopService workshopService,
                              InstructorService instructorService) {
        this.workshopService = workshopService;
        this.instructorService = instructorService;
    }

    @GetMapping("/workshops")
    public String getWorkshopsPage(@RequestParam(required = false) String text,
                                   @RequestParam(required = false) Double maxPrice,
                                   @RequestParam(required = false) Long instructorId,
                                   @RequestParam(required = false) String instructorText,
                                   @RequestParam(required = false) String errorMessage,
                                   HttpServletRequest request,
                                   Model model) {

        String searchText = (text == null || text.isBlank()) ? null : text;
        Double searchPrice = (maxPrice == null) ? null : maxPrice;
//        String searchInstructorText = (instructorText == null || instructorText.isBlank()) ? null : text;

        List<Workshop> workshops;
        if (instructorId != null) {
            workshops = workshopService.findAllByInstructor(instructorId);
        } else if (searchText != null || searchPrice != null) {
            workshops = workshopService.search(searchText, searchPrice);
        } else {
            workshops = workshopService.listAll();
        }

        model.addAttribute("workshops", workshops);
        model.addAttribute("instructors", instructorService.findAll());
        model.addAttribute("selectedInstructorId", instructorId);
        model.addAttribute("errorMessage", errorMessage);
        model.addAttribute("searchText", searchText);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("currentUsername", request.getRemoteUser());

        return "listWorkshops";
    }

    @GetMapping("/")
    public String redirectToWorkshops() {
        return "redirect:/workshops";
    }

    @PostMapping("/workshops/add")
    public String saveWorkshop(@RequestParam String title,
                               @RequestParam String category,
                               @RequestParam Double price,
                               @RequestParam Integer capacity,
                               @RequestParam(required = false) Long instructorId,
                               HttpServletRequest request) {

        try {
            Long effectiveInstructorId = resolveInstructorId(instructorId, request);
            workshopService.create(title, category, price, capacity, effectiveInstructorId);
            return "redirect:/workshops";
        } catch (IllegalArgumentException e) {
            String message = e.getMessage() == null ? "Invalid input" : e.getMessage();
            return "redirect:/workshops?errorMessage="
                    + URLEncoder.encode(message, StandardCharsets.UTF_8);
        }
    }

    @PostMapping("/workshops/edit/{workshopId}")
    public String editWorkshop(@PathVariable Long workshopId,
                               @RequestParam String title,
                               @RequestParam String category,
                               @RequestParam Double price,
                               @RequestParam Integer capacity,
                               @RequestParam(required = false) Integer rating,
                               @RequestParam(required = false) Long instructorId,
                               HttpServletRequest request) {

        if (!workshopService.canEdit(workshopId, request.getRemoteUser(), request.isUserInRole("ADMIN"))) {
            throw new AccessDeniedException("You are not allowed to edit this workshop");
        }

        try {
            Long effectiveInstructorId = resolveInstructorId(instructorId, request);
            workshopService.update(workshopId, title, category, price, capacity, rating, effectiveInstructorId);
            return "redirect:/workshops";
        } catch (IllegalArgumentException e) {
            String message = e.getMessage() == null ? "Invalid input" : e.getMessage();
            return "redirect:/workshops?errorMessage="
                    + URLEncoder.encode(message, StandardCharsets.UTF_8);
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/workshops/delete/{id}")
    public String deleteWorkshop(@PathVariable Long id) {
        workshopService.deleteById(id);
        return "redirect:/workshops";
    }

    @GetMapping("/workshops/workshop-form/{id}")
    public String getEditWorkshopForm(@PathVariable Long id,
                                      HttpServletRequest request,
                                      Model model) {
        if (!workshopService.canEdit(id, request.getRemoteUser(), request.isUserInRole("ADMIN"))) {
            throw new AccessDeniedException("You are not allowed to edit this workshop");
        }

        Optional<Workshop> workshop = workshopService.findById(id);

        if (workshop.isEmpty()) {
            return "redirect:/workshops?errorMessage="
                    + URLEncoder.encode("WorkshopNotFound", StandardCharsets.UTF_8);
        }

        model.addAttribute("workshop", workshop.get());
        model.addAttribute("instructors", instructorService.findAll());
        addLoggedInInstructorIfApplicable(request, model);
        model.addAttribute("formAction", "/workshops/edit/" + workshop.get().getId());
        return "workshop-form";
    }

    @GetMapping("/workshops/workshop-form")
    public String getAddWorkshopPage(HttpServletRequest request, Model model) {
        model.addAttribute("instructors", instructorService.findAll());
        addLoggedInInstructorIfApplicable(request, model);
        model.addAttribute("formAction", "/workshops/add");
        return "workshop-form";
    }

    private Long resolveInstructorId(Long instructorId, HttpServletRequest request) {
        if (request.isUserInRole("INSTRUCTOR")) {
            Instructor instructor = instructorService.findByUsername(request.getRemoteUser())
                    .orElseThrow(() -> new IllegalArgumentException("Instructor not found"));
            return instructor.getId();
        }
        if (instructorId == null) {
            throw new IllegalArgumentException("Instructor is required");
        }
        return instructorId;
    }

    private void addLoggedInInstructorIfApplicable(HttpServletRequest request, Model model) {
        if (request.isUserInRole("INSTRUCTOR")) {
            instructorService.findByUsername(request.getRemoteUser())
                    .ifPresent(inst -> model.addAttribute("loggedInInstructor", inst));
        }
    }
}